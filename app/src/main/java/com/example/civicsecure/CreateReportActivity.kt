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
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Date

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

    private val db by lazy {
        FirebaseFirestore.getInstance()
    }

    private val auth by lazy {
        FirebaseAuth.getInstance()
    }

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

    private fun enviarReporte() {

        val categoria = spCategoria.selectedItem.toString()
        val descripcion = etDescripcion.text.toString().trim()
        val usuario = auth.currentUser

        if (categoria == "Selecciona una categoría") {

            Toast.makeText(
                this,
                "Selecciona una categoría",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        if (descripcion.isEmpty()) {

            Toast.makeText(
                this,
                "Escribe una descripción",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        if (latitud == null || longitud == null) {

            Toast.makeText(
                this,
                "Obtén la ubicación antes de enviar el reporte",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        if (usuario == null) {

            Toast.makeText(
                this,
                "La sesión no es válida",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        val reporte = hashMapOf(
            "categoria" to categoria,
            "descripcion" to descripcion,
            "latitud" to latitud,
            "longitud" to longitud,
            "usuario" to usuario.email,
            "fecha" to Date()
        )

        db.collection("reports")
            .add(reporte)
            .addOnSuccessListener {

                Toast.makeText(
                    this,
                    "Reporte enviado correctamente",
                    Toast.LENGTH_LONG
                ).show()

                etDescripcion.text.clear()

                spCategoria.setSelection(0)

                latitud = null
                longitud = null

                tvUbicacion.text =
                    "Ubicación: pendiente"
            }
            .addOnFailureListener { error ->

                Toast.makeText(
                    this,
                    "No se pudo enviar el reporte: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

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