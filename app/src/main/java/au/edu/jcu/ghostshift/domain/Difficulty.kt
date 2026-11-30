package au.edu.jcu.ghostshift.domain

/** How much each hint and each wrong answer raises the trace meter. */
enum class Difficulty(val label: String, val hintCost: Int, val wrongAnswerPenalty: Int) {
    EASY("Trainee", hintCost = 3, wrongAnswerPenalty = 5),
    NORMAL("Analyst", hintCost = 5, wrongAnswerPenalty = 10),
    HARD("Red team", hintCost = 10, wrongAnswerPenalty = 20),
}

data class UserSettings(
    val difficulty: Difficulty = Difficulty.NORMAL,
    val soundOn: Boolean = true,
    val reducedMotion: Boolean = false,
)
