@file:OptIn(
    androidx.compose.foundation.layout.ExperimentalLayoutApi::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package dev.nihildigit.portfolio.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.nihildigit.portfolio.AppLocale
import dev.nihildigit.portfolio.NativeMediaImage
import dev.nihildigit.portfolio.data.PortfolioContent
import dev.nihildigit.portfolio.openDomLightbox
import dev.nihildigit.portfolio.openExternalUrl
import dev.nihildigit.portfolio.theme.EditorialText

@Composable
fun TongXingPage(
    locale: AppLocale,
    sizeClass: PortfolioWidthClass,
) {
    val isZh = locale == AppLocale.ZH
    val isWide = sizeClass != PortfolioWidthClass.COMPACT
    val closeText = if (isZh) "关闭 (Esc)" else "Close (Esc)"
    var selectedDemoIdx by remember { mutableIntStateOf(0) }
    val demos = PortfolioContent.tongxingSafetyDemos
    val activeDemo = demos[selectedDemoIdx.coerceIn(0, demos.lastIndex)]

    // Header
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (isZh) "同行（TongXing）" else "TongXing",
                style = MaterialTheme.typography.displaySmallEmphasized,
                color = MaterialTheme.colorScheme.onSurface,
            )
            ActionLinkPill(
                icon = PortfolioIcons.Award,
                label = if (isZh) {
                    "2026 中国大学生计算机设计大赛全国二等奖"
                } else {
                    "2026 Chinese Collegiate Computing Competition, National 2nd Prize"
                },
                onClick = { openExternalUrl("/tongxing/4c2026-certificate.pdf") },
            )
        }
        Text(
            text = if (isZh) {
                "面向视障出行的端侧避障与语音助理系统，项目负责人"
            } else {
                "On-device obstacle sensing and voice agent for visually impaired users, project lead"
            },
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        PaperParagraph(
            if (isZh) {
                "视障出行工具长期受制于速度与语义的割裂：盲杖与超声外设反应快，却只能提供近地接触或粗粒度距离提示；云端视觉应用语义丰富，但网络往返延迟超出防撞反应窗口，且在地铁、电梯或弱网路段中断。同行尝试在单部安卓手机上把这两条链路收拢到一起：利用端侧 NPU 并行运行三路视觉模型维持 15 Hz 离线语义避障，同时在独立 GPU 通道部署本地语音助理，通过纯语音串联导航、打车、票务与屏幕朗读。"
            } else {
                "Assistive mobility tools have long forced a split between speed and semantics: canes and ultrasonic hardware react quickly but offer only near-ground or coarse distance cues, whereas cloud vision apps provide rich descriptions at round-trip latencies that miss collision windows and fail offline. TongXing converges both paths onto one Android phone, running three parallel vision models on the NPU for 15 Hz offline semantic warnings while hosting a local voice agent on the GPU to orchestrate navigation, ride-hailing, rail queries, and screen reading."
            },
        )

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ActionLinkPill(
                icon = PortfolioIcons.GitHub,
                label = if (isZh) "GitHub 代码仓库" else "GitHub",
                onClick = { openExternalUrl("https://github.com/NihilDigit/tongxing") },
            )
            ActionLinkPill(
                icon = PortfolioIcons.Award,
                label = if (isZh) "获奖证书 PDF" else "Certificate PDF",
                onClick = { openExternalUrl("/tongxing/4c2026-certificate.pdf") },
            )
            ActionLinkPill(
                icon = PortfolioIcons.PapersOutlined,
                label = if (isZh) "完整开发报告 PDF" else "Technical Report PDF",
                onClick = { openExternalUrl("/tongxing/tongxing-report.pdf") },
                emphasized = true,
            )
        }
    }

    SectionGap()

    // Section 1: Architecture & Compute Isolation
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        PaperSectionHeading(
            number = "01",
            title = if (isZh) "系统架构" else "System architecture",
        )

        PaperParagraph(
            if (isZh) {
                "正常步行速度约 1.2 m/s，人体对突发障碍的反应时间约 300 ms；叠加系统处理与语音输出后，避障链路的端到端延迟需控制在 320 ms 以内才具备防撞意义。现有方案很难同时满足低延迟与高语义：传统盲杖探测距离约 1 米且覆盖不到悬空障碍；超声盲杖延迟约 50 ms 但缺乏类别与运动趋势判断；智能眼镜需要额外购置和充电；依赖云端视觉大模型的手机应用虽然描述完整，往返延迟普遍在 377 至 1300 ms 以上，且断网即失效。"
            } else {
                "At a normal walking pace of ~1.2 m/s and human reaction time near 300 ms, collision warnings must complete end-to-end within ~320 ms. Existing tools struggle to combine speed with semantics: physical canes reach only ~1 m along the ground, ultrasonic canes react in ~50 ms without identifying object classes or motion, smart glasses add cost and charging friction, and cloud vision apps incur 377 to 1300+ ms round-trip latency while dropping out offline."
            },
        )

        PaperParagraph(
            if (isZh) {
                "系统因此将实时避障与日常语音交互拆为两条硬件隔离的执行链路：视觉感知绑定在骁龙 8 Gen 3 的 Hexagon NPU 上离线常驻，语言模型通过 OpenCL 后端独立运行在 Adreno GPU 上，离线中文语音识别与语音合成运行在 CPU 上。两条链路共享单一音频输出通道，一旦前方出现紧急障碍，安全预警立即打断正在进行的语音助理播报，避免复杂对话拖慢防撞反应。"
            } else {
                "TongXing pins the two workloads to separate compute units on Snapdragon 8 Gen 3: continuous visual perception runs offline on the Hexagon NPU, the local language model runs on the Adreno GPU via OpenCL, and offline Mandarin speech recognition and TTS run on the CPU. Both paths share one audio arbiter where urgent obstacle alerts immediately preempt ongoing assistant speech."
            },
        )

        TongXingArchitectureDiagram(locale = locale)

        EditorialTable(
            caption = if (isZh) "表 1：典型视障避障路线的延迟与语义对比" else "Table 1: Latency and semantic comparison across obstacle-warning approaches",
            headers = if (isZh) {
                listOf("技术路线", "端到端延迟", "语义与服务能力", "硬件与离线条件")
            } else {
                listOf("Approach", "End-to-end latency", "Semantics & task integration", "Hardware & offline")
            },
            rows = if (isZh) {
                listOf(
                    listOf("超声盲杖", "约 50 ms", "仅粗粒度距离提示，无类别与轨迹", "需专用盲杖，离线可用"),
                    listOf("CV 智能手杖", "150–200 ms", "基础目标类别识别，无生活服务联动", "需专用手杖，离线可用"),
                    listOf("智能眼镜 / 穿戴设备", "125–320 ms", "部分语义预警，多任务下延迟可达 500 ms+", "需专用穿戴外设"),
                    listOf("手机 + 云端视觉大模型", "377–1300+ ms", "场景描述丰富，但远超 320 ms 防撞基准", "依赖稳定网络"),
                    listOf("同行（本系统）", "35.16 ms (P95 47.07 ms)", "类别、方位、米制距离、碰撞时间分级与语音服务", "普通安卓手机，避障全离线"),
                )
            } else {
                listOf(
                    listOf("Ultrasonic cane", "~50 ms", "Coarse distance ping only; no class or trajectory", "Dedicated cane, offline"),
                    listOf("CV smart cane", "150–200 ms", "Basic object classes; no service orchestration", "Dedicated cane, offline"),
                    listOf("Smart glasses / wearables", "125–320 ms", "Partial semantics; >500 ms under multitasking", "Dedicated wearable hardware"),
                    listOf("Phone + cloud VLM", "377–1300+ ms", "Rich descriptions; exceeds 320 ms safety threshold", "Requires network connection"),
                    listOf("TongXing (this system)", "35.16 ms (P95 47.07 ms)", "Class, direction, metric distance, TTC + voice agent", "Standard phone, offline safety"),
                )
            },
            columnWeights = listOf(1.35f, 1.05f, 1.9f, 1.15f),
            monoColumns = setOf(1),
            highlightRows = setOf(4),
            minTableWidth = 620.dp,
        )
    }

    SectionGap()

    // Section 2: Real-Time Visual Obstacle Warning
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        PaperSectionHeading(
            number = "02",
            title = if (isZh) "实时视觉避障" else "Real-time visual obstacle warning",
        )

        PaperParagraph(
            if (isZh) {
                "使用手机单目摄像头进行户外步行避障，需要同时解决三个问题：单目深度网络只输出相对远近，缺乏物理米制尺度；常规目标检测器受限于训练集类别，容易漏检电线杆与配电箱；若对路边静止车辆与树木持续播报，听觉疲劳会令用户很快关闭软件。避障引擎在 NPU 上并行运行三个 8-bit 量化模型，分别由 YOLOX-Small 负责目标检测、MiDaS-V2-Small 负责相对深度估计、FFNet-78S-LowRes 负责语义分割，并在后融合阶段依次处理上述问题。"
            } else {
                "Outdoor obstacle warning from a single smartphone camera must resolve three issues simultaneously: monocular depth models output relative disparity rather than metric distance, standard detectors miss non-COCO hazards such as utility poles, and alerting on every parked car or tree quickly causes audio fatigue. The vision engine runs three INT8 models in parallel on the NPU—YOLOX-Small for detection, MiDaS-V2-Small for relative depth, and FFNet-78S-LowRes for semantic segmentation—and addresses all three issues in a C++ late-fusion stage."
            },
        )

        PaperSubsectionHeading(
            if (isZh) "单目深度尺度恢复" else "Monocular depth scale recovery",
        )

        PaperParagraph(
            if (isZh) {
                "碰撞预警依赖物理距离，而 MiDaS 输出的相对深度随画面尺度变化，不具米制单位。由于手机固定于胸前支架，镜头离地高度与俯仰角相对稳定，系统以语义分割提取的路面与人行道区域作为已知几何平面：由安装几何推算相机到地面的理论距离，结合路面像素深度中位数反推当前帧的尺度系数，再将前景障碍物的相对深度换算为米制距离。"
            } else {
                "Collision grading requires physical distance, whereas MiDaS outputs affine-invariant relative depth whose scale drifts across scenes. Because the phone sits in a chest mount at a known height and downward pitch, the system anchors on the road and sidewalk pixels segmented by FFNet: geometric ground distance combined with the median ground depth yields a per-frame scale factor that converts obstacle depth into meters."
            },
        )

        TongXingScaleRecoveryDiagram(locale = locale)

        PaperSubsectionHeading(
            if (isZh) "双路径提取与轨迹分级" else "Dual-path extraction and trajectory grading",
        )

        PaperParagraph(
            if (isZh) {
                "为兼顾细长异形障碍检出率与步行时的听觉安静度，后融合层分三步提取并筛选目标："
            } else {
                "To catch narrow hazards without causing audio fatigue, the late-fusion stage processes obstacles in three steps:"
            },
        )

        PaperBulletList(
            if (isZh) {
                listOf(
                    "检测与语义校验" to "先取出 YOLOX 检测框，并统计框内语义分割的可通行路面占比，剔除路面上的误检目标。",
                    "分割掩码兜底" to "从语义分割标出的障碍物区域中减去已被检测框覆盖的部分，提取有效连通块并按 10% 边缘余量去重，将电线杆、配电箱等未收录障碍纳入预警。",
                    "跨帧跟踪与分级" to "采用带宽高比约束的 DeepSORT 配合轻量外观特征持续估计接近速度；日常分级以距离为主，仅当障碍进入 2 米以内且预计 1 秒内碰撞时升级为最高警报，路边静止物体保持安静。",
                )
            } else {
                listOf(
                    "Detection with ground validation" to "YOLOX bounding boxes are cross-checked against walkable-ground segmentation to reject false positives.",
                    "Segmentation fallback" to "Uncovered obstacle pixels in the FFNet mask are grouped into connected components with a 10% margin filter to catch poles and roadside boxes.",
                    "Tracking and threat grading" to "Aspect-ratio constrained DeepSORT with MobileNetV2 appearance features estimates approach velocity; distance sets baseline priority while time-to-collision escalates to CRITICAL only within 2 m and 1 s, keeping parked clutter quiet.",
                )
            },
        )

        ConnectedTabPills(
            labels = demos.map { it.label(locale) },
            selectedIndex = selectedDemoIdx,
            onSelect = { selectedDemoIdx = it },
        )

        if (isWide) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    ClickToPlayVideo(
                        src = activeDemo.videoSrc,
                        poster = activeDemo.posterSrc,
                        aspectRatio = activeDemo.aspectRatio,
                        locale = locale,
                        alt = activeDemo.label(locale),
                    )
                }
                Column(
                    modifier = Modifier.weight(0.75f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = activeDemo.label(locale),
                        style = MaterialTheme.typography.titleMediumEmphasized,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    EditorialText(
                        text = activeDemo.caption(locale),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            ClickToPlayVideo(
                src = activeDemo.videoSrc,
                poster = activeDemo.posterSrc,
                aspectRatio = activeDemo.aspectRatio,
                locale = locale,
                alt = activeDemo.label(locale),
            )
            EditorialText(
                text = activeDemo.caption(locale),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        TongXingLatencyChart(locale = locale)
    }

    SectionGap()

    // Section 3: Local 1.7B Voice Agent
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        PaperSectionHeading(
            number = "03",
            title = if (isZh) "本地语音助理" else "Local voice assistant",
        )

        PaperParagraph(
            if (isZh) {
                "路线导航、叫车与车票查询分散在不同触屏应用中，视障用户仅靠读屏很难顺畅完成连续操作。受限于与视觉引擎共享的手机内存，本地常驻语言模型选定为体积约 1.1 GB 的 4-bit 量化 Qwen3-1.7B，通过 llama.cpp 的 OpenCL 后端独立运行在骁龙 8 Gen 3 的 Adreno 750 GPU 上。移动端 OpenCL 适配中主要解决了两处底层兼容问题："
            } else {
                "Navigation, ride-hailing, and train queries live across separate touch-first apps that are slow to operate via screen readers. Sharing memory with the vision pipeline limits the local LLM to 4-bit quantized Qwen3-1.7B at ~1.1 GB, deployed on Adreno 750 via llama.cpp OpenCL. Bringing up OpenCL on Snapdragon 8 Gen 3 required two targeted fixes:"
            },
        )

        PaperBulletList(
            if (isZh) {
                listOf(
                    "关闭 Flash Attention" to "Adreno OpenCL 驱动不支持该算子，关闭并将 KV Cache 切换为 F16 后恢复标准注意力路径。",
                    "禁用 ARM KleidiAI" to "在编译期关闭与 OpenCL 后端存在内存管理冲突的 KleidiAI 与 CPU Repack 路径。",
                )
            } else {
                listOf(
                    "Disable Flash Attention" to "Adreno OpenCL drivers do not support Flash Attention; disabling it and switching the KV cache to F16 restores standard attention.",
                    "Disable ARM KleidiAI" to "Disabling KleidiAI and CPU Repack at build time resolves memory management conflicts with the OpenCL backend.",
                )
            },
        )

        PaperParagraph(
            if (isZh) {
                "把原始商业地图与出行接口直接交给 1.7B 小模型调用，长哈希 ID 抄错、上下文溢出与多轮死循环发生率很高。运行时在模型外围做了三层收敛："
            } else {
                "Exposing raw commercial map and travel APIs directly to a 1.7B model leads to miscopied hashes, context overflow, and stalled loops. The runtime constrains the task surface in three ways:"
            },
        )

        PaperBulletList(
            if (isZh) {
                listOf(
                    "复合工具与短代号" to "将多步外部接口合并为单一语义指令，例如一次叫车自动串起估价、下单与状态轮询，后台把几十位的地理哈希 ID 映射为 L1、L2、L3 短代号供模型引用。",
                    "返回结果裁剪" to "结果回注模型前过滤冗余字段，将周边搜索约 2,000 token 的原始 JSON 压缩至约 200 token，并直接转为适合语音播报的文本。",
                    "前缀缓存与执行短路" to "启动时预填充并常驻系统提示词与工具定义的 KV Cache 以缩短首字响应；无需二次总结的执行类指令在工具完成后直接播报并结束循环。",
                )
            } else {
                listOf(
                    "Composite tools and short IDs" to "Multi-step MCP sequences are collapsed into single semantic actions while 32-character POI hashes are aliased to L1/L2/L3 handles.",
                    "Response pruning" to "Non-essential JSON fields are stripped before entering the model, compressing nearby-search outputs from ~2,000 to ~200 tokens formatted for speech.",
                    "Prefix KV reuse and short-circuiting" to "System prompt and tool-schema KV cache are pre-warmed and reused across turns, while terminal actions finish immediately without an extra generation pass.",
                )
            },
        )

        // 4-up phone row on desktop (1 click-to-play voice navigation video + 3 real app task screenshots)
        if (isWide) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ClickToPlayVideo(
                        src = "/tongxing/videos/navigate-to.mp4",
                        poster = "/tongxing/posters/navigate-to.jpg",
                        aspectRatio = 1264f / 2780f,
                        locale = locale,
                        alt = if (isZh) "语音发起步行导航" else "Voice route navigation",
                    )
                    Text(
                        text = if (isZh) "语音发起步行导航" else "Voice route navigation",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                PortfolioContent.tongxingAppScreens.forEach { screen ->
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        NativeMediaImage(
                            src = screen.src,
                            alt = screen.label(locale),
                            aspectRatio = screen.aspectRatio,
                            fitContain = false,
                            onClick = {
                                openDomLightbox(screen.src, screen.label(locale), closeText)
                            },
                        )
                        Text(
                            text = screen.label(locale),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ClickToPlayVideo(
                        src = "/tongxing/videos/navigate-to.mp4",
                        poster = "/tongxing/posters/navigate-to.jpg",
                        aspectRatio = 1264f / 2780f,
                        locale = locale,
                        alt = if (isZh) "语音导航" else "Voice navigation",
                    )
                    Text(
                        text = if (isZh) "语音导航" else "Voice navigation",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                val firstScreen = PortfolioContent.tongxingAppScreens.first()
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    NativeMediaImage(
                        src = firstScreen.src,
                        alt = firstScreen.label(locale),
                        aspectRatio = firstScreen.aspectRatio,
                        fitContain = false,
                        onClick = { openDomLightbox(firstScreen.src, firstScreen.label(locale), closeText) },
                    )
                    Text(
                        text = firstScreen.label(locale),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
