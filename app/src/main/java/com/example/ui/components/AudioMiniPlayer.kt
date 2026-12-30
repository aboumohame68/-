package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.locales.AppLanguage
import com.example.model.AudioChannel
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.LocalContiplinePalette

@Composable
fun PersistentAudioMiniPlayer(
    channel: AudioChannel,
    language: AppLanguage,
    isPlaying: Boolean,
    isMuted: Boolean,
    progress: Float,
    onTogglePlay: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onToggleMute: () -> Unit,
    onOpenDrawer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalContiplinePalette.current
    val isAr = language == AppLanguage.AR

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .clickable { onOpenDrawer() }
            .testTag("audio_mini_player"),
        color = palette.surfaceElevated.copy(alpha = 0.94f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, palette.metallicBorder),
        tonalElevation = 6.dp,
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.GraphicEq,
                    contentDescription = null,
                    tint = if (isPlaying && !isMuted) palette.primaryAccent else palette.textSecondary,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isAr) channel.titleAr else channel.titleEn,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary,
                        maxLines = 1,
                    )
                    Text(
                        text = if (isAr) channel.subtitleAr else channel.subtitleEn,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary,
                        maxLines = 1,
                    )
                }
                IconButton(onClick = onPrev) {
                    Icon(Icons.Rounded.SkipPrevious, contentDescription = null, tint = palette.textPrimary, modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = onTogglePlay, modifier = Modifier.testTag("audio_play_pause_button")) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = palette.primaryAccent,
                        modifier = Modifier.size(24.dp),
                    )
                }
                IconButton(onClick = onNext) {
                    Icon(Icons.Rounded.SkipNext, contentDescription = null, tint = palette.textPrimary, modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = onToggleMute) {
                    Icon(
                        imageVector = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = null,
                        tint = if (isMuted) palette.textSecondary else palette.textPrimary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            LinearProgressIndicator(
                progress = { if (isPlaying) progress else 0f },
                modifier = Modifier.fillMaxWidth().height(2.5.dp),
                color = palette.primaryAccent,
                trackColor = palette.metallicBorder.copy(alpha = 0.28f),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioPlayerDrawerSheet(
    channels: List<AudioChannel>,
    currentIndex: Int,
    language: AppLanguage,
    isPlaying: Boolean,
    volume: Float,
    loop: Boolean,
    autoDuck: Boolean,
    onSelectChannel: (Int) -> Unit,
    onTogglePlay: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    onToggleLoop: () -> Unit,
    onToggleAutoDuck: () -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = LocalContiplinePalette.current
    val strings = LocalAppStrings.current
    val isAr = language == AppLanguage.AR

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = palette.surfaceElevated,
        contentColor = palette.textPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(strings["audio_title"], style = MaterialTheme.typography.headlineSmall, color = palette.textPrimary)
                IconButton(onClick = onTogglePlay) {
                    Icon(if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null, tint = palette.primaryAccent)
                }
            }

            channels.forEachIndexed { idx, ch ->
                val selected = idx == currentIndex
                Surface(
                    color = if (selected) palette.primaryAccent.copy(alpha = 0.24f) else palette.surfaceGlass,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(if (selected) 1.4.dp else 1.dp, if (selected) palette.primaryAccent else palette.metallicBorder),
                    modifier = Modifier.fillMaxWidth().clickable { onSelectChannel(idx) },
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(if (isAr) ch.titleAr else ch.titleEn, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                            Text(
                                text = "${if (isAr) ch.subtitleAr else ch.subtitleEn}${if (ch.streamUrlPlaceholder.isNotBlank()) " • ${ch.streamUrlPlaceholder}" else ""}",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary,
                            )
                        }
                        if (selected && isPlaying) {
                            Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = palette.primaryAccent)
                        }
                    }
                }
            }

            Text("Volume: ${(volume * 100).toInt()}%", style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
            Slider(value = volume, onValueChange = onVolumeChange, colors = SliderDefaults.colors(thumbColor = palette.primaryAccent, activeTrackColor = palette.primaryAccent))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Repeat, contentDescription = null, tint = palette.primaryAccent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Loop Channel", style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary)
                }
                Switch(checked = loop, onCheckedChange = { onToggleLoop() }, colors = SwitchDefaults.colors(checkedTrackColor = palette.primaryAccent))
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(strings["audio_ducking"], style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary, modifier = Modifier.weight(1f))
                Switch(checked = autoDuck, onCheckedChange = { onToggleAutoDuck() }, colors = SwitchDefaults.colors(checkedTrackColor = palette.primaryAccent))
            }
        }
    }
}
