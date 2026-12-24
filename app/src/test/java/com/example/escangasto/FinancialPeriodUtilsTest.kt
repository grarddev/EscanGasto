package com.example.escangasto

import com.example.escangasto.data.model.IncomeEntity
import com.example.escangasto.utils.FinancialPeriod
import com.example.escangasto.utils.FinancialPeriodUtils
import com.example.escangasto.utils.OcrParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FinancialPeriodUtilsTest {
    @Test fun `a payment on the 11 closes the period opened on the 10`() {
        val periods = FinancialPeriodUtils.periods(listOf(
            IncomeEntity(1, "Pago A", 100.0, "10 sep 2026", "09:00", true),
            IncomeEntity(2, "Pago B", 100.0, "11 sep 2026", "09:00", true)
        ))
        assertEquals(2, periods.size)
        assertTrue(periods.first().label.contains("11"))
        assertTrue(periods.last().label.contains("10"))
    }

    @Test fun `ordinary income does not create a period`() {
        val periods = FinancialPeriodUtils.periods(listOf(
            IncomeEntity(1, "Venta", 100.0, "10 sep 2026", "09:00", false)
        ))
        assertTrue(periods.isEmpty())
    }

    /** From the 1st to the 15th of [month]: one payment opens it and the next one closes it. */
    private fun firstHalfOf(month: Int): FinancialPeriod = FinancialPeriodUtils.periods(listOf(
        IncomeEntity(1, "Nomina", 100.0, "01/%02d/2026".format(month), "09:00", true),
        IncomeEntity(2, "Nomina", 100.0, "16/%02d/2026".format(month), "09:00", true)
    )).last()

    private fun inFirstHalf(dates: List<String>, month: Int) = FinancialPeriodUtils.filter(dates, firstHalfOf(month)) { it }

    @Test fun `an expense falls in its period however the date is written`() {
        val dates = listOf("05 sep 2026", "05 sept 2026", "05 sep. 2026", "5 Sep 2026", "5 septiembre 2026", "05/09/2026", "5/9/26", "2026-09-05")
        assertEquals(dates, inFirstHalf(dates, 9))
    }

    @Test fun `a month in English is read too`() {
        assertEquals(listOf("5 Aug 2026"), inFirstHalf(listOf("5 Aug 2026"), 8))
    }

    @Test fun `the twelve months written by the receipt reader fall in their period`() {
        for (month in 1..12) {
            val date = OcrParser.parseText(listOf("TIENDA", "05/%02d/2026".format(month))).date!!
            assertEquals(listOf(date), inFirstHalf(listOf(date), month))
        }
    }

    @Test fun `a date that does not exist falls in no period`() {
        assertEquals(emptyList<String>(), inFirstHalf(listOf("31 sep 2026", "10/24/2026", "ayer", ""), 9))
    }
}
