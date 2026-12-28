package com.yttem.gymhousetraining

import android.app.Application
import androidx.room.Room

class GymHouseTrainingApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

class AppContainer(application: Application) {
    private val database = Room.databaseBuilder(
        application,
        GymHouseDatabase::class.java,
        "gym-house-training.db"
    ).addMigrations(MIGRATION_1_2).build()

    val routineRepository: RoutineRepository = RoomRoutineRepository(database.routineDao())
    val workoutSessionRepository: WorkoutSessionRepository = RoomWorkoutSessionRepository(database.workoutSessionDao())
}
