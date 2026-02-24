package com.example.SpeedMath.practice

import com.example.SpeedMath.model.Question
import kotlin.random.Random

class CharacteristicFraction : PracticeGenerator {
    // 【修改】去掉了 override
    val name: String = "特征分数"

    // 定义核心数据：分母 -> (精确百分比值, 显示的百分数文字)
    private val data = listOf(
        Triple(2, 50.0, "50%"),
        Triple(3, 33.33, "33.3%"),
        Triple(4, 25.0, "25%"),
        Triple(5, 20.0, "20%"),
        Triple(6, 16.67, "16.7%"),
        Triple(7, 14.28, "14.3%"),
        Triple(8, 12.5, "12.5%"),
        Triple(9, 11.11, "11.1%"),
        Triple(10, 10.0, "10%"),
        Triple(11, 9.09, "9.1%"),
        Triple(12, 8.33, "8.3%"),
        Triple(13, 7.69, "7.7%"),
        Triple(14, 7.14, "7.1%"),
        Triple(15, 6.67, "6.7%"),
        Triple(16, 6.25, "6.25%"),
        Triple(17, 5.88, "5.9%"),
        Triple(18, 5.56, "5.6%"),
        Triple(19, 5.26, "5.3%"),
        Triple(20, 5.0, "5%")
    )

    override fun generate(): Question {
        val item = data.random()
        val isFindDenominator = Random.nextBoolean()

        if (isFindDenominator) {
            // 模式1：给出百分数，求分母
            return Question(
                expression = "${item.third} ≈ 1 / __",
                answer = item.first, // 答案直接存分母整数
                typeName = "特征分数-求分母"
            )
        } else {
            // 模式2：给出分数，求百分数
            // 为了保留2位小数精度，将 14.28 乘 100 存为 1428
            return Question(
                expression = "1 / ${item.first} ≈ __ %",
                answer = (item.second * 100).toInt(),
                typeName = "特征分数-求百分比"
            )
        }
    }
}