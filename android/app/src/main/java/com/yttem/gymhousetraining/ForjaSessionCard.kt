package com.yttem.gymhousetraining

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun ForjaSessionCard(viewModel: WorkoutSessionViewModel, currentLocation: String) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val session = uiState.session
    val exercise = session?.exercises?.firstOrNull()?.exercise
    val completedSets = session?.exercises?.firstOrNull()?.sets.orEmpty().sortedBy { it.position }

    var exerciseName by remember { mutableStateOf("") }
    var loadText by remember { mutableStateOf("0") }
    var repsText by remember { mutableStateOf("8") }
    var inputError by remember { mutableStateOf<String?>(null) }
    var editingSetId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) { viewModel.startOrResume(currentLocation) }

    LaunchedEffect(exercise?.exerciseNameSnapshot) {
        exercise?.exerciseNameSnapshot?.let { exerciseName = it }
    }

    val load = loadText.replace(',', '.').toDoubleOrNull()
    val reps = repsText.toIntOrNull()

    LaunchedEffect(uiState.isSavingSet, uiState.error, completedSets, editingSetId) {
        val editedId = editingSetId
        if (
            editedId != null &&
            !uiState.isSavingSet &&
            uiState.error == null &&
            completedSets.any { it.id == editedId && it.loadValue == load && it.repetitions == reps }
        ) {
            editingSetId = null
        }
    }

    val isPaused = session?.session?.status == "PAUSED"
    val canRegister = !uiState.isLoading && !uiState.isSavingSet && session != null && !isPaused &&
        exerciseName.isNotBlank() && load != null && load.isFinite() && load >= 0.0 &&
        reps != null && reps in 1..999

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "FORJA · SESIÓN LIBRE",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    when (session?.session?.status) {
                        "PAUSED" -> "PAUSADA"
                        "FINISHED" -> "FINALIZADA"
                        "INTERRUPTED" -> "INTERRUMPIDA"
                        null -> if (uiState.isLoading) "CARGANDO" else "SIN SESIÓN"
                        else -> "EN CURSO"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isPaused) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                "Ubicación de esta sesión: ${session?.session?.locationName ?: currentLocation}. Los registros se guardan en este dispositivo.",
                style = MaterialTheme.typography.bodyMedium
            )

            if (uiState.isLoading) {
                Text("Recuperando tu sesión…", style = MaterialTheme.typography.bodyMedium)
            } else if (session == null) {
                Text(
                    uiState.error ?: "No se ha podido abrir una sesión.",
                    color = MaterialTheme.colorScheme.error
                )
            } else {
                OutlinedTextField(
                    value = exerciseName,
                    onValueChange = { exerciseName = it; inputError = null },
                    label = { Text("Ejercicio") },
                    placeholder = { Text("Escribe el ejercicio") },
                    singleLine = true,
                    enabled = completedSets.isEmpty(),
                    modifier = Modifier.fillMaxWidth().testTag("forja_exercise_name")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        if (editingSetId == null) "Serie ${completedSets.size + 1}" else "Editar serie",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "${completedSets.size} guardadas",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text("Peso · kg", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                StepperEditor(
                    value = loadText,
                    onValueChange = { loadText = it; inputError = null },
                    decrementLabel = "Reducir peso",
                    incrementLabel = "Aumentar peso",
                    decrement = {
                        val current = loadText.replace(',', '.').toDoubleOrNull() ?: 0.0
                        loadText = (current - 0.5).coerceAtLeast(0.0).formatLoad()
                    },
                    increment = {
                        val current = loadText.replace(',', '.').toDoubleOrNull() ?: 0.0
                        loadText = (current + 0.5).formatLoad()
                    },
                    keyboardType = KeyboardType.Decimal,
                    testTag = "forja_load"
                )

                Text("Repeticiones", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                StepperEditor(
                    value = repsText,
                    onValueChange = { repsText = it; inputError = null },
                    decrementLabel = "Reducir repeticiones",
                    incrementLabel = "Aumentar repeticiones",
                    decrement = {
                        val current = repsText.toIntOrNull() ?: 1
                        repsText = (current - 1).coerceAtLeast(1).toString()
                    },
                    increment = {
                        val current = repsText.toIntOrNull() ?: 0
                        repsText = (current + 1).coerceAtMost(999).toString()
                    },
                    keyboardType = KeyboardType.Number,
                    testTag = "forja_reps"
                )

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
                    modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp).testTag("forja_register_set")
                ) {
                    Text(if (uiState.isSavingSet) "Guardando…" else if (editingSetId == null) "Registrar serie" else "Guardar cambios")
                }

                if (isPaused) {
                    Button(
                        onClick = viewModel::resumeSession,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("forja_resume_session")
                    ) { Text("Reanudar sesión") }
                } else {
                    OutlinedButton(
                        onClick = viewModel::pauseSession,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("forja_pause_session")
                    ) { Text("Pausar sesión") }
                }

                if (completedSets.isNotEmpty()) {
                    Text(
                        "SERIES REGISTRADAS",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    completedSets.forEachIndexed { index, set ->
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text("SERIE ${index + 1}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        "${set.repetitions} reps · ${set.loadValue.formatLoad()} kg",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                OutlinedButton(
                                    onClick = {
                                        editingSetId = set.id
                                        loadText = set.loadValue.formatLoad()
                                        repsText = set.repetitions.toString()
                                        inputError = null
                                    },
                                    modifier = Modifier.heightIn(min = 48.dp).testTag("forja_edit_set_${index + 1}")
                                ) { Text("Editar") }
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            completedSets.lastOrNull()?.let { viewModel.deleteSet(it.id) }
                            editingSetId = null
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("forja_undo_set")
                    ) { Text("Deshacer última serie") }
                } else {
                    Text(
                        "Aún no hay series. Cuando registres la primera, el ejercicio quedará asociado a esta sesión.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun StepperEditor(
    value: String,
    onValueChange: (String) -> Unit,
    decrementLabel: String,
    incrementLabel: String,
    decrement: () -> Unit,
    increment: () -> Unit,
    keyboardType: KeyboardType,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedButton(
            onClick = decrement,
            modifier = Modifier.weight(1f).heightIn(min = 64.dp)
                .semantics { contentDescription = decrementLabel }
                .testTag("${testTag}_minus")
        ) { Text("−", style = MaterialTheme.typography.headlineMedium) }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            singleLine = true,
            modifier = Modifier.weight(2f).heightIn(min = 64.dp).testTag("${testTag}_input")
        )
        OutlinedButton(
            onClick = increment,
            modifier = Modifier.weight(1f).heightIn(min = 64.dp)
                .semantics { contentDescription = incrementLabel }
                .testTag("${testTag}_plus")
        ) { Text("+", style = MaterialTheme.typography.headlineMedium) }
    }
}

private fun Double.formatLoad(): String =
    if (this % 1.0 == 0.0) toInt().toString()
    else String.format(java.util.Locale.getDefault(), "%.1f", this)
