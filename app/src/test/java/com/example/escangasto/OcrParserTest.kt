package com.example.escangasto

import com.example.escangasto.utils.OcrParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class OcrParserTest {

    private fun leer(vararg lineas: String) = OcrParser.parseText(lineas.toList())

    @Test
    fun `saca comercio, fecha y total de un ticket`() {
        val ticket = leer("ABARROTES LA ESQUINA", "Av. Hidalgo 120", "Fecha: 14/11/2026", "Leche 28.50", "Pan 42.00", "TOTAL 70.50")

        assertEquals("ABARROTES LA ESQUINA", ticket.merchant)
        assertEquals("14 nov 2026", ticket.date)
        assertEquals(70.50, ticket.amount!!, 0.0)
    }

    @Test
    fun `lee importes con coma de miles`() {
        assertEquals(1250.00, leer("Muebles Roble", "TOTAL $1,250.00").amount!!, 0.0)
        assertEquals(12345.60, leer("Muebles Roble", "TOTAL 12,345.60").amount!!, 0.0)
        assertEquals(1250.00, leer("Muebles Roble", "TOTAL 1250.00").amount!!, 0.0)
    }

    @Test
    fun `el total gana al billete con que se pago`() {
        assertEquals(187.50, leer("Farmacia", "TOTAL 187.50", "SU PAGO 200.00", "CAMBIO 12.50").amount!!, 0.0)
    }

    @Test
    fun `el total gana al subtotal y al producto mas caro`() {
        assertEquals(600.00, leer("Ferretería", "Taladro 900.00", "Descuento 300.00", "SUBTOTAL 517.24", "TOTAL 600.00", "SUMA 600.10").amount!!, 0.0)
    }

    @Test
    fun `sin la palabra total usa el importe a pagar`() {
        assertEquals(85.00, leer("Taquería", "Orden 120.00", "Descuento 35.00", "NETO 85.00").amount!!, 0.0)
    }

    @Test
    fun `sin ninguna pista toma el importe mas grande`() {
        assertEquals(65.00, leer("Puesto de jugos", "Jugo 35.00", "Torta 65.00", "Agua 15.00").amount!!, 0.0)
    }

    @Test
    fun `entiende el dia o el año al principio`() {
        assertEquals("05 oct 2026", leer("Cafetería", "2026-10-05").date)
        assertEquals("07 ene 2026", leer("Cafetería", "7/1/26").date)
    }

    @Test
    fun `un ticket vacio no inventa nada`() {
        val ticket = leer()

        assertNull(ticket.merchant)
        assertNull(ticket.amount)
        assertNull(ticket.date)
    }
}
