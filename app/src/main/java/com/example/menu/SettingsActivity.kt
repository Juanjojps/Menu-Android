package com.example.menu

import android.os.Bundle

class SettingsActivity : BaseMenuActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)
        title = "Ajustes"
    }

    override fun onResume() {
        super.onResume()
        // Marca esta actividad como la actual para la lógica del menú
        actividadActual = 2
    }
}
