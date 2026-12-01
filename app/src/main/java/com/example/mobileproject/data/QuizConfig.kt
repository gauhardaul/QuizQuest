package com.example.mobileproject.data

enum class QuizDifficulty(val label: String, val apiValue: String) {
    Easy("Easy", "easy"),
    Medium("Medium", "medium"),
    Hard("Hard", "hard")
}

data class QuizConfig(
    val difficulty: QuizDifficulty = QuizDifficulty.Medium,
    val amount: Int = 5
) {
    init {
        require(amount in supportedAmounts) { "Unsupported quiz size: $amount" }
    }

    companion object {
        val supportedAmounts: List<Int> = listOf(3, 5, 10)
    }
}
