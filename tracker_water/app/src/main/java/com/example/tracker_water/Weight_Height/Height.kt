package com.example.tracker_water.Weight_Height

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.NumberPicker
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.tracker_water.R
import com.example.tracker_water.Home.HomeActivity // <-- tambahkan ini
import com.example.tracker_water.api.RetrofitClient
import com.example.tracker_water.api.ResponseModel
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
class HeightActivity : AppCompatActivity() {

    private lateinit var npHeight: NumberPicker
    private lateinit var npUnit: NumberPicker
    private lateinit var btnFinish: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_height)

        npHeight = findViewById(R.id.npHeight)
        npUnit = findViewById(R.id.npUnit)
        btnFinish = findViewById(R.id.btnNext) // ganti label di XML jadi Finish

        // Ambil berat + unit dari intent
        val weight = intent.getIntExtra("weight", 60)
        val unitWeight = intent.getStringExtra("unitWeight") ?: "kg"
        Toast.makeText(this, "Weight from previous screen: $weight $unitWeight", Toast.LENGTH_SHORT).show()

        // Konfigurasi NumberPicker Height
        npHeight.minValue = 100
        npHeight.maxValue = 250
        npHeight.wrapSelectorWheel = true

        // Konfigurasi NumberPicker Unit
        val units = arrayOf("cm", "inch")
        npUnit.minValue = 0
        npUnit.maxValue = units.size - 1
        npUnit.displayedValues = units
        npUnit.wrapSelectorWheel = true

        npHeight.setOnValueChangedListener { _, _, newVal ->
            val unit = units[npUnit.value]
            Toast.makeText(this, "Height: $newVal $unit", Toast.LENGTH_SHORT).show()
        }

        npUnit.setOnValueChangedListener { _, _, _ ->
            val height = npHeight.value
            val unit = units[npUnit.value]
            Toast.makeText(this, "Height: $height $unit", Toast.LENGTH_SHORT).show()
        }

        // Tombol Finish
        btnFinish.setOnClickListener {
            val height = npHeight.value
            val unitHeight = units[npUnit.value]

            // Ambil email user dari SharedPreferences (atau session login)
            val sharedPref = getSharedPreferences("USER_SESSION", MODE_PRIVATE)
            val email = sharedPref.getString("email", "") ?: ""

            // Kirim ke server
            RetrofitClient.api.saveProfile(email, weight, height, unitWeight, unitHeight)
                .enqueue(object : Callback<ResponseModel> {
                    override fun onResponse(
                        call: Call<ResponseModel>,
                        response: Response<ResponseModel>
                    ) {
                        val res = response.body()
                        if (res != null && res.success) { val editor = sharedPref.edit()
                            editor.putInt("weight", weight)
                            editor.putInt("height", height)
                            editor.putString("unit_weight", unitWeight)
                            editor.putString("unit_height", unitHeight)
                            editor.apply()

                            Toast.makeText(
                                this@HeightActivity,
                                "Profile saved!",
                                Toast.LENGTH_SHORT
                            ).show()

                            // lanjut ke HomeActivity
                            val waterML = weight * 35
                            val waterL = waterML / 1000.0
                            val intent = Intent(this@HeightActivity, HomeActivity::class.java)
                            intent.putExtra("waterTarget", waterL)
                            startActivity(intent)
                            finish()
                        } else {
                            Toast.makeText(
                                this@HeightActivity,
                                res?.message ?: "Gagal simpan",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }

                    override fun onFailure(call: Call<ResponseModel>, t: Throwable) {
                        Toast.makeText(
                            this@HeightActivity,
                            "Error: ${t.message}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                })
        }
    }
}