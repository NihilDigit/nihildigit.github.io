@file:OptIn(
    androidx.compose.foundation.layout.ExperimentalLayoutApi::class,
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package dev.nihildigit.portfolio.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.carousel.CarouselDefaults
import androidx.compose.material3.carousel.HorizontalMultiBrowseCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.nihildigit.portfolio.AppLocale
import dev.nihildigit.portfolio.AppRoute
import dev.nihildigit.portfolio.ComposeAvifImage
import dev.nihildigit.portfolio.NativeMediaImage
import dev.nihildigit.portfolio.data.ActionLink
import dev.nihildigit.portfolio.data.ContributionItem
import dev.nihildigit.portfolio.data.GalleryShot
import dev.nihildigit.portfolio.data.LiveStats
import dev.nihildigit.portfolio.data.PortfolioContent
import dev.nihildigit.portfolio.data.PrLink
import dev.nihildigit.portfolio.data.formatExactCount
import dev.nihildigit.portfolio.openDomLightbox
import dev.nihildigit.portfolio.openExternalUrl
import dev.nihildigit.portfolio.theme.EditorialText
import dev.nihildigit.portfolio.theme.LocalIsDarkTheme
import dev.nihildigit.portfolio.theme.LocalMonoFontFamily
import dev.nihildigit.portfolio.theme.tabular
import kotlinx.coroutines.launch

@Composable
internal fun SectionGap() {
    Spacer(modifier = Modifier.height(20.dp))
}

@Composable
internal fun cardSurfaceColor(): Color = if (LocalIsDarkTheme.current) {
    MaterialTheme.colorScheme.surfaceContainer
} else {
    MaterialTheme.colorScheme.surfaceContainerLow
}

// Official Material 3 Expressive connected ToggleButton group (2dp gap,
// pill outer corners, extraSmall inner corners morphing to full pill on check).
@Composable
internal fun ConnectedTabPills(
    labels: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    uniformCorners: Boolean = false,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        val last = labels.lastIndex
        labels.forEachIndexed { idx, label ->
            val selected = idx == selectedIndex
            val shapes = when {
                uniformCorners -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                idx == 0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                idx == last -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
            }
            ToggleButton(
                checked = selected,
                onCheckedChange = { onSelect(idx) },
                shapes = shapes,
                colors = ToggleButtonDefaults.colors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    checkedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                    checkedContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                ),
            ) {
                EditorialText(
                    text = label,
                    style = if (selected) {
                        MaterialTheme.typography.labelLargeEmphasized
                    } else {
                        MaterialTheme.typography.labelLarge
                    },
                )
            }
        }
    }
}

@Composable
private fun githubDonePurple(): Color = if (LocalIsDarkTheme.current) {
    Color(0xFFA371F7)
} else {
    Color(0xFF8250DF)
}

@Composable
private fun githubStarGold(): Color = if (LocalIsDarkTheme.current) {
    Color(0xFFF2BE4E)
} else {
    Color(0xFFC47F00)
}

@Composable
private fun githubDiffAddedGreen(): Color = if (LocalIsDarkTheme.current) {
    Color(0xFF3FB950)
} else {
    Color(0xFF1A7F37)
}

@Composable
private fun githubDiffDeletedRed(): Color = if (LocalIsDarkTheme.current) {
    Color(0xFFF85149)
} else {
    Color(0xFFCF222E)
}

@Composable
private fun DiffstatText(diffstat: String) {
    val parts = diffstat.split("/")
    if (parts.size == 2) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = parts[0],
                style = MaterialTheme.typography.labelSmall.tabular,
                fontFamily = LocalMonoFontFamily.current,
                color = githubDiffAddedGreen(),
            )
            Text(
                text = parts[1],
                style = MaterialTheme.typography.labelSmall.tabular,
                fontFamily = LocalMonoFontFamily.current,
                color = githubDiffDeletedRed(),
            )
        }
    } else {
        Text(
            text = diffstat,
            style = MaterialTheme.typography.labelSmall.tabular,
            fontFamily = LocalMonoFontFamily.current,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun MetricChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    iconTint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    emphasized: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val clickMod = if (onClick != null) {
        Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 5.dp, vertical = 4.dp)
    } else {
        Modifier.padding(vertical = 4.dp)
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = clickMod,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(15.dp),
        )
        EditorialText(
            text = text,
            style = if (emphasized) {
                MaterialTheme.typography.labelLargeEmphasized.tabular
            } else {
                MaterialTheme.typography.labelLarge.tabular
            },
            color = if (emphasized) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        )
    }
}

@Composable
private fun GitHubStarButton(
    stars: Int,
    url: String,
) {
    FilledTonalButton(
        onClick = { openExternalUrl(url) },
        shape = CircleShape,
        contentPadding = PaddingValues(horizontal = 12.dp),
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        modifier = Modifier.height(36.dp),
    ) {
        Icon(
            imageVector = PortfolioIcons.GitHub,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        EditorialText(
            text = "GitHub",
            style = MaterialTheme.typography.labelLarge,
        )
        Spacer(modifier = Modifier.width(10.dp))
        Icon(
            imageVector = PortfolioIcons.Star,
            contentDescription = null,
            tint = githubStarGold(),
            modifier = Modifier.size(14.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
        EditorialText(
            text = formatExactCount(stars),
            style = MaterialTheme.typography.labelLargeEmphasized.tabular,
        )
    }
}

@Composable
internal fun SubtleExternalLink(
    label: String,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        EditorialText(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Icon(
            imageVector = PortfolioIcons.ArrowOutward,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(14.dp),
        )
    }
}

fun LazyListScope.homePageMobileItems(
    locale: AppLocale,
    sizeClass: PortfolioWidthClass,
    stats: LiveStats,
    emailCopied: Boolean,
    onCopyEmail: () -> Unit,
    onNavigate: (AppRoute) -> Unit,
) {
    item(key = "home_hero") {
        Box(modifier = Modifier.widthIn(max = 940.dp).fillMaxWidth()) {
            HomeHeroInfoBar(
                locale = locale,
                sizeClass = sizeClass,
                emailCopied = emailCopied,
                onCopyEmail = onCopyEmail,
            )
        }
        Spacer(modifier = Modifier.height(28.dp))
    }

    item(key = "home_piko") {
        Box(modifier = Modifier.widthIn(max = 940.dp).fillMaxWidth()) {
            ClientProjectSection(
                locale = locale,
                sizeClass = sizeClass,
                title = "Piko",
                repoUrl = "https://github.com/NihilDigit/piko",
                stars = stats.pikoStars,
                forks = stats.pikoForks,
                closedIssues = stats.pikoClosedIssues,
                externalPrs = stats.pikoExternalPrs,
                downloads = stats.pikoDownloads,
                summaryParagraphs = pikoSummaryParagraphs(locale),
                gallery = PortfolioContent.pikoGallery,
                transparentStage = false,
                links = listOf(ActionLink("GitHub", "GitHub", "https://github.com/NihilDigit/piko")),
            )
        }
        SectionGap()
    }

    item(key = "home_bilby") {
        Box(modifier = Modifier.widthIn(max = 940.dp).fillMaxWidth()) {
            ClientProjectSection(
                locale = locale,
                sizeClass = sizeClass,
                title = "Bilby",
                repoUrl = "https://github.com/NihilDigit/Bilby",
                stars = stats.bilbyStars,
                forks = stats.bilbyForks,
                closedIssues = stats.bilbyClosedIssues,
                externalPrs = stats.bilbyExternalPrs,
                downloads = stats.bilbyDownloads,
                summaryParagraphs = bilbySummaryParagraphs(locale),
                gallery = PortfolioContent.bilbyGallery,
                transparentStage = true,
                links = listOf(ActionLink("GitHub", "GitHub", "https://github.com/NihilDigit/Bilby")),
            )
        }
        Spacer(modifier = Modifier.height(36.dp))
    }

    item(key = "home_animeko") {
        Box(modifier = Modifier.widthIn(max = 940.dp).fillMaxWidth()) {
            OpenSourceUnifiedSection(
                locale = locale,
                sizeClass = sizeClass,
                stats = stats,
            )
        }
        Spacer(modifier = Modifier.height(36.dp))
    }

    item(key = "home_research") {
        Box(modifier = Modifier.widthIn(max = 940.dp).fillMaxWidth()) {
            CaseStudyPairSection(
                locale = locale,
                isMultiColumn = sizeClass != PortfolioWidthClass.COMPACT,
                onOpenTongXing = { onNavigate(AppRoute.TONGXING) },
                onOpenAnvil = { onNavigate(AppRoute.ANVIL) },
            )
        }
    }
}

private fun pikoSummaryParagraphs(locale: AppLocale): List<String> = if (locale == AppLocale.ZH) {
    listOf(
        "全平台开源 PikPak 客户端。不同于传统云盘的目录列表，面向影音场景设计了瀑布流与信息流预览视图，并针对桌面与移动设备提供贴合原生习惯的交互及媒体工具。",
        "同步维护 GitHub Actions 自动构建与应用内增量更新，并通过多语言文档及 Telegram 频道与交流群持续响应用户反馈。",
    )
} else {
    listOf(
        "Open-source PikPak client across desktop and mobile. Moving beyond a conventional folder list, it designs waterfall and live-preview feed views for media-heavy cloud libraries, with input-native interactions and media tooling on every device.",
        "Ships with GitHub Actions automated builds, in-app delta updates, multilingual docs, and active user support via a Telegram channel and community group.",
    )
}

private fun bilbySummaryParagraphs(locale: AppLocale): List<String> = if (locale == AppLocale.ZH) {
    listOf(
        "跨端哔哩哔哩客户端。去掉算法推荐与热搜，用按时间序展开的主动订阅流承载日常观看，把注意力留给真正关注的创作者。",
        "需要探索新内容时，按需触发的多步检索 Agent 可并发查阅视频、UP 主、合集与热评，在宽屏下与常规搜索并排对照，实时展示检索过程并附带可点击的出处角标。",
    )
} else {
    listOf(
        "Cross-platform Bilibili client. Removes algorithmic feeds and trending tabs in favor of a chronological subscription feed, keeping attention on chosen creators.",
        "For active discovery, an on-demand multi-step search Agent queries videos, creators, collections, and top comments concurrently, running side-by-side with standard search on wide screens with live step progress and clickable citations.",
    )
}

@Composable
private fun HomeHeroInfoBar(
    locale: AppLocale,
    sizeClass: PortfolioWidthClass,
    emailCopied: Boolean,
    onCopyEmail: () -> Unit,
) {
    val primaryCvUrl = if (locale == AppLocale.ZH) "/Shibo_Liu_CV_zh.pdf" else "/Shibo_Liu_CV.pdf"
    val primaryCvLabel = if (locale == AppLocale.ZH) "简历 PDF" else "Resume PDF"

    val heroStatusText = if (locale == AppLocale.ZH) {
        "我是 2027 届本科生，正在寻找实习与全职工作，地点不限。"
    } else {
        "I am a Class of 2027 undergraduate, looking for internships and full-time roles anywhere."
    }

    val heroActions: @Composable () -> Unit = {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                onClick = onCopyEmail,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                modifier = Modifier.height(34.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = PortfolioIcons.Mail,
                        contentDescription = null,
                        tint = if (emailCopied) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(14.dp),
                    )
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = PortfolioContent.PRIMARY_EMAIL,
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = LocalMonoFontFamily.current,
                            color = if (emailCopied) Color.Transparent else MaterialTheme.colorScheme.onSurface,
                        )
                        if (emailCopied) {
                            EditorialText(
                                text = if (locale == AppLocale.ZH) "已复制邮箱" else "Email copied",
                                style = MaterialTheme.typography.labelMediumEmphasized,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                    Icon(
                        imageVector = if (emailCopied) PortfolioIcons.Check else PortfolioIcons.Copy,
                        contentDescription = if (locale == AppLocale.ZH) "复制邮箱" else "Copy email",
                        tint = if (emailCopied) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(13.dp),
                    )
                }
            }

            Button(
                onClick = { openExternalUrl(primaryCvUrl) },
                shape = CircleShape,
                contentPadding = PaddingValues(horizontal = 14.dp),
                modifier = Modifier.height(34.dp),
            ) {
                EditorialText(
                    text = primaryCvLabel,
                    style = MaterialTheme.typography.labelMediumEmphasized,
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = PortfolioIcons.ArrowOutward,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.48f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        if (sizeClass == PortfolioWidthClass.EXPANDED) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = PortfolioIcons.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(17.dp),
                    )
                    EditorialText(
                        text = heroStatusText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
                heroActions()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = PortfolioIcons.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(17.dp),
                    )
                    EditorialText(
                        text = heroStatusText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    heroActions()
                }
            }
        }
    }
}

@Composable
fun HomePage(
    locale: AppLocale,
    sizeClass: PortfolioWidthClass,
    anchors: SectionAnchorController,
    stats: LiveStats,
    emailCopied: Boolean,
    onCopyEmail: () -> Unit,
    onNavigate: (AppRoute) -> Unit,
) {
    HomeHeroInfoBar(
        locale = locale,
        sizeClass = sizeClass,
        emailCopied = emailCopied,
        onCopyEmail = onCopyEmail,
    )

    Spacer(modifier = Modifier.height(28.dp))

    // 1. Piko (single-layer M3 showcase surface)
    ClientProjectSection(
        locale = locale,
        sizeClass = sizeClass,
        title = "Piko",
        repoUrl = "https://github.com/NihilDigit/piko",
        stars = stats.pikoStars,
        forks = stats.pikoForks,
        closedIssues = stats.pikoClosedIssues,
        externalPrs = stats.pikoExternalPrs,
        downloads = stats.pikoDownloads,
        summaryParagraphs = pikoSummaryParagraphs(locale),
        gallery = PortfolioContent.pikoGallery,
        transparentStage = false,
        links = listOf(
            ActionLink("GitHub", "GitHub", "https://github.com/NihilDigit/piko"),
        ),
        modifier = Modifier.onPlaced {
            anchors.recordOffset(HomeSectionAnchor.PIKO, it.positionInParent().y.toInt())
        },
    )

    SectionGap()

    // 2. Bilby (single-layer M3 showcase surface)
    ClientProjectSection(
        locale = locale,
        sizeClass = sizeClass,
        title = "Bilby",
        repoUrl = "https://github.com/NihilDigit/Bilby",
        stars = stats.bilbyStars,
        forks = stats.bilbyForks,
        closedIssues = stats.bilbyClosedIssues,
        externalPrs = stats.bilbyExternalPrs,
        downloads = stats.bilbyDownloads,
        summaryParagraphs = bilbySummaryParagraphs(locale),
        gallery = PortfolioContent.bilbyGallery,
        transparentStage = true,
        links = listOf(
            ActionLink("GitHub", "GitHub", "https://github.com/NihilDigit/Bilby"),
        ),
        modifier = Modifier.onPlaced {
            anchors.recordOffset(HomeSectionAnchor.BILBY, it.positionInParent().y.toInt())
        },
    )

    Spacer(modifier = Modifier.height(36.dp))

    // 3. open-ani / animeko (showcase Surface + Carousel + SegmentedListItem PR stack)
    OpenSourceUnifiedSection(
        locale = locale,
        sizeClass = sizeClass,
        stats = stats,
        modifier = Modifier.onPlaced {
            anchors.recordOffset(HomeSectionAnchor.OPEN_SOURCE, it.positionInParent().y.toInt())
        },
    )

    Spacer(modifier = Modifier.height(36.dp))

    // 4. Case studies: TongXing & ANVIL (coplanar M3 Filled Cards)
    CaseStudyPairSection(
        locale = locale,
        isMultiColumn = sizeClass != PortfolioWidthClass.COMPACT,
        onOpenTongXing = { onNavigate(AppRoute.TONGXING) },
        onOpenAnvil = { onNavigate(AppRoute.ANVIL) },
        modifier = Modifier.onPlaced {
            anchors.recordOffset(HomeSectionAnchor.RESEARCH, it.positionInParent().y.toInt())
        },
    )
}

@Composable
private fun ClientProjectSection(
    locale: AppLocale,
    sizeClass: PortfolioWidthClass,
    title: String,
    repoUrl: String,
    stars: Int,
    forks: Int,
    closedIssues: Int,
    externalPrs: Int,
    downloads: Int,
    summaryParagraphs: List<String>,
    gallery: List<GalleryShot>,
    transparentStage: Boolean,
    links: List<ActionLink>,
    modifier: Modifier = Modifier,
) {
    val dark = LocalIsDarkTheme.current
    val scope = rememberCoroutineScope()
    val carouselState = rememberCarouselState { gallery.size }
    val closeText = if (locale == AppLocale.ZH) "关闭 (Esc)" else "Close (Esc)"

    val itemWidth = when (sizeClass) {
        PortfolioWidthClass.EXPANDED -> 640.dp
        PortfolioWidthClass.MEDIUM -> 500.dp
        PortfolioWidthClass.COMPACT -> 292.dp
    }
    val mediaHeight = when (sizeClass) {
        PortfolioWidthClass.EXPANDED -> 404.dp
        PortfolioWidthClass.MEDIUM -> 316.dp
        PortfolioWidthClass.COMPACT -> 188.dp
    }

    // Single-layer M3 Expressive showcase Surface (28dp outer radius, 20dp optical nested Carousel clip)
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = cardSurfaceColor(),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(if (sizeClass == PortfolioWidthClass.COMPACT) 16.dp else 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    itemVerticalAlignment = Alignment.CenterVertically,
                ) {
                    EditorialText(
                        text = title,
                        style = MaterialTheme.typography.headlineMediumEmphasized,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(end = 4.dp),
                    )
                    MetricChip(
                        icon = PortfolioIcons.GitFork,
                        iconTint = MaterialTheme.colorScheme.primary,
                        text = if (locale == AppLocale.ZH) {
                            "${formatExactCount(forks)} Fork"
                        } else {
                            "${formatExactCount(forks)} ${if (forks == 1) "fork" else "forks"}"
                        },
                        onClick = { openExternalUrl("$repoUrl/forks") },
                    )
                    MetricChip(
                        icon = PortfolioIcons.IssueClosed,
                        iconTint = githubDonePurple(),
                        text = if (locale == AppLocale.ZH) {
                            "已解决 ${formatExactCount(closedIssues)} Issue"
                        } else {
                            "${formatExactCount(closedIssues)} ${if (closedIssues == 1) "resolved issue" else "resolved issues"}"
                        },
                        onClick = { openExternalUrl("$repoUrl/issues?q=is%3Aissue+is%3Aclosed+reason%3Acompleted") },
                    )
                    if (externalPrs > 0) {
                        MetricChip(
                            icon = PortfolioIcons.GitMerge,
                            iconTint = githubDonePurple(),
                            text = if (locale == AppLocale.ZH) {
                                "${formatExactCount(externalPrs)} 外部 PR"
                            } else {
                                "${formatExactCount(externalPrs)} external ${if (externalPrs == 1) "PR" else "PRs"}"
                            },
                            onClick = { openExternalUrl("$repoUrl/pulls?q=is%3Apr+is%3Amerged+-author%3ANihilDigit") },
                        )
                    }
                    MetricChip(
                        icon = PortfolioIcons.Download,
                        iconTint = MaterialTheme.colorScheme.tertiary,
                        text = if (locale == AppLocale.ZH) {
                            "${formatExactCount(downloads)} 下载"
                        } else {
                            "${formatExactCount(downloads)} downloads"
                        },
                        onClick = { openExternalUrl("$repoUrl/releases") },
                    )
                }

                GitHubStarButton(stars = stars, url = repoUrl)
            }

            Column(
                modifier = Modifier.widthIn(max = 780.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                summaryParagraphs.forEach { paragraph ->
                    EditorialText(
                        text = paragraph,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            var playingAnimatedSlide by remember { mutableStateOf<Int?>(null) }
            LaunchedEffect(carouselState.currentItem) {
                if (playingAnimatedSlide != null && playingAnimatedSlide != carouselState.currentItem) {
                    playingAnimatedSlide = null
                }
            }

            // Official Material 3 Expressive HorizontalMultiBrowseCarousel using pure Compose ImageBitmap
            // with optical nested corner radius (28dp Surface - 24dp pad -> 20dp largeIncreased).
            // Driven by floating left/right overlay arrows, drag, or clicking the peeking slide.
            val slideBadgeSurface = MaterialTheme.colorScheme.surfaceContainerLow
            val isCompact = sizeClass == PortfolioWidthClass.COMPACT
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(mediaHeight),
            ) {
                if (isCompact) {
                    val pagerState = rememberPagerState(pageCount = { gallery.size })
                    LaunchedEffect(pagerState.currentPage) {
                        if (playingAnimatedSlide != null && playingAnimatedSlide != pagerState.currentPage) {
                            playingAnimatedSlide = null
                        }
                    }
                    HorizontalPager(
                        state = pagerState,
                        pageSpacing = 10.dp,
                        beyondViewportPageCount = 0,
                        modifier = Modifier.fillMaxSize(),
                    ) { idx ->
                        val shot = gallery[idx]
                        val shotUrl = shot.url(locale, dark)
                        val isAnimated = shotUrl.contains("/piko/feed")
                        val isPlayingHere = isAnimated && playingAnimatedSlide == idx
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(MaterialTheme.shapes.largeIncreased)
                                .clickable {
                                    if (isAnimated) {
                                        playingAnimatedSlide = if (isPlayingHere) null else idx
                                    } else {
                                        openDomLightbox(
                                            src = shotUrl,
                                            title = "$title — ${shot.label(locale)}",
                                            closeText = closeText,
                                        )
                                    }
                                },
                        ) {
                            if (isPlayingHere) {
                                NativeMediaImage(
                                    src = shotUrl,
                                    alt = "$title — ${shot.label(locale)}",
                                    cornerRadiusDp = 20,
                                    fitContain = transparentStage,
                                    transparentStage = transparentStage,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            } else {
                                ComposeAvifImage(
                                    src = shotUrl,
                                    alt = "$title — ${shot.label(locale)}",
                                    contentScale = if (transparentStage) ContentScale.Fit else ContentScale.Crop,
                                    transparentStage = transparentStage,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }

                            if (isAnimated && !isPlayingHere) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = Color.Black.copy(alpha = 0.64f),
                                        shadowElevation = 6.dp,
                                        modifier = Modifier.size(56.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = PortfolioIcons.PlayArrow,
                                                contentDescription = if (locale == AppLocale.ZH) "播放动图" else "Play animation",
                                                tint = Color.White,
                                                modifier = Modifier.size(28.dp),
                                            )
                                        }
                                    }
                                }
                            }

                            if (isPlayingHere) {
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Surface(
                                        onClick = { playingAnimatedSlide = null },
                                        shape = CircleShape,
                                        color = Color.Black.copy(alpha = 0.62f),
                                        modifier = Modifier.size(34.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = PortfolioIcons.Pause,
                                                contentDescription = if (locale == AppLocale.ZH) "暂停" else "Pause",
                                                tint = Color.White,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                    }
                                    Surface(
                                        onClick = {
                                            openDomLightbox(
                                                src = shotUrl,
                                                title = "$title — ${shot.label(locale)}",
                                                closeText = closeText,
                                            )
                                        },
                                        shape = CircleShape,
                                        color = Color.Black.copy(alpha = 0.62f),
                                        modifier = Modifier.size(34.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = PortfolioIcons.OpenInFull,
                                                contentDescription = if (locale == AppLocale.ZH) "放大查看" else "Open fullscreen",
                                                tint = Color.White,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                    }
                                }
                            }

                            Surface(
                                shape = CircleShape,
                                color = slideBadgeSurface.copy(alpha = 0.92f),
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(12.dp),
                            ) {
                                EditorialText(
                                    text = shot.label(locale),
                                    style = MaterialTheme.typography.labelMediumEmphasized,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }

                    CarouselFloatingNavButtons(
                        locale = locale,
                        canGoPrev = pagerState.currentPage > 0,
                        canGoNext = pagerState.currentPage < gallery.lastIndex,
                        onPrev = {
                            playingAnimatedSlide = null
                            val prev = (pagerState.currentPage - 1).coerceAtLeast(0)
                            scope.launch { pagerState.animateScrollToPage(prev) }
                        },
                        onNext = {
                            playingAnimatedSlide = null
                            val next = (pagerState.currentPage + 1).coerceAtMost(gallery.lastIndex)
                            scope.launch { pagerState.animateScrollToPage(next) }
                        },
                    )
                } else {
                    HorizontalMultiBrowseCarousel(
                        state = carouselState,
                        preferredItemWidth = itemWidth,
                        itemSpacing = 12.dp,
                        minSmallItemWidth = 64.dp,
                        maxSmallItemWidth = 172.dp,
                        flingBehavior = CarouselDefaults.singleAdvanceFlingBehavior(state = carouselState),
                        modifier = Modifier.fillMaxSize(),
                    ) { idx ->
                        val shot = gallery[idx]
                        val shotUrl = shot.url(locale, dark)
                        val isAnimated = shotUrl.contains("/piko/feed")
                        val isPlayingHere = isAnimated && playingAnimatedSlide == idx
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .maskClip(MaterialTheme.shapes.largeIncreased)
                                .clickable {
                                    if (idx != carouselState.currentItem) {
                                        playingAnimatedSlide = null
                                        scope.launch { carouselState.animateScrollToItem(idx) }
                                    } else if (isAnimated) {
                                        playingAnimatedSlide = if (isPlayingHere) null else idx
                                    } else {
                                        openDomLightbox(
                                            src = shotUrl,
                                            title = "$title — ${shot.label(locale)}",
                                            closeText = closeText,
                                        )
                                    }
                                },
                        ) {
                            if (isPlayingHere) {
                                NativeMediaImage(
                                    src = shotUrl,
                                    alt = "$title — ${shot.label(locale)}",
                                    cornerRadiusDp = 20,
                                    fitContain = transparentStage,
                                    transparentStage = transparentStage,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            } else {
                                ComposeAvifImage(
                                    src = shotUrl,
                                    alt = "$title — ${shot.label(locale)}",
                                    contentScale = if (transparentStage) ContentScale.Fit else ContentScale.Crop,
                                    transparentStage = transparentStage,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }

                            if (isAnimated && !isPlayingHere) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = Color.Black.copy(alpha = 0.64f),
                                        shadowElevation = 6.dp,
                                        modifier = Modifier.size(60.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = PortfolioIcons.PlayArrow,
                                                contentDescription = if (locale == AppLocale.ZH) "播放动图" else "Play animation",
                                                tint = Color.White,
                                                modifier = Modifier.size(30.dp),
                                            )
                                        }
                                    }
                                }
                            }

                            if (isPlayingHere) {
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Surface(
                                        onClick = { playingAnimatedSlide = null },
                                        shape = CircleShape,
                                        color = Color.Black.copy(alpha = 0.62f),
                                        modifier = Modifier.size(34.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = PortfolioIcons.Pause,
                                                contentDescription = if (locale == AppLocale.ZH) "暂停" else "Pause",
                                                tint = Color.White,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                    }
                                    Surface(
                                        onClick = {
                                            openDomLightbox(
                                                src = shotUrl,
                                                title = "$title — ${shot.label(locale)}",
                                                closeText = closeText,
                                            )
                                        },
                                        shape = CircleShape,
                                        color = Color.Black.copy(alpha = 0.62f),
                                        modifier = Modifier.size(34.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = PortfolioIcons.OpenInFull,
                                                contentDescription = if (locale == AppLocale.ZH) "放大查看" else "Open fullscreen",
                                                tint = Color.White,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                    }
                                }
                            }

                            Surface(
                                shape = CircleShape,
                                color = slideBadgeSurface.copy(alpha = 0.92f),
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(12.dp),
                            ) {
                                EditorialText(
                                    text = shot.label(locale),
                                    style = MaterialTheme.typography.labelMediumEmphasized,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                )
                            }
                        }
                    }

                    CarouselFloatingNavButtons(
                        locale = locale,
                        canGoPrev = carouselState.currentItem > 0,
                        canGoNext = carouselState.currentItem < gallery.lastIndex,
                        onPrev = {
                            playingAnimatedSlide = null
                            val prev = (carouselState.currentItem - 1).coerceAtLeast(0)
                            scope.launch { carouselState.animateScrollToItem(prev) }
                        },
                        onNext = {
                            playingAnimatedSlide = null
                            val next = (carouselState.currentItem + 1).coerceAtMost(gallery.lastIndex)
                            scope.launch { carouselState.animateScrollToItem(next) }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun BoxScope.CarouselFloatingNavButtons(
    locale: AppLocale,
    canGoPrev: Boolean,
    canGoNext: Boolean,
    onPrev: () -> Unit,
    onNext: () -> Unit,
) {
    val bg = MaterialTheme.colorScheme.primary.copy(alpha = 0.92f)
    val fg = MaterialTheme.colorScheme.onPrimary
    if (canGoPrev) {
        Surface(
            onClick = onPrev,
            shape = CircleShape,
            color = bg,
            shadowElevation = 4.dp,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 12.dp)
                .size(40.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = PortfolioIcons.ArrowBack,
                    contentDescription = if (locale == AppLocale.ZH) "上一张" else "Previous slide",
                    tint = fg,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
    if (canGoNext) {
        Surface(
            onClick = onNext,
            shape = CircleShape,
            color = bg,
            shadowElevation = 4.dp,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 12.dp)
                .size(40.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = PortfolioIcons.ArrowForward,
                    contentDescription = if (locale == AppLocale.ZH) "下一张" else "Next slide",
                    tint = fg,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun OpenSourceUnifiedSection(
    locale: AppLocale,
    sizeClass: PortfolioWidthClass,
    stats: LiveStats,
    modifier: Modifier = Modifier,
) {
    val dark = LocalIsDarkTheme.current
    val scope = rememberCoroutineScope()
    val gallery = PortfolioContent.animekoGallery
    val carouselState = rememberCarouselState { gallery.size }
    val closeText = if (locale == AppLocale.ZH) "关闭 (Esc)" else "Close (Esc)"

    var showAllPrs by remember { mutableStateOf(false) }
    var sortByDiff by remember { mutableStateOf(false) }
    val sortedPrs = remember(stats.openAniPrs, sortByDiff) {
        if (sortByDiff) {
            stats.openAniPrs.sortedByDescending { it.sortLines }
        } else {
            stats.openAniPrs.sortedByDescending { it.sortTime }
        }
    }
    val visiblePrs = if (showAllPrs) sortedPrs else sortedPrs.take(6)

    val itemWidth = when (sizeClass) {
        PortfolioWidthClass.EXPANDED -> 640.dp
        PortfolioWidthClass.MEDIUM -> 500.dp
        PortfolioWidthClass.COMPACT -> 292.dp
    }
    val mediaHeight = when (sizeClass) {
        PortfolioWidthClass.EXPANDED -> 404.dp
        PortfolioWidthClass.MEDIUM -> 316.dp
        PortfolioWidthClass.COMPACT -> 188.dp
    }

    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = cardSurfaceColor(),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(if (sizeClass == PortfolioWidthClass.COMPACT) 16.dp else 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    itemVerticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "open-ani / animeko",
                        style = MaterialTheme.typography.headlineMediumEmphasized,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(end = 4.dp),
                    )
                    if (sortedPrs.isNotEmpty()) {
                        MetricChip(
                            icon = PortfolioIcons.GitMerge,
                            iconTint = githubDonePurple(),
                            text = if (locale == AppLocale.ZH) {
                                "合入 ${sortedPrs.size} PR"
                            } else {
                                "${sortedPrs.size} merged PRs"
                            },
                            onClick = { openExternalUrl("https://github.com/pulls?q=is%3Apr+org%3Aopen-ani+author%3ANihilDigit+is%3Amerged") },
                        )
                    }
                }

                GitHubStarButton(
                    stars = stats.animekoStars,
                    url = "https://github.com/open-ani/animeko",
                )
            }

            val animekoParagraphs = if (locale == AppLocale.ZH) {
                listOf(
                    "Kotlin Multiplatform 生态中代表性的弹幕追番客户端。作为 open-ani 组织成员合入 44 个 PR，工作主要集中在播放器与桌面平台适配。",
                    "具体涵盖接入 PikPak 云端下载优化播放体验、基于 PTS 连续性过滤贴片广告、以原生 WSOLA 保持倍速人声自然，并在真机上完成 Windows 触控与 ARM64 版本的适配和发布。",
                )
            } else {
                listOf(
                    "A flagship anime client in the Kotlin Multiplatform ecosystem. As an open-ani organization member with 44 merged PRs, the work focuses on player engineering and desktop platform support.",
                    "Includes PikPak cloud download integration for smoother playback, PTS-continuity stream ad filtering, native WSOLA pitch-preserving playback speed, and hardware-verified Windows touch support and ARM64 builds.",
                )
            }
            Column(
                modifier = Modifier.widthIn(max = 780.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                animekoParagraphs.forEach { paragraph ->
                    EditorialText(
                        text = paragraph,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            val slideBadgeSurface = MaterialTheme.colorScheme.surfaceContainerLow
            val isCompact = sizeClass == PortfolioWidthClass.COMPACT
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(mediaHeight),
            ) {
                if (isCompact) {
                    val pagerState = rememberPagerState(pageCount = { gallery.size })
                    HorizontalPager(
                        state = pagerState,
                        pageSpacing = 10.dp,
                        beyondViewportPageCount = 0,
                        modifier = Modifier.fillMaxSize(),
                    ) { idx ->
                        val shot = gallery[idx]
                        val shotUrl = shot.url(locale, dark)
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(MaterialTheme.shapes.largeIncreased)
                                .clickable {
                                    openDomLightbox(
                                        src = shotUrl,
                                        title = "Animeko — ${shot.label(locale)}",
                                        closeText = closeText,
                                    )
                                },
                        ) {
                            ComposeAvifImage(
                                src = shotUrl,
                                alt = "Animeko — ${shot.label(locale)}",
                                contentScale = ContentScale.Crop,
                                transparentStage = false,
                                modifier = Modifier.fillMaxSize(),
                            )
                            Surface(
                                shape = CircleShape,
                                color = slideBadgeSurface.copy(alpha = 0.88f),
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(12.dp),
                            ) {
                                EditorialText(
                                    text = shot.label(locale),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }

                    CarouselFloatingNavButtons(
                        locale = locale,
                        canGoPrev = pagerState.currentPage > 0,
                        canGoNext = pagerState.currentPage < gallery.lastIndex,
                        onPrev = {
                            val prev = (pagerState.currentPage - 1).coerceAtLeast(0)
                            scope.launch { pagerState.animateScrollToPage(prev) }
                        },
                        onNext = {
                            val next = (pagerState.currentPage + 1).coerceAtMost(gallery.lastIndex)
                            scope.launch { pagerState.animateScrollToPage(next) }
                        },
                    )
                } else {
                    HorizontalMultiBrowseCarousel(
                        state = carouselState,
                        preferredItemWidth = itemWidth,
                        itemSpacing = 12.dp,
                        minSmallItemWidth = 64.dp,
                        maxSmallItemWidth = 172.dp,
                        flingBehavior = CarouselDefaults.singleAdvanceFlingBehavior(state = carouselState),
                        modifier = Modifier.fillMaxSize(),
                    ) { idx ->
                        val shot = gallery[idx]
                        val shotUrl = shot.url(locale, dark)
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .maskClip(MaterialTheme.shapes.largeIncreased)
                                .clickable {
                                    if (idx != carouselState.currentItem) {
                                        scope.launch { carouselState.animateScrollToItem(idx) }
                                    } else {
                                        openDomLightbox(
                                            src = shotUrl,
                                            title = "Animeko — ${shot.label(locale)}",
                                            closeText = closeText,
                                        )
                                    }
                                },
                        ) {
                            ComposeAvifImage(
                                src = shotUrl,
                                alt = "Animeko — ${shot.label(locale)}",
                                contentScale = ContentScale.Crop,
                                transparentStage = false,
                                modifier = Modifier.fillMaxSize(),
                            )
                            Surface(
                                shape = CircleShape,
                                color = slideBadgeSurface.copy(alpha = 0.88f),
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(12.dp),
                            ) {
                                EditorialText(
                                    text = shot.label(locale),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }

                    CarouselFloatingNavButtons(
                        locale = locale,
                        canGoPrev = carouselState.currentItem > 0,
                        canGoNext = carouselState.currentItem < gallery.lastIndex,
                        onPrev = {
                            val prev = (carouselState.currentItem - 1).coerceAtLeast(0)
                            scope.launch { carouselState.animateScrollToItem(prev) }
                        },
                        onNext = {
                            val next = (carouselState.currentItem + 1).coerceAtMost(gallery.lastIndex)
                            scope.launch { carouselState.animateScrollToItem(next) }
                        },
                    )
                }
            }

            if (sortedPrs.isNotEmpty()) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    itemVerticalAlignment = Alignment.CenterVertically,
                ) {
                    EditorialText(
                        text = if (locale == AppLocale.ZH) "合入记录" else "Merged pull requests",
                        style = MaterialTheme.typography.titleSmallEmphasized,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    ConnectedTabPills(
                        labels = if (locale == AppLocale.ZH) listOf("按改动量", "按时间") else listOf("Largest diff", "Recent"),
                        selectedIndex = if (sortByDiff) 0 else 1,
                        uniformCorners = isCompact,
                        onSelect = { sortByDiff = (it == 0) },
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    visiblePrs.forEachIndexed { idx, item ->
                        SegmentedPrItem(
                            item = item,
                            index = idx,
                            count = visiblePrs.size,
                            uniformCorners = isCompact,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        )
                    }
                }

                if (sortedPrs.size > 6) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.CenterEnd,
                    ) {
                        Surface(
                            onClick = { showAllPrs = !showAllPrs },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.height(36.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                EditorialText(
                                    text = if (showAllPrs) {
                                        if (locale == AppLocale.ZH) "收起" else "Show less"
                                    } else {
                                        if (locale == AppLocale.ZH) "展开全部 ${sortedPrs.size} 条 PR" else "Show all ${sortedPrs.size} PRs"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SegmentedPrItem(
    item: ContributionItem,
    index: Int,
    count: Int,
    uniformCorners: Boolean,
    containerColor: Color = cardSurfaceColor(),
) {
    val primaryHref = item.links.firstOrNull()?.href
    SegmentedListItem(
        onClick = { primaryHref?.let { openExternalUrl(it) } },
        // Asymmetric end caps require a separate Skia path shader on first scroll.
        shapes = if (uniformCorners) {
            ListItemDefaults.segmentedShapes(1, 3)
        } else {
            ListItemDefaults.segmentedShapes(index, count)
        },
        colors = ListItemDefaults.segmentedColors(
            containerColor = containerColor,
        ),
        leadingContent = {
            Icon(
                imageVector = PortfolioIcons.GitMerge,
                contentDescription = null,
                tint = githubDonePurple(),
                modifier = Modifier.size(16.dp),
            )
        },
        content = {
            Text(
                text = item.label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        },
        supportingContent = if (item.diffstat.isNotBlank() || !item.date.isNullOrBlank()) {
            {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (item.diffstat.isNotBlank()) {
                        DiffstatText(item.diffstat)
                    }
                    if (!item.date.isNullOrBlank()) {
                        Text(
                            text = item.date,
                            style = MaterialTheme.typography.labelSmall.tabular,
                            fontFamily = LocalMonoFontFamily.current,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            null
        },
        trailingContent = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item.links.forEach { link ->
                    PrLinkPill(link)
                }
            }
        },
    )
}

@Composable
private fun PrLinkPill(link: PrLink) {
    Surface(
        onClick = { openExternalUrl(link.href) },
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.height(28.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = link.label,
                style = MaterialTheme.typography.labelMedium.tabular,
                fontFamily = LocalMonoFontFamily.current,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Icon(
                imageVector = PortfolioIcons.ArrowOutward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(11.dp),
            )
        }
    }
}

@Composable
private fun CaseStudyPairSection(
    locale: AppLocale,
    isMultiColumn: Boolean,
    onOpenTongXing: () -> Unit,
    onOpenAnvil: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = cardSurfaceColor(),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(if (isMultiColumn) 24.dp else 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            EditorialText(
                text = if (locale == AppLocale.ZH) "研究与竞赛" else "Research & Awards",
                style = MaterialTheme.typography.headlineMediumEmphasized,
                color = MaterialTheme.colorScheme.onSurface,
            )

            val tongXingTitle = if (locale == AppLocale.ZH) "同行（TongXing）" else "TongXing"
            val tongXingMeta = if (locale == AppLocale.ZH) {
                "中国大学生计算机设计大赛全国二等奖"
            } else {
                "Chinese Collegiate Computing Competition 2nd Prize"
            }
            val tongXingHighlight = if (locale == AppLocale.ZH) {
                "单部手机 15 Hz 离线避障与端侧 1.7B 语音 Agent"
            } else {
                "15 Hz offline obstacle warning and on-device 1.7B voice Agent"
            }
            val tongXingSummary = if (locale == AppLocale.ZH) {
                "无需专用穿戴硬件，在普通手机上离线并行运行视觉避障与本地语音助理；通过面向意图收拢工具暴露面与分层管理上下文，降低 1.7B 小模型的认知负荷，稳定闭环导航、打车与查票任务。"
            } else {
                "Runs real-time obstacle warning and a local voice agent on one standard phone; lowers 1.7B model cognitive load via intent-level tool convergence and layered context reuse to close navigation, ride-hailing, and rail tasks."
            }
            val anvilMeta = if (locale == AppLocale.ZH) "独立一作 arXiv:2603.26835" else "Sole-author arXiv:2603.26835"
            val anvilHighlight = if (locale == AppLocale.ZH) {
                "复用解码器运动矢量的手机 NPU 1080p60 实时补帧"
            } else {
                "Real-time 1080p60 mobile NPU interpolation via decoder motion vectors"
            }
            val anvilSummary = if (locale == AppLocale.ZH) {
                "避开移动端 NPU 不擅长的光流估计网络，在修改版 mpv-android 与骁龙手机上实现 1080p 实时 30 转 60 帧播放。"
            } else {
                "Bypasses mobile-unfriendly optical flow to achieve live 1080p 30-to-60 fps playback on Snapdragon inside mpv-android."
            }
            val actionLabel = if (locale == AppLocale.ZH) "查看详情" else "Read case study"

            if (isMultiColumn) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    CaseStudyCard(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        equalHeight = true,
                        title = tongXingTitle,
                        meta = tongXingMeta,
                        highlight = tongXingHighlight,
                        summary = tongXingSummary,
                        posterSrc = "/tongxing/posters/street.jpg",
                        actionLabel = actionLabel,
                        onClick = onOpenTongXing,
                    )
                    CaseStudyCard(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        equalHeight = true,
                        title = "ANVIL",
                        meta = anvilMeta,
                        highlight = anvilHighlight,
                        summary = anvilSummary,
                        posterSrc = "/anvil/figures/qualitative.jpg",
                        actionLabel = actionLabel,
                        onClick = onOpenAnvil,
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    CaseStudyCard(
                        modifier = Modifier.fillMaxWidth(),
                        title = tongXingTitle,
                        meta = tongXingMeta,
                        highlight = tongXingHighlight,
                        summary = tongXingSummary,
                        posterSrc = "/tongxing/posters/street.jpg",
                        actionLabel = actionLabel,
                        onClick = onOpenTongXing,
                    )
                    CaseStudyCard(
                        modifier = Modifier.fillMaxWidth(),
                        title = "ANVIL",
                        meta = anvilMeta,
                        highlight = anvilHighlight,
                        summary = anvilSummary,
                        posterSrc = "/anvil/figures/qualitative.jpg",
                        actionLabel = actionLabel,
                        onClick = onOpenAnvil,
                    )
                }
            }
        }
    }
}

@Composable
private fun CaseStudyCard(
    modifier: Modifier,
    equalHeight: Boolean = false,
    title: String,
    meta: String,
    highlight: String,
    summary: String,
    posterSrc: String,
    actionLabel: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.largeIncreased,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        modifier = modifier,
    ) {
        val outerColMod = if (equalHeight) {
            Modifier.fillMaxWidth().fillMaxHeight().padding(12.dp)
        } else {
            Modifier.fillMaxWidth().padding(12.dp)
        }
        Column(
            modifier = outerColMod,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            ComposeAvifImage(
                src = if (equalHeight) posterSrc else posterSrc.removeSuffix(".jpg") + ".800.webp",
                alt = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (equalHeight) 220.dp else 196.dp)
                    .clip(MaterialTheme.shapes.large),
            )

            val contentColMod = if (equalHeight) {
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            } else {
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            }
            Column(
                modifier = contentColMod,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    EditorialText(
                        text = title,
                        style = MaterialTheme.typography.titleLargeEmphasized,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    EditorialText(
                        text = meta,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                }

                EditorialText(
                    text = highlight,
                    style = MaterialTheme.typography.titleSmallEmphasized,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                EditorialText(
                    text = summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                if (equalHeight) {
                    Spacer(modifier = Modifier.weight(1f))
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 2.dp),
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    Surface(
                        onClick = onClick,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.height(36.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            EditorialText(
                                text = actionLabel,
                                style = MaterialTheme.typography.labelLargeEmphasized,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Icon(
                                imageVector = PortfolioIcons.ArrowForward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

