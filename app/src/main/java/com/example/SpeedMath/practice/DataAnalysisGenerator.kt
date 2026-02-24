package com.example.SpeedMath.practice

import com.example.SpeedMath.model.Question
import kotlin.random.Random

// 定义枚举模式
enum class AnalysisMode {
    FIND_RATE,    // 求增长率
    FIND_PRESENT, // 求现期
    FIND_BASE,    // 求基期
    MIXED         // 混合随机
}

class DataAnalysisGenerator(
    private val mode: AnalysisMode
) : PracticeGenerator {

    // 动态生成名称，用于统计
    val name: String = when (mode) {
        AnalysisMode.FIND_RATE -> "求增长率"
        AnalysisMode.FIND_PRESENT -> "求现期"
        AnalysisMode.FIND_BASE -> "求基期"
        AnalysisMode.MIXED -> "资料分析混合"
    }

    override fun generate(): Question {
        // 1. 确定当前题目类型 (如果是混合模式，则随机选一种)
        val currentType = if (mode == AnalysisMode.MIXED) {
            val types = listOf(AnalysisMode.FIND_RATE, AnalysisMode.FIND_PRESENT, AnalysisMode.FIND_BASE)
            types[Random.nextInt(types.size)]
        } else {
            mode
        }

        // 2. 随机生成基期 (3位数到5位数：100 ~ 99999)
        // 使用 nextInt(100, 100000) 覆盖范围
        val base = Random.nextInt(100, 100000)

        // 3. 随机生成增长率 (1.0% ~ 50.0%)
        // 生成 double，例如 0.154 代表 15.4%
        val rate = Random.nextDouble(0.01, 0.50)

        // 4. 计算现期
        val current = (base * (1 + rate)).toInt()

        // 5. 根据类型构造题目
        return when (currentType) {
            AnalysisMode.FIND_RATE -> {
                // 求增长率：现期 ÷ 基期 - 1
                // 真实增长率 %
                val realRatePercent = (current - base).toDouble() / base.toDouble() * 100.0
                // 存储规则：百分数 * 10 存为整数 (保留1位小数)
                val storedAnswer = (realRatePercent * 10).toInt()

                Question(
                    expression = "现期: $current\n基期: $base\n增长率(%) ≈",
                    answer = storedAnswer,
                    typeName = "资料分析-求增长率" // 特殊 TypeName 用于 Controller 识别
                )
            }

            AnalysisMode.FIND_PRESENT -> {
                // 求现期：基期 × (1 + r)
                // 存储规则：直接存整数数值
                Question(
                    expression = "基期: $base\n增长率: ${String.format("%.1f", rate * 100)}%\n现期 ≈",
                    answer = current,
                    typeName = "资料分析-求数值" // 现期和基期都是求数值，逻辑一样
                )
            }

            AnalysisMode.FIND_BASE -> {
                // 求基期：现期 ÷ (1 + r)
                // 存储规则：直接存整数数值
                Question(
                    expression = "现期: $current\n增长率: ${String.format("%.1f", rate * 100)}%\n基期 ≈",
                    answer = base,
                    typeName = "资料分析-求数值"
                )
            }

            else -> throw IllegalStateException("Impossible state")
        }
    }
}