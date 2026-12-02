package io.github.stub1t.chronicals.ui.today

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.stub1t.chronicals.R
import io.github.stub1t.chronicals.data.Diary
import io.github.stub1t.chronicals.data.Times
import io.github.stub1t.chronicals.ui.day.DayContent
import io.github.stub1t.chronicals.ui.day.DayViewModel
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Composable
fun TodayScreen(diary: Diary, openLog: io.github.stub1t.chronicals.ui.OpenLog? = null, onLogOpened: () -> Unit = {}, openSettings: () -> Unit = {}) {
    // Back from the background after midnight: Today moves on to the new day.
    var today by remember { mutableStateOf(Times.today()) }
    LifecycleResumeEffect(Unit) {
        today = Times.today()
        onPauseOrDispose {}
    }
    // The arrows move to earlier days and back, up to today; null means today, so a day left open follows midnight.
    var picked by rememberSaveable { mutableStateOf<String?>(null) }
    val date = picked?.let(LocalDate::parse)?.takeIf { it < today } ?: today
    fun go(to: LocalDate) { picked = if (to < today) to.toString() else null }
    // A tapped notification for one of today's logs shows today, where the log opens.
    androidx.compose.runtime.LaunchedEffect(openLog) { if (openLog?.date == today) picked = null }
    val isToday = date == today
    val vm: DayViewModel = viewModel(key = "day-$date") { DayViewModel(diary, date) }
    val state by vm.state.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(top = 12.dp, bottom = 32.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { go(date.minusDays(1)) }) { Icon(Icons.AutoMirrored.Outlined.KeyboardArrowLeft, stringResource(R.string.prev_day)) }
            Text(
                date.format(DateTimeFormatter.ofPattern(datePattern(date.year != today.year))),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            if (!isToday) TextButton(onClick = { go(today) }) { Text(stringResource(R.string.nav_today)) }
            IconButton(onClick = { go(date.plusDays(1)) }, enabled = !isToday) {
                Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, stringResource(R.string.next_day))
            }
        }
        Text(
            if (isToday) greeting(state.profile?.displayName)
            else if (date == today.minusDays(1)) stringResource(R.string.today_yesterday)
            else date.dayOfWeek.getDisplayName(java.time.format.TextStyle.FULL, java.util.Locale.getDefault()),
            style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 12.dp),
        )
        Spacer(Modifier.height(24.dp))
        DayContent(vm, isToday = isToday, openLogId = openLog?.takeIf { it.date == date }?.logId, onLogOpened = onLogOpened, openSettings = openSettings)
    }
}

/** "Wednesday 14 October" in the phone's language, with the year for days in another year. */
private fun datePattern(withYear: Boolean): String =
    android.text.format.DateFormat.getBestDateTimePattern(java.util.Locale.getDefault(), if (withYear) "EEEEdMMMMyyyy" else "EEEEdMMMM")

@Composable
private fun greeting(name: String?): String {
    val hour = LocalTime.now().hour
    val part = when {
        hour < 5 -> 0
        hour < 12 -> 1
        hour < 18 -> 2
        else -> 3
    }
    val named = !name.isNullOrBlank()
    return when (part) {
        0 -> if (named) stringResource(R.string.today_greeting_night_name, name) else stringResource(R.string.today_greeting_night)
        1 -> if (named) stringResource(R.string.today_greeting_morning_name, name) else stringResource(R.string.today_greeting_morning)
        2 -> if (named) stringResource(R.string.today_greeting_afternoon_name, name) else stringResource(R.string.today_greeting_afternoon)
        else -> if (named) stringResource(R.string.today_greeting_evening_name, name) else stringResource(R.string.today_greeting_evening)
    }
}
