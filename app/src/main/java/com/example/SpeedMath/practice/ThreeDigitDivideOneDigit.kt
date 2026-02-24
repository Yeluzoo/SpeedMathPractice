package com.example.SpeedMath.practice

import com.example.SpeedMath.model.Question
import kotlin.random.Random

class ThreeDigitDivideOneDigit : PracticeGenerator {
    override fun generate(): Question {
        // 确保能整除
        val divisor = Random.nextInt(2, 10) // 2-9
        val quotient = Random.nextInt(100, 500) // 确保乘积是三位数
        val dividend = divisor * quotient

        // 确保被除数是三位数且能整除
        return if (dividend in 100..999) {
            Question(
                expression = "$dividend ÷ $divisor",
                answer = quotient,
                typeName = "ThreeDigitDivideOneDigit"
            )
        } else {
            // 如果不符合条件，重新生成
            val adjustedQuotient = Random.nextInt(12, 100) // 12-99
            val validDividend = divisor * adjustedQuotient
            if (validDividend in 100..999) {
                Question(
                    expression = "$validDividend ÷ $divisor",
                    answer = adjustedQuotient,
                    typeName = "ThreeDigitDivideOneDigit"
                )
            } else {
                // 备用方案
                Question(
                    expression = "100 ÷ 2",
                    answer = 50,
                    typeName = "ThreeDigitDivideOneDigit"
                )
            }
        }
    }
}