package com.example.escangasto

import com.example.escangasto.utils.OcrParser
import com.example.escangasto.utils.QuincenaUtils
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar

class QuincenaUtilsTest {

    private fun dia(dia: Int, mes: Int, anio: Int): Calendar =
        Calendar.getInstance().apply { clear(); set(anio, mes - 1, dia) }

    private fun filtrar(fechas: List<String>, quincena: Int?, hoy: Calendar) =
        QuincenaUtils.filterByQuincena(fechas, quincena, hoy) { it }

    @Test
    fun `cada quincena suma solo el mes en curso`() {
        val fechas = listOf("05 nov 2026", "05 dic 2026", "15 dic 2026", "16 dic 2026", "31 dic 2026", "20 nov 2026", "05 dic 2025")
        val hoy = dia(23, 12, 2026)

        assertEquals(listOf("05 dic 2026", "15 dic 2026"), filtrar(fechas, 1, hoy))
        assertEquals(listOf("16 dic 2026", "31 dic 2026"), filtrar(fechas, 2, hoy))
    }

    @Test
    fun `sin quincena elegida muestra todo`() {
        val fechas = listOf("05 nov 2026", "05 dic 2026", "sin fecha")

        assertEquals(fechas, filtrar(fechas, null, dia(23, 12, 2026)))
    }

    @Test
    fun `los doce meses que escribe el lector cuentan en su quincena`() {
        for (mes in 1..12) {
            val fecha = OcrParser.parseText(listOf("Tienda", "05/$mes/2026")).date!!

            assertEquals(listOf(fecha), filtrar(listOf(fecha), 1, dia(10, mes, 2026)))
        }
    }

    @Test
    fun `reconoce las fechas que escribe el telefono o la persona`() {
        val fechas = listOf("05 sept 2026", "05 sep. 2026", "5 Sep 2026", "5 septiembre 2026", "05/09/2026", "5/9/26")

        assertEquals(fechas, filtrar(fechas, 1, dia(10, 9, 2026)))
    }

    @Test
    fun `una fecha que no se entiende no entra en ninguna quincena`() {
        val fechas = listOf("10/24/2026", "ayer", "")
        val hoy = dia(10, 12, 2026)

        assertEquals(emptyList<String>(), filtrar(fechas, 1, hoy) + filtrar(fechas, 2, hoy))
    }
}
