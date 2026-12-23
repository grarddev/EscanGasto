package com.example.escangasto.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.regex.Pattern

/**
 * Resultado del procesamiento OCR de un ticket.
 */
data class OcrResult(
    val merchant: String?,
    val amount: Double?,
    val date: String?
)

object OcrParser {

    // Meses abreviados en español para normalizar fechas al formato canónico "dd MMM yyyy"
    private val monthNamesEs = arrayOf("ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sep", "oct", "nov", "dic")

    // Patrones para buscar fecha
    private val datePatterns = listOf(
        Pattern.compile("\\b(\\d{1,2})[-/](\\d{1,2})[-/](\\d{2,4})\\b"), // 24/10/2023, 24-10-23
        Pattern.compile("\\b(\\d{4})[-/](\\d{1,2})[-/](\\d{1,2})\\b")  // 2023-10-24
    )

    // Importes con centavos, con o sin coma de miles: 187.50, 1250.00, 1,250.00
    private val amountPattern = Pattern.compile("[$]?\\s*(\\d{1,3}(?:,\\d{3})+\\.\\d{2}|\\d{1,6}\\.\\d{2})\\b")

    // Palabras clave comunes de total
    private val totalKeywords = listOf("total", "neto", "pago", "import", "monto", "sum")
    private val totalPattern = Pattern.compile("\\btotal\\b", Pattern.CASE_INSENSITIVE)

    /** «Total» pesa más que «su pago» o «subtotal», y esos más que un importe suelto. */
    private fun totalWeight(line: String): Int = when {
        totalPattern.matcher(line).find() -> 2
        totalKeywords.any { line.contains(it, ignoreCase = true) } -> 1
        else -> 0
    }

    /** Convierte una fecha en formato "dd MMM yyyy" (es-MX), el canónico de la app. */
    private fun formatDate(day: Int, month: Int, year: Int): String {
        val fullYear = if (year in 0..99) 2000 + year else year
        return String.format(Locale.US, "%02d %s %d", day, monthNamesEs[month - 1], fullYear)
    }

    /**
     * Parsea las líneas de texto reconocidas por ML Kit para extraer Comercio, Monto y Fecha.
     */
    fun parseText(lines: List<String>): OcrResult {
        if (lines.isEmpty()) return OcrResult(null, null, null)

        var merchant: String? = null
        var amount: Double? = null
        var dateStr: String? = null

        // 1. Extraer nombre del comercio: Usualmente es la primera línea no vacía, 
        // excluyendo aquellas que contengan solo números o patrones de fecha/hora.
        for (line in lines) {
            val trimmed = line.trim()
            if (trimmed.length > 2 && 
                !trimmed.matches(Regex(".*\\d{2,}.*")) && 
                !trimmed.contains("fecha", ignoreCase = true) &&
                !trimmed.contains("ticket", ignoreCase = true)
            ) {
                merchant = trimmed
                break
            }
        }
        // Si no se encuentra un comercio limpio, tomamos la primera línea de texto
        if (merchant == null && lines.isNotEmpty()) {
            merchant = lines.firstOrNull { it.trim().isNotEmpty() }?.trim()
        }

        // 2. Extraer fecha
        for (line in lines) {
            for ((index, pattern) in datePatterns.withIndex()) {
                val matcher = pattern.matcher(line)
                if (matcher.find()) {
                    val (day, month, year) = if (index == 0) {
                        Triple(
                            matcher.group(1).toIntOrNull(),
                            matcher.group(2).toIntOrNull(),
                            matcher.group(3).toIntOrNull()
                        )
                    } else {
                        Triple(
                            matcher.group(3).toIntOrNull(),
                            matcher.group(2).toIntOrNull(),
                            matcher.group(1).toIntOrNull()
                        )
                    }
                    dateStr = if (day != null && month != null && year != null && month in 1..12 && day in 1..31) {
                        formatDate(day, month, year)
                    } else {
                        matcher.group()
                    }
                    break
                }
            }
            if (dateStr != null) break
        }

        // 3. Extraer monto total
        // Gana la línea que más pesa. A igual peso, la última; si ninguna nombra un total, el importe más grande.
        var bestWeight = 0
        for (line in lines) {
            val weight = totalWeight(line)
            val matcher = amountPattern.matcher(line)
            while (matcher.find()) {
                val value = matcher.group(1).replace(",", "").toDoubleOrNull() ?: continue
                val best = amount
                if (best == null || weight > bestWeight || (weight == bestWeight && (weight > 0 || value > best))) {
                    amount = value
                    bestWeight = weight
                }
            }
        }

        return OcrResult(
            merchant = merchant,
            amount = amount,
            date = dateStr ?: SimpleDateFormat("dd MMM yyyy", Locale("es", "MX")).format(Date())
        )
    }
}
