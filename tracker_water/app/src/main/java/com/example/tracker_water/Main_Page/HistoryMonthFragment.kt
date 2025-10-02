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
import com.github.mikephil.charting.listener.OnChartValueSelectedListener
import com.github.mikephil.charting.highlight.Highlight
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.*

class HistoryMonthFragment : Fragment() {

    private lateinit var barChart: BarChart
    private var dailyNeed = 2000 // target konsumsi per hari dalam ml

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_history_month, container, false)

        barChart = view.findViewById(R.id.barChartMonth)
        val prefs = requireContext().getSharedPreferences("USER_SESSION", 0)
        dailyNeed = prefs.getInt("WATER_TARGET", 2000)

        setupChart()
        loadMonthHistory()

        return view
    }

    private fun setupChart() {
        barChart.apply {
            description.isEnabled = false
            axisRight.isEnabled = false
            legend.isEnabled = false
            setFitBars(true)
            setExtraOffsets(16f, 0f, 16f, 0f)

            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                granularity = 1f
                setDrawGridLines(false)
                textSize = 10f
                labelRotationAngle = -25f
                setAvoidFirstLastClipping(true)
            }

            axisLeft.apply {
                axisMinimum = 0f
                removeAllLimitLines()
                // LimitLine target harian
                addLimitLine(
                    LimitLine(dailyNeed.toFloat(), "Target $dailyNeed ml").apply {
                        lineColor = 0xFFE91E63.toInt() // merah
                        lineWidth = 2f
                        textSize = 12f
                        textColor = 0xFFE91E63.toInt()
                        enableDashedLine(10f, 10f, 0f) // garis putus-putus
                        labelPosition = LimitLine.LimitLabelPosition.RIGHT_TOP
                    }
                )
            }

            setOnChartValueSelectedListener(object : OnChartValueSelectedListener {
                override fun onValueSelected(e: com.github.mikephil.charting.data.Entry?, h: Highlight?) {
                    if (e == null) return
                    val day = e.x.toInt()
                    val value = e.y
                    Toast.makeText(
                        context,
                        "Tanggal: $day, Total: ${value.toInt()} ml",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                override fun onNothingSelected() {}
            })
        }
    }

    private fun loadMonthHistory() {
        val email = requireContext().getSharedPreferences("USER_SESSION", 0)
            .getString("email", "") ?: return

        RetrofitClient.api.getHistory(email, "month")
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

                    val history = body.data ?: emptyList()
                    val calendar = Calendar.getInstance()
                    val dayTotals = mutableMapOf<Int, Float>()

                    // Tentukan jumlah hari di bulan ini
                    val now = Calendar.getInstance()
                    val maxDay = now.getActualMaximum(Calendar.DAY_OF_MONTH)
                    for (i in 1..maxDay) dayTotals[i] = 0f

                    val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                    history.forEach { item ->
                        try {
                            val date = sdf.parse(item.created_at) ?: return@forEach
                            calendar.time = date
                            val day = calendar.get(Calendar.DAY_OF_MONTH)
                            dayTotals[day] = dayTotals.getOrDefault(day, 0f) + (item.amount ?: 0f) * 1000f
                        } catch (_: Exception) {}
                    }

                    val entries = dayTotals.map { BarEntry(it.key.toFloat(), it.value) }

                    val dataSet = BarDataSet(entries, "Total Air / Hari").apply {
                        color = 0xFF3F51B5.toInt()
                        valueTextSize = 12f
                        setDrawValues(true)
                    }

                    barChart.data = BarData(dataSet).apply { barWidth = 0.6f }

                    // Sesuaikan axisLeft maksimum dengan total tertinggi
                    val maxY = (dayTotals.values.maxOrNull() ?: dailyNeed.toFloat()) + 500
                    barChart.axisLeft.axisMaximum = maxY

                    // Update X-axis labels
                    barChart.xAxis.valueFormatter = IndexAxisValueFormatter(
                        (1..maxDay).map { day ->
                            if (day == 1 || day == maxDay || (day - 1) % 5 == 0) day.toString() else ""
                        }
                    )

                    barChart.invalidate()
                }

                override fun onFailure(call: Call<WaterHistoryListResponse>, t: Throwable) {
                    Toast.makeText(
                        context,
                        "Gagal ambil history bulan: ${t.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }
}
