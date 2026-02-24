package com.example.SpeedMath.model

object StatisticsCalculator {

    fun calculate(records: List<StatisticsRecord>): StatisticsSummary {

        val totalCount = records.size
        val correctCount = records.count { it.correct }
        val accuracy =
            if (totalCount == 0) 0.0
            else correctCount.toDouble() / totalCount

        val byDate: Map<String, Int> =
            records.groupBy { it.date }
                .mapValues { it.value.size }

        val byTypeCount: Map<String, Int> =
            records.groupBy { it.questionType }
                .mapValues { it.value.size }

        val byTypeAccuracy: Map<String, Double> =
            records.groupBy { it.questionType }
                .mapValues { entry ->
                    val list = entry.value
                    val c = list.count { it.correct }
                    if (list.isEmpty()) 0.0 else c.toDouble() / list.size
                }

        return StatisticsSummary(
            totalCount = totalCount,
            correctCount = correctCount,
            accuracy = accuracy,
            byDate = byDate,
            byTypeCount = byTypeCount,
            byTypeAccuracy = byTypeAccuracy
        )
    }
}
