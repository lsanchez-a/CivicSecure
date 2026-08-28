package com.example.civicsecure

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import android.util.Log

class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    private lateinit var etCorreo: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnIniciarSesion: Button
    private lateinit var btnCrearCuenta: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        // ==========================================
        // FIREBASE AUTHENTICATION
        // ==========================================

        auth = FirebaseAuth.getInstance()

        Log.d(
            "CivicSecure",
            "MainActivity Auth instance = ${auth}"
        )

        // ==========================================
        // REFERENCIAS DE LA INTERFAZ
        // ==========================================

        etCorreo = findViewById(R.id.etCorreo)
        etPassword = findViewById(R.id.etPassword)
        btnIniciarSesion = findViewById(R.id.btnIniciarSesion)
        btnCrearCuenta = findViewById(R.id.btnCrearCuenta)

        // ==========================================
        // CREAR CUENTA
        // ==========================================

        btnCrearCuenta.setOnClickListener {
            crearCuenta()
        }

        // ==========================================
        // INICIAR SESIÓN
        // ==========================================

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

        Log.d("CivicSecure", "=================================")
        Log.d("CivicSecure", "CREANDO USUARIO")
        Log.d("CivicSecure", "Correo = $correo")
        Log.d("CivicSecure", "Auth = $auth")
        Log.d("CivicSecure", "=================================")

        auth.createUserWithEmailAndPassword(
            correo,
            contrasena
        )
            .addOnSuccessListener { result ->

                Log.d(
                    "CivicSecure",
                    "================================="
                )

                Log.d(
                    "CivicSecure",
                    "USUARIO CREADO CORRECTAMENTE"
                )

                Log.d(
                    "CivicSecure",
                    "UID = ${result.user?.uid}"
                )

                Log.d(
                    "CivicSecure",
                    "EMAIL = ${result.user?.email}"
                )

                Log.d(
                    "CivicSecure",
                    "================================="
                )

                mostrarMensaje("Cuenta creada correctamente")

                etCorreo.text.clear()
                etPassword.text.clear()
            }
            .addOnFailureListener { exception ->

                Log.e(
                    "CivicSecure",
                    "================================="
                )

                Log.e(
                    "CivicSecure",
                    "ERROR CREANDO USUARIO",
                    exception
                )

                Log.e(
                    "CivicSecure",
                    "TIPO = ${exception.javaClass.name}"
                )

                Log.e(
                    "CivicSecure",
                    "MENSAJE = ${exception.message}"
                )

                Log.e(
                    "CivicSecure",
                    "================================="
                )

                mostrarMensaje(
                    "Error: ${exception.message}"
                )
            }
    }

    private fun iniciarSesion() {

        val correo = etCorreo.text.toString().trim()
        val contrasena = etPassword.text.toString().trim()

        // Validar campos
        if (correo.isEmpty() || contrasena.isEmpty()) {

            mostrarMensaje(
                "Completa todos los campos"
            )

            return
        }

        // Iniciar sesión en Firebase Authentication Emulator
        auth.signInWithEmailAndPassword(
            correo,
            contrasena
        ).addOnCompleteListener(this) { task ->

            if (task.isSuccessful) {

                mostrarMensaje(
                    "Inicio de sesión exitoso"
                )

                val intent = Intent(
                    this,
                    MainMenuActivity::class.java
                )

                startActivity(intent)

                finish()

            } else {

                val exception = task.exception

                Log.e(
                    "CivicSecure",
                    "ERROR LOGIN",
                    exception
                )

                Log.e(
                    "CivicSecure",
                    "Tipo de excepción: ${exception?.javaClass?.name}"
                )

                Log.e(
                    "CivicSecure",
                    "Mensaje: ${exception?.message}"
                )

                if (exception is com.google.firebase.FirebaseNetworkException) {

                    mostrarMensaje(
                        "Error de conexión con Firebase"
                    )

                } else {

                    mostrarMensaje(
                        "Error: ${exception?.message}"
                    )
                }
            }

        }
    }

    private fun mostrarMensaje(
        mensaje: String
    ) {

        Toast.makeText(
            this,
            mensaje,
            Toast.LENGTH_SHORT
        ).show()
    }
}