package com.example.tracker_water.Weight_Height

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.NumberPicker
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.tracker_water.R

class WeightActivity : AppCompatActivity() {

    private lateinit var npWeight: NumberPicker
    private lateinit var npUnit: NumberPicker
    private lateinit var btnNext: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_weight)

        npWeight = findViewById(R.id.npWeight)
        npUnit = findViewById(R.id.npUnit)
        btnNext = findViewById(R.id.btnNext)

        // Konfigurasi NumberPicker
        npWeight.minValue = 30
        npWeight.maxValue = 200
        npWeight.wrapSelectorWheel = true

        val units = arrayOf("kg", "lbs")
        npUnit.minValue = 0
        npUnit.maxValue = units.size - 1
        npUnit.displayedValues = units
        npUnit.wrapSelectorWheel = true

        // Listener untuk NumberPicker
        npWeight.setOnValueChangedListener { _, _, newVal ->
            val unit = units[npUnit.value]
            Toast.makeText(this, "Weight: $newVal $unit", Toast.LENGTH_SHORT).show()
        }

        npUnit.setOnValueChangedListener { _, _, _ ->
            val weight = npWeight.value
            val unit = units[npUnit.value]
            Toast.makeText(this, "Weight: $weight $unit", Toast.LENGTH_SHORT).show()
        }

        // Tombol Next → pindah ke HeightActivity
        btnNext.setOnClickListener {
            val weight = npWeight.value
            val unitWeight = units[npUnit.value]
            Toast.makeText(this, "Weight selected: $weight $unitWeight", Toast.LENGTH_SHORT).show()

            val intent = Intent(this, HeightActivity::class.java)
            intent.putExtra("weight", weight)
            intent.putExtra("unitWeight", unitWeight) // kirim unit
            startActivity(intent)
        }
    }
}
