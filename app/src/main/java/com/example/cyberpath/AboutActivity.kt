package com.example.cyberpath

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class AboutActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageButton
    private lateinit var txtVersion: TextView

    private lateinit var btnGithub: MaterialButton
    private lateinit var btnLinkedIn: MaterialButton
    private lateinit var btnEmail: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_about)

        initViews()
        setupVersion()
        setupClickListeners()
    }

    private fun initViews() {

        btnBack = findViewById(R.id.btnBack)

        txtVersion = findViewById(R.id.txtVersion)

        btnGithub = findViewById(R.id.btnGithub)

        btnLinkedIn = findViewById(R.id.btnLinkedIn)

        btnEmail = findViewById(R.id.btnEmail)

    }

    private fun setupVersion() {

        txtVersion.text = "Version ${BuildConfig.VERSION_NAME}"

    }

    private fun setupClickListeners() {

        btnBack.setOnClickListener {
            finish()
        }

        btnGithub.setOnClickListener {

            openUrl(
                "https://github.com/saurabhshuklass"
            )

        }

        btnLinkedIn.setOnClickListener {

            openUrl(
                "https://www.linkedin.com/in/saurabh-shukla-931683388?utm_source=share&utm_campaign=share_via&utm_content=profile&utm_medium=android_app"
            )

        }

        btnEmail.setOnClickListener {

            sendEmail(
                "work.saurabhshuklass@gmail.com"
            )

        }

    }

    private fun openUrl(url: String) {

        try {

            val intent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse(url)
            )

            startActivity(intent)

        } catch (e: Exception) {

            Toast.makeText(
                this,
                "Unable to open link.",
                Toast.LENGTH_SHORT
            ).show()

        }

    }

    private fun sendEmail(email: String) {

        try {

            val intent = Intent(Intent.ACTION_SENDTO).apply {

                data = Uri.parse("mailto:$email")

                putExtra(
                    Intent.EXTRA_SUBJECT,
                    "CyberPath Feedback"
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