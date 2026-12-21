@file:OptIn(
    androidx.compose.foundation.layout.ExperimentalLayoutApi::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package dev.nihildigit.portfolio.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.nihildigit.portfolio.AppLocale
import dev.nihildigit.portfolio.AppRoute
import dev.nihildigit.portfolio.ComposeAvifImage
import dev.nihildigit.portfolio.audio.synthesizeOutsideTheWallWav
import dev.nihildigit.portfolio.data.PortfolioContent
import dev.nihildigit.portfolio.openExternalUrl
import dev.nihildigit.portfolio.playWavBytes
import dev.nihildigit.portfolio.stopEasterEggAudio
import dev.nihildigit.portfolio.theme.EditorialText
import dev.nihildigit.portfolio.theme.LocalIsDarkTheme
import dev.nihildigit.portfolio.theme.LocalMonoFontFamily
import dev.nihildigit.portfolio.theme.tabular
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

private data class WallChantStamp(
    val id: Int,
    val offset: Offset,
    val step: Int,
)

private const val WALL_SMASH_HITS = 3
private const val OUTSIDE_THE_WALL_VIDEO_URL = "https://www.bilibili.com/video/BV1gxSpBBEu6/"

/**
 * Full-bleed Pink Floyd "The Wall" About page:
 * - Edge-to-edge running-bond white masonry filling the entire right island (sharp 1dp bricks,
 *   4dp mortar joints, alternating half-brick end-caps, plus top/bottom architectural courses).
 * - Tapping anywhere on the wall 5 times stamps "The Trial" crescendo ("Tear down the wall!") at
 *   the exact tap coordinates with opaque stencil badges.
 * - On tap 5, every brick in the wall tumbles away with gravity & spin to expose the open space
 *   behind the wall and plays Bars 1–8 of "Outside the Wall" (synthesized from the 1979 C Major 6/8 score).
 * - Rebuilding takes 3 clicks (Another Brick in the Wall Pt. 1 -> Pt. 2 -> Pt. 3) from a bottom
 *   floating bar that is never occluded by rebuilt courses.
 */
@Composable
fun AboutPage(
    locale: AppLocale,
    emailCopied: Boolean,
    onCopyEmail: () -> Unit,
    onNavigate: (AppRoute) -> Unit,
) {
    val dark = LocalIsDarkTheme.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    var hitCount by remember { mutableIntStateOf(0) }
    var wallFallen by remember { mutableStateOf(false) }
    // 0 = fully down, 1 = Pt.1 (bottom courses), 2 = Pt.2 (middle courses), 3 = Pt.3 (top courses / intact)
    var rebuiltCourses by remember { mutableIntStateOf(3) }
    val stamps = remember { mutableStateListOf<WallChantStamp>() }
    val collapseAnim = remember { Animatable(0f) }
    val wallShake = remember { Animatable(0f) }
    var hammerDragOffset by remember { mutableStateOf(Offset.Zero) }
    var isDraggingHammer by remember { mutableStateOf(false) }
    var hammerRestCenter by remember { mutableStateOf(Offset.Zero) }

    DisposableEffect(Unit) {
        onDispose { stopEasterEggAudio() }
    }

    val brickFill = if (dark) Color(0xFF1D232B) else Color(0xFFFFFFFF)
    val blankBrickFill = if (dark) Color(0xFF1A2027) else Color(0xFFFAFBFD)
    val mortarBg = if (dark) Color(0xFF101419) else Color(0xFFDCE3EC)
    val openSpaceBg = if (dark) MaterialTheme.colorScheme.surfaceContainerLow else MaterialTheme.colorScheme.surfaceContainerLowest
    val mortarStroke = if (dark) Color(0xFF2B333E) else Color(0xFFCFD8E3)
    val brickShape = RoundedCornerShape(1.dp)
    val brickBorder = BorderStroke(1.dp, mortarStroke)

    val topProgress by animateFloatAsState(
        targetValue = if (!wallFallen || rebuiltCourses >= 3) 1f else 0f,
        animationSpec = tween(460, easing = FastOutSlowInEasing),
        label = "wallTop",
    )
    val midProgress by animateFloatAsState(
        targetValue = if (!wallFallen || rebuiltCourses >= 2) 1f else 0f,
        animationSpec = tween(460, easing = FastOutSlowInEasing),
        label = "wallMid",
    )
    val botProgress by animateFloatAsState(
        targetValue = if (!wallFallen || rebuiltCourses >= 1) 1f else 0f,
        animationSpec = tween(460, easing = FastOutSlowInEasing),
        label = "wallBot",
    )

    val isRebuilding = wallFallen && rebuiltCourses > 0
    val fallT = collapseAnim.value

    fun Modifier.brickMotion(
        courseVisible: Float,
        driftX: Float,
        rotDeg: Float,
        rowDelay: Float,
    ): Modifier = this.graphicsLayer {
        if (wallFallen && rebuiltCourses == 0) {
            val localP = ((fallT - rowDelay) / (1f - rowDelay).coerceAtLeast(0.1f)).coerceIn(0f, 1f)
            translationY = localP * localP * 680f
            translationX = localP * driftX
            rotationZ = localP * rotDeg
            alpha = (1f - localP * 1.12f).coerceIn(0f, 1f)
        } else {
            translationY = (1f - courseVisible) * -44f
            alpha = courseVisible
        }
    }

    val mortarAlpha = when {
        wallFallen && rebuiltCourses == 0 -> (1f - fallT).coerceIn(0f, 1f)
        wallFallen -> (rebuiltCourses / 3f) * 0.95f
        else -> 1f
    }

    val islandMinHeight = LocalIslandMinHeight.current

    val rolesContent: @Composable ColumnScope.() -> Unit = {
        EditorialText(
            text = if (locale == AppLocale.ZH) "寻找哪些方向的工作？" else "What roles are sought?",
            style = MaterialTheme.typography.titleSmallEmphasized,
            color = MaterialTheme.colorScheme.primary,
        )
        EditorialText(
            text = if (locale == AppLocale.ZH) {
                "2027 届本科生，已完成全部课程，可即刻实习或全职到岗。关注软件工程、跨端客户端与 AI 应用工程方向，地点不限，支持远程。"
            } else {
                "Class of 2027 undergraduate with coursework completed and immediate availability. Open to internships and full-time roles in software engineering, cross-platform clients, and AI application engineering, anywhere or remote."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }

    val approachContent: @Composable ColumnScope.() -> Unit = {
        EditorialText(
            text = if (locale == AppLocale.ZH) "如何推进项目？" else "How are projects built?",
            style = MaterialTheme.typography.titleSmallEmphasized,
            color = MaterialTheme.colorScheme.primary,
        )
        EditorialText(
            text = if (locale == AppLocale.ZH) {
                "从具体使用场景出发确定产品形态，借助 Coding Agent 快速验证原型并推进实现，在长期维护与开源代码评审中沉淀工程经验。"
            } else {
                "Shaping product direction from concrete usage, using Coding Agents to validate prototypes and ship implementations, and refining engineering judgment through long-term maintenance and open-source review."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }

    val strengthsContent: @Composable ColumnScope.() -> Unit = {
        EditorialText(
            text = if (locale == AppLocale.ZH) "优势与不足？" else "Strengths and gaps?",
            style = MaterialTheme.typography.titleSmallEmphasized,
            color = MaterialTheme.colorScheme.primary,
        )
        EditorialText(
            text = if (locale == AppLocale.ZH) {
                "能够借助 AI 快速切入陌生技术栈，把想法做成真实可用的软件，实践覆盖跨端应用、开发工具与端侧推理。但实际工程经验尚浅，对底层原理的理解还不够透彻，正在长期维护与开源协作中认真积累。"
            } else {
                "Able to ramp into unfamiliar stacks quickly with AI and turn ideas into working software across cross-platform apps, developer tooling, and on-device inference. Still early in engineering depth and systems fundamentals, building both steadily through ongoing maintenance and open-source collaboration."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }

    val educationContent: @Composable ColumnScope.() -> Unit = {
        EditorialText(
            text = if (locale == AppLocale.ZH) "教育经历" else "Education",
            style = MaterialTheme.typography.titleSmallEmphasized,
            color = MaterialTheme.colorScheme.primary,
        )
        EditorialText(
            text = if (locale == AppLocale.ZH) {
                "华北理工大学\n智能科学与技术（理学学士）"
            } else {
                "North China University of Science and Technology\nB.S. Intelligence Science & Technology"
            },
            style = MaterialTheme.typography.bodyMediumEmphasized,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = "2023.09 – 2027.06",
            style = MaterialTheme.typography.labelMedium.tabular,
            fontFamily = LocalMonoFontFamily.current,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

    val englishContent: @Composable ColumnScope.() -> Unit = {
        EditorialText(
            text = if (locale == AppLocale.ZH) "英语" else "English",
            style = MaterialTheme.typography.titleSmallEmphasized,
            color = MaterialTheme.colorScheme.primary,
        )
        EditorialText(
            text = if (locale == AppLocale.ZH) "大学英语六级" else "College English Test Band 6",
            style = MaterialTheme.typography.bodyMediumEmphasized,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = "545",
            style = MaterialTheme.typography.titleMediumEmphasized.tabular,
            fontFamily = LocalMonoFontFamily.current,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

    val awardsContent: @Composable ColumnScope.() -> Unit = {
        EditorialText(
            text = if (locale == AppLocale.ZH) "竞赛奖项" else "Awards",
            style = MaterialTheme.typography.titleSmallEmphasized,
            color = MaterialTheme.colorScheme.primary,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            EditorialText(
                text = if (locale == AppLocale.ZH) {
                    "2026 中国大学生计算机设计大赛全国二等奖（项目负责人）"
                } else {
                    "2026 Chinese Collegiate Computing Competition, National 2nd Prize (Lead)"
                },
                style = MaterialTheme.typography.bodyMediumEmphasized,
                color = MaterialTheme.colorScheme.onSurface,
            )
            SubtleExternalLink(
                label = if (locale == AppLocale.ZH) "证书 PDF" else "Cert",
                onClick = { openExternalUrl("/tongxing/4c2026-certificate.pdf") },
            )
        }
        EditorialText(
            text = if (locale == AppLocale.ZH) "2024 亚太大学生数学建模竞赛二等奖" else "2024 APMCM Second Prize",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

    val papersContent: @Composable ColumnScope.() -> Unit = {
        EditorialText(
            text = if (locale == AppLocale.ZH) "论文" else "Papers",
            style = MaterialTheme.typography.titleSmallEmphasized,
            color = MaterialTheme.colorScheme.primary,
        )
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "ANVIL: Accelerator-Native Video Interpolation via Codec Motion Vector Priors",
                style = MaterialTheme.typography.bodyMediumEmphasized,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.clickable { onNavigate(AppRoute.ANVIL) },
            )
            EditorialText(
                text = if (locale == AppLocale.ZH) {
                    "Shibo Liu，独立一作预印本，arXiv:2603.26835，2026"
                } else {
                    "Shibo Liu, sole-author preprint, arXiv:2603.26835, 2026"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "RAFNet: A Relation-Aware Adaptive Fusion Network for Dense Classroom Student Behavior Recognition",
                style = MaterialTheme.typography.bodyMediumEmphasized,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.clickable { openExternalUrl("https://github.com/NihilDigit/RAFNet") },
            )
            EditorialText(
                text = if (locale == AppLocale.ZH) {
                    "第三作者，在投 The Visual Computer，2026"
                } else {
                    "3rd author, under review at The Visual Computer, 2026"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

    @Composable
    fun ColumnScope.contactContent(equalHeight: Boolean) {
        EditorialText(
            text = if (locale == AppLocale.ZH) "联系与简历" else "Contact & Resume",
            style = MaterialTheme.typography.titleSmallEmphasized,
            color = MaterialTheme.colorScheme.primary,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                onClick = onCopyEmail,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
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
                        tint = if (emailCopied) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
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
                        tint = if (emailCopied) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(13.dp),
                    )
                }
            }

            ContactLinkPill(
                label = "GitHub",
                onClick = { openExternalUrl(PortfolioContent.GITHUB_URL) },
            )
            ContactLinkPill(
                label = "Telegram",
                onClick = { openExternalUrl(PortfolioContent.TELEGRAM_URL) },
            )
        }

        if (equalHeight) {
            Spacer(modifier = Modifier.weight(1f))
        } else {
            Spacer(modifier = Modifier.height(4.dp))
        }

        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.CenterEnd,
        ) {
            Button(
                onClick = {
                    openExternalUrl(if (locale == AppLocale.ZH) "/Shibo_Liu_CV_zh.pdf" else "/Shibo_Liu_CV.pdf")
                },
                shape = CircleShape,
                contentPadding = PaddingValues(horizontal = 16.dp),
                modifier = Modifier.height(36.dp),
            ) {
                EditorialText(
                    text = if (locale == AppLocale.ZH) "简历 PDF" else "Resume PDF",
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

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val isCompactWall = maxWidth < 760.dp
        val pinToViewport = !isCompactWall && islandMinHeight >= 560.dp
        val wallBoxHeightMod = if (pinToViewport) {
            Modifier.height(islandMinHeight).clipToBounds()
        } else {
            Modifier.heightIn(min = islandMinHeight)
        }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .then(wallBoxHeightMod)
            .background(openSpaceBg)
            .background(mortarBg.copy(alpha = mortarAlpha)),
    ) {
        // Full-bleed running-bond brick wall (responsive: 1-col running bond on mobile, 4-col on desktop)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (pinToViewport) {
                        Modifier.wrapContentHeight(align = Alignment.Top, unbounded = true)
                    } else {
                        Modifier
                    },
                )
                .graphicsLayer { translationX = wallShake.value },
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (isCompactWall) {
                // Mobile Course 0: compact staggered header bricks (gives top-right hammer a clean perch)
                Row(
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    BlankBrick(blankBrickFill, brickBorder, brickShape, Modifier.weight(0.65f).fillMaxHeight().brickMotion(topProgress, -42f, -8f, 0.30f))
                    BlankBrick(blankBrickFill, brickBorder, brickShape, Modifier.weight(1.0f).fillMaxHeight().brickMotion(topProgress, 12f, 4f, 0.29f))
                    BlankBrick(blankBrickFill, brickBorder, brickShape, Modifier.weight(0.75f).fillMaxHeight().brickMotion(topProgress, 46f, 9f, 0.31f))
                }

                // Mobile Course 1: Roles + right running-bond half-cap
                Row(
                    modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    WallBrickCard(brickFill, brickBorder, brickShape, Modifier.weight(1f).fillMaxHeight().brickMotion(topProgress, -36f, -7f, 0.24f), content = rolesContent)
                    BlankBrick(blankBrickFill, brickBorder, brickShape, Modifier.width(18.dp).fillMaxHeight().brickMotion(topProgress, 48f, 9f, 0.25f))
                }

                // Mobile Course 2: left half-cap + Approach
                Row(
                    modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    BlankBrick(blankBrickFill, brickBorder, brickShape, Modifier.width(18.dp).fillMaxHeight().brickMotion(topProgress, -48f, -9f, 0.21f))
                    WallBrickCard(brickFill, brickBorder, brickShape, Modifier.weight(1f).fillMaxHeight().brickMotion(topProgress, 34f, 6.5f, 0.22f), content = approachContent)
                }

                // Mobile Course 3: Strengths + right half-cap
                Row(
                    modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    WallBrickCard(brickFill, brickBorder, brickShape, Modifier.weight(1f).fillMaxHeight().brickMotion(topProgress, -38f, -7.5f, 0.19f), content = strengthsContent)
                    BlankBrick(blankBrickFill, brickBorder, brickShape, Modifier.width(18.dp).fillMaxHeight().brickMotion(topProgress, 50f, 10f, 0.20f))
                }

                // Mobile Course 4: Education + English side-by-side (both compact)
                Row(
                    modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    WallBrickCard(brickFill, brickBorder, brickShape, Modifier.weight(1.45f).fillMaxHeight().brickMotion(midProgress, -36f, -7f, 0.14f), content = educationContent)
                    WallBrickCard(brickFill, brickBorder, brickShape, Modifier.weight(0.85f).fillMaxHeight().brickMotion(midProgress, 40f, 8f, 0.15f), content = englishContent)
                }

                // Mobile Course 5: left half-cap + Awards
                Row(
                    modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    BlankBrick(blankBrickFill, brickBorder, brickShape, Modifier.width(18.dp).fillMaxHeight().brickMotion(midProgress, -50f, -10f, 0.11f))
                    WallBrickCard(brickFill, brickBorder, brickShape, Modifier.weight(1f).fillMaxHeight().brickMotion(midProgress, 36f, 7f, 0.12f), content = awardsContent)
                }

                // Mobile Course 6: Papers + right half-cap
                Row(
                    modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    WallBrickCard(brickFill, brickBorder, brickShape, Modifier.weight(1f).fillMaxHeight().brickMotion(botProgress, -40f, -8f, 0.06f), content = papersContent)
                    BlankBrick(blankBrickFill, brickBorder, brickShape, Modifier.width(18.dp).fillMaxHeight().brickMotion(botProgress, 52f, 11f, 0.07f))
                }

                // Mobile Course 7: left half-cap + Contact & Resume
                Row(
                    modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    BlankBrick(blankBrickFill, brickBorder, brickShape, Modifier.width(18.dp).fillMaxHeight().brickMotion(botProgress, -52f, -11f, 0.03f))
                    WallBrickCard(brickFill, brickBorder, brickShape, Modifier.weight(1f).fillMaxHeight().brickMotion(botProgress, 34f, 7f, 0.04f)) {
                        contactContent(equalHeight = false)
                    }
                }

                // Mobile bottom foundation bricks
                Row(
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    BlankBrick(blankBrickFill, brickBorder, brickShape, Modifier.weight(0.75f).fillMaxHeight().brickMotion(botProgress, -54f, -11f, 0.0f))
                    BlankBrick(blankBrickFill, brickBorder, brickShape, Modifier.weight(1.0f).fillMaxHeight().brickMotion(botProgress, 10f, 5f, 0.01f))
                    BlankBrick(blankBrickFill, brickBorder, brickShape, Modifier.weight(0.65f).fillMaxHeight().brickMotion(botProgress, 54f, 11f, 0.01f))
                }
            } else {
            // Course 0a (Top cropped bleed row, Pt. 3): 4 staggered blank white bricks
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                BlankBrick(blankBrickFill, brickBorder, brickShape, Modifier.weight(0.90f).fillMaxHeight().brickMotion(topProgress, -46f, -9f, 0.31f))
                BlankBrick(blankBrickFill, brickBorder, brickShape, Modifier.weight(1f).fillMaxHeight().brickMotion(topProgress, -18f, -5f, 0.30f))
                BlankBrick(blankBrickFill, brickBorder, brickShape, Modifier.weight(1f).fillMaxHeight().brickMotion(topProgress, 22f, 6f, 0.30f))
                BlankBrick(blankBrickFill, brickBorder, brickShape, Modifier.weight(0.50f).fillMaxHeight().brickMotion(topProgress, 50f, 10f, 0.32f))
            }

            // Course 0b (Top full blank row, Pt. 3): 4 staggered blank white bricks — balances wall vertically
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(76.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                BlankBrick(blankBrickFill, brickBorder, brickShape, Modifier.weight(0.55f).fillMaxHeight().brickMotion(topProgress, -42f, -8f, 0.29f))
                BlankBrick(blankBrickFill, brickBorder, brickShape, Modifier.weight(1f).fillMaxHeight().brickMotion(topProgress, -16f, -4f, 0.28f))
                BlankBrick(blankBrickFill, brickBorder, brickShape, Modifier.weight(1f).fillMaxHeight().brickMotion(topProgress, 20f, 5f, 0.28f))
                BlankBrick(blankBrickFill, brickBorder, brickShape, Modifier.weight(0.75f).fillMaxHeight().brickMotion(topProgress, 48f, 9f, 0.30f))
            }

            // Course 1 (Pt. 3): [Q1: Roles] | [Q2: Approach] | [Q3: Strengths & Gaps] | [End cap]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                WallBrickCard(
                    fill = brickFill,
                    border = brickBorder,
                    shape = brickShape,
                    modifier = Modifier
                        .weight(0.95f)
                        .fillMaxHeight()
                        .brickMotion(topProgress, driftX = -44f, rotDeg = -8f, rowDelay = 0.20f),
                    content = rolesContent,
                )

                WallBrickCard(
                    fill = brickFill,
                    border = brickBorder,
                    shape = brickShape,
                    modifier = Modifier
                        .weight(1.0f)
                        .fillMaxHeight()
                        .brickMotion(topProgress, driftX = 8f, rotDeg = 4f, rowDelay = 0.22f),
                    content = approachContent,
                )

                WallBrickCard(
                    fill = brickFill,
                    border = brickBorder,
                    shape = brickShape,
                    modifier = Modifier
                        .weight(1.0f)
                        .fillMaxHeight()
                        .brickMotion(topProgress, driftX = 42f, rotDeg = 8.5f, rowDelay = 0.24f),
                    content = strengthsContent,
                )

                BlankBrick(blankBrickFill, brickBorder, brickShape, Modifier.weight(0.28f).fillMaxHeight().brickMotion(topProgress, 58f, 11f, 0.25f))
            }

            // Course 2 (Pt. 2): [Half cap] | [Education] | [English / CET-6] | [Awards]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                BlankBrick(blankBrickFill, brickBorder, brickShape, Modifier.weight(0.32f).fillMaxHeight().brickMotion(midProgress, -58f, -11f, 0.13f))

                WallBrickCard(
                    fill = brickFill,
                    border = brickBorder,
                    shape = brickShape,
                    modifier = Modifier
                        .weight(0.88f)
                        .fillMaxHeight()
                        .brickMotion(midProgress, driftX = -32f, rotDeg = -7.5f, rowDelay = 0.14f),
                    content = educationContent,
                )

                WallBrickCard(
                    fill = brickFill,
                    border = brickBorder,
                    shape = brickShape,
                    modifier = Modifier
                        .weight(0.75f)
                        .fillMaxHeight()
                        .brickMotion(midProgress, driftX = 12f, rotDeg = 4.5f, rowDelay = 0.16f),
                    content = englishContent,
                )

                WallBrickCard(
                    fill = brickFill,
                    border = brickBorder,
                    shape = brickShape,
                    modifier = Modifier
                        .weight(1.05f)
                        .fillMaxHeight()
                        .brickMotion(midProgress, driftX = 48f, rotDeg = 9f, rowDelay = 0.18f),
                    content = awardsContent,
                )
            }

            // Course 3 (Pt. 1): [Papers (ANVIL + RAFNet)] | [Contact & Resume] | [End cap]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                WallBrickCard(
                    fill = brickFill,
                    border = brickBorder,
                    shape = brickShape,
                    modifier = Modifier
                        .weight(1.35f)
                        .fillMaxHeight()
                        .brickMotion(botProgress, driftX = -42f, rotDeg = -8f, rowDelay = 0.05f),
                    content = papersContent,
                )

                WallBrickCard(
                    fill = brickFill,
                    border = brickBorder,
                    shape = brickShape,
                    modifier = Modifier
                        .weight(1.53f)
                        .fillMaxHeight()
                        .brickMotion(botProgress, driftX = 24f, rotDeg = 6.5f, rowDelay = 0.06f),
                ) {
                    contactContent(equalHeight = true)
                }

                BlankBrick(blankBrickFill, brickBorder, brickShape, Modifier.weight(0.24f).fillMaxHeight().brickMotion(botProgress, 64f, 12f, 0.08f))
            }

            // Course 4 (Bottom foundation row, Pt. 1): 4 staggered blank white bricks
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                BlankBrick(blankBrickFill, brickBorder, brickShape, Modifier.weight(0.45f).fillMaxHeight().brickMotion(botProgress, -58f, -12f, 0.0f))
                BlankBrick(blankBrickFill, brickBorder, brickShape, Modifier.weight(1.0f).fillMaxHeight().brickMotion(botProgress, -20f, -6f, 0.01f))
                BlankBrick(blankBrickFill, brickBorder, brickShape, Modifier.weight(1.0f).fillMaxHeight().brickMotion(botProgress, 24f, 7f, 0.02f))
                BlankBrick(blankBrickFill, brickBorder, brickShape, Modifier.weight(0.95f).fillMaxHeight().brickMotion(botProgress, 58f, 12f, 0.02f))
            }

            // Course 5 (Second foundation row so wall always bleeds past bottom edge on tall screens)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                BlankBrick(blankBrickFill, brickBorder, brickShape, Modifier.weight(0.90f).fillMaxHeight().brickMotion(botProgress, -56f, -12f, 0.0f))
                BlankBrick(blankBrickFill, brickBorder, brickShape, Modifier.weight(1.0f).fillMaxHeight().brickMotion(botProgress, -16f, -6f, 0.0f))
                BlankBrick(blankBrickFill, brickBorder, brickShape, Modifier.weight(1.0f).fillMaxHeight().brickMotion(botProgress, 22f, 7f, 0.01f))
                BlankBrick(blankBrickFill, brickBorder, brickShape, Modifier.weight(0.50f).fillMaxHeight().brickMotion(botProgress, 60f, 13f, 0.01f))
            }

            // Course 6 (Full-height foundation row)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                BlankBrick(blankBrickFill, brickBorder, brickShape, Modifier.weight(0.50f).fillMaxHeight().brickMotion(botProgress, -62f, -13f, 0.0f))
                BlankBrick(blankBrickFill, brickBorder, brickShape, Modifier.weight(1.0f).fillMaxHeight().brickMotion(botProgress, -22f, -7f, 0.0f))
                BlankBrick(blankBrickFill, brickBorder, brickShape, Modifier.weight(1.0f).fillMaxHeight().brickMotion(botProgress, 26f, 8f, 0.01f))
                BlankBrick(blankBrickFill, brickBorder, brickShape, Modifier.weight(0.90f).fillMaxHeight().brickMotion(botProgress, 58f, 13f, 0.01f))
            }

            // Course 7 (Bleed course extending flush to bottom island clip — infinite wall feel)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                BlankBrick(blankBrickFill, brickBorder, brickShape, Modifier.weight(0.85f).fillMaxHeight().brickMotion(botProgress, -58f, -12f, 0.0f))
                BlankBrick(blankBrickFill, brickBorder, brickShape, Modifier.weight(1.0f).fillMaxHeight().brickMotion(botProgress, -18f, -6f, 0.0f))
                BlankBrick(blankBrickFill, brickBorder, brickShape, Modifier.weight(1.0f).fillMaxHeight().brickMotion(botProgress, 24f, 7f, 0.01f))
                BlankBrick(blankBrickFill, brickBorder, brickShape, Modifier.weight(0.55f).fillMaxHeight().brickMotion(botProgress, 62f, 13f, 0.01f))
            }
            }
        }

        // Draggable Pink Floyd hammer resting quietly on the top-right blank brick.
        // pointerInput MUST stay on the un-offset anchor Box so dragAmount never feeds back into its own offset.
        if (!wallFallen) {
            val minSmashDistancePx = with(density) { 42.dp.toPx() }
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = if (isCompactWall) 4.dp else 68.dp, end = if (isCompactWall) 12.dp else 24.dp)
                    .size(44.dp)
                    .onGloballyPositioned { coords ->
                        val pos = coords.positionInParent()
                        hammerRestCenter = Offset(
                            pos.x + coords.size.width * 0.5f,
                            pos.y + coords.size.height * 0.5f,
                        )
                    }
                    .pointerInput(wallFallen) {
                        detectDragGestures(
                            onDragStart = { isDraggingHammer = true },
                            onDragCancel = {
                                isDraggingHammer = false
                                hammerDragOffset = Offset.Zero
                            },
                            onDragEnd = {
                                val drop = hammerDragOffset
                                isDraggingHammer = false
                                hammerDragOffset = Offset.Zero
                                if (hypot(drop.x, drop.y) >= minSmashDistancePx && !wallFallen) {
                                    val next = hitCount + 1
                                    hitCount = next
                                    val smashPoint = hammerRestCenter + drop
                                    stamps.add(WallChantStamp(id = next, offset = smashPoint, step = next))
                                    scope.launch {
                                        wallShake.snapTo(10f)
                                        wallShake.animateTo(-8f, tween(55))
                                        wallShake.animateTo(5f, tween(55))
                                        wallShake.animateTo(0f, tween(65))
                                    }
                                    if (next >= WALL_SMASH_HITS) {
                                        wallFallen = true
                                        rebuiltCourses = 0
                                        scope.launch {
                                            playWavBytes(synthesizeOutsideTheWallWav())
                                            collapseAnim.snapTo(0f)
                                            collapseAnim.animateTo(
                                                targetValue = 1f,
                                                animationSpec = tween(durationMillis = 1300, easing = LinearEasing),
                                            )
                                        }
                                    }
                                }
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                hammerDragOffset += dragAmount
                            },
                        )
                    },
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f)),
                    shadowElevation = if (isDraggingHammer) 10.dp else 2.dp,
                    modifier = Modifier
                        .size(40.dp)
                        .graphicsLayer {
                            translationX = hammerDragOffset.x
                            translationY = hammerDragOffset.y
                            rotationZ = if (isDraggingHammer) -34f else -8f
                            scaleX = if (isDraggingHammer) 1.16f else 1f
                            scaleY = if (isDraggingHammer) 1.16f else 1f
                        },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = PortfolioIcons.Hammer,
                            contentDescription = if (locale == AppLocale.ZH) "拖动砸墙" else "Drag to tear down the wall",
                            tint = if (isDraggingHammer) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }
            }
        }

        // "The Trial" crescendo stencil badges floating at the exact hammer smash coordinates
        val stampsAlpha = (1f - fallT * 1.4f).coerceIn(0f, 1f)
        if (stampsAlpha > 0.01f && !isRebuilding) {
            stamps.forEach { stamp ->
                val text = when (stamp.step) {
                    1 -> "Tear down the wall?"
                    2 -> "Tear down the wall!"
                    else -> "TEAR DOWN THE WALL!!"
                }
                val fontSize = when (stamp.step) {
                    1 -> 14.sp
                    2 -> 19.sp
                    else -> 26.sp
                }
                val weight = when (stamp.step) {
                    1 -> FontWeight.Medium
                    2 -> FontWeight.SemiBold
                    else -> FontWeight.ExtraBold
                }
                val tilt = when (stamp.step) {
                    1 -> -2f
                    2 -> 2.4f
                    else -> -2.2f
                }
                val badgeBg = if (stamp.step >= 3) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.inverseSurface
                }
                val badgeFg = if (stamp.step >= 3) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.inverseOnSurface
                }
                val xOff = (stamp.offset.x - with(density) { (72 + stamp.step * 14).dp.toPx() })
                    .roundToInt()
                    .coerceAtLeast(8)
                val yOff = (stamp.offset.y - with(density) { 18.dp.toPx() })
                    .roundToInt()
                    .coerceAtLeast(8)
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = badgeBg,
                    shadowElevation = (2 + stamp.step * 2).dp,
                    modifier = Modifier
                        .offset { IntOffset(xOff, yOff) }
                        .graphicsLayer {
                            rotationZ = tilt
                            alpha = stampsAlpha
                        },
                ) {
                    Text(
                        text = text,
                        fontSize = fontSize,
                        fontWeight = weight,
                        fontFamily = LocalMonoFontFamily.current,
                        color = badgeFg,
                        modifier = Modifier.padding(
                            horizontal = (10 + stamp.step * 2).dp,
                            vertical = (4 + stamp.step).dp,
                        ),
                    )
                }
            }
        }

        // Minimal video preview card revealed behind the torn-down wall
        AnimatedVisibility(
            visible = wallFallen && rebuiltCourses == 0 && fallT > 0.55f,
            enter = fadeIn(tween(650)),
            exit = fadeOut(tween(220)),
            modifier = Modifier
                .align(Alignment.Center)
                .padding(start = 24.dp, end = 24.dp, bottom = 72.dp),
        ) {
            Surface(
                onClick = { openExternalUrl(OUTSIDE_THE_WALL_VIDEO_URL) },
                shape = MaterialTheme.shapes.largeIncreased,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
                modifier = Modifier.widthIn(max = 420.dp),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(MaterialTheme.shapes.large),
                    ) {
                        ComposeAvifImage(
                            src = "/media/about/outside-the-wall.jpg",
                            alt = "The Wall - Pink Floyd (Bilibili)",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.62f),
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(50.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = PortfolioIcons.PlayArrow,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp),
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        EditorialText(
                            text = "【全专精翻+注释解析】迷墙之下的个人悲剧，分裂动荡中的摇滚恢弘歌剧【The Wall-Pink Floyd】",
                            style = MaterialTheme.typography.titleSmallEmphasized,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            EditorialText(
                                text = "Bilibili / 姜来_future",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Icon(
                                imageVector = PortfolioIcons.ArrowOutward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(13.dp),
                            )
                        }
                    }
                }
            }
        }

        // Always-on-top rebuild pill bar at bottom-center (never occluded by rebuilt bricks!)
        AnimatedVisibility(
            visible = wallFallen && rebuiltCourses < 3 && (fallT > 0.55f || isRebuilding),
            enter = fadeIn(tween(600)),
            exit = fadeOut(tween(220)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 28.dp, start = 20.dp, end = 20.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                shadowElevation = 4.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Row(
                    modifier = Modifier.padding(start = 18.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "“Isn't this where...”",
                        style = MaterialTheme.typography.bodySmall,
                        fontStyle = FontStyle.Italic,
                        fontFamily = LocalMonoFontFamily.current,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    val rebuildLabel = if (rebuiltCourses == 0) {
                        "Add a brick to the wall"
                    } else {
                        "Add another brick to the wall"
                    }
                    val partTag = when (rebuiltCourses) {
                        0 -> "Pt. 1"
                        1 -> "Pt. 2"
                        else -> "Pt. 3"
                    }
                    FilledTonalButton(
                        onClick = {
                            val nextCourses = (rebuiltCourses + 1).coerceAtMost(3)
                            rebuiltCourses = nextCourses
                            if (nextCourses >= 3) {
                                stopEasterEggAudio()
                                wallFallen = false
                                hitCount = 0
                                stamps.clear()
                                scope.launch { collapseAnim.snapTo(0f) }
                            }
                        },
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 14.dp),
                        modifier = Modifier.height(34.dp),
                    ) {
                        Text(
                            text = "$rebuildLabel ($partTag)",
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = LocalMonoFontFamily.current,
                        )
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun BlankBrick(
    fill: Color,
    border: BorderStroke,
    shape: RoundedCornerShape,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = shape,
        color = fill,
        border = border,
        modifier = modifier,
    ) {}
}

@Composable
private fun WallBrickCard(
    fill: Color,
    border: BorderStroke,
    shape: RoundedCornerShape,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        shape = shape,
        color = fill,
        border = border,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content,
        )
    }
}

@Composable
private fun ContactLinkPill(
    label: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.height(34.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            EditorialText(
                text = label,
                style = MaterialTheme.typography.labelMediumEmphasized,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Icon(
                imageVector = PortfolioIcons.ArrowOutward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(13.dp),
            )
        }
    }
}
