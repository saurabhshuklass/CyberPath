
package com.example.cyberpath

import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.github.barteksc.pdfviewer.PDFView

class PdfViewerActivity : AppCompatActivity() {

    private lateinit var pdfView: PDFView
    private lateinit var progressBar: ProgressBar
    private lateinit var btnBack: ImageButton
    private lateinit var txtTitle: TextView

    private var pdfLoaded = false

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pdf_viewer)

        pdfView = findViewById(R.id.pdfView)
        progressBar = findViewById(R.id.progressBar)
        btnBack = findViewById(R.id.btnBack)
        txtTitle = findViewById(R.id.txtTitle)

        val pdfName =
            intent.getStringExtra("pdfName")

        val title =
            intent.getStringExtra("title") ?: "PDF Viewer"

        if (pdfName.isNullOrBlank()) {

            Toast.makeText(
                this,
                "PDF file not specified.",
                Toast.LENGTH_SHORT
            ).show()

            finish()
            return
        }

        txtTitle.text = title

        btnBack.setOnClickListener {
            finish()
        }

        progressBar.visibility = View.VISIBLE

        try {

            pdfView.fromAsset(pdfName)
                .enableSwipe(true)
                .swipeHorizontal(false)
                .enableDoubletap(true)
                .enableAntialiasing(true)
                .spacing(8)

                .onLoad {

                    progressBar.visibility = View.GONE

                    pdfLoaded = true

                    // PDF successfully loaded
                    setResult(RESULT_OK)
                }

                .onError { error ->

                    progressBar.visibility = View.GONE

                    pdfLoaded = false

                    setResult(RESULT_CANCELED)

                    Toast.makeText(
                        this,
                        "Unable to load PDF: ${error.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }

                .load()

        } catch (e: Exception) {

            progressBar.visibility = View.GONE

            setResult(RESULT_CANCELED)

            Toast.makeText(
                this,
                "PDF Error: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
