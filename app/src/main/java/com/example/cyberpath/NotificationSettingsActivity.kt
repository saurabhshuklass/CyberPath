package com.example.cyberpath

import android.content.Context
import android.os.Bundle
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.cyberpath.manager.ReminderScheduler
import com.google.android.material.materialswitch.MaterialSwitch
import com.google.android.material.snackbar.Snackbar
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class NotificationSettingsActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageButton
    private lateinit var switchMaster: MaterialSwitch
    private lateinit var switchDaily: MaterialSwitch
    private lateinit var switchNews: MaterialSwitch
    private lateinit var switchQuiz: MaterialSwitch
    private lateinit var switchPractical: MaterialSwitch
    private lateinit var txtStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notification_settings)

        initViews()

        loadSettings()

        setupListeners()
    }

    private fun initViews() {

        btnBack = findViewById(R.id.btnBack)
        switchMaster = findViewById(R.id.switchMaster)
        switchDaily = findViewById(R.id.switchDaily)
        txtStatus = findViewById(R.id.txtStatus)
        switchNews = findViewById(R.id.switchNews)

        switchQuiz = findViewById(R.id.switchQuiz)

        switchPractical = findViewById(R.id.switchPractical)

    }

    private fun loadSettings() {

        val pref = getSharedPreferences(
            "notification_settings",
            Context.MODE_PRIVATE
        )

        switchMaster.isChecked =
            pref.getBoolean("notifications_enabled", true)

        switchDaily.isChecked =
            pref.getBoolean("daily", true)

        switchNews.isChecked =
            pref.getBoolean("news", true)

        switchQuiz.isChecked =
            pref.getBoolean("quiz", true)

        switchPractical.isChecked =
            pref.getBoolean("practical", true)

    }

    private fun saveSettings() {

        val pref = getSharedPreferences(
            "notification_settings",
            Context.MODE_PRIVATE
        )

        pref.edit()

            .putBoolean(
                "notifications_enabled",
                switchMaster.isChecked
            )

            .putBoolean(
                "daily",
                switchDaily.isChecked
            )

            .putBoolean(
                "news",
                switchNews.isChecked
            )

            .putBoolean(
                "quiz",
                switchQuiz.isChecked
            )

            .putBoolean(
                "practical",
                switchPractical.isChecked
            )

            .apply()

        txtStatus.text =
            "✔ Last Updated: ${
                SimpleDateFormat(
                    "hh:mm a",
                    Locale.getDefault()
                ).format(Date())
            }"
    }

    private fun setupListeners() {

        btnBack.setOnClickListener {
            finish()
        }

        switchDaily.setOnCheckedChangeListener { _, isChecked ->

            saveSettings()

            if (isChecked) {

                ReminderScheduler.scheduleReminder(
                    this,
                    "DAILY",
                    9,
                    0,
                    101
                )

            } else {

                ReminderScheduler.cancelReminder(
                    this,
                    101
                )

            }

            Snackbar.make(
                switchDaily,
                "Daily reminder updated",
                Snackbar.LENGTH_SHORT
            ).show()

        }

        switchNews.setOnCheckedChangeListener { _, isChecked ->

            saveSettings()

            if (isChecked) {

                ReminderScheduler.scheduleReminder(
                    this,
                    "NEWS",
                    10,
                    0,
                    102
                )

            } else {

                ReminderScheduler.cancelReminder(
                    this,
                    102
                )

            }

            Toast.makeText(
                this,
                "Cyber News Reminder Updated",
                Toast.LENGTH_SHORT
            ).show()

        }

        switchQuiz.setOnCheckedChangeListener { _, isChecked ->

            saveSettings()

            if (isChecked) {

                ReminderScheduler.scheduleReminder(
                    this,
                    "QUIZ",
                    18,
                    0,
                    103
                )

            } else {

                ReminderScheduler.cancelReminder(
                    this,
                    103
                )

            }

            Toast.makeText(
                this,
                "Quiz Reminder Updated",
                Toast.LENGTH_SHORT
            ).show()

        }

        switchPractical.setOnCheckedChangeListener { _, isChecked ->

            saveSettings()

            if (isChecked) {

                ReminderScheduler.scheduleReminder(
                    this,
                    "PRACTICAL",
                    20,
                    0,
                    104
                )

            } else {

                ReminderScheduler.cancelReminder(
                    this,
                    104
                )

            }

            Toast.makeText(
                this,
                "Practical Reminder Updated",
                Toast.LENGTH_SHORT
            ).show()

        }

        switchMaster.setOnCheckedChangeListener { _, checked ->

            switchDaily.isEnabled = checked
            switchNews.isEnabled = checked
            switchQuiz.isEnabled = checked
            switchPractical.isEnabled = checked

            if (!checked) {
                ReminderScheduler.cancelReminder(this, 101)
                ReminderScheduler.cancelReminder(this, 102)
                ReminderScheduler.cancelReminder(this, 103)
                ReminderScheduler.cancelReminder(this, 104)
            } else {

                if (switchDaily.isChecked)
                    ReminderScheduler.scheduleReminder(this, "DAILY", 9, 0, 101)

                if (switchNews.isChecked)
                    ReminderScheduler.scheduleReminder(this, "NEWS", 10, 0, 102)

                if (switchQuiz.isChecked)
                    ReminderScheduler.scheduleReminder(this, "QUIZ", 18, 0, 103)

                if (switchPractical.isChecked)
                    ReminderScheduler.scheduleReminder(this, "PRACTICAL", 20, 0, 104)
            }

            saveSettings()
        }

    }

}