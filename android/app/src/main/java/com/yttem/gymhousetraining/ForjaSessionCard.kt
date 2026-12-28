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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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

/**
 * FORJA first vertical slice: a user-configured free session with per-set load/repetition
 * editing, one-tap completion and undo. It deliberately does not invent an exercise plan
 * or claim to persist a workout; durable workout history is a separate Room milestone.
 */
private data class ForjaSetRecord(
    val number: Int,
    val loadKg: Double,
    val repetitions: Int
)

@Composable
fun ForjaSessionCard() {
    var exerciseName by remember { mutableStateOf("") }
    var loadText by remember { mutableStateOf("0") }
    var repsText by remember { mutableStateOf("8") }
    var inputError by remember { mutableStateOf<String?>(null) }
    var editingSetNumber by remember { mutableStateOf<Int?>(null) }
    val completedSets = remember { mutableStateListOf<ForjaSetRecord>() }

    val load = loadText.replace(',', '.').toDoubleOrNull()
    val reps = repsText.toIntOrNull()
    val canRegister = exerciseName.isNotBlank() && load != null && load >= 0.0 &&
        reps != null && reps > 0

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("FORJA · SESIÓN LIBRE", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Text("Registra lo que haces, sin imponer un plan.", style = MaterialTheme.typography.bodyMedium)
            OutlinedTextField(
                value = exerciseName,
                onValueChange = { exerciseName = it; inputError = null },
                label = { Text("Ejercicio") },
                placeholder = { Text("Escribe el ejercicio") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("forja_exercise_name")
            )

            Text(
                if (editingSetNumber == null) "Serie ${completedSets.size + 1}" else "Editar serie $editingSetNumber",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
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
            Button(
                onClick = {
                    if (canRegister) {
                        val updatedRecord = ForjaSetRecord(
                            number = editingSetNumber ?: (completedSets.size + 1),
                            loadKg = requireNotNull(load),
                            repetitions = requireNotNull(reps)
                        )
                        val editingIndex = editingSetNumber?.let { number ->
                            completedSets.indexOfFirst { it.number == number }
                        } ?: -1
                        if (editingIndex >= 0) {
                            completedSets[editingIndex] = updatedRecord
                        } else {
                            completedSets.add(updatedRecord)
                        }
                        editingSetNumber = null
                        inputError = null
                    } else {
                        inputError = "Revisa el ejercicio, el peso y las repeticiones."
                    }
                },
                enabled = canRegister,
                modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp).testTag("forja_register_set")
            ) {
                Text("Registrar serie")
            }

            if (completedSets.isNotEmpty()) {
                Text("Series registradas", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                completedSets.forEach { set ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Serie ${set.number}")
                            Text("${set.repetitions} repeticiones · ${set.loadKg.formatLoad()} kg", fontWeight = FontWeight.SemiBold)
                        }
                        OutlinedButton(
                            onClick = {
                                editingSetNumber = set.number
                                loadText = set.loadKg.formatLoad()
                                repsText = set.repetitions.toString()
                                inputError = null
                            },
                            modifier = Modifier.heightIn(min = 48.dp).testTag("forja_edit_set_${set.number}")
                        ) { Text("Editar") }
                    }
                }
                OutlinedButton(
                    onClick = {
                        val last = completedSets.removeAt(completedSets.lastIndex)
                        editingSetNumber = null
                        loadText = last.loadKg.formatLoad()
                        repsText = last.repetitions.toString()
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("forja_undo_set")
                ) {
                    Text("Deshacer última serie")
                }
            } else {
                Text("Todavía no has registrado ninguna serie.", style = MaterialTheme.typography.bodySmall)
            }
            Text(
                "Esta sesión libre es una primera iteración: los registros permanecen en pantalla mientras la vista está abierta. El historial persistente y la recuperación tras cerrar la app se incorporarán con la capa de sesiones.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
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
    if (this % 1.0 == 0.0) toInt().toString() else String.format(java.util.Locale.getDefault(), "%.1f", this)
