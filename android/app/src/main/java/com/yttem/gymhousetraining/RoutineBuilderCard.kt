package com.yttem.gymhousetraining

import java.util.UUID
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.window.Dialog
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

/**
 * Routine editor. Unsaved changes remain local to this screen; saved versions are persisted through the ViewModel.
 * Exercise identity is stable while editing or reordering within the current draft.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RoutineBuilderCard(
    viewModel: RoutineViewModel,
    workoutSessionViewModel: WorkoutSessionViewModel,
    currentLocation: String,
    initialTemplateId: String? = null
) {
    val persistedState by viewModel.uiState.collectAsStateWithLifecycle()
    var routineId by remember { mutableStateOf("routine-${UUID.randomUUID()}") }
    var isEditingSavedRoutine by remember { mutableStateOf(false) }
    var loadedVersionId by remember { mutableStateOf<String?>(null) }
    var savedVersionDays by remember { mutableStateOf<List<RoutineDay>>(emptyList()) }
    var savedVersionName by remember { mutableStateOf("Mi rutina") }
    var routineName by remember { mutableStateOf("Mi rutina") }
    var mode by remember { mutableStateOf(RoutineMode.PERSONAL) }
    var fidelity by remember { mutableStateOf(RoutineFidelity.FAITHFUL) }
    var professionalSource by remember { mutableStateOf("") }
    var exerciseName by remember { mutableStateOf("") }
    var selectedCatalogExerciseId by remember { mutableStateOf<String?>(null) }
    var setsText by remember { mutableStateOf("3") }
    var repsText by remember { mutableStateOf("8-12") }
    var restText by remember { mutableStateOf("90") }
    var selectedDayIndex by remember { mutableStateOf(0) }
    var editingExerciseId by remember { mutableStateOf<String?>(null) }
    var entryError by remember { mutableStateOf<String?>(null) }
    var showExerciseLibrary by remember { mutableStateOf(false) }
    val days = remember {
        mutableStateListOf(RoutineDay(id = "day-1", label = "Sesión A", exercises = emptyList()))
    }

    LaunchedEffect(initialTemplateId) {
        val template = StarterRoutineTemplates.firstOrNull { it.id == initialTemplateId } ?: return@LaunchedEffect
        routineId = "routine-${UUID.randomUUID()}"
        isEditingSavedRoutine = false
        loadedVersionId = null
        savedVersionDays = emptyList()
        savedVersionName = template.name
        routineName = template.name
        mode = RoutineMode.APP_PROPOSAL
        fidelity = RoutineFidelity.FAITHFUL
        professionalSource = ""
        days.clear()
        days.addAll(template.days)
        selectedDayIndex = 0
        editingExerciseId = null
        exerciseName = ""
        selectedCatalogExerciseId = null
        setsText = "3"
        repsText = "8-12"
        restText = "90"
        entryError = null
    }

    LaunchedEffect(persistedState.loadedVersion) {
        val loaded = persistedState.loadedVersion ?: return@LaunchedEffect
        routineId = loaded.routineId
        loadedVersionId = loaded.versionId ?: persistedState.loadedVersionId
        savedVersionDays = loaded.days
        savedVersionName = persistedState.routines.firstOrNull { it.id == loaded.routineId }?.name ?: routineName
        routineName = savedVersionName
        mode = loaded.mode
        fidelity = loaded.fidelity
        professionalSource = loaded.professionalSource.orEmpty()
        days.clear()
        days.addAll(loaded.days)
        selectedDayIndex = 0
        isEditingSavedRoutine = true
        editingExerciseId = null
        exerciseName = ""
        selectedCatalogExerciseId = null
        setsText = "3"
        repsText = "8-12"
        restText = "90"
        entryError = null
        viewModel.clearLoadedVersion()
    }

    fun clearEditor() {
        editingExerciseId = null
        exerciseName = ""
        selectedCatalogExerciseId = null
        setsText = "3"
        repsText = "8-12"
        restText = "90"
        entryError = null
    }

    LaunchedEffect(persistedState.savedVersion) {
        val saved = persistedState.savedVersion ?: return@LaunchedEffect
        loadedVersionId = saved.versionId
        savedVersionDays = saved.days
        savedVersionName = routineName
        routineId = saved.routineId
        isEditingSavedRoutine = true
    }

    fun editExercise(dayIndex: Int, exercise: RoutineExercise) {
        selectedDayIndex = dayIndex
        editingExerciseId = exercise.id
        exerciseName = exercise.exerciseId.replace("-", " ")
        selectedCatalogExerciseId = exercise.exerciseId
        setsText = exercise.sets?.toString().orEmpty()
        repsText = when {
            exercise.repsMin == null -> ""
            exercise.repsMax == null || exercise.repsMin == exercise.repsMax -> exercise.repsMin.toString()
            else -> "${exercise.repsMin}-${exercise.repsMax}"
        }
        restText = exercise.restSeconds?.toString().orEmpty()
        entryError = null
    }

    Card(
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomEnd = 4.dp, bottomStart = 20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("CONSTRUYE TU PLAN", style = MaterialTheme.typography.labelMedium, color = TempleTokens.action)
            Text("Mis rutinas", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("Crea tu propio programa o registra uno que te haya indicado un profesional.")
            OutlinedTextField(
                value = routineName,
                onValueChange = { routineName = it },
                label = { Text("Nombre de la rutina") },
                modifier = Modifier.fillMaxWidth().testTag("routine_name"),
                singleLine = true
            )
            Text("¿Cómo quieres crearla?", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = mode == RoutineMode.PERSONAL,
                        onClick = { mode = RoutineMode.PERSONAL },
                        label = { Text("Personal") }
                    )
                    FilterChip(
                        selected = mode == RoutineMode.APP_PROPOSAL,
                        onClick = { mode = RoutineMode.APP_PROPOSAL },
                        label = { Text("Adaptada") }
                    )
                }
                FilterChip(
                    selected = mode == RoutineMode.PROFESSIONAL,
                    onClick = { mode = RoutineMode.PROFESSIONAL },
                    label = { Text("Indicada por profesional") }
                )
            }
            if (mode == RoutineMode.APP_PROPOSAL) {
                Text(
                    "El generador automático tendrá en cuenta tus objetivos, gustos, disponibilidad y equipamiento. En esta primera versión puedes preparar el borrador manualmente; la generación adaptativa llegará en una fase posterior.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (mode == RoutineMode.PROFESSIONAL) {
                Text(
                    "La aplicación conservará los parámetros que introduzcas. No valida la prescripción.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = professionalSource,
                    onValueChange = { professionalSource = it },
                    label = { Text("Profesional o referencia (opcional)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Text("Fidelidad de la rutina", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = fidelity == RoutineFidelity.FAITHFUL,
                        onClick = { fidelity = RoutineFidelity.FAITHFUL },
                        label = { Text("Fiel") }
                    )
                    FilterChip(
                        selected = fidelity == RoutineFidelity.AUTHORIZED_LOGISTICS,
                        onClick = { fidelity = RoutineFidelity.AUTHORIZED_LOGISTICS },
                        label = { Text("Alternativas autorizadas") }
                    )
                }
                if (fidelity == RoutineFidelity.AUTHORIZED_LOGISTICS) {
                    Text(
                        "Las alternativas deberán registrarse ejercicio por ejercicio. Esta pantalla todavía no permite añadirlas.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Text("Sesiones", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                days.forEachIndexed { index, day ->
                    FilterChip(
                        selected = selectedDayIndex == index,
                        onClick = { selectedDayIndex = index; clearEditor() },
                        label = { Text(day.label) }
                    )
                }
                FilterChip(
                    selected = false,
                    onClick = {
                        val index = days.size
                        val label = "Sesión ${('A'.code + index).toChar()}"
                        days.add(RoutineDay("day-${UUID.randomUUID()}", label, emptyList()))
                        selectedDayIndex = index
                        clearEditor()
                                    },
                    label = { Text("+ Sesión") }
                )
            }

            val savedVersionId = loadedVersionId
            if (isEditingSavedRoutine && savedVersionId != null) {
                val selectedDay = savedVersionDays.getOrNull(selectedDayIndex)
                OutlinedButton(
                    onClick = {
                        selectedDay?.let {
                            workoutSessionViewModel.startRoutineSession(
                                routineName = savedVersionName,
                                routineId = routineId,
                                versionId = savedVersionId,
                                day = it,
                                locationName = currentLocation
                            )
                        }
                    },
                    enabled = selectedDay?.exercises?.isNotEmpty() == true,
                    modifier = Modifier.fillMaxWidth().testTag("routine_start_selected_session"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Iniciar ${selectedDay?.label ?: "sesión"} en FORJA")
                }
                Text(
                    "Se iniciará con los ejercicios y objetivos guardados en esta versión. Los cambios posteriores en la rutina no modificarán esta sesión.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            OutlinedButton(
                onClick = { showExerciseLibrary = true },
                modifier = Modifier.fillMaxWidth().testTag("routine_open_exercise_library")
            ) { Text("Explorar biblioteca de ejercicios") }
            OutlinedTextField(
                value = exerciseName,
                onValueChange = { exerciseName = it; selectedCatalogExerciseId = null; entryError = null },
                label = { Text("Ejercicio o variante") },
                modifier = Modifier.fillMaxWidth().testTag("routine_exercise_name"),
                singleLine = true
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = setsText,
                    onValueChange = { setsText = it; entryError = null },
                    label = { Text("Series") },
                    modifier = Modifier.weight(1f).testTag("routine_sets"),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = repsText,
                    onValueChange = { repsText = it; entryError = null },
                    label = { Text("Reps (8–12)") },
                    modifier = Modifier.weight(2f).testTag("routine_reps"),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            }
            OutlinedTextField(
                value = restText,
                onValueChange = { restText = it; entryError = null },
                label = { Text("Descanso en segundos (opcional)") },
                modifier = Modifier.fillMaxWidth().testTag("routine_rest_seconds"),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )
            Button(
                onClick = {
                    val reps = repsText.split("-", "–").map { it.trim().toIntOrNull() }
                    val repsAreOrdered = reps.size == 1 ||
                        (reps.size == 2 && reps[0] != null && reps[1] != null && reps[0]!! <= reps[1]!!)
                    val validReps = reps.size in 1..2 && reps.all { it != null && it in 1..999 } && repsAreOrdered
                    val validSets = setsText.isBlank() || setsText.toIntOrNull()?.let { it in 1..50 } == true
                    val validRest = restText.isBlank() || restText.toIntOrNull()?.let { it in 0..600 } == true
                    val sets = setsText.toIntOrNull()?.takeIf { it > 0 }
                    if (exerciseName.isNotBlank() && validReps && validSets && validRest) {
                        entryError = null
                        val current = days[selectedDayIndex]
                        val updated = if (editingExerciseId == null) {
                            current.exercises + RoutineExercise(
                                id = "exercise-${UUID.randomUUID()}",
                                exerciseId = selectedCatalogExerciseId ?: exerciseName.trim().lowercase().replace(" ", "-"),
                                sets = sets,
                                repsMin = reps[0],
                                repsMax = reps.getOrNull(1) ?: reps[0],
                                restSeconds = restText.toIntOrNull()?.takeIf { it >= 0 }
                            )
                        } else {
                            current.exercises.map { existing ->
                                if (existing.id == editingExerciseId) existing.copy(
                                    exerciseId = selectedCatalogExerciseId ?: exerciseName.trim().lowercase().replace(" ", "-"),
                                    sets = sets,
                                    repsMin = reps[0],
                                    repsMax = reps.getOrNull(1) ?: reps[0],
                                    restSeconds = restText.toIntOrNull()?.takeIf { it >= 0 }
                                ) else existing
                            }
                        }
                        days[selectedDayIndex] = current.copy(exercises = updated)
                        clearEditor()
                                    } else {
                        entryError = "Revisa los datos: series 1–50, repeticiones 1–999 y descanso 0–600 segundos."
                    }
                },
                modifier = Modifier.fillMaxWidth().testTag("routine_add_exercise"),
                enabled = exerciseName.isNotBlank()
            ) { Text(if (editingExerciseId == null) "Añadir ejercicio a ${days[selectedDayIndex].label}" else "Actualizar ejercicio") }
            if (editingExerciseId != null) {
                OutlinedButton(onClick = { clearEditor() }, modifier = Modifier.fillMaxWidth()) { Text("Cancelar edición") }
            }
            entryError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }

            val exerciseCount = days.sumOf { it.exercises.size }
            val sessionCount = days.size
            val sessionLabel = if (sessionCount == 1) "sesión" else "sesiones"
            val exerciseLabel = if (exerciseCount == 1) "ejercicio" else "ejercicios"
            val exerciseVerb = if (exerciseCount == 1) "añadido" else "añadidos"
            Text("$sessionCount $sessionLabel · $exerciseCount $exerciseLabel $exerciseVerb", fontWeight = FontWeight.Medium)
            days.forEachIndexed { dayIndex, day ->
                if (day.exercises.isNotEmpty()) {
                    Text(day.label, style = MaterialTheme.typography.labelLarge)
                    day.exercises.forEachIndexed { exerciseIndex, exercise ->
                        Column(
                            modifier = Modifier.fillMaxWidth().testTag("routine_exercise_row_${dayIndex}_${exerciseIndex}"),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                "• ${exercise.exerciseId.replace("-", " ")}: ${exercise.sets ?: "—"} series · ${exercise.repsMin ?: "—"}-${exercise.repsMax ?: "—"} rep. · descanso ${exercise.restSeconds?.let { "$it s" } ?: "sin definir"}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                OutlinedButton(
                                    onClick = { editExercise(dayIndex, exercise) },
                                    modifier = Modifier.testTag("routine_edit_exercise_${dayIndex}_${exerciseIndex}")
                                ) { Text("Editar") }
                                OutlinedButton(
                                    onClick = {
                                        if (exerciseIndex > 0) {
                                            val reordered = day.exercises.toMutableList()
                                            val item = reordered.removeAt(exerciseIndex)
                                            reordered.add(exerciseIndex - 1, item)
                                            days[dayIndex] = day.copy(exercises = reordered)
                                                                            }
                                    },
                                    enabled = exerciseIndex > 0,
                                    modifier = Modifier.testTag("routine_move_up_${dayIndex}_${exerciseIndex}")
                                ) { Text("Subir") }
                                OutlinedButton(
                                    onClick = {
                                        if (exerciseIndex < day.exercises.lastIndex) {
                                            val reordered = day.exercises.toMutableList()
                                            val item = reordered.removeAt(exerciseIndex)
                                            reordered.add(exerciseIndex + 1, item)
                                            days[dayIndex] = day.copy(exercises = reordered)
                                                                            }
                                    },
                                    enabled = exerciseIndex < day.exercises.lastIndex,
                                    modifier = Modifier.testTag("routine_move_down_${dayIndex}_${exerciseIndex}")
                                ) { Text("Bajar") }
                                OutlinedButton(
                                    onClick = {
                                        days[dayIndex] = day.copy(exercises = day.exercises.filterNot { it.id == exercise.id })
                                        if (editingExerciseId == exercise.id) clearEditor()
                                                                    },
                                    modifier = Modifier.testTag("routine_delete_exercise_${dayIndex}_${exerciseIndex}")
                                ) { Text("Eliminar") }
                            }
                        }
                    }
                }
            }
            Button(
                onClick = {
                    val snapshot = RoutineVersion(
                        routineId = routineId,
                        version = 1,
                        mode = mode,
                        fidelity = if (mode == RoutineMode.PROFESSIONAL) fidelity else RoutineFidelity.FAITHFUL,
                        professionalSource = professionalSource.takeIf { mode == RoutineMode.PROFESSIONAL && it.isNotBlank() },
                        days = days.toList()
                    )
                    viewModel.saveRoutine(routineName.trim(), snapshot)
                },
                modifier = Modifier.fillMaxWidth().testTag("routine_save_draft"),
                enabled = routineName.isNotBlank() && exerciseCount > 0 && editingExerciseId == null && !persistedState.isSaving
            ) { Text(if (isEditingSavedRoutine) "Guardar nueva versión" else "Guardar borrador") }
            if (persistedState.isSaving) {
                Text("Guardando rutina…", style = MaterialTheme.typography.bodySmall)
            }
            persistedState.message?.let {
                Text(it, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
            }
            persistedState.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            if (persistedState.routines.isNotEmpty()) {
                Text("Rutinas guardadas", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                if (persistedState.isLoadingVersion) {
                    Text("Cargando versión guardada…", style = MaterialTheme.typography.bodySmall)
                }
                persistedState.routines.forEach { routine ->
                    val savedSessionLabel = if (routine.sessionCount == 1) "sesión" else "sesiones"
                    val savedExerciseLabel = if (routine.exerciseCount == 1) "ejercicio" else "ejercicios"
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f)
                        ),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.18f)
                        )
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                "RUTINA GUARDADA",
                                style = MaterialTheme.typography.labelSmall,
                                color = TempleTokens.action
                            )
                            Text(
                                "${routine.name} · v${routine.currentVersionNumber} · ${routine.sessionCount} $savedSessionLabel · ${routine.exerciseCount} $savedExerciseLabel",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium
                            )
                            OutlinedButton(
                                onClick = { routine.currentVersionId?.let(viewModel::loadVersion) },
                                enabled = routine.currentVersionId != null && !persistedState.isLoadingVersion,
                                modifier = Modifier.fillMaxWidth().testTag("routine_load_${routine.id}")
                            ) { Text("Cargar y editar") }
                        }
                    }
                }
            }
            Text(
                "El borrador sin guardar vive en esta pantalla. Las rutinas guardadas se conservan localmente con versiones; el catálogo validado y la edición de alternativas profesionales llegarán en fases posteriores.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
    if (showExerciseLibrary) {
        Dialog(onDismissRequest = { showExerciseLibrary = false }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.background
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth()
                        .heightIn(max = 640.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    ExerciseLibraryCard(onAddExercise = { exercise ->
                        exerciseName = exercise.name
                        selectedCatalogExerciseId = exercise.id
                        entryError = null
                        showExerciseLibrary = false
                    })
                }
            }
        }
    }
}
