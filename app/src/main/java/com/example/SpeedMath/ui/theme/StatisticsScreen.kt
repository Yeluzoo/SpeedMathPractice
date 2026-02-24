package com.example.SpeedMath.ui.theme

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.SpeedMath.model.StatisticsRecord
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(
    onBack: () -> Unit,
    viewModel: StatisticsPageViewModel = viewModel()
) {
    val records by viewModel.records.collectAsState()
    val range by viewModel.range.collectAsState()

    // 计算基础统计数据
    val total = records.size
    val correct = records.count { it.correct }
    val accuracy = if (total == 0) 0 else correct * 100 / total

    val byDate = records.groupBy { it.date }
    val byType = records.groupBy { it.questionType }

    // 【新增】筛选今日记录
    // 逻辑：获取今日凌晨时间戳，筛选 records 中大于该时间的记录，并按时间倒序排列
    val todayRecords = remember(records) {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfDay = calendar.timeInMillis

        records.filter { it.timestamp >= startOfDay }
            .sortedByDescending { it.timestamp } // 最新的在最上面
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("练习统计") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    TextButton(onClick = { viewModel.clearLastOneHour() }) {
                        Text("清除1小时")
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()) // 整体页面滚动
        ) {

            /* ================= 1. 筛选器 ================= */
            // 使用 ScrollableRow 或者允许换行的 FlowRow 更好，但这里先用 Row + horizontalScroll
            // 为了防止按钮挤不下，建议加一个 horizontalScroll
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = range == StatisticsRange.ALL,
                    onClick = { viewModel.setRange(StatisticsRange.ALL) },
                    label = { Text("全部") }
                )
                FilterChip(
                    selected = range == StatisticsRange.TODAY,
                    onClick = { viewModel.setRange(StatisticsRange.TODAY) },
                    label = { Text("今日") }
                )

                FilterChip(
                    selected = range == StatisticsRange.LAST_7_DAYS,
                    onClick = { viewModel.setRange(StatisticsRange.LAST_7_DAYS) },
                    label = { Text("7天") }
                )
                FilterChip(
                    selected = range == StatisticsRange.LAST_30_DAYS,
                    onClick = { viewModel.setRange(StatisticsRange.LAST_30_DAYS) },
                    label = { Text("30天") }
                )

            }

            Spacer(Modifier.height(16.dp))

            /* ================= 2. 总体概况 ================= */
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("总题数", style = MaterialTheme.typography.labelMedium)
                        Text("$total", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("正确率", style = MaterialTheme.typography.labelMedium)
                        Text(
                            "$accuracy%",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = if(accuracy >= 90) Color(0xFF1B5E20) else if(accuracy >= 60) Color(0xFFE65100) else Color(0xFFB71C1C)
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            /* ================= 3. 分类统计 ================= */
            Text("按题型统计", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            if (byType.isEmpty()) {
                Text("暂无数据", color = Color.Gray)
            } else {
                byType.forEach { (type, list) ->
                    val name = questionTypeNameMap[type] ?: type
                    val t = list.size
                    val c = list.count { it.correct }
                    val r = if (t == 0) 0 else c * 100 / t

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(name, modifier = Modifier.weight(1f))
                        Text("$t 题", modifier = Modifier.width(60.dp), color = Color.Gray)
                        Text(
                            "$r%",
                            color = if (r >= 90) Color(0xFF4CAF50) else if (r >= 60) Color(0xFFFF9800) else Color.Red,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))
                }
            }

            Spacer(Modifier.height(24.dp))

            /* ================= 4. 按日期统计 ================= */
            Text("按日期统计", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            byDate.forEach { (date, list) ->
                val t = list.size
                val c = list.count { it.correct }
                val r = if (t == 0) 0 else c * 100 / t
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(date)
                    Text("共 $t 题  |  正确率 $r%", color = Color.Gray)
                }
            }

            Spacer(Modifier.height(24.dp))
            HorizontalDivider(thickness = 2.dp)
            Spacer(Modifier.height(16.dp))

            /* ================= 5. 今日详细记录 (新增) ================= */
            Text("今日做题流水", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))

            if (todayRecords.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                    Text("今天还没有练习哦，快去刷几题吧！", color = Color.Gray)
                }
            } else {
                // 因为外层已经是 verticalScroll，这里不能用 LazyColumn，直接用 forEach 循环显示
                todayRecords.forEach { record ->
                    HistoryItemCard(record)
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            // 底部留白
            Spacer(Modifier.height(32.dp))
        }
    }
}

/**
 * 单条历史记录卡片组件
 */
@Composable
fun HistoryItemCard(record: StatisticsRecord) {
    val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    val timeString = timeFormat.format(Date(record.timestamp))
    // 映射中文名称
    val typeNameCN = questionTypeNameMap[record.questionType] ?: record.questionType

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            // 正确显示淡绿色，错误显示淡红色
            containerColor = if (record.correct) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 左侧：时间与题目类型
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = timeString,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = typeNameCN,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(Modifier.height(4.dp))
                // 题目内容 (限制行数，防止资料分析题过长刷屏)
                Text(
                    text = record.expression.replace("\n", " "), // 列表里把换行去掉，更紧凑
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.width(8.dp))

            // 右侧：用户的回答
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if(record.correct) "✅" else "❌",
                    fontSize = 18.sp
                )
                Text(
                    text = if (record.userAnswer.isEmpty()) "未填" else record.userAnswer,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = if (record.correct) Color(0xFF2E7D32) else Color(0xFFC62828)
                )
            }
        }
    }
}

// 完整的题型名称映射表 (包含新加的行测功能)
private val questionTypeNameMap = mapOf(
    // 基础速算
    "TwoDigitAddSub" to "两位数加减",
    "MakeHundred" to "凑一百",
    "ThreeDigitAddition" to "三位数加法",
    "ThreeDigitAddSub" to "三位数加减",
    "MixedAddSub" to "混合加减",
    "TwoDigitMultiplyOneDigit" to "两位数乘一位数",
    "TwoDigitMultiplyTwoDigit" to "两位数乘两位数",
    "TwoDigitMultiply11" to "11 特殊乘法",
    "TwoDigitMultiply15" to "15 特殊乘法",
    "ThreeDigitMultiplyOneDigit" to "三位数乘一位数",
    "CommonSquares" to "平方速算",
    "MultiplicationEstimation" to "乘法估算",
    "MultiNumberAddition" to "多数连加",
    "ThreeDigitSubtraction" to "三位数减法",
    "ThreeDigitDivideOneDigit" to "三位数 ÷ 一位数",
    "ThreeDigitDivideTwoDigit" to "三位数 ÷ 两位数",
    "ThreeDigitDivideFourDigit" to "三位数 ÷ 四位数",
    "FiveDigitDivideThreeDigit" to "五位数 ÷ 三位数",

    // 行测 - 资料分析
    "截位直除" to "截位直除",
    "增长率计算" to "增长率计算",
    "资料分析-求增长率" to "求增长率",
    "资料分析-求数值" to "求现期/基期",
    "增长量计算" to "增长量计算",
    "特征分数-求分母" to "特征分数(求分母)",
    "特征分数-求百分比" to "特征分数(求百分比)",
    "特征分数" to "特征分数互转",
    "资料分析混合" to "资料分析混合"
)