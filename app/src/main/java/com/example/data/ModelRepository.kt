package com.example.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.model.LocalModelAssets
import com.example.model.ModelAssetState
import com.example.model.ParsedMuscleCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.BufferedInputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit
import java.util.zip.ZipInputStream

/**
 * مستودع تنزيل وفك ضغط وحفظ مجسم human-muscle-rig داخل ذاكرة التطبيق الداخلية.
 * يعمل دون إنترنت بالكامل بعد أول تنزيل ناجح، ولا يرفع أي بيانات إلى الخارج.
 */
class ModelRepository(private val context: Context) {

    companion object {
        const val MODEL_DOWNLOAD_URL =
            "https://github.com/robin38n/human-muscle-rig/releases/download/v1.2.0/human-muscle-rig-male-1.2.0.zip"
        private const val PREFERRED_GLB_NAME = "human-muscle-rig.glb"
        private const val MODEL_DIR_NAME = "models/human_muscle_rig"
        private const val STAGING_DIR_NAME = "models/human_muscle_rig_staging"
        private const val TEMP_ZIP_NAME = "human_muscle_rig_download.zip"
        private const val READY_MARKER = ".ready_v1_2_0"
    }

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .followRedirects(true)
            .followSslRedirects(true)
            .connectTimeout(25, TimeUnit.SECONDS)
            .readTimeout(120, TimeUnit.SECONDS)
            .build()
    }

    private val modelDir: File get() = File(context.filesDir, MODEL_DIR_NAME)
    private val stagingDir: File get() = File(context.filesDir, STAGING_DIR_NAME)
    private val tempZipFile: File get() = File(context.cacheDir, TEMP_ZIP_NAME)

    suspend fun findLocalAssets(): Pair<LocalModelAssets, ParsedMuscleCatalog?>? =
        withContext(Dispatchers.IO) {
            val marker = File(modelDir, READY_MARKER)
            if (!modelDir.exists() || !marker.exists()) return@withContext null

            val glbFile = findGlbFile(modelDir) ?: return@withContext null
            if (!hasValidGlbHeader(glbFile)) return@withContext null

            val jsonFiles = findJsonFiles(modelDir)
            val catalog = MuscleJsonParser.parseFromFiles(jsonFiles)
            val assets = LocalModelAssets(
                modelDirPath = modelDir.absolutePath,
                glbFilePath = glbFile.absolutePath,
                jsonFilePaths = jsonFiles.map { it.absolutePath },
                modelSizeBytes = glbFile.length(),
                parsedMuscleCount = catalog?.totalRecords ?: 0,
            )
            assets to catalog
        }

    fun ensureModelAvailable(forceRedownload: Boolean = false): Flow<ModelAssetState> = flow {
        emit(ModelAssetState.Checking)

        if (!forceRedownload) {
            val existing = findLocalAssets()
            if (existing != null) {
                emit(ModelAssetState.Ready(existing.first))
                return@flow
            }
        }

        if (!isNetworkAvailable()) {
            emit(
                ModelAssetState.Error(
                    reasonArabic = "لا يوجد اتصال بالإنترنت لتنزيل المجسم لأول مرة.",
                    technicalDetail = "تحقق من اتصال Wi-Fi أو بيانات الهاتف ثم اضغط «أعد المحاولة». بعد أول تنزيل سيعمل التطبيق دون إنترنت.",
                ),
            )
            return@flow
        }

        try {
            // 1. التنزيل المتدفق إلى ملف مؤقت مع الإبلاغ عن التقدم
            emit(ModelAssetState.Downloading(progress = 0f, bytesRead = 0L, totalBytes = -1L))
            downloadZipToCache { read, total ->
                val pct = if (total > 0L) (read.toFloat() / total.toFloat()).coerceIn(0f, 1f) else -1f
                emit(ModelAssetState.Downloading(progress = pct, bytesRead = read, totalBytes = total))
            }

            // 2. فك الضغط الآمن داخل مجلد مؤقت (مع حماية Zip-Slip)
            emit(ModelAssetState.Extracting("تجهيز مجلد المجسم..."))
            stagingDir.deleteRecursively()
            stagingDir.mkdirs()

            val extractedCount = extractZipSafely(tempZipFile, stagingDir) { entryName ->
                emit(ModelAssetState.Extracting(entryName))
            }
            if (extractedCount == 0) {
                throw IOException("الأرشيف فارغ أو لم يُفك أي ملف صالح.")
            }

            // 3. التحقق من وجود ملف GLB صالح
            val glbInStaging = findGlbFile(stagingDir)
                ?: throw IOException("لم يُعثر على ملف GLB داخل الحزمة المنزّلة.")
            if (!hasValidGlbHeader(glbInStaging)) {
                throw IOException("ملف المجسم GLB غير مكتمل أو تالف.")
            }

            // 4. الاستبدال الذرّي داخل الذاكرة الداخلية
            File(stagingDir, READY_MARKER).writeText("v1.2.0")
            if (modelDir.exists()) {
                modelDir.deleteRecursively()
            }
            modelDir.parentFile?.mkdirs()
            val moved = stagingDir.renameTo(modelDir)
            if (!moved) {
                stagingDir.copyRecursively(modelDir, overwrite = true)
                stagingDir.deleteRecursively()
            }
            tempZipFile.delete()

            val finalAssets = findLocalAssets()
                ?: throw IOException("تعذّر التحقق من المجسم بعد حفظه في ذاكرة التطبيق.")

            emit(ModelAssetState.Ready(finalAssets.first))
        } catch (e: Exception) {
            tempZipFile.delete()
            stagingDir.deleteRecursively()
            val (reasonAr, detail) = mapErrorToArabic(e)
            emit(ModelAssetState.Error(reasonArabic = reasonAr, technicalDetail = detail))
        }
    }.flowOn(Dispatchers.IO)

    suspend fun loadParsedCatalog(jsonFilePaths: List<String>): ParsedMuscleCatalog? =
        withContext(Dispatchers.IO) {
            val files = jsonFilePaths.map { File(it) }.filter { it.exists() && it.isFile }
            MuscleJsonParser.parseFromFiles(files)
        }

    suspend fun clearLocalModel() = withContext(Dispatchers.IO) {
        tempZipFile.delete()
        stagingDir.deleteRecursively()
        modelDir.deleteRecursively()
    }

    private suspend fun downloadZipToCache(
        onProgress: suspend (bytesRead: Long, totalBytes: Long) -> Unit,
    ) {
        val request = Request.Builder()
            .url(MODEL_DOWNLOAD_URL)
            .header("Accept", "application/octet-stream")
            .build()

        tempZipFile.parentFile?.mkdirs()
        if (tempZipFile.exists()) tempZipFile.delete()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("HTTP ${response.code}: ${response.message}")
            }
            val body = response.body ?: throw IOException("استجابة الخادم فارغة.")
            val totalLength = body.contentLength()
            var totalRead = 0L
            var lastEmittedMs = 0L

            body.byteStream().use { input ->
                FileOutputStream(tempZipFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        val count = input.read(buffer)
                        if (count == -1) break
                        output.write(buffer, 0, count)
                        totalRead += count
                        val now = System.currentTimeMillis()
                        if (now - lastEmittedMs >= 100L || (totalLength > 0 && totalRead >= totalLength)) {
                            lastEmittedMs = now
                            onProgress(totalRead, totalLength)
                        }
                    }
                    output.flush()
                }
            }
        }
    }

    private suspend fun extractZipSafely(
        zipFile: File,
        targetDir: File,
        onEntry: suspend (String) -> Unit,
    ): Int {
        val canonicalTarget = targetDir.canonicalFile
        var extracted = 0
        var lastEmit = 0L

        ZipInputStream(BufferedInputStream(FileInputStream(zipFile))).use { zis ->
            var entry = zis.nextEntry
            val buffer = ByteArray(16 * 1024)
            while (entry != null) {
                val rawName = entry.name
                val lower = rawName.lowercase()
                val outFile = File(canonicalTarget, rawName).canonicalFile

                // حماية كاملة من ثغرة Zip-Slip: نرفض أي مسار يخرج عن المجلد المستهدف
                val isInsideTarget = outFile.path == canonicalTarget.path ||
                    outFile.path.startsWith(canonicalTarget.path + File.separator)
                if (!isInsideTarget) {
                    throw SecurityException("مسار غير آمن داخل الأرشيف: $rawName")
                }

                // نستخرج فقط ملفات البيانات الآمنة (GLB / GLTF / BIN / JSON / MD / TXT / LICENSE) ولا نستخرج أي ملفات تنفيذية
                val isAllowedAsset = entry.isDirectory ||
                    lower.endsWith(".glb") ||
                    lower.endsWith(".gltf") ||
                    lower.endsWith(".bin") ||
                    lower.endsWith(".json") ||
                    lower.endsWith(".txt") ||
                    lower.endsWith(".md") ||
                    lower.endsWith("license")

                if (isAllowedAsset) {
                    if (entry.isDirectory) {
                        outFile.mkdirs()
                    } else {
                        outFile.parentFile?.mkdirs()
                        FileOutputStream(outFile).use { fos ->
                            while (true) {
                                val read = zis.read(buffer)
                                if (read == -1) break
                                fos.write(buffer, 0, read)
                            }
                            fos.flush()
                        }
                        extracted++
                        val now = System.currentTimeMillis()
                        if (now - lastEmit >= 120L) {
                            lastEmit = now
                            onEntry(outFile.name)
                        }
                    }
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }
        return extracted
    }

    private fun findGlbFile(root: File): File? {
        val glbFiles = root.walkTopDown()
            .filter { it.isFile && it.extension.equals("glb", ignoreCase = true) }
            .toList()
        if (glbFiles.isEmpty()) return null

        return glbFiles.firstOrNull { it.name.equals(PREFERRED_GLB_NAME, ignoreCase = true) }
            ?: glbFiles.firstOrNull { it.name.contains("muscle", ignoreCase = true) }
            ?: glbFiles.maxByOrNull { it.length() }
    }

    private fun findJsonFiles(root: File): List<File> =
        root.walkTopDown()
            .filter { it.isFile && it.extension.equals("json", ignoreCase = true) }
            .toList()

    /** التحقق من أن بداية الملف تحمل ترويسة GLB القياسية ("glTF"). */
    private fun hasValidGlbHeader(file: File): Boolean {
        if (!file.exists() || file.length() < 12L) return false
        return runCatching {
            FileInputStream(file).use { input ->
                val header = ByteArray(4)
                val read = input.read(header)
                read == 4 &&
                    header[0] == 'g'.code.toByte() &&
                    header[1] == 'l'.code.toByte() &&
                    header[2] == 'T'.code.toByte() &&
                    header[3] == 'F'.code.toByte()
            }
        }.getOrDefault(false)
    }

    private fun isNetworkAvailable(): Boolean {
        val cm = context.getSystemService(ConnectivityManager::class.java) ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun mapErrorToArabic(e: Exception): Pair<String, String> = when (e) {
        is UnknownHostException ->
            "تعذّر الوصول إلى خادم التنزيل." to "تأكد من اتصالك بالإنترنت وأن رابط GitHub غير محجوب ثم أعد المحاولة."
        is SocketTimeoutException ->
            "انتهت مهلة الاتصال أثناء تنزيل المجسم." to "سرعة الشبكة بطيئة أو انقطع الاتصال مؤقتاً. اضغط «أعد المحاولة»."
        is SecurityException ->
            "تم رفض الملف لأسباب أمنية." to (e.message ?: "مسار غير آمن داخل ملف ZIP.")
        else -> {
            val msg = e.message.orEmpty()
            when {
                msg.contains("HTTP 404") ->
                    "لم يُعثر على ملف المجسم في الرابط المحدد (404)." to msg
                msg.contains("ENOSPC", ignoreCase = true) || msg.contains("space", ignoreCase = true) ->
                    "المساحة المتاحة على الهاتف غير كافية لحفظ المجسم." to msg
                else ->
                    "تعذّر تنزيل أو فك ضغط المجسم." to msg.ifBlank { e::class.java.simpleName }
            }
        }
    }
}
