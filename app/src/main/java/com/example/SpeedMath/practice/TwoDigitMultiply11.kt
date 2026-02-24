package com.example.SpeedMath.practice

import com.example.SpeedMath.model.Question
import kotlin.random.Random

class TwoDigitMultiply11 : PracticeGenerator {
    override fun generate(): Question {
        val twoDigit = Random.nextInt(10, 100)
        return Question(
            expression = "$twoDigit × 11",
            answer = twoDigit * 11,
            typeName = "TwoDigitMultiply11"
        )
    }
}