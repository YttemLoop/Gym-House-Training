package com.yttem.gymhousetraining

data class RoutineTemplate(
    val id: String,
    val name: String,
    val description: String,
    val focus: String,
    val days: List<RoutineDay>
)

/**
 * Reference starting points, not prescriptions. The user can edit every parameter
 * before saving a version as an app proposal.
 */
val StarterRoutineTemplates = listOf(
    RoutineTemplate(
        id = "full-body-2-days",
        name = "Cuerpo completo · 2 días",
        description = "Dos sesiones equilibradas con ejercicios básicos y material habitual.",
        focus = "Fuerza general · 2 sesiones",
        days = listOf(
            RoutineDay("template-a", "Sesión A", listOf(
                RoutineExercise("tpl-a-1", "goblet-squat", 3, 8, 12, restSeconds = 90),
                RoutineExercise("tpl-a-2", "db-floor-press", 3, 8, 12, restSeconds = 90),
                RoutineExercise("tpl-a-3", "one-arm-db-row", 3, 8, 12, restSeconds = 75),
                RoutineExercise("tpl-a-4", "dead-bug", 2, 8, 10, restSeconds = 45)
            )),
            RoutineDay("template-b", "Sesión B", listOf(
                RoutineExercise("tpl-b-1", "db-romanian-deadlift", 3, 8, 10, restSeconds = 90),
                RoutineExercise("tpl-b-2", "incline-db-press", 3, 8, 12, restSeconds = 90),
                RoutineExercise("tpl-b-3", "glute-bridge", 3, 10, 15, restSeconds = 60),
                RoutineExercise("tpl-b-4", "calf-raise", 2, 12, 15, restSeconds = 45)
            ))
        )
    ),
    RoutineTemplate(
        id = "upper-lower-4-days",
        name = "Torso / Pierna · 4 días",
        description = "Alterna sesiones de torso y pierna para repartir el trabajo semanal.",
        focus = "División torso/pierna · 4 sesiones",
        days = listOf(
            RoutineDay("upper-a", "Torso A", listOf(
                RoutineExercise("up-a-1", "db-floor-press", 3, 8, 12, restSeconds = 90),
                RoutineExercise("up-a-2", "one-arm-db-row", 3, 8, 12, restSeconds = 90),
                RoutineExercise("up-a-3", "db-shoulder-press", 2, 8, 12, restSeconds = 75),
                RoutineExercise("up-a-4", "db-curl", 2, 10, 15, restSeconds = 60)
            )),
            RoutineDay("lower-a", "Pierna A", listOf(
                RoutineExercise("lo-a-1", "goblet-squat", 3, 8, 12, restSeconds = 90),
                RoutineExercise("lo-a-2", "db-romanian-deadlift", 3, 8, 10, restSeconds = 90),
                RoutineExercise("lo-a-3", "glute-bridge", 2, 10, 15, restSeconds = 60),
                RoutineExercise("lo-a-4", "calf-raise", 2, 12, 15, restSeconds = 45)
            )),
            RoutineDay("upper-b", "Torso B", listOf(
                RoutineExercise("up-b-1", "incline-db-press", 3, 8, 12, restSeconds = 90),
                RoutineExercise("up-b-2", "lat-pulldown", 3, 8, 12, restSeconds = 90),
                RoutineExercise("up-b-3", "db-shoulder-press", 2, 8, 12, restSeconds = 75),
                RoutineExercise("up-b-4", "triceps-extension", 2, 10, 15, restSeconds = 60)
            )),
            RoutineDay("lower-b", "Pierna B", listOf(
                RoutineExercise("lo-b-1", "goblet-squat", 3, 10, 12, restSeconds = 90),
                RoutineExercise("lo-b-2", "glute-bridge", 3, 10, 15, restSeconds = 60),
                RoutineExercise("lo-b-3", "db-romanian-deadlift", 2, 10, 12, restSeconds = 90),
                RoutineExercise("lo-b-4", "dead-bug", 2, 8, 10, restSeconds = 45)
            ))
        )
    ),
    RoutineTemplate(
        id = "express-3-days",
        name = "Sesiones breves · 3 días",
        description = "Una estructura compacta para días con menos tiempo disponible.",
        focus = "Sesiones compactas · 3 sesiones",
        days = listOf(
            RoutineDay("express-a", "Día A", listOf(
                RoutineExercise("ex-a-1", "goblet-squat", 2, 8, 12, restSeconds = 75),
                RoutineExercise("ex-a-2", "db-floor-press", 2, 8, 12, restSeconds = 75),
                RoutineExercise("ex-a-3", "one-arm-db-row", 2, 8, 12, restSeconds = 60)
            )),
            RoutineDay("express-b", "Día B", listOf(
                RoutineExercise("ex-b-1", "db-romanian-deadlift", 2, 8, 12, restSeconds = 75),
                RoutineExercise("ex-b-2", "db-shoulder-press", 2, 8, 12, restSeconds = 60),
                RoutineExercise("ex-b-3", "glute-bridge", 2, 10, 15, restSeconds = 60)
            )),
            RoutineDay("express-c", "Día C", listOf(
                RoutineExercise("ex-c-1", "calf-raise", 2, 12, 15, restSeconds = 45),
                RoutineExercise("ex-c-2", "db-curl", 2, 10, 15, restSeconds = 45),
                RoutineExercise("ex-c-3", "dead-bug", 2, 8, 10, restSeconds = 45)
            ))
        )
    )
)
