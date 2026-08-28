package com.example.civicsecure

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class MainMenuActivity : AppCompatActivity() {

    private lateinit var btnCrearReporte: Button
    private lateinit var btnMisReportes: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main_menu)

        btnCrearReporte = findViewById(R.id.btnCrearReporte)
        btnMisReportes = findViewById(R.id.btnMisReportes)

        btnCrearReporte.setOnClickListener {

            val intent = Intent(
                this,
                CreateReportActivity::class.java
            )

            startActivity(intent)
        }

        btnMisReportes.setOnClickListener {

            val intent = Intent(
                this,
                MyReportsActivity::class.java
            )

            startActivity(intent)
        }
    }
}
