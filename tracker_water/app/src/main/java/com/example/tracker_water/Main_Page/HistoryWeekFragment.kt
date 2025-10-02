package com.example.tracker_water.Main_Page

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.tracker_water.R
import com.example.tracker_water.api.RetrofitClient
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.LimitLine
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.*

class HistoryWeekFragment : Fragment() {

    private lateinit var barChart: BarChart
    private val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    private var dailyNeed = 2000 // target konsumsi per hari dalam ml

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_history_week, container, false)

        barChart = view.findViewById(R.id.barChartWeek)
        val prefs = requireContext().getSharedPreferences("USER_SESSION", 0)
        dailyNeed = prefs.getInt("WATER_TARGET", 2000)

        loadWeekHistory()

        return view
    }

    private fun loadWeekHistory() {
        val email = requireContext().getSharedPreferences("USER_SESSION", 0)
            .getString("email", "") ?: return

        RetrofitClient.api.getHistory(email, "week")
            .enqueue(object : Callback<WaterHistoryListResponse> {
                override fun onResponse(
                    call: Call<WaterHistoryListResponse>,
                    response: Response<WaterHistoryListResponse>
                ) {
                    val body = response.body()
                    if (body == null || !body.success) {
                        Toast.makeText(context, "Data kosong", Toast.LENGTH_SHORT).show()
                        barChart.clear()
                        barChart.invalidate()
                        return
                    }

                    val history = body.data.orEmpty()
                    val calendar = Calendar.getInstance()
                    val dayTotals = MutableList(7) { 0f } // Senin=0 ... Minggu=6
                    val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

                    // Hitung total konsumsi per hari
                    history.forEach { item ->
                        try {
                            val date = sdf.parse(item.created_at) ?: return@forEach
                            calendar.time = date
                            val dayIndex = (calendar.get(Calendar.DAY_OF_WEEK) + 5) % 7
                            dayTotals[dayIndex] += (item.amount ?: 0f) * 1000f // liter → ml
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }

                    // Buat entry chart
                    val entries = dayTotals.mapIndexed { index, total -> BarEntry(index.toFloat(), total) }

                    val dataSet = BarDataSet(entries, "Total Air / Hari").apply {
                        color = 0xFF3F51B5.toInt() // biru gelap
                        valueTextSize = 12f
                        setDrawValues(true)
                    }

                    barChart.clear()
                    barChart.data = BarData(dataSet).apply { barWidth = 0.6f }

                    // Axis kiri
                    val maxY = (dayTotals.maxOrNull() ?: dailyNeed.toFloat()) + 500
                    barChart.axisLeft.apply {
                        axisMinimum = 0f
                        axisMaximum = maxY
                        removeAllLimitLines()
                        // LimitLine target harian
                        val limitLine = LimitLine(dailyNeed.toFloat(), "Target $dailyNeed ml").apply {
                            lineColor = 0xFFE91E63.toInt() // merah
                            lineWidth = 2f
                            textSize = 12f
                            textColor = 0xFFE91E63.toInt()
                            enableDashedLine(10f, 10f, 0f)
                            labelPosition = LimitLine.LimitLabelPosition.RIGHT_TOP
                        }
                        addLimitLine(limitLine)
                        setDrawLimitLinesBehindData(true) // pastikan garis di belakang bar
                    }

                    barChart.axisRight.isEnabled = false

                    // Axis X
                    barChart.xAxis.apply {
                        position = XAxis.XAxisPosition.BOTTOM
                        granularity = 1f
                        setDrawGridLines(false)
                        labelCount = days.size
                        valueFormatter = IndexAxisValueFormatter(days)
                        textSize = 12f
                        labelRotationAngle = -15f
                    }

                    barChart.legend.isEnabled = false
                    barChart.setFitBars(true)
                    barChart.description.isEnabled = false
                    barChart.invalidate() // refresh chart agar LimitLine muncul
                }

                override fun onFailure(call: Call<WaterHistoryListResponse>, t: Throwable) {
                    Toast.makeText(context, "Gagal ambil history minggu: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
    }
}
