package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.ModelAssetState
import com.example.ui.theme.LocalContiplinePalette
import kotlin.math.roundToInt

/**
 * Matte Arabic download & extraction card for the original GitHub 3D model (human-muscle-rig.glb).
 */
@Composable
fun ModelDownloadCard(
    state: ModelAssetState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    sceneViewError: String? = null,
) {
    val palette = LocalContiplinePalette.current
    val hasError = state is ModelAssetState.Error || sceneViewError != null

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 440.dp)
            .padding(horizontal = 16.dp),
        color = palette.cardSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (hasError) palette.danger.copy(alpha = 0.6f) else palette.divider,
        ),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            when {
                sceneViewError != null -> {
                    Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = palette.danger, modifier = Modifier.size(30.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("تعذّر عرض المجسم ثلاثي الأبعاد", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary, textAlign = TextAlign.Center)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(sceneViewError, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary, textAlign = TextAlign.Center)
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onRetry,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = palette.limeAccent, contentColor = palette.textOnAccent),
                        modifier = Modifier.fillMaxWidth().testTag("retry_download_button"),
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("أعد المحاولة", fontWeight = FontWeight.Bold)
                    }
                }

                state is ModelAssetState.Checking -> {
                    Text("جارٍ فحص ذاكرة التطبيق...", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp)),
                        color = palette.limeAccent,
                        trackColor = palette.groupedRowSurface,
                    )
                }

                state is ModelAssetState.Downloading -> {
                    Icon(Icons.Rounded.CloudDownload, contentDescription = null, tint = palette.limeAccent, modifier = Modifier.size(30.dp))
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("تنزيل مجسم العضلات الأصلي 3D", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary, textAlign = TextAlign.Center)
                    Text("يُحمّل لمرة واحدة من GitHub ثم يعمل دون إنترنت.", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary, textAlign = TextAlign.Center)
                    Spacer(modifier = Modifier.height(12.dp))
                    if (state.progress >= 0f) {
                        LinearProgressIndicator(
                            progress = { state.progress },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(999.dp)),
                            color = palette.limeAccent,
                            trackColor = palette.groupedRowSurface,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${(state.progress * 100f).roundToInt()}%", style = MaterialTheme.typography.labelLarge, color = palette.limeAccent)
                            Text("${formatMb(state.bytesRead)} / ${formatMb(state.totalBytes)}", style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
                        }
                    } else {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(999.dp)),
                            color = palette.limeAccent,
                            trackColor = palette.groupedRowSurface,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(formatMb(state.bytesRead), style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
                    }
                }

                state is ModelAssetState.Extracting -> {
                    Text("جارٍ فك الضغط وحفظ المجسم محلياً...", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary, textAlign = TextAlign.Center)
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(999.dp)),
                        color = palette.limeAccent,
                        trackColor = palette.groupedRowSurface,
                    )
                    if (state.currentEntry.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(state.currentEntry, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }

                state is ModelAssetState.Error -> {
                    Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = palette.danger, modifier = Modifier.size(30.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(state.reasonArabic, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary, textAlign = TextAlign.Center)
                    if (state.technicalDetail.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(state.technicalDetail, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary, textAlign = TextAlign.Center)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onRetry,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = palette.limeAccent, contentColor = palette.textOnAccent),
                        modifier = Modifier.fillMaxWidth().testTag("retry_download_button"),
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("أعد المحاولة", fontWeight = FontWeight.Bold)
                    }
                }

                state is ModelAssetState.Ready -> Unit
            }
        }
    }
}

private fun formatMb(bytes: Long): String =
    String.format(java.util.Locale.US, "%.1f MB", bytes.toDouble() / (1024.0 * 1024.0))
