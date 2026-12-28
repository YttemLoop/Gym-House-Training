package com.yttem.gymhousetraining

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE IF NOT EXISTS workout_sessions (
                id TEXT NOT NULL PRIMARY KEY,
                name TEXT NOT NULL,
                status TEXT NOT NULL,
                locationName TEXT,
                sourceRoutineId TEXT,
                sourceRoutineVersionId TEXT,
                startedAtEpochMillis INTEGER NOT NULL,
                updatedAtEpochMillis INTEGER NOT NULL,
                finishedAtEpochMillis INTEGER,
                restTimerStatus TEXT NOT NULL,
                restTimerDurationSeconds INTEGER,
                restTimerRemainingSeconds INTEGER,
                restTimerDeadlineEpochMillis INTEGER
            )"""
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS index_workout_sessions_status_startedAtEpochMillis " +
                "ON workout_sessions(status, startedAtEpochMillis)"
        )
        db.execSQL(
            """CREATE TABLE IF NOT EXISTS workout_session_exercises (
                id TEXT NOT NULL PRIMARY KEY,
                sessionId TEXT NOT NULL,
                position INTEGER NOT NULL,
                sourceRoutineExerciseId TEXT,
                exerciseId TEXT,
                exerciseNameSnapshot TEXT NOT NULL,
                plannedSets INTEGER,
                repsMin INTEGER,
                repsMax INTEGER,
                loadValue REAL,
                loadUnit TEXT NOT NULL,
                restSeconds INTEGER,
                FOREIGN KEY(sessionId) REFERENCES workout_sessions(id) ON UPDATE NO ACTION ON DELETE CASCADE
            )"""
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS index_workout_session_exercises_sessionId " +
                "ON workout_session_exercises(sessionId)"
        )
        db.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS index_workout_session_exercises_sessionId_position " +
                "ON workout_session_exercises(sessionId, position)"
        )
        db.execSQL(
            """CREATE TABLE IF NOT EXISTS workout_sets (
                id TEXT NOT NULL PRIMARY KEY,
                sessionExerciseId TEXT NOT NULL,
                position INTEGER NOT NULL,
                loadValue REAL NOT NULL,
                loadUnit TEXT NOT NULL,
                repetitions INTEGER NOT NULL,
                rpe REAL,
                rir INTEGER,
                status TEXT NOT NULL,
                completedAtEpochMillis INTEGER,
                note TEXT,
                FOREIGN KEY(sessionExerciseId) REFERENCES workout_session_exercises(id) ON UPDATE NO ACTION ON DELETE CASCADE
            )"""
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS index_workout_sets_sessionExerciseId " +
                "ON workout_sets(sessionExerciseId)"
        )
        db.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS index_workout_sets_sessionExerciseId_position " +
                "ON workout_sets(sessionExerciseId, position)"
        )
    }
}
