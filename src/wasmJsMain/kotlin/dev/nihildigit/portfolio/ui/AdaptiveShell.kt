@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package dev.nihildigit.portfolio.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.nihildigit.portfolio.AppLocale
import dev.nihildigit.portfolio.resources.Res
import dev.nihildigit.portfolio.resources.ic_gemini
import org.jetbrains.compose.resources.painterResource
import dev.nihildigit.portfolio.AppRoute
import dev.nihildigit.portfolio.data.PortfolioContent
import dev.nihildigit.portfolio.openExternalUrl
import dev.nihildigit.portfolio.reloadPage
import dev.nihildigit.portfolio.theme.EditorialText
import dev.nihildigit.portfolio.theme.LocalMonoFontFamily
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// Official Material 3 window width size classes: Compact (<600dp), Medium (600-839dp), Expanded (>=840dp)
val LocalIslandMinHeight = compositionLocalOf<Dp> { 0.dp }

enum class PortfolioWidthClass {
    COMPACT,
    MEDIUM,
    EXPANDED,
}

enum class HomeSectionAnchor {
    PIKO,
    BILBY,
    OPEN_SOURCE,
    RESEARCH,
}

class SectionAnchorController {
    internal val offsets = mutableStateMapOf<HomeSectionAnchor, Int>()

    fun recordOffset(anchor: HomeSectionAnchor, yPx: Int) {
        offsets[anchor] = yPx
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SingleCanvasPortfolioFrame(
    locale: AppLocale,
    darkTheme: Boolean,
    route: AppRoute,
    emailCopied: Boolean,
    onCopyEmail: () -> Unit,
    onNavigate: (AppRoute) -> Unit,
    onToggleLocale: () -> Unit,
    onToggleDarkTheme: () -> Unit,
    mobileHomeLazyContent: (LazyListScope.(sizeClass: PortfolioWidthClass) -> Unit)? = null,
    content: @Composable ColumnScope.(sizeClass: PortfolioWidthClass, anchors: SectionAnchorController) -> Unit,
) {
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    val anchors = remember { SectionAnchorController() }
    val density = LocalDensity.current
    var widthPx by remember { mutableIntStateOf(1280) }
    val widthDp = with(density) { widthPx.toDp() }
    val sizeClass = when {
        widthDp >= 840.dp -> PortfolioWidthClass.EXPANDED
        widthDp >= 600.dp -> PortfolioWidthClass.MEDIUM
        else -> PortfolioWidthClass.COMPACT
    }
    val showRail = widthDp >= 980.dp
    // Keep pendingAnchor outside LaunchedEffect keys so clearing it never cancels the effect
    var pendingAnchor by remember { mutableStateOf<HomeSectionAnchor?>(null) }
    var previousRoute by remember { mutableStateOf(route) }
    var savedHomeScroll by remember { mutableIntStateOf(0) }

    LaunchedEffect(route) {
        val leavingHome = previousRoute == AppRoute.HOME && route != AppRoute.HOME
        if (leavingHome) {
            savedHomeScroll = scrollState.value
        }
        val cameFromResearchDetail = previousRoute == AppRoute.TONGXING || previousRoute == AppRoute.ANVIL
        previousRoute = route

        if (route == AppRoute.HOME) {
            val targetAnchor = pendingAnchor
            pendingAnchor = null

            // Wait until HomePage has finished laying out and recording section offsets
            snapshotFlow {
                scrollState.maxValue to anchors.offsets[HomeSectionAnchor.RESEARCH]
            }.first { (maxVal, researchY) ->
                maxVal > 0 && researchY != null
            }

            val destY = when {
                targetAnchor == HomeSectionAnchor.PIKO -> 0
                targetAnchor == HomeSectionAnchor.RESEARCH -> {
                    ((anchors.offsets[HomeSectionAnchor.RESEARCH] ?: scrollState.maxValue) - 24)
                        .coerceIn(0, scrollState.maxValue)
                }
                targetAnchor != null -> {
                    ((anchors.offsets[targetAnchor] ?: 0) - 24).coerceIn(0, scrollState.maxValue)
                }
                savedHomeScroll > 0 -> savedHomeScroll.coerceIn(0, scrollState.maxValue)
                cameFromResearchDetail -> {
                    ((anchors.offsets[HomeSectionAnchor.RESEARCH] ?: scrollState.maxValue) - 24)
                        .coerceIn(0, scrollState.maxValue)
                }
                else -> 0
            }
            scrollState.scrollTo(destY)
        } else {
            scrollState.scrollTo(0)
        }
    }

    val islandColor = if (darkTheme) {
        MaterialTheme.colorScheme.surfaceContainerLow
    } else {
        MaterialTheme.colorScheme.surfaceContainerLowest
    }
    val footerContainer = if (darkTheme) {
        MaterialTheme.colorScheme.surfaceContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .onSizeChanged { widthPx = it.width },
    ) {
        if (showRail) {
            val activeAnchor by remember(scrollState) {
                derivedStateOf {
                    if (scrollState.maxValue > 0 && scrollState.value >= scrollState.maxValue - 48) {
                        HomeSectionAnchor.RESEARCH
                    } else {
                        val y = scrollState.value + 220
                        val ordered = HomeSectionAnchor.entries
                            .mapNotNull { a -> anchors.offsets[a]?.let { a to it } }
                            .sortedBy { it.second }
                        ordered.lastOrNull { y >= it.second }?.first ?: HomeSectionAnchor.PIKO
                    }
                }
            }
            Row(modifier = Modifier.fillMaxSize()) {
                // M3 Expressive desktop anchor rail sitting directly on the surface canvas
                Column(
                    modifier = Modifier
                        .width(212.dp)
                        .fillMaxHeight()
                        .padding(start = 20.dp, end = 12.dp, top = 28.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
                        UnixBrandMark(
                            route = route,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    if (route != AppRoute.HOME) {
                                        savedHomeScroll = 0
                                        pendingAnchor = HomeSectionAnchor.PIKO
                                        onNavigate(AppRoute.HOME)
                                    } else {
                                        scope.launch { scrollState.animateScrollTo(0) }
                                    }
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                        )

                        val jumpToAnchor: (HomeSectionAnchor) -> Unit = { targetAnchor ->
                            if (route == AppRoute.HOME) {
                                val target = anchors.offsets[targetAnchor] ?: 0
                                scope.launch { scrollState.animateScrollTo((target - 24).coerceAtLeast(0)) }
                            } else {
                                pendingAnchor = targetAnchor
                                onNavigate(AppRoute.HOME)
                            }
                        }

                        // Keep the left navigation rail completely stable across Home, About, and case studies
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            RailItem(
                                label = "Piko",
                                icon = PortfolioIcons.PikoBrand,
                                selected = route == AppRoute.HOME && activeAnchor == HomeSectionAnchor.PIKO,
                                onClick = { jumpToAnchor(HomeSectionAnchor.PIKO) },
                            )
                            RailItem(
                                label = "Bilby",
                                icon = PortfolioIcons.BilbyBrand,
                                selected = route == AppRoute.HOME && activeAnchor == HomeSectionAnchor.BILBY,
                                onClick = { jumpToAnchor(HomeSectionAnchor.BILBY) },
                            )
                            RailItem(
                                label = "Animeko",
                                icon = PortfolioIcons.AnimekoBrand,
                                selected = route == AppRoute.HOME && activeAnchor == HomeSectionAnchor.OPEN_SOURCE,
                                onClick = { jumpToAnchor(HomeSectionAnchor.OPEN_SOURCE) },
                            )
                            val researchSelected = (route == AppRoute.HOME && activeAnchor == HomeSectionAnchor.RESEARCH) ||
                                route == AppRoute.TONGXING ||
                                route == AppRoute.ANVIL
                            RailItem(
                                label = if (locale == AppLocale.ZH) "研究与竞赛" else "Research & Awards",
                                icon = if (researchSelected) PortfolioIcons.ScienceFilled else PortfolioIcons.ScienceOutlined,
                                selected = researchSelected,
                                onClick = { jumpToAnchor(HomeSectionAnchor.RESEARCH) },
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            RailItem(
                                label = if (locale == AppLocale.ZH) "关于我" else "About",
                                icon = if (route == AppRoute.ABOUT) PortfolioIcons.AboutFilled else PortfolioIcons.AboutOutlined,
                                selected = route == AppRoute.ABOUT,
                                onClick = { onNavigate(AppRoute.ABOUT) },
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            shape = CircleShape,
                            color = Color.Transparent,
                            border = BorderStroke(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(32.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clickable(onClick = onToggleLocale),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    EditorialText(
                                        text = if (locale == AppLocale.ZH) "EN" else "中文",
                                        style = MaterialTheme.typography.labelMediumEmphasized,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(14.dp)
                                        .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clickable(onClick = onToggleDarkTheme),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = if (darkTheme) PortfolioIcons.LightMode else PortfolioIcons.DarkMode,
                                        contentDescription = if (darkTheme) "Switch to light theme" else "Switch to dark theme",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { openExternalUrl("https://github.com/NihilDigit/nihildigit.github.io") }
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = "Built with",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = LocalMonoFontFamily.current,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                                maxLines = 1,
                            )
                            Canvas(modifier = Modifier.size(12.dp)) {
                                val w = size.width
                                val h = size.height
                                val path = Path().apply {
                                    moveTo(0f, 0f)
                                    lineTo(w, 0f)
                                    lineTo(w * 0.5f, h * 0.5f)
                                    lineTo(w, h)
                                    lineTo(0f, h)
                                    close()
                                }
                                drawPath(
                                    path = path,
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            Color(0xFFE44857),
                                            Color(0xFFC711E1),
                                            Color(0xFF7F52FF),
                                        ),
                                        start = Offset(w, 0f),
                                        end = Offset(0f, h),
                                    ),
                                )
                            }
                            Text(
                                text = "&",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = LocalMonoFontFamily.current,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                                maxLines = 1,
                            )
                            Image(
                                painter = painterResource(Res.drawable.ic_gemini),
                                contentDescription = "Google Gemini",
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                }

                // Right M3 Desktop Island: framed on top/right/bottom by the outer shell tone
                Surface(
                    shape = MaterialTheme.shapes.extraLarge,
                    color = islandColor,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(top = 14.dp, end = 14.dp, bottom = 14.dp),
                ) {
                    BoxWithConstraints(
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        val islandMinHeight = maxHeight
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(scrollState),
                            contentAlignment = Alignment.TopCenter,
                        ) {
                            if (route == AppRoute.ABOUT) {
                                CompositionLocalProvider(LocalIslandMinHeight provides islandMinHeight) {
                                    SelectionContainer {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = islandMinHeight),
                                        ) {
                                            content(sizeClass, anchors)
                                        }
                                    }
                                }
                            } else {
                                SelectionContainer {
                                    Column(
                                        modifier = Modifier
                                            .widthIn(max = 940.dp)
                                            .fillMaxWidth()
                                            .padding(
                                                start = 32.dp,
                                                end = 32.dp,
                                                top = 28.dp,
                                                bottom = if (route == AppRoute.HOME) 72.dp else 48.dp,
                                            ),
                                    ) {
                                        content(sizeClass, anchors)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            val horizontalPad = if (sizeClass == PortfolioWidthClass.MEDIUM) 24.dp else 16.dp
            val isFullBleedAbout = route == AppRoute.ABOUT
            var isRefreshing by remember { mutableStateOf(false) }
            val mobileTopBar: @Composable () -> Unit = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = if (isFullBleedAbout) horizontalPad else 0.dp)
                        .height(56.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (route == AppRoute.HOME) {
                        UnixBrandMark(route = route)
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { onNavigate(AppRoute.HOME) }
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                        ) {
                            Icon(
                                imageVector = PortfolioIcons.ArrowBack,
                                contentDescription = if (locale == AppLocale.ZH) "返回首页" else "Back to work",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(18.dp),
                            )
                            EditorialText(
                                text = if (locale == AppLocale.ZH) "返回首页" else "Work",
                                style = MaterialTheme.typography.labelLargeEmphasized,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        TextButton(
                            onClick = { onNavigate(if (route == AppRoute.ABOUT) AppRoute.HOME else AppRoute.ABOUT) },
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier.height(40.dp),
                        ) {
                            EditorialText(
                                text = if (route == AppRoute.ABOUT) {
                                    if (locale == AppLocale.ZH) "作品" else "Work"
                                } else {
                                    if (locale == AppLocale.ZH) "关于" else "About"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        TextButton(
                            onClick = onToggleLocale,
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier.height(40.dp),
                        ) {
                            EditorialText(
                                text = if (locale == AppLocale.ZH) "EN" else "中文",
                                style = MaterialTheme.typography.labelLargeEmphasized,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(
                            onClick = onToggleDarkTheme,
                            modifier = Modifier.size(40.dp),
                        ) {
                            Icon(
                                imageVector = if (darkTheme) PortfolioIcons.LightMode else PortfolioIcons.DarkMode,
                                contentDescription = if (darkTheme) "Switch to light theme" else "Switch to dark theme",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }

            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = {
                    isRefreshing = true
                    reloadPage()
                },
                modifier = Modifier.fillMaxSize(),
            ) {
                if (route == AppRoute.HOME && mobileHomeLazyContent != null) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = horizontalPad,
                            end = horizontalPad,
                            top = 16.dp,
                            bottom = 56.dp,
                        ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        item(key = "mobile_top_bar") {
                            Box(modifier = Modifier.widthIn(max = 940.dp).fillMaxWidth()) {
                                mobileTopBar()
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                        mobileHomeLazyContent(sizeClass)
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        Column(
                            modifier = Modifier
                                .widthIn(max = 940.dp)
                                .fillMaxWidth()
                                .padding(
                                    start = if (isFullBleedAbout) 0.dp else horizontalPad,
                                    end = if (isFullBleedAbout) 0.dp else horizontalPad,
                                    top = 16.dp,
                                    bottom = if (isFullBleedAbout) 0.dp else 56.dp,
                                ),
                        ) {
                            mobileTopBar()
                            Spacer(modifier = Modifier.height(if (isFullBleedAbout) 8.dp else 16.dp))
                            Column(modifier = Modifier.fillMaxWidth()) {
                                content(sizeClass, anchors)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UnixBrandMark(
    route: AppRoute,
    modifier: Modifier = Modifier,
) {
    val subDir = when (route) {
        AppRoute.HOME -> null
        AppRoute.TONGXING -> "tongxing"
        AppRoute.ANVIL -> "anvil"
        AppRoute.ABOUT -> "about"
    }
    val primary = MaterialTheme.colorScheme.primary
    val onSurface = MaterialTheme.colorScheme.onSurface
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(color = primary)) {
                append("~/")
            }
            if (subDir == null) {
                withStyle(SpanStyle(color = onSurface)) {
                    append("NihilDigit")
                }
            } else {
                // Fish-shell style path abbreviation (prompt_pwd): ~/N/<subpage>
                withStyle(SpanStyle(color = muted)) {
                    append("N/")
                }
                withStyle(SpanStyle(color = onSurface)) {
                    append(subDir)
                }
            }
        },
        style = MaterialTheme.typography.labelLargeEmphasized,
        fontFamily = LocalMonoFontFamily.current,
        maxLines = 1,
        modifier = modifier,
    )
}

@Composable
private fun RailItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            androidx.compose.ui.graphics.Color.Transparent
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) {
                    MaterialTheme.colorScheme.onSecondaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(18.dp),
            )
            EditorialText(
                text = label,
                style = if (selected) {
                    MaterialTheme.typography.labelLargeEmphasized
                } else {
                    MaterialTheme.typography.labelLarge
                },
                color = if (selected) {
                    MaterialTheme.colorScheme.onSecondaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FooterStrip(
    locale: AppLocale,
    containerColor: androidx.compose.ui.graphics.Color,
    emailCopied: Boolean,
    onCopyEmail: () -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.largeIncreased,
        color = containerColor,
        modifier = Modifier.fillMaxWidth(),
    ) {
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (emailCopied) {
                        if (locale == AppLocale.ZH) "已复制邮箱" else "Email copied"
                    } else {
                        PortfolioContent.PRIMARY_EMAIL
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontFamily = LocalMonoFontFamily.current,
                    color = if (emailCopied) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onCopyEmail)
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                )
                Text(
                    text = "GitHub",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { openExternalUrl(PortfolioContent.GITHUB_URL) }
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                )
                Text(
                    text = "Telegram",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { openExternalUrl(PortfolioContent.TELEGRAM_URL) }
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                EditorialText(
                    text = if (locale == AppLocale.ZH) "English CV PDF" else "中文简历 PDF",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable {
                            openExternalUrl(
                                if (locale == AppLocale.ZH) "/Shibo_Liu_CV.pdf" else "/Shibo_Liu_CV_zh.pdf",
                            )
                        }
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                )
                Text(
                    text = "ORCID",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { openExternalUrl(PortfolioContent.ORCID_URL) }
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                )
            }
        }
    }
}
