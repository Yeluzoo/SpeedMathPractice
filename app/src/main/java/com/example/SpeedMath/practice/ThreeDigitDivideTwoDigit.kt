package com.example.SpeedMath.practice

import com.example.SpeedMath.model.Question
import kotlin.random.Random

class ThreeDigitDivideTwoDigit : PracticeGenerator {
    override fun generate(): Question {
        // 确保能整除
        val divisor = Random.nextInt(10, 100) // 10-99
        val quotient = Random.nextInt(2, 50)  // 2-49（避免太小或太大）
        val dividend = divisor * quotient

        // 确保被除数是三位数
        if (dividend < 100 || dividend >= 1000) {
            // 重新生成合适的商
            val validQuotient = Random.nextInt(2, 10) // 2-9，确保乘积在100-999之间
            val validDividend = divisor * validQuotient
            return Question(
                expression = "$validDividend ÷ $divisor",
                answer = validQuotient,
                typeName = "ThreeDigitDivideTwoDigit"  // 去掉.toString()
            )
        }

        return Question(
            expression = "$dividend ÷ $divisor",
            answer = quotient,
            typeName = "ThreeDigitDivideTwoDigit"  // 去掉.toString()
        )
    }
}