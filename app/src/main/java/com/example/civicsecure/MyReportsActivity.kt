package com.example.civicsecure

import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

class MyReportsActivity : AppCompatActivity() {

    private lateinit var contenedorReportes: LinearLayout
    private lateinit var tvSinReportes: TextView
    private lateinit var tvCargando: TextView
    private lateinit var tvInfoDispositivo: TextView

    private val auth by lazy {
        FirebaseAuth.getInstance()
    }

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    // ==========================================
    // CONEXIÓN CON FIREBASE FUNCTIONS
    // ==========================================
    //
    // Estamos utilizando adb reverse:
    //
    // adb reverse tcp:5001 tcp:5001
    //
    // Por eso la aplicación Android puede utilizar
    // 127.0.0.1 para acceder al Firebase Emulator
    // que corre en la computadora.
    //
    private val apiUrl =
        "https://us-central1-civic-5f403.cloudfunctions.net/reports"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_my_reports)

        contenedorReportes =
            findViewById(R.id.contenedorReportes)

        tvSinReportes =
            findViewById(R.id.tvSinReportes)

        tvCargando =
            findViewById(R.id.tvCargando)

        tvInfoDispositivo =
            findViewById(R.id.tvInfoDispositivo)

        // Mostrar información del dispositivo
        mostrarInformacionDispositivo()

        // Consultar reportes del usuario autenticado
        cargarMisReportes()
    }

    // ==========================================
    // INFORMACIÓN DEL DISPOSITIVO
    // ==========================================

    private fun mostrarInformacionDispositivo() {

        val fabricante = Build.MANUFACTURER
        val modelo = Build.MODEL
        val versionAndroid = Build.VERSION.RELEASE

        tvInfoDispositivo.text =
            "Información del dispositivo\n\n" +
                    "Fabricante: $fabricante\n" +
                    "Modelo: $modelo\n" +
                    "Versión de Android: $versionAndroid"
    }

    // ==========================================
    // CARGAR MIS REPORTES
    // ==========================================

    private fun cargarMisReportes() {

        val usuario = auth.currentUser

        // ==========================================
        // VALIDAR SESIÓN
        // ==========================================

        if (usuario == null) {

            tvCargando.visibility = View.GONE

            Toast.makeText(
                this,
                "La sesión no es válida",
                Toast.LENGTH_LONG
            ).show()

            return
        }

        val email = usuario.email ?: ""

        if (email.isEmpty()) {

            tvCargando.visibility = View.GONE

            Toast.makeText(
                this,
                "No se pudo obtener el correo del usuario",
                Toast.LENGTH_LONG
            ).show()

            return
        }

        // ==========================================
        // OBTENER TOKEN DE FIREBASE AUTHENTICATION
        // ==========================================

        usuario.getIdToken(false)
            .addOnSuccessListener { result ->

                val idToken = result.token

                if (idToken.isNullOrEmpty()) {

                    tvCargando.visibility = View.GONE

                    Toast.makeText(
                        this,
                        "No se pudo obtener el token de autenticación",
                        Toast.LENGTH_LONG
                    ).show()

                    return@addOnSuccessListener
                }

                // ==========================================
                // CREAR URL DEL GET
                // ==========================================

                val url =
                    "$apiUrl?usuario=$email"

                // ==========================================
                // CREAR PETICIÓN GET
                // ==========================================

                val request =
                    Request.Builder()
                        .url(url)
                        .get()
                        .addHeader(
                            "Authorization",
                            "Bearer $idToken"
                        )
                        .build()

                // ==========================================
                // ENVIAR PETICIÓN
                // ==========================================

                Thread {

                    try {

                        val response =
                            httpClient
                                .newCall(request)
                                .execute()

                        val responseBody =
                            response.body?.string() ?: ""

                        val statusCode =
                            response.code

                        if (response.isSuccessful) {

                            val json =
                                org.json.JSONObject(
                                    responseBody
                                )

                            val reportes =
                                json.getJSONArray(
                                    "reportes"
                                )

                            runOnUiThread {

                                tvCargando.visibility =
                                    View.GONE

                                contenedorReportes
                                    .removeAllViews()

                                if (reportes.length() == 0) {

                                    tvSinReportes.visibility =
                                        View.VISIBLE

                                } else {

                                    tvSinReportes.visibility =
                                        View.GONE

                                    for (
                                    i in 0 until reportes.length()
                                    ) {

                                        val reporte =
                                            reportes
                                                .getJSONObject(i)

                                        agregarReporte(
                                            reporte
                                        )
                                    }
                                }
                            }

                        } else {

                            runOnUiThread {

                                tvCargando.visibility =
                                    View.GONE

                                Toast.makeText(
                                    this,
                                    "Error HTTP $statusCode\n$responseBody",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }

                        response.close()

                    } catch (error: Exception) {

                        error.printStackTrace()

                        runOnUiThread {

                            tvCargando.visibility =
                                View.GONE

                            Toast.makeText(
                                this,
                                "Error al consultar reportes:\n" +
                                        "${error.javaClass.simpleName}\n" +
                                        "${error.message}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }

                }.start()
            }
            .addOnFailureListener { error ->

                tvCargando.visibility =
                    View.GONE

                Toast.makeText(
                    this,
                    "ERROR DE AUTENTICACIÓN\n${error.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    // ==========================================
    // CREAR TARJETA DE REPORTE
    // ==========================================

    private fun agregarReporte(
        reporte: org.json.JSONObject
    ) {

        val tarjeta =
            LinearLayout(this)

        tarjeta.orientation =
            LinearLayout.VERTICAL

        tarjeta.setPadding(
            32,
            28,
            32,
            28
        )

        val parametros =
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

        parametros.setMargins(
            0,
            0,
            0,
            24
        )

        tarjeta.layoutParams =
            parametros

        tarjeta.setBackgroundResource(
            android.R.drawable.dialog_holo_light_frame
        )

        val id =
            reporte.optString(
                "id",
                "Sin folio"
            )

        val categoria =
            reporte.optString(
                "categoria",
                "Sin categoría"
            )

        val descripcion =
            reporte.optString(
                "descripcion",
                "Sin descripción"
            )

        val latitud =
            reporte.optDouble(
                "latitud",
                0.0
            )

        val longitud =
            reporte.optDouble(
                "longitud",
                0.0
            )

        val creadoEn =
            reporte.optString(
                "creadoEn",
                "Fecha no disponible"
            )

        val tvFolio =
            crearTexto(
                "Folio: $id",
                13f,
                true
            )

        val tvCategoria =
            crearTexto(
                "Categoría: $categoria",
                19f,
                true
            )

        val tvDescripcion =
            crearTexto(
                "Descripción:\n$descripcion",
                16f,
                false
            )

        val tvUbicacion =
            crearTexto(
                "Ubicación: %.6f, %.6f"
                    .format(
                        latitud,
                        longitud
                    ),
                14f,
                false
            )

        val tvFecha =
            crearTexto(
                "Fecha: $creadoEn",
                14f,
                false
            )

        val tvEstado =
            crearTexto(
                "Estado: Recibido",
                15f,
                true
            )

        tarjeta.addView(tvFolio)
        tarjeta.addView(tvCategoria)
        tarjeta.addView(tvDescripcion)
        tarjeta.addView(tvUbicacion)
        tarjeta.addView(tvFecha)
        tarjeta.addView(tvEstado)

        contenedorReportes.addView(tarjeta)
    }

    // ==========================================
    // CREAR TEXTVIEW
    // ==========================================

    private fun crearTexto(
        texto: String,
        tamaño: Float,
        negrita: Boolean
    ): TextView {

        val textView =
            TextView(this)

        textView.text =
            texto

        textView.textSize =
            tamaño

        if (negrita) {

            textView.setTypeface(
                null,
                Typeface.BOLD
            )
        }

        val parametros =
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

        parametros.setMargins(
            0,
            0,
            0,
            14
        )

        textView.layoutParams =
            parametros

        return textView
    }
}

