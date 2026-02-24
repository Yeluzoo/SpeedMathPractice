package com.example.SpeedMath.practice

import com.example.SpeedMath.model.Question
import kotlin.random.Random

class ThreeDigitDivideFourDigit : PracticeGenerator {
    override fun generate(): Question {
        // 三位数 ÷ 四位数，结果是一个小数（0.0xx - 0.xxx）
        // 为了能用整数表示，我们乘以1000取整

        val numerator = Random.nextInt(100, 1000)    // 100-999
        val denominator = Random.nextInt(1000, 10000) // 1000-9999

        // 计算实际结果并乘以1000取整
        val exactResult = numerator.toDouble() / denominator.toDouble()
        val scaledResult = (exactResult * 1000).toInt() // 保留三位小数

        return Question(
            expression = "$numerator ÷ $denominator ≈ ? (保留三位小数)",
            answer = scaledResult,
            typeName = "ThreeDigitDivideFourDigit" // 用户需要输入乘以1000后的整数
        )
    }
}