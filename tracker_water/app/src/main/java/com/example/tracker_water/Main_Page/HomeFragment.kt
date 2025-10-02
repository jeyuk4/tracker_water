package com.example.tracker_water.Main_Page

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.tracker_water.R

class HomeFragment : Fragment(R.layout.fragment_home) {

    private lateinit var progressCircle: ProgressBar
    private lateinit var tvWaterDrank: TextView
    private lateinit var tvWaterTarget: TextView
    private lateinit var tvPercent: TextView
    private lateinit var btnDrink: Button

    private lateinit var viewModel: WaterViewModel
    private var waterTarget = 2.0

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        progressCircle = view.findViewById(R.id.progressCircle)
        tvWaterDrank = view.findViewById(R.id.tvWaterDrank)
        tvWaterTarget = view.findViewById(R.id.tvWaterTarget)
        tvPercent = view.findViewById(R.id.tvPercent)
        btnDrink = view.findViewById(R.id.btnDrink)

        viewModel = ViewModelProvider(requireActivity())[WaterViewModel::class.java]

        val prefs = requireContext().getSharedPreferences("USER_SESSION", 0)
        waterTarget = prefs.getInt("WATER_TARGET", 2000) / 1000.0

        // Reset data jika hari baru
        viewModel.resetIfNewDay()

        // Observe total air minum
        viewModel.waterDrank.observe(viewLifecycleOwner) { drank ->
            updateUI(drank)
        }

        // Load data terbaru
        viewModel.loadWaterDrank()

        btnDrink.setOnClickListener { showDrinkDialog() }
    }

    private fun updateUI(waterDrank: Double) {
        val percent = ((waterDrank / waterTarget) * 100).toInt().coerceIn(0, 100)
        progressCircle.progress = percent
        tvWaterDrank.text = String.format("%.1f L", waterDrank)
        tvWaterTarget.text = String.format("/ %.1f L", waterTarget)
        tvPercent.text = "$percent%"
    }

    private fun showDrinkDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_drink, null)
        val etAmount = dialogView.findViewById<EditText>(R.id.etAmount)
        val pickerUnit = dialogView.findViewById<NumberPicker>(R.id.pickerUnit)
        val btnOk = dialogView.findViewById<Button>(R.id.btnOk)

        val units = arrayOf("mL", "L")
        pickerUnit.minValue = 0
        pickerUnit.maxValue = units.size - 1
        pickerUnit.displayedValues = units
        pickerUnit.value = 0

        val dialog = androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setView(dialogView).create()

        btnOk.setOnClickListener {
            val amountText = etAmount.text.toString()
            if (amountText.isNotEmpty()) {
                val amount = amountText.toDoubleOrNull()
                if (amount != null) {
                    val unit = units[pickerUnit.value]
                    val waterAdded = if (unit == "mL") amount / 1000.0 else amount
                    viewModel.addWater(waterAdded) {
                        Toast.makeText(context, "Data berhasil ditambahkan", Toast.LENGTH_SHORT).show()
                    }
                    dialog.dismiss()
                } else Toast.makeText(context, "Masukkan angka valid", Toast.LENGTH_SHORT).show()
            } else Toast.makeText(context, "Isi jumlah air", Toast.LENGTH_SHORT).show()
        }

        dialog.show()
    }
}
