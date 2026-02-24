package com.example.SpeedMath.ui.theme

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.SpeedMath.viewmodel.RecommendationViewModel

@Composable
fun MainScreen(
    onStartPractice: (String) -> Unit,
    onOpenStatistics: () -> Unit
) {
    val scrollState = rememberScrollState()
    // 移除了这里未使用的 TruncatedDivision 实例化，保持代码整洁
    val recommendationViewModel: RecommendationViewModel = viewModel()
    val recommended by recommendationViewModel.recommended.collectAsState()

    LaunchedEffect(Unit) {
        recommendationViewModel.loadRecommendations()
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp)
                .padding(top = 32.dp, bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            /* ===== 标题 ===== */
            Text(
                text = "行测速算",
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            Button(
                onClick = onOpenStatistics,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            ) {
                Text("统计")
            }

            /* ===== 推荐 / 最近使用 ===== */
            RecommendedSection(
                recommended = recommended,
                onStartPractice = onStartPractice
            )

            /* ===== 【新增】资料分析 (行测核心) ===== */
            // 将新功能放在显眼位置
            /* ===== 资料分析 (行测) ===== */
            SectionTitle("资料分析 (行测)")
            TwoButtonGrid(
                listOf(
                    "特征分数互转" to "characteristic_fraction",
                    "小分互换" to "fraction_decimal",
                    "截位直除" to "truncated_division",
                    "求增长率" to "da_rate",      // 入口 1
                    "求现期" to "da_present",     // 入口 2
                    "求基期" to "da_base",        // 入口 3
                    "增长量计算" to "growth_amount",
                    "混合随机" to "da_mixed"      // 入口 4
                ),
                onStartPractice
            )

            /* ===== 拆分法练习 ===== */
            SectionTitle("拆分法练习")
            TwoButtonGrid(
                listOf(
                    "拆分法" to "split_percent"
                ),
                onStartPractice
            )

            /* ===== 基础题型 ===== */
            SectionTitle("基础题型")
            TwoButtonGrid(
                listOf(
                    "两位数加减" to "two_add_sub",
                    "凑整百" to "make_hundred"
                ),
                onStartPractice
            )

            /* ===== 加法 ===== */
            SectionTitle("加法题型")
            TwoButtonGrid(
                listOf(
                    "三位数加法" to "three_digit_add",
                    "多数相加" to "multi_add"
                ),
                onStartPractice
            )

            /* ===== 减法 ===== */
            SectionTitle("减法题型")
            TwoButtonGrid(
                listOf(
                    "三位数减法" to "three_digit_sub"
                ),
                onStartPractice
            )

            /* ===== 加减混合 ===== */
            SectionTitle("加减混合题型")
            TwoButtonGrid(
                listOf(
                    "三位数加减" to "three_digit_add_sub",
                    "混合加减" to "mixed_add_sub"
                ),
                onStartPractice
            )

            /* ===== 乘法 ===== */
            SectionTitle("乘法题型")
            TwoButtonGrid(
                listOf(
                    "两位数×一位数" to "two_digit_mul_one",
                    "两位数×11" to "two_digit_mul_11",
                    "两位数×15" to "two_digit_mul_15",
                    "两位数×两位数" to "two_digit_mul_two",
                    "三位数×一位数" to "three_digit_mul_one",
                    "常见平方数" to "common_squares"
                ),
                onStartPractice
            )

            /* ===== 除法 ===== */
            SectionTitle("除法题型")
            TwoButtonGrid(
                listOf(
                    "三位数÷一位数" to "three_digit_div_one",
                    "三位数÷两位数" to "three_digit_div_two",
                    "五位数÷三位数" to "five_digit_div_three",
                    "三位数÷四位数" to "three_div_four"
                ),
                onStartPractice
            )

            /* ===== 估算 ===== */
            SectionTitle("估算题型")
            TwoButtonGrid(
                listOf(
                    "乘法估算" to "multi_estimation"
                ),
                onStartPractice
            )
        }
    }
}

/* ================= 子组件 ================= */

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 20.dp, bottom = 8.dp)
    )
}

@Composable
private fun TwoButtonGrid(
    items: List<Pair<String, String>>,
    onStartPractice: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items.chunked(2).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { onStartPractice(row[0].second) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(row[0].first)
                }

                if (row.size == 2) {
                    Button(
                        onClick = { onStartPractice(row[1].second) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(row[1].first)
                    }
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun RecommendedSection(
    recommended: List<Pair<String, String>>,
    onStartPractice: (String) -> Unit
) {
    if (recommended.isEmpty()) return

    SectionTitle("最近使用 / 推荐练习")

    TwoButtonGrid(
        items = recommended,
        onStartPractice = onStartPractice
    )
}