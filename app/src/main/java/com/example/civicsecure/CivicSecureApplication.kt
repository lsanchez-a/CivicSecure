package com.example.civicsecure

import android.app.Application
import android.util.Log
import com.google.firebase.auth.FirebaseAuth

class CivicSecureApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        val auth = FirebaseAuth.getInstance()

        //auth.useEmulator("10.0.2.2", 9099)
        auth.firebaseAuthSettings.setAppVerificationDisabledForTesting(true)

        //Log.d("CivicSecure", "=================================")
        //Log.d("CivicSecure", "AUTH EMULATOR ACTIVO")
        //Log.d("CivicSecure", "10.0.2.2:9099")
        //Log.d("CivicSecure", "=================================")
    }
}