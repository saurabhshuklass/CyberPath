package com.example.cyberpath

import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.github.barteksc.pdfviewer.PDFView

class PdfViewerActivity : AppCompatActivity() {

    private lateinit var pdfView: PDFView
    private lateinit var progressBar: ProgressBar
    private lateinit var btnBack: ImageButton
    private lateinit var txtTitle: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pdf_viewer)

        pdfView = findViewById(R.id.pdfView)
        progressBar = findViewById(R.id.progressBar)
        btnBack = findViewById(R.id.btnBack)
        txtTitle = findViewById(R.id.txtTitle)

        val pdfName = intent.getStringExtra("pdfName") ?: return
        val title = intent.getStringExtra("title") ?: "PDF Viewer"

        txtTitle.text = title

        btnBack.setOnClickListener {
            finish()
        }

        progressBar.visibility = View.VISIBLE

        pdfView.fromAsset(pdfName)
            .enableSwipe(true)
            .swipeHorizontal(false)
            .enableDoubletap(true)
            .enableAntialiasing(true)
            .spacing(8)
            .onLoad {
                progressBar.visibility = View.GONE
            }
            .onError {
                progressBar.visibility = View.GONE
            }
            .load()
    }
}