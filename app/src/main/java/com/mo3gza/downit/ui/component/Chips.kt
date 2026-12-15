package com.mo3gza.downit.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableChipColors
import androidx.compose.material3.SelectableChipElevation
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mo3gza.downit.R
import com.mo3gza.downit.ui.icon.DownitIcons
import com.mo3gza.downit.ui.theme.DownitColors
import com.mo3gza.downit.ui.theme.DownitShapes
import com.mo3gza.downit.ui.theme.glassFill
import com.mo3gza.downit.ui.theme.glassLine

/**
 * Downit chip: soft-glass capsule (moderate 9-10dp corners) at one degree;
 * the selected chip fills with the blue -> violet gradient.
 */
@Composable
fun DownitChip(
    modifier: Modifier = Modifier,
    label: String,
    selected: Boolean = false,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    iconColor: Color? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    onClick: () -> Unit,
) {
    val shape = DownitShapes.capsule
    val contentColor =
        if (selected) com.mo3gza.downit.ui.theme.DownitColors.OnAccent else MaterialTheme.colorScheme.onSurface
    Row(
        modifier =
            modifier
                .padding(horizontal = 4.dp, vertical = 4.dp)
                .alpha(if (enabled) 1f else 0.45f)
                .clip(shape)
                .then(
                    if (selected) Modifier.background(DownitColors.gradient)
                    else Modifier.background(glassFill).border(1.dp, glassLine, shape)
                )
                .clickable(enabled = enabled) { onClick() }
                .padding(horizontal = 13.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        icon?.let {
            Icon(
                imageVector = it,
                contentDescription = null,
                modifier = Modifier.size(16.dp).padding(end = 2.dp),
                tint = iconColor ?: contentColor,
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = if (icon != null) 4.dp else 0.dp),
        )
        trailingIcon?.invoke()
    }
}

@Composable
fun ButtonChip(
    modifier: Modifier = Modifier,
    label: String,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    iconColor: Color = MaterialTheme.colorScheme.primary,
    iconDescription: String? = null,
    onClick: () -> Unit,
) {
    DownitChip(
        modifier = modifier,
        label = label,
        enabled = enabled,
        icon = icon,
        iconColor = iconColor,
        onClick = onClick,
    )
}

@Composable
fun FlatButtonChip(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    label: String,
    iconColor: Color = MaterialTheme.colorScheme.primary,
    labelColor: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit,
) {
    DownitChip(modifier = modifier, label = label, icon = icon, iconColor = iconColor, onClick = onClick)
}

@Composable
fun OutlinedButtonChip(
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    label: String,
    shape: Shape = DownitShapes.capsule,
    onClick: () -> Unit,
) {
    DownitChip(modifier = modifier, label = label, icon = icon, onClick = onClick)
}

@Composable
fun SingleChoiceChip(
    modifier: Modifier = Modifier,
    selected: Boolean,
    enabled: Boolean = true,
    label: String,
    leadingIcon: ImageVector = DownitIcons.Check,
    onClick: () -> Unit,
) {
    DownitChip(
        modifier = modifier,
        label = label,
        selected = selected,
        enabled = enabled,
        icon = if (selected) leadingIcon else null,
        onClick = onClick,
    )
}

@Composable
fun VideoFilterChip(
    modifier: Modifier = Modifier,
    selected: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit,
    label: String,
    leadingIcon: ImageVector? = null,
) {
    DownitChip(
        modifier = modifier,
        label = label,
        selected = selected,
        enabled = enabled,
        icon = leadingIcon,
        onClick = onClick,
    )
}

@Composable
fun ShortcutChip(
    modifier: Modifier = Modifier,
    text: String,
    onClick: (() -> Unit)? = null,
    onRemove: (() -> Unit)? = null,
) {
    DownitChip(
        modifier = modifier,
        label = text,
        onClick = { onClick?.invoke() },
        trailingIcon = {
            onRemove?.let {
                Icon(
                    imageVector = DownitIcons.Clear,
                    contentDescription = stringResource(id = R.string.remove),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier =
                        Modifier.padding(start = 6.dp).size(15.dp).clickable { onRemove() },
                )
            }
        },
    )
}

@Composable
fun SingleSelectChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    trailingIcon: @Composable (() -> Unit)? = null,
    colors: SelectableChipColors? = null,
    border: androidx.compose.foundation.BorderStroke? = null,
    elevation: SelectableChipElevation? = null,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    val shape = DownitShapes.capsule
    val contentColor = if (selected) com.mo3gza.downit.ui.theme.DownitColors.OnAccent else MaterialTheme.colorScheme.onSurface
    Row(
        modifier =
            modifier
                .padding(horizontal = 4.dp, vertical = 4.dp)
                .alpha(if (enabled) 1f else 0.45f)
                .clip(shape)
                .then(
                    if (selected) Modifier.background(DownitColors.gradient)
                    else Modifier.background(glassFill).border(1.dp, glassLine, shape)
                )
                .clickable(enabled = enabled) { onClick() }
                .padding(horizontal = 13.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.material3.LocalContentColor provides contentColor
        ) {
            label()
        }
        trailingIcon?.invoke()
    }
}
