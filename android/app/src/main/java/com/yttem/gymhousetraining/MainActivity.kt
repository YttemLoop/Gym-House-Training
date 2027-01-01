package com.yttem.gymhousetraining

import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    private lateinit var routineViewModel: RoutineViewModel
    private lateinit var workoutSessionViewModel: WorkoutSessionViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as GymHouseTrainingApplication
        routineViewModel = ViewModelProvider(
            this,
            RoutineViewModelFactory(app.container.routineRepository)
        )[RoutineViewModel::class.java]
        workoutSessionViewModel = ViewModelProvider(
            this,
            WorkoutSessionViewModelFactory(app.container.workoutSessionRepository)
        )[WorkoutSessionViewModel::class.java]
        setContent { GymHouseTrainingApp(routineViewModel, workoutSessionViewModel) }
    }
}

private enum class MainTab(val label: String, val marker: String) {
    HOME("Inicio", "⌂"),
    TRAIN("Entrenar", "＋"),
    PROGRESS("Progreso", "↗"),
    PROFILE("Perfil", "◉")
}

@Composable
private fun GymHouseTheme(content: @Composable () -> Unit) = TempleTheme(content = content)

@Composable
private fun GymHouseTrainingApp(routineViewModel: RoutineViewModel, workoutSessionViewModel: WorkoutSessionViewModel) {
    var onboardingComplete by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(MainTab.HOME) }
    var selectedLocation by remember { mutableStateOf("Casa") }
    var goal by remember { mutableStateOf("Fuerza general") }
    var experience by remember { mutableStateOf("Estoy retomando") }
    var daysPerWeek by remember { mutableStateOf("3 días") }
    var minutes by remember { mutableStateOf("30–45 min") }

    GymHouseTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            if (!onboardingComplete) {
                OnboardingScreen(
                    goal = goal,
                    onGoalChange = { goal = it },
                    experience = experience,
                    onExperienceChange = { experience = it },
                    daysPerWeek = daysPerWeek,
                    onDaysChange = { daysPerWeek = it },
                    minutes = minutes,
                    onMinutesChange = { minutes = it },
                    onFinish = { onboardingComplete = true }
                )
            } else {
                MainShell(
                    selectedTab = selectedTab,
                    onTabChange = { selectedTab = it },
                    selectedLocation = selectedLocation,
                    onLocationChange = { selectedLocation = it },
                    goal = goal,
                    experience = experience,
                    daysPerWeek = daysPerWeek,
                    minutes = minutes,
                    routineViewModel = routineViewModel,
                    workoutSessionViewModel = workoutSessionViewModel
                )
            }
        }
    }
}

@Composable
private fun OnboardingScreen(
    goal: String,
    onGoalChange: (String) -> Unit,
    experience: String,
    onExperienceChange: (String) -> Unit,
    daysPerWeek: String,
    onDaysChange: (String) -> Unit,
    minutes: String,
    onMinutesChange: (String) -> Unit,
    onFinish: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text("GYM HOUSE TRAINING", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        Text("Tu entrenamiento.\nTus reglas.", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        Text(
            "Creamos un plan que encaje contigo, con tu tiempo y con el material que tienes. Puedes cambiarlo cuando quieras.",
            style = MaterialTheme.typography.bodyLarge
        )
        ChoiceSection("¿Qué te gustaría conseguir?", listOf("Fuerza general", "Ganar músculo", "Resistencia", "Salud y actividad", "Movilidad", "Aún no lo sé"), goal, onGoalChange)
        ChoiceSection("¿Cómo describirías tu experiencia?", listOf("Principiante", "Estoy retomando", "Intermedio", "Avanzado", "No estoy seguro"), experience, onExperienceChange)
        ChoiceSection("¿Cuántos días suelen encajarte?", listOf("2 días", "3 días", "4 días", "Variable"), daysPerWeek, onDaysChange)
        ChoiceSection("¿Cuánto tiempo tienes normalmente?", listOf("15–20 min", "30–45 min", "45–60 min", "Variable"), minutes, onMinutesChange)
        Text("La edad y los datos de recuperación son opcionales. Podrás completar tu perfil más adelante.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Button(onClick = onFinish, modifier = Modifier.fillMaxWidth().height(54.dp).testTag("onboarding_continue")) {
            Text("Crear mi espacio")
        }
        Text("No hay un plan definitivo: lo ajustaremos contigo.", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChoiceSection(
    title: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomEnd = 4.dp, bottomStart = 16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.26f))
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            androidx.compose.foundation.layout.FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                options.forEach { option ->
                    FilterChip(
                        selected = selected == option,
                        onClick = { onSelect(option) },
                        label = { Text(option) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainShell(
    selectedTab: MainTab,
    onTabChange: (MainTab) -> Unit,
    selectedLocation: String,
    onLocationChange: (String) -> Unit,
    goal: String,
    experience: String,
    daysPerWeek: String,
    minutes: String,
    routineViewModel: RoutineViewModel,
    workoutSessionViewModel: WorkoutSessionViewModel
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("GYM HOUSE TRAINING", style = MaterialTheme.typography.labelSmall, color = TempleTokens.action, fontWeight = FontWeight.Bold)
                        Text("FORJA", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                MainTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { onTabChange(tab) },
                        icon = { Text(tab.marker, style = MaterialTheme.typography.titleLarge) },
                        label = { Text(tab.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = TempleTokens.action,
                            selectedTextColor = TempleTokens.action,
                            indicatorColor = MaterialTheme.colorScheme.surfaceVariant,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.testTag("tab_${tab.name.lowercase()}")
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (selectedTab) {
                MainTab.HOME -> HomeScreen(selectedLocation, onLocationChange, goal, experience, daysPerWeek, minutes, onStart = { onTabChange(MainTab.TRAIN) })
                MainTab.TRAIN -> TrainingScreen(selectedLocation, routineViewModel, workoutSessionViewModel)
                MainTab.PROGRESS -> ProgressScreen()
                MainTab.PROFILE -> ProfileScreen(goal, experience, daysPerWeek, minutes, selectedLocation)
            }
        }
    }
}

@Composable
private fun HomeScreen(
    location: String,
    onLocationChange: (String) -> Unit,
    goal: String,
    experience: String,
    days: String,
    minutes: String,
    onStart: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        ForjaHeroCard(
            eyebrow = "GYM HOUSE TRAINING · FORJA",
            title = "La fuerza se construye.",
            subtitle = "Tu entrenamiento se adapta a tu tiempo, tu material y tu ritmo.",
            actionLabel = "EMPEZAR ENTRENAMIENTO",
            onAction = onStart,
            actionTestTag = "home_start_training"
        )
        Card(
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomEnd = 4.dp, bottomStart = 20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.32f))
        ) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("TU PUNTO DE PARTIDA", style = MaterialTheme.typography.labelMedium, color = TempleTokens.action)
                Text(goal, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(999.dp)) {
                        Text(experience, modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp), style = MaterialTheme.typography.labelSmall)
                    }
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(999.dp)) {
                        Text("$days · $minutes", modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp), style = MaterialTheme.typography.labelSmall)
                    }
                }
                Text("Puedes cambiar estos datos cuando quieras. No son límites: son el punto de partida del plan.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("DÓNDE ENTRENAS", style = MaterialTheme.typography.labelMedium, color = TempleTokens.action)
            Text("Elige tu espacio", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Casa", "Urbanización", "Vacaciones").forEach { place ->
                    FilterChip(selected = location == place, onClick = { onLocationChange(place) }, label = { Text(place) })
                }
            }
            Text("La ubicación seleccionada sirve como contexto. El filtro por inventario real llegará con la persistencia de equipamiento.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun TrainingScreen(location: String, routineViewModel: RoutineViewModel, workoutSessionViewModel: WorkoutSessionViewModel) {
    var section by remember { mutableStateOf("SESSION") }
    var selectedTemplateId by remember { mutableStateOf<String?>(null) }
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = androidx.compose.ui.Alignment.Bottom
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("FORJA", style = MaterialTheme.typography.labelLarge, color = TempleTokens.action)
                Text("Entrena a tu manera", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
            }
            Text(location.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text("Elige sesión o rutina. Puedes explorar ejercicios desde el constructor sin perder el borrador.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            FilterChip(
                selected = section == "SESSION",
                onClick = { section = "SESSION" },
                label = { Text("Sesión") },
                modifier = Modifier.testTag("forja_section_session")
            )
            FilterChip(
                selected = section == "ROUTINES",
                onClick = { section = "ROUTINES" },
                label = { Text("Rutinas") },
                modifier = Modifier.testTag("forja_section_routines")
            )
        }

        if (section == "SESSION") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("SESIÓN ACTIVA", style = MaterialTheme.typography.labelMedium, color = TempleTokens.action)
                Text("Concéntrate en la siguiente serie. El resto puede esperar.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                ForjaSessionCard(workoutSessionViewModel, location)
                RestTimerCard(workoutSessionViewModel)
                OutlinedButton(onClick = { section = "ROUTINES" }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                    Text("Ver y editar mis rutinas")
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                ForjaHeroCard(
                    eyebrow = "PLANIFICA · GUARDA · EVOLUCIONA",
                    title = "Prepara tu entrenamiento.",
                    subtitle = "Crea una rutina, carga una plantilla editable o registra un plan profesional."
                )
                RoutineTemplatePicker(onSelectTemplate = { templateId ->
                    selectedTemplateId = templateId
                })
                RoutineBuilderCard(
                    routineViewModel,
                    workoutSessionViewModel,
                    location,
                    initialTemplateId = selectedTemplateId
                )
                OutlinedButton(onClick = { section = "SESSION" }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                    Text("Volver a mi sesión")
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RestTimerCard(viewModel: WorkoutSessionViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val persistedSession = uiState.session?.session
    val timer = remember { RestTimerEngine { SystemClock.elapsedRealtime() } }
    var timerSnapshot by remember { mutableStateOf(timer.snapshot()) }
    var durationText by remember { mutableStateOf("90") }
    val durationSeconds = durationText.toIntOrNull()?.takeIf { it in 1..600 }

    LaunchedEffect(
        persistedSession?.id,
        persistedSession?.restTimerStatus,
        persistedSession?.restTimerDurationSeconds,
        persistedSession?.restTimerRemainingSeconds,
        persistedSession?.restTimerDeadlineEpochMillis
    ) {
        val duration = persistedSession?.restTimerDurationSeconds ?: 90
        durationText = duration.toString()
        timerSnapshot = timer.restore(
            persistedStatus = runCatching { RestTimerStatus.valueOf(persistedSession?.restTimerStatus ?: "IDLE") }
                .getOrDefault(RestTimerStatus.IDLE),
            remainingSeconds = persistedSession?.restTimerRemainingSeconds,
            deadlineEpochMillis = persistedSession?.restTimerDeadlineEpochMillis,
            nowEpochMillis = System.currentTimeMillis()
        )
    }

    fun applyTimerSnapshot(snapshot: RestTimerSnapshot, duration: Int = durationSeconds ?: 90) {
        timerSnapshot = snapshot
        viewModel.saveRestTimerSnapshot(snapshot, duration)
    }

    LaunchedEffect(timerSnapshot.status, persistedSession?.status) {
        while (
            (persistedSession?.status == "IN_PROGRESS" || persistedSession?.status == "PAUSED") &&
            (timerSnapshot.status == RestTimerStatus.RUNNING ||
                timerSnapshot.status == RestTimerStatus.COMPLETED ||
                timerSnapshot.status == RestTimerStatus.OVERTIME)
        ) {
            delay(250)
            timerSnapshot = timer.snapshot()
        }
    }

    if (persistedSession == null || persistedSession.status !in setOf("IN_PROGRESS", "PAUSED")) return

    val shownSeconds = if (timerSnapshot.status == RestTimerStatus.OVERTIME) {
        timerSnapshot.overtimeSeconds
    } else timerSnapshot.remainingSeconds
    val timeLabel = "%02d:%02d".format(shownSeconds / 60, shownSeconds % 60)

    Card(
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomEnd = 4.dp, bottomStart = 20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.30f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("FORJA · RECUPERACIÓN", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Text("Descanso", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
                Text(
                    when (timerSnapshot.status) {
                        RestTimerStatus.RUNNING -> "EN MARCHA"
                        RestTimerStatus.PAUSED -> "PAUSADO"
                        RestTimerStatus.COMPLETED, RestTimerStatus.OVERTIME -> "COMPLETADO"
                        RestTimerStatus.INTERRUPTED -> "INTERRUMPIDO"
                        RestTimerStatus.IDLE -> "PREPARADO"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(timeLabel, style = MaterialTheme.typography.displayLarge, color = TempleTokens.recovery, fontWeight = FontWeight.Bold, modifier = Modifier.testTag("rest_timer_value"))
            when (timerSnapshot.status) {
                RestTimerStatus.IDLE -> Text("Elige cuándo empezar a descansar.")
                RestTimerStatus.RUNNING -> Text("Descansa el tiempo que necesites.")
                RestTimerStatus.PAUSED -> Text("Temporizador pausado.")
                RestTimerStatus.COMPLETED -> Text("Descanso terminado. Empieza cuando estés preparado.")
                RestTimerStatus.OVERTIME -> Text("Tiempo excedido. No hay prisa.")
                RestTimerStatus.INTERRUPTED -> Text("Temporizador interrumpido. Revísalo antes de continuar.")
            }
            if (timerSnapshot.status == RestTimerStatus.IDLE) {
                OutlinedTextField(
                    value = durationText,
                    onValueChange = { durationText = it.filter(Char::isDigit).take(3) },
                    label = { Text("Duración del descanso (1–600 s)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("rest_timer_duration")
                )
                Text("Ajustes rápidos", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(45, 60, 90, 120, 180).forEach { preset ->
                        FilterChip(
                            selected = durationSeconds == preset,
                            onClick = { durationText = preset.toString() },
                            label = { Text("${preset}s") },
                            modifier = Modifier.testTag("rest_timer_preset_${preset}")
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { durationText = ((durationSeconds ?: 90) - 15).coerceAtLeast(1).toString() }, modifier = Modifier.weight(1f).heightIn(min = 56.dp)) { Text("−15 s") }
                    OutlinedButton(onClick = { durationText = ((durationSeconds ?: 90) + 15).coerceAtMost(600).toString() }, modifier = Modifier.weight(1f).heightIn(min = 56.dp)) { Text("+15 s") }
                }
                Button(
                    onClick = { durationSeconds?.let { applyTimerSnapshot(timer.start(it), it) } },
                    enabled = durationSeconds != null,
                    colors = ButtonDefaults.buttonColors(containerColor = TempleTokens.action, contentColor = TempleTokens.onAction),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp).testTag("rest_timer_start")
                ) { Text("Iniciar descanso · ${durationSeconds ?: "—"} s") }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (timerSnapshot.status == RestTimerStatus.RUNNING) {
                        OutlinedButton(onClick = { applyTimerSnapshot(timer.pause()) }, modifier = Modifier.weight(1f).testTag("rest_timer_pause")) { Text("Pausar") }
                    } else if (timerSnapshot.status == RestTimerStatus.PAUSED) {
                        Button(onClick = { applyTimerSnapshot(timer.resume()) }, modifier = Modifier.weight(1f).testTag("rest_timer_resume")) { Text("Reanudar") }
                    }
                    OutlinedButton(onClick = { applyTimerSnapshot(timer.addTime(30)) }, modifier = Modifier.weight(1f).testTag("rest_timer_add_30")) { Text("+30 s") }
                }
                if (timerSnapshot.isFinished) {
                    OutlinedButton(onClick = { applyTimerSnapshot(timer.delayAlert(30)) }, modifier = Modifier.fillMaxWidth().testTag("rest_timer_delay_alert")) {
                        Text("Posponer aviso 30 s")
                    }
                }
                OutlinedButton(onClick = { applyTimerSnapshot(timer.finish()) }, modifier = Modifier.fillMaxWidth().testTag("rest_timer_finish")) {
                    Text("Finalizar descanso")
                }
            }
            Text("El descanso se adapta a ti. El temporizador nunca inicia la siguiente serie por su cuenta.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}


@Composable
private fun ProgressScreen() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("TU EVOLUCIÓN", style = MaterialTheme.typography.labelMedium, color = TempleTokens.action)
            Text("Tu progreso, a tu ritmo", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
            Text(
                "Medimos lo que haces, no lo que deberías hacer. El descanso también forma parte del progreso.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Card(
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomEnd = 4.dp, bottomStart = 20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.30f))
        ) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("TU HISTORIAL", style = MaterialTheme.typography.labelMedium, color = TempleTokens.action)
                Text("Todavía no hay sesiones finalizadas", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    "Cuando completes tus primeros entrenamientos, aquí aparecerán tus marcas y tendencias. No mostraremos cifras inventadas.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ProgressMetricTile("SESIONES", "—", Modifier.weight(1f))
                    ProgressMetricTile("VOLUMEN", "—", Modifier.weight(1f))
                    ProgressMetricTile("MARCAS", "—", Modifier.weight(1f))
                }
            }
        }
        Card(
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomEnd = 4.dp, bottomStart = 16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.24f))
        ) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("CRITERIO FORJA", style = MaterialTheme.typography.labelMedium, color = TempleTokens.action)
                Text("Comparaciones justas", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    "Solo compararemos el mismo ejercicio y condiciones equivalentes. No convertiremos una sesión más ligera o un día de recuperación en un retroceso.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ProgressMetricTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.18f))
    ) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ProfileScreen(goal: String, experience: String, days: String, minutes: String, location: String) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("TU CONFIGURACIÓN", style = MaterialTheme.typography.labelMedium, color = TempleTokens.action)
            Text("Tu perfil", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
            Text("Editable cuando quieras. Los datos no imprescindibles se pueden dejar vacíos.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        InfoCard("Objetivo", goal)
        InfoCard("Experiencia", experience)
        InfoCard("Disponibilidad", "$days · $minutes")
        InfoCard("Ubicación seleccionada", location)
        InfoCard("Privacidad", "Diseño offline-first. Sin cuenta obligatoria en el MVP.")
    }
}

@Composable
private fun PlaceholderScreen(title: String, body: String, note: String) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Card(
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomEnd = 4.dp, bottomStart = 20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.28f))
        ) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(body, style = MaterialTheme.typography.bodyLarge)
                Text(note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun InfoCard(title: String, value: String) {
    Card(
        shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp, bottomEnd = 4.dp, bottomStart = 14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f))
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title.uppercase(), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
        }
    }
}
