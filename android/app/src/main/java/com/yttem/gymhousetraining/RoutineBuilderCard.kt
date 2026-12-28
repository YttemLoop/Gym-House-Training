package com.yttem.gymhousetraining

import java.util.UUID
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * In-memory routine editor. Persistence and immutable history remain separate follow-up work.
 * Exercise identity is stable while editing or reordering within the current draft.
 */
@Composable
fun RoutineBuilderCard(viewModel: RoutineViewModel) {
    val persistedState by viewModel.uiState.collectAsState()
    val routineId = remember { "routine-\${UUID.randomUUID()}" }
    var routineName by remember { mutableStateOf("Mi rutina") }
    var mode by remember { mutableStateOf(RoutineMode.PERSONAL) }
    var fidelity by remember { mutableStateOf(RoutineFidelity.FAITHFUL) }
    var professionalSource by remember { mutableStateOf("") }
    var exerciseName by remember { mutableStateOf("") }
    var setsText by remember { mutableStateOf("3") }
    var repsText by remember { mutableStateOf("8-12") }
    var restText by remember { mutableStateOf("90") }
    var selectedDayIndex by remember { mutableStateOf(0) }
    var editingExerciseId by remember { mutableStateOf<String?>(null) }
    var savedSummary by remember { mutableStateOf<String?>(null) }
    var entryError by remember { mutableStateOf<String?>(null) }
    val days = remember {
        mutableStateListOf(RoutineDay(id = "day-1", label = "Sesión A", exercises = emptyList()))
    }

    fun clearEditor() {
        editingExerciseId = null
        exerciseName = ""
        setsText = "3"
        repsText = "8-12"
        restText = "90"
        entryError = null
    }

    fun editExercise(dayIndex: Int, exercise: RoutineExercise) {
        selectedDayIndex = dayIndex
        editingExerciseId = exercise.id
        exerciseName = exercise.exerciseId.replace("-", " ")
        setsText = exercise.sets?.toString().orEmpty()
        repsText = when {
            exercise.repsMin == null -> ""
            exercise.repsMax == null || exercise.repsMin == exercise.repsMax -> exercise.repsMin.toString()
            else -> "${exercise.repsMin}-${exercise.repsMax}"
        }
        restText = exercise.restSeconds?.toString().orEmpty()
        savedSummary = null
        entryError = null
    }

    Card {
        Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Mis rutinas", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Crea tu propio programa o registra uno que te haya indicado un profesional.")
            OutlinedTextField(
                value = routineName,
                onValueChange = { routineName = it; savedSummary = null },
                label = { Text("Nombre de la rutina") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Text("¿Cómo quieres crearla?", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = mode == RoutineMode.PERSONAL,
                        onClick = { mode = RoutineMode.PERSONAL; savedSummary = null },
                        label = { Text("Personal") }
                    )
                    FilterChip(
                        selected = mode == RoutineMode.APP_PROPOSAL,
                        onClick = { mode = RoutineMode.APP_PROPOSAL; savedSummary = null },
                        label = { Text("Adaptada") }
                    )
                }
                FilterChip(
                    selected = mode == RoutineMode.PROFESSIONAL,
                    onClick = { mode = RoutineMode.PROFESSIONAL; savedSummary = null },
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
                    onValueChange = { professionalSource = it; savedSummary = null },
                    label = { Text("Profesional o referencia (opcional)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Text("Fidelidad de la rutina", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = fidelity == RoutineFidelity.FAITHFUL,
                        onClick = { fidelity = RoutineFidelity.FAITHFUL; savedSummary = null },
                        label = { Text("Fiel") }
                    )
                    FilterChip(
                        selected = fidelity == RoutineFidelity.AUTHORIZED_LOGISTICS,
                        onClick = { fidelity = RoutineFidelity.AUTHORIZED_LOGISTICS; savedSummary = null },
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
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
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
                        savedSummary = null
                    },
                    label = { Text("+ Sesión") }
                )
            }
            OutlinedTextField(
                value = exerciseName,
                onValueChange = { exerciseName = it; savedSummary = null; entryError = null },
                label = { Text("Ejercicio o variante") },
                modifier = Modifier.fillMaxWidth().testTag("routine_exercise_name"),
                singleLine = true
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = setsText,
                    onValueChange = { setsText = it; savedSummary = null; entryError = null },
                    label = { Text("Series") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = repsText,
                    onValueChange = { repsText = it; savedSummary = null; entryError = null },
                    label = { Text("Repeticiones (p. ej. 8-12)") },
                    modifier = Modifier.weight(2f),
                    singleLine = true
                )
            }
            OutlinedTextField(
                value = restText,
                onValueChange = { restText = it; savedSummary = null; entryError = null },
                label = { Text("Descanso en segundos (opcional)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Button(
                onClick = {
                    val reps = repsText.split("-", "–").map { it.trim().toIntOrNull() }
                    val repsAreOrdered = reps.size == 1 ||
                        (reps.size == 2 && reps[0] != null && reps[1] != null && reps[0]!! <= reps[1]!!)
                    val validReps = reps.size in 1..2 && reps.all { it != null && it > 0 } && repsAreOrdered
                    val validSets = setsText.isBlank() || setsText.toIntOrNull()?.let { it > 0 } == true
                    val validRest = restText.isBlank() || restText.toIntOrNull()?.let { it >= 0 } == true
                    val sets = setsText.toIntOrNull()?.takeIf { it > 0 }
                    if (exerciseName.isNotBlank() && validReps && validSets && validRest) {
                        entryError = null
                        val current = days[selectedDayIndex]
                        val updated = if (editingExerciseId == null) {
                            current.exercises + RoutineExercise(
                                id = "exercise-${UUID.randomUUID()}",
                                exerciseId = exerciseName.trim().lowercase().replace(" ", "-"),
                                sets = sets,
                                repsMin = reps[0],
                                repsMax = reps.getOrNull(1) ?: reps[0],
                                restSeconds = restText.toIntOrNull()?.takeIf { it >= 0 }
                            )
                        } else {
                            current.exercises.map { existing ->
                                if (existing.id == editingExerciseId) existing.copy(
                                    exerciseId = exerciseName.trim().lowercase().replace(" ", "-"),
                                    sets = sets,
                                    repsMin = reps[0],
                                    repsMax = reps.getOrNull(1) ?: reps[0],
                                    restSeconds = restText.toIntOrNull()?.takeIf { it >= 0 }
                                ) else existing
                            }
                        }
                        days[selectedDayIndex] = current.copy(exercises = updated)
                        clearEditor()
                        savedSummary = null
                    } else {
                        entryError = "Revisa el ejercicio, las series, el rango de repeticiones y el descanso."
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
            Text("${days.size} sesiones · $exerciseCount ejercicios añadidos", fontWeight = FontWeight.Medium)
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
                                            savedSummary = null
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
                                            savedSummary = null
                                        }
                                    },
                                    enabled = exerciseIndex < day.exercises.lastIndex,
                                    modifier = Modifier.testTag("routine_move_down_${dayIndex}_${exerciseIndex}")
                                ) { Text("Bajar") }
                                OutlinedButton(
                                    onClick = {
                                        days[dayIndex] = day.copy(exercises = day.exercises.filterNot { it.id == exercise.id })
                                        if (editingExerciseId == exercise.id) clearEditor()
                                        savedSummary = null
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
                        routineId = "routine-${routineName.trim().lowercase().replace(" ", "-")}",
                        version = 1,
                        mode = mode,
                        fidelity = if (mode == RoutineMode.PROFESSIONAL) fidelity else RoutineFidelity.FAITHFUL,
                        professionalSource = professionalSource.takeIf { mode == RoutineMode.PROFESSIONAL && it.isNotBlank() },
                        days = days.toList()
                    )
                    savedSummary = "${routineName.trim()} guardada como borrador · ${snapshot.days.size} sesiones · ${snapshot.days.sumOf { it.exercises.size }} ejercicios."
                },
                modifier = Modifier.fillMaxWidth().testTag("routine_save_draft"),
                enabled = routineName.isNotBlank() && exerciseCount > 0 && editingExerciseId == null && !persistedState.isSaving
            ) { Text("Guardar borrador") }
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
                persistedState.routines.forEach { routine ->
                    Text(
                        "\${routine.name} · v\${routine.currentVersionNumber} · \${routine.sessionCount} sesiones · \${routine.exerciseCount} ejercicios",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            Text(
                "Primera versión: los borradores viven en memoria y se perderán al cerrar la app. La persistencia local, el catálogo validado y la edición de alternativas profesionales se implementarán después.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
