package com.example.tracker_water.Auntentification

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.tracker_water.R
import com.example.tracker_water.api.ResponseModel
import com.example.tracker_water.api.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ForgotPasswordActivity : AppCompatActivity() {

    private lateinit var etEmail: EditText
    private lateinit var etNewPassword: EditText
    private lateinit var etConfirmPassword: EditText
    private lateinit var btnResetPassword: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_frgt_pssd)

        // Inisialisasi View
        etEmail = findViewById(R.id.etEmailForgot)
        etNewPassword = findViewById(R.id.etNewPassword)
        etConfirmPassword = findViewById(R.id.etConfirmPassword)
        btnResetPassword = findViewById(R.id.btnResetPassword)

        // Tombol Reset Password
        btnResetPassword.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val newPass = etNewPassword.text.toString().trim()
            val confirmPass = etConfirmPassword.text.toString().trim()

            if (email.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
                Toast.makeText(this, "Semua field wajib diisi!", Toast.LENGTH_SHORT).show()
            } else if (newPass != confirmPass) {
                Toast.makeText(this, "Password tidak sama!", Toast.LENGTH_SHORT).show()
            } else {
                resetPassword(email, newPass)
            }
        }
    }

    private fun resetPassword(email: String, newPassword: String) {
        RetrofitClient.api.resetPassword(email, newPassword)
            .enqueue(object : Callback<ResponseModel> {
                override fun onResponse(
                    call: Call<ResponseModel>,
                    response: Response<ResponseModel>
                ) {
                    val resp = response.body()
                    if (resp != null && resp.success) {
                        Toast.makeText(
                            this@ForgotPasswordActivity,
                            "Password berhasil direset!",
                            Toast.LENGTH_LONG
                        ).show()
                        finish() // kembali ke halaman login
                    } else {
                        Toast.makeText(
                            this@ForgotPasswordActivity,
                            resp?.message ?: "Gagal mereset password",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(call: Call<ResponseModel>, t: Throwable) {
                    Toast.makeText(
                        this@ForgotPasswordActivity,
                        "Error: ${t.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }
}
