package com.example.civicsecure

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    private lateinit var etCorreo: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnIniciarSesion: Button
    private lateinit var btnCrearCuenta: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Inicializar Firebase Authentication
        auth = FirebaseAuth.getInstance()

        // Referencias a los elementos de la interfaz
        etCorreo = findViewById(R.id.etCorreo)
        etPassword = findViewById(R.id.etPassword)
        btnIniciarSesion = findViewById(R.id.btnIniciarSesion)
        btnCrearCuenta = findViewById(R.id.btnCrearCuenta)

        // Crear cuenta
        btnCrearCuenta.setOnClickListener {
            crearCuenta()
        }

        // Iniciar sesión
        btnIniciarSesion.setOnClickListener {
            iniciarSesion()
        }
    }

    private fun crearCuenta() {

        val correo = etCorreo.text.toString().trim()
        val contrasena = etPassword.text.toString().trim()

        if (correo.isEmpty() || contrasena.isEmpty()) {
            mostrarMensaje("Completa todos los campos")
            return
        }

        if (contrasena.length < 6) {
            mostrarMensaje("La contraseña debe tener al menos 6 caracteres")
            return
        }

        auth.createUserWithEmailAndPassword(correo, contrasena)
            .addOnCompleteListener(this) { task ->

                if (task.isSuccessful) {

                    mostrarMensaje("Cuenta creada correctamente")

                    etCorreo.text.clear()
                    etPassword.text.clear()

                } else {

                    mostrarMensaje(
                        "No se pudo crear la cuenta: ${task.exception?.message}"
                    )
                }
            }
    }

    private fun iniciarSesion() {

        val correo = etCorreo.text.toString().trim()
        val contrasena = etPassword.text.toString().trim()

        if (correo.isEmpty() || contrasena.isEmpty()) {
            mostrarMensaje("Completa todos los campos")
            return
        }

        auth.signInWithEmailAndPassword(correo, contrasena)
            .addOnCompleteListener(this) { task ->

                if (task.isSuccessful) {

                    mostrarMensaje("Inicio de sesión exitoso")

                    // Abrir el panel principal de CivicSecure
                    val intent = Intent(
                        this,
                        MainMenuActivity::class.java
                    )

                    startActivity(intent)

                    finish()

                } else {

                    mostrarMensaje(
                        "Correo o contraseña incorrectos"
                    )
                }
            }
    }

    private fun mostrarMensaje(mensaje: String) {

        Toast.makeText(
            this,
            mensaje,
            Toast.LENGTH_SHORT
        ).show()
    }
}