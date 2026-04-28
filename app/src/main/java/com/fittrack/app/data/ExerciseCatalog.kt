package com.fittrack.app.data

data class CatalogExercise(
    val name: String,
    val category: String,
    val defaultSets: Int = 3,
    val defaultReps: Int = 10
)

object ExerciseCatalog {

    val categories = listOf(
        "Chest", "Back", "Shoulders", "Biceps", "Triceps",
        "Legs", "Abs / Core", "Cardio"
    )

    private val exercises = listOf(
        // ── Chest ──────────────────────────────────────────
        CatalogExercise("Flat Barbell Bench Press", "Chest", 4, 8),
        CatalogExercise("Incline Barbell Bench Press", "Chest", 4, 8),
        CatalogExercise("Decline Barbell Bench Press", "Chest", 3, 10),
        CatalogExercise("Flat Dumbbell Press", "Chest", 3, 10),
        CatalogExercise("Incline Dumbbell Press", "Chest", 3, 10),
        CatalogExercise("Dumbbell Flyes", "Chest", 3, 12),
        CatalogExercise("Cable Crossover", "Chest", 3, 12),
        CatalogExercise("Push-ups", "Chest", 3, 15),
        CatalogExercise("Chest Dips", "Chest", 3, 10),
        CatalogExercise("Pec Deck Machine", "Chest", 3, 12),
        CatalogExercise("Machine Chest Press", "Chest", 3, 10),

        // ── Back ───────────────────────────────────────────
        CatalogExercise("Conventional Deadlift", "Back", 4, 6),
        CatalogExercise("Barbell Bent-Over Row", "Back", 4, 8),
        CatalogExercise("Pull-ups", "Back", 3, 8),
        CatalogExercise("Chin-ups", "Back", 3, 8),
        CatalogExercise("Lat Pulldown", "Back", 3, 10),
        CatalogExercise("Seated Cable Row", "Back", 3, 10),
        CatalogExercise("T-Bar Row", "Back", 3, 10),
        CatalogExercise("Single-Arm Dumbbell Row", "Back", 3, 10),
        CatalogExercise("Face Pulls", "Back", 3, 15),
        CatalogExercise("Hyperextensions", "Back", 3, 12),
        CatalogExercise("Straight-Arm Pulldown", "Back", 3, 12),

        // ── Shoulders ──────────────────────────────────────
        CatalogExercise("Overhead Barbell Press", "Shoulders", 4, 8),
        CatalogExercise("Seated Dumbbell Press", "Shoulders", 3, 10),
        CatalogExercise("Arnold Press", "Shoulders", 3, 10),
        CatalogExercise("Dumbbell Lateral Raise", "Shoulders", 3, 15),
        CatalogExercise("Cable Lateral Raise", "Shoulders", 3, 15),
        CatalogExercise("Front Raise", "Shoulders", 3, 12),
        CatalogExercise("Rear Delt Fly", "Shoulders", 3, 15),
        CatalogExercise("Upright Row", "Shoulders", 3, 10),
        CatalogExercise("Barbell Shrugs", "Shoulders", 4, 12),
        CatalogExercise("Dumbbell Shrugs", "Shoulders", 3, 12),

        // ── Biceps ─────────────────────────────────────────
        CatalogExercise("Standing Barbell Curl", "Biceps", 3, 10),
        CatalogExercise("EZ-Bar Curl", "Biceps", 3, 10),
        CatalogExercise("Dumbbell Bicep Curl", "Biceps", 3, 10),
        CatalogExercise("Hammer Curl", "Biceps", 3, 10),
        CatalogExercise("Preacher Curl", "Biceps", 3, 10),
        CatalogExercise("Concentration Curl", "Biceps", 3, 12),
        CatalogExercise("Cable Curl", "Biceps", 3, 12),
        CatalogExercise("Incline Dumbbell Curl", "Biceps", 3, 10),
        CatalogExercise("Spider Curl", "Biceps", 3, 10),

        // ── Triceps ────────────────────────────────────────
        CatalogExercise("Tricep Rope Pushdown", "Triceps", 3, 12),
        CatalogExercise("Tricep Bar Pushdown", "Triceps", 3, 12),
        CatalogExercise("Skull Crushers (Lying Tricep Extension)", "Triceps", 3, 10),
        CatalogExercise("Overhead Tricep Extension", "Triceps", 3, 10),
        CatalogExercise("Tricep Dips", "Triceps", 3, 10),
        CatalogExercise("Close-Grip Bench Press", "Triceps", 3, 8),
        CatalogExercise("Tricep Kickbacks", "Triceps", 3, 12),
        CatalogExercise("Diamond Push-ups", "Triceps", 3, 12),

        // ── Legs ───────────────────────────────────────────
        CatalogExercise("Barbell Back Squat", "Legs", 4, 8),
        CatalogExercise("Front Squat", "Legs", 3, 8),
        CatalogExercise("Leg Press", "Legs", 4, 10),
        CatalogExercise("Walking Lunges", "Legs", 3, 12),
        CatalogExercise("Bulgarian Split Squat", "Legs", 3, 10),
        CatalogExercise("Leg Extension", "Legs", 3, 12),
        CatalogExercise("Lying Leg Curl", "Legs", 3, 12),
        CatalogExercise("Seated Leg Curl", "Legs", 3, 12),
        CatalogExercise("Romanian Deadlift", "Legs", 3, 10),
        CatalogExercise("Standing Calf Raise", "Legs", 4, 15),
        CatalogExercise("Seated Calf Raise", "Legs", 3, 15),
        CatalogExercise("Hip Thrust", "Legs", 3, 10),
        CatalogExercise("Goblet Squat", "Legs", 3, 12),
        CatalogExercise("Hack Squat", "Legs", 3, 10),

        // ── Abs / Core ─────────────────────────────────────
        CatalogExercise("Crunches", "Abs / Core", 3, 20),
        CatalogExercise("Bicycle Crunches", "Abs / Core", 3, 20),
        CatalogExercise("Plank (seconds)", "Abs / Core", 3, 60),
        CatalogExercise("Side Plank (seconds)", "Abs / Core", 3, 30),
        CatalogExercise("Russian Twist", "Abs / Core", 3, 20),
        CatalogExercise("Hanging Leg Raise", "Abs / Core", 3, 12),
        CatalogExercise("Lying Leg Raise", "Abs / Core", 3, 15),
        CatalogExercise("Mountain Climbers", "Abs / Core", 3, 20),
        CatalogExercise("Ab Wheel Rollout", "Abs / Core", 3, 10),
        CatalogExercise("Cable Crunch", "Abs / Core", 3, 15),
        CatalogExercise("Dead Bug", "Abs / Core", 3, 12),
        CatalogExercise("V-ups", "Abs / Core", 3, 15),

        // ── Cardio ─────────────────────────────────────────
        CatalogExercise("Treadmill Running (minutes)", "Cardio", 1, 30),
        CatalogExercise("Treadmill Walking (minutes)", "Cardio", 1, 30),
        CatalogExercise("Stationary Cycling (minutes)", "Cardio", 1, 30),
        CatalogExercise("Elliptical Trainer (minutes)", "Cardio", 1, 25),
        CatalogExercise("Stair Climber (minutes)", "Cardio", 1, 20),
        CatalogExercise("Rowing Machine (minutes)", "Cardio", 1, 20),
        CatalogExercise("Jump Rope (minutes)", "Cardio", 3, 5),
        CatalogExercise("Swimming (minutes)", "Cardio", 1, 30),
        CatalogExercise("HIIT Sprints", "Cardio", 8, 1),
        CatalogExercise("Box Jumps", "Cardio", 3, 12),
        CatalogExercise("Battle Ropes (minutes)", "Cardio", 3, 1),
        CatalogExercise("Burpees", "Cardio", 3, 15)
    )

    fun getExercisesByCategory(category: String): List<CatalogExercise> {
        return exercises.filter { it.category == category }
    }

    fun getAllExercises(): List<CatalogExercise> = exercises

    fun searchExercises(query: String): List<CatalogExercise> {
        if (query.isBlank()) return exercises
        return exercises.filter {
            it.name.contains(query, ignoreCase = true) ||
            it.category.contains(query, ignoreCase = true)
        }
    }
}
