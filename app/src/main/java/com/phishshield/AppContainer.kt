package com.phishshield

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.phishshield.data.remote.GeminiApi
import com.phishshield.data.remote.GeminiService
import com.phishshield.data.repository.AuthRepository
import com.phishshield.data.repository.HistoryRepository
import com.phishshield.data.repository.ScanRepository
import com.phishshield.viewmodel.AuthViewModel
import com.phishshield.viewmodel.HistoryViewModel
import com.phishshield.viewmodel.ProfileViewModel
import com.phishshield.viewmodel.ScanViewModel
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import com.phishshield.utils.Constants
import com.google.gson.Gson

class AppContainer(context: Context) {

    private val gson = Gson()
    private val okHttp = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .apply {
            val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY }
            addInterceptor(logging)
        }
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(Constants.GEMINI_BASE_URL)
        .client(okHttp)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()

    private val geminiApi: GeminiApi = retrofit.create(GeminiApi::class.java)
    private val geminiService = GeminiService(geminiApi, BuildConfig.GEMINI_API_KEY, gson)

    val authRepository = AuthRepository()
    val scanRepository = ScanRepository(geminiService)
    val historyRepository = HistoryRepository()

    val viewModelFactory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return when {
                modelClass.isAssignableFrom(AuthViewModel::class.java) ->
                    AuthViewModel(authRepository) as T
                modelClass.isAssignableFrom(ScanViewModel::class.java) ->
                    ScanViewModel(scanRepository) as T
                modelClass.isAssignableFrom(HistoryViewModel::class.java) ->
                    HistoryViewModel(historyRepository) as T
                modelClass.isAssignableFrom(ProfileViewModel::class.java) ->
                    ProfileViewModel(authRepository) as T
                else -> throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
            }
        }
    }
}
