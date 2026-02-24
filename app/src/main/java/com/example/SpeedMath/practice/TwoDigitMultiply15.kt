package com.example.SpeedMath.practice

import com.example.SpeedMath.model.Question
import kotlin.random.Random

class TwoDigitMultiply15 : PracticeGenerator {
    override fun generate(): Question {
        val twoDigit = Random.nextInt(10, 100)
        return Question(
            expression = "$twoDigit × 15",
            answer = twoDigit * 15,
            typeName = "TwoDigitMultiply15"  // 去掉.toString()
        )
    }
}