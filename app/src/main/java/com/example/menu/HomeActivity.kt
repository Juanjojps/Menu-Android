package com.example.menu

import android.os.Bundle

class HomeActivity : BaseMenuActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)
        title = "Inicio"
    }

    override fun onResume() {
        super.onResume()
        // Marca esta actividad como la actual para la lógica del menú
        actividadActual = 1
    }
}
