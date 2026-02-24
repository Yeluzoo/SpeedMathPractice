package com.example.SpeedMath.practice

import com.example.SpeedMath.model.Question
import kotlin.random.Random

class ThreeDigitAddition : PracticeGenerator {
    override fun generate(): Question {
        val num1 = Random.nextInt(100, 1000)
        val num2 = Random.nextInt(100, 1000)
        return Question(
            expression = "$num1 + $num2",
            answer = num1 + num2,
            typeName = "ThreeDigitAddition" // 去掉.toString()
        )

    }
}