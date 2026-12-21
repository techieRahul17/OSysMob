package com.osysmob.feature.home

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.text.format.DateFormat
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.semantics
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleStartEffect
import com.osysmob.core.design.Tokens
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Shows the time and date in the user's own format. */
@Composable
internal fun ClockCard(modifier: Modifier = Modifier, readTime: () -> Long = System::currentTimeMillis) {
    val now = currentMinute(readTime)
    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales[0]

    HomeCardSurface(modifier) {
        // TalkBack reads the time and the date as one item.
        Column(modifier = Modifier.semantics(mergeDescendants = true) {}.padding(Tokens.spacing.l)) {
            Text(
                text = formatTime(context, now),
                modifier = Modifier.fillMaxWidth(),
                // Shrinks instead of wrapping when the font size is very large.
                autoSize =
                    TextAutoSize.StepBased(
                        minFontSize = Tokens.type.body.fontSize,
                        maxFontSize = Tokens.type.display.fontSize
                    ),
                maxLines = 1,
                style = Tokens.type.display
            )
            Text(text = formatDate(locale, now), color = Tokens.color.mutedText, style = Tokens.type.heading)
        }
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
