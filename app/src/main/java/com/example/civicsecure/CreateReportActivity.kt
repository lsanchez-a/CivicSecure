package com.example.civicsecure

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.LocationServices
import com.google.firebase.auth.FirebaseAuth
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class CreateReportActivity : AppCompatActivity() {

    private lateinit var spCategoria: Spinner
    private lateinit var etDescripcion: EditText
    private lateinit var tvUbicacion: TextView
    private lateinit var btnObtenerUbicacion: Button
    private lateinit var btnEnviarReporte: Button

    private val LOCATION_PERMISSION_REQUEST = 100

    private val fusedLocationClient by lazy {
        LocationServices.getFusedLocationProviderClient(this)
    }

    private val auth by lazy {
        FirebaseAuth.getInstance()
    }

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    // ==========================================
    // CONEXIÓN CON FIREBASE FUNCTIONS
    // ==========================================
    //
    // Se utiliza 127.0.0.1 porque estamos usando:
    //
    // adb reverse tcp:5001 tcp:5001
    //
    // Esto permite que el Android Emulator acceda
    // al puerto 5001 de la computadora.
    //
    private val apiUrl =
        "https://us-central1-civic-5f403.cloudfunctions.net/reports"

    private var latitud: Double? = null
    private var longitud: Double? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_create_report)

        spCategoria = findViewById(R.id.spCategoria)
        etDescripcion = findViewById(R.id.etDescripcion)
        tvUbicacion = findViewById(R.id.tvUbicacion)
        btnObtenerUbicacion = findViewById(R.id.btnObtenerUbicacion)
        btnEnviarReporte = findViewById(R.id.btnEnviarReporte)

        configurarCategorias()

        btnObtenerUbicacion.setOnClickListener {
            obtenerUbicacion()
        }

        btnEnviarReporte.setOnClickListener {
            enviarReporte()
        }
    }

    // ==========================================
    // CONFIGURAR CATEGORÍAS
    // ==========================================

    private fun configurarCategorias() {

        val categorias = arrayOf(
            "Selecciona una categoría",
            "Alumbrado público",
            "Vialidad",
            "Agua",
            "Limpieza",
            "Seguridad",
            "Otro"
        )

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            categorias
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spCategoria.adapter = adapter
    }

    // ==========================================
    // OBTENER UBICACIÓN
    // ==========================================

    private fun obtenerUbicacion() {

        if (
            ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {

            ActivityCompat.requestPermissions(
                this,
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ),
                LOCATION_PERMISSION_REQUEST
            )

            return
        }

        fusedLocationClient.lastLocation
            .addOnSuccessListener { location ->

                if (location != null) {

                    latitud = location.latitude
                    longitud = location.longitude

                    tvUbicacion.text =
                        "Ubicación: %.6f, %.6f".format(
                            latitud,
                            longitud
                        )

                    Toast.makeText(
                        this,
                        "Ubicación obtenida correctamente",
                        Toast.LENGTH_SHORT
                    ).show()

                } else {

                    tvUbicacion.text =
                        "Ubicación: no disponible"

                    Toast.makeText(
                        this,
                        "No se pudo obtener la ubicación",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
    }

    // ==========================================
    // ENVIAR REPORTE
    // ==========================================

    private fun enviarReporte() {

        val categoria = spCategoria.selectedItem.toString()
        val descripcion = etDescripcion.text.toString().trim()
        val usuario = auth.currentUser

        // ==========================================
        // VALIDAR CATEGORÍA
        // ==========================================

        if (categoria == "Selecciona una categoría") {

            Toast.makeText(
                this,
                "Selecciona una categoría",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        // ==========================================
        // VALIDAR DESCRIPCIÓN
        // ==========================================

        if (descripcion.isEmpty()) {

            Toast.makeText(
                this,
                "Escribe una descripción",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        // ==========================================
        // VALIDAR UBICACIÓN
        // ==========================================

        if (latitud == null || longitud == null) {

            Toast.makeText(
                this,
                "Obtén la ubicación antes de enviar el reporte",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        // ==========================================
        // VALIDAR AUTENTICACIÓN
        // ==========================================

        if (usuario == null) {

            Toast.makeText(
                this,
                "La sesión no es válida",
                Toast.LENGTH_SHORT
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

                    Toast.makeText(
                        this,
                        "No se pudo obtener el token de autenticación",
                        Toast.LENGTH_LONG
                    ).show()

                    return@addOnSuccessListener
                }

                // ==========================================
                // CREAR JSON
                // ==========================================

                val json = JSONObject().apply {
                    put("categoria", categoria)
                    put("descripcion", descripcion)
                    put("latitud", latitud)
                    put("longitud", longitud)
                }

                val mediaType =
                    "application/json".toMediaType()

                val requestBody = json
                    .toString()
                    .toRequestBody(mediaType)

                // ==========================================
                // CREAR PETICIÓN POST
                // ==========================================

                val request = Request.Builder()
                    .url(apiUrl)
                    .post(requestBody)
                    .addHeader(
                        "Content-Type",
                        "application/json"
                    )
                    .addHeader(
                        "Authorization",
                        "Bearer $idToken"
                    )
                    .build()

                // ==========================================
                // ENVIAR AL SERVIDOR
                // ==========================================

                Thread {

                    try {

                        val response = httpClient
                            .newCall(request)
                            .execute()

                        val responseBody =
                            response.body?.string() ?: ""

                        val statusCode = response.code

                        runOnUiThread {

                            if (response.isSuccessful) {

                                Toast.makeText(
                                    this,
                                    "REPORTE ENVIADO\nHTTP $statusCode",
                                    Toast.LENGTH_LONG
                                ).show()

                                // Limpiar formulario
                                etDescripcion.text.clear()
                                spCategoria.setSelection(0)

                                latitud = null
                                longitud = null

                                tvUbicacion.text =
                                    "Ubicación: pendiente"

                            } else {

                                Toast.makeText(
                                    this,
                                    "ERROR HTTP $statusCode\n$responseBody",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }

                        response.close()

                    } catch (error: Exception) {

                        error.printStackTrace()

                        runOnUiThread {

                            Toast.makeText(
                                this,
                                "ERROR DE CONEXIÓN\n" +
                                        "${error.javaClass.simpleName}\n" +
                                        "${error.message}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }

                }.start()
            }
            .addOnFailureListener { error ->

                Toast.makeText(
                    this,
                    "ERROR DE AUTENTICACIÓN\n${error.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    // ==========================================
    // RESULTADO DEL PERMISO DE UBICACIÓN
    // ==========================================

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {

        super.onRequestPermissionsResult(
            requestCode,
            permissions,
            grantResults
        )

        if (requestCode == LOCATION_PERMISSION_REQUEST) {

            if (
                grantResults.isNotEmpty() &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED
            ) {

                obtenerUbicacion()

            } else {

                Toast.makeText(
                    this,
                    "Permiso de ubicación requerido",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}


