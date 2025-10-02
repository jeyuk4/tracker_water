package com.example.tracker_water.Main_Page

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.tracker_water.api.RetrofitClient
import com.example.tracker_water.api.WaterResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.*

class WaterViewModel(application: Application) : AndroidViewModel(application) {

    private val _historyToday = MutableLiveData<List<WaterHistoryResponse>>()
    val historyToday: LiveData<List<WaterHistoryResponse>> get() = _historyToday

    private val _waterDrank = MutableLiveData<Double>()
    val waterDrank: LiveData<Double> get() = _waterDrank

    private val prefs = application.getSharedPreferences("USER_SESSION", 0)

    /** Reset data jika hari baru */
    fun resetIfNewDay() {
        if (isNewDay()) {
            _historyToday.value = emptyList()
            _waterDrank.value = 0.0

            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            prefs.edit().putString("LAST_HISTORY_DATE", today).apply()
        }
    }

    /** Load history hari ini */
    fun loadHistory() {
        val email = prefs.getString("email", "") ?: return

        RetrofitClient.api.getHistory(email, "today")
            .enqueue(object: Callback<WaterHistoryListResponse> {
                override fun onResponse(
                    call: Call<WaterHistoryListResponse>,
                    response: Response<WaterHistoryListResponse>
                ) {
                    val body = response.body()
                    _historyToday.value = body?.data ?: emptyList()
                }

                override fun onFailure(call: Call<WaterHistoryListResponse>, t: Throwable) {
                    _historyToday.value = emptyList()
                }
            })
    }

    /** Load total air minum hari ini */
    fun loadWaterDrank() {
        val email = prefs.getString("email", "") ?: return

        RetrofitClient.api.getTodayWater(email)
            .enqueue(object : Callback<WaterResponse> {
                override fun onResponse(call: Call<WaterResponse>, response: Response<WaterResponse>) {
                    val res = response.body()
                    _waterDrank.value = if (res != null && res.success) res.totalWater else 0.0
                }

                override fun onFailure(call: Call<WaterResponse>, t: Throwable) {
                    _waterDrank.value = 0.0
                }
            })
    }

    /** Tambah air minum */
    fun addWater(amount: Double, onComplete: (() -> Unit)? = null) {
        val email = prefs.getString("email", "") ?: return

        RetrofitClient.api.addWater(email, amount)
            .enqueue(object : Callback<WaterResponse> {
                override fun onResponse(call: Call<WaterResponse>, response: Response<WaterResponse>) {
                    loadWaterDrank()
                    loadHistory()
                    onComplete?.invoke()
                }

                override fun onFailure(call: Call<WaterResponse>, t: Throwable) {
                    onComplete?.invoke()
                }
            })
    }

    /** Cek apakah hari berganti */
    fun isNewDay(): Boolean {
        val lastDate = prefs.getString("LAST_HISTORY_DATE", "")
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        return lastDate != today
    }
}
