package com.example.menu

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment

/**
 * Un DialogFragment que muestra un diálogo de confirmación con dos botones: Aceptar y Cancelar.
 */
class ConfirmDialogFragment : DialogFragment() {

    // Interfaz para comunicar eventos a la actividad que lo hospeda.
    internal lateinit var listener: ConfirmDialogListener

    /**
     * La actividad que crea una instancia de este diálogo debe implementar esta interfaz
     * para poder recibir los callbacks de los eventos.
     */
    interface ConfirmDialogListener {
        fun onDialogPositiveClick()
    }

    // Se llama cuando el fragmento se adjunta a su contexto (la actividad).
    override fun onAttach(context: Context) {
        super.onAttach(context)
        // Verifica que la actividad anfitriona implemente la interfaz de callback.
        try {
            listener = context as ConfirmDialogListener
        } catch (e: ClassCastException) {
            // Si no la implementa, lanza una excepción.
            throw ClassCastException("$context must implement ConfirmDialogListener")
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return activity?.let {
            // Usa la clase Builder para construir el diálogo.
            val builder = AlertDialog.Builder(it)

            // Establece el mensaje del diálogo.
            builder.setMessage("¿Deseas guardar los datos de esta planta?")
                // Configura el botón "Aceptar".
                .setPositiveButton("Aceptar") { dialog, id ->
                    // Notifica a la actividad que se ha pulsado "Aceptar".
                    listener.onDialogPositiveClick()
                }
                // Configura el botón "Cancelar".
                .setNegativeButton("Cancelar") { dialog, id ->
                    // Muestra un Toast y el diálogo se cierra automáticamente.
                    Toast.makeText(activity, "Operación cancelada", Toast.LENGTH_SHORT).show()
                }
            
            // Crea y devuelve el objeto AlertDialog.
            builder.create()
        } ?: throw IllegalStateException("La actividad no puede ser nula")
    }
}
