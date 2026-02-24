package com.example.SpeedMath.practice

import com.example.SpeedMath.model.Question
import kotlin.random.Random

class FractionDecimalConversion : PracticeGenerator {
    private val commonFractions = listOf(
        2 to "1/2",
        3 to "1/3",
        4 to "1/4",
        5 to "1/5",
        6 to "1/6",
        7 to "1/7",
        8 to "1/8",
        9 to "1/9"
    )

    override fun generate(): Question {
        val threeOrFourDigit = Random.nextInt(100, 10000)
        val (denominator, fractionStr) = commonFractions.random()
        val isMultiply = Random.nextBoolean()

        val (expression, answer) = if (isMultiply) {
            val decimalValue = 1.0 / denominator
            val formattedDecimal = String.format("%.3f", decimalValue).replaceFirst("\\.0+", "")
            "$threeOrFourDigit × $formattedDecimal" to (threeOrFourDigit * decimalValue)
        } else {
            "$threeOrFourDigit ÷ $denominator" to (threeOrFourDigit.toDouble() / denominator)
        }

        return Question(
            expression = expression,
            answer = answer.toInt(),
            typeName = "FractionDecimalConversion"
        )
    }
}
