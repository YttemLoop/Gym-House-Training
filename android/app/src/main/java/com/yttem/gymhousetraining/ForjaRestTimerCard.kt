package com.yttem.gymhousetraining

import android.os.SystemClock
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
internal fun ForjaRestTimerCard(
    viewModel: WorkoutSessionViewModel,
    session: WorkoutSessionEntity
) {
    val engine = remember(session.id) { RestTimerEngine { SystemClock.elapsedRealtime() } }
    var snapshot by remember(session.id) {
        mutableStateOf(RestTimerSnapshot(RestTimerStatus.IDLE, 0, 0, null))
    }
    var durationSeconds by remember(session.id) {
        mutableIntStateOf((session.restTimerDurationSeconds ?: 90).coerceIn(1, 600))
    }

    LaunchedEffect(
        session.id,
        session.restTimerStatus,
        session.restTimerRemainingSeconds,
        session.restTimerDeadlineEpochMillis,
        session.restTimerDurationSeconds
    ) {
        durationSeconds = (session.restTimerDurationSeconds ?: 90).coerceIn(1, 600)
        val persistedStatus = runCatching {
            RestTimerStatus.valueOf(session.restTimerStatus)
        }.getOrDefault(RestTimerStatus.IDLE)
        snapshot = engine.restore(
            persistedStatus = persistedStatus,
            remainingSeconds = session.restTimerRemainingSeconds,
            deadlineEpochMillis = session.restTimerDeadlineEpochMillis,
            nowEpochMillis = System.currentTimeMillis()
        )
    }

    LaunchedEffect(session.id, snapshot.status) {
        if (snapshot.status == RestTimerStatus.RUNNING ||
            snapshot.status == RestTimerStatus.COMPLETED ||
            snapshot.status == RestTimerStatus.OVERTIME
        ) {
            while (true) {
                snapshot = engine.snapshot()
                delay(250)
            }
        }
    }

    fun persist(next: RestTimerSnapshot, selectedDuration: Int = durationSeconds) {
        durationSeconds = selectedDuration.coerceIn(1, 600)
        snapshot = next
        viewModel.saveRestTimerSnapshot(next, durationSeconds)
    }

    Card(
        modifier = Modifier.fillMaxWidth().testTag("forja_rest_timer"),
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomEnd = 4.dp, bottomStart = 16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.62f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("DESCANSO", style = MaterialTheme.typography.labelLarge, color = TempleTokens.action)
                    Text(
                        when (snapshot.status) {
                            RestTimerStatus.RUNNING -> "Tiempo restante"
                            RestTimerStatus.PAUSED -> "Temporizador pausado"
                            RestTimerStatus.COMPLETED, RestTimerStatus.OVERTIME -> "Descanso cumplido"
                            RestTimerStatus.INTERRUPTED -> "Descanso interrumpido"
                            RestTimerStatus.IDLE -> "Listo para iniciar"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    when (snapshot.status) {
                        RestTimerStatus.OVERTIME -> "+${formatTimer(snapshot.overtimeSeconds)}"
                        RestTimerStatus.RUNNING, RestTimerStatus.PAUSED -> formatTimer(snapshot.remainingSeconds)
                        else -> formatTimer(durationSeconds)
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (snapshot.status == RestTimerStatus.OVERTIME) TempleTokens.action else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.testTag("forja_rest_timer_value")
                )
            }

            when (snapshot.status) {
                RestTimerStatus.RUNNING -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { persist(engine.pause()) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("forja_rest_timer_pause")
                        ) { Text("Pausar") }
                        OutlinedButton(
                            onClick = { persist(engine.addTime(15)) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("forja_rest_timer_add_15")
                        ) { Text("+15 s") }
                        OutlinedButton(
                            onClick = { persist(engine.addTime(30)) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("forja_rest_timer_add_30")
                        ) { Text("+30 s") }
                    }
                }
                RestTimerStatus.PAUSED -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { persist(engine.resume()) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("forja_rest_timer_resume"),
                            colors = ButtonDefaults.buttonColors(containerColor = TempleTokens.action, contentColor = TempleTokens.onAction)
                        ) { Text("Reanudar") }
                        OutlinedButton(
                            onClick = { persist(engine.addTime(15)) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("forja_rest_timer_add_15")
                        ) { Text("+15 s") }
                        OutlinedButton(
                            onClick = { persist(engine.finish()) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("forja_rest_timer_finish")
                        ) { Text("Terminar") }
                    }
                }
                RestTimerStatus.COMPLETED, RestTimerStatus.OVERTIME -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { persist(engine.addTime(15)) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("forja_rest_timer_add_15"),
                            colors = ButtonDefaults.buttonColors(containerColor = TempleTokens.action, contentColor = TempleTokens.onAction)
                        ) { Text("+15 s") }
                        OutlinedButton(
                            onClick = { persist(engine.addTime(30)) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("forja_rest_timer_add_30")
                        ) { Text("+30 s") }
                        OutlinedButton(
                            onClick = { persist(engine.finish()) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("forja_rest_timer_finish")
                        ) { Text("Terminar") }
                    }
                }
                RestTimerStatus.IDLE, RestTimerStatus.INTERRUPTED -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(60, 90, 120).forEach { seconds ->
                            OutlinedButton(
                                onClick = { persist(engine.start(seconds), seconds) },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("forja_rest_timer_start_$seconds")
                            ) { Text("${seconds / 60} min") }
                        }
                    }
                }
            }
        }
    }
}

private fun formatTimer(totalSeconds: Int): String {
    val safeSeconds = totalSeconds.coerceAtLeast(0)
    return String.format(Locale.ROOT, "%02d:%02d", safeSeconds / 60, safeSeconds % 60)
}
