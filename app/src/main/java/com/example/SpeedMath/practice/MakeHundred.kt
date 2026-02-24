package com.example.SpeedMath.practice

import com.example.SpeedMath.model.Question

class MakeHundred : PracticeGenerator {

    override fun generate(): Question {
        val num = (100..999).random()
        val hundred = ((num + 50) / 100) * 100
        val diff = hundred - num
        return Question("$num → $hundred", diff, typeName = "MakeHundred")

    }
}
