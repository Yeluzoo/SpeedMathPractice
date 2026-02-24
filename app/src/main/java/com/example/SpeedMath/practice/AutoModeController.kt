package com.example.SpeedMath.practice

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.*
import com.example.SpeedMath.model.StatisticsRepository

class AutoModeController(
    private val generator: PracticeGenerator,
    private val onAnswerShown: () -> Unit,
    private val onNextQuestion: () -> Unit
) {
    private var timerJob: Job? = null
    private var answerDelayJob: Job? = null
    private val coroutineScope = CoroutineScope(Dispatchers.Main)

    private var initialCountdown = 5

    var isActive by mutableStateOf(false)
        private set

    var countdown by mutableStateOf(0)
        private set

    var question by mutableStateOf(generator.generate())
        private set

    var input by mutableStateOf("")
        private set

    var resultText by mutableStateOf("")
        private set

    var showAnswer by mutableStateOf(false)
        private set

    var answered by mutableStateOf(false)
        private set

    fun start(totalSeconds: Int) {
        stop()
        isActive = true
        initialCountdown = totalSeconds
        countdown = totalSeconds
        resetQuestion()

        timerJob = coroutineScope.launch {
            while (isActive && countdown > 0) {
                delay(1000)
                countdown--
                if (countdown == 0 && !answered) {
                    autoJudge()
                }
            }
        }
    }

    fun stop() {
        isActive = false
        timerJob?.cancel()
        answerDelayJob?.cancel()
        timerJob = null
        answerDelayJob = null
    }

    fun confirm() {
        if (!answered) {
            autoJudge()
        }
    }

    /** 辅助格式化函数 */
    private fun formatNumber(value: Double): String {
        return if (value % 1.0 == 0.0) {
            value.toLong().toString()
        } else {
            value.toString()
        }
    }

    private fun autoJudge() {
        if (answered) return

        answered = true
        showAnswer = true

        val ans = input.toDoubleOrNull()
        resultText = if (ans != null) {
            when {
                // 1. 特征分数 - 求分母
                question.typeName == "特征分数-求分母" -> {
                    if (ans == question.answer.toDouble()) "正确 ✅"
                    else "错误 ❌\n正确答案：${question.answer}\n你的答案：${formatNumber(ans)}"
                }

                // 2. 特征分数 - 求百分比
                question.typeName == "特征分数-求百分比" -> {
                    val correctVal = question.answer.toDouble() / 100.0
                    if (Math.abs(ans - correctVal) <= 0.2) "正确 ✅\n精确值：$correctVal%"
                    else "错误 ❌\n精确值：$correctVal%\n你的答案：${formatNumber(ans)}%"
                }

                // 3. 增长量计算
                question.typeName == "增长量计算" -> {
                    val correctVal = question.answer.toDouble()
                    val relativeError = if (correctVal == 0.0) Math.abs(ans - correctVal) else Math.abs(ans - correctVal) / correctVal
                    val lower = correctVal * 0.95
                    val upper = correctVal * 1.05
                    if (relativeError <= 0.05) "正确 ✅\n精确值：${formatNumber(correctVal)}"
                    else "错误 ❌\n精确值：${formatNumber(correctVal)}\n范围：${formatNumber(lower)} ~ ${formatNumber(upper)}\n你的答案：${formatNumber(ans)}"
                }

                // 4. 求增长率
                question.typeName == "资料分析-求增长率" || question.typeName == "增长率计算" -> {
                    val correctPercent = question.answer.toDouble() / 10.0
                    val relativeError = if (correctPercent == 0.0) Math.abs(ans - correctPercent) else Math.abs(ans - correctPercent) / Math.abs(correctPercent)
                    if (relativeError <= 0.10) "正确 ✅\n精确值：${String.format("%.1f", correctPercent)}%"
                    else "错误 ❌\n精确值：${String.format("%.1f", correctPercent)}%\n你的答案：${formatNumber(ans)}%"
                }

                // 5. 求数值 (现期/基期)
                question.typeName == "资料分析-求数值" -> {
                    val correctVal = question.answer.toDouble()
                    val relativeError = if (correctVal == 0.0) Math.abs(ans - correctVal) else Math.abs(ans - correctVal) / correctVal
                    if (relativeError <= 0.05) "正确 ✅\n精确值：${formatNumber(correctVal)}"
                    else "错误 ❌\n精确值：${formatNumber(correctVal)}\n你的答案：${formatNumber(ans)}"
                }

                // 6. 截位直除
                question.typeName == "截位直除" -> {
                    val correctDecimal = question.answer.toDouble() / 1000.0
                    val relativeError = if (correctDecimal == 0.0) Math.abs(ans - correctDecimal) else Math.abs(ans - correctDecimal) / correctDecimal
                    if (relativeError <= 0.05) "正确 ✅ (估算允许5%误差)"
                    else "错误 ❌\n精确值：${String.format("%.3f", correctDecimal)}\n你的答案：${formatNumber(ans)}"
                }

                // 7. 旧版 - 三位数除以四位数
                question.expression.contains("保留三位小数") -> {
                    val correctDecimal = question.answer.toDouble() / 1000.0
                    val relativeError = if (correctDecimal == 0.0) Math.abs(ans - correctDecimal) else Math.abs(ans - correctDecimal) / correctDecimal
                    if (relativeError <= 0.25) "正确 ✅"
                    else "错误 ❌\n正确答案：${String.format("%.3f", correctDecimal)}\n你的答案：$ans"
                }

                // 8. 通用估算
                question.expression.contains("≈") -> {
                    val correct = question.answer.toDouble()
                    val relativeError = if (correct == 0.0) Math.abs(ans - correct) else Math.abs(ans - correct) / correct
                    if (relativeError <= 0.05) "正确 ✅"
                    else "错误 ❌\n正确答案：$correct\n你的答案：$ans"
                }

                // 9. 精确匹配
                else -> {
                    if (ans == question.answer.toDouble()) "正确 ✅"
                    else "错误 ❌ 正确答案：${question.answer}，你的答案：$ans"
                }
            }
        } else {
            "错误 ❌ 请输入有效数字"
        }

        onAnswerShown()

        answerDelayJob = coroutineScope.launch {
            delay(1000)
            nextQuestion()
        }

        // 【关键修复】调用 StatisticsRepository.record 时传入完整的 5 个参数
        StatisticsRepository.record(
            questionType = question.typeName,
            correct = resultText.startsWith("正确"),
            expression = question.expression.replace("\n", " "),
            userAnswer = if (input.isEmpty()) "未作答" else input,
            resultText = resultText
        )
    }

    private fun nextQuestion() {
        timerJob?.cancel()
        timerJob = null
        question = generator.generate()
        resetQuestion()
        restartCountdown()
        onNextQuestion()
    }

    private fun resetQuestion() {
        input = ""
        resultText = ""
        showAnswer = false
        answered = false
    }

    private fun restartCountdown() {
        if (isActive) {
            countdown = initialCountdown
            timerJob = coroutineScope.launch {
                while (isActive && countdown > 0) {
                    delay(1000)
                    countdown--
                    if (countdown == 0 && !answered) {
                        autoJudge()
                    }
                }
            }
        }
    }

    fun updateCountdown(seconds: Int) {
        val wasActive = isActive
        timerJob?.cancel()
        timerJob = null
        initialCountdown = seconds
        countdown = seconds
        if (wasActive) {
            timerJob = coroutineScope.launch {
                while (isActive && countdown > 0) {
                    delay(1000)
                    countdown--
                    if (countdown == 0 && !answered) {
                        autoJudge()
                    }
                }
            }
        }
    }

    fun inputChar(c: String) {
        if (!answered) input += c
    }

    fun toggleSign() {
        if (!answered) {
            input = if (input.startsWith("-")) input.drop(1)
            else if (input.isNotEmpty()) "-$input"
            else "-"
        }
    }

    fun inputDot() {
        if (!answered && !input.contains(".")) input += "."
    }

    fun delete() {
        if (!answered && input.isNotEmpty()) input = input.dropLast(1)
    }

    fun clear() {
        if (!answered) {
            input = ""
            resultText = ""
        }
    }
}