package com.mo3gza.downit.ui.component

import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mo3gza.downit.R
import com.mo3gza.downit.ui.icon.DownitIcons
import com.mo3gza.downit.ui.theme.DownitColors
import com.mo3gza.downit.ui.theme.DownitShapes
import com.mo3gza.downit.ui.theme.downitCard
import com.mo3gza.downit.ui.theme.hairline
import com.mo3gza.downit.ui.theme.isDownitDark
import com.mo3gza.downit.ui.theme.rowTint
import com.mo3gza.downit.util.HAPTICS
import com.mo3gza.downit.util.PreferenceUtil.getBoolean

/** Light haptic tick, unless the user turned haptics off. */
@Composable
fun rememberDownitTick(): () -> Unit {
    val haptic = LocalHapticFeedback.current
    return { if (HAPTICS.getBoolean()) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
}

/**
 * iOS 7 style switch: 51×31 track, 27dp white knob with a soft shadow,
 * the track fills with the accent gradient. Mirrors in right-to-left.
 * Purely visual; the row around it handles the toggle.
 */
@Composable
fun DownitSwitch(checked: Boolean, modifier: Modifier = Modifier, enabled: Boolean = true, pressed: Boolean = false) {
    val stretch by animateDpAsState(if (pressed) 7.dp else 0.dp, motionSpring(0.55f, 600f), label = "stretch")
    val pos by
        animateFloatAsState(
            targetValue = if (checked) 1f else 0f,
            animationSpec = motionSpring(0.62f, 520f),
            label = "knob",
        )
    val accent = MaterialTheme.colorScheme.primary
    val offTrack = Color(0xFF787880).copy(alpha = if (isDownitDark) 0.36f else 0.16f)
    val track = androidx.compose.ui.graphics.lerp(offTrack, accent, pos)
    Box(
        modifier =
            modifier
                .size(width = 51.dp, height = 31.dp)
                .clip(CircleShape)
                .background(track, CircleShape)
                .graphicsLayer { alpha = if (enabled) 1f else 0.45f }
                .padding(2.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            Modifier.offset(x = 20.dp * pos - stretch * pos)
                .size(width = 27.dp + stretch, height = 27.dp)
                .shadow(3.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.10f))
                .shadow(0.5.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.06f))
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}

/** Neutral icon tile used by rows: tile tint, hairline, text-coloured glyph. */
@Composable
fun DownitIconTile(icon: ImageVector, size: Dp = 36.dp, enabled: Boolean = true) {
    Box(
        modifier =
            Modifier.size(size)
                .clip(DownitShapes.iconTile)
                .background(rowTint)
                .border(1.dp, hairline, DownitShapes.iconTile),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = if (enabled) 1f else 0.45f),
        )
    }
}

/** The Downit brand mark: the brand-blue (#1A6BFF) tile with the play-drop glyph. */
@Composable
fun DownitBrandMark(size: Dp, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(size * 0.26f)
    Box(
        modifier =
            modifier
                .size(size)
                .shadow(if (isDownitDark) 0.dp else size / 6, shape, spotColor = DownitColors.BrandStart)
                .clip(shape)
                .background(DownitColors.Brand),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = DownitIcons.BrandGlyph,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

/** Small round back button used at the top of inner pages. */
@Composable
fun DownitBackButton(onClick: () -> Unit) {
    Box(
        modifier =
            Modifier.size(44.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .border(1.dp, hairline, CircleShape)
                .clickable(role = Role.Button, onClickLabel = stringResource(R.string.back)) { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = DownitIcons.ArrowBack,
            contentDescription = stringResource(R.string.back),
            modifier = Modifier.size(20.dp),
        )
    }
}

/**
 * Inner page: a round back button and a large title, then a scrolling list
 * on the plain background. Replaces Scaffold + LargeTopAppBar.
 */
@Composable
fun DownitPage(
    title: String,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    content: LazyListScope.() -> Unit,
) {
    LazyColumn(
        modifier =
            modifier.fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .windowInsetsPadding(WindowInsets.statusBars),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                DownitBackButton(onNavigateBack)
                Spacer(Modifier.size(10.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 26.sp,
                        letterSpacing = (-0.4).sp,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        content()
    }
}

/** A titled group: small muted label over one card. */
@Composable
fun DownitSection(title: String?, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (title != null)
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 6.dp),
            )
        Column(Modifier.fillMaxWidth().downitCard().padding(horizontal = 4.dp), content = content)
    }
}

@Composable
fun DownitRowDivider() {
    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 1.dp, color = hairline)
}

/** One row inside a section: optional icon tile, title, description, trailing content. */
@Composable
fun DownitRow(
    title: String,
    description: String? = null,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    leading: (@Composable () -> Unit)? = null,
    interactionSource: androidx.compose.foundation.interaction.MutableInteractionSource? = null,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier =
            Modifier.fillMaxWidth()
                .heightIn(min = 60.dp)
                .clip(DownitShapes.row)
                .then(if (onClick != null) (if (interactionSource != null) Modifier.clickable(interactionSource = interactionSource, indication = androidx.compose.material3.ripple(), enabled = enabled) { onClick() } else Modifier.clickable(enabled = enabled) { onClick() }) else Modifier)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (leading != null) leading() else if (icon != null) DownitIconTile(icon, enabled = enabled)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (enabled) 1f else 0.45f),
            )
            if (!description.isNullOrEmpty())
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
        }
        trailing()
    }
}

/** A row that toggles a setting, with the iOS 7 switch at the end. */
@Composable
fun DownitSwitchRow(
    title: String,
    description: String? = null,
    icon: ImageVector? = null,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit,
) {
    val tick = rememberDownitTick()
    val source = androidx.compose.runtime.remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    DownitRow(
        title = title,
        description = description,
        icon = icon,
        enabled = enabled,
        interactionSource = source,
        onClick = {
            tick()
            onCheckedChange(!checked)
        },
    ) {
        DownitSwitch(checked = checked, enabled = enabled, pressed = pressed)
    }
}

/** A row that opens another page, with a mirrored chevron. */
@Composable
fun DownitNavRow(
    title: String,
    description: String? = null,
    icon: ImageVector? = null,
    onClick: () -> Unit,
) {
    DownitRow(title = title, description = description, icon = icon, onClick = onClick) {
        Icon(
            imageVector = DownitIcons.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
        )
    }
}

/** A small rounded label, e.g. a licence name or a status. */
@Composable
fun DownitPill(text: String, accent: Boolean = false) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
        color = if (accent) DownitColors.Primary else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier =
            Modifier.clip(RoundedCornerShape(com.mo3gza.downit.ui.theme.DownitShapes.Radius))
                .background(
                    if (accent) DownitColors.Primary.copy(alpha = if (isDownitDark) 0.14f else 0.10f)
                    else rowTint
                )
                .padding(horizontal = 9.dp, vertical = 4.dp),
    )
}

/** Outlined accent button, e.g. "Retry" or "Update engine". */
@Composable
fun DownitOutlinedButton(text: String, icon: ImageVector? = null, onClick: () -> Unit) {
    Row(
        modifier =
            Modifier.heightIn(min = 36.dp)
                .clip(RoundedCornerShape(com.mo3gza.downit.ui.theme.DownitShapes.Radius))
                .border(1.dp, DownitColors.Primary, RoundedCornerShape(com.mo3gza.downit.ui.theme.DownitShapes.Radius))
                .clickable { onClick() }
                .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        if (icon != null) Icon(icon, null, tint = DownitColors.Primary, modifier = Modifier.size(15.dp))
        Text(text, color = DownitColors.Primary, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold))
    }
}
