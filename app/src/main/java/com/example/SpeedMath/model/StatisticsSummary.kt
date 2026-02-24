package com.example.SpeedMath.model

data class StatisticsSummary(
    val totalCount: Int,
    val correctCount: Int,
    val accuracy: Double,

    val byDate: Map<String, Int>,              // 日期 -> 数量
    val byTypeCount: Map<String, Int>,          // 题型 -> 数量
    val byTypeAccuracy: Map<String, Double>     // 题型 -> 正确率
)
