package com.example.menu

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.ContextMenu
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.snackbar.Snackbar

class MainActivity : BaseMenuActivity(), ConfirmDialogFragment.ConfirmDialogListener {

    // --- Constantes ---
    private val CHANNEL_ID = "smart_garden_channel"
    private val NOTIFICATION_ID = 1

    // --- Vistas ---
    private lateinit var saveButton: Button
    private lateinit var showSnackbarButton: Button
    private lateinit var notificationButton: Button
    private lateinit var plantNameEditText: EditText

    // --- Permisos ---
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            showNotification()
        } else {
            Toast.makeText(this, "Permiso de notificaciones denegado", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        createNotificationChannel()

        saveButton = findViewById(R.id.saveButton)
        showSnackbarButton = findViewById(R.id.showSnackbarButton)
        notificationButton = findViewById(R.id.notificationButton)
        plantNameEditText = findViewById(R.id.plantNameEditText)

        registerForContextMenu(plantNameEditText)

        ButtonListener()
    }

    override fun onResume() {
        super.onResume()
        BaseMenuActivity.actividadActual = 0
    }

    override fun onCreateContextMenu(
        menu: ContextMenu?,
        v: View?,
        menuInfo: ContextMenu.ContextMenuInfo?
    ) {
        super.onCreateContextMenu(menu, v, menuInfo)
        if (v?.id == R.id.plantNameEditText) {
            menuInflater.inflate(R.menu.menu_contextual, menu)
            menu?.setHeaderTitle("Nombre de la planta")
        }
    }

    override fun onContextItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_limpiar -> {
                plantNameEditText.setText("")
                true
            }
            R.id.action_copiar -> {
                val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
                val clip = ClipData.newPlainText("planta", plantNameEditText.text)
                clipboard.setPrimaryClip(clip)
                Toast.makeText(this, "Copiado", Toast.LENGTH_SHORT).show()
                true
            }
            R.id.action_pegar -> {
                val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
                if (clipboard.hasPrimaryClip()) {
                    plantNameEditText.setText(clipboard.primaryClip?.getItemAt(0)?.text ?: "")
                }
                true
            }
            else -> super.onContextItemSelected(item)
        }
    }

    private fun ButtonListener() {
        saveButton.setOnClickListener {
            val dialog = ConfirmDialogFragment()
            dialog.show(supportFragmentManager, "ConfirmDialogFragment")
        }

        showSnackbarButton.setOnClickListener { view ->
            val snackbar = Snackbar.make(view, "Aviso mostrado", Snackbar.LENGTH_LONG)
            snackbar.setAction("Deshacer") {
                Toast.makeText(this, "Acción cancelada", Toast.LENGTH_SHORT).show()
            }
            snackbar.show()
        }

        notificationButton.setOnClickListener {
            requestNotificationPermission()
        }
    }

    override fun onDialogPositiveClick() {
        val mainView = findViewById<android.view.View>(R.id.main)
        Snackbar.make(mainView, "Datos guardados", Snackbar.LENGTH_SHORT).show()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Riego automático"
            val descriptionText = "Notificaciones sobre el estado del riego"
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }
            val notificationManager: NotificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED -> {
                    showNotification()
                }
                else -> {
                    requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        } else {
            showNotification()
        }
    }

    private fun showNotification() {
        // Intent para abrir la app, con flags para no crear una nueva instancia.
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }

        // Flags para el PendingIntent, asegurando inmutabilidad y compatibilidad.
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        val pendingIntent = PendingIntent.getActivity(this, 0, intent, flags)

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("SmartGarden")
            .setContentText("Riego automático activado a las 20:00 🌧️")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        with(NotificationManagerCompat.from(this)) {
            if (ActivityCompat.checkSelfPermission(this@MainActivity, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                return
            }
            notify(NOTIFICATION_ID, builder.build())
        }
    }
}
