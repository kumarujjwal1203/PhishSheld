package com.phishshield.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.phishshield.databinding.ActivityHomeBinding

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.ivProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        binding.btnScan.setOnClickListener {
            val text = binding.etScanText.text.toString().trim()
            if (text.isNotEmpty()) {
                val intent = Intent(this, ResultActivity::class.java)
                intent.putExtra("SCAN_TEXT", text)
                startActivity(intent)
            } else {
                Toast.makeText(this, "Please enter some text to scan", Toast.LENGTH_SHORT).show()
            }
        }

        binding.cvRecent.setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }
    }
}
