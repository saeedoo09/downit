package com.mo3gza.downit.ui.page.sites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.mo3gza.downit.R
import com.mo3gza.downit.ui.component.DownitNavRow
import com.mo3gza.downit.ui.component.DownitPage
import com.mo3gza.downit.ui.component.DownitSection
import com.mo3gza.downit.ui.component.DownitSectionHeader
import com.mo3gza.downit.ui.component.KeptChip
import com.mo3gza.downit.ui.component.KeptSearchField
import com.mo3gza.downit.ui.icon.DownitIcons
import com.mo3gza.downit.ui.icon.SiteIcons
import com.mo3gza.downit.util.Site
import com.mo3gza.downit.util.Sites

/**
 * Which sites work: the known ones by kind (a tap opens the site in the in-app browser), the
 * whole list under them, and one search over both. A site that isn't here opens in the browser
 * too, which catches the video from the page.
 */
@Composable
fun SitesPage(onNavigateBack: () -> Unit, onBrowse: (String) -> Unit) {
    val context = LocalContext.current
    val names = remember { Sites.all(context) }
    var query by rememberSaveable { mutableStateOf("") }
    val q = query.trim()
    val groups =
        remember(q) {
            Sites.groups
                .map { it.copy(sites = if (q.isEmpty()) it.sites else it.sites.filter { s -> Sites.matches(s, q) }) }
                .filter { it.sites.isNotEmpty() }
        }
    val letters =
        remember(q) {
            Sites.search(names, q).groupBy { it.first().uppercaseChar().takeIf { c -> c in 'A'..'Z' } ?: '#' }.toSortedMap().toList()
        }
    DownitPage(title = stringResource(R.string.sites_title), onNavigateBack = onNavigateBack) {
        item(key = "search") {
            KeptSearchField(value = query, onValueChange = { query = it }, placeholder = stringResource(R.string.sites_search))
        }
        item(key = "any") {
            DownitSection(null) {
                DownitNavRow(
                    title = stringResource(R.string.sites_any),
                    description = stringResource(R.string.sites_any_desc),
                    icon = DownitIcons.Public,
                    onClick = { onBrowse(com.mo3gza.downit.util.MediaSniffer.address(q).orEmpty()) },
                )
            }
        }
        items(groups, key = { "g${it.title}" }) { group ->
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DownitSectionHeader(stringResource(group.title))
                SiteChips(group.sites) { onBrowse("https://" + it.address) }
            }
        }
        if (letters.isNotEmpty()) {
            item(key = "allHeader") { DownitSectionHeader(stringResource(R.string.sites_all, letters.sumOf { it.second.size }.toString())) }
            items(letters, key = { "l${it.first}" }) { (letter, sites) -> LetterCard(letter, sites) }
        } else if (groups.isEmpty()) {
            item(key = "none") {
                Text(
                    text = stringResource(R.string.sites_none),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SiteChips(sites: List<Site>, onOpen: (Site) -> Unit) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        sites.forEach { site ->
            KeptChip(text = site.name, selected = false, icon = SiteIcons.icon(site.icon), onClick = { onOpen(site) })
        }
    }
}

/** One letter of the whole list, as running text: nearly a thousand chips would be a wall. */
@Composable
private fun LetterCard(letter: Char, sites: List<String>) {
    DownitSection(null) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(letter.toString(), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            Text(
                text = sites.joinToString(" · "),
                style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
