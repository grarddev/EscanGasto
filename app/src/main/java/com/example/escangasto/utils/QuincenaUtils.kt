package com.example.escangasto.utils

import java.util.Calendar

/**
 * Utilidades para ver los movimientos por quincena del mes en curso.
 *
 * Quincena 1: días 1 al 15.
 * Quincena 2: días 16 al final del mes.
 */
object QuincenaUtils {

    private val MONTHS = listOf("ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sep", "oct", "nov", "dic")

    // "05 dic 2026". Según el teléfono, un mismo mes se escribe "sep", "sept" o "sep.": bastan tres letras.
    private val NAMED_MONTH = Regex("""(\d{1,2}) ([a-z]{3})[a-z]*\.? (\d{4}|\d{2})""")

    // "05/12/2026"
    private val NUMERIC_MONTH = Regex("""(\d{1,2})/(\d{1,2})/(\d{4}|\d{2})""")

    /** Día, mes y año de una fecha en texto. Devuelve null si no se puede interpretar. */
    private fun parse(date: String): Triple<Int, Int, Int>? {
        val text = date.trim().lowercase()
        val named = NAMED_MONTH.matchEntire(text)
        val match = named ?: NUMERIC_MONTH.matchEntire(text) ?: return null

        val day = match.groupValues[1].toInt()
        val month = if (named != null) MONTHS.indexOf(match.groupValues[2]) + 1 else match.groupValues[2].toInt()
        val year = match.groupValues[3].toInt().let { if (it < 100) 2000 + it else it }

        return if (month in 1..12 && day in 1..31) Triple(day, month, year) else null
    }

    /**
     * Filtra una lista por quincena del mes de [today]. Si [quincena] es null, no filtra.
     */
    fun <T> filterByQuincena(
        list: List<T>,
        quincena: Int?,
        today: Calendar = Calendar.getInstance(),
        dateOf: (T) -> String
    ): List<T> {
        if (quincena == null) return list
        return list.filter { item ->
            val (day, month, year) = parse(dateOf(item)) ?: return@filter false
            year == today.get(Calendar.YEAR) &&
                month == today.get(Calendar.MONTH) + 1 &&
                quincena == if (day <= 15) 1 else 2
        }
    }
}
