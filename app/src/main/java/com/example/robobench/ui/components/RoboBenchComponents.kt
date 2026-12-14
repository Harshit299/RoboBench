package com.example.robobench.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.InstrumentDarkBg
import com.example.ui.theme.InstrumentGridLine
import com.example.ui.theme.InstrumentPillBg
import com.example.ui.theme.LightCrimson
import com.example.ui.theme.LightCrimsonContainer
import com.example.ui.theme.MonoMetricStyle
import com.example.ui.theme.StudioIndigo
import com.example.ui.theme.StudioIndigoContainer
import com.example.ui.theme.StudioInk

/**
 * Clean Precision Studio Top Bar with Back Arrow on non-Home screens, crisp monogram on Home,
 * and subtle Light/Dark toggle.
 */
@Composable
fun RoboBenchTopBar(
    title: String,
    breadcrumb: String,
    isDarkTheme: Boolean,
    showBackButton: Boolean = true,
    onBackClick: () -> Unit,
    onThemeToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (showBackButton) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        shadowElevation = 1.dp
                    ) {
                        IconButton(
                            onClick = onBackClick,
                            modifier = Modifier
                                .size(38.dp)
                                .minimumInteractiveComponentSize()
                                .testTag("global_back_button")
                                .semantics { contentDescription = "Go back" }
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Go back",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                } else {
                    StudioBadgeTile(
                        monogram = "RB",
                        bgColor = if (isDarkTheme) StudioIndigo.copy(alpha = 0.24f) else StudioIndigoContainer,
                        fgColor = StudioIndigo,
                        size = 38.dp
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = breadcrumb,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shadowElevation = 1.dp
                ) {
                    IconButton(
                        onClick = onThemeToggle,
                        modifier = Modifier
                            .size(38.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("theme_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                            contentDescription = if (isDarkTheme) "Switch to Light Mode" else "Switch to Dark Mode",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant)
            )
        }
    }
}

/**
 * Pastel rounded-square symbol/monogram badge matching the studio reference UI (Ω, CS, 01, AR, L, W, S).
 */
@Composable
fun StudioBadgeTile(
    monogram: String,
    bgColor: Color,
    fgColor: Color,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(13.dp))
            .background(bgColor),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = monogram,
            style = MonoMetricStyle.copy(
                fontSize = if (monogram.length <= 2) 15.sp else 12.sp,
                fontWeight = FontWeight.Bold
            ),
            color = fgColor,
            maxLines = 1,
            softWrap = false
        )
    }
}

/**
 * Soft rose rounded-square delete button matching the Project Workspace card design.
 */
@Composable
fun StudioDeleteTileButton(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(13.dp),
        color = LightCrimsonContainer,
        modifier = modifier
            .size(42.dp)
            .minimumInteractiveComponentSize()
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Outlined.DeleteOutline,
                contentDescription = contentDescription,
                tint = LightCrimson,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/**
 * Clean pill filter chip: solid deep ink (#0F172A) when active in light mode, pure white with soft hairline when inactive.
 */
@Composable
fun StudioFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.surface,
        animationSpec = spring(),
        label = "pill_bg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onSurface,
        animationSpec = spring(),
        label = "pill_fg"
    )
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = bg,
        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = if (selected) 2.dp else 0.5.dp,
        modifier = modifier
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = fg,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
        )
    }
}

/**
 * Crisp full-pill search input bar matching the top search bar in the studio reference UI.
 */
@Composable
fun StudioSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (query.isNotEmpty()) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Clear search",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(18.dp)
                        .clickable { onQueryChange("") }
                )
            }
        }
    }
}

/**
 * Full-pill vibrant Indigo CTA button matching "Save to Project" in the studio reference UI.
 */
@Composable
fun CrispPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    enabled: Boolean = true,
    icon: ImageVector? = null
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp, pressedElevation = 0.dp),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 13.dp),
        modifier = modifier
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(17.dp))
            Spacer(Modifier.width(7.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun CrispOutlinedPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    OutlinedButton(
        onClick = onClick,
        shape = CircleShape,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        modifier = modifier
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Crisp white elevated studio card with generous 22.dp corner radius and delicate hairline border.
 */
@Composable
fun BenchPanelCard(
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.outline,
    content: @Composable ColumnScope.() -> Unit
) {
    val isDefaultAccent = accentColor == MaterialTheme.colorScheme.outline
    val borderColor = if (isDefaultAccent) {
        MaterialTheme.colorScheme.outlineVariant
    } else {
        accentColor.copy(alpha = 0.28f)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 3.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content
        )
    }
}

@Composable
fun HeroBannerCard(
    @DrawableRes imageRes: Int,
    eyebrow: String,
    title: String,
    subtitle: String,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    height: Dp = 186.dp,
    modifier: Modifier = Modifier,
    footer: (@Composable () -> Unit)? = null
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 4.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
        ) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            0.0f to Color(0xEC0B1120),
                            0.62f to Color(0xCC0B1120),
                            1.0f to Color(0x550B1120)
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0xB3151E32))
                        .border(1.dp, Color(0x33FFFFFF), CircleShape)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(accentColor)
                    )
                    Text(
                        text = eyebrow,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = Color(0xFFF1F5F9),
                        maxLines = 1,
                        softWrap = false
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFFF8FAFC),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFCBD5E1),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (footer != null) {
                        Spacer(Modifier.height(6.dp))
                        footer()
                    }
                }
            }
        }
    }
}

@Composable
fun ModernSectionHeader(
    title: String,
    subtitle: String? = null,
    accent: Color = MaterialTheme.colorScheme.primary,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (actionLabel != null && onActionClick != null) {
            TextButton(
                onClick = onActionClick,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = accent,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@Composable
fun AccentIconTile(
    icon: ImageVector,
    contentDescription: String?,
    accent: Color,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(13.dp))
            .background(accent.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = accent,
            modifier = Modifier.size(size * 0.50f)
        )
    }
}

@Composable
fun SegmentedPillBar(
    items: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items.forEachIndexed { idx, label ->
                val selected = idx == selectedIndex
                val bg by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.onBackground else Color.Transparent,
                    animationSpec = spring(),
                    label = "seg_bg"
                )
                val fg by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = spring(),
                    label = "seg_fg"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .background(bg)
                        .clickable { onSelect(idx) }
                        .padding(vertical = 9.dp, horizontal = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = fg,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun CalloutInsightCard(
    label: String,
    body: String,
    accent: Color,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = accent.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.22f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            if (icon != null) {
                AccentIconTile(
                    icon = icon,
                    contentDescription = null,
                    accent = accent,
                    size = 36.dp
                )
            } else {
                Box(
                    modifier = Modifier
                        .width(3.5.dp)
                        .height(34.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
fun FidelityBadge(
    label: String,
    accent: Color = MaterialTheme.colorScheme.primary
) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(accent.copy(alpha = 0.12f))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = accent,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Soft cool-gray recessed metric tile matching Screenshot 3 (τ = RC / 282 ms, Peak current / 0.50 mA).
 */
@Composable
fun TelemetryMetricBox(
    label: String,
    value: String,
    accent: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MonoMetricStyle.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

data class PlotSeries(
    val label: String,
    val color: Color,
    val points: List<Pair<Double, Double>>
)

/**
 * High-contrast dark oscilloscope / signal plot card matching Screenshot 3:
 * Features subtle dark grid, axis ticks, glowing dual traces, draggable vertical time scrubber,
 * and dark translucent live readout pills along the bottom.
 */
@Composable
fun OscilloscopePlot(
    series: List<PlotSeries>,
    xLabel: String,
    yLabel: String,
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .height(232.dp),
    dualYAxis: Boolean = false,
    yAxisMin: Double? = null,
    yAxisMax: Double? = null,
    secondaryYAxisMax: Double? = null
) {
    var cursorFrac by remember { mutableFloatStateOf(0.42f) }

    val allPoints = remember(series) { series.flatMap { it.points } }
    val minX = remember(allPoints) { allPoints.minOfOrNull { it.first } ?: 0.0 }
    val maxX = remember(allPoints, minX) {
        (allPoints.maxOfOrNull { it.first } ?: 1.0).let { if (it <= minX) minX + 1.0 else it }
    }
    val cursorX = minX + (maxX - minX) * cursorFrac

    val sampledAtCursor = remember(series, cursorX) {
        series.map { s ->
            val nearest = s.points.minByOrNull { kotlin.math.abs(it.first - cursorX) }
            s to (nearest?.second ?: 0.0)
        }
    }

    val useDual = dualYAxis && series.size >= 2

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = InstrumentDarkBg,
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .pointerInput(Unit) {
                        detectTapGestures { pos ->
                            if (size.width > 0) cursorFrac = (pos.x / size.width.toFloat()).coerceIn(0.02f, 0.98f)
                        }
                    }
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures { change, _ ->
                            change.consume()
                            if (size.width > 0) {
                                cursorFrac = (change.position.x / size.width.toFloat()).coerceIn(0.02f, 0.98f)
                            }
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val leftPad = 48f
                    val rightPad = if (useDual) 52f else 12f
                    val topPad = 10f
                    val bottomPad = 20f
                    val plotW = (size.width - leftPad - rightPad).coerceAtLeast(10f)
                    val plotH = (size.height - topPad - bottomPad).coerceAtLeast(10f)

                    val cols = 5
                    val rows = 4
                    for (c in 0..cols) {
                        val x = leftPad + plotW * c / cols
                        drawLine(InstrumentGridLine, Offset(x, topPad), Offset(x, topPad + plotH), strokeWidth = 1f)
                    }
                    for (r in 0..rows) {
                        val y = topPad + plotH * r / rows
                        drawLine(InstrumentGridLine, Offset(leftPad, y), Offset(leftPad + plotW, y), strokeWidth = 1f)
                    }

                    if (allPoints.size < 2) return@Canvas

                    val primaryPoints = if (useDual) series[0].points else allPoints
                    val minYRaw = yAxisMin ?: (primaryPoints.minOfOrNull { it.second } ?: 0.0)
                    val maxYRaw = yAxisMax ?: (primaryPoints.maxOfOrNull { it.second } ?: 1.0)
                    val spanY = (maxYRaw - minYRaw).let { if (it < 1e-6) 1.0 else it }
                    val minY = if (yAxisMin != null) yAxisMin else (minYRaw - spanY * 0.05)
                    val maxY = if (yAxisMax != null) yAxisMax else (maxYRaw + spanY * 0.05)

                    val secMinY = 0.0
                    val secMaxY = if (useDual) {
                        val rawMax = secondaryYAxisMax ?: (series[1].points.maxOfOrNull { it.second } ?: 1.0)
                        rawMax.coerceAtLeast(0.05)
                    } else 1.0

                    val axisPaint = Paint().apply {
                        color = (series.firstOrNull()?.color ?: Color(0xFF7DD3FC)).toArgb()
                        textSize = 22f
                        isAntiAlias = true
                        typeface = Typeface.MONOSPACE
                    }
                    val secAxisPaint = Paint().apply {
                        color = (series.getOrNull(1)?.color ?: Color(0xFFF59E0B)).toArgb()
                        textSize = 22f
                        isAntiAlias = true
                        typeface = Typeface.MONOSPACE
                        textAlign = Paint.Align.RIGHT
                    }
                    val xAxisPaint = Paint().apply {
                        color = Color(0xFF94A3B8).toArgb()
                        textSize = 21f
                        isAntiAlias = true
                        typeface = Typeface.MONOSPACE
                        textAlign = Paint.Align.CENTER
                    }

                    // Left Y-axis ticks (dynamic!)
                    val yDecimals = if ((maxY - minY) < 2.0) "%.2f" else "%.1f"
                    for (r in 0..rows) {
                        val frac = 1f - r.toFloat() / rows
                        val yVal = minY + (maxY - minY) * frac
                        val py = topPad + plotH * r / rows + 7f
                        drawContext.canvas.nativeCanvas.drawText(
                            String.format(yDecimals, yVal),
                            2f,
                            py,
                            axisPaint
                        )
                    }

                    // Optional Right Y-axis ticks for secondary trace (e.g. Current mA)
                    if (useDual) {
                        val secFmt = if (secMaxY < 10.0) "%.2f" else "%.1f"
                        for (r in 0..rows) {
                            val frac = 1f - r.toFloat() / rows
                            val yVal = secMinY + (secMaxY - secMinY) * frac
                            val py = topPad + plotH * r / rows + 7f
                            drawContext.canvas.nativeCanvas.drawText(
                                String.format(secFmt, yVal),
                                size.width - 2f,
                                py,
                                secAxisPaint
                            )
                        }
                    }

                    // X-axis ticks
                    val xDecimals = if ((maxX - minX) >= 50.0) "%.0f" else "%.1f"
                    for (c in 0..cols) {
                        val xVal = minX + (maxX - minX) * (c.toFloat() / cols)
                        val px = leftPad + plotW * c / cols
                        drawContext.canvas.nativeCanvas.drawText(
                            String.format(xDecimals, xVal),
                            px,
                            size.height - 2f,
                            xAxisPaint
                        )
                    }

                    // Traces
                    series.forEachIndexed { sIdx, s ->
                        if (s.points.size >= 2) {
                            val sMinY = if (useDual && sIdx == 1) secMinY else minY
                            val sMaxY = if (useDual && sIdx == 1) secMaxY else maxY
                            val sSpan = (sMaxY - sMinY).coerceAtLeast(1e-6)
                            val strokePath = Path()
                            s.points.forEachIndexed { idx, (pxVal, pyVal) ->
                                val sx = leftPad + ((pxVal - minX) / (maxX - minX)).toFloat().coerceIn(0f, 1f) * plotW
                                val sy = topPad + plotH - ((pyVal - sMinY) / sSpan).toFloat().coerceIn(0f, 1f) * plotH
                                if (idx == 0) strokePath.moveTo(sx, sy) else strokePath.lineTo(sx, sy)
                            }
                            drawPath(
                                path = strokePath,
                                color = s.color.copy(alpha = 0.25f),
                                style = Stroke(width = 7f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                            drawPath(
                                path = strokePath,
                                color = s.color,
                                style = Stroke(width = 3.2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                        }
                    }

                    // Interactive vertical dashed scrubber cursor
                    val cx = leftPad + cursorFrac * plotW
                    drawLine(
                        color = Color(0xFF94A3B8).copy(alpha = 0.7f),
                        start = Offset(cx, topPad),
                        end = Offset(cx, topPad + plotH),
                        strokeWidth = 2f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
                    )

                    // Highlight dot on each curve at scrubber
                    sampledAtCursor.forEachIndexed { sIdx, (s, yVal) ->
                        val sMinY = if (useDual && sIdx == 1) secMinY else minY
                        val sMaxY = if (useDual && sIdx == 1) secMaxY else maxY
                        val sSpan = (sMaxY - sMinY).coerceAtLeast(1e-6)
                        val sy = topPad + plotH - ((yVal - sMinY) / sSpan).toFloat().coerceIn(0f, 1f) * plotH
                        drawCircle(s.color.copy(alpha = 0.35f), radius = 10f, center = Offset(cx, sy))
                        drawCircle(s.color, radius = 5.5f, center = Offset(cx, sy))
                    }
                }
            }

            // Bottom translucent readout pills matching Screenshot 3
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                sampledAtCursor.take(2).forEach { (s, yVal) ->
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(s.color.copy(alpha = 0.16f))
                            .padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(s.color)
                        )
                        Text(
                            text = "${s.label} ${String.format("%.2f", yVal)}",
                            style = MonoMetricStyle.copy(fontSize = 11.5.sp),
                            color = s.color,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
                Spacer(Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(InstrumentPillBg)
                        .padding(horizontal = 9.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "$xLabel: ${String.format("%.1f", cursorX)}",
                        style = MonoMetricStyle.copy(fontSize = 11.sp),
                        color = Color(0xFFCBD5E1),
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}
