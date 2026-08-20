package com.example.escangasto.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Utilidades para dividir los gastos en quincenas.
 *
 * Quincena 1: días 1 al 15.
 * Quincena 2: días 16 al final del mes.
 */
object QuincenaUtils {

    /** Formatos de fecha soportados según el origen del dato (OCR o formulario). */
    private val DATE_FORMATS = listOf(
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()),
        SimpleDateFormat("dd MMM yyyy", Locale("es", "MX"))
    )

    /**
     * Extrae el día del mes a partir de una fecha en formato texto.
     * Soporta "dd/MM/yyyy" (OCR) y "dd MMM yyyy" (formulario).
     * Devuelve null si no se puede interpretar.
     */
    fun dayOfMonth(date: String): Int? {
        for (format in DATE_FORMATS) {
            try {
                val parsed = format.parse(date) ?: continue
                val calendar = Calendar.getInstance()
                calendar.time = parsed
                return calendar.get(Calendar.DAY_OF_MONTH)
            } catch (_: Exception) {
                // Probar con el siguiente formato
            }
        }
        return null
    }

    /**
     * Determina la quincena de una fecha: 1 (días 1-15) o 2 (días 16-31).
     * Devuelve null si no se puede interpretar la fecha.
     */
    fun quincenaOf(date: String): Int? {
        val day = dayOfMonth(date) ?: return null
        return if (day <= 15) 1 else 2
    }

    /**
     * Filtra una lista de gastos por quincena. Si [quincena] es null, no filtra.
     */
    fun <T> filterByQuincena(list: List<T>, quincena: Int?, dateOf: (T) -> String): List<T> {
        if (quincena == null) return list
        return list.filter { quincenaOf(dateOf(it)) == quincena }
    }
}