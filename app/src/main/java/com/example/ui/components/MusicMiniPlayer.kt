package com.example.ui.components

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
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.CustomMusicTrack
import com.example.services.MusicPlayerState
import com.example.ui.theme.LocalContiplinePalette

/**
 * Compact matte audio mini-player embedded directly inside ActiveWorkoutDialog.
 * Full controls: prev/play-pause/next, repeat/shuffle, volume slider, quick mute,
 * plus separate quick toggles for workout SFX and haptics.
 */
@Composable
fun WorkoutMusicMiniPlayer(
    tracks: List<CustomMusicTrack>,
    playerState: MusicPlayerState,
    musicVolume: Float,
    isMuted: Boolean,
    sfxEnabled: Boolean,
    hapticsEnabled: Boolean,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onToggleRepeat: () -> Unit,
    onToggleShuffle: () -> Unit,
    onToggleMute: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    onToggleSfx: () -> Unit,
    onToggleHaptics: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalContiplinePalette.current
    val currentTrack = tracks.firstOrNull { it.id == playerState.currentTrackId } ?: tracks.firstOrNull()

    MatteCard(modifier = modifier.fillMaxWidth(), padding = 12.dp) {
        // Header row: Track name + Quick Mute
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = palette.limeAccent.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = palette.limeAccent,
                        modifier = Modifier.padding(7.dp).size(18.dp),
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = currentTrack?.title ?: "لا توجد موسيقى مضافة بعد",
                        style = MaterialTheme.typography.titleSmall,
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = if (tracks.isEmpty()) "أضف مقاطع MP3/M4A/WAV من الإعدادات" else "قائمة التشغيل (${tracks.size})",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary,
                        maxLines = 1,
                    )
                }
            }

            IconButton(
                onClick = onToggleMute,
                modifier = Modifier.testTag("miniplayer_mute_button"),
            ) {
                Icon(
                    imageVector = if (isMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                    contentDescription = if (isMuted) "إلغاء الكتم" else "كتم سريع",
                    tint = if (isMuted) palette.signalOrange else palette.textPrimary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        if (tracks.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onToggleShuffle, modifier = Modifier.testTag("miniplayer_shuffle")) {
                    Icon(
                        Icons.Rounded.Shuffle,
                        contentDescription = "تشغيل عشوائي",
                        tint = if (playerState.shuffleEnabled) palette.limeAccent else palette.textSecondary,
                        modifier = Modifier.size(20.dp),
                    )
                }
                IconButton(onClick = onPrevious, modifier = Modifier.testTag("miniplayer_prev")) {
                    Icon(Icons.Rounded.SkipPrevious, contentDescription = "المقطع السابق", tint = palette.textPrimary, modifier = Modifier.size(22.dp))
                }
                Surface(color = palette.limeAccent, shape = RoundedCornerShape(999.dp)) {
                    IconButton(onClick = onPlayPause, modifier = Modifier.testTag("miniplayer_play_pause")) {
                        Icon(
                            imageVector = if (playerState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (playerState.isPlaying) "إيقاف مؤقت" else "تشغيل",
                            tint = palette.textOnAccent,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
                IconButton(onClick = onNext, modifier = Modifier.testTag("miniplayer_next")) {
                    Icon(Icons.Rounded.SkipNext, contentDescription = "المقطع التالي", tint = palette.textPrimary, modifier = Modifier.size(22.dp))
                }
                IconButton(onClick = onToggleRepeat, modifier = Modifier.testTag("miniplayer_repeat")) {
                    Icon(
                        Icons.Rounded.Repeat,
                        contentDescription = "تكرار المقطع",
                        tint = if (playerState.repeatEnabled) palette.limeAccent else palette.textSecondary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("${(if (isMuted) 0 else (musicVolume * 100).toInt())}%", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                Spacer(modifier = Modifier.width(8.dp))
                Slider(
                    value = if (isMuted) 0f else musicVolume,
                    onValueChange = onVolumeChange,
                    modifier = Modifier.weight(1f).height(28.dp),
                    colors = SliderDefaults.colors(
                        thumbColor = palette.limeAccent,
                        activeTrackColor = palette.limeAccent,
                        inactiveTrackColor = palette.groupedRowSurface,
                    ),
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        // Separate quick toggles for SFX and Haptics
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PillChip(
                label = if (sfxEnabled) "المؤثرات: مفعّل" else "المؤثرات: متوقف",
                selected = sfxEnabled,
                modifier = Modifier.weight(1f).testTag("miniplayer_toggle_sfx"),
                onClick = onToggleSfx,
            )
            PillChip(
                label = if (hapticsEnabled) "الاهتزاز: مفعّل" else "الاهتزاز: متوقف",
                selected = hapticsEnabled,
                modifier = Modifier.weight(1f).testTag("miniplayer_toggle_haptics"),
                onClick = onToggleHaptics,
            )
        }
    }
}
