package com.masud.uniqueisland.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.text
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.masud.uniqueisland.core.tr
import com.masud.uniqueisland.R
import com.masud.uniqueisland.core.Lang
import com.masud.uniqueisland.core.trf
import com.masud.uniqueisland.data.NewFeature
import com.masud.uniqueisland.data.SettingsRepo
import com.masud.uniqueisland.core.IslandBus
import com.masud.uniqueisland.ui.glass.LocalGlassDark
import com.masud.uniqueisland.ui.glass.LocalLiquidGlass
import com.masud.uniqueisland.ui.glass.glassEdge
import com.masud.uniqueisland.ui.screens.rememberOnResume
import androidx.compose.foundation.Image
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow

internal val LocalCompactSettings = staticCompositionLocalOf { false }
internal val LocalBottomBarHeight = compositionLocalOf { 0.dp }

/** Opens another screen from anywhere in the tree (the header's status pill uses it). */
internal val LocalOpenScreen = staticCompositionLocalOf<(Screen) -> Unit> { {} }

private val LocalSettingsGroup = staticCompositionLocalOf { false }
private val SettingsGroupShape = RoundedCornerShape(20.dp)

/**
 * Aether Island's card: a translucent panel with a lit glass rim on the liquid glass theme, a flat surface with a
 * hairline border otherwise.
 */
@Composable
fun Modifier.aetherCard(shape: Shape = SettingsGroupShape, fill: Color = Ui.Card): Modifier {
    val glass = LocalLiquidGlass.current
    val dark = LocalGlassDark.current
    val base = clip(shape).background(fill)
    return if (glass) base.glassEdge(shape, glass = true, dark = dark) else base.border(1.dp, Ui.CardBorder, shape)
}

/** The press-and-spring scale of Aether's navigation cards, kept on a normal clickable so TalkBack still works. */
@Composable
internal fun Modifier.bouncePress(interaction: MutableInteractionSource): Modifier {
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        if (pressed) 0.96f else 1f,
        spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "bounce",
    )
    return graphicsLayer { scaleX = scale; scaleY = scale }
}

@Composable
private fun Modifier.settingsSurface() = aetherCard(SettingsGroupShape)

@Composable
internal fun IslandSwitch(checked: Boolean, enabled: Boolean = true) {
    Box(Modifier.size(width = 42.dp, height = 26.dp), contentAlignment = Alignment.Center) {
        Switch(
            checked = checked,
            onCheckedChange = null,
            enabled = enabled,
            modifier = Modifier.requiredSize(width = 52.dp, height = 32.dp).scale(0.8f),
            colors = if (LocalLiquidGlass.current) SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Ui.Primary,
                checkedBorderColor = Color.Transparent,
                uncheckedThumbColor = Color.White.copy(alpha = 0.96f),
                uncheckedTrackColor = Ui.InactiveTrack,
                uncheckedBorderColor = Ui.Outline,
            ) else SwitchDefaults.colors(
                checkedThumbColor = Ui.OnPrimary,
                checkedTrackColor = Ui.Primary,
                checkedBorderColor = Ui.Primary,
                uncheckedThumbColor = Ui.Sub,
                uncheckedTrackColor = Ui.InactiveTrack,
                uncheckedBorderColor = Ui.Outline,
            ),
        )
    }
}

@Composable
private fun PageTitle(title: String, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier) {
        val style = MaterialTheme.typography.headlineSmall.copy(
            fontSize = 28.sp,
            lineHeight = 32.sp,
            fontWeight = FontWeight.ExtraBold,
            lineBreak = LineBreak.Heading,
            localeList = LocaleList(Lang.code),
        )
        val measurer = rememberTextMeasurer()
        val needsHyphenation = title.split(' ').any {
            measurer.measure(it, style, maxLines = 1).size.width > constraints.maxWidth
        }
        Text(title, color = Ui.Text, style = style.copy(hyphens = if (needsHyphenation) Hyphens.Auto else Hyphens.None),
            modifier = Modifier.semantics { heading() })
    }
}

/** A local sample can stay visible while the controls beneath it scroll. */
@Composable
fun Page(
    title: String,
    onBack: (() -> Unit)? = null,
    subtitle: String? = null,
    action: (@Composable () -> Unit)? = null,
    preview: (@Composable () -> Unit)? = null,
    bottomSpace: Dp = if (onBack == null) maxOf(130.dp, LocalBottomBarHeight.current + 16.dp) else 16.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val compact = onBack != null
    val scroll = rememberScrollState()
    CompositionLocalProvider(LocalCompactSettings provides compact) {
        BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))) {
            val pinned = preview != null &&
                maxWidth >= 320.dp && maxHeight >= 520.dp && LocalDensity.current.fontScale <= 1.5f
            Column(
                Modifier.fillMaxSize()
                    .then(if (pinned) Modifier else Modifier.verticalScroll(scroll))
                    .padding(horizontal = 16.dp),
            ) {
                Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
                Spacer(Modifier.height(12.dp))
                if (onBack != null) {
                    // Aether's detail header: a round glass back button and the page title beside it.
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconAction(Icons.AutoMirrored.Rounded.ArrowBack, tr("Назад", "Back"), onBack)
                        Spacer(Modifier.width(8.dp))
                        Text(title, color = Ui.Text, style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f).semantics { heading() })
                        action?.invoke()
                    }
                } else {
                    // Aether's studio header on every tab: app icon, name, the tab as subtitle and the status pill.
                    StudioTopHeader(title, action)
                }
                if (subtitle != null) {
                    Text(subtitle, color = Ui.Sub, style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
                }
                Spacer(Modifier.height(16.dp))
                if (preview != null) {
                    preview()
                    Spacer(Modifier.height(8.dp))
                }
                Column(
                    if (pinned) Modifier.weight(1f).verticalScroll(scroll) else Modifier,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    content()
                    Spacer(Modifier.height(bottomSpace))
                    Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
                }
            }
        }
    }
}

/** The app icon as a bitmap, for the header (the launcher icon is adaptive, so it is drawn once into a bitmap). */
@Composable
private fun rememberAppIcon(): androidx.compose.ui.graphics.ImageBitmap? {
    val context = LocalContext.current
    return remember(context) {
        runCatching {
            val drawable = context.packageManager.getApplicationIcon(context.packageName)
            val w = drawable.intrinsicWidth.takeIf { it > 0 } ?: 144
            val h = drawable.intrinsicHeight.takeIf { it > 0 } ?: 144
            val bitmap = android.graphics.Bitmap.createBitmap(w, h, android.graphics.Bitmap.Config.ARGB_8888)
            val canvas = android.graphics.Canvas(bitmap)
            drawable.setBounds(0, 0, w, h)
            drawable.draw(canvas)
            bitmap.asImageBitmap()
        }.getOrNull()
    }
}

/** Aether Island's studio header, with Unique Island's tab name as the subtitle. */
@Composable
private fun StudioTopHeader(tabTitle: String, action: (@Composable () -> Unit)?) {
    val appName = stringResource(R.string.app_name)
    val icon = rememberAppIcon()
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Image(icon, contentDescription = null, modifier = Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)))
            } else {
                Box(Modifier.size(42.dp).background(Ui.Primary, RoundedCornerShape(12.dp)))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(appName, color = Ui.Text, style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(tr("Студия острова", "Island studio"), color = Ui.Sub, style = MaterialTheme.typography.labelSmall,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.width(8.dp))
            StatusPill()
            if (action != null) {
                Spacer(Modifier.width(4.dp))
                action()
            }
        }
        if (tabTitle != appName) {
            Spacer(Modifier.height(10.dp))
            PageTitle(tabTitle)
        }
    }
}

/** «Active / Ready / Setup needed» — Aether's health pill; a tap opens the permissions screen. */
@Composable
private fun StatusPill() {
    val context = LocalContext.current
    val open = LocalOpenScreen.current
    val s by SettingsRepo.state.collectAsState()
    val running by IslandBus.serviceRunning.collectAsState()
    val (canEnable, _) = rememberOnResume { Perms.accessibility(context) }
    val color = when {
        !canEnable -> Color(0xFFE88C25)
        s.enabled && running -> Color(0xFF0F9F6E)
        else -> Ui.Sub.copy(alpha = 0.85f)
    }
    val text = when {
        !canEnable -> tr("Нужна настройка", "Setup needed")
        s.enabled && running -> tr("Активен", "Active")
        else -> tr("Готов", "Ready")
    }
    val shape = RoundedCornerShape(20.dp)
    Row(
        Modifier.clip(shape).background(color.copy(alpha = 0.12f)).border(1.dp, color.copy(alpha = 0.3f), shape)
            .clickable(role = Role.Button) { open(Screen.PERMISSIONS) }
            .heightIn(min = 32.dp)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(8.dp).background(color, CircleShape))
        Spacer(Modifier.width(6.dp))
        Text(text, color = color, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

@Composable
fun PillAction(text: String, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(CircleShape)
            .background(Ui.Primary.copy(alpha = 0.14f))
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp),
    ) {
        Text(text, color = Ui.Primary, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun SectionHeader(text: String, topSpace: Dp = 16.dp, trailing: (@Composable () -> Unit)? = null) {
    // Aether's settings category label: small, bold, upper-case and spaced out.
    Row(Modifier.fillMaxWidth().padding(top = topSpace, start = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(text.uppercase(Lang.locale), color = Ui.Sub, style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp,
            modifier = Modifier.weight(1f).semantics { heading() })
        trailing?.invoke()
    }
}

/** Short, related choices: Aether's segmented selector (a glass track with the chosen option raised). */
@Composable
internal fun <T> SettingsTabs(values: List<T>, selected: T, title: (T) -> String, onSelect: (T) -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(14.dp)).background(Ui.IconBg).padding(4.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        values.forEach { value ->
            val active = value == selected
            Box(Modifier.weight(1f).fillMaxHeight().heightIn(min = 44.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (active) Ui.Dialog else Color.Transparent)
                .selectable(active, role = Role.Tab, onClick = { onSelect(value) })
                .padding(horizontal = 5.dp, vertical = 7.dp), contentAlignment = Alignment.Center) {
                Text(title(value), color = if (active) Ui.Text else Ui.Sub, textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelLarge, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium)
            }
        }
    }
}

@Composable
fun ToggleCard(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    checked: Boolean,
    enabled: Boolean = true,
    color: Color? = null,
    onChange: (Boolean) -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().settingsSurface()
            .alpha(if (enabled) 1f else 0.55f)
            .toggleable(checked, enabled = enabled, role = Role.Switch, onValueChange = onChange)
            .heightIn(min = 56.dp)
            .padding(horizontal = 15.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ItemIcon(icon, color, size = 40.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Ui.Text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            if (subtitle != null) Text(subtitle, color = Ui.Sub, style = MaterialTheme.typography.bodyMedium)
        }
        Spacer(Modifier.width(10.dp))
        IslandSwitch(checked, enabled)
    }
}

enum class Pos { Single, First, Middle, Last }

fun posOf(index: Int, count: Int): Pos = when {
    count == 1 -> Pos.Single
    index == 0 -> Pos.First
    index == count - 1 -> Pos.Last
    else -> Pos.Middle
}

@Composable
private fun Modifier.settingsRow(pos: Pos, inGroup: Boolean, inset: Dp = 63.dp): Modifier {
    if (!inGroup) return settingsSurface()
    if (pos == Pos.Single || pos == Pos.Last) return this
    val dividerColor = Ui.Divider
    return drawBehind {
        val divider = 1.dp.toPx()
        val endInset = 15.dp.toPx().coerceAtMost(size.width)
        val startInset = inset.toPx().coerceAtMost(size.width - endInset)
        val y = size.height - divider / 2
        val from = if (layoutDirection == LayoutDirection.Ltr) startInset else endInset
        val to = if (layoutDirection == LayoutDirection.Ltr) size.width - endInset else size.width - startInset
        drawLine(dividerColor, Offset(from, y), Offset(to, y), divider)
    }
}

@Composable
fun Group(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().settingsSurface()) {
        val scope = this
        CompositionLocalProvider(LocalSettingsGroup provides true) { scope.content() }
    }
}

/**
 * Aether's icon tile: a solid tile in the category colour with a white glyph, or, without a colour, the accent at
 * 12% behind an accent glyph.
 */
/** Rows laid out as one group inside a frame the caller draws (no card of its own). */
@Composable
internal fun InlineGroup(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        val scope = this
        CompositionLocalProvider(LocalSettingsGroup provides true) { scope.content() }
    }
}

@Composable
fun ItemIcon(icon: ImageVector, color: Color?, size: Dp = 36.dp) {
    val bg = color ?: Ui.Primary.copy(alpha = 0.12f)
    val tint = if (color != null) Color.White else Ui.Primary
    Box(
        Modifier.size(size).background(bg, RoundedCornerShape(if (size >= 40.dp) 12.dp else 10.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(if (size <= 36.dp) 19.dp else size * 0.5f))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GroupItem(
    pos: Pos,
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    color: Color? = null,
    badge: String? = null,
    newFeatures: Set<NewFeature> = emptySet(),
    onClick: (() -> Unit)? = null,
    checked: Boolean? = null,
    newFeatureLabel: String? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val enabled = LocalDisclosureActionsEnabled.current
    val action = when {
        onClick == null -> Modifier
        checked != null -> Modifier.toggleable(checked, enabled = enabled, role = Role.Switch, onValueChange = { onClick() })
        else -> Modifier.clickable(enabled = enabled, onClick = onClick)
    }
    Row(
        Modifier
            .fillMaxWidth()
            .settingsRow(pos, LocalSettingsGroup.current)
            .then(action)
            .heightIn(min = 56.dp)
            .padding(horizontal = 15.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box {
            ItemIcon(icon, color)
            if (newFeatureLabel == null) {
                NewFeatureDot(newFeatures, Modifier.align(Alignment.TopEnd), announceAsText = true)
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            // Метка переносится на следующую строку целиком, а название не разрывается
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(title, color = Ui.Text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.align(Alignment.CenterVertically))
                if (badge != null) Badge(badge, Modifier.align(Alignment.CenterVertically))
                if (newFeatureLabel != null) {
                    NewFeatureDot(newFeatures, Modifier.align(Alignment.CenterVertically), label = newFeatureLabel)
                }
            }
            if (subtitle != null) Text(subtitle, color = Ui.Sub, style = MaterialTheme.typography.bodyMedium)
        }
        if (trailing != null) {
            Spacer(Modifier.width(10.dp))
            trailing()
        }
    }
}

/** Строка списка со своим значком слева (например, значком приложения) вместо векторного. */
@Composable
fun GroupRow(
    pos: Pos,
    title: String,
    subtitle: String?,
    onClick: () -> Unit,
    leading: @Composable () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .settingsRow(pos, LocalSettingsGroup.current)
            .clickable(onClick = onClick)
            .heightIn(min = 56.dp)
            .padding(horizontal = 15.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading()
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Ui.Text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            if (subtitle != null) Text(subtitle, color = Ui.Sub, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun GroupToggle(
    pos: Pos,
    icon: ImageVector,
    title: String,
    subtitle: String?,
    checked: Boolean,
    color: Color? = null,
    badge: String? = null,
    newFeature: NewFeature? = null,
    newFeatures: Set<NewFeature> = setOfNotNull(newFeature),
    newFeatureLabel: String? = null,
    onChange: (Boolean) -> Unit,
) {
    val change: (Boolean) -> Unit = {
        newFeature?.let(SettingsRepo.featureDiscovery::acknowledge)
        onChange(it)
    }
    GroupItem(pos, icon, title, subtitle, color = color, badge = badge, newFeatures = newFeatures,
        onClick = { change(!checked) }, checked = checked, newFeatureLabel = newFeatureLabel) {
        IslandSwitch(checked)
    }
}

@Composable
internal fun NewFeatureDot(
    features: Set<NewFeature>,
    modifier: Modifier = Modifier,
    color: Color = Tile.Orange,
    label: String? = null,
    announceAsText: Boolean = false,
) {
    if (features.isEmpty()) return
    val seen by SettingsRepo.featureDiscovery.seen.collectAsState()
    if (features.any { it.name !in seen }) {
        if (label != null) {
            Badge(label, modifier, color = Tile.Time)
        } else {
            val description = tr("Новое", "New")
            Box(modifier.size(7.dp).background(color, CircleShape).semantics {
                if (announceAsText) text = AnnotatedString(description)
                else contentDescription = description
            })
        }
    }
}

/** Маленькая метка рядом с названием, например «Экспериментальный». */
@Composable
fun Badge(text: String, modifier: Modifier = Modifier, color: Color = Tile.Orange) {
    Text(
        text,
        color = readableAccent(color),
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier.clip(CircleShape).background(color.copy(alpha = 0.16f)).padding(horizontal = 8.dp, vertical = 2.dp),
    )
}

@Composable
internal fun readableAccent(color: Color): Color =
    if (Ui.isLight) lerp(color, Ui.Text, 0.58f) else color

/** Круглая кнопка со значком в шапке страницы — в пару к кнопке «Назад», не отнимает место у заголовка. */
@Composable
fun IconAction(icon: ImageVector, description: String, onClick: () -> Unit) {
    // Aether's round header button: a 40 dp glass circle in a 48 dp touch target.
    Box(
        Modifier.size(48.dp).clip(CircleShape).clickable(onClick = onClick, role = Role.Button),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(40.dp).clip(CircleShape).background(Ui.IconBg), contentAlignment = Alignment.Center) {
            Icon(icon, description, tint = Ui.Text, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
private fun SliderValue(label: String, reserveLabel: String? = null, modifier: Modifier = Modifier) {
    val style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum")
    val minWidth = if (reserveLabel == null) 0.dp else {
        val measurer = rememberTextMeasurer()
        with(LocalDensity.current) { measurer.measure(reserveLabel, style, maxLines = 1).size.width.toDp() }
    }
    Box(modifier.background(Ui.PrimaryContainer.copy(alpha = 0.5f), RoundedCornerShape(8.dp)).padding(horizontal = 9.dp, vertical = 4.dp),
        contentAlignment = Alignment.CenterEnd) {
        Text(label, color = Ui.Primary, style = style, fontWeight = FontWeight.Bold, textAlign = TextAlign.End, modifier = Modifier.widthIn(min = minWidth))
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GroupSlider(
    pos: Pos,
    icon: ImageVector?,
    title: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    label: String,
    steps: Int = 0,
    color: Color? = null,
    reserveLabel: String? = null,
    accessibilitySteps: Int = steps,
    onAccessibleChange: ((Float) -> Boolean)? = null,
    onChange: (Float) -> Unit,
) {
    val enabled = LocalDisclosureActionsEnabled.current
    Column(
        Modifier.fillMaxWidth()
            .settingsRow(pos, LocalSettingsGroup.current, if (icon == null) 16.dp else 63.dp)
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp),
    ) {
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Row(Modifier.align(Alignment.CenterVertically).padding(end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                if (icon != null) {
                    ItemIcon(icon, color)
                    Spacer(Modifier.width(12.dp))
                }
                Text(title, color = Ui.Text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }
            SliderValue(label, reserveLabel, Modifier.align(Alignment.CenterVertically))
        }
        val colors = SliderDefaults.colors(
            thumbColor = Ui.Primary,
            activeTrackColor = Ui.Primary,
            inactiveTrackColor = Ui.IconBg,
        )
        Slider(
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).semantics {
                contentDescription = title
                stateDescription = label
                if (accessibilitySteps != steps) {
                    progressBarRangeInfo = ProgressBarRangeInfo(value.coerceIn(range.start, range.endInclusive), range, accessibilitySteps)
                }
                if (enabled && onAccessibleChange != null) {
                    setProgress { target -> onAccessibleChange(target.coerceIn(range.start, range.endInclusive)) }
                }
            },
            value = value,
            enabled = enabled,
            onValueChange = onChange,
            valueRange = range,
            steps = steps,
            colors = colors,
        )
    }
}

/** Строка с ползунком и кнопками ±1 по краям — для точной подгонки размеров. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GroupStepSlider(
    pos: Pos,
    icon: ImageVector,
    title: String,
    value: Int,
    range: IntRange,
    action: Pair<String, () -> Unit>? = null,
    color: Color? = null,
    newFeature: NewFeature? = null,
    onChange: (Int) -> Unit,
) {
    val valueLabel = formatDp(value / 10f) + " dp"
    val view = androidx.compose.ui.platform.LocalView.current
    fun tick() = view.performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK)
    fun acknowledge() {
        newFeature?.let(SettingsRepo.featureDiscovery::acknowledge)
    }
    fun change(value: Int) {
        acknowledge()
        onChange(value)
    }
    Column(
        Modifier
            .fillMaxWidth()
            .settingsRow(pos, LocalSettingsGroup.current)
            .padding(start = 15.dp, end = 15.dp, top = 12.dp, bottom = 4.dp),
    ) {
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Row(Modifier.align(Alignment.CenterVertically), verticalAlignment = Alignment.CenterVertically) {
                ItemIcon(icon, color)
                Spacer(Modifier.width(12.dp))
                Text(title, color = Ui.Text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }
            NewFeatureDot(setOfNotNull(newFeature), Modifier.align(Alignment.CenterVertically), announceAsText = true)
            if (action != null) {
                Box(Modifier.align(Alignment.CenterVertically).heightIn(min = 48.dp)
                    .clickable(role = Role.Button) { tick(); acknowledge(); action.second() }
                    .padding(horizontal = 8.dp), contentAlignment = Alignment.Center) {
                    Text(action.first, color = Ui.Primary, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                }
            }
            SliderValue(valueLabel, modifier = Modifier.align(Alignment.CenterVertically))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            StepButton(Icons.Rounded.Remove, trf("{0}: уменьшить", "{0}: decrease", title)) {
                tick()
                change((value - 1).coerceAtLeast(range.first))
            }
            Slider(
                value = value.toFloat().coerceIn(range.first.toFloat(), range.last.toFloat()),
                onValueChange = { v ->
                    val next = Math.round(v)
                    if (next != value) change(next)
                },
                valueRange = range.first.toFloat()..range.last.toFloat(),
                colors = SliderDefaults.colors(
                    thumbColor = Ui.Primary,
                    activeTrackColor = Ui.Primary,
                    inactiveTrackColor = Ui.IconBg,
                ),
                modifier = Modifier.weight(1f).padding(horizontal = 8.dp).semantics {
                    contentDescription = title
                    stateDescription = valueLabel
                },
            )
            StepButton(Icons.Rounded.Add, trf("{0}: увеличить", "{0}: increase", title)) {
                tick()
                change((value + 1).coerceAtMost(range.last))
            }
        }
    }
}

@Composable
private fun StepButton(icon: ImageVector, label: String, onClick: () -> Unit) {
    // Aether's small round ± button, inside a full 48 dp touch target.
    Box(
        Modifier.size(48.dp).clip(CircleShape).clickable(onClick = onClick, role = Role.Button),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(30.dp).background(Ui.IconBg, CircleShape), contentAlignment = Alignment.Center) {
            Icon(icon, label, tint = Ui.Sub, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
fun <T> ChoiceDialog(
    title: String,
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onPick: (T) -> Unit,
    optionFeature: (T) -> NewFeature? = { null },
    optionBadge: (T) -> String? = { null },
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Ui.Dialog,
        titleContentColor = Ui.Text,
        shape = RoundedCornerShape(26.dp),
        title = { Text(title) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()).selectableGroup()) {
                options.forEach { o ->
                    val feature = optionFeature(o)
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .selectable(o == selected, role = Role.RadioButton, onClick = {
                                feature?.let(SettingsRepo.featureDiscovery::acknowledge)
                                onPick(o)
                                onDismiss()
                            })
                            .heightIn(min = 48.dp)
                            .padding(vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = o == selected,
                            onClick = null,
                            colors = RadioButtonDefaults.colors(selectedColor = Ui.Primary, unselectedColor = Ui.Outline),
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(label(o), color = if (o == selected) Ui.Primary else Ui.Text, style = MaterialTheme.typography.titleMedium)
                            optionBadge(o)?.let { Badge(it) }
                        }
                        NewFeatureDot(setOfNotNull(feature), Modifier.padding(horizontal = 8.dp))
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(tr("Закрыть", "Close"), color = Ui.Primary) } },
    )
}

internal fun formatDp(value: Float): String = java.text.NumberFormat.getNumberInstance(com.masud.uniqueisland.core.Lang.locale).apply {
    maximumFractionDigits = 1
}.format(value)
