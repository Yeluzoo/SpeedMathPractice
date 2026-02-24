package com.example.SpeedMath.practice

import com.example.SpeedMath.model.Question
import kotlin.random.Random

class ThreeDigitSubtraction : PracticeGenerator {
    override fun generate(): Question {
        // 确保减法的结果为正数
        val num1 = Random.nextInt(100, 1000)
        val num2 = Random.nextInt(100, 1000)
        val larger = maxOf(num1, num2)
        val smaller = minOf(num1, num2)
        return Question(
            expression = "$larger - $smaller",
            answer = larger - smaller,
            typeName = "ThreeDigitSubtraction"
        )
    }
}