package com.example.SpeedMath.practice

import com.example.SpeedMath.model.Question
import kotlin.random.Random

class TwoDigitMultiplyTwoDigit : PracticeGenerator {
    override fun generate(): Question {
        val num1 = Random.nextInt(10, 100)
        val num2 = Random.nextInt(10, 100)
        return Question(
            expression = "$num1 × $num2",
            answer = num1 * num2,
            typeName = "TwoDigitMultiplyTwoDigit"
        )
    }
}