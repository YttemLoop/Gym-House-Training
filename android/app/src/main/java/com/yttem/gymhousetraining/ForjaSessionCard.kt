package com.yttem.gymhousetraining

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

private val ForjaShape = RoundedCornerShape(
    topStart = 20.dp,
    topEnd = 20.dp,
    bottomEnd = 4.dp,
    bottomStart = 20.dp
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ForjaSessionCard(viewModel: WorkoutSessionViewModel, currentLocation: String) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val session = uiState.session
    val exercises = session?.exercises.orEmpty().sortedBy { it.exercise.position }
    val selectedPosition = uiState.selectedExercisePosition.coerceIn(0, (exercises.lastIndex).coerceAtLeast(0))
    val selectedExercise = exercises.getOrNull(selectedPosition)
    val exercise = selectedExercise?.exercise
    val completedSets = selectedExercise?.sets.orEmpty().sortedBy { it.position }

    var exerciseName by remember { mutableStateOf("") }
    var loadText by remember { mutableStateOf("0") }
    var repsText by remember { mutableStateOf("8") }
    var inputError by remember { mutableStateOf<String?>(null) }
    var editingSetId by remember { mutableStateOf<String?>(null) }
    var showFinishConfirmation by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.startOrResume(currentLocation) }
    LaunchedEffect(exercise?.id, exercise?.exerciseNameSnapshot) {
        exercise?.exerciseNameSnapshot?.let { exerciseName = it }
        loadText = exercise?.loadValue?.formatLoad() ?: "0"
        repsText = exercise?.repsMin?.let { minimum ->
            val maximum = exercise.repsMax ?: minimum
            ((minimum + maximum) / 2).toString()
        } ?: "8"
        editingSetId = null
        inputError = null
    }
    LaunchedEffect(uiState.saveRevision) {
        if (uiState.lastSavedSetId != null && uiState.lastSavedSetId == editingSetId) {
            editingSetId = null
        }
    }

    val load = loadText.replace(',', '.').toDoubleOrNull()
    val reps = repsText.toIntOrNull()
    val isPaused = session?.session?.status == "PAUSED"
    val isFinished = session?.session?.status == "FINISHED"
    val isInterrupted = session?.session?.status == "INTERRUPTED"
    val canRegister = !uiState.isLoading && !uiState.isSavingSet && session != null &&
        !isPaused && !isFinished && !isInterrupted && exerciseName.isNotBlank() &&
        load != null && load.isFinite() && load >= 0.0 && reps != null && reps in 1..999

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = ForjaShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.34f))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("FORJA", style = MaterialTheme.typography.labelLarge, color = TempleTokens.action)
                    Text("SESIÓN DE ENTRENAMIENTO", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                SessionStatusChip(
                    label = when (session?.session?.status) {
                        "PAUSED" -> "PAUSADA"
                        "FINISHED" -> "FINALIZADA"
                        "INTERRUPTED" -> "INTERRUMPIDA"
                        null -> if (uiState.isLoading) "RECUPERANDO" else "SIN SESIÓN"
                        else -> "EN CURSO"
                    },
                    paused = isPaused,
                    finished = isFinished,
                    interrupted = isInterrupted
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(7.dp).background(TempleTokens.action, RoundedCornerShape(50)))
                Spacer(Modifier.width(8.dp))
                Text("ENTRENANDO EN", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.width(6.dp))
                Text(session?.session?.locationName ?: currentLocation, style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.weight(1f))
                Text("LOCAL · PRIVADO", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            if (session != null) {
                Text(session.session.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                if (exercises.size > 1) {
                    Text(
                        "EJERCICIOS DE LA RUTINA · ${selectedPosition + 1} DE ${session.exercises.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        exercises.forEachIndexed { index, item ->
                            FilterChip(
                                selected = index == selectedPosition,
                                onClick = { viewModel.selectExercise(index) },
                                modifier = Modifier.testTag("forja_select_exercise_$index"),
                                label = { Text("${index + 1}. ${item.exercise.exerciseNameSnapshot}") }
                            )
                        }
                    }
                }
            }

            if (uiState.isLoading) {
                Text("Recuperando tu sesión…", color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else if (session == null) {
                Text(
                    uiState.error ?: "Todavía no has empezado a entrenar. Cuando estés preparado, inicia una sesión libre o elige una rutina.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = { viewModel.startFreeSession(currentLocation) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("forja_start_free_session")
                ) {
                    Text("Empezar sesión libre")
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("EJERCICIO ACTUAL", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedTextField(
                        value = exerciseName,
                        onValueChange = { exerciseName = it; inputError = null },
                        placeholder = { Text("Ej. Press de suelo con mancuernas") },
                        singleLine = true,
                        enabled = completedSets.isEmpty() && !isFinished,
                        textStyle = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.fillMaxWidth().testTag("forja_exercise_name"),
                        shape = RoundedCornerShape(12.dp)
                    )
                    if (exercise != null && (exercise.plannedSets != null || exercise.repsMin != null || exercise.restSeconds != null)) {
                        Text(
                            buildString {
                                append("PLAN")
                                exercise.plannedSets?.let { append(" · $it series") }
                                if (exercise.repsMin != null) {
                                    append(" · ${exercise.repsMin}")
                                    if (exercise.repsMax != null && exercise.repsMax != exercise.repsMin) append("–${exercise.repsMax}")
                                    append(" reps")
                                }
                                exercise.restSeconds?.let { append(" · descanso $it s") }
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    exercise?.plannedSets?.takeIf { it > 0 }?.let { plannedSets ->
                        val progress = (completedSets.size.toFloat() / plannedSets.toFloat()).coerceIn(0f, 1f)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("SERIES COMPLETADAS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${completedSets.size} / $plannedSets", style = MaterialTheme.typography.labelMedium, color = TempleTokens.action)
                            }
                            Box(
                                modifier = Modifier.fillMaxWidth().heightIn(min = 6.dp)
                                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(999.dp))
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxWidth(progress).heightIn(min = 6.dp)
                                        .background(TempleTokens.action, RoundedCornerShape(999.dp))
                                )
                            }
                        }
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = ForjaShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.24f))
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    if (editingSetId == null) "SERIE ${String.format("%02d", completedSets.size + 1)}" else "EDITANDO SERIE",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TempleTokens.action
                                )
                                Text(
                                    if (editingSetId == null) "Prepara el siguiente registro" else "Los demás registros no cambiarán",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                "${completedSets.size} REGISTRADAS",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            StepperEditor(
                                value = loadText,
                                onValueChange = { loadText = it; inputError = null },
                                label = "CARGA",
                                unit = "kg",
                                decrementLabel = "Reducir peso en medio kilogramo",
                                incrementLabel = "Aumentar peso en medio kilogramo",
                                decrement = {
                                    val current = loadText.replace(',', '.').toDoubleOrNull() ?: 0.0
                                    loadText = (current - 0.5).coerceAtLeast(0.0).formatLoad()
                                },
                                increment = {
                                    val current = loadText.replace(',', '.').toDoubleOrNull() ?: 0.0
                                    loadText = (current + 0.5).formatLoad()
                                },
                                keyboardType = KeyboardType.Decimal,
                                testTag = "forja_load",
                                modifier = Modifier.fillMaxWidth()
                            )
                            StepperEditor(
                                value = repsText,
                                onValueChange = { repsText = it; inputError = null },
                                label = "REPETICIONES",
                                unit = "reps",
                                decrementLabel = "Reducir una repetición",
                                incrementLabel = "Aumentar una repetición",
                                decrement = {
                                    val current = repsText.toIntOrNull() ?: 1
                                    repsText = (current - 1).coerceAtLeast(1).toString()
                                },
                                increment = {
                                    val current = repsText.toIntOrNull() ?: 0
                                    repsText = (current + 1).coerceAtMost(999).toString()
                                },
                                keyboardType = KeyboardType.Number,
                                testTag = "forja_reps",
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Text(
                            "Toca la cifra para escribirla. Usa − y + para ajustar en pasos pequeños.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                inputError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                uiState.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

                Button(
                    onClick = {
                        if (canRegister) {
                            viewModel.saveSet(
                                exerciseName = exerciseName,
                                loadKg = requireNotNull(load),
                                repetitions = requireNotNull(reps),
                                setId = editingSetId
                            )
                            inputError = null
                        } else {
                            inputError = "Revisa el ejercicio, el peso y las repeticiones."
                        }
                    },
                    enabled = canRegister,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TempleTokens.action,
                        contentColor = TempleTokens.onAction,
                        disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomEnd = 4.dp, bottomStart = 12.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 68.dp).testTag("forja_register_set")
                ) {
                    Text(
                        when {
                            uiState.isSavingSet -> "GUARDANDO…"
                            editingSetId != null -> "GUARDAR CAMBIOS"
                            else -> "REGISTRAR SERIE"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (isPaused) {
                    Button(
                        onClick = viewModel::resumeSession,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("forja_resume_session")
                    ) { Text("Reanudar sesión") }
                } else if (!isFinished) {
                    OutlinedButton(
                        onClick = viewModel::pauseSession,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("forja_pause_session")
                    ) { Text("Pausar sesión") }
                }

                if (!isFinished) {
                    OutlinedButton(
                        onClick = { showFinishConfirmation = true },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("forja_finish_session")
                    ) { Text("Finalizar sesión") }
                }

                if (completedSets.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("YUNQUE", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                Text("SERIES REGISTRADAS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(
                                "${completedSets.size} ${if (completedSets.size == 1) "serie" else "series"}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        completedSets.forEachIndexed { index, set ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.18f))
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(String.format("%02d", index + 1), style = MaterialTheme.typography.titleMedium, color = TempleTokens.action, fontWeight = FontWeight.Bold)
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text("${set.loadValue.formatLoad()} kg", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text("${set.repetitions} repeticiones", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            editingSetId = set.id
                                            loadText = set.loadValue.formatLoad()
                                            repsText = set.repetitions.toString()
                                            inputError = null
                                        },
                                        modifier = Modifier.heightIn(min = 48.dp).testTag("forja_edit_set_${index + 1}"),
                                        shape = RoundedCornerShape(8.dp)
                                    ) { Text("Editar") }
                                }
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                completedSets.lastOrNull()?.let { viewModel.deleteSet(it.id) }
                                if (editingSetId == completedSets.lastOrNull()?.id) editingSetId = null
                            },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("forja_undo_set")
                        ) { Text("Deshacer última serie") }
                    }
                } else {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("AÚN NO HAY REGISTROS", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            Text(
                                "La primera serie fijará el ejercicio a esta sesión. Después podrás editar cada registro sin alterar los demás.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (isFinished) {
                    val allSets = session.exercises.flatMap { it.sets }
                    val totalSets = allSets.size
                    val totalRepetitions = allSets.sumOf { it.repetitions }
                    val totalVolume = allSets.sumOf { it.loadValue * it.repetitions }
                    val completedExercises = session.exercises.count { it.sets.isNotEmpty() }
                    val durationMinutes = (
                        ((session.session.finishedAtEpochMillis ?: session.session.updatedAtEpochMillis) -
                            session.session.startedAtEpochMillis) / 60_000L
                    ).coerceAtLeast(0L)
                    Surface(
                        modifier = Modifier.fillMaxWidth().testTag("forja_session_summary"),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("SESIÓN COMPLETADA", style = MaterialTheme.typography.labelMedium, color = TempleTokens.action)
                            Text("Resumen de tu entrenamiento", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("$completedExercises de ${session.exercises.size} ejercicios con registros")
                            Text("$totalSets series · $totalRepetitions repeticiones")
                            Text("Volumen externo: ${String.format(java.util.Locale.getDefault(), "%.1f", totalVolume)} kg·reps")
                            Text("Duración: $durationMinutes min")
                            Text(
                                "El volumen refleja únicamente la carga externa registrada; no estima el peso corporal.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Button(
                        onClick = { viewModel.startFreeSession(currentLocation) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("forja_start_next_session")
                    ) {
                        Text("Empezar otra sesión")
                    }
                }
            }
        }
    }
    if (showFinishConfirmation) {
        AlertDialog(
            onDismissRequest = { showFinishConfirmation = false },
            title = { Text("¿Finalizar esta sesión?") },
            text = { Text("Guardaremos el entrenamiento con los registros que has completado. Podrás consultar el resumen en esta pantalla.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showFinishConfirmation = false
                        viewModel.finishSession()
                    },
                    modifier = Modifier.testTag("forja_confirm_finish")
                ) { Text("Finalizar") }
            },
            dismissButton = {
                TextButton(onClick = { showFinishConfirmation = false }) { Text("Seguir entrenando") }
            }
        )
    }
}

@Composable
private fun SessionStatusChip(label: String, paused: Boolean, finished: Boolean, interrupted: Boolean) {
    val color = when {
        interrupted -> TempleTokens.statusDanger
        paused -> TempleTokens.action
        finished -> TempleTokens.recovery
        else -> TempleTokens.statusSuccess
    }
    Surface(
        color = color.copy(alpha = 0.14f),
        contentColor = color,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, color.copy(alpha = 0.42f))
    ) {
        Text(label, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun StepperEditor(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    unit: String,
    decrementLabel: String,
    incrementLabel: String,
    decrement: () -> Unit,
    increment: () -> Unit,
    keyboardType: KeyboardType,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = decrement,
                modifier = Modifier.size(64.dp).semantics { contentDescription = decrementLabel }.testTag("${testTag}_minus"),
                shape = RoundedCornerShape(12.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
            ) {
                Text("−", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Medium)
            }
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                textStyle = MaterialTheme.typography.headlineMedium.copy(textAlign = TextAlign.Center, fontWeight = FontWeight.Bold),
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                singleLine = true,
                modifier = Modifier.weight(1f).heightIn(min = 64.dp).testTag("${testTag}_input"),
                shape = RoundedCornerShape(12.dp)
            )
            OutlinedButton(
                onClick = increment,
                modifier = Modifier.size(64.dp).semantics { contentDescription = incrementLabel }.testTag("${testTag}_plus"),
                shape = RoundedCornerShape(12.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
            ) {
                Text("+", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Medium)
            }
        }
        Text(unit, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun Double.formatLoad(): String =
    if (this % 1.0 == 0.0) toInt().toString()
    else String.format(java.util.Locale.getDefault(), "%.1f", this)
