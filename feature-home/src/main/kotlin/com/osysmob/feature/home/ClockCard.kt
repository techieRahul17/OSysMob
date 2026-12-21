package com.osysmob.feature.home

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.text.format.DateFormat
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleStartEffect
import com.osysmob.core.design.Tokens
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * The time, set large on two lines, and the date under it. It is the one large element of the home screen, so it
 * has no card around it.
 */
@Composable
internal fun ClockCard(modifier: Modifier = Modifier, readTime: () -> Long = System::currentTimeMillis) {
    val now = currentMinute(readTime)
    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales[0]
    val face = clockFace(now, DateFormat.is24HourFormat(context), locale)
    val date = formatDate(locale, now)
    val spoken = "${formatTime(context, now)}, $date"

    // TalkBack reads the whole time once, instead of the separate lines.
    Column(modifier = modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = spoken }) {
        Text(text = face.hours, maxLines = 1, softWrap = false, style = Tokens.type.display)
        Row {
            Text(
                text = face.minutes,
                modifier = Modifier.alignByBaseline(),
                color = Tokens.color.mutedText,
                maxLines = 1,
                softWrap = false,
                style = Tokens.type.display
            )
            face.period?.let { period ->
                Text(
                    text = period,
                    modifier = Modifier.alignByBaseline().padding(start = Tokens.spacing.s),
                    color = Tokens.color.mutedText,
                    style = Tokens.type.heading
                )
            }
        }
        Text(
            text = date,
            modifier = Modifier.padding(top = Tokens.spacing.m),
            color = Tokens.color.text,
            style = Tokens.type.heading
        )
    }
}

/** Android announces every new minute and every change to the clock, so nothing runs in between. */
@Composable
private fun currentMinute(readTime: () -> Long): Long {
    val context = LocalContext.current
    var now by remember { mutableLongStateOf(readTime()) }
    LifecycleStartEffect(context) {
        val receiver =
            object : BroadcastReceiver() {
                override fun onReceive(context: Context, intent: Intent) {
                    now = readTime()
                }
            }
        val changes =
            IntentFilter().apply {
                addAction(Intent.ACTION_TIME_TICK)
                addAction(Intent.ACTION_TIME_CHANGED)
                addAction(Intent.ACTION_TIMEZONE_CHANGED)
            }
        ContextCompat.registerReceiver(context, receiver, changes, ContextCompat.RECEIVER_NOT_EXPORTED)
        now = readTime()
        onStopOrDispose { context.unregisterReceiver(receiver) }
    }
    return now
}

internal fun formatTime(context: Context, time: Long): String = DateFormat.getTimeFormat(context).format(Date(time))

internal fun formatDate(locale: Locale, time: Long): String =
    SimpleDateFormat(DateFormat.getBestDateTimePattern(locale, "EEEEMMMMd"), locale).format(Date(time))
