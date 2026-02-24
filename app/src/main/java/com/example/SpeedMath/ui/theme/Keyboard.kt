package com.example.SpeedMath.ui.theme

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PracticeKeyboard(
    keyBg: Color,
    textColor: Color,
    onInput: (String) -> Unit,
    onToggleSign: () -> Unit,
    onDot: () -> Unit,
    onClear: () -> Unit,
    onDelete: () -> Unit
) {
    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("±", "0", ".")
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEach { key ->
                    KeyButton(
                        text = key,
                        bg = keyBg,
                        textColor = textColor,
                        modifier = Modifier.weight(1f)
                    ) {
                        when (key) {
                            "±" -> onToggleSign()
                            "." -> onDot()
                            else -> onInput(key)
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            KeyButton(
                text = "归零",
                bg = keyBg,
                textColor = textColor,
                modifier = Modifier.weight(1f),
                onClick = onClear
            )
            KeyButton(
                text = "退格",
                bg = keyBg,
                textColor = textColor,
                modifier = Modifier.weight(1f),
                onClick = onDelete
            )
        }
    }
}

@Composable
private fun KeyButton(
    text: String,
    bg: Color,
    textColor: Color,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.height(56.dp),
        shape = RoundedCornerShape(14.dp),
        color = bg,
        shadowElevation = 1.dp,
        onClick = onClick
    ) {
        Box(
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                fontSize = 22.sp,
                color = textColor
            )
        }
    }
}
