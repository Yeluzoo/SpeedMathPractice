package com.example.SpeedMath.practice

import com.example.SpeedMath.model.Question
import kotlin.random.Random

class TwoDigitMultiplyOneDigit : PracticeGenerator {
    override fun generate(): Question {
        val twoDigit = Random.nextInt(10, 100)
        val oneDigit = Random.nextInt(1, 10) // 1-9
        return Question(
            expression = "$twoDigit × $oneDigit",
            answer = twoDigit * oneDigit,
            typeName = "TwoDigitMultiplyOneDigit"
        )
    }
}