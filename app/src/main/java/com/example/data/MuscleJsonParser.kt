package com.example.data

import com.example.model.ParsedMuscleCatalog
import com.example.model.ParsedMuscleRecord
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * محلّل مرن لملف JSON المرفق مع حزمة human-muscle-rig لإضاءة العضلات وربط العُقد.
 * يدعم مختلف الصيغ الهرمية (مصفوفة سجلات، أو كائن يحتوي على muscles/structures/parts/nodes، أو خريطة مباشرة).
 */
object MuscleJsonParser {

    fun parseFromFiles(jsonFiles: List<File>): ParsedMuscleCatalog? {
        if (jsonFiles.isEmpty()) return null

        // نفضّل الملفات التي تحمل أسماء واضحة مثل muscles أو catalog أو anatomy أو metadata
        val rankedFiles = jsonFiles.sortedByDescending { file ->
            val name = file.name.lowercase()
            when {
                name.contains("muscle") -> 100
                name.contains("catalog") -> 90
                name.contains("anatom") -> 80
                name.contains("meta") -> 70
                name.contains("manifest") -> 60
                else -> 10
            }
        }

        val collectedRecords = mutableListOf<ParsedMuscleRecord>()
        var chosenFileName = rankedFiles.first().name

        for (file in rankedFiles) {
            val text = runCatching { file.readText(Charsets.UTF_8) }.getOrNull() ?: continue
            val records = runCatching { parseJsonText(text) }.getOrDefault(emptyList())
            if (records.isNotEmpty()) {
                if (collectedRecords.isEmpty()) {
                    chosenFileName = file.name
                }
                collectedRecords.addAll(records)
                if (collectedRecords.size >= 40) break
            }
        }

        if (collectedRecords.isEmpty()) return null

        val groupedNodes = mutableMapOf<String, MutableSet<String>>()
        val allMuscleNodes = mutableSetOf<String>()

        for (record in collectedRecords) {
            val combinedText = buildString {
                append(record.id).append(' ')
                append(record.displayName).append(' ')
                append(record.groupName).append(' ')
                append(record.meshNames.joinToString(" "))
            }
            val matchedGroupId = MuscleCatalog.matchGroupIdForText(combinedText)
            val candidateNames = buildSet {
                if (record.id.isNotBlank()) add(record.id)
                if (record.displayName.isNotBlank()) add(record.displayName)
                record.meshNames.forEach { if (it.isNotBlank()) add(it) }
            }
            allMuscleNodes.addAll(candidateNames)
            if (matchedGroupId != null) {
                groupedNodes.getOrPut(matchedGroupId) { mutableSetOf() }.addAll(candidateNames)
            }
        }

        return ParsedMuscleCatalog(
            sourceFileName = chosenFileName,
            records = collectedRecords,
            nodeNamesByMuscleGroup = groupedNodes,
            allMuscleMeshNames = allMuscleNodes,
        )
    }

    private fun parseJsonText(raw: String): List<ParsedMuscleRecord> {
        val trimmed = raw.trim()
        val result = mutableListOf<ParsedMuscleRecord>()
        when {
            trimmed.startsWith("[") -> {
                parseArray(JSONArray(trimmed), defaultGroup = "", out = result)
            }
            trimmed.startsWith("{") -> {
                val root = JSONObject(trimmed)
                val knownArrayKeys = listOf(
                    "muscles", "structures", "parts", "meshes", "nodes", "items", "entries", "catalog", "bodyParts"
                )
                var foundStructured = false
                for (key in knownArrayKeys) {
                    val value = root.opt(key)
                    if (value is JSONArray) {
                        parseArray(value, defaultGroup = key, out = result)
                        foundStructured = true
                    } else if (value is JSONObject) {
                        parseMapObject(value, defaultGroup = key, out = result)
                        foundStructured = true
                    }
                }
                if (!foundStructured) {
                    // خريطة عامة: قد تكون { "groupName": [ ... ] } أو { "nodeId": { ... } }
                    parseMapObject(root, defaultGroup = "", out = result)
                }
            }
        }
        return result
    }

    private fun parseArray(
        array: JSONArray,
        defaultGroup: String,
        out: MutableList<ParsedMuscleRecord>,
    ) {
        for (i in 0 until array.length()) {
            val item = array.opt(i) ?: continue
            when (item) {
                is JSONObject -> {
                    extractRecordFromObject(item, fallbackId = "", defaultGroup = defaultGroup)?.let {
                        out.add(it)
                    }
                }
                is String -> {
                    if (item.isNotBlank()) {
                        out.add(
                            ParsedMuscleRecord(
                                id = item,
                                displayName = item,
                                groupName = defaultGroup,
                                meshNames = listOf(item),
                            ),
                        )
                    }
                }
            }
        }
    }

    private fun parseMapObject(
        obj: JSONObject,
        defaultGroup: String,
        out: MutableList<ParsedMuscleRecord>,
    ) {
        val keys = obj.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val value = obj.opt(key) ?: continue
            when (value) {
                is JSONObject -> {
                    extractRecordFromObject(value, fallbackId = key, defaultGroup = defaultGroup)?.let {
                        out.add(it)
                    }
                }
                is JSONArray -> {
                    parseArray(value, defaultGroup = key, out = out)
                }
                is String -> {
                    if (looksAnatomical(key) || looksAnatomical(value)) {
                        out.add(
                            ParsedMuscleRecord(
                                id = key,
                                displayName = value,
                                groupName = defaultGroup,
                                meshNames = listOf(key),
                            ),
                        )
                    }
                }
            }
        }
    }

    private fun extractRecordFromObject(
        obj: JSONObject,
        fallbackId: String,
        defaultGroup: String,
    ): ParsedMuscleRecord? {
        val id = firstNonBlank(
            obj.optString("id"),
            obj.optString("mesh"),
            obj.optString("meshName"),
            obj.optString("node"),
            obj.optString("nodeName"),
            obj.optString("slug"),
            fallbackId,
        )
        val displayName = firstNonBlank(
            obj.optString("name"),
            obj.optString("label"),
            obj.optString("title"),
            obj.optString("taName"),
            obj.optString("terminologiaAnatomica"),
            id,
        )
        val groupName = firstNonBlank(
            obj.optString("group"),
            obj.optString("category"),
            obj.optString("region"),
            obj.optString("layer"),
            obj.optString("system"),
            obj.optString("type"),
            defaultGroup,
        )

        val meshNames = mutableListOf<String>()
        listOf("mesh", "meshName", "node", "nodeName", "objectName", "id").forEach { key ->
            val v = obj.optString(key)
            if (v.isNotBlank()) meshNames.add(v)
        }
        listOf("meshes", "nodes", "parts", "aliases", "sourceParts", "fmaIds").forEach { key ->
            val arr = obj.optJSONArray(key)
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val v = arr.optString(i)
                    if (v.isNotBlank()) meshNames.add(v)
                }
            }
        }

        // تجاهل العناصر العظمية البحتة عند توفر نوع صريح حتى تتركز الإضاءة على العضلات
        val typeLower = groupName.lowercase()
        val isExplicitNonMuscle = (typeLower == "bone" || typeLower == "bones" || typeLower == "skeleton")
        if (isExplicitNonMuscle || (id.isBlank() && displayName.isBlank())) {
            return null
        }

        return ParsedMuscleRecord(
            id = id.ifBlank { displayName },
            displayName = displayName.ifBlank { id },
            groupName = groupName,
            meshNames = meshNames.distinct(),
        )
    }

    private fun firstNonBlank(vararg values: String): String =
        values.firstOrNull { it.isNotBlank() && it != "null" } ?: ""

    private fun looksAnatomical(text: String): Boolean =
        MuscleCatalog.matchGroupIdForText(text) != null
}
