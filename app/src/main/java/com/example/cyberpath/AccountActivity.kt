package com.example.cyberpath

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ImageView
import android.widget.Spinner

import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

import com.google.android.material.button.MaterialButton
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

import com.example.cyberpath.adapter.AvatarAdapter
import com.example.cyberpath.model.AvatarModel
import com.example.cyberpath.utils.AvatarManager

class AccountActivity : AppCompatActivity() {

    // Firebase
    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    // Toolbar
    private lateinit var btnBack: android.widget.ImageButton

    // Profile
    private lateinit var imgProfile: ImageView
    private lateinit var btnEditImage: FloatingActionButton

    // User Information
    private lateinit var edtName: TextInputEditText
    private lateinit var edtEmail: TextInputEditText
    private lateinit var spinnerCourse: Spinner

    // Save Button
    private lateinit var btnSave: MaterialButton

    private val courses = arrayOf(
        "MCA Cyber Security",
        "MCA AI",
        "MCA Data Science",
        "BCA",
        "B.Tech CSE",
        "B.Tech Cyber Security"
    )

    private var selectedAvatar = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_account)

        initFirebase()

        initViews()

        setupSpinner()

        loadUserData()

        setupClickListeners()
    }

    private fun initFirebase() {

        auth = FirebaseAuth.getInstance()

        firestore = FirebaseFirestore.getInstance()

    }

    private fun initViews() {

        btnBack = findViewById(R.id.btnBack)

        imgProfile = findViewById(R.id.imgProfile)

        btnEditImage = findViewById(R.id.btnEditImage)

        edtName = findViewById(R.id.edtName)

        edtEmail = findViewById(R.id.edtEmail)

        spinnerCourse = findViewById(R.id.spinnerCourse)

        btnSave = findViewById(R.id.btnSave)

    }

    private fun setupSpinner() {

        val adapter = ArrayAdapter(

            this,

            android.R.layout.simple_spinner_dropdown_item,

            courses

        )

        spinnerCourse.adapter = adapter

    }

    private fun loadUserData() {

        val uid = auth.currentUser?.uid ?: return

        // Set Email
        edtEmail.setText(auth.currentUser?.email ?: "")

        firestore.collection("users")
            .document(uid)
            .get()
            .addOnSuccessListener { document ->

                if (!document.exists()) return@addOnSuccessListener

                val name =
                    document.getString("name") ?: ""

                val course =
                    document.getString("course")
                        ?: "MCA Cyber Security"

                selectedAvatar =
                    document.getLong("avatar")?.toInt() ?: 1

                // Update UI
                edtName.setText(name)

                showAvatar(selectedAvatar)

                // Optional profile text (only if these IDs exist)
                findViewById<android.widget.TextView?>(R.id.txtProfileName)?.text =
                    name

                findViewById<android.widget.TextView?>(R.id.txtProfileCourse)?.text =
                    course

                val position = courses.indexOf(course)

                if (position != -1) {

                    spinnerCourse.setSelection(position)

                }

            }

            .addOnFailureListener {

                Snackbar.make(
                    btnSave,
                    "Failed to load profile.",
                    Snackbar.LENGTH_SHORT
                ).show()

            }

    }

    private fun showAvatar(number: Int) {

        imgProfile.setImageResource(
            AvatarManager.getAvatar(number)
        )

    }

    private fun setupClickListeners() {

        btnBack.setOnClickListener {

            finish()

        }

        btnEditImage.setOnClickListener {

            showAvatarPicker()

        }

        btnSave.setOnClickListener {

            saveUserData()

        }

    }

    private fun saveUserData() {

        val uid = auth.currentUser?.uid ?: return

        val name = edtName.text.toString().trim()

        val course = spinnerCourse.selectedItem.toString()

        if (name.isEmpty()) {

            edtName.error = "Please enter your name"

            edtName.requestFocus()

            return

        }

        // Disable button while saving
        btnSave.isEnabled = false
        btnSave.text = "Saving..."

        val updates = hashMapOf<String, Any>()

        updates["name"] = name
        updates["course"] = course
        updates["avatar"] = selectedAvatar

        firestore.collection("users")
            .document(uid)
            .update(updates)

            .addOnSuccessListener {

                // Enable button again
                btnSave.isEnabled = true
                btnSave.text = "Save Changes"

                // Update profile title if available
                findViewById<android.widget.TextView?>(R.id.txtProfileName)?.text =
                    name

                findViewById<android.widget.TextView?>(R.id.txtProfileCourse)?.text =
                    course

                Snackbar.make(
                    btnSave,
                    "✅ Profile Updated Successfully",
                    Snackbar.LENGTH_SHORT
                ).show()

                // Close screen after a short delay
                btnSave.postDelayed({

                    finish()

                }, 700)

            }

            .addOnFailureListener { e ->

                btnSave.isEnabled = true
                btnSave.text = "Save Changes"

                Snackbar.make(
                    btnSave,
                    "❌ ${e.localizedMessage}",
                    Snackbar.LENGTH_LONG
                ).show()

            }

    }

    private fun showAvatarPicker() {

        val view = LayoutInflater.from(this)
            .inflate(R.layout.dialog_avatar_picker, null)

        val rvAvatar =
            view.findViewById<RecyclerView>(R.id.rvAvatar)

        val btnCancel =
            view.findViewById<Button>(R.id.btnCancel)

        val btnDialogSave =
            view.findViewById<Button>(R.id.btnSave)

        val dialog =
            AlertDialog.Builder(this)
                .setView(view)
                .create()

        // Transparent background
        dialog.window?.setBackgroundDrawableResource(
            android.R.color.transparent
        )

        val avatars = mutableListOf(

            AvatarModel(R.drawable.avatar1),
            AvatarModel(R.drawable.avatar2),
            AvatarModel(R.drawable.avatar3),
            AvatarModel(R.drawable.avatar4),
            AvatarModel(R.drawable.avatar5),
            AvatarModel(R.drawable.avatar6)

        )

        // Highlight current avatar
        if (selectedAvatar in 1..avatars.size) {

            avatars[selectedAvatar - 1].selected = true

        }

        rvAvatar.layoutManager =
            GridLayoutManager(this, 3)

        var selectedImage = selectedAvatar

        var adapter: AvatarAdapter? = null

        adapter = AvatarAdapter(avatars) { avatar ->

            // Remove previous selection
            avatars.forEach {

                it.selected = false

            }

            // Select clicked avatar
            avatar.selected = true

            adapter?.notifyDataSetChanged()

            selectedImage =
                avatars.indexOf(avatar) + 1

        }

        rvAvatar.adapter = adapter

        rvAvatar.adapter = adapter

        btnCancel.setOnClickListener {

            dialog.dismiss()

        }

        btnDialogSave.setOnClickListener {

            selectedAvatar = selectedImage

            showAvatar(selectedAvatar)

            Snackbar.make(
                btnSave,
                "Avatar Updated",
                Snackbar.LENGTH_SHORT
            ).show()

            dialog.dismiss()

        }

        dialog.show()

    }

    override fun finish() {

        super.finish()

        overridePendingTransition(
            R.anim.slide_in_left,
            R.anim.slide_out_right
        )

    }
}