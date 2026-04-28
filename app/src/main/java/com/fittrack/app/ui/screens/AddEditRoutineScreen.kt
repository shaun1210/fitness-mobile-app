package com.fittrack.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.fittrack.app.data.ExerciseCatalog
import com.fittrack.app.data.entity.Exercise
import com.fittrack.app.data.entity.Routine
import com.fittrack.app.viewmodel.RoutineViewModel

val DAYS_OF_WEEK = listOf("MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditRoutineScreen(
    navController: NavController,
    routineId: Int,
    viewModel: RoutineViewModel = viewModel()
) {
    var name by remember { mutableStateOf("") }
    var selectedDays by remember { mutableStateOf(setOf<String>()) }
    var exercises by remember { mutableStateOf(listOf<Exercise>()) }

    var isLoaded by remember { mutableStateOf(false) }

    LaunchedEffect(routineId) {
        if (routineId != -1) {
            val r = viewModel.getRoutineById(routineId)
            r?.let {
                name = it.name
                selectedDays = it.assignedDays.split(",").filter { d -> d.isNotBlank() }.toSet()
            }
            viewModel.getExercisesForRoutine(routineId).collect { ex ->
                exercises = ex
                isLoaded = true
            }
        } else {
            isLoaded = true
        }
    }

    if (!isLoaded) return

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (routineId == -1) "New Routine" else "Edit Routine") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(onClick = {
                        val routine = Routine(
                            id = if (routineId == -1) 0 else routineId,
                            name = name.ifBlank { "Unnamed Routine" },
                            assignedDays = selectedDays.joinToString(",")
                        )
                        viewModel.saveRoutineWithExercises(routine, exercises)
                        navController.popBackStack()
                    }) {
                        Text("Save", color = MaterialTheme.colorScheme.primary)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Routine Name") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))
            Text("Assigned Days", style = MaterialTheme.typography.titleSmall)

            // Day chips
            Column(modifier = Modifier.fillMaxWidth()) {
                val chunks = DAYS_OF_WEEK.chunked(4)
                chunks.forEach { chunk ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        chunk.forEach { day ->
                            FilterChip(
                                selected = selectedDays.contains(day),
                                onClick = {
                                    selectedDays = if (selectedDays.contains(day)) {
                                        selectedDays - day
                                    } else {
                                        selectedDays + day
                                    }
                                },
                                label = { Text(day.take(3)) }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── Exercise header + Add from Catalog button ───
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Exercises", style = MaterialTheme.typography.titleMedium)

                // Show the catalog dropdown
                var showCatalogDialog by remember { mutableStateOf(false) }
                Button(onClick = { showCatalogDialog = true }) {
                    Text("+ Add Exercise")
                }

                if (showCatalogDialog) {
                    ExerciseCatalogDialog(
                        onDismiss = { showCatalogDialog = false },
                        onExerciseSelected = { catalogExercise ->
                            exercises = exercises + Exercise(
                                routineId = if (routineId == -1) 0 else routineId,
                                name = catalogExercise.name,
                                sets = catalogExercise.defaultSets,
                                reps = catalogExercise.defaultReps,
                                orderIndex = exercises.size
                            )
                            showCatalogDialog = false
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // ── Exercise list ───────────────────────────────
            LazyColumn(modifier = Modifier.weight(1f)) {
                itemsIndexed(exercises) { index, exercise ->
                    ExerciseEditItem(
                        exercise = exercise,
                        onUpdate = { updated ->
                            exercises = exercises.toMutableList().apply { set(index, updated) }
                        },
                        onDelete = {
                            exercises = exercises.toMutableList().apply { removeAt(index) }
                        }
                    )
                }
            }
        }
    }
}

// ── Exercise Catalog Dialog ─────────────────────────────────
@Composable
fun ExerciseCatalogDialog(
    onDismiss: () -> Unit,
    onExerciseSelected: (com.fittrack.app.data.CatalogExercise) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var expandedCategory by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Choose Exercise") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp)
            ) {
                // Search field
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search exercises...") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))

                if (searchQuery.isNotBlank()) {
                    // ── Search results mode ─────────────────
                    val results = ExerciseCatalog.searchExercises(searchQuery)
                    LazyColumn {
                        itemsIndexed(results) { _, catalogExercise ->
                            ListItem(
                                headlineContent = { Text(catalogExercise.name) },
                                supportingContent = {
                                    Text(
                                        "${catalogExercise.category} • ${catalogExercise.defaultSets}×${catalogExercise.defaultReps}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                },
                                modifier = Modifier.clickable {
                                    onExerciseSelected(catalogExercise)
                                }
                            )
                        }
                    }
                } else {
                    // ── Category dropdown mode ──────────────
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        ExerciseCatalog.categories.forEach { category ->
                            val isExpanded = expandedCategory == category
                            val exercisesInCategory = ExerciseCatalog.getExercisesByCategory(category)

                            // Category header
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp)
                                    .clickable {
                                        expandedCategory = if (isExpanded) null else category
                                    },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isExpanded)
                                        MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = category,
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        Text(
                                            text = "${exercisesInCategory.size} exercises",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(
                                        imageVector = if (isExpanded) Icons.Filled.KeyboardArrowUp
                                        else Icons.Filled.KeyboardArrowDown,
                                        contentDescription = if (isExpanded) "Collapse" else "Expand"
                                    )
                                }
                            }

                            // Exercises under this category
                            if (isExpanded) {
                                exercisesInCategory.forEach { catalogExercise ->
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 16.dp, top = 2.dp, bottom = 2.dp)
                                            .clickable { onExerciseSelected(catalogExercise) },
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surface
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = catalogExercise.name,
                                                style = MaterialTheme.typography.bodyMedium,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = "${catalogExercise.defaultSets}×${catalogExercise.defaultReps}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun ExerciseEditItem(
    exercise: Exercise,
    onUpdate: (Exercise) -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = exercise.name,
                    onValueChange = { onUpdate(exercise.copy(name = it)) },
                    label = { Text("Exercise Name") },
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = exercise.sets.toString(),
                    onValueChange = { onUpdate(exercise.copy(sets = it.toIntOrNull() ?: 0)) },
                    label = { Text("Sets") },
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = exercise.reps.toString(),
                    onValueChange = { onUpdate(exercise.copy(reps = it.toIntOrNull() ?: 0)) },
                    label = { Text("Reps") },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
