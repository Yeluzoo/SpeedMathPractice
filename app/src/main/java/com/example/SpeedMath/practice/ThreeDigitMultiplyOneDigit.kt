package com.example.SpeedMath.practice

import com.example.SpeedMath.model.Question
import kotlin.random.Random

class ThreeDigitMultiplyOneDigit : PracticeGenerator {
    override fun generate(): Question {
        val threeDigit = Random.nextInt(100, 1000)
        val oneDigit = Random.nextInt(1, 10) // 1-9
        return Question(
            expression = "$threeDigit × $oneDigit",
            answer = threeDigit * oneDigit,
            typeName = "ThreeDigitMultiplyOneDigit"  // 去掉.toString()
        )
    }
}