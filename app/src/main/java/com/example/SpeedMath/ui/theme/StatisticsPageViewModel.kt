package com.example.SpeedMath.ui.theme

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.SpeedMath.model.StatisticsRecord
import com.example.SpeedMath.model.StatisticsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.Calendar

// 【修改点1】增加 TODAY 枚举
enum class StatisticsRange {
    TODAY,          // 新增：今日
    LAST_7_DAYS,
    LAST_30_DAYS,
    ALL
}

class StatisticsPageViewModel : ViewModel() {

    // 默认选中“今日”，让用户一进来就看到今天的成绩，体验更好
    private val _range = MutableStateFlow(StatisticsRange.TODAY)
    val range: StateFlow<StatisticsRange> = _range

    private val _records = MutableStateFlow<List<StatisticsRecord>>(emptyList())
    val records: StateFlow<List<StatisticsRecord>> = _records

    private var allCachedRecords: List<StatisticsRecord> = emptyList()

    init {
        loadFromRepository()
    }

    fun setRange(newRange: StatisticsRange) {
        _range.value = newRange
        applyFilter()
    }

    fun clearLastOneHour() {
        viewModelScope.launch {
            StatisticsRepository.clearLastOneHour()
            loadFromRepository()
        }
    }

    private fun loadFromRepository() {
        viewModelScope.launch {
            allCachedRecords = StatisticsRepository.getAll()
            applyFilter()
        }
    }

    private fun applyFilter() {
        val currentRange = _range.value
        val now = System.currentTimeMillis()
        val oneDayMillis = 24L * 60 * 60 * 1000

        // 【修改点2】计算今天凌晨的时间戳
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfToday = calendar.timeInMillis

        val filtered = when (currentRange) {
            StatisticsRange.ALL -> allCachedRecords

            // 【修改点3】今日数据的过滤逻辑
            StatisticsRange.TODAY -> {
                allCachedRecords.filter { it.timestamp >= startOfToday }
            }

            StatisticsRange.LAST_7_DAYS -> {
                allCachedRecords.filter { now - it.timestamp <= 7 * oneDayMillis }
            }
            StatisticsRange.LAST_30_DAYS -> {
                allCachedRecords.filter { now - it.timestamp <= 30 * oneDayMillis }
            }
        }
        _records.value = filtered
    }
}