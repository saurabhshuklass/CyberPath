package com.example.cyberpath

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class PrivacyPolicyActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageButton
    private lateinit var txtEmail: TextView
    private lateinit var txtLastUpdated: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_privacy_policy)

        initViews()

        setupLastUpdated()

        setupClickListeners()
    }

    private fun initViews() {

        btnBack = findViewById(R.id.btnBack)
        txtEmail = findViewById(R.id.txtEmail)
        txtLastUpdated = findViewById(R.id.txtLastUpdated)

    }

    private fun setupLastUpdated() {

        txtLastUpdated.text = "Last Updated • 30 July 2026"

    }

    private fun setupClickListeners() {

        btnBack.setOnClickListener {

            finish()

        }

        txtEmail.setOnClickListener {

            sendEmail(
                "work.saurabhshuklass@gmail.com"
            )

        }

    }

    private fun sendEmail(email: String) {

        try {

            val intent = Intent(Intent.ACTION_SENDTO).apply {

                data = Uri.parse("mailto:$email")

                putExtra(
                    Intent.EXTRA_SUBJECT,
                    "CyberPath Privacy Pol  icy"
                )

            }

            startActivity(intent)

        } catch (e: ActivityNotFoundException) {

            Toast.makeText(
                this,
                "No email app found.",
                Toast.LENGTH_SHORT
            ).show()

        }

    }

}