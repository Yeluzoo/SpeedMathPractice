package com.example.SpeedMath.ui.theme // 【修改】包名已更新

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState // 【新增】引入滚动状态
import androidx.compose.foundation.verticalScroll     // 【新增】引入垂直滚动
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.SpeedMath.practice.PracticeController // 【注意】请确保这里引用的 Controller 包名也对应修改了
import com.example.SpeedMath.ui.theme.PracticeKeyboard
import kotlinx.coroutines.delay
import androidx.compose.ui.text.style.TextAlign // 确保引入这个包
@Composable
fun PracticeScreen(
    controller: PracticeController
) {
    val config = LocalConfiguration.current
    val isLandscape = config.screenWidthDp > config.screenHeightDp
    val isDark = isSystemInDarkTheme()

    /* ===== UI 驱动计时 ===== */
    LaunchedEffect(controller.isAuto, controller.answered) {
        while (true) {
            delay(1000)
            controller.onTick()
        }
    }

    /* ===== 护眼配色 ===== */
    val bgColor = if (isDark) MaterialTheme.colorScheme.background else Color(0xFFEFF6EE)
    val keyBg = if (isDark) MaterialTheme.colorScheme.surface else Color(0xFFDDEEE0)
    val keyTextColor = if (isDark) MaterialTheme.colorScheme.onSurface else Color(0xFF1F2D24)

    val buttonColors = ButtonDefaults.buttonColors(
        containerColor = keyBg,
        contentColor = keyTextColor
    )

    val outlinedButtonColors = ButtonDefaults.outlinedButtonColors(
        containerColor = Color.Transparent,
        contentColor = keyTextColor
    )

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = bgColor
    ) {
        if (isLandscape) {
            LandscapeLayout(controller, keyBg, keyTextColor, buttonColors, outlinedButtonColors)
        } else {
            PortraitLayout(controller, keyBg, keyTextColor, buttonColors, outlinedButtonColors)
        }
    }
}

/* ======================= 竖屏 (保持原有权重布局) ======================= */

@Composable
private fun PortraitLayout(
    controller: PracticeController,
    keyBg: Color,
    keyTextColor: Color,
    buttonColors: ButtonColors,
    outlinedButtonColors: ButtonColors
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 顶部信息
        TopInfoBar(controller)

        Spacer(Modifier.weight(0.4f))

        // 题目区域
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            PracticeContent(controller, centered = true)
        }

        Spacer(Modifier.weight(0.6f))

        // 底部控制与键盘
        PracticeBottomBar(controller, buttonColors, outlinedButtonColors, keyBg, keyTextColor)
        Spacer(Modifier.height(8.dp))
        PracticeKeyboard(
            keyBg = keyBg,
            textColor = keyTextColor,
            onInput = { controller.inputChar(it) },
            onToggleSign = { controller.toggleSign() },
            onDot = { controller.inputDot() },
            onClear = { controller.clear() },
            onDelete = { controller.delete() }
        )
        Spacer(Modifier.height(8.dp))
    }
}

/* ======================= 横屏 (增加滑动功能) ======================= */

@Composable
private fun LandscapeLayout(
    controller: PracticeController,
    keyBg: Color,
    keyTextColor: Color,
    buttonColors: ButtonColors,
    outlinedButtonColors: ButtonColors
) {
    // 【新增】记住滚动状态
    val scrollState = rememberScrollState()

    Row(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(12.dp)
    ) {
        // 左侧：题目 + 计时 (保持固定，不跟随右侧滚动)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {
            TopInfoBar(controller, modifier = Modifier.align(Alignment.TopEnd))

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PracticeContent(controller, centered = true)
            }
        }

        Spacer(Modifier.width(16.dp))

        // 右侧：控制 + 键盘
        // 【关键修改】这里去掉了 Arrangement.Bottom，改为支持垂直滚动
        Column(
            modifier = Modifier
                .width(340.dp)
                .fillMaxHeight()
                .verticalScroll(scrollState) // 【新增】允许内容超出时滑动
                .padding(bottom = 16.dp),    // 底部留出一点滑动余量
            verticalArrangement = Arrangement.Top // 内容从上往下排列，超出则滚动
        ) {
            // 为了美观，可以在上方加一点空白，让键盘不要顶到最上面
            Spacer(Modifier.height(16.dp))

            PracticeBottomBar(controller, buttonColors, outlinedButtonColors, keyBg, keyTextColor)

            Spacer(Modifier.height(8.dp))

            PracticeKeyboard(
                keyBg = keyBg,
                textColor = keyTextColor,
                onInput = { controller.inputChar(it) },
                onToggleSign = { controller.toggleSign() },
                onDot = { controller.inputDot() },
                onClear = { controller.clear() },
                onDelete = { controller.delete() }
            )
        }
    }
}

/* ======================= 提取组件：顶部信息栏 ======================= */
@Composable
private fun TopInfoBar(
    controller: PracticeController,
    modifier: Modifier = Modifier
) {
    // 将 Modifier 传给 Text 以便控制对齐
    val textModifier = modifier.padding(top = 8.dp)

    if (controller.isAuto) {
        Text(
            text = "剩余: ${controller.countdown}s",
            fontSize = 16.sp,
            color = if (controller.countdown <= 5) Color.Red else Color.Unspecified,
            modifier = textModifier.then(if (modifier == Modifier) Modifier.fillMaxWidth() else Modifier) // 简单处理对齐逻辑
        )
    } else {
        Text(
            text = "用时: ${controller.seconds}s",
            fontSize = 16.sp,
            modifier = textModifier
        )
    }
}

/* ======================= 内容区 ======================= */

@Composable
private fun PracticeContent(
    controller: PracticeController,
    centered: Boolean
) {
    // 智能判断：如果题目包含换行符（如资料分析题），则认为是多行文本
    val isMultiLine = controller.question.expression.contains("\n")

    Column(
        horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start,
        modifier = Modifier.padding(vertical = 20.dp)
    ) {
        Text(
            text = controller.question.expression,
            // 【关键修改】如果是多行文本，使用较小的字体(24.sp)，否则保持大字体(36.sp)
            fontSize = if (isMultiLine) 24.sp else 36.sp,
            // 【关键修改】设置行高，防止多行文字上下重叠
            lineHeight = if (isMultiLine) 34.sp else 40.sp,
            fontWeight = FontWeight.Bold,
            // 确保多行文本居中对齐看起来更整齐
            textAlign = if (centered) TextAlign.Center else TextAlign.Start,
            modifier = Modifier.padding(horizontal = 8.dp) // 防止左右太贴边
        )

        Spacer(Modifier.height(24.dp))

        Text(
            text = if (controller.input.isEmpty()) " " else controller.input,
            fontSize = 32.sp,
            fontWeight = FontWeight.Medium // 输入框字体也可以稍微优化一下
        )

        Spacer(Modifier.height(24.dp))

        Text(
            text = controller.resultText,
            fontSize = 20.sp,
            // 结果文本也可能很长（包含精确范围），设置一下行高
            lineHeight = 28.sp,
            textAlign = if (centered) TextAlign.Center else TextAlign.Start
        )
    }
}

/* ======================= 底部控制栏 ======================= */

@Composable
private fun PracticeBottomBar(
    controller: PracticeController,
    buttonColors: ButtonColors,
    outlinedButtonColors: ButtonColors,
    keyBg: Color,
    keyTextColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Button(
            onClick = { controller.toggleMode() },
            modifier = Modifier.size(48.dp),
            contentPadding = PaddingValues(0.dp),
            colors = buttonColors
        ) {
            Text(if (controller.isAuto) "A" else "M")
        }

        Spacer(Modifier.width(8.dp))

        if (controller.isAuto) {
            OutlinedButton(
                onClick = { controller.startEditingTime() },
                modifier = Modifier.width(90.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (controller.isEditingTime) MaterialTheme.colorScheme.primaryContainer else keyBg,
                    contentColor = if (controller.isEditingTime) MaterialTheme.colorScheme.onPrimaryContainer else keyTextColor
                ),
                border = null
            ) {
                Text(
                    text = "${controller.autoSeconds}s",
                    color = if (controller.isEditingTime) MaterialTheme.colorScheme.onPrimaryContainer else keyTextColor
                )
            }
        } else {
            Spacer(Modifier.width(90.dp))
        }

        Spacer(Modifier.weight(1f))

        Button(
            onClick = {
                if (controller.isAuto && controller.isEditingTime) {
                    controller.finishEditingTime()
                } else {
                    controller.confirm()
                }
            },
            modifier = Modifier.size(56.dp),
            contentPadding = PaddingValues(0.dp),
            enabled = !controller.isAuto || !controller.showAnswer,
            colors = buttonColors
        ) {
            Text(text = "✓", fontSize = 20.sp)
        }
    }
}