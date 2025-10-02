package com.example.tracker_water.Auntentification

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.tracker_water.R
import com.example.tracker_water.Weight_Height.WeightActivity
import com.example.tracker_water.Home.HomeActivity
import com.example.tracker_water.api.RetrofitClient
import com.example.tracker_water.api.ResponseModel
import com.example.tracker_water.api.ProfileResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LoginActivity : AppCompatActivity() {

    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var tvRegister: TextView
    private lateinit var tvForgot: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
        tvRegister = findViewById(R.id.tvRegister)
        tvForgot = findViewById(R.id.tvForgot)

        btnLogin.setOnClickListener { attemptLogin() }
        tvRegister.setOnClickListener { startActivity(Intent(this, RegisterActivity::class.java)) }
        tvForgot.setOnClickListener { startActivity(Intent(this, ForgotPasswordActivity::class.java)) }
    }

    private fun attemptLogin() {
        val email = etEmail.text.toString().trim()
        val pass = etPassword.text.toString().trim()

        if (email.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Email dan Password wajib diisi", Toast.LENGTH_SHORT).show()
            return
        }

        RetrofitClient.api.login(email, pass).enqueue(object : Callback<ResponseModel> {
            override fun onResponse(call: Call<ResponseModel>, response: Response<ResponseModel>) {
                val res = response.body()
                if (res != null && res.success) {
                    Toast.makeText(this@LoginActivity, res.message, Toast.LENGTH_SHORT).show()

                    // Simpan email ke SharedPreferences
                    val sharedPref = getSharedPreferences("USER_SESSION", MODE_PRIVATE)
                    sharedPref.edit().putString("email", email).apply()

                    // Ambil profil user
                    fetchUserProfile(email)
                } else {
                    Toast.makeText(this@LoginActivity, res?.message ?: "Login gagal", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<ResponseModel>, t: Throwable) {
                Log.e("API_ERROR", t.message ?: "unknown error")
                Toast.makeText(this@LoginActivity, "Gagal login: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun fetchUserProfile(email: String) {
        RetrofitClient.api.getProfile(email).enqueue(object : Callback<ProfileResponse> {
            override fun onResponse(call: Call<ProfileResponse>, response: Response<ProfileResponse>) {
                val profile = response.body()
                if (profile != null && profile.success) {
                    val weight = profile.weight ?: 0
                    val height = profile.height ?: 0

                    if (weight == 0 || height == 0) {
                        // Jika berat/tinggi belum diisi, arahkan ke WeightActivity
                        startActivity(Intent(this@LoginActivity, WeightActivity::class.java))
                    } else {
                        // Hitung target air harian dengan safe call
                        val waterTarget = weight * 35 / 1000.0
                        val intent = Intent(this@LoginActivity, HomeActivity::class.java)
                        intent.putExtra("waterTarget", waterTarget)
                        startActivity(intent)
                    }
                    finish()
                } else {
                    Toast.makeText(this@LoginActivity, profile?.message ?: "Gagal ambil profil", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<ProfileResponse>, t: Throwable) {
                Log.e("API_ERROR", t.message ?: "unknown error")
                Toast.makeText(this@LoginActivity, "Error ambil profil: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
