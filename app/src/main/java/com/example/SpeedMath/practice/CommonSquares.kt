package com.example.SpeedMath.practice

import com.example.SpeedMath.model.Question

class CommonSquares : PracticeGenerator {
    // 常见平方数的基数：11-20, 25, 30, 40, 50等
    private val commonBases = listOf(
        11, 12, 13, 14, 15, 16, 17, 18, 19, 20,
        25, 30, 40, 50, 60, 70, 80, 90, 100
    )

    override fun generate(): Question {
        val base = commonBases.random()
        return Question(
            expression = "$base²",
            answer = base * base,
            typeName = "CommonSquares"

        )
    }
}