package com.example.SpeedMath.practice

import com.example.SpeedMath.model.Question

class TwoDigitAddSub : PracticeGenerator {

    override fun generate(): Question {
        val a = (10..99).random()
        val b = (10..99).random()
        val add = listOf(true, false).random()

        return if (add) {
            Question(
                expression = "$a + $b",
                answer = a + b,
                typeName = "TwoDigitAddSub"
            )
        } else {
            Question(
                expression = "$a - $b",
                answer = a - b,
                typeName = "TwoDigitAddSub"
            )
        }
    }
}
