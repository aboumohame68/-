package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.ExerciseDatabase
import com.example.data.WorkoutGenerator
import com.example.model.BodyPartCategory
import com.example.model.InjuryArea
import com.example.ui.ContiplineUiState
import com.example.ui.components.MatteCard
import com.example.ui.components.PillChip
import com.example.ui.components.StatusDot
import com.example.ui.theme.ContiplineThemes
import com.example.ui.theme.LocalContiplinePalette

@Composable
fun TrainLibraryScreen(
    uiState: ContiplineUiState,
    onSearchChange: (String) -> Unit,
    onSelectCategory: (BodyPartCategory?) -> Unit,
    onToggleFavoritesOnly: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenExercise: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalContiplinePalette.current
    val activeInjuries = uiState.snapshot.profile.injuries - InjuryArea.NONE
    val filtered = ExerciseDatabase.all.filter { ex ->
        val matchesQuery = uiState.searchQuery.isBlank() ||
            ex.nameAr.contains(uiState.searchQuery, ignoreCase = true) ||
            WorkoutGenerator.muscleNameAr(ex.primaryMuscleId).contains(uiState.searchQuery, ignoreCase = true)
        val matchesCat = uiState.selectedCategory == null || ex.bodyPart == uiState.selectedCategory
        val matchesFav = !uiState.showFavoritesOnly || ex.id in uiState.snapshot.favorites
        matchesQuery && matchesCat && matchesFav
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column {
            Text("مكتبة التمارين", style = MaterialTheme.typography.headlineLarge, color = palette.textPrimary)
            Text(
                text = "${filtered.size} تمرين بوزن الجسم فقط — بدون أي معدات",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary,
            )
        }

        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = onSearchChange,
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = palette.textSecondary) },
            placeholder = { Text("ابحث عن تمرين أو عضلة...", color = palette.textSecondary) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = palette.limeAccent,
                unfocusedBorderColor = palette.divider,
                focusedContainerColor = palette.cardSurface,
                unfocusedContainerColor = palette.cardSurface,
                focusedTextColor = palette.textPrimary,
                unfocusedTextColor = palette.textPrimary,
            ),
            modifier = Modifier.fillMaxWidth().testTag("library_search_input"),
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                PillChip("الكل", uiState.selectedCategory == null && !uiState.showFavoritesOnly) {
                    onSelectCategory(null)
                    if (uiState.showFavoritesOnly) onToggleFavoritesOnly()
                }
            }
            item {
                PillChip("المفضلة", uiState.showFavoritesOnly) { onToggleFavoritesOnly() }
            }
            items(BodyPartCategory.entries) { cat ->
                PillChip(cat.labelAr, uiState.selectedCategory == cat) {
                    onSelectCategory(if (uiState.selectedCategory == cat) null else cat)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 20.dp),
        ) {
            items(filtered, key = { it.id }) { ex ->
                val isFav = ex.id in uiState.snapshot.favorites
                val needsCaution = activeInjuries.isNotEmpty() && ex.contraindicatedInjuries.any { it in activeInjuries }
                val targetStr = if (ex.isTimed) "${ex.defaultRepsOrSeconds} ث" else "${ex.defaultRepsOrSeconds} تكرار"

                MatteCard(
                    padding = 14.dp,
                    onClick = { onOpenExercise(ex.id) },
                    modifier = Modifier.testTag("exercise_card_${ex.id}"),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                StatusDot(ContiplineThemes.muscleColor(ex.primaryMuscleId))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(ex.nameAr, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                TagPill(WorkoutGenerator.muscleNameAr(ex.primaryMuscleId))
                                TagPill(ex.difficulty.labelAr)
                                TagPill("${ex.defaultSets} × $targetStr")
                            }
                            if (needsCaution) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = palette.warning, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("يتوفر بديل آمن لإصابتك", style = MaterialTheme.typography.labelSmall, color = palette.warning)
                                }
                            }
                        }

                        IconButton(onClick = { onToggleFavorite(ex.id) }) {
                            Icon(
                                imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = "مفضلة",
                                tint = if (isFav) palette.signalOrange else palette.textSecondary,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TagPill(label: String) {
    val palette = LocalContiplinePalette.current
    Surface(
        color = palette.groupedRowSurface,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, palette.divider),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = palette.textSecondary,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}
