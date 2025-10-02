package com.example.tracker_water.Main_Page

import android.app.AlertDialog
import android.os.Bundle
import android.util.Log
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.tracker_water.R
import com.example.tracker_water.api.GenericResponse
import com.example.tracker_water.api.RetrofitClient
import com.github.mikephil.charting.charts.ScatterChart
import com.github.mikephil.charting.components.LimitLine
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.ScatterData
import com.github.mikephil.charting.data.ScatterDataSet
import com.github.mikephil.charting.formatter.ValueFormatter
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.*

private const val TAG = "HistoryTodayFragment"

class HistoryTodayFragment : Fragment(R.layout.fragment_history_today) {

    private var scatterChart: ScatterChart? = null
    private lateinit var adapter: HistoryAdapter
    private lateinit var viewModel: WaterViewModel
    private var dailyNeed = 2000 // default ml

    override fun onViewCreated(view: android.view.View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        scatterChart = view.findViewById(R.id.scatterChartToday)
        val recyclerView = view.findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.rvHistoryToday)

        adapter = HistoryAdapter(
            mutableListOf(),
            { index -> highlightChartEntry(index) },
            { item -> showEditDialog(item) },
            { item -> confirmDelete(item) },
            requireContext()
        )

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        viewModel = ViewModelProvider(requireActivity())[WaterViewModel::class.java]

        val prefs = requireContext().getSharedPreferences("USER_SESSION", 0)
        dailyNeed = prefs.getInt("WATER_TARGET", 2000)

        viewModel.resetIfNewDay()

        viewModel.historyToday.observe(viewLifecycleOwner) { history ->
            val sorted = history.sortedBy { parseTimeToFloat(it.created_at ?: "") }
            adapter.updateData(sorted)
            updateChart(sorted)
        }
        viewModel.loadHistory()
    }

    /** ======================= Delete ======================= */
    private fun confirmDelete(item: WaterHistoryResponse) {
        val waktu = item.created_at ?: "-"
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus konsumsi")
            .setMessage("Apakah yakin ingin menghapus data pada $waktu ?")
            .setPositiveButton("Hapus") { _, _ -> deleteHistory(item) }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun deleteHistory(item: WaterHistoryResponse) {
        val id = item.id?.toIntOrNull() ?: run {
            Toast.makeText(requireContext(), "ID tidak valid", Toast.LENGTH_SHORT).show()
            return
        }

        RetrofitClient.api.deleteHistory(id).enqueue(object : Callback<GenericResponse> {
            override fun onResponse(call: Call<GenericResponse>, response: Response<GenericResponse>) {
                if (response.isSuccessful && response.body()?.success == true) {
                    Toast.makeText(requireContext(), "Data dihapus", Toast.LENGTH_SHORT).show()
                    viewModel.loadHistory()
                } else {
                    val msg = response.body()?.message ?: "Gagal hapus"
                    Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<GenericResponse>, t: Throwable) {
                Toast.makeText(requireContext(), "Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    /** ======================= Update ======================= */
    private fun showEditDialog(item: WaterHistoryResponse) {
        val input = EditText(requireContext()).apply {
            hint = "Masukkan jumlah baru (liter)"
            setText(item.amount.toString())
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Edit Konsumsi Air")
            .setView(input)
            .setPositiveButton("Simpan") { _, _ ->
                val newAmount = input.text.toString().toFloatOrNull()
                if (newAmount != null) updateHistory(item, newAmount)
                else Toast.makeText(requireContext(), "Input tidak valid", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun updateHistory(item: WaterHistoryResponse, newAmount: Float) {
        val id = item.id?.toIntOrNull() ?: run {
            Toast.makeText(requireContext(), "ID tidak valid", Toast.LENGTH_SHORT).show()
            return
        }

        RetrofitClient.api.updateHistory(id, newAmount).enqueue(object : Callback<GenericResponse> {
            override fun onResponse(call: Call<GenericResponse>, response: Response<GenericResponse>) {
                if (response.isSuccessful && response.body()?.success == true) {
                    Toast.makeText(requireContext(), "Data diperbarui", Toast.LENGTH_SHORT).show()
                    viewModel.loadHistory()
                } else {
                    val msg = response.body()?.message ?: "Gagal update"
                    Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<GenericResponse>, t: Throwable) {
                Toast.makeText(requireContext(), "Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    /** ======================= Chart ======================= */
    private fun parseTimeToFloat(time: String?): Float {
        return try {
            if (time.isNullOrBlank()) return 0f
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            val date = sdf.parse(time) ?: return 0f
            val cal = Calendar.getInstance()
            cal.time = date
            cal.get(Calendar.HOUR_OF_DAY).toFloat() + cal.get(Calendar.MINUTE).toFloat() / 60f
        } catch (e: Exception) {
            Log.w(TAG, "parseTimeToFloat gagal untuk time=$time", e)
            0f
        }
    }

    private fun updateChart(history: List<WaterHistoryResponse>) {
        val chart = scatterChart ?: return
        if (history.isEmpty()) {
            chart.clear()
            chart.invalidate()
            return
        }

        val entries = history.map {
            Entry(parseTimeToFloat(it.created_at ?: ""), (it.amount ?: 0f) * 1000f)
        }

        val dataSet = ScatterDataSet(entries, "Konsumsi Air").apply {
            color = 0xFF3F51B5.toInt()
            scatterShapeSize = 20f
            setDrawValues(false)
            highLightColor = 0xFF212121.toInt() // gelap
            highlightLineWidth = 2f // tipis
            setDrawHighlightIndicators(true)
        }

        chart.data = ScatterData(dataSet)

        chart.xAxis.apply {
            position = XAxis.XAxisPosition.BOTTOM
            axisMinimum = 0f
            axisMaximum = 24f
            granularity = 1f
            valueFormatter = object : ValueFormatter() {
                override fun getFormattedValue(value: Float): String {
                    val h = value.toInt()
                    val m = ((value - h) * 60).toInt()
                    return "%02d:%02d".format(h, m)
                }
            }
        }

        chart.axisLeft.apply {
            axisMinimum = 0f
            axisMaximum = (dailyNeed + 500).toFloat()
            removeAllLimitLines()
            addLimitLine(LimitLine(dailyNeed.toFloat(), "Target $dailyNeed ml").apply {
                lineColor = 0xFFE91E63.toInt()
                textColor = 0xFFE91E63.toInt()
                lineWidth = 2f
            })
        }

        chart.axisRight.isEnabled = false
        chart.description.isEnabled = true
        chart.description.text = "X = Jam | Y = Konsumsi (ml)"
        chart.legend.isEnabled = false
        chart.invalidate()
    }

    /** ======================= Highlight ======================= */
    private fun highlightChartEntry(index: Int) {
        val chart = scatterChart ?: return
        val data = chart.data ?: return
        val dataSet = data.getDataSetByIndex(0) ?: return
        if (index < 0 || index >= dataSet.entryCount) return

        val entry = dataSet.getEntryForIndex(index)
        chart.highlightValue(entry.x, entry.y, 0)
        chart.centerViewToAnimated(entry.x, entry.y, dataSet.axisDependency, 500)
    }

    fun highlightChartByItem(item: WaterHistoryResponse) {
        val index = adapter.currentData.indexOf(item)
        if (index != -1) highlightChartEntry(index)
    }
}
