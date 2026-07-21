package com.silverguard.app.ui.settings

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.silverguard.app.R
import com.silverguard.app.SilverGuardApp
import com.silverguard.app.data.local.DailyUsageSummary
import com.silverguard.app.data.repository.AppUsageRepository
import com.silverguard.app.databinding.FragmentUsageReportBinding
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class UsageReportFragment : Fragment() {

    private var _binding: FragmentUsageReportBinding? = null
    private val binding get() = _binding!!

    private lateinit var repository: AppUsageRepository

    private val dateFormat = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
    private val displayDateFormat = SimpleDateFormat("M/d EEE", Locale.getDefault())
    private val monthDayFormat = SimpleDateFormat("M月d日", Locale.getDefault())

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUsageReportBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val app = requireActivity().application as SilverGuardApp
        repository = AppUsageRepository(
            app.database.appUsageDao(),
            app.database.dailyUsageSummaryDao()
        )

        loadTodaySummary()
        load7DayTrend()
        loadTopApps()

        binding.btnShareReport.setOnClickListener {
            shareReport()
        }
    }

    private fun loadTodaySummary() {
        val today = dateFormat.format(Date())
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val usageList = repository.getUsageByDate(today).first()
                val summary = repository.getTodaySummary().first()

                // Total screen time
                val totalMs = summary?.totalScreenTime ?: usageList.sumOf { it.totalTimeInForeground }
                binding.tvTodayTotalTime.text = formatDuration(totalMs)

                // App count
                val appCount = summary?.appCount ?: usageList.size
                binding.tvTodayAppCount.text = "${appCount} 个"

                // Most used app
                val mostUsed = usageList.maxByOrNull { it.totalTimeInForeground }
                if (mostUsed != null) {
                    binding.tvTodayMostUsed.text = "${mostUsed.appName}  ${formatDuration(mostUsed.totalTimeInForeground)}"
                } else {
                    binding.tvTodayMostUsed.text = getString(R.string.usage_report_no_data)
                }
            } catch (_: Exception) {
                binding.tvTodayTotalTime.text = getString(R.string.usage_report_no_data)
                binding.tvTodayAppCount.text = getString(R.string.usage_report_no_data)
                binding.tvTodayMostUsed.text = getString(R.string.usage_report_no_data)
            }
        }
    }

    private fun load7DayTrend() {
        val cal = Calendar.getInstance()
        val endDate = dateFormat.format(cal.time)
        cal.add(Calendar.DAY_OF_YEAR, -6)
        val startDate = dateFormat.format(cal.time)

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val summaries = repository.getSummariesByDateRange(startDate, endDate).first()
                val container = binding.layout7dayTrend

                // Remove placeholder
                if (binding.tvNoTrendData.parent == container) {
                    container.removeView(binding.tvNoTrendData)
                }
                // Remove old trend items
                val toRemove = (0 until container.childCount).mapNotNull { i ->
                    val child = container.getChildAt(i)
                    if (child.tag == "trend_item") child else null
                }
                toRemove.forEach { container.removeView(it) }

                if (summaries.isEmpty()) {
                    container.addView(binding.tvNoTrendData)
                    return@launch
                }

                val avgTotal = summaries.map { it.totalScreenTime }.average().toLong()

                // Build 7-day list, fill gaps with zeros
                val dayList = mutableListOf<Pair<String, DailyUsageSummary?>>()
                for (i in 6 downTo 0) {
                    val c = Calendar.getInstance()
                    c.add(Calendar.DAY_OF_YEAR, -i)
                    val dateStr = dateFormat.format(c.time)
                    val summary = summaries.find { it.date == dateStr }
                    dayList.add(Pair(dateStr, summary))
                }

                for ((dateStr, summary) in dayList) {
                    val view = layoutInflater.inflate(R.layout.item_trend_day, container, false)
                    view.tag = "trend_item"

                    val tvDate = view.findViewById<TextView>(R.id.tv_trend_date)
                    val tvTime = view.findViewById<TextView>(R.id.tv_trend_time)
                    val tvComp = view.findViewById<TextView>(R.id.tv_trend_comparison)

                    // Parse date for display
                    val parsedDate = dateFormat.parse(dateStr)
                    tvDate.text = if (parsedDate != null) monthDayFormat.format(parsedDate) else dateStr

                    val totalMs = summary?.totalScreenTime ?: 0L
                    tvTime.text = formatDuration(totalMs)

                    if (avgTotal > 0 && totalMs > 0) {
                        tvComp.text = when {
                            totalMs > avgTotal -> getString(R.string.usage_report_above_avg)
                            totalMs < avgTotal -> getString(R.string.usage_report_below_avg)
                            else -> getString(R.string.usage_report_equal_avg)
                        }
                    } else {
                        tvComp.text = ""
                    }

                    container.addView(view)
                }
            } catch (_: Exception) {
                // Keep placeholder visible
            }
        }
    }

    private fun loadTopApps() {
        val cal = Calendar.getInstance()
        val endDate = dateFormat.format(cal.time)
        cal.add(Calendar.DAY_OF_YEAR, -6)
        val startDate = dateFormat.format(cal.time)

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val usageList = repository.getUsageByDateRange(startDate, endDate).first()
                val container = binding.layoutTopApps

                // Remove placeholder
                if (binding.tvNoTopApps.parent == container) {
                    container.removeView(binding.tvNoTopApps)
                }
                // Remove old top app items
                val toRemove = (0 until container.childCount).mapNotNull { i ->
                    val child = container.getChildAt(i)
                    if (child.tag == "top_app_item") child else null
                }
                toRemove.forEach { container.removeView(it) }

                if (usageList.isEmpty()) {
                    container.addView(binding.tvNoTopApps)
                    return@launch
                }

                // Aggregate by app name
                val appTotals = usageList.groupBy { it.appName }
                    .mapValues { entries -> entries.value.sumOf { it.totalTimeInForeground } }
                    .entries.sortedByDescending { it.value }
                    .take(5)

                for ((index, entry) in appTotals.withIndex()) {
                    val view = layoutInflater.inflate(R.layout.item_top_app, container, false)
                    view.tag = "top_app_item"

                    val tvRank = view.findViewById<TextView>(R.id.tv_rank)
                    val tvName = view.findViewById<TextView>(R.id.tv_app_name)
                    val tvTime = view.findViewById<TextView>(R.id.tv_app_time)

                    tvRank.text = "${index + 1}"
                    tvName.text = entry.key
                    tvTime.text = formatDuration(entry.value)

                    container.addView(view)
                }
            } catch (_: Exception) {
                // Keep placeholder visible
            }
        }
    }

    private fun shareReport() {
        val todayTotal = binding.tvTodayTotalTime.text.toString()
        val appCount = binding.tvTodayAppCount.text.toString()
        val mostUsed = binding.tvTodayMostUsed.text.toString()

        val sb = StringBuilder()
        sb.appendLine("银龄守护 - 使用报告")
        sb.appendLine("日期：${monthDayFormat.format(Date())}")
        sb.appendLine()
        sb.appendLine("今日总屏幕时间：$todayTotal")
        sb.appendLine("使用应用数：$appCount")
        sb.appendLine("最常使用：$mostUsed")

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, sb.toString())
        }
        startActivity(Intent.createChooser(intent, getString(R.string.usage_report_share)))
    }

    private fun formatDuration(totalMs: Long): String {
        val totalMinutes = totalMs / 60000
        val hours = totalMinutes / 60
        val minutes = totalMinutes % 60
        return if (hours > 0) {
            if (minutes > 0) "$hours 小时 $minutes 分钟" else "$hours 小时"
        } else {
            "$minutes 分钟"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
