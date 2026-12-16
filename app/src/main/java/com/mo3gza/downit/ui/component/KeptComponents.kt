package com.mo3gza.downit.ui.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.mo3gza.downit.R
import com.mo3gza.downit.ui.icon.DownitIcons
import com.mo3gza.downit.ui.theme.DownitShapes
import com.mo3gza.downit.ui.theme.KeptMotion
import com.mo3gza.downit.ui.theme.hairline
import com.mo3gza.downit.ui.theme.isDownitDark

// Kept 0.7.9 components (docs/KEPT-DESIGN.md §6). Every screen in Downit is
// built from these and from DownitPrimitives.kt; no stock Material chrome.

/**
 * Kept KCard: `card` fill, 1dp `line` border, 20dp corners, 16dp padding.
 * Selected: `accentSoft` fill and a 1.5dp accent border (180ms tween).
 * Shrinks to 0.98 while pressed when it is clickable.
 */
@Composable
fun KeptCard(
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    padding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        if (pressed && (onClick != null || onLongClick != null)) KeptMotion.CardPress else 1f,
        motionSpring(0.7f, 400f),
        label = "cardPress",
    )
    val accent = MaterialTheme.colorScheme.primary
    val fill by animateColorAsState(
        if (selected) accent.copy(alpha = if (isDownitDark) 0.20f else 0.10f) else MaterialTheme.colorScheme.surfaceContainer,
        motionTween(KeptMotion.Select),
        label = "cardFill",
    )
    val border by animateColorAsState(if (selected) accent else hairline, motionTween(KeptMotion.Select), label = "cardBorder")
    val borderWidth by animateDpAsState(if (selected) 1.5.dp else 1.dp, motionTween(KeptMotion.Select), label = "cardBorderW")
    Column(
        modifier =
            modifier
                .scale(scale)
                .clip(DownitShapes.card)
                .background(fill)
                .border(borderWidth, border, DownitShapes.card)
                .then(
                    if (onClick != null || onLongClick != null)
                        Modifier.combinedClickableCompat(source, onClick ?: {}, onLongClick)
                    else Modifier
                )
                .padding(padding),
        content = content,
    )
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
private fun Modifier.combinedClickableCompat(
    source: MutableInteractionSource,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)?,
): Modifier =
    this.then(
        Modifier.combinedClickable(
            interactionSource = source,
            indication = null,
            onClick = onClick,
            onLongClick = onLongClick,
        )
    )

/**
 * Kept segmented control (Notes | Categories): a white capsule with a 1dp
 * `line` border; the selected segment is an accent capsule that slides.
 */
@Composable
fun KeptSegmented(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tick = rememberDownitTick()
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    BoxWithConstraints(
        modifier =
            modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(DownitShapes.capsule)
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .border(1.dp, hairline, DownitShapes.capsule)
                .padding(4.dp)
    ) {
        val segment = maxWidth / options.size.coerceAtLeast(1)
        val offset by animateDpAsState(segment * selectedIndex, motionSpring(0.85f, 380f), label = "segment")
        Box(
            Modifier.offset(x = if (rtl) -offset else offset)
                .width(segment)
                .fillMaxHeight()
                .clip(DownitShapes.capsule)
                .background(MaterialTheme.colorScheme.primary)
        )
        Row(Modifier.fillMaxWidth().fillMaxHeight()) {
            options.forEachIndexed { i, label ->
                val selected = i == selectedIndex
                val color by animateColorAsState(
                    if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                    motionTween(KeptMotion.Fast),
                    label = "segmentText",
                )
                Box(
                    modifier =
                        Modifier.weight(1f)
                            .fillMaxHeight()
                            .clip(DownitShapes.capsule)
                            .clickable(role = Role.Tab) {
                                if (!selected) {
                                    tick()
                                    onSelect(i)
                                }
                            },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        color = color,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/**
 * Kept search field: a white capsule with a 1dp `line` border (accent when
 * focused), a leading icon in `sub`, placeholder in `sub`, and a clear button.
 * Also used for the link field on Home, with its own [leading] and [trailing].
 */
@Composable
fun KeptSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector = DownitIcons.Search,
    imeAction: ImeAction = ImeAction.Search,
    onImeAction: () -> Unit = {},
    singleLine: Boolean = true,
    highlighted: Boolean = false,
    visualTransformation: androidx.compose.ui.text.input.VisualTransformation = androidx.compose.ui.text.input.VisualTransformation.None,
    trailing: (@Composable () -> Unit)? = null,
) {
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val borderColor by animateColorAsState(
        if (focused || highlighted) MaterialTheme.colorScheme.primary else hairline,
        motionTween(KeptMotion.Select),
        label = "searchBorder",
    )
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .heightIn(min = 58.dp)
                .clip(DownitShapes.capsule)
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .border(if (focused || highlighted) 1.5.dp else 1.dp, borderColor, DownitShapes.capsule)
                .padding(start = 20.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = leadingIcon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp),
        )
        Box(Modifier.weight(1f).padding(vertical = 14.dp)) {
            if (value.isEmpty())
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = singleLine,
                maxLines = if (singleLine) 1 else 3,
                interactionSource = source,
                textStyle =
                    MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                    ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                keyboardOptions = KeyboardOptions(imeAction = imeAction),
                keyboardActions = KeyboardActions(onAny = { onImeAction() }),
                visualTransformation = visualTransformation,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (trailing != null) trailing()
        else if (value.isNotEmpty())
            KeptSmallIconButton(
                icon = DownitIcons.Close,
                contentDescription = stringResource(R.string.clear),
                onClick = { onValueChange("") },
            )
        else Spacer(Modifier.width(4.dp))
    }
}

/** A 40dp round, borderless icon button used inside fields and rows. */
@Composable
fun KeptSmallIconButton(
    icon: ImageVector,
    contentDescription: String?,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    onClick: () -> Unit,
) {
    Box(
        modifier =
            Modifier.size(40.dp)
                .clip(CircleShape)
                .clickable(role = Role.Button) { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription, tint = tint, modifier = Modifier.size(22.dp))
    }
}

/** Chip styles seen in Kept: selected = accent fill; normal = card + line; teal = secondary container. */
enum class KeptChipStyle { Normal, Selected, Secondary }

/** Kept filter chip: 48dp capsule, optional leading icon, 15sp SemiBold label. */
@Composable
fun KeptChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    style: KeptChipStyle = KeptChipStyle.Normal,
) {
    val effective = if (selected) KeptChipStyle.Selected else style
    val colors = MaterialTheme.colorScheme
    val fill by animateColorAsState(
        when (effective) {
            KeptChipStyle.Selected -> colors.primary
            KeptChipStyle.Secondary -> colors.secondaryContainer
            KeptChipStyle.Normal -> colors.surfaceContainer
        },
        motionTween(KeptMotion.Select),
        label = "chipFill",
    )
    val content =
        when (effective) {
            KeptChipStyle.Selected -> colors.onPrimary
            KeptChipStyle.Secondary -> colors.secondary
            KeptChipStyle.Normal -> colors.onSurface
        }
    val iconTint =
        when (effective) {
            KeptChipStyle.Selected -> colors.onPrimary
            KeptChipStyle.Secondary -> colors.secondary
            KeptChipStyle.Normal -> colors.primary
        }
    val tick = rememberDownitTick()
    Row(
        modifier =
            modifier
                .heightIn(min = 46.dp)
                .clip(DownitShapes.capsule)
                .background(fill)
                .then(if (effective == KeptChipStyle.Normal) Modifier.border(1.dp, hairline, DownitShapes.capsule) else Modifier)
                .clickable(role = Role.Tab) {
                    tick()
                    onClick()
                }
                .padding(horizontal = if (icon != null) 18.dp else 22.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (icon != null) Icon(icon, null, tint = iconTint, modifier = Modifier.size(20.dp))
        Text(text, color = content, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold), maxLines = 1)
    }
}

/** A horizontally scrolling row of [KeptChip]s. */
@Composable
fun <T> KeptChipRow(
    items: List<T>,
    selected: T,
    label: @Composable (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    icon: (T) -> ImageVector? = { null },
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = contentPadding,
    ) {
        items(items) { item ->
            KeptChip(text = label(item), selected = item == selected, icon = icon(item), onClick = { onSelect(item) })
        }
    }
}

/**
 * Kept empty state: the icon in a 112dp accentSoft square (accent 1dp border,
 * 28dp corners), a Bold title, and a centred `sub` description.
 */
@Composable
fun KeptEmptyState(
    icon: ImageVector,
    title: String,
    description: String?,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    val accent = MaterialTheme.colorScheme.primary
    val tileShape = androidx.compose.foundation.shape.RoundedCornerShape(28.dp)
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier =
                Modifier.size(112.dp)
                    .clip(tileShape)
                    .background(accent.copy(alpha = if (isDownitDark) 0.20f else 0.10f))
                    .border(1.5.dp, accent.copy(alpha = 0.30f), tileShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, null, tint = accent, modifier = Modifier.size(34.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp, lineHeight = 30.sp, fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        if (!description.isNullOrEmpty())
            Text(
                text = description,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        if (action != null) {
            Spacer(Modifier.height(6.dp))
            action()
        }
    }
}

/** Kept extended FAB: accent capsule, 64dp tall, a 26dp icon and Bold text, with a soft accent shadow. */
@Composable
fun KeptFab(text: String, icon: ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) KeptMotion.PillPress else 1f, motionSpring(0.7f, 400f), label = "fabPress")
    val accent = MaterialTheme.colorScheme.primary
    Row(
        modifier =
            modifier
                .height(64.dp)
                .scale(scale)
                .shadow(10.dp, DownitShapes.capsule, ambientColor = accent.copy(alpha = 0.12f), spotColor = accent.copy(alpha = 0.30f))
                .clip(DownitShapes.capsule)
                .background(accent)
                .clickable(interactionSource = source, indication = ripple(), role = Role.Button) { onClick() }
                .padding(horizontal = 26.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(26.dp))
        Text(text, color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp, fontWeight = FontWeight.Bold))
    }
}

/**
 * Kept dialog: a 20dp card with a title, one explanatory line, and two
 * actions, "Cancel" and the action itself ([danger] paints it red).
 */
@Composable
fun KeptDialog(
    title: String,
    text: String?,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
    dismissText: String = stringResource(R.string.cancel),
    danger: Boolean = false,
    icon: ImageVector? = null,
    content: (@Composable ColumnScope.() -> Unit)? = null,
) {
    Dialog(onDismissRequest = onDismissRequest, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            modifier =
                Modifier.padding(horizontal = 24.dp)
                    .fillMaxWidth()
                    .clip(DownitShapes.card)
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .border(1.dp, hairline, DownitShapes.card)
                    .padding(start = 22.dp, end = 22.dp, top = 22.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (icon != null) DownitIconTile(icon, danger = danger)
            Text(title, style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold))
            if (!text.isNullOrEmpty())
                Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (content != null) content()
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                DownitPillButton(text = dismissText, modifier = Modifier.weight(1f), height = 48.dp, onClick = onDismissRequest)
                DownitPillButton(
                    text = confirmText,
                    modifier = Modifier.weight(1f),
                    filled = true,
                    danger = danger,
                    height = 48.dp,
                    onClick = onConfirm,
                )
            }
        }
    }
}

/**
 * Kept info rows (export preview card): label in `sub` on one side, value in
 * `text` SemiBold on the other, rows split by `line`. Long values wrap.
 */
@Composable
fun KeptInfoRow(label: String, value: String, modifier: Modifier = Modifier, showDivider: Boolean = true, onLongClick: (() -> Unit)? = null) {
    Column(modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.width(112.dp),
            )
            Text(
                value,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = pageEndAlign(),
                modifier = Modifier.weight(1f),
            )
        }
        if (showDivider) Box(Modifier.fillMaxWidth().height(1.dp).background(hairline))
    }
}

/** Thin accent progress track used by download rows: soft track, accent fill, optional part separators. */
@Composable
fun KeptProgressBar(
    progress: Float?,
    modifier: Modifier = Modifier,
    parts: Int = 0,
    paused: Boolean = false,
    height: Dp = 6.dp,
) {
    val accent = if (paused) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary
    val target = (progress ?: 0f).coerceIn(0f, 1f)
    val animated by animateFloatAsState(target, motionTween(KeptMotion.Slow), label = "progress")
    BoxWithConstraints(
        modifier
            .fillMaxWidth()
            .height(height)
            .clip(DownitShapes.capsule)
            .background(accent.copy(alpha = if (isDownitDark) 0.20f else 0.12f))
    ) {
        if (progress == null) {
            val t = androidx.compose.animation.core.rememberInfiniteTransition(label = "indet")
            val x by t.animateFloat(
                initialValue = -0.35f,
                targetValue = 1f,
                animationSpec = androidx.compose.animation.core.infiniteRepeatable(androidx.compose.animation.core.tween(1200)),
                label = "indetX",
            )
            Box(
                Modifier.offset(x = maxWidth * x)
                    .width(maxWidth * 0.35f)
                    .fillMaxHeight()
                    .clip(DownitShapes.capsule)
                    .background(accent)
            )
        } else {
            Box(Modifier.width(maxWidth * animated).fillMaxHeight().clip(DownitShapes.capsule).background(accent))
        }
        if (parts in 2..16) {
            val bg = MaterialTheme.colorScheme.surfaceContainer
            Row(Modifier.fillMaxWidth().fillMaxHeight()) {
                repeat(parts) { i ->
                    Spacer(Modifier.weight(1f))
                    if (i < parts - 1) Box(Modifier.width(2.dp).fillMaxHeight().background(bg))
                }
            }
        }
    }
}

/**
 * Kept action tile (export preview share panel): a white 20dp tile, an accent
 * icon over the label. [danger] tints the icon red.
 */
@Composable
fun KeptActionTile(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    danger: Boolean = false,
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) KeptMotion.PillPress else 1f, motionSpring(0.7f, 400f), label = "tilePress")
    val tint = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    Column(
        modifier =
            modifier
                .widthIn(min = 88.dp)
                .scale(scale)
                .clip(DownitShapes.card)
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .border(1.dp, hairline, DownitShapes.card)
                .clickable(interactionSource = source, indication = ripple(), role = Role.Button) { onClick() }
                .padding(horizontal = 8.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(24.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
