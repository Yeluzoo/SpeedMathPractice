package com.example.SpeedMath.practice

import com.example.SpeedMath.model.Question
import kotlin.random.Random

class SplitPercentPractice : PracticeGenerator {
    override fun generate(): Question {
        val threeOrFourDigit = Random.nextInt(100, 10000)
        val isDecimal = Random.nextInt(10) < 3 // 10道题里3道带小数

        val percentValue = if (isDecimal) {
            // 生成带一位小数的百分数，范围1-99.9
            (Random.nextInt(10, 1000) / 10.0).coerceIn(1.0, 99.9)
        } else {
            // 生成整数百分数，范围1-99
            Random.nextInt(1, 100).toDouble()
        }

        val expression = "$threeOrFourDigit × ${percentValue}%"
        val answer = threeOrFourDigit * percentValue / 100.0

        return Question(
            expression = expression,
            answer = answer.toInt(),
            typeName = "SplitPercentPractice"
        )
    }
}
