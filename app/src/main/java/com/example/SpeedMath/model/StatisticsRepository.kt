package com.example.SpeedMath.model

import android.content.Context
import android.util.Log
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

private val Context.dataStore by preferencesDataStore(name = "statistics")

object StatisticsRepository {

    private lateinit var appContext: Context
    private val scope = CoroutineScope(Dispatchers.IO)

    private val RECORDS_KEY = stringPreferencesKey("records")

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    // 清除一小时前的数据
    suspend fun clearLastOneHour() {
        if (!::appContext.isInitialized) return
        val now = System.currentTimeMillis()
        val oneHourAgo = now - 60 * 60 * 1000

        val prefs = appContext.dataStore.data.first()
        val json = prefs[RECORDS_KEY] ?: return

        try {
            val oldArray = JSONArray(json)
            val newArray = JSONArray()

            for (i in 0 until oldArray.length()) {
                val obj = oldArray.getJSONObject(i)
                val ts = obj.getLong("timestamp")
                // 保留最近一小时的数据 (ts >= oneHourAgo)
                if (ts >= oneHourAgo) {
                    newArray.put(obj)
                }
            }
            appContext.dataStore.edit { it[RECORDS_KEY] = newArray.toString() }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun record(
        questionType: String,
        correct: Boolean,
        expression: String,
        userAnswer: String,
        resultText: String
    ) {
        if (!::appContext.isInitialized) return

        val now = System.currentTimeMillis()
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(now))

        val recordJson = JSONObject().apply {
            put("timestamp", now)
            put("date", date)
            put("type", questionType)
            put("correct", correct)
            put("expression", expression)
            put("userAnswer", userAnswer)
            put("resultText", resultText)
        }

        scope.launch {
            appContext.dataStore.edit { prefs ->
                val old = prefs[RECORDS_KEY]
                val array = if (old.isNullOrEmpty()) JSONArray() else JSONArray(old)
                array.put(recordJson)
                prefs[RECORDS_KEY] = array.toString()
                Log.d("STATISTICS", "record saved: $recordJson")
            }
        }
    }

    suspend fun getAll(): List<StatisticsRecord> {
        if (!::appContext.isInitialized) return emptyList()
        val prefs = appContext.dataStore.data.first()
        val json = prefs[RECORDS_KEY] ?: return emptyList()

        val list = mutableListOf<StatisticsRecord>()
        try {
            val array = JSONArray(json)
            // 倒序遍历，让最新的显示在最前面
            for (i in array.length() - 1 downTo 0) {
                val o = array.getJSONObject(i)
                list.add(
                    StatisticsRecord(
                        timestamp = o.getLong("timestamp"),
                        date = o.getString("date"),
                        questionType = o.getString("type"),
                        correct = o.getBoolean("correct"),
                        expression = o.optString("expression", "无题目记录"),
                        userAnswer = o.optString("userAnswer", ""),
                        resultText = o.optString("resultText", "")
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    // 【关键修改】删除了报错的 getSummary() 方法，因为 UI 现在直接用 getAll() 算

    suspend fun clearAll() {
        if (!::appContext.isInitialized) return
        appContext.dataStore.edit { prefs ->
            prefs.remove(RECORDS_KEY)
        }
    }
}