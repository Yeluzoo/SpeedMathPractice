package com.example.SpeedMath.practice

import com.example.SpeedMath.model.Question
import kotlin.random.Random

class FiveDigitDivideThreeDigit : PracticeGenerator {
    override fun generate(): Question {
        // 确保能整除
        val divisor = Random.nextInt(100, 1000) // 100-999
        val quotient = Random.nextInt(10, 100)  // 10-99（确保乘积是五位数）
        var dividend = divisor * quotient

        // 确保被除数是五位数（10000-99999）
        while (dividend < 10000 || dividend >= 100000) {
            // 调整商的范围
            val adjustedQuotient = Random.nextInt(
                maxOf(10, 10000 / divisor + 1),
                minOf(100, 99999 / divisor)
            )
            dividend = divisor * adjustedQuotient
        }

        return Question(
            expression = "$dividend ÷ $divisor",
            answer = quotient,
            typeName = "FiveDigitDivideThreeDigit"  // 去掉.toString()
        )
    }
}