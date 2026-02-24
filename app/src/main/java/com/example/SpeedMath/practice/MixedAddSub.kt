package com.example.SpeedMath.practice

import com.example.SpeedMath.model.Question
import kotlin.random.Random

class MixedAddSub : PracticeGenerator {
    override fun generate(): Question {
        val isAddition = Random.nextBoolean()

        if (isAddition) {
            // 四位数 + 二位数或三位数
            val num1 = Random.nextInt(1000, 10000)
            val num2 = Random.nextInt(10, 1000) // 10-999
            return Question(
                expression = "$num1 + $num2",
                answer = num1 + num2,
                typeName = "MixedAddSub"  // 去掉.toString()
            )
        } else {
            // 减法：确保结果为非负数
            val num1 = Random.nextInt(1000, 10000)
            val num2 = Random.nextInt(10, 1000)
            return if (num1 >= num2) {
                Question(
                    expression = "$num1 - $num2",
                    answer = num1 - num2,
                    typeName = "MixedAddSub"  // 去掉.toString()
                )
            } else {
                Question(
                    expression = "$num2 - $num1",
                    answer = num2 - num1,
                    typeName = "MixedAddSub"  // 去掉.toString()
                )
            }
        }
    }
}