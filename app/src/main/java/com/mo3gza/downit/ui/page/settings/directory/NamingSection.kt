package com.mo3gza.downit.ui.page.settings.directory

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mo3gza.downit.R
import com.mo3gza.downit.ui.page.settings.download.Setting
import com.mo3gza.downit.ui.component.DownitRowDivider
import com.mo3gza.downit.ui.component.DownitSection
import com.mo3gza.downit.ui.component.DownitSwitchRow
import com.mo3gza.downit.ui.component.KeptChip
import com.mo3gza.downit.ui.component.KeptSearchField
import com.mo3gza.downit.ui.icon.DownitIcons
import com.mo3gza.downit.util.FILENAME_DATE_FORMAT
import com.mo3gza.downit.util.FILENAME_TEMPLATE
import com.mo3gza.downit.util.FileNameTemplate
import com.mo3gza.downit.util.PreferenceUtil.getBoolean
import com.mo3gza.downit.util.PreferenceUtil.getString
import com.mo3gza.downit.util.PreferenceUtil.updateBoolean
import com.mo3gza.downit.util.PreferenceUtil.updateString
import com.mo3gza.downit.util.TYPE_FOLDERS

/** How saved files are sorted into folders and what they are called. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun NamingSection() {
    var typeFolders by remember { mutableStateOf(TYPE_FOLDERS.getBoolean()) }
    var template by remember { mutableStateOf(FILENAME_TEMPLATE.getString()) }
    var dateFormat by remember { mutableStateOf(FileNameTemplate.dateFormat) }

    DownitSection(title = stringResource(R.string.section_naming)) {
        DownitSwitchRow(
            title = stringResource(R.string.type_folders),
            description = stringResource(R.string.type_folders_desc),
            icon = DownitIcons.Folder,
            checked = typeFolders,
        ) {
            typeFolders = it
            TYPE_FOLDERS.updateBoolean(it)
        }
        DownitRowDivider()
        Setting(stringResource(R.string.filename_template), stringResource(R.string.filename_template_desc)) {
            KeptSearchField(
                value = template,
                onValueChange = {
                    template = it
                    FILENAME_TEMPLATE.updateString(it)
                },
                placeholder = "{title} {quality}",
                leadingIcon = DownitIcons.Edit,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FileNameTemplate.placeholders.forEach { ph ->
                    KeptChip(
                        text = ph,
                        selected = false,
                        onClick = {
                            template = (template.trimEnd() + " " + ph).trim()
                            FILENAME_TEMPLATE.updateString(template)
                        },
                    )
                }
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FileNameTemplate.dateFormats.forEach { f ->
                    KeptChip(
                        text = f,
                        selected = f == dateFormat,
                        onClick = {
                            dateFormat = f
                            FILENAME_DATE_FORMAT.updateString(f)
                        },
                    )
                }
            }
            val preview =
                FileNameTemplate.render(
                    title = stringResource(R.string.sample_title),
                    quality = "1080p",
                    site = "YouTube",
                    id = "dQw4w9WgXcQ",
                    template = template.ifBlank { "{title}" },
                    dateFormat = dateFormat,
                ) + ".mp4"
            Text(
                text = stringResource(R.string.filename_preview, preview),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}
