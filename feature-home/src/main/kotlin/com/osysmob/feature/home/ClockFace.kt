package com.osysmob.feature.home

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * The hours and minutes on two lines. Both always have two digits, so the time forms an even block. [period] is AM or
 * PM, and null on a 24-hour clock.
 */
internal data class ClockFace(val hours: String, val minutes: String, val period: String?)

internal fun clockFace(time: Long, use24Hours: Boolean, locale: Locale): ClockFace {
    val date = Date(time)
    fun format(pattern: String) = SimpleDateFormat(pattern, locale).format(date)
    return if (use24Hours) {
        ClockFace(hours = format("HH"), minutes = format("mm"), period = null)
    } else {
        ClockFace(hours = format("hh"), minutes = format("mm"), period = format("a"))
    }
}
