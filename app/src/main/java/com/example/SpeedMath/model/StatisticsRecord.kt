package com.example.SpeedMath.model

data class StatisticsRecord(
    val timestamp: Long,
    val date: String,
    val questionType: String,
    val correct: Boolean,
    // 【新增】详细信息字段
    val expression: String = "", // 题目，默认为空以兼容旧数据
    val userAnswer: String = "", // 用户答案
    val resultText: String = ""  // 结果文本
)