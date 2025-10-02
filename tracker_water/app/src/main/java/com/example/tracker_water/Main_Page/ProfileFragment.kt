package com.example.tracker_water.Main_Page

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.tracker_water.R
import com.example.tracker_water.api.ProfileResponse
import com.example.tracker_water.api.RetrofitClient
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import android.widget.TextView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ProfileFragment : Fragment() {

    private lateinit var tvUserId: TextView
    private lateinit var tvUsername: TextView
    private lateinit var tvEmail: TextView
    private lateinit var etWeight: TextInputEditText
    private lateinit var etHeight: TextInputEditText
    private lateinit var btnSave: MaterialButton

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_profile, container, false)

        tvUserId = view.findViewById(R.id.tvUserId)
        tvUsername = view.findViewById(R.id.tvUsername)
        tvEmail = view.findViewById(R.id.tvEmail)
        etWeight = view.findViewById(R.id.etWeight)
        etHeight = view.findViewById(R.id.etHeight)
        btnSave = view.findViewById(R.id.btnSaveProfile)

        loadProfileData()

        btnSave.setOnClickListener { saveProfile() }

        return view
    }

    private fun loadProfileData() {
        val sharedPref = requireContext().getSharedPreferences("USER_SESSION", 0)
        val email = sharedPref.getString("email", null)

        if (email.isNullOrEmpty()) {
            Toast.makeText(context, "User tidak ditemukan", Toast.LENGTH_SHORT).show()
            tvEmail.text = "Email tidak tersedia"
            tvUsername.text = "Username tidak tersedia"
            tvUserId.text = "User ID tidak tersedia"
            return
        }

        RetrofitClient.api.getProfile(email).enqueue(object : Callback<ProfileResponse> {
            override fun onResponse(call: Call<ProfileResponse>, response: Response<ProfileResponse>) {
                val profile = response.body()
                if (profile != null && profile.success) {
                    tvEmail.text = email
                    tvUserId.text = "User ID: ${profile.user_unique_id ?: "Tidak tersedia"}"
                    tvUsername.text = profile.username ?: "Username tidak tersedia"
                    etWeight.setText(profile.weight?.toString() ?: "")
                    etHeight.setText(profile.height?.toString() ?: "")

                    // Hitung kebutuhan air harian dan simpan ke SharedPreferences
                    profile.weight?.let { weight ->
                        val dailyNeed = weight * 35
                        sharedPref.edit().putInt("WATER_TARGET", dailyNeed).apply()
                    }

                } else {
                    val msg = profile?.message ?: "Gagal ambil profil"
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    Log.w("ProfileFragment", msg)
                }
            }

            override fun onFailure(call: Call<ProfileResponse>, t: Throwable) {
                Toast.makeText(context, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
                Log.e("ProfileFragment", "API Failure", t)
            }
        })
    }

    private fun saveProfile() {
        val sharedPref = requireContext().getSharedPreferences("USER_SESSION", 0)
        val email = sharedPref.getString("email", null) ?: return

        val weight = etWeight.text.toString().toIntOrNull() ?: 0
        val height = etHeight.text.toString().toIntOrNull() ?: 0

        RetrofitClient.api.saveProfile(email, weight, height, "kg", "cm")
            .enqueue(object : Callback<com.example.tracker_water.api.ResponseModel> {
                override fun onResponse(
                    call: Call<com.example.tracker_water.api.ResponseModel>,
                    response: Response<com.example.tracker_water.api.ResponseModel>
                ) {
                    val resp = response.body()
                    if (resp != null && resp.success) {
                        Toast.makeText(context, "Profil berhasil disimpan", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, resp?.message ?: "Gagal menyimpan profil", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<com.example.tracker_water.api.ResponseModel>, t: Throwable) {
                    Toast.makeText(context, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
    }
}
