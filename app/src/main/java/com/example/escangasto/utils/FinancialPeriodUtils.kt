package com.example.escangasto.utils

import com.example.escangasto.data.model.IncomeEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** A period begins at a user-marked payment and ends before the following one. */
data class FinancialPeriod(
    val startIncomeId: Long,
    val start: Date,
    val endExclusive: Date?,
    val label: String
)

object FinancialPeriodUtils {
    /** Three letters identify the month: phones write September as "sep", "sept" or "sep.". */
    private val months = listOf(
        "ene jan", "feb", "mar", "abr apr", "may", "jun", "jul", "ago aug", "sep", "oct", "nov", "dic dec"
    )
    private val namedMonth = Regex("""(\d{1,2}) ([a-z]{3})[a-z]*\.? (\d{4}|\d{2})""")
    private val numericMonth = Regex("""(\d{1,2})/(\d{1,2})/(\d{4}|\d{2})""")
    private val isoDate = Regex("""(\d{4})-(\d{1,2})-(\d{1,2})""")

    /** Reads "5 sep 2026", "05 sept. 2026", "5/9/26" and "2026-09-05"; null if the date does not exist. */
    fun parseDate(value: String): Date? {
        val text = value.trim().lowercase()
        namedMonth.matchEntire(text)?.let {
            val (day, name, year) = it.destructured
            return dateOrNull(day, months.indexOfFirst { month -> name in month } + 1, year)
        }
        numericMonth.matchEntire(text)?.let {
            val (day, month, year) = it.destructured
            return dateOrNull(day, month.toInt(), year)
        }
        isoDate.matchEntire(text)?.let {
            val (year, month, day) = it.destructured
            return dateOrNull(day, month.toInt(), year)
        }
        return null
    }

    private fun dateOrNull(day: String, month: Int, year: String): Date? = runCatching {
        Calendar.getInstance().apply {
            isLenient = false
            clear()
            set(if (year.length == 2) 2000 + year.toInt() else year.toInt(), month - 1, day.toInt())
        }.time
    }.getOrNull()

    fun format(date: Date): String = SimpleDateFormat("d MMM yyyy", Locale("es", "MX")).format(date)

    fun periods(incomes: List<IncomeEntity>): List<FinancialPeriod> {
        val payments = incomes.filter { it.isPeriodBoundary }
            .mapNotNull { income -> parseDate(income.date)?.let { income to it } }
            .sortedBy { it.second }
        return payments.mapIndexed { index, (income, start) ->
            val next = payments.getOrNull(index + 1)?.second
            FinancialPeriod(
                startIncomeId = income.id,
                start = start,
                endExclusive = next,
                label = buildString {
                    append(format(start))
                    append(" – ")
                    append(next?.let(::format) ?: "en curso")
                }
            )
        }.reversed()
    }

    fun current(periods: List<FinancialPeriod>, now: Date = Date()): FinancialPeriod? =
        periods.firstOrNull { period ->
            !now.before(period.start) && (period.endExclusive == null || now.before(period.endExclusive))
        }

    fun <T> filter(items: List<T>, period: FinancialPeriod?, dateOf: (T) -> String): List<T> {
        if (period == null) return items
        return items.filter { item ->
            val date = parseDate(dateOf(item)) ?: return@filter false
            !date.before(period.start) && (period.endExclusive == null || date.before(period.endExclusive))
        }
    }
}
