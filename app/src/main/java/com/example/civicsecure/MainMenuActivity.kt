package com.example.civicsecure

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class MainMenuActivity : AppCompatActivity() {

    private lateinit var btnCrearReporte: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main_menu)

        btnCrearReporte = findViewById(R.id.btnCrearReporte)

        btnCrearReporte.setOnClickListener {

            val intent = Intent(
                this,
                CreateReportActivity::class.java
            )

            startActivity(intent)
        }
    }
}