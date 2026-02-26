package com.phishshield.ui

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.phishshield.R
import com.phishshield.data.model.ScanItem
import com.phishshield.data.repository.HistoryRepository
import com.phishshield.databinding.ActivityHistoryBinding
import com.phishshield.databinding.DialogScanDetailsBinding
import com.phishshield.utils.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHistoryBinding
    private lateinit var historyRepository: HistoryRepository
    private lateinit var historyAdapter: HistoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        historyRepository = HistoryRepository()
        loadHistory()

        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupRecyclerView() {
        historyAdapter = HistoryAdapter { scanItem ->
            showDetailDialog(scanItem)
        }
        binding.rvHistory.apply {
            layoutManager = LinearLayoutManager(this@HistoryActivity)
            adapter = historyAdapter
        }
    }

    private fun loadHistory() {
        binding.progressBar.visibility = View.VISIBLE
        lifecycleScope.launch {
            val result = historyRepository.getScans()
            binding.progressBar.visibility = View.GONE
            when (result) {
                is Resource.Success -> {
                    if (result.data.isEmpty()) {
                        binding.tvEmpty.visibility = View.VISIBLE
                    } else {
                        binding.tvEmpty.visibility = View.GONE
                        historyAdapter.submitList(result.data)
                    }
                }
                is Resource.Error -> {
                    Toast.makeText(this@HistoryActivity, "Error: ${result.message}", Toast.LENGTH_SHORT).show()
                }
                else -> {}
            }
        }
    }

    private fun showDetailDialog(item: ScanItem) {
        val dialogBinding = DialogScanDetailsBinding.inflate(LayoutInflater.from(this))
        val dialog = AlertDialog.Builder(this)
            .setView(dialogBinding.root)
            .create()

        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        // Set Data
        dialogBinding.tvDetailText.text = item.text
        dialogBinding.tvRiskInfo.text = "Score: ${item.riskScore}/100 • ${item.label.uppercase()}"
        dialogBinding.tvDetailReasons.text = item.reasons.joinToString("\n• ", prefix = "• ")

        // Set color based on risk
        val color = when {
            item.riskScore < 30 -> R.color.safe_green
            item.riskScore < 60 -> R.color.warning_yellow
            else -> R.color.danger_red
        }
        dialogBinding.tvRiskInfo.setTextColor(ContextCompat.getColor(this, color))

        dialogBinding.btnClose.setOnClickListener {
            dialog.dismiss()
        }

        dialogBinding.btnDelete.setOnClickListener {
            deleteScan(item.id, dialog)
        }

        dialog.show()
    }

    private fun deleteScan(id: String, dialog: AlertDialog) {
        lifecycleScope.launch {
            val result = historyRepository.deleteScan(id)
            if (result is Resource.Success) {
                Toast.makeText(this@HistoryActivity, "Scan deleted", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
                loadHistory() // Refresh list
            } else if (result is Resource.Error) {
                Toast.makeText(this@HistoryActivity, "Delete failed: ${result.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
