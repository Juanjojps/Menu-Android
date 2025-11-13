package com.example.menu

import android.content.Intent
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar

open class BaseMenuActivity : AppCompatActivity() {

    companion object {
        // Variable estática para saber en qué actividad estamos.
        // 0 = Main, 1 = Home, 2 = Settings
        var actividadActual = 0
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_principal, menu)
        // Oculta el ítem del menú correspondiente a la actividad actual.
        if (menu.size() > actividadActual) { // Comprobación de seguridad
            menu.getItem(actividadActual).isVisible = false
        }
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean = when (item.itemId) {
        R.id.action_home -> {
            // Solo navega si no estamos ya en Home
            if (actividadActual != 1) {
                val intent = Intent(this, HomeActivity::class.java)
                // Trae la actividad al frente si ya está abierta, en lugar de crear una nueva.
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                actividadActual = 1
                startActivity(intent)
            }
            true
        }
        R.id.action_settings -> {
            // Solo navega si no estamos ya en Settings
            if (actividadActual != 2) {
                val intent = Intent(this, SettingsActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                actividadActual = 2
                startActivity(intent)
            }
            true
        }
        R.id.action_logout -> {
            // Muestra un Toast al cerrar sesión.
            Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show()
            true
        }
        else -> super.onOptionsItemSelected(item)
    }
}
