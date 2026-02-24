package com.example.SpeedMath.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.SpeedMath.model.StatisticsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlin.random.Random

class RecommendationViewModel : ViewModel() {

    private val _recommended =
        MutableStateFlow<List<Pair<String, String>>>(emptyList())
    val recommended: StateFlow<List<Pair<String, String>>> = _recommended

    /** 题型 key → 中文名（与你 Practice 使用的 key 对齐） */
    private val nameMap: Map<String, String> = mapOf(
        "two_add_sub" to "两位数加减",
        "make_hundred" to "凑整百",
        "three_digit_add" to "三位数加法",
        "multi_add" to "多数相加",
        "three_digit_sub" to "三位数减法",
        "three_digit_add_sub" to "三位数加减",
        "mixed_add_sub" to "混合加减",
        "two_digit_mul_one" to "两位数×一位数",
        "two_digit_mul_11" to "两位数×11",
        "two_digit_mul_15" to "两位数×15",
        "two_digit_mul_two" to "两位数×两位数",
        "three_digit_mul_one" to "三位数×一位数",
        "common_squares" to "常见平方数",
        "three_digit_div_one" to "三位数÷一位数",
        "three_digit_div_two" to "三位数÷两位数",
        "five_digit_div_three" to "五位数÷三位数",
        "multi_estimation" to "乘法估算",
        "three_div_four" to "三位数÷四位数"
    )

    /** 对外调用：生成推荐练习 */
    fun loadRecommendations() {
        viewModelScope.launch {
            val all = StatisticsRepository.getAll()

            val result = mutableListOf<Pair<String, String>>()

            /* ========= 1️⃣ 高错误率推荐 ========= */
            val errorHeavy: List<Pair<String, String>> = all
                .groupBy { it.questionType }
                .mapValues { (_, list) ->
                    list.count { !it.correct }.toFloat() / list.size
                }
                .filter { it.value >= 0.4f }           // 错误率 ≥ 40%
                .toList()
                .sortedByDescending { it.second }
                .take(2)
                .mapNotNull { (type, _) ->
                    nameMap[type]?.let { name ->
                        name to type
                    }
                }

            result.addAll(errorHeavy)

            /* ========= 2️⃣ 随机补足 ========= */
            val remaining = nameMap
                .filterKeys { key -> result.none { it.second == key } }
                .toList()
                .shuffled(Random(System.currentTimeMillis()))
                .take(4 - result.size)
                .map { (key, value) ->
                    value to key
                }


            result.addAll(remaining)

            _recommended.value = result
        }
    }
}
