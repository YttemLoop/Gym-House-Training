package com.yttem.gymhousetraining

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun ForjaHeroCard(
    eyebrow: String = "FORJA · TU ESPACIO",
    title: String = "La fuerza se construye.",
    subtitle: String = "Un entrenamiento que se adapta a tu vida, no al revés.",
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    actionTestTag: String? = null
) {
    Card(
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomEnd = 4.dp, bottomStart = 20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.32f))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.forja_hero_art),
                contentDescription = "Ilustración FORJA: atleta levantando una barra entre formas geométricas",
                modifier = Modifier.size(width = 104.dp, height = 128.dp),
                contentScale = ContentScale.Fit
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text(eyebrow, style = MaterialTheme.typography.labelSmall, color = TempleTokens.action)
                Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (actionLabel != null && onAction != null) {
                    Button(
                        onClick = onAction,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).then(if (actionTestTag != null) Modifier.testTag(actionTestTag) else Modifier),
                        colors = ButtonDefaults.buttonColors(containerColor = TempleTokens.action, contentColor = TempleTokens.onAction),
                        shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomEnd = 4.dp, bottomStart = 12.dp)
                    ) {
                        Text(actionLabel)
                    }
                }
            }
        }
    }
}

data class ExerciseCatalogEntry(
    val id: String,
    val name: String,
    val pattern: String,
    val equipment: String,
    val muscles: String,
    val description: String
)

internal val StarterExerciseCatalog = listOf(
    ExerciseCatalogEntry("goblet-squat", "Sentadilla goblet", "Pierna", "Mancuerna", "Cuádriceps · glúteos", "Sujeta una mancuerna cerca del pecho y controla el descenso."),
    ExerciseCatalogEntry("db-romanian-deadlift", "Peso muerto rumano con mancuernas", "Bisagra", "Mancuernas", "Isquios · glúteos", "Lleva la cadera atrás manteniendo la carga cerca del cuerpo."),
    ExerciseCatalogEntry("db-floor-press", "Press de suelo con mancuernas", "Empuje", "Mancuernas · suelo", "Pectoral · tríceps", "Desciende con control hasta apoyar suavemente los brazos."),
    ExerciseCatalogEntry("incline-db-press", "Press inclinado con mancuernas", "Empuje", "Mancuernas · banco", "Pectoral · hombros", "Ajusta el banco y evita perder el control escapular."),
    ExerciseCatalogEntry("one-arm-db-row", "Remo a una mano", "Tracción", "Mancuerna · apoyo", "Espalda · bíceps", "Tracciona hacia la cadera sin girar el tronco."),
    ExerciseCatalogEntry("lat-pulldown", "Jalón al pecho", "Tracción", "Polea", "Dorsal · bíceps", "Lleva la barra hacia la parte alta del pecho sin balancearte."),
    ExerciseCatalogEntry("db-shoulder-press", "Press de hombros sentado", "Empuje", "Mancuernas · banco", "Deltoides · tríceps", "Empuja en un recorrido cómodo y estable."),
    ExerciseCatalogEntry("glute-bridge", "Puente de glúteos", "Cadera", "Suelo · opcional mancuerna", "Glúteos", "Eleva la pelvis sin hiperextender la zona lumbar."),
    ExerciseCatalogEntry("dead-bug", "Dead bug", "Core", "Suelo", "Core", "Alterna brazo y pierna manteniendo el tronco estable."),
    ExerciseCatalogEntry("calf-raise", "Elevación de gemelos", "Pierna", "Mancuernas opcionales", "Gemelos", "Realiza una pausa breve arriba y baja de forma controlada."),
    ExerciseCatalogEntry("db-curl", "Curl de bíceps", "Brazos", "Mancuernas", "Bíceps", "Mantén el codo estable y evita impulsarte."),
    ExerciseCatalogEntry("triceps-extension", "Extensión de tríceps", "Brazos", "Mancuerna", "Tríceps", "Usa un recorrido cómodo y controla la fase de descenso."),
    ExerciseCatalogEntry("split-squat", "Sentadilla dividida", "Pierna", "Peso corporal · mancuernas opcionales", "Cuádriceps · glúteos", "Mantén una base estable y desciende solo hasta un rango cómodo."),
    ExerciseCatalogEntry("reverse-lunge", "Zancada hacia atrás", "Pierna", "Peso corporal · mancuernas opcionales", "Glúteos · cuádriceps", "Da un paso atrás controlado y conserva el equilibrio."),
    ExerciseCatalogEntry("step-up", "Subida al cajón", "Pierna", "Cajón o banco estable", "Glúteos · cuádriceps", "Usa una altura estable que permita subir sin impulso."),
    ExerciseCatalogEntry("sumo-squat", "Sentadilla sumo", "Pierna", "Mancuerna opcional", "Aductores · glúteos · cuádriceps", "Coloca los pies en una apertura cómoda y mantén las rodillas alineadas."),
    ExerciseCatalogEntry("hip-thrust", "Empuje de cadera", "Cadera", "Banco estable · mancuerna opcional", "Glúteos", "Apoya la espalda en una superficie estable y evita arquear la zona lumbar."),
    ExerciseCatalogEntry("single-leg-glute-bridge", "Puente de glúteo unilateral", "Cadera", "Suelo", "Glúteos", "Eleva la pelvis sin rotar y reduce el recorrido si pierdes estabilidad."),
    ExerciseCatalogEntry("leg-extension", "Extensión de rodilla en máquina", "Pierna", "Máquina", "Cuádriceps", "Ajusta el eje de la máquina y controla ambos sentidos del movimiento."),
    ExerciseCatalogEntry("leg-curl", "Curl femoral en máquina", "Pierna", "Máquina", "Isquiosurales", "Ajusta el apoyo y evita movimientos bruscos."),
    ExerciseCatalogEntry("push-up", "Flexiones", "Empuje", "Suelo", "Pectoral · tríceps · hombros", "Mantén el cuerpo alineado; eleva las manos si necesitas ajustar la dificultad."),
    ExerciseCatalogEntry("incline-push-up", "Flexiones inclinadas", "Empuje", "Banco o apoyo estable", "Pectoral · tríceps", "Usa un apoyo firme y conserva el control del tronco."),
    ExerciseCatalogEntry("db-bench-press", "Press de banca con mancuernas", "Empuje", "Mancuernas · banco", "Pectoral · tríceps", "Mantén las muñecas estables y utiliza un recorrido controlado."),
    ExerciseCatalogEntry("chest-supported-row", "Remo con pecho apoyado", "Tracción", "Banco inclinado · mancuernas", "Espalda · bíceps", "Apoya el torso y evita elevar los hombros al tirar."),
    ExerciseCatalogEntry("seated-cable-row", "Remo sentado en polea", "Tracción", "Polea", "Espalda · bíceps", "Tracciona sin balancear el tronco y vuelve lentamente."),
    ExerciseCatalogEntry("face-pull", "Face pull", "Tracción", "Polea · cuerda", "Deltoides posterior · espalda alta", "Lleva la cuerda hacia la cara con control y sin forzar el hombro."),
    ExerciseCatalogEntry("lateral-raise", "Elevación lateral con mancuernas", "Empuje", "Mancuernas", "Deltoides lateral", "Eleva hasta un rango cómodo sin impulso ni balanceo."),
    ExerciseCatalogEntry("rear-delt-fly", "Apertura posterior", "Tracción", "Mancuernas · banco opcional", "Deltoides posterior · espalda alta", "Mantén una ligera flexión de codos y evita encoger los hombros."),
    ExerciseCatalogEntry("hammer-curl", "Curl martillo", "Brazos", "Mancuernas", "Bíceps · braquial · antebrazo", "Mantén las palmas enfrentadas y evita impulsarte."),
    ExerciseCatalogEntry("cable-triceps-pushdown", "Extensión de tríceps en polea", "Brazos", "Polea · cuerda o barra", "Tríceps", "Mantén los codos cerca del cuerpo y controla el retorno."),
    ExerciseCatalogEntry("plank", "Plancha frontal", "Core", "Suelo", "Core", "Mantén una posición estable y termina antes de perder la alineación."),
    ExerciseCatalogEntry("side-plank", "Plancha lateral", "Core", "Suelo", "Oblicuos · core", "Ajusta la palanca apoyando las rodillas si lo necesitas."),
    ExerciseCatalogEntry("bird-dog", "Bird dog", "Core", "Suelo", "Core · estabilizadores", "Extiende brazo y pierna contrarios sin rotar la pelvis."),
    ExerciseCatalogEntry("pallof-press", "Press Pallof", "Core", "Polea o banda", "Core", "Resiste la rotación manteniendo una postura cómoda y estable."),
    ExerciseCatalogEntry("band-pull-apart", "Apertura con banda", "Tracción", "Banda elástica", "Espalda alta · deltoides posterior", "Separa las manos sin elevar los hombros y controla el regreso.")
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExerciseLibraryCard(onAddExercise: (ExerciseCatalogEntry) -> Unit, showAddAction: Boolean = true) {
    var query by remember { mutableStateOf("") }
    var selectedPattern by remember { mutableStateOf("Todos") }
    var selectedEquipment by remember { mutableStateOf("Todo el material") }
    val patterns = listOf("Todos", "Pierna", "Bisagra", "Empuje", "Tracción", "Cadera", "Core", "Brazos")
    val equipmentFilters = listOf("Todo el material", "Mancuernas", "Peso corporal", "Polea", "Máquina", "Banda", "Banco", "Suelo")
    val filtered = StarterExerciseCatalog.filter { exercise ->
        val equipmentMatches = when (selectedEquipment) {
            "Todo el material" -> true
            "Mancuernas" -> exercise.equipment.contains("Mancuerna", ignoreCase = true)
            "Peso corporal" -> exercise.equipment.contains("Peso corporal", ignoreCase = true) || exercise.equipment == "Suelo"
            "Polea" -> exercise.equipment.contains("Polea", ignoreCase = true)
            "Máquina" -> exercise.equipment.contains("Máquina", ignoreCase = true)
            "Banda" -> exercise.equipment.contains("Banda", ignoreCase = true)
            "Banco" -> exercise.equipment.contains("Banco", ignoreCase = true)
            "Suelo" -> exercise.equipment.contains("Suelo", ignoreCase = true)
            else -> true
        }
        (selectedPattern == "Todos" || exercise.pattern == selectedPattern) &&
            equipmentMatches &&
            (query.isBlank() || listOf(exercise.name, exercise.muscles, exercise.equipment).any { it.contains(query, ignoreCase = true) })
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("BIBLIOTECA · CATÁLOGO INICIAL", style = MaterialTheme.typography.labelMedium, color = TempleTokens.action)
            Text("Encuentra tu movimiento", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("Una selección inicial, ampliable con ejercicios propios. Filtra por patrón y material.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Buscar ejercicio, músculo o material") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        androidx.compose.foundation.layout.FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            patterns.forEach { pattern ->
                FilterChip(selected = selectedPattern == pattern, onClick = { selectedPattern = pattern }, label = { Text(pattern) })
            }
        }
        Text("MATERIAL", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        androidx.compose.foundation.layout.FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            equipmentFilters.forEach { equipment ->
                FilterChip(
                    selected = selectedEquipment == equipment,
                    onClick = { selectedEquipment = equipment },
                    label = { Text(equipment) }
                )
            }
        }
        Text("${filtered.size} ejercicios", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        filtered.forEach { exercise ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.24f))
            ) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(exercise.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("${exercise.pattern} · ${exercise.equipment}", style = MaterialTheme.typography.labelSmall, color = TempleTokens.action)
                    Text(exercise.muscles, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(exercise.description, style = MaterialTheme.typography.bodySmall)
                    if (showAddAction) {
                        OutlinedButton(onClick = { onAddExercise(exercise) }, modifier = Modifier.fillMaxWidth()) {
                            Text("Añadir a mi rutina")
                        }
                    }
                }
            }
        }
        if (filtered.isEmpty()) Text("No hay ejercicios con esos filtros. Prueba otra búsqueda.", style = MaterialTheme.typography.bodyMedium)
        Text(
            if (showAddAction) "Los ejercicios son una biblioteca inicial de referencia. Revisa la técnica y adapta el movimiento a tus posibilidades."
            else "Explora el catálogo aquí. Para insertar un ejercicio sin perder tu borrador, usa el selector de biblioteca dentro del constructor de rutinas.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}


@Composable
fun RoutineTemplatePicker(onSelectTemplate: (String) -> Unit) {
    var expandedTemplateId by remember { mutableStateOf<String?>(null) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("PUNTO DE PARTIDA", style = MaterialTheme.typography.labelMedium, color = TempleTokens.action)
            Text("Plantillas editables", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("No son prescripciones. Elige una estructura y revisa todos sus ejercicios y parámetros antes de guardarla.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Elegir otra plantilla sustituye el contenido actual del editor. Guarda primero los cambios que quieras conservar.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        StarterRoutineTemplates.forEach { template ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.24f))
            ) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("PROPUESTA EDITABLE", style = MaterialTheme.typography.labelSmall, color = TempleTokens.action)
                    Text(template.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(template.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${template.focus} · ${template.days.sumOf { it.exercises.size }} ejercicios", style = MaterialTheme.typography.labelSmall)
                    TextButton(onClick = { expandedTemplateId = if (expandedTemplateId == template.id) null else template.id }, modifier = Modifier.fillMaxWidth()) {
                        Text(if (expandedTemplateId == template.id) "Ocultar detalle" else "Ver sesiones y ejercicios")
                    }
                    if (expandedTemplateId == template.id) {
                        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            template.days.forEach { day ->
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(day.label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    day.exercises.forEach { item ->
                                        val exerciseName = StarterExerciseCatalog.firstOrNull { it.id == item.exerciseId }?.name ?: item.exerciseId
                                        Text("$exerciseName — ${item.sets} series · ${item.repsMin}–${item.repsMax} rep. · ${item.restSeconds}s descanso", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                    OutlinedButton(onClick = { onSelectTemplate(template.id) }, modifier = Modifier.fillMaxWidth()) {
                        Text("Usar esta plantilla")
                    }
                }
            }
        }
    }
}
