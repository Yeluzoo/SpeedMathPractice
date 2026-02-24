package com.example.SpeedMath.practice

import com.example.SpeedMath.model.Question
import kotlin.random.Random

class ThreeDigitAddSub : PracticeGenerator {
    override fun generate(): Question {
        val num1 = Random.nextInt(100, 1000)
        val num2 = Random.nextInt(100, 1000)
        val isAddition = Random.nextBoolean()

        return if (isAddition) {
            Question(
                expression = "$num1 + $num2",
                answer = num1 + num2,
                typeName = "ThreeDigitAddSub" // 去掉.toString()
            )
        } else {
            // 确保减法结果为正数
            val larger = maxOf(num1, num2)
            val smaller = minOf(num1, num2)
            Question(
                expression = "$larger - $smaller",
                answer = larger - smaller,
                typeName = "ThreeDigitAddSub" // 去掉.toString()
            )
        }
    }
}