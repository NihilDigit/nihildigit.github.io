@file:OptIn(
    androidx.compose.foundation.layout.ExperimentalLayoutApi::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package dev.nihildigit.portfolio.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.nihildigit.portfolio.AppLocale
import dev.nihildigit.portfolio.ComposeAvifImage
import dev.nihildigit.portfolio.NativeLoopVideo
import dev.nihildigit.portfolio.NativeMediaImage
import dev.nihildigit.portfolio.openDomLightbox
import dev.nihildigit.portfolio.theme.EditorialText
import dev.nihildigit.portfolio.theme.LocalMonoFontFamily
import dev.nihildigit.portfolio.theme.tabular

@Composable
internal fun ActionLinkPill(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    emphasized: Boolean = false,
) {
    val cs = MaterialTheme.colorScheme
    val container = if (emphasized) cs.primary else cs.surfaceContainerHigh
    val content = if (emphasized) cs.onPrimary else cs.onSurface
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = container,
        modifier = Modifier.height(34.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = content,
                modifier = Modifier.size(15.dp),
            )
            EditorialText(
                text = label,
                style = MaterialTheme.typography.labelMediumEmphasized,
                color = content,
            )
            Icon(
                imageVector = PortfolioIcons.ArrowOutward,
                contentDescription = null,
                tint = content.copy(alpha = 0.78f),
                modifier = Modifier.size(13.dp),
            )
        }
    }
}

/**
 * Click-to-play video matching Piko's Carousel animated slide behavior:
 * renders the static poster inside Skia Canvas via [ComposeAvifImage] so the centered Play button
 * sits cleanly above it, plays in-place via [NativeLoopVideo] on click, and pauses on tap.
 */
@Composable
internal fun ClickToPlayVideo(
    src: String,
    poster: String,
    aspectRatio: Float,
    locale: AppLocale,
    alt: String = "",
) {
    var playing by remember(src) { mutableStateOf(false) }
    val shape = RoundedCornerShape(16.dp)

    if (playing) {
        NativeLoopVideo(
            src = src,
            poster = poster,
            aspectRatio = aspectRatio,
            cornerRadiusDp = 16,
            onClick = { playing = false },
        )
    } else {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(aspectRatio)
                .clip(shape)
                .clickable { playing = true },
        ) {
            ComposeAvifImage(
                src = poster,
                alt = alt,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Surface(
                onClick = { playing = true },
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.62f),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(52.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = PortfolioIcons.PlayArrow,
                        contentDescription = if (locale == AppLocale.ZH) "播放演示" else "Play demo",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }
        }
    }
}

@Composable
internal fun InlineMetric(
    figure: String,
    caption: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = figure,
            style = MaterialTheme.typography.titleLargeEmphasized.tabular,
            fontFamily = LocalMonoFontFamily.current,
            color = MaterialTheme.colorScheme.onSurface,
        )
        EditorialText(
            text = caption,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
internal fun PaperSectionHeading(
    number: String? = null,
    title: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        HorizontalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (!number.isNullOrBlank()) {
                Text(
                    text = number,
                    style = MaterialTheme.typography.titleLargeEmphasized.tabular,
                    fontFamily = LocalMonoFontFamily.current,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            EditorialText(
                text = title,
                style = MaterialTheme.typography.titleLargeEmphasized,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
internal fun PaperSubsectionHeading(
    title: String,
) {
    EditorialText(
        text = title,
        modifier = Modifier.padding(top = 6.dp),
        style = MaterialTheme.typography.titleMediumEmphasized,
        color = MaterialTheme.colorScheme.onSurface,
    )
}

@Composable
internal fun PaperParagraph(
    text: String,
) {
    EditorialText(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurface,
    )
}

@Composable
internal fun PaperBulletList(
    items: List<Pair<String, String>>,
) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = Modifier.fillMaxWidth().padding(start = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items.forEach { (lead, body) ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 9.dp)
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(cs.primary.copy(alpha = 0.78f)),
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    EditorialText(
                        text = if (lead.isNotBlank()) "$lead：$body" else body,
                        style = MaterialTheme.typography.bodyLarge,
                        color = cs.onSurface,
                    )
                }
            }
        }
    }
}

@Composable
internal fun PaperCallout(
    label: String,
    body: String,
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(cardSurfaceColor())
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                shape = shape,
            )
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLargeEmphasized,
            color = MaterialTheme.colorScheme.primary,
        )
        EditorialText(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
internal fun PaperFigure(
    src: String,
    alt: String,
    caption: String,
    aspectRatio: Float,
    closeText: String,
    fitContain: Boolean = true,
    maxWidth: Dp = Dp.Unspecified,
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .then(
                    if (maxWidth != Dp.Unspecified) {
                        Modifier.widthIn(max = maxWidth).fillMaxWidth()
                    } else {
                        Modifier.fillMaxWidth()
                    },
                )
                .clip(shape)
                .background(MaterialTheme.colorScheme.surface)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                    shape = shape,
                )
                .padding(8.dp),
        ) {
            NativeMediaImage(
                src = src,
                alt = alt,
                aspectRatio = aspectRatio,
                fitContain = fitContain,
                onClick = { openDomLightbox(src, caption, closeText) },
            )
        }
        EditorialText(
            text = caption,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * Booktabs-inspired academic data table that stays crisp on desktop and scrolls horizontally
 * on narrow mobile screens instead of collapsing cell text.
 */
@Composable
internal fun EditorialTable(
    caption: String,
    headers: List<String>,
    rows: List<List<String>>,
    columnWeights: List<Float>,
    rightAlignedColumns: Set<Int> = emptySet(),
    monoColumns: Set<Int> = emptySet(),
    highlightRows: Set<Int> = emptySet(),
    minTableWidth: Dp = 640.dp,
    footnote: String? = null,
) {
    val mono = LocalMonoFontFamily.current
    val cs = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(16.dp)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        EditorialText(
            text = caption,
            style = MaterialTheme.typography.labelLargeEmphasized,
            color = cs.onSurface,
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(cardSurfaceColor())
                .border(1.dp, cs.outlineVariant.copy(alpha = 0.55f), shape),
        ) {
            val tableWidth = if (maxWidth < minTableWidth) minTableWidth else maxWidth
            val hScroll = rememberScrollState()

            Column(
                modifier = Modifier
                    .horizontalScroll(hScroll)
                    .width(tableWidth),
            ) {
                // Header row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(cs.surfaceContainerHighest.copy(alpha = 0.55f))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    headers.forEachIndexed { colIdx, header ->
                        val weight = columnWeights.getOrElse(colIdx) { 1f }
                        val align = if (colIdx in rightAlignedColumns) TextAlign.End else TextAlign.Start
                        Text(
                            text = header,
                            modifier = Modifier.weight(weight),
                            style = MaterialTheme.typography.labelMediumEmphasized,
                            color = cs.onSurfaceVariant,
                            textAlign = align,
                        )
                    }
                }

                HorizontalDivider(thickness = 1.dp, color = cs.outlineVariant.copy(alpha = 0.75f))

                // Data rows
                rows.forEachIndexed { rowIdx, cells ->
                    val isHighlight = rowIdx in highlightRows
                    val isSectionBand = cells.size == 1
                    if (isSectionBand) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(cs.surfaceContainerHigh.copy(alpha = 0.45f))
                                .padding(horizontal = 14.dp, vertical = 7.dp),
                        ) {
                            Text(
                                text = cells.first(),
                                style = MaterialTheme.typography.labelMediumEmphasized,
                                color = cs.primary,
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (isHighlight) {
                                        cs.primaryContainer.copy(alpha = 0.28f)
                                    } else {
                                        cs.surface.copy(alpha = 0f)
                                    },
                                )
                                .padding(horizontal = 14.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            cells.forEachIndexed { colIdx, value ->
                                val weight = columnWeights.getOrElse(colIdx) { 1f }
                                val align = if (colIdx in rightAlignedColumns) TextAlign.End else TextAlign.Start
                                val useMono = colIdx in monoColumns
                                val baseStyle = if (useMono) {
                                    MaterialTheme.typography.bodySmall.tabular
                                } else {
                                    MaterialTheme.typography.bodySmall
                                }
                                Text(
                                    text = value,
                                    modifier = Modifier.weight(weight),
                                    style = if (isHighlight) {
                                        baseStyle.copy(fontWeight = FontWeight.SemiBold)
                                    } else {
                                        baseStyle
                                    },
                                    fontFamily = if (useMono) mono else baseStyle.fontFamily,
                                    color = if (isHighlight) cs.onSurface else cs.onSurface.copy(alpha = 0.9f),
                                    textAlign = align,
                                )
                            }
                        }
                    }

                    if (rowIdx < rows.lastIndex) {
                        HorizontalDivider(
                            thickness = 0.5.dp,
                            color = cs.outlineVariant.copy(alpha = 0.35f),
                        )
                    }
                }
            }
        }

        if (!footnote.isNullOrBlank()) {
            EditorialText(
                text = footnote,
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant,
            )
        }
    }
}
