package com.mo3gza.downit.ui.component

import com.mo3gza.downit.ui.theme.action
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
    val offTrack = if (isDownitDark) Color(0x5C787880) else Color(0x29787880)
    val track = androidx.compose.ui.graphics.lerp(offTrack, accent, pos)
    // Kept: a soft accent glow around the switch when on, except in the Simple glass level.
    val glow = if (glassCeiling() != NavStyle.SIMPLE && enabled) pos else 0f
    Box(
        modifier =
            modifier
                .size(width = 51.dp, height = 31.dp)
                .shadow(
                    elevation = 10.dp * glow,
                    shape = CircleShape,
                    ambientColor = accent.copy(alpha = 0.12f),
                    spotColor = accent.copy(alpha = 0.30f),
                )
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

/**
 * Kept icon tile: 42dp, 14dp corners, accent (or danger) at 10% light / 16% dark,
 * a 1dp border of the same colour at 18%, and a 22dp glyph in that colour.
 */
@Composable
fun DownitIconTile(
    icon: ImageVector,
    size: Dp = 42.dp,
    enabled: Boolean = true,
    danger: Boolean = false,
    color: Color? = null,
) {
    val base = color ?: if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    val tint = if (enabled) base else MaterialTheme.colorScheme.onSurfaceVariant
    Box(
        modifier =
            Modifier.size(size)
                .clip(DownitShapes.iconTile)
                .background(tint.copy(alpha = if (isDownitDark) 0.16f else 0.10f))
                .border(1.dp, tint.copy(alpha = 0.18f), DownitShapes.iconTile),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(size * 22f / 42f),
            tint = tint.copy(alpha = if (enabled) 1f else 0.45f),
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

/**
 * Kept round action button (the white circles beside page titles): 52dp,
 * card fill, no border, a soft shadow; shrinks to 0.97 while pressed.
 */
@Composable
fun DownitCircleButton(
    icon: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    size: Dp = 52.dp,
    onClick: () -> Unit,
) {
    val source = androidx.compose.runtime.remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) com.mo3gza.downit.ui.theme.KeptMotion.PillPress else 1f, motionSpring(0.7f, 400f), label = "circlePress")
    Box(
        modifier =
            modifier
                .size(size)
                .scale(scale)
                .shadow(if (isDownitDark) 0.dp else 6.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.06f), spotColor = Color.Black.copy(alpha = 0.10f))
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .then(if (isDownitDark) Modifier.border(1.dp, hairline, CircleShape) else Modifier)
                .clickable(interactionSource = source, indication = androidx.compose.material3.ripple(), role = Role.Button) { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Icon(imageVector = icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(24.dp))
    }
}

/** Round back button at the top of inner pages (a Kept circle button). */
@Composable
fun DownitBackButton(onClick: () -> Unit) {
    DownitCircleButton(
        icon = DownitIcons.ArrowBack,
        contentDescription = stringResource(R.string.back),
        size = 48.dp,
        onClick = onClick,
    )
}

/**
 * Kept page header: a large Bold title on the start side, round action
 * buttons on the end side, optional back button before the title.
 */
@Composable
fun DownitTitleBar(
    title: String,
    modifier: Modifier = Modifier,
    onNavigateBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier = modifier.fillMaxWidth().heightIn(min = 56.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (onNavigateBack != null) DownitBackButton(onNavigateBack)
        Text(
            text = title,
            style =
                MaterialTheme.typography.headlineSmall.copy(
                    fontSize = if (onNavigateBack != null) 26.sp else 34.sp,
                    lineHeight = if (onNavigateBack != null) 34.sp else 42.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.5).sp,
                ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            // Follow the page direction, not the word: "Downit" sits on the right in Arabic.
            textAlign = pageStartAlign(),
            modifier = Modifier.weight(1f),
        )
        actions()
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
    actions: @Composable RowScope.() -> Unit = {},
    content: LazyListScope.() -> Unit,
) {
    LazyColumn(
        modifier =
            modifier.fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .windowInsetsPadding(WindowInsets.statusBars),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item { DownitTitleBar(title = title, onNavigateBack = onNavigateBack, actions = actions) }
        content()
    }
}

/** Kept section header: labelMedium in `sub`, 4dp from the start and 10dp from the top. */
@Composable
fun DownitSectionHeader(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.padding(start = 4.dp, top = 10.dp),
    )
}

/** A titled group: a Kept section header over one 20dp card. */
@Composable
fun DownitSection(title: String?, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (title != null) DownitSectionHeader(title)
        Column(Modifier.fillMaxWidth().downitCard().padding(6.dp), content = content)
    }
}

@Composable
fun DownitRowDivider() {
    // Kept 0.7.9: rows inside a card sit on spacing, not on divider lines.
    Spacer(Modifier.size(2.dp))
}

/** One row inside a section: optional icon tile, title, description, trailing content. */
@Composable
fun DownitRow(
    title: String,
    description: String? = null,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    danger: Boolean = false,
    badge: String? = null,
    onClick: (() -> Unit)? = null,
    leading: (@Composable () -> Unit)? = null,
    interactionSource: androidx.compose.foundation.interaction.MutableInteractionSource? = null,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier =
            Modifier.fillMaxWidth()
                .heightIn(min = 58.dp)
                .clip(DownitShapes.row)
                .then(if (onClick != null) (if (interactionSource != null) Modifier.clickable(interactionSource = interactionSource, indication = androidx.compose.material3.ripple(), enabled = enabled) { onClick() } else Modifier.clickable(enabled = enabled) { onClick() }) else Modifier)
                .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (leading != null) leading() else if (icon != null) DownitIconTile(icon, enabled = enabled, danger = danger)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (!enabled) MaterialTheme.colorScheme.onSurfaceVariant
                            else if (danger) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (badge != null) DownitPill(badge, accent = true)
            }
            if (!description.isNullOrEmpty())
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    // A path or an address stays under its title in Arabic too.
                    textAlign = pageStartAlign(),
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
            Modifier.clip(CircleShape)
                .background(
                    if (accent) DownitColors.Primary.copy(alpha = if (isDownitDark) 0.16f else 0.10f)
                    else rowTint
                )
                .padding(horizontal = 9.dp, vertical = 4.dp),
    )
}

/**
 * Kept pill button: 52dp tall, 16dp corners, card fill with a 1dp `line`
 * border, 18dp side padding, a 20dp accent icon 8dp from 15sp SemiBold text.
 * Shrinks to 0.97 while pressed. [filled] gives the accent primary variant.
 */
@Composable
fun DownitPillButton(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    filled: Boolean = false,
    danger: Boolean = false,
    enabled: Boolean = true,
    height: Dp = 52.dp,
    onClick: () -> Unit,
) {
    val source = androidx.compose.runtime.remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) com.mo3gza.downit.ui.theme.KeptMotion.PillPress else 1f, motionSpring(0.7f, 400f), label = "pillPress")
    val accent = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    val content = if (filled) MaterialTheme.colorScheme.onPrimary else if (danger) accent else MaterialTheme.colorScheme.onSurface
    Row(
        modifier =
            modifier
                .heightIn(min = height)
                .scale(scale)
                .graphicsLayer { alpha = if (enabled) 1f else 0.45f }
                .clip(DownitShapes.pill)
                .background(if (filled) accent else MaterialTheme.colorScheme.surfaceContainer)
                .then(if (filled) Modifier else Modifier.border(1.dp, hairline, DownitShapes.pill))
                .clickable(interactionSource = source, indication = androidx.compose.material3.ripple(), enabled = enabled, role = Role.Button) { onClick() }
                .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
    ) {
        if (icon != null)
            Icon(icon, null, tint = if (filled) content else accent, modifier = Modifier.size(20.dp))
        Text(
            text = text,
            color = content,
            style = MaterialTheme.typography.action,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Compact pill button, e.g. "Retry" or "Update engine" inside a card. */
@Composable
fun DownitOutlinedButton(text: String, icon: ImageVector? = null, onClick: () -> Unit) {
    DownitPillButton(text = text, icon = icon, height = 42.dp, onClick = onClick)
}

/** A single-choice row inside a section: title, optional description, an accent check when picked. */
@Composable
fun DownitChoiceRow(
    title: String,
    selected: Boolean,
    description: String? = null,
    icon: ImageVector? = null,
    onClick: () -> Unit,
) {
    DownitRow(title = title, description = description, icon = icon, onClick = onClick) {
        androidx.compose.animation.AnimatedVisibility(
            visible = selected,
            enter = androidx.compose.animation.scaleIn(motionSpring(0.6f, 500f)) + androidx.compose.animation.fadeIn(),
            exit = androidx.compose.animation.fadeOut(),
        ) {
            Icon(
                imageVector = DownitIcons.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

/** Absolute alignment to the page's start edge, whatever script the text is in. */
@Composable
fun pageStartAlign(): androidx.compose.ui.text.style.TextAlign =
    if (androidx.compose.ui.platform.LocalLayoutDirection.current == androidx.compose.ui.unit.LayoutDirection.Rtl)
        androidx.compose.ui.text.style.TextAlign.Right
    else androidx.compose.ui.text.style.TextAlign.Left

/** Absolute alignment to the page's end edge, whatever script the text is in. */
@Composable
fun pageEndAlign(): androidx.compose.ui.text.style.TextAlign =
    if (androidx.compose.ui.platform.LocalLayoutDirection.current == androidx.compose.ui.unit.LayoutDirection.Rtl)
        androidx.compose.ui.text.style.TextAlign.Left
    else androidx.compose.ui.text.style.TextAlign.Right
