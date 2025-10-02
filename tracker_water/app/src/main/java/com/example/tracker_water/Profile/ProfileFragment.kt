package com.example.tracker_water

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ProfileActivity : AppCompatActivity() {

    private lateinit var tvUserId: TextView
    private lateinit var tvUsername: TextView
    private lateinit var tvEmail: TextView
    private lateinit var etWeight: EditText
    private lateinit var etHeight: EditText
    private lateinit var btnSave: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.fragment_profile)

        // Binding UI
        tvUserId = findViewById(R.id.tvUserId)
        tvUsername = findViewById(R.id.tvUsername)
        tvEmail = findViewById(R.id.tvEmail)
        etWeight = findViewById(R.id.etWeight)
        etHeight = findViewById(R.id.etHeight)
        btnSave = findViewById(R.id.btnSaveProfile)

        // Ambil data dari SharedPreferences (sementara simpan user di sini)
        val sharedPref = getSharedPreferences("UserData", Context.MODE_PRIVATE)

        val userId = sharedPref.getString("userId", "001")
        val username = sharedPref.getString("username", "John Doe")
        val email = sharedPref.getString("email", "john.doe@gmail.com")
        val weight = sharedPref.getFloat("weight", 60f)
        val height = sharedPref.getFloat("height", 170f)

        // Tampilkan ke UI
        tvUserId.text = "User ID: $userId"
        tvUsername.text = "Username: $username"
        tvEmail.text = "Email: $email"
        etWeight.setText(weight.toString())
        etHeight.setText(height.toString())

        // Save perubahan
        btnSave.setOnClickListener {
            val newWeight = etWeight.text.toString().toFloatOrNull()
            val newHeight = etHeight.text.toString().toFloatOrNull()

            if (newWeight != null && newHeight != null) {
                sharedPref.edit()
                    .putFloat("weight", newWeight)
                    .putFloat("height", newHeight)
                    .apply()

                Toast.makeText(this, "Profile updated!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Please enter valid numbers", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
