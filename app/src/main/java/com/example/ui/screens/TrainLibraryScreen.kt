package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ExerciseDatabase
import com.example.data.MuscleCatalog
import com.example.locales.AppLanguage
import com.example.model.CustomRoutine
import com.example.model.EquipmentType
import com.example.model.ExerciseDiscipline
import com.example.model.FitnessLevel
import com.example.ui.ContiplineUiState
import com.example.ui.components.ContiplineCard
import com.example.ui.theme.ContiplineThemes
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.LocalContiplinePalette

@Composable
fun TrainLibraryScreen(
    uiState: ContiplineUiState,
    onSearchChange: (String) -> Unit,
    onSelectDiscipline: (ExerciseDiscipline?) -> Unit,
    onSelectMuscle: (String?) -> Unit,
    onSelectEquipment: (EquipmentType?) -> Unit,
    onSelectDifficulty: (FitnessLevel?) -> Unit,
    onToggleFavoritesOnly: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenExercise: (String) -> Unit,
    onOpenRoutineBuilder: () -> Unit,
    onStartRoutine: (CustomRoutine) -> Unit,
    onDuplicateRoutine: (CustomRoutine) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalContiplinePalette.current
    val strings = LocalAppStrings.current
    val lang = uiState.snapshot.prefs.language
    val isAr = lang == AppLanguage.AR

    val filtered = remember(
        uiState.searchQuery,
        uiState.selectedDiscipline,
        uiState.selectedMuscleFilter,
        uiState.selectedEquipmentFilter,
        uiState.selectedDifficultyFilter,
        uiState.showFavoritesOnly,
        uiState.snapshot.favorites,
    ) {
        val q = uiState.searchQuery.trim().lowercase()
        ExerciseDatabase.all.filter { ex ->
            val matchQ = q.isEmpty() ||
                ex.nameEn.lowercase().contains(q) ||
                ex.nameAr.lowercase().contains(q) ||
                ex.primaryMuscleId.contains(q) ||
                ex.equipment.name.lowercase().contains(q)
            val matchDisc = uiState.selectedDiscipline == null || ex.discipline == uiState.selectedDiscipline
            val matchMuscle = uiState.selectedMuscleFilter == null || ex.primaryMuscleId == uiState.selectedMuscleFilter || uiState.selectedMuscleFilter in ex.secondaryMuscleIds
            val matchEq = uiState.selectedEquipmentFilter == null || ex.equipment == uiState.selectedEquipmentFilter
            val matchDiff = uiState.selectedDifficultyFilter == null || ex.difficulty == uiState.selectedDifficultyFilter
            val matchFav = !uiState.showFavoritesOnly || ex.id in uiState.snapshot.favorites
            matchQ && matchDisc && matchMuscle && matchEq && matchDiff && matchFav
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 140.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text(strings["library_title"], style = MaterialTheme.typography.headlineLarge, color = palette.textPrimary)
                    Text("${filtered.size} / ${ExerciseDatabase.all.size} • 6 Disciplines", style = MaterialTheme.typography.labelSmall, color = palette.primaryAccent)
                }
                OutlinedButton(
                    onClick = onOpenRoutineBuilder,
                    border = BorderStroke(1.dp, palette.primaryAccent),
                    modifier = Modifier.testTag("open_routine_builder_button"),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = palette.primaryAccent)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings["library_new_routine"], color = palette.primaryAccent, style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        // Custom Routines horizontal shelf
        if (uiState.snapshot.customRoutines.isNotEmpty()) {
            item {
                Text(strings["library_builders"], style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(uiState.snapshot.customRoutines, key = { it.id }) { rt ->
                        ContiplineCard(
                            modifier = Modifier.width(230.dp),
                            contentPadding = 12.dp,
                            accentBorder = true,
                        ) {
                            Text(rt.name, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary, maxLines = 1)
                            Text("${rt.exerciseIds.size} exercises • ${rt.focusLabel}", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    color = palette.primaryAccent,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.clickable { onStartRoutine(rt) },
                                ) {
                                    Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = androidx.compose.ui.graphics.Color(0xFF1A1410), modifier = Modifier.size(16.dp))
                                        Text(if (isAr) "ابدأ" else "Start", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = androidx.compose.ui.graphics.Color(0xFF1A1410))
                                    }
                                }
                                IconButton(onClick = { onDuplicateRoutine(rt) }) {
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = palette.textSecondary, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Search input
        item {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchChange,
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = palette.primaryAccent) },
                placeholder = { Text(strings["library_search"], style = MaterialTheme.typography.bodyMedium) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("library_search_input"),
            )
        }

        // Discipline & Favorites Filter Strip
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    SelectChip(strings["library_all"], uiState.selectedDiscipline == null && !uiState.showFavoritesOnly) {
                        onSelectDiscipline(null)
                        onSelectMuscle(null)
                        onSelectEquipment(null)
                        onSelectDifficulty(null)
                        if (uiState.showFavoritesOnly) onToggleFavoritesOnly()
                    }
                }
                item {
                    SelectChip(strings["library_favorites"], uiState.showFavoritesOnly) { onToggleFavoritesOnly() }
                }
                items(ExerciseDiscipline.entries) { d ->
                    SelectChip(if (isAr) d.labelAr else d.labelEn, uiState.selectedDiscipline == d) {
                        onSelectDiscipline(if (uiState.selectedDiscipline == d) null else d)
                    }
                }
            }
        }

        // Muscle Filter Strip
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(MuscleCatalog.allGroups, key = { it.id }) { m ->
                    val active = uiState.selectedMuscleFilter == m.id
                    val sigColor = ContiplineThemes.muscleColor(m.id)
                    Surface(
                        color = if (active) sigColor.copy(alpha = 0.28f) else palette.surfaceGlass,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (active) sigColor else palette.metallicBorder),
                        modifier = Modifier.clickable { onSelectMuscle(if (active) null else m.id) },
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(sigColor))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(if (isAr) m.nameAr else m.englishHint, style = MaterialTheme.typography.labelSmall, color = palette.textPrimary)
                        }
                    }
                }
            }
        }

        // Equipment & Difficulty compact row
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(EquipmentType.entries) { eq ->
                    SelectChip(if (isAr) eq.labelAr else eq.labelEn, uiState.selectedEquipmentFilter == eq) {
                        onSelectEquipment(if (uiState.selectedEquipmentFilter == eq) null else eq)
                    }
                }
                items(FitnessLevel.entries) { diff ->
                    SelectChip(if (isAr) diff.labelAr else diff.labelEn, uiState.selectedDifficultyFilter == diff) {
                        onSelectDifficulty(if (uiState.selectedDifficultyFilter == diff) null else diff)
                    }
                }
            }
        }

        // Exercise Cards
        items(filtered, key = { it.id }) { ex ->
            val isFav = ex.id in uiState.snapshot.favorites
            val muscleColor = ContiplineThemes.muscleColor(ex.primaryMuscleId)
            val muscleLabel = MuscleCatalog.findById(ex.primaryMuscleId)?.let { if (isAr) it.nameAr else it.englishHint } ?: ex.primaryMuscleId

            ContiplineCard(
                modifier = Modifier.clickable { onOpenExercise(ex.id) }.testTag("exercise_row_${ex.id}"),
                contentPadding = 12.dp,
            ) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp, 44.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(muscleColor),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(ex.localizedName(lang), style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "$muscleLabel • ${if (isAr) ex.equipment.labelAr else ex.equipment.labelEn} • ${if (isAr) ex.difficulty.labelAr else ex.difficulty.labelEn}",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary,
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "${ex.defaultSets} × ${ex.defaultReps} • ${ex.durationMin} min • ${ex.tempo}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = muscleColor,
                        )
                    }
                    IconButton(onClick = { onToggleFavorite(ex.id) }) {
                        Icon(
                            imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = null,
                            tint = if (isFav) palette.danger else palette.textSecondary,
                        )
                    }
                }
            }
        }
    }
}
