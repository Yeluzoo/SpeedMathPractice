package com.example.SpeedMath.practice

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.SpeedMath.model.StatisticsRepository

class PracticeController(
    private val generator: PracticeGenerator
) {
    private var autoModeController: AutoModeController? = null

    var question by mutableStateOf(generator.generate())
        private set

    var input by mutableStateOf("")
        private set

    var resultText by mutableStateOf("")
        private set

    var seconds by mutableStateOf(0)
        private set

    var isAuto by mutableStateOf(false)
        private set

    var autoSeconds by mutableStateOf(5)
        private set

    var answered by mutableStateOf(false)
        private set

    val countdown get() = autoModeController?.countdown ?: 0
    val showAnswer get() = autoModeController?.showAnswer ?: false

    var isEditingTime by mutableStateOf(false)
        private set

    var timeInputText by mutableStateOf("")
        private set

    init {
        autoModeController = AutoModeController(
            generator = generator,
            onAnswerShown = {
                answered = true
                resultText = autoModeController?.resultText ?: ""
            },
            onNextQuestion = {
                question = autoModeController?.question ?: generator.generate()
                input = autoModeController?.input ?: ""
                resultText = autoModeController?.resultText ?: ""
                answered = autoModeController?.answered ?: false
                seconds = 0
            }
        )
    }

    fun onTick() {
        if (isAuto) return
        if (!answered) seconds++
    }

    fun toggleMode() {
        isAuto = !isAuto
        isEditingTime = false
        timeInputText = ""

        if (isAuto) {
            autoModeController?.start(autoSeconds)
            question = autoModeController?.question ?: generator.generate()
            input = autoModeController?.input ?: ""
            resultText = autoModeController?.resultText ?: ""
            answered = autoModeController?.answered ?: false
        } else {
            autoModeController?.stop()
            resetManual()
            seconds = 0
        }
    }

    fun startEditingTime() {
        if (isAuto) {
            isEditingTime = true
            timeInputText = ""
            input = ""
        }
    }

    fun finishEditingTime() {
        if (isEditingTime) {
            if (timeInputText.isEmpty()) {
                timeInputText = autoSeconds.toString()
            } else {
                val newTime = timeInputText.toIntOrNull() ?: 5
                if (newTime in 1..60) {
                    autoSeconds = newTime
                    autoModeController?.updateCountdown(newTime)
                }
            }
            isEditingTime = false
            input = ""
        }
    }

    fun inputChar(c: String) {
        if (isAuto && isEditingTime) {
            timeInputText += c
            if (timeInputText.length > 2) {
                timeInputText = timeInputText.take(2)
            }
            val newTime = timeInputText.toIntOrNull() ?: 5
            if (newTime in 1..60) {
                autoSeconds = newTime
                autoModeController?.updateCountdown(newTime)
            }
        } else if (isAuto) {
            autoModeController?.inputChar(c)
            input = autoModeController?.input ?: ""
        } else if (!answered) {
            input += c
        }
    }

    fun toggleSign() {
        if (isAuto && isEditingTime) return
        else if (isAuto) {
            autoModeController?.toggleSign()
            input = autoModeController?.input ?: ""
        } else if (!answered) {
            input = if (input.startsWith("-")) input.drop(1)
            else if (input.isNotEmpty()) "-$input"
            else "-"
        }
    }

    fun inputDot() {
        if (isAuto && isEditingTime) return
        else if (isAuto) {
            autoModeController?.inputDot()
            input = autoModeController?.input ?: ""
        } else if (!answered && !input.contains(".")) {
            input += "."
        }
    }

    fun delete() {
        if (isAuto && isEditingTime) {
            if (timeInputText.isNotEmpty()) {
                timeInputText = timeInputText.dropLast(1)
                val newTime = timeInputText.toIntOrNull() ?: 5
                if (newTime in 1..60) {
                    autoSeconds = newTime
                    autoModeController?.updateCountdown(newTime)
                }
            }
        } else if (isAuto) {
            autoModeController?.delete()
            input = autoModeController?.input ?: ""
        } else if (!answered && input.isNotEmpty()) {
            input = input.dropLast(1)
        }
    }

    fun clear() {
        if (isAuto && isEditingTime) {
            timeInputText = ""
            autoSeconds = 5
            autoModeController?.updateCountdown(5)
        } else if (isAuto) {
            autoModeController?.clear()
            input = autoModeController?.input ?: ""
            resultText = autoModeController?.resultText ?: ""
        } else if (!answered) {
            input = ""
            resultText = ""
        }
    }

    fun confirm() {
        if (isAuto && isEditingTime) {
            finishEditingTime()
        } else if (isAuto) {
            autoModeController?.confirm()
            input = autoModeController?.input ?: ""
            resultText = autoModeController?.resultText ?: ""
            answered = autoModeController?.answered ?: false
        } else {
            if (!answered) {
                judge()
                answered = true
            } else {
                next()
            }
        }
    }

    private fun formatNumber(value: Double): String {
        return if (value % 1.0 == 0.0) {
            value.toLong().toString()
        } else {
            value.toString()
        }
    }

    private fun judge() {
        val ans = input.toDoubleOrNull()
        resultText = if (ans != null) {
            when {
                question.typeName == "特征分数-求分母" -> {
                    if (ans == question.answer.toDouble()) "正确 ✅"
                    else "错误 ❌\n正确答案：${question.answer}\n你的答案：${formatNumber(ans)}"
                }

                question.typeName == "特征分数-求百分比" -> {
                    val correctVal = question.answer.toDouble() / 100.0
                    if (Math.abs(ans - correctVal) <= 0.2) "正确 ✅\n精确值：$correctVal%"
                    else "错误 ❌\n精确值：$correctVal%\n你的答案：${formatNumber(ans)}%"
                }

                question.typeName == "增长量计算" -> {
                    val correctVal = question.answer.toDouble()
                    val relativeError = if (correctVal == 0.0) Math.abs(ans - correctVal) else Math.abs(ans - correctVal) / correctVal
                    val lower = correctVal * 0.95
                    val upper = correctVal * 1.05
                    if (relativeError <= 0.05) "正确 ✅\n精确值：${formatNumber(correctVal)}"
                    else "错误 ❌\n精确值：${formatNumber(correctVal)}\n范围：${formatNumber(lower)} ~ ${formatNumber(upper)}\n你的答案：${formatNumber(ans)}"
                }

                question.typeName == "资料分析-求增长率" || question.typeName == "增长率计算" -> {
                    val correctPercent = question.answer.toDouble() / 10.0
                    val relativeError = if (correctPercent == 0.0) Math.abs(ans - correctPercent) else Math.abs(ans - correctPercent) / Math.abs(correctPercent)
                    val lower = correctPercent * 0.90
                    val upper = correctPercent * 1.10
                    if (relativeError <= 0.10) "正确 ✅\n精确值：${String.format("%.1f", correctPercent)}%"
                    else "错误 ❌\n精确值：${String.format("%.1f", correctPercent)}%\n范围：${String.format("%.1f", lower)}% ~ ${String.format("%.1f", upper)}%\n你的答案：${formatNumber(ans)}%"
                }

                question.typeName == "资料分析-求数值" -> {
                    val correctVal = question.answer.toDouble()
                    val relativeError = if (correctVal == 0.0) Math.abs(ans - correctVal) else Math.abs(ans - correctVal) / correctVal
                    val lower = correctVal * 0.95
                    val upper = correctVal * 1.05
                    if (relativeError <= 0.05) "正确 ✅\n精确值：${formatNumber(correctVal)}"
                    else "错误 ❌\n精确值：${formatNumber(correctVal)}\n范围：${formatNumber(lower)} ~ ${formatNumber(upper)}\n你的答案：${formatNumber(ans)}"
                }

                question.typeName == "截位直除" -> {
                    val correctDecimal = question.answer.toDouble() / 1000.0
                    val relativeError = if (correctDecimal == 0.0) Math.abs(ans - correctDecimal) else Math.abs(ans - correctDecimal) / correctDecimal
                    val lower = correctDecimal * 0.95
                    val upper = correctDecimal * 1.05
                    val formattedCorrect = String.format("%.3f", correctDecimal)
                    if (relativeError <= 0.05) "正确 ✅ (估算允许5%误差)\n精确值：$formattedCorrect"
                    else "错误 ❌\n精确值：$formattedCorrect\n范围：${String.format("%.3f", lower)}~${String.format("%.3f", upper)}\n你的答案：${formatNumber(ans)}"
                }

                question.expression.contains("保留三位小数") -> {
                    val correctDecimal = question.answer.toDouble() / 1000.0
                    val relativeError = if (correctDecimal == 0.0) Math.abs(ans - correctDecimal) else Math.abs(ans - correctDecimal) / correctDecimal
                    val formattedCorrect = String.format("%.3f", correctDecimal)
                    if (relativeError <= 0.25) "正确 ✅ (估算允许25%误差)\n正确答案：$formattedCorrect"
                    else "错误 ❌\n正确答案：$formattedCorrect\n你的答案：${formatNumber(ans)}"
                }

                question.expression.contains("≈") -> {
                    val correct = question.answer.toDouble()
                    val relativeError = if (correct == 0.0) Math.abs(ans - correct) else Math.abs(ans - correct) / correct
                    val lower = correct * 0.95
                    val upper = correct * 1.05
                    if (relativeError <= 0.05) "正确 ✅"
                    else "错误 ❌\n正确答案：$correct\n范围：${String.format("%.2f", lower)}~${String.format("%.2f", upper)}\n你的答案：${formatNumber(ans)}"
                }

                else -> {
                    if (ans == question.answer.toDouble()) "正确 ✅"
                    else "错误 ❌ 正确答案：${question.answer}，你的答案：${formatNumber(ans)}"
                }
            }
        } else {
            "错误 ❌ 请输入有效数字"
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

    private fun next() {
        question = generator.generate()
        resetManual()
        seconds = 0
    }

    private fun resetManual() {
        input = ""
        resultText = ""
        answered = false
    }
}