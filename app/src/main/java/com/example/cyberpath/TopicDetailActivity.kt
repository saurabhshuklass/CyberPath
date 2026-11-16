
package com.example.cyberpath

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

class TopicDetailActivity : AppCompatActivity() {

    private lateinit var firestore: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    private lateinit var btnComplete: Button
    private lateinit var btnOpenPdf: Button

    private var hasOpenedPdf = false
    private var topicTitle = ""

    private val pdfLauncher =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->

            if (result.resultCode == RESULT_OK) {

                hasOpenedPdf = true

                btnComplete.isEnabled = true
                btnComplete.alpha = 1f

                btnComplete.text = "✓ Mark as Completed"

                Toast.makeText(
                    this,
                    "PDF opened successfully. You can now complete this topic.",
                    Toast.LENGTH_SHORT
                ).show()

            } else {

                Toast.makeText(
                    this,
                    "Please open the PDF before completing this topic.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_topic_detail)

        firestore = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        val imgTopic =
            findViewById<ImageView>(R.id.imgTopic)

        val txtTitle =
            findViewById<TextView>(R.id.txtTitle)

        val txtContent =
            findViewById<TextView>(R.id.txtContent)

        btnOpenPdf =
            findViewById(R.id.btnOpenPdf)

        btnComplete =
            findViewById(R.id.btnComplete)

        topicTitle =
            intent.getStringExtra("topicTitle") ?: ""

        txtTitle.text = topicTitle

        txtContent.text = getTopicContent(topicTitle)

        // Initially disable completion

        btnComplete.isEnabled = false
        btnComplete.alpha = 0.45f

        // Topic Images

        when (topicTitle) {

            "Introduction to Cyber Security" ->
                imgTopic.setImageResource(R.drawable.topic_intro)

            "Cyber Threats & Attacks" ->
                imgTopic.setImageResource(R.drawable.topic_threats)

            "Password Security" ->
                imgTopic.setImageResource(R.drawable.topic_password)

            "Phishing Attacks" ->
                imgTopic.setImageResource(R.drawable.topic_phishing)

            "Malware & Ransomware" ->
                imgTopic.setImageResource(R.drawable.topic_malware)

            "Social Engineering" ->
                imgTopic.setImageResource(R.drawable.topic_social)

            "Network Security" ->
                imgTopic.setImageResource(R.drawable.topic_network)

            "Safe Browsing Practices" ->
                imgTopic.setImageResource(R.drawable.topic_browsing)
        }

        checkTopicCompletion()

        // Open PDF

        btnOpenPdf.setOnClickListener {

            val pdfName = when (topicTitle) {

                "Introduction to Cyber Security" ->
                    "Saurabh_Resume.pdf"

                "Cyber Threats & Attacks" ->
                    "cyber_threats.pdf"

                "Password Security" ->
                    "password_security.pdf"

                "Phishing Attacks" ->
                    "phishing.pdf"

                "Malware & Ransomware" ->
                    "malware.pdf"

                "Social Engineering" ->
                    "social_engineering.pdf"

                "Network Security" ->
                    "network_security.pdf"

                "Safe Browsing Practices" ->
                    "safe_browsing.pdf"

                else -> null
            }

            if (pdfName == null) {

                Toast.makeText(
                    this,
                    "PDF not available",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            val pdfIntent = Intent(
                this,
                PdfViewerActivity::class.java
            )

            pdfIntent.putExtra("pdfName", pdfName)
            pdfIntent.putExtra("title", topicTitle)

            pdfLauncher.launch(pdfIntent)
        }

        // Mark Completed

        btnComplete.setOnClickListener {

            if (!hasOpenedPdf) {

                Toast.makeText(
                    this,
                    "Please open the PDF first.",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            saveProgress()
        }
    }

    // Check Existing Topic Completion

    private fun checkTopicCompletion() {

        val uid = auth.currentUser?.uid ?: return

        firestore.collection("user_progress")
            .document(uid)
            .get()
            .addOnSuccessListener { document ->

                if (document.getBoolean(topicTitle) == true) {

                    btnComplete.isEnabled = false
                    btnComplete.alpha = 0.65f
                    btnComplete.text = "✓ Already Completed"
                }
            }
    }

    // Save Progress to Firebase

    private fun saveProgress() {

        val uid = auth.currentUser?.uid

        if (uid == null) {

            Toast.makeText(
                this,
                "Please login first.",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        btnComplete.isEnabled = false

        val progressRef = firestore
            .collection("user_progress")
            .document(uid)

        val userRef = firestore
            .collection("users")
            .document(uid)

        firestore.runTransaction { transaction ->

            val progressSnapshot =
                transaction.get(progressRef)

            val userSnapshot =
                transaction.get(userRef)

            if (progressSnapshot.getBoolean(topicTitle) == true) {

                false

            } else {

                if (!userSnapshot.exists()) {
                    throw IllegalStateException("User document not found")
                }

                transaction.set(
                    progressRef,
                    mapOf(topicTitle to true),
                    SetOptions.merge()
                )

                transaction.update(
                    userRef,
                    "completedTopics",
                    FieldValue.increment(1)
                )

                true
            }

        }.addOnSuccessListener { saved ->

            if (saved) {

                Toast.makeText(
                    this,
                    "Topic Completed Successfully!",
                    Toast.LENGTH_SHORT
                ).show()

                finish()

            } else {

                btnComplete.text = "✓ Already Completed"

                Toast.makeText(
                    this,
                    "Topic Already Completed",
                    Toast.LENGTH_SHORT
                ).show()
            }

        }.addOnFailureListener { exception ->

            btnComplete.isEnabled = true

            Toast.makeText(
                this,
                "Failed to save progress: ${exception.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    // Topic Content

    private fun getTopicContent(topic: String): String {

        return when (topic) {

            "Introduction to Cyber Security" ->
                "Learn about Cyber Security, CIA Triad, Security Goals and Real World Applications."

            "Cyber Threats & Attacks" ->
                "Learn about Malware, Ransomware, DDoS Attacks and Modern Cyber Threats."

            "Password Security" ->
                "Understand Strong Passwords, MFA and Password Protection Techniques."

            "Phishing Attacks" ->
                "Learn how attackers use fake emails and websites to steal information."

            "Malware & Ransomware" ->
                "Explore Viruses, Worms, Trojans, Spyware and Ransomware attacks."

            "Social Engineering" ->
                "Understand how attackers manipulate human psychology to gain access."

            "Network Security" ->
                "Learn OSI Model, TCP/IP Model, Firewalls, VPNs and Network Protection."

            "Safe Browsing Practices" ->
                "Learn safe internet usage, HTTPS, browser security and download protection."

            else ->
                "No content available."
        }
    }
}
