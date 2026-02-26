package com.phishshield.ui

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.phishshield.data.remote.GeminiApi
import com.phishshield.data.remote.GeminiService
import com.phishshield.data.remote.PhishingResult
import com.phishshield.data.repository.ScanRepository
import com.phishshield.databinding.ActivityResultBinding
import com.phishshield.utils.Constants
import com.phishshield.utils.Resource
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import com.phishshield.BuildConfig

class ResultActivity : AppCompatActivity() {

    private lateinit var binding: ActivityResultBinding
    private lateinit var scanRepository: ScanRepository
    private var currentResult: PhishingResult? = null
    private var scannedText: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResultBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRepository()

        scannedText = intent.getStringExtra("SCAN_TEXT") ?: ""
        if (scannedText.isNotEmpty()) {
            performAnalysis(scannedText)
        }

        binding.btnSave.setOnClickListener {
            saveResult()
        }

        binding.btnBack.setOnClickListener {
            finish()
        }
    }

    private fun setupRepository() {
        val retrofit = Retrofit.Builder()
            .baseUrl(Constants.GEMINI_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        val api = retrofit.create(GeminiApi::class.java)
        val service = GeminiService(api, BuildConfig.GEMINI_API_KEY)
        scanRepository = ScanRepository(service)
    }

    private fun performAnalysis(text: String) {
        lifecycleScope.launch {
            binding.tvRiskLabel.text = "ANALYZING..."
            binding.btnSave.isEnabled = false
            
            val result = scanRepository.analyzeText(text)
            
            when (result) {
                is Resource.Success -> {
                    val data = result.data
                    currentResult = data
                    binding.tvRiskScore.text = data.riskScore.toString()
                    binding.tvRiskLabel.text = data.label
                    binding.riskMeter.setScore(data.riskScore)
                    binding.tvReasons.text = data.reasons.joinToString("\n• ", prefix = "• ")
                    binding.btnSave.isEnabled = true
                }
                is Resource.Error -> {
                    binding.tvRiskLabel.text = "ERROR"
                    binding.tvReasons.text = result.message
                    binding.btnSave.isEnabled = false
                }
                is Resource.Loading -> {
                    binding.tvRiskLabel.text = "ANALYZING..."
                    binding.btnSave.isEnabled = false
                }
            }
        }
    }

    private fun saveResult() {
        val result = currentResult ?: return
        
        lifecycleScope.launch {
            binding.btnSave.isEnabled = false
            binding.btnSave.text = "SAVING..."
            
            val saveResponse = scanRepository.saveScan(
                text = scannedText,
                riskScore = result.riskScore,
                label = result.label,
                reasons = result.reasons
            )
            
            when (saveResponse) {
                is Resource.Success -> {
                    Toast.makeText(this@ResultActivity, "Saved to history successfully!", Toast.LENGTH_SHORT).show()
                    binding.btnSave.text = "SAVED"
                }
                is Resource.Error -> {
                    Toast.makeText(this@ResultActivity, "Error saving: ${saveResponse.message}", Toast.LENGTH_SHORT).show()
                    binding.btnSave.isEnabled = true
                    binding.btnSave.text = "SAVE TO HISTORY"
                }
                else -> {}
            }
        }
    }
}
