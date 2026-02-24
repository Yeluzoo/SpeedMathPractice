package com.example.SpeedMath.practice

import com.example.SpeedMath.model.Question
import kotlin.random.Random

class TruncatedDivision : PracticeGenerator {
    // 移除 override，因为接口中没有定义 name 属性
    val name: String = "截位直除"

    override fun generate(): Question {
        val denominator = Random.nextInt(1000, 100000)
        val ratio = Random.nextDouble(0.05, 5.0)
        val numerator = (denominator * ratio).toInt()
        val finalDenominator = if (denominator == 0) 1 else denominator

        // 核心修改：为了配合 Question.answer 是 Int 的限制
        // 我们将答案扩大 1000 倍存储 (保留3位小数精度)
        val exactAnswer = numerator.toDouble() / finalDenominator.toDouble()
        val storedAnswer = (exactAnswer * 1000).toInt()

        return Question(
            expression = "$numerator ÷ $finalDenominator ≈",
            answer = storedAnswer, // 这里传入的是 Int
            typeName = name
        )
    }
}