package com.mo3gza.downit.ui.page.settings.about

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mo3gza.downit.App.Companion.packageInfo
import com.mo3gza.downit.R
import com.mo3gza.downit.ui.component.DownitBrandMark
import com.mo3gza.downit.ui.component.DownitGradientButton
import com.mo3gza.downit.ui.component.DownitNavRow
import com.mo3gza.downit.ui.component.DownitPage
import com.mo3gza.downit.ui.component.DownitPill
import com.mo3gza.downit.ui.component.DownitRow
import com.mo3gza.downit.ui.component.DownitRowDivider
import com.mo3gza.downit.ui.component.DownitSection
import com.mo3gza.downit.ui.icon.DownitIcons
import com.mo3gza.downit.ui.theme.DownitColors
import com.mo3gza.downit.ui.theme.downitCard
import com.mo3gza.downit.ui.theme.hairline
import com.mo3gza.downit.ui.theme.rowTint

/** Upstream project. This page is the only place in the app that names it. */
private const val SEAL_URL = "https://github.com/JunkFood02/Seal"
private const val LICENSE_URL = "https://www.gnu.org/licenses/gpl-3.0.html"

private data class Library(val name: String, val license: String, val url: String)

private val libraries =
    listOf(
        Library("Jetpack Compose", "Apache-2.0", "https://github.com/androidx/androidx"),
        Library("Kotlin", "Apache-2.0", "https://kotlinlang.org/"),
        Library("OkHttp", "Apache-2.0", "https://github.com/square/okhttp"),
        Library("Coil", "Apache-2.0", "https://github.com/coil-kt/coil"),
        Library("MMKV", "BSD-3", "https://github.com/Tencent/MMKV"),
        Library("Room", "Apache-2.0", "https://developer.android.com/jetpack/androidx/releases/room"),
        Library("Accompanist", "Apache-2.0", "https://github.com/google/accompanist"),
        Library("material-motion-compose", "Apache-2.0", "https://github.com/fornewid/material-motion-compose"),
        Library("Monet", "Apache-2.0", "https://github.com/Kyant0/Monet"),
        Library("Material color utilities", "Apache-2.0", "https://github.com/material-foundation/material-color-utilities"),
        Library("Lucide (icon shapes)", "ISC", "https://lucide.dev/"),
        Library("Read You", "GPL-3.0", "https://github.com/Ashinch/ReadYou"),
        Library("Termux", "GPL-3.0", "https://github.com/termux/termux-app"),
        Library("dvd", "GPL-3.0", "https://github.com/yausername/dvd"),
    )

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreditsPage(onNavigateBack: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    val versionName = packageInfo.versionName.orEmpty()

    DownitPage(title = stringResource(R.string.credits_title), onNavigateBack = onNavigateBack) {
        item {
            Column(
                modifier =
                    Modifier.fillMaxWidth()
                        .downitCard(RoundedCornerShape(24.dp))
                        .padding(horizontal = 18.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                DownitBrandMark(size = 72.dp)
                Text(
                    text = "Downit",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold, fontSize = 21.sp),
                )
                Text(
                    text = stringResource(R.string.version_name, versionName),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(R.string.open_source_line),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                DownitGradientButton(onClick = { uriHandler.openUri(DownitRepository) }) {
                    Icon(DownitIcons.Code, null, tint = DownitColors.OnAccent, modifier = Modifier.size(18.dp))
                    Text(
                        text = stringResource(R.string.source_code),
                        color = DownitColors.OnAccent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }
            }
        }
        item {
            DownitSection(title = stringResource(R.string.based_on)) {
                Column(
                    modifier = Modifier.fillMaxWidth().clickable { uriHandler.openUri(SEAL_URL) }.padding(vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            modifier =
                                Modifier.size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(rowTint)
                                    .border(1.dp, hairline, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("S", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                        }
                        Column(Modifier.weight(1f)) {
                            Text("Seal", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(
                                text = "JunkFood02 · github.com/JunkFood02/Seal",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        DownitPill("GPL-3.0", accent = true)
                    }
                    Text(
                        text = stringResource(R.string.seal_note),
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        item {
            DownitSection(title = stringResource(R.string.engines)) {
                EngineRow("yt-dlp", stringResource(R.string.role_ytdlp), "Unlicense") {
                    uriHandler.openUri(YtdlpRepository)
                }
                DownitRowDivider()
                EngineRow("youtubedl-android", stringResource(R.string.role_ydl_android), "GPL-3.0") {
                    uriHandler.openUri("https://github.com/yausername/youtubedl-android")
                }
                DownitRowDivider()
                EngineRow("FFmpeg", stringResource(R.string.role_ffmpeg), "GPL-2.0") {
                    uriHandler.openUri("https://ffmpeg.org/")
                }
                DownitRowDivider()
                EngineRow("aria2", "aria2c", "GPL-2.0") { uriHandler.openUri("https://github.com/aria2/aria2") }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.libraries),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 6.dp),
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth().downitCard().padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    libraries.forEach { lib ->
                        Row(
                            modifier =
                                Modifier.heightIn(min = 32.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(rowTint)
                                    .border(1.dp, hairline, RoundedCornerShape(16.dp))
                                    .clickable { uriHandler.openUri(lib.url) }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(lib.name, style = MaterialTheme.typography.labelLarge)
                            Text(
                                lib.license,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
        item {
            DownitSection(title = null) {
                DownitNavRow(
                    title = stringResource(R.string.license_text),
                    icon = DownitIcons.Description,
                    onClick = { uriHandler.openUri(LICENSE_URL) },
                )
            }
        }
    }
}

@Composable
private fun EngineRow(name: String, role: String, license: String, onClick: () -> Unit) {
    DownitRow(title = name, description = role, onClick = onClick) {
        DownitPill(license)
        Icon(
            imageVector = DownitIcons.OpenInNew,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp),
        )
    }
}
