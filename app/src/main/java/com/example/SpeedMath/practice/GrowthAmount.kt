package com.example.SpeedMath.practice

import com.example.SpeedMath.model.Question
import kotlin.random.Random

class GrowthAmount : PracticeGenerator {
    val name: String = "增长量计算"

    override fun generate(): Question {
        // 1. 随机生成基期 (作为幕后数据)
        val base = Random.nextInt(1000, 50000)

        // 2. 随机生成增长率
        // 为了让题目更有训练价值，我们可以混合“随机小数”和“常见特征分数”
        // 但为了保持代码简单，先使用 1% ~ 30% 的随机增长率
        val rate = Random.nextDouble(0.01, 0.30)

        // 3. 计算现期 (题目给出的已知条件)
        val current = (base * (1 + rate)).toInt()

        // 4. 计算精确的增长量 (现期 - 基期)
        // 公式：Current / (1+r) * r，但最准的是直接用 (Current - Base)
        val exactAmount = (current - base).toDouble()

        // 5. 存储答案 (直接存整数)
        return Question(
            expression = "现期: $current\n增长率: ${String.format("%.1f", rate * 100)}%\n增长量 ≈",
            answer = exactAmount.toInt(),
            typeName = name
        )
    }
}