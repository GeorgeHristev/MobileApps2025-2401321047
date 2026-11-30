package com.example.mobileapps2025_2401321047.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import com.example.mobileapps2025_2401321047.R
import com.example.mobileapps2025_2401321047.domain.Money
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

private val DATE_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")

/** 2026-11-30 → "30.11.2026" */
fun LocalDate.toDisplayText(): String = format(DATE_FORMAT)

/** 2026-11 → "Ноември 2026" (month names come from strings.xml, so they are in Bulgarian). */
@Composable
fun monthTitle(month: YearMonth): String {
    val names = stringArrayResource(R.array.month_names)
    return stringResource(R.string.month_title, names[month.monthValue - 1], month.year)
}

/** 123456 cents → "1 234,56 €" */
@Composable
fun euroText(cents: Long): String = stringResource(R.string.amount_eur, Money.format(cents))
