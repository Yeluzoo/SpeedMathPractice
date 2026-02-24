package com.example.SpeedMath.practice

import com.example.SpeedMath.model.Question
import kotlin.random.Random

class MultiNumberAddition : PracticeGenerator {
    override fun generate(): Question {
        // 生成4个两位数
        val numbers = List(4) { Random.nextInt(10, 100) }
        val sum = numbers.sum()

        // 构建表达式：a + b + c + d
        val expression = numbers.joinToString(" + ")

        return Question(
            expression = expression,
            answer = sum,
            typeName = "MultiplicationEstimation"
        )
    }
}