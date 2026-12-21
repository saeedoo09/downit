package com.mo3gza.downit.ui.page.settings.download

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mo3gza.downit.R
import com.mo3gza.downit.ui.component.DownitPage
import com.mo3gza.downit.ui.component.DownitRowDivider
import com.mo3gza.downit.ui.component.DownitSection
import com.mo3gza.downit.ui.component.DownitSwitchRow
import com.mo3gza.downit.ui.component.KeptSegmented
import com.mo3gza.downit.ui.icon.DownitIcons
import com.mo3gza.downit.util.AUTO_RESUME
import com.mo3gza.downit.util.MAX_CONCURRENT
import com.mo3gza.downit.util.PreferenceUtil.getBoolean
import com.mo3gza.downit.util.PreferenceUtil.getInt
import com.mo3gza.downit.util.PreferenceUtil.updateBoolean
import com.mo3gza.downit.util.PreferenceUtil.updateInt
import com.mo3gza.downit.util.QUEUE_SUMMARY
import com.mo3gza.downit.util.RETRY_COUNT
import com.mo3gza.downit.util.RETRY_DELAY
import com.mo3gza.downit.util.RETRY_MAX_DELAY

private val concurrencyChoices = listOf(1, 2, 3, 4, 5)
private val retryChoices = listOf(0, 1, 3, 5, 10)
private val delayChoices = listOf(5, 10, 30, 60)
private val capChoices = listOf(60, 300, 900)

/** Index of [value] in [choices], or of the closest one when the stored value isn't offered. */
private fun nearest(choices: List<Int>, value: Int): Int =
    choices.indices.minBy { kotlin.math.abs(choices[it] - value) }

@Composable
private fun secondsLabel(s: Int): String =
    if (s < 60) stringResource(R.string.short_seconds, s.toString()) else stringResource(R.string.short_minutes, (s / 60).toString())

/** How downloads behave: how many at once, how failures are retried and what happens after a restart. */
@Composable
fun DownloadBehaviourPage(onNavigateBack: () -> Unit) {
    var concurrency by remember { mutableIntStateOf(MAX_CONCURRENT.getInt()) }
    var summary by remember { mutableStateOf(QUEUE_SUMMARY.getBoolean()) }
    var retries by remember { mutableIntStateOf(RETRY_COUNT.getInt()) }
    var delay by remember { mutableIntStateOf(RETRY_DELAY.getInt()) }
    var cap by remember { mutableIntStateOf(RETRY_MAX_DELAY.getInt()) }
    var autoResume by remember { mutableStateOf(AUTO_RESUME.getBoolean()) }

    DownitPage(title = stringResource(R.string.download_behaviour), onNavigateBack = onNavigateBack) {
        item {
            DownitSection(title = stringResource(R.string.section_queue)) {
                Setting(stringResource(R.string.max_concurrent), stringResource(R.string.max_concurrent_desc)) {
                    KeptSegmented(
                        options = concurrencyChoices.map { it.toString() },
                        selectedIndex = nearest(concurrencyChoices, concurrency),
                        onSelect = {
                            concurrency = concurrencyChoices[it]
                            MAX_CONCURRENT.updateInt(concurrency)
                        },
                    )
                }
                DownitRowDivider()
                DownitSwitchRow(
                    title = stringResource(R.string.queue_summary),
                    description = stringResource(R.string.queue_summary_desc),
                    icon = DownitIcons.Bell,
                    checked = summary,
                ) {
                    summary = it
                    QUEUE_SUMMARY.updateBoolean(it)
                }
            }
        }
        item {
            DownitSection(title = stringResource(R.string.section_failures)) {
                Setting(stringResource(R.string.retry_count), stringResource(R.string.retry_count_desc)) {
                    KeptSegmented(
                        options = retryChoices.map { it.toString() },
                        selectedIndex = nearest(retryChoices, retries),
                        onSelect = {
                            retries = retryChoices[it]
                            RETRY_COUNT.updateInt(retries)
                        },
                    )
                }
                DownitRowDivider()
                Setting(stringResource(R.string.retry_delay), stringResource(R.string.retry_delay_desc)) {
                    KeptSegmented(
                        options = delayChoices.map { secondsLabel(it) },
                        selectedIndex = nearest(delayChoices, delay),
                        onSelect = {
                            delay = delayChoices[it]
                            RETRY_DELAY.updateInt(delay)
                        },
                    )
                }
                DownitRowDivider()
                Setting(stringResource(R.string.retry_max_delay), stringResource(R.string.retry_max_delay_desc)) {
                    KeptSegmented(
                        options = capChoices.map { secondsLabel(it) },
                        selectedIndex = nearest(capChoices, cap),
                        onSelect = {
                            cap = capChoices[it]
                            RETRY_MAX_DELAY.updateInt(cap)
                        },
                    )
                }
                DownitRowDivider()
                DownitSwitchRow(
                    title = stringResource(R.string.auto_resume),
                    description = stringResource(R.string.auto_resume_desc),
                    icon = DownitIcons.Restore,
                    checked = autoResume,
                ) {
                    autoResume = it
                    AUTO_RESUME.updateBoolean(it)
                }
            }
        }
    }
}

/** A setting with its control under the title, for choices that don't fit on one line. */
@Composable
internal fun Setting(title: String, description: String, control: @Composable () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        control()
    }
}
