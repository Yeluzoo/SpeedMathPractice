package com.example.SpeedMath.practice

import com.example.SpeedMath.model.Question
import kotlin.random.Random

class MultiplicationEstimation : PracticeGenerator {
    override fun generate(): Question {
        val num1 = Random.nextInt(10, 100)
        val num2 = Random.nextInt(10, 100)
        val exactResult = num1 * num2

        // 允许5%误差，但我们的答案需要是整数
        // 这里我们返回精确值，让用户在输入时可以输入近似值
        // 实际应用中，应该在PracticeController中处理误差判断
        return Question(
            expression = "$num1 × $num2 ≈ ?",
            answer = exactResult,
            typeName = "MultiplicationEstimation"
        )
    }
}