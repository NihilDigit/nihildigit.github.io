@file:OptIn(
    androidx.compose.foundation.layout.ExperimentalLayoutApi::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package dev.nihildigit.portfolio.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.nihildigit.portfolio.AppLocale
import dev.nihildigit.portfolio.openExternalUrl
import dev.nihildigit.portfolio.theme.EditorialText

@Composable
fun AnvilPage(
    locale: AppLocale,
    @Suppress("UNUSED_PARAMETER") sizeClass: PortfolioWidthClass,
) {
    val isZh = locale == AppLocale.ZH
    val closeText = if (isZh) "关闭 (Esc)" else "Close (Esc)"

    // Title block, links, abstract, and live player recording
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            text = if (isZh) {
                "ANVIL：基于解码器运动矢量先验的加速器原生视频补帧"
            } else {
                "ANVIL: Accelerator-Native Video Interpolation via Codec Motion Vector Priors"
            },
            style = MaterialTheme.typography.headlineMediumEmphasized,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = if (isZh) {
                "Shibo Liu，独立作者预印本，arXiv:2603.26835，2026"
            } else {
                "Shibo Liu, sole-author preprint, arXiv:2603.26835, 2026"
            },
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ActionLinkPill(
                icon = PortfolioIcons.GitHub,
                label = if (isZh) "端侧播放器" else "Android player",
                onClick = { openExternalUrl("https://github.com/NihilDigit/mpv-android-anvil") },
            )
            ActionLinkPill(
                icon = PortfolioIcons.GitHub,
                label = if (isZh) "训练与评测代码" else "Training code",
                onClick = { openExternalUrl("https://github.com/NihilDigit/anvil") },
            )
            ActionLinkPill(
                icon = PortfolioIcons.ScienceOutlined,
                label = "arXiv:2603.26835",
                onClick = { openExternalUrl("https://arxiv.org/abs/2603.26835") },
            )
            ActionLinkPill(
                icon = PortfolioIcons.PapersOutlined,
                label = if (isZh) "原文 PDF" else "Paper PDF",
                onClick = { openExternalUrl("https://arxiv.org/pdf/2603.26835") },
                emphasized = true,
            )
        }

        PaperCallout(
            label = if (isZh) "摘要" else "Abstract",
            body = if (isZh) {
                "在手机 NPU 上实现 1080p 实时 30 转 60 帧补帧，每帧合成预算为 33.3 ms。对 9 种代表性补帧方法的算子级基准评测表明，主流光流方案在移动端 NPU 上受制于三项结构性障碍：空间重采样算子超时或缺乏公开硬件支持、迭代光流细化在 W8A8 训练后量化下崩溃、以及访存密集型算子占据绝大部分推理周期。ANVIL 直接复用 H.264/AVC 解码器导出的宏块运动矢量完成输入帧预对齐，将学习式光流、空间重采样与循环累加移出加速器计算图，仅在 NPU 上运行以标准卷积为主的残差网络。在骁龙 8 Gen 3 上，ANVIL-S 的 1080p INT8 单帧推理耗时为 12.8 ms，开源 mpv-android 播放器在 30 分钟连续播放中维持 28.4 ms 中位端到端延迟。逐算子因果量化分析进一步定位到，循环光流状态上的量化加法是迭代方法在 INT8 下质量崩溃的关键诱因。"
            } else {
                "Real-time 30-to-60 fps 1080p video frame interpolation on mobile NPUs requires synthesizing each frame within 33.3 ms. Benchmarking 17 operators across 9 representative VFI methods shows that flow-based pipelines face three structural barriers: spatial sampling exceeds the frame budget or lacks public SDK support, iterative flow refinement collapses under W8A8 quantization, and memory-bound ops dominate inference cycles. ANVIL reuses H.264/AVC decoder motion vectors to prealign input frames, removing learned optical flow, spatial warping, and iterative accumulation from the NPU graph in favor of a compute-bound convolutional residual U-Net. On Snapdragon 8 Gen 3, ANVIL-S runs 1080p INT8 inference in 12.8 ms and sustains 28.4 ms median end-to-end latency over 30-minute mpv-android playback. Per-operator causal analysis identifies quantized Add on recurrent flow states as a key mechanism behind INT8 failure."
            },
        )

        ClickToPlayVideo(
            src = "/anvil/teaser.mp4",
            poster = "/anvil/teaser-poster.jpg",
            aspectRatio = 1920f / 872f,
            locale = locale,
            alt = "ANVIL mpv-android live teaser",
        )
        EditorialText(
            text = if (isZh) {
                "真机 mpv-android-anvil 播放器实录：骁龙 8 Gen 3，1080p 实时 30 转 60 帧 A/B 切换对比。"
            } else {
                "Recorded directly from mpv-android-anvil on Snapdragon 8 Gen 3: live 1080p 30-to-60 fps A/B toggle."
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        PaperParagraph(
            if (isZh) {
                "本文是一项面向部署的系统研究，针对编码参数可控的 H.264 播放场景，即 bframes=0 且通过软件解码 export_mvs 导出宏块运动矢量。文中画质指标反映在同时满足算子兼容、W8A8 量化与持续热稳态约束后可达到的实测运行点；Android 硬件 MediaCodec 接口与含 B 帧视频流的处理在第 5 节讨论。"
            } else {
                "This deployment study targets H.264 playback where macroblock motion vectors are exported via software decode with bframes=0. Reported quality reflects the measured operating point under cross-vendor operator compatibility, W8A8 quantization, and sustained thermal constraints; MediaCodec and B-frame handling are discussed in Section 5."
            },
        )
    }

    SectionGap()

    // Section 1: Deployment Diagnosis
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        PaperSectionHeading(
            number = "01",
            title = if (isZh) "部署诊断：移动端 NPU 的结构性障碍" else "Deployment diagnosis: structural NPU barriers",
        )

        PaperParagraph(
            if (isZh) {
                "主流视频补帧方法如 RIFE、IFRNet、AMT 与 EMA-VFI 在桌面 GPU 上表现优异，但面向公开移动 NPU 工具链的 1080p 实时部署证据仍然稀缺。本文从 9 种代表性补帧方法中抽取 17 个核心算子，在高通 Hexagon HTP V75 与联发科 APU 790 上进行了系统评测。结果表明，部署障碍并非源于参数量或计算量，而是算子词表与加速器硬件特性的结构性错配。"
            } else {
                "Mainstream VFI models such as RIFE, IFRNet, AMT, and EMA-VFI excel on desktop GPUs, yet systematic 1080p deployment evidence on public mobile NPU stacks remains scarce. Benchmarking 17 operators from 9 representative methods on Qualcomm Hexagon HTP V75 and MediaTek APU 790 shows that deployment failure stems from operator-accelerator mismatch rather than parameter count or FLOPs."
            },
        )

        PaperSubsectionHeading(
            if (isZh) "1.1 跨厂商算子兼容性与内存瓶颈" else "1.1 Cross-vendor operator compatibility and memory-bound cycles",
        )

        PaperBulletList(
            if (isZh) {
                listOf(
                    "空间采样与缩放受阻" to "9 种调研方法中有 7 种使用 grid_sample，该算子在联发科公开 NeuroPilot SDK 中属于不可用的厂商私有扩展，在高通 HTP 上亦达标准卷积 3.2 倍开销；多尺度金字塔常用的 Resize 2x 在两平台上分别达 4.4 倍与 12.6 倍开销，PReLU 与 LayerNorm 在联发科 APU 无法映射，自注意力在 1080p 下直接内存溢出。",
                    "访存算子主导周期" to "对 RIFE 360p 在 HTP V75 上的逐算子剖析显示，标准卷积仅占 5.1% 推理周期，其余 95% 消耗在 Resize、GridSample、Div、Add、Mul、Concat、PReLU 与 Slice 等访存受限算子上。",
                    "FP16 精度普遍超时" to "全部测试模型在 FP16 精度下均超出 33.3 ms 帧预算，W8A8 是公开移动工具链下实现 1080p 实时的必要运行点。",
                )
            } else {
                listOf(
                    "Sampling and resizing blockers" to "GridSample (used by 7 of 9 methods) is unavailable in MediaTek's public NeuroPilot SDK and costs 3.2x baseline on Qualcomm HTP; Resize 2x costs 4.4x on HTP and 12.6x on APU; PReLU and LayerNorm fail to map on APU; and Self-Attention hits OOM at 1080p.",
                    "Memory-bound cycle dominance" to "Per-operator HTP V75 profiling of 360p RIFE shows convolutions take only 5.1% of cycles while memory-bound ops consume 95% (Resize 26.6%, GridSample 15.6%, Div 13.6%, Add 8.9%, Mul 8.4%).",
                    "FP16 misses the deadline" to "Every tested model exceeds 33.3 ms under FP16, making W8A8 the practical operating point on public mobile NPU stacks.",
                )
            },
        )

        EditorialTable(
            caption = if (isZh) {
                "表 1：1080p 下 17 个 VFI 核心算子的跨厂商兼容性与相对耗时（以 Conv 3x3 = 1.0x 归一化）"
            } else {
                "Table 1: Cross-vendor compatibility of 17 VFI operators at 1080p (normalized to Conv 3x3 = 1.0x)"
            },
            headers = if (isZh) {
                listOf("分组", "算子", "出现频次", "HTP V75", "APU 790", "部署影响")
            } else {
                listOf("Grp", "Operator", "Freq", "HTP V75", "APU 790", "Deployment impact")
            },
            rows = if (isZh) {
                listOf(
                    listOf("A", "Conv2d 3x3", "9/9", "1.0x", "1.0x", "基准计算密集型算子"),
                    listOf("A", "Conv2d 1x1", "8/9", "0.9x", "1.0x", "双平台高效"),
                    listOf("A", "Conv + ReLU", "5/9", "1.0x", "1.0x", "双平台融合执行"),
                    listOf("A", "ConvTranspose2d", "7/9", "3.9x", "2.7x", "双平台中等开销"),
                    listOf("A", "Residual Add", "9/9", "2.3x", "1.8x", "单次残差连接可用"),
                    listOf("B", "GridSample", "7/9", "3.2x", "N/A", "联发科公开 SDK 不可用，阻塞 7/9 方法"),
                    listOf("B", "Resize 2x", "7/9", "4.4x", "12.6x", "双平台显著瓶颈"),
                    listOf("B", "Conv + PReLU", "1/9", "1.0x", "UNMAP", "RIFE 在联发科 APU 上无法映射"),
                    listOf("C", "Conv + LayerNorm", "2/9", "1.5x", "UNMAP", "Transformer 补帧在联发科被阻塞"),
                    listOf("C", "Conv + GELU", "1/9", "1.1x", "5.8x", "APU 高开销激活"),
                    listOf("C", "Self-Attention", "2/9", "OOM", "OOM", "1080p 无法导出"),
                    listOf("C", "Deformable Conv", "1/9", "N/A", "N/A", "ONNX 标准算子不支持"),
                    listOf("D", "iter_accum_3", "4/9", "23.8x", "1.7x", "HTP 23.8x 开销且 INT8 崩溃"),
                    listOf("D", "warp_chain", "7/9", "5.8x", "N/A", "包含 GridSample 链路"),
                )
            } else {
                listOf(
                    listOf("A", "Conv2d 3x3", "9/9", "1.0x", "1.0x", "Compute-bound baseline"),
                    listOf("A", "Conv2d 1x1", "8/9", "0.9x", "1.0x", "Efficient on both platforms"),
                    listOf("A", "Conv + ReLU", "5/9", "1.0x", "1.0x", "Fused execution on both"),
                    listOf("A", "ConvTranspose2d", "7/9", "3.9x", "2.7x", "Moderate cost on both"),
                    listOf("A", "Residual Add", "9/9", "2.3x", "1.8x", "Viable for single-pass skips"),
                    listOf("B", "GridSample", "7/9", "3.2x", "N/A", "MTKEXT custom op unavailable in public SDK"),
                    listOf("B", "Resize 2x", "7/9", "4.4x", "12.6x", "Major bottleneck on both platforms"),
                    listOf("B", "Conv + PReLU", "1/9", "1.0x", "UNMAP", "Blocks RIFE on MediaTek APU"),
                    listOf("C", "Conv + LayerNorm", "2/9", "1.5x", "UNMAP", "Blocks Transformer VFI on MediaTek"),
                    listOf("C", "Conv + GELU", "1/9", "1.1x", "5.8x", "High activation cost on APU"),
                    listOf("C", "Self-Attention", "2/9", "OOM", "OOM", "Not exportable at 1080p"),
                    listOf("C", "Deformable Conv", "1/9", "N/A", "N/A", "Unsupported in standard ONNX"),
                    listOf("D", "iter_accum_3", "4/9", "23.8x", "1.7x", "23.8x HTP overhead; collapses in INT8"),
                    listOf("D", "warp_chain", "7/9", "5.8x", "N/A", "Contains GridSample"),
                )
            },
            columnWeights = listOf(0.45f, 1.3f, 0.65f, 0.75f, 0.75f, 2.0f),
            rightAlignedColumns = setOf(2, 3, 4),
            monoColumns = setOf(0, 1, 2, 3, 4),
            highlightRows = setOf(0, 1, 2, 5, 12),
            minTableWidth = 660.dp,
            footnote = if (isZh) {
                "注：调研覆盖 RIFE、IFRNet、AMT、EMA-VFI、VFIformer、UPR-Net、M2M、ABME、FLAVR 共 9 种方法。Conv + Sigmoid、Conv + LeakyReLU 与 DWConv 3x3 双平台均支持。"
            } else {
                "Note: Covers 9 methods (RIFE, IFRNet, AMT, EMA-VFI, VFIformer, UPR-Net, M2M, ABME, FLAVR). Conv+Sigmoid, Conv+LeakyReLU, and DWConv 3x3 are supported on both."
            },
        )

        PaperSubsectionHeading(
            if (isZh) "1.2 逐算子 INT8 因果量化分析" else "1.2 Per-operator causal INT8 analysis",
        )

        PaperParagraph(
            if (isZh) {
                "为区分架构敏感性与后端实现差异，本文在统一静态 W8A8 量化协议下对比了 ANVIL、RIFE 与 IFRNet，其中 AMT-S 因含 32 个 GridSample 导致 HTP 编译直接失败。将算子逐类加入 ORT W8A8 量化并测量输出与 FP32 基准的余弦相似度，两套迭代光流网络呈现完全一致的因果链："
            } else {
                "To separate architectural sensitivity from backend effects, we evaluate ANVIL, RIFE, and IFRNet under static W8A8 PTQ (AMT-S fails HTP compilation due to 32 GridSample ops). Progressively quantizing operator classes in ORT reveals an identical causal chain on both iterative flow models:"
            },
        )

        PaperBulletList(
            if (isZh) {
                listOf(
                    "卷积与激活层温和" to "卷积量化仅引入温和初始误差（RIFE 降 0.048，IFRNet 降 0.055），PReLU 与 Resize 几乎无额外影响。",
                    "循环加法触发崩溃" to "一旦量化跨阶段累加光流的 Add 算子（f_accum = f_accum + delta_f），相似度骤降（RIFE 降 0.137，IFRNet 降 0.068），且整网 W8A8 退化几乎等同于 Conv + Add。",
                    "宽动态范围逐级放大" to "随机数据上的独立 3 阶段 Add 余弦相似度高达 0.9999，说明崩溃并非算子孤立缺陷，而是训练后权重产生的宽动态范围光流状态（RIFE 达 ±19 像素，IFRNet 达 ±11 像素）在量化迭代中逐级放大。",
                )
            } else {
                listOf(
                    "Benign convolutions and activations" to "Conv quantization adds modest error (-0.048 on RIFE, -0.055 on IFRNet), while PReLU and Resize contribute 0.000.",
                    "Recurrent Add triggers collapse" to "Quantizing the stage-accumulating Add (f_accum = f_accum + delta_f) drops cosine similarity sharply (-0.137 / -0.068), with full W8A8 closely matching Conv + Add.",
                    "Wide dynamic range amplifies across stages" to "A standalone 3-stage Add on random data scores 0.9999, confirming that collapse stems from trained flow states (±19 px in RIFE, ±11 px in IFRNet) amplifying through quantized iterations.",
                )
            },
        )

        EditorialTable(
            caption = if (isZh) {
                "表 2：逐算子 W8A8 量化因果追踪（相对 FP32 输出的余弦相似度）"
            } else {
                "Table 2: Per-operator instrumented W8A8 quantization (cosine similarity vs. FP32)"
            },
            headers = if (isZh) {
                listOf("量化算子集合", "RIFE CosSim", "RIFE 变化", "IFRNet CosSim", "IFRNet 变化")
            } else {
                listOf("Quantized ops", "RIFE CosSim", "RIFE delta", "IFRNet CosSim", "IFRNet delta")
            },
            rows = listOf(
                listOf("None (FP32)", "1.000", "—", "1.000", "—"),
                listOf("Conv, ConvTr", "0.952", "-0.048", "0.945", "-0.055"),
                listOf("+ PReLU", "0.952", "0.000", "0.945", "0.000"),
                listOf("+ Add", "0.815", "-0.137", "0.878", "-0.068"),
                listOf("Full W8A8", "0.790", "≈ Add", "0.859", "≈ Add"),
                listOf("Resize only", "1.000", "0.000", "1.000", "0.000"),
            ),
            columnWeights = listOf(1.5f, 1f, 0.9f, 1f, 0.9f),
            rightAlignedColumns = setOf(1, 2, 3, 4),
            monoColumns = setOf(1, 2, 3, 4),
            highlightRows = setOf(3),
            minTableWidth = 560.dp,
        )

        EditorialTable(
            caption = if (isZh) {
                "表 3：Xiph 1080p 跨方法 INT8 画质退化与 RIFE 降分辨率策略对比"
            } else {
                "Table 3: Cross-method INT8 degradation on Xiph 1080p and RIFE resolution reduction"
            },
            headers = if (isZh) {
                listOf("方法与模式", "迭代阶段", "FP32 PSNR", "INT8 变化 (Δ)", "1080p INT8 耗时")
            } else {
                listOf("Method & mode", "Stages", "FP32 PSNR", "INT8 delta", "HTP INT8 latency")
            },
            rows = if (isZh) {
                listOf(
                    listOf("ANVIL-S (direct, QNN 真机)", "0", "29.28 dB", "-0.19 dB", "12.8 ms"),
                    listOf("ANVIL-M (direct, QNN 真机)", "0", "29.37 dB", "-0.09 dB", "16.7 ms"),
                    listOf("RIFE 360p flow↑ (ORT / QNN)", "3", "28.54 dB", "-2.03 / -1.43 dB", "14.7 ms"),
                    listOf("RIFE 360p frame↑ (ORT / QNN)", "3", "27.00 dB", "-3.80 / -3.44 dB", "17.8 ms"),
                    listOf("RIFE 480p flow↑ (ORT / QNN)", "3", "29.13 dB", "-2.90 / -2.24 dB", "28.2 ms"),
                    listOf("RIFE 480p frame↑ (ORT / QNN)", "3", "28.23 dB", "-5.12 / -4.84 dB", "36.3 ms*"),
                    listOf("IFRNet flow↑ (ORT)", "4", "25.43 dB", "-0.40 dB", "仍需全分辨率扭曲"),
                    listOf("IFRNet frame (ORT)", "4", "25.84 dB", "-4.38 dB", "60% 样本掉点 >3 dB"),
                )
            } else {
                listOf(
                    listOf("ANVIL-S (direct, on-device QNN)", "0", "29.28 dB", "-0.19 dB", "12.8 ms"),
                    listOf("ANVIL-M (direct, on-device QNN)", "0", "29.37 dB", "-0.09 dB", "16.7 ms"),
                    listOf("RIFE 360p flow-up (ORT / QNN)", "3", "28.54 dB", "-2.03 / -1.43 dB", "14.7 ms"),
                    listOf("RIFE 360p frame-up (ORT / QNN)", "3", "27.00 dB", "-3.80 / -3.44 dB", "17.8 ms"),
                    listOf("RIFE 480p flow-up (ORT / QNN)", "3", "29.13 dB", "-2.90 / -2.24 dB", "28.2 ms"),
                    listOf("RIFE 480p frame-up (ORT / QNN)", "3", "28.23 dB", "-5.12 / -4.84 dB", "36.3 ms*"),
                    listOf("IFRNet flow-up (ORT)", "4", "25.43 dB", "-0.40 dB", "Needs full-res warp"),
                    listOf("IFRNet frame (ORT)", "4", "25.84 dB", "-4.38 dB", "60% samples >3 dB drop"),
                )
            },
            columnWeights = listOf(1.9f, 0.65f, 0.9f, 1.25f, 1.2f),
            rightAlignedColumns = setOf(1, 2, 3, 4),
            monoColumns = setOf(1, 2, 3, 4),
            highlightRows = setOf(0, 1),
            minTableWidth = 640.dp,
            footnote = if (isZh) {
                "注：*480p frame↑ 即使在 INT8 下也超出 33.3 ms 预算。校准与评测按视频序列严格隔离，sunflower 与 pedestrian_area 专供校准，其余 10 序列用于评测。"
            } else {
                "Note: *480p frame-up misses the 33.3 ms deadline even in INT8. Calibration and evaluation are split at sequence level (sunflower and pedestrian_area reserved for calibration)."
            },
        )
    }

    SectionGap()

    // Section 2: Proposed Method
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        PaperSectionHeading(
            number = "02",
            title = if (isZh) "方法设计：解码器运动先验与 NPU 原生残差网络" else "Method: codec motion priors and NPU-native residual network",
        )

        PaperParagraph(
            if (isZh) {
                "上述诊断表明，决定移动端可部署性的是算子词表而非模型容量。只要将 NPU 计算图约束在标准卷积与简单逐点操作子集内，同时移除 grid_sample、注意力块与循环光流累加，三项障碍便能同步化解。H.264 编码器在压缩阶段已完成粗粒度运动搜索，解码器可直接以四分之一像素精度导出宏块运动矢量；ANVIL 据此将补帧拆为三处理器协同的两阶段流水线。"
            } else {
                "The diagnosis shows that operator vocabulary, not parameter count, governs mobile NPU deployability. Restricting the NPU graph to standard convolutions and simple pointwise ops while removing grid_sample, attention, and recurrent flow accumulation resolves all three barriers simultaneously. Because the H.264 encoder already computes quarter-pixel macroblock motion vectors during compression, ANVIL splits interpolation into codec-side prealignment on CPU/GPU and pure-convolution residual refinement on NPU."
            },
        )

        AnvilPipelineDiagram(locale = locale)

        PaperSubsectionHeading(
            if (isZh) "2.1 解码器运动矢量提取与空间平滑预对齐" else "2.1 Codec MV extraction and spatial flow smoothing",
        )

        PaperParagraph(
            if (isZh) {
                "原始宏块运动矢量在块边界存在阶跃，且偶发误匹配离群值。ANVIL 通过零阶保持构造块级稠密场后，在四分之一分辨率下完成平滑预对齐："
            } else {
                "Raw macroblock motion vectors exhibit block-boundary jumps and occasional outlier matches. After zero-order hold (ZOH) densification, ANVIL smooths the motion field at quarter resolution:"
            },
        )

        PaperBulletList(
            if (isZh) {
                listOf(
                    "降采样与中值滤波" to "4 倍最近邻降采样后经 5x5 中值滤波抑制离群矢量，同时保留运动边缘。",
                    "高斯平滑与上采样" to "施加 σ = 2.0 的高斯模糊（上采样回全分辨率后等效 σ ≈ 8）抹平宏块边界，再双线性上采样至全分辨率。",
                    "双向亚像素重映射" to "按 +f/2 与 -f/2 对前后帧重映射至中间时刻 t = 0.5；仅对预对齐帧做零参数平均（MV Blend）即可在 Vimeo90K 达到 31.20 dB，比无对齐平均高 5.59 dB，比未平滑重映射高 1.57 dB。",
                )
            } else {
                listOf(
                    "Downsample and median filter" to "4x nearest-neighbor downsampling followed by a 5x5 median filter removes outliers while preserving motion edges.",
                    "Gaussian smoothing and upsample" to "Gaussian blur (sigma = 2.0, equivalent to sigma ~ 8 at full resolution) smooths block seams before bilinear upsampling.",
                    "Bidirectional sub-pixel remap" to "Warping I_0 by +f/2 and I_1 by -f/2 aligns frames to t = 0.5; simply averaging them without any neural network (MV Blend) reaches 31.20 dB on Vimeo90K (+5.59 dB over naive blend, +1.57 dB over unsmoothed remap).",
                )
            },
        )

        EditorialTable(
            caption = if (isZh) {
                "表 4：预对齐流场构造与平滑策略消融（Vimeo90K 测试集 3,782 组，零参数 MV Blend PSNR）"
            } else {
                "Table 4: Prealignment ablation on Vimeo90K test set (3,782 triplets, MV Blend PSNR)"
            },
            headers = if (isZh) {
                listOf("流场构造", "后处理平滑", "Vimeo90K PSNR")
            } else {
                listOf("Flow construction", "Post-processing", "Vimeo90K PSNR")
            },
            rows = listOf(
                listOf("ZOH", if (isZh) "无，仅亚像素重映射" else "None (sub-pixel remap only)", "29.63 dB"),
                listOf("OBMC (cosine)", if (isZh) "无" else "None", "29.58 dB"),
                listOf("Daala", "Gaussian σ = 6", "30.89 dB"),
                listOf("ZOH", "median 5x5 + Gaussian σ ≈ 8", "31.20 dB"),
            ),
            columnWeights = listOf(1.1f, 1.8f, 1.0f),
            rightAlignedColumns = setOf(2),
            monoColumns = setOf(2),
            highlightRows = setOf(3),
            minTableWidth = 480.dp,
        )

        PaperSubsectionHeading(
            if (isZh) "2.2 UNet-v3b 架构与部署期优化" else "2.2 UNet-v3b architecture and deploy-time optimizations",
        )

        PaperParagraph(
            if (isZh) {
                "基于 Hexagon V75 HTP 的逐算子 INT8 剖析，UNet-v3b 将算子严格限定在 Conv 3x3、ReLU、步长 2 转置卷积、逐元素加法与零初始化的 1x1 残差输出头："
            } else {
                "Guided by Hexagon V75 INT8 profiling, UNet-v3b restricts its graph strictly to Conv 3x3, ReLU, stride-2 transposed conv, element-wise Add, and a zero-initialized 1x1 residual head:"
            },
        )

        PaperBulletList(
            if (isZh) {
                listOf(
                    "高加速比算子约束" to "标准 Conv 3x3 + ReLU 享有 3.2 至 5.2 倍 INT8 加速比，而深度可分离卷积配通道注意力跌至 2.4 至 2.7 倍，LayerNorm 在 NAFNet 中独占 57% 周期且在联发科 APU 不可映射。",
                    "非对称通道设计" to "1080p 全分辨率下瓶颈位于激活张量搬运而非权重计算，因此全分辨率层收窄至 16 通道控制带宽，深层瓶颈扩展至 64 或 96 通道。",
                    "加法跳连与 BN 折叠" to "解码器用逐元素加法替代通道拼接，将计算图节点从 92 降至 84；部署期将训练用批归一化数学等价地折叠入卷积权重，同会话 A/B 实测将 1080p INT8 延迟降低 17% 至 26%（ANVIL-S 由 17.2 降至 12.8 ms，ANVIL-M 由 20.2 降至 16.7 ms）。",
                )
            } else {
                listOf(
                    "Compute-bound operator subset" to "Standard Conv 3x3 + ReLU achieves 3.2–5.2x INT8 speedup vs. 2.4–2.7x for DWConv + channel attention, while LayerNorm consumes 57% of NAFNet cycles and is unmappable on MediaTek APU.",
                    "Asymmetric channel widths" to "Activation bandwidth dominates at 1080p, so full-resolution stages stay narrow at 16 channels while deep bottleneck stages widen to 64 or 96 channels.",
                    "Additive skips and BN folding" to "Replacing Concat skips with element-wise Add cuts graph ops from 92 to 84, and folding BatchNorm into convolution weights reduces 1080p INT8 latency by 17–26% (ANVIL-S: 17.2 to 12.8 ms; ANVIL-M: 20.2 to 16.7 ms).",
                )
            },
        )

        AnvilUNetDiagram(locale = locale)

        PaperParagraph(
            if (isZh) {
                "由于网络不含循环光流状态、残差输出动态范围收窄在 ±0.25 以内且不含 grid_sample，ANVIL 从结构上避开了第 1.2 节定位的三项 INT8 崩溃诱因。"
            } else {
                "With single-pass residual skips, a narrow ±0.25 residual dynamic range, and no grid_sample, ANVIL structurally avoids all three INT8 collapse mechanisms identified in Section 1.2."
            },
        )
    }

    SectionGap()

    // Section 3: Experiments
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        PaperSectionHeading(
            number = "03",
            title = if (isZh) "实验评测：跨芯片延迟、画质取舍与容量缩放" else "Experiments: cross-device latency, quality trade-offs, and scaling",
        )

        PaperParagraph(
            if (isZh) {
                "模型在 Vimeo90K 的 51,313 组训练三元组上仅使用 L1 损失训练，并在 Vimeo90K 测试集 3,782 组与 Xiph 1080p 共 12 段序列 2,662 组三元组上评估 PSNR、SSIM 与 AlexNet LPIPS。延迟测试覆盖三代高通骁龙平台，同时在两代联发科天玑平台的公开 NeuroPilot SDK 上完成了跨厂商全图委托验证。"
            } else {
                "Models are trained on 51,313 Vimeo90K triplets with L1 loss only and evaluated on Vimeo90K test (3,782 triplets) and Xiph 1080p (2,662 triplets across 12 sequences) using PSNR, SSIM, and AlexNet LPIPS. Latency spans three Qualcomm HTP generations plus cross-vendor full-delegation validation on MediaTek Dimensity 9300 and 9400+."
            },
        )

        EditorialTable(
            caption = if (isZh) {
                "表 5：高通三代 HTP 的 1080p INT8 纯网络前向推理耗时（BURST 模式最小延迟）"
            } else {
                "Table 5: Qualcomm HTP INT8 forward-pass latency at 1080p (NPU only, BURST mode)"
            },
            headers = if (isZh) {
                listOf("SoC 平台", "NPU 架构", "ANVIL-S (855K)", "ANVIL-M (2.66M)", "RIFE (360p)", "满足 33.3 ms")
            } else {
                listOf("SoC", "NPU", "ANVIL-S (855K)", "ANVIL-M (2.66M)", "RIFE (360p)", "<= 33.3 ms")
            },
            rows = listOf(
                listOf("SD 7+ Gen 2", "HTP V69", "46.0 ms", "56.6 ms", "45.6 ms", if (isZh) "否（720p: 10.5 ms）" else "No (720p: 10.5 ms)"),
                listOf("SD 8 Gen 2", "HTP V73", "15.5 ms", "20.8 ms", "20.7 ms", if (isZh) "是" else "Yes"),
                listOf("SD 8 Gen 3", "HTP V75", "12.8 ms", "16.7 ms", "14.7 ms", if (isZh) "是" else "Yes"),
            ),
            columnWeights = listOf(1.1f, 0.9f, 1.0f, 1.05f, 0.95f, 1.25f),
            rightAlignedColumns = setOf(2, 3, 4),
            monoColumns = setOf(1, 2, 3, 4),
            highlightRows = setOf(2),
            minTableWidth = 600.dp,
            footnote = if (isZh) {
                "注：在 HTP V75 上，全分辨率 1080p 的 ANVIL-S（12.8 ms）快于仅处理 1/9 像素量的 360p RIFE（14.7 ms）。联发科公开 SDK 路径下 ANVIL-S 在 D9300 与 D9400+ 上全图委托运行耗时分别为 24.4 ms 与 25.5 ms。"
            } else {
                "Note: On HTP V75, full 1080p ANVIL-S (12.8 ms) runs faster than 360p RIFE (14.7 ms) despite processing 9x more pixels. Under MediaTek's public NeuroPilot SDK, ANVIL-S executes fully delegated at 1080p INT8 in 24.4 ms (D9300) and 25.5 ms (D9400+)."
            },
        )

        EditorialTable(
            caption = if (isZh) {
                "表 6：Vimeo90K 与 Xiph 1080p 画质指标与移动端可部署性总览"
            } else {
                "Table 6: Interpolation quality and mobile NPU deployment status on Vimeo90K and Xiph 1080p"
            },
            headers = if (isZh) {
                listOf("方法", "参数量", "Vimeo PSNR", "Vimeo LPIPS", "Xiph PSNR", "Xiph LPIPS", "部署状态")
            } else {
                listOf("Method", "Params", "Vimeo PSNR", "Vimeo LPIPS", "Xiph PSNR", "Xiph LPIPS", "Deployment status")
            },
            rows = if (isZh) {
                listOf(
                    listOf("零参数基准"),
                    listOf("Naive Blend", "0", "25.61", "0.099", "25.32", "0.165", "—"),
                    listOf("MV Blend", "0", "31.20", "0.053", "28.98", "0.115", "—"),
                    listOf("ANVIL（1080p INT8 可部署）"),
                    listOf("ANVIL-S", "855K", "33.45", "0.037", "29.65", "0.154", "可部署 (12.8 ms)"),
                    listOf("ANVIL-M", "2.66M", "33.66", "0.036", "29.74", "0.148", "可部署 (16.7 ms)"),
                    listOf("光流/扭曲参考（移动端受阻）"),
                    listOf("RIFE HDv3 (native)", "3.04M", "34.26", "0.019", "30.04", "0.077", "grid_sample + 循环光流"),
                    listOf("RIFE 360p flow↑", "3.04M", "—", "—", "29.19", "0.113", "INT8 崩溃"),
                    listOf("RIFE 480p flow↑", "3.04M", "—", "—", "29.77", "0.103", "INT8 崩溃"),
                    listOf("架构上限（不可部署）"),
                    listOf("NAFNet-ceiling", "17.1M", "34.58", "0.030", "30.30", "0.175", "LayerNorm 占 57% 周期"),
                )
            } else {
                listOf(
                    listOf("Zero-parameter baselines"),
                    listOf("Naive Blend", "0", "25.61", "0.099", "25.32", "0.165", "—"),
                    listOf("MV Blend", "0", "31.20", "0.053", "28.98", "0.115", "—"),
                    listOf("ANVIL (1080p INT8 deployable)"),
                    listOf("ANVIL-S", "855K", "33.45", "0.037", "29.65", "0.154", "Deployable (12.8 ms)"),
                    listOf("ANVIL-M", "2.66M", "33.66", "0.036", "29.74", "0.148", "Deployable (16.7 ms)"),
                    listOf("Flow/warp baselines (blocked on mobile NPU)"),
                    listOf("RIFE HDv3 (native)", "3.04M", "34.26", "0.019", "30.04", "0.077", "grid_sample + recurrent flow"),
                    listOf("RIFE 360p flow-up", "3.04M", "—", "—", "29.19", "0.113", "INT8 collapse"),
                    listOf("RIFE 480p flow-up", "3.04M", "—", "—", "29.77", "0.103", "INT8 collapse"),
                    listOf("Architecture ceiling (not deployable)"),
                    listOf("NAFNet-ceiling", "17.1M", "34.58", "0.030", "30.30", "0.175", "LayerNorm 57% cycles"),
                )
            },
            columnWeights = listOf(1.35f, 0.65f, 0.8f, 0.8f, 0.8f, 0.8f, 1.55f),
            rightAlignedColumns = setOf(1, 2, 3, 4, 5),
            monoColumns = setOf(1, 2, 3, 4, 5),
            highlightRows = setOf(4, 5),
            minTableWidth = 680.dp,
            footnote = if (isZh) {
                "注：不可部署的桌面光流方法在 Vimeo90K 上可达 35–36 dB（IFRNet 35.80、AMT-S 35.72、EMA-VFI 36.11）。ANVIL-M 与 RIFE 原生版之间 0.6 dB 的 PSNR 差距及约 2 倍的 LPIPS 差距，定量刻画了放弃亚像素光流扭曲的画质代价。"
            } else {
                "Note: Non-deployable desktop models reach 35–36 dB on Vimeo90K (IFRNet 35.80, AMT-S 35.72, EMA-VFI 36.11). The 0.6 dB PSNR and ~2x LPIPS gap between ANVIL-M and native RIFE quantifies the perceptual cost of removing sub-pixel warping."
            },
        )

        PaperFigure(
            src = "/anvil/figures/qualitative.jpg",
            alt = "ANVIL qualitative comparison on Xiph 1080p",
            caption = if (isZh) {
                "图 3：Xiph 1080p 局部 3 倍放大视觉对比（old_town_cross、tractor、riverbed）"
            } else {
                "Fig. 3: Visual comparison on Xiph 1080p (3x insets: old_town_cross, tractor, riverbed)"
            },
            aspectRatio = 1044f / 602f,
            closeText = closeText,
        )

        PaperSubsectionHeading(
            if (isZh) "3.1 预对齐收益与模型容量缩放" else "3.1 Prealignment impact and capacity scaling",
        )

        PaperParagraph(
            if (isZh) {
                "无预对齐的 33K 参数基线 A-small 在 Vimeo90K 上仅得 29.00 dB，低于零参数 MV Blend 的 31.20 dB，证实解码器运动先验是最核心的收益来源。在 1.8K 至 2.66M 参数跨度上，画质随容量持续提升且尚未饱和；多尺度 U-Net 具备最高的画质延迟比，D-mid 升级至 D-unet-s 提升 +0.45 dB 而延迟仅增 1.08 倍。17.1M 参数的 NAFNet 上限模型在相同预对齐输入下达到 34.58 dB，说明距桌面端光流方法约 36 dB 的差距中，约 0.9 dB 来自容量预算，约 1.2 dB 来自残差范式本身的结构上限。"
            } else {
                "A 33K baseline without prealignment (A-small) scores only 29.00 dB on Vimeo90K—below zero-parameter MV Blend (31.20 dB)—confirming MV prealignment as the largest single gain. Across 1.8K to 2.66M parameters, quality scales smoothly without saturation, with multi-scale U-Net delivering the highest quality-per-latency gain (+0.45 dB at 1.08x latency). The 17.1M NAFNet ceiling reaches 34.58 dB on identical prealigned inputs, partitioning the gap to desktop flow methods into ~0.9 dB capacity and ~1.2 dB structural residual limit."
            },
        )

        AnvilScalingChart(locale = locale)
    }

    SectionGap()

    // Section 4: End-to-End System Validation
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        PaperSectionHeading(
            number = "04",
            title = if (isZh) "端到端系统验证：mpv-android 30 分钟连续播放" else "End-to-end system validation in mpv-android",
        )

        PaperParagraph(
            if (isZh) {
                "为检验真实播放负载下的表现，本文将完整 ANVIL 管线实现为开源播放器 mpv-android 的视频滤镜 vf_anvil，在单颗骁龙 8 Gen 3 上协同运行 FFmpeg H.264 软解与矢量导出、Vulkan 计算着色器与 QNN HTP 推理。将 12.8 ms 纯 NPU 耗时收敛至 28.4 ms 端到端中位耗时，依赖三项系统工程优化："
            } else {
                "The full pipeline is implemented as a video filter (vf_anvil) inside an open-source mpv-android fork on SM8650, running concurrent FFmpeg H.264 software decode with MV export, Vulkan compute shaders, and QNN HTP inference. Keeping end-to-end latency at 28.4 ms median relies on three system optimizations:"
            },
        )

        PaperBulletList(
            if (isZh) {
                listOf(
                    "GPU 融合量化" to "在单次 Vulkan 派发中合并流场上采样、重映射、混合与 INT8 量化，直接输出约 12 MB 的 uint8 缓冲，省去约 71 MB FP32 中间张量传输，将 CPU 至 HTP 拷贝从约 8 ms 压至 0.9 ms。",
                    "双缓冲异步流水线" to "独立推理线程配合双缓冲队列，使第 N+1 帧的 CPU/GPU 准备与第 N 帧的 HTP 推理并行重叠。",
                    "GPU 后处理" to "将反量化、残差叠加与 RGB 转 YUV420 迁入 GPU 计算着色器，替代此前在大小核调度下波动剧烈的 11 至 21 ms CPU 路径，稳定至 3.3 ms。",
                )
            } else {
                listOf(
                    "GPU-side fused quantization" to "A single Vulkan dispatch fuses upsampling, warping, blending, and INT8 quantization into a 12 MB uint8 buffer instead of ~71 MB of float32 tensors, cutting CPU-to-HTP copy from ~8 ms to 0.9 ms.",
                    "Double-buffered pipelined HTP" to "A dedicated inference thread overlaps CPU/GPU prep for frame N+1 with HTP execution for frame N.",
                    "GPU post-processing" to "Dequantization, residual addition, and RGB-to-YUV420 run in a 3.3 ms GPU shader instead of an erratic 11–21 ms CPU path.",
                )
            },
        )

        EditorialTable(
            caption = if (isZh) {
                "表 7：SM8650 上 ANVIL-S 1080p INT8 端到端五阶段中位耗时（30 分钟连续 54,623 帧对）"
            } else {
                "Table 7: End-to-end per-stage median latency on SM8650 (ANVIL-S 1080p INT8, 54,623 frame pairs)"
            },
            headers = if (isZh) {
                listOf("阶段", "硬件单元", "中位耗时", "执行内容")
            } else {
                listOf("Stage", "Hardware", "Median", "Operation")
            },
            rows = if (isZh) {
                listOf(
                    listOf("P1a", "CPU", "2.9 ms", "ZOH 稠密化 + 4x 降采样 + YUV 打包"),
                    listOf("P1b + P2", "GPU", "3.7 ms", "5x5 中值 + 高斯 σ=2 + 重映射 + INT8 量化"),
                    listOf("Copy", "CPU", "0.9 ms", "12 MB uint8 NHWC 拷贝至 QNN 缓冲区"),
                    listOf("P3", "HTP", "17.0 ms", "INT8 graphExecute（异步流水线重叠）"),
                    listOf("P4", "GPU", "3.3 ms", "反量化 + 残差叠加 + RGB 转 YUV420"),
                    listOf("总计（每帧对）", "全链路", "28.4 ms", "中位数，94.9% 帧对满足 <= 33.3 ms 预算"),
                )
            } else {
                listOf(
                    listOf("P1a", "CPU", "2.9 ms", "ZOH densify + 4x downsample + YUV pack"),
                    listOf("P1b + P2", "GPU", "3.7 ms", "median 5x5 + Gaussian sigma=2 + warp + quant"),
                    listOf("Copy", "CPU", "0.9 ms", "12 MB uint8 NHWC copy to QNN buffer"),
                    listOf("P3", "HTP", "17.0 ms", "INT8 graphExecute (async, pipelined)"),
                    listOf("P4", "GPU", "3.3 ms", "dequant + residual add + RGB to YUV420"),
                    listOf("Total per pair", "End-to-end", "28.4 ms", "median; 94.9% within 33.3 ms budget"),
                )
            },
            columnWeights = listOf(0.95f, 0.75f, 0.85f, 2.45f),
            rightAlignedColumns = setOf(2),
            monoColumns = setOf(0, 1, 2),
            highlightRows = setOf(5),
            minTableWidth = 580.dp,
        )

        PaperParagraph(
            if (isZh) {
                "在 50% 亮度、开启 WiFi 的 30 分钟连续 1080p 播放压测中共记录 54,623 帧对，全帧落盘日志下外壳温度 45 ℃、耗电 16%，采样日志下为 41 ℃ 与 12%。全程呈现三个热阶段："
            } else {
                "Across 30 minutes of continuous 1080p playback at 50% brightness with WiFi on (54,623 logged frame pairs; 45 °C shell and -16% battery under full logging vs. 41 °C and -12% sampled), three thermal regimes emerge:"
            },
        )

        PaperBulletList(
            if (isZh) {
                listOf(
                    "冷机阶段（0–5 分钟）" to "端到端中位 22.2 ms，HTP 14.0 ms。",
                    "温稳态阶段（6–21 分钟）" to "DVFS 降频后升至 28.0 ms，HTP 17.0 ms，仍保留 5.3 ms 余量，掉帧率维持在 2% 至 3%。",
                    "高温阶段（22–30 分钟）" to "触发二级温控后中位升至 31.0 ms，HTP 17.6 ms，掉帧率上升至约 11%。",
                )
            } else {
                listOf(
                    "Cold phase (min 0–5)" to "22.2 ms median end-to-end, HTP 14.0 ms.",
                    "Warm steady state (min 6–21)" to "28.0 ms median under DVFS (HTP 17.0 ms), retaining 5.3 ms margin with 2–3% drops.",
                    "Hot phase (min 22–30)" to "31.0 ms median under second-stage throttling (HTP 17.6 ms), with drop rate rising to ~11%.",
                )
            },
        )

        PaperParagraph(
            if (isZh) {
                "全程 2,795 个超时帧中，80% 为操作系统调度抖动引发的孤立单帧事件，最长连续掉帧 10 帧即 0.33 秒；148 次大于 50 ms 的极端长尾均来自 GPU 调度尖峰而非 HTP 退化。"
            } else {
                "Of the 2,795 over-budget frames (5.1% total), 80% are isolated single-frame OS scheduling jitters with a maximum streak of 10 frames (0.33 s), and all 148 outliers above 50 ms stem from GPU scheduling spikes rather than HTP slowdown."
            },
        )
    }

    SectionGap()

    // Section 5: Discussion & Limitations
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        PaperSectionHeading(
            number = "05",
            title = if (isZh) "讨论与局限" else "Discussion and limitations",
        )

        PaperParagraph(
            if (isZh) {
                "基于 RAFT-Small 在 540p 下计算 Xiph 12 序列的帧间光流幅值 tOF 与扭曲误差 WE（表 8），ANVIL 的扭曲误差 0.027 与 RIFE 持平，但光流幅值偏差 2.09 高于 RIFE 的 1.62，印证 ANVIL 的视觉特征是画面偏柔而非运动错位。高分辨率下预对齐已吸收大部分位移，因此残差网络在 Xiph 1080p 上的增益 +0.67 dB 低于 Vimeo90K 的 +2.25 dB。"
            } else {
                "Temporal evaluation on Xiph 1080p via RAFT-Small (Table 8) shows warping error (WE) matching RIFE at 0.027, while flow-magnitude deviation (tOF_dev) is higher at 2.09 vs. 1.62, confirming ANVIL is smoother rather than less geometrically accurate. At 1080p, prealignment removes most displacement, narrowing the residual gain from +2.25 dB on Vimeo90K to +0.67 dB on Xiph."
            },
        )

        EditorialTable(
            caption = if (isZh) {
                "表 8：Xiph 1080p 时序质量对比（12 序列各 15 组连续帧对）"
            } else {
                "Table 8: Temporal quality on Xiph 1080p (12 sequences, 15 consecutive pairs each)"
            },
            headers = listOf("Method", "tOF", "tOF_dev ↓", "WE ↓"),
            rows = listOf(
                listOf("Ground Truth", "8.93", "—", "0.034"),
                listOf("RIFE HDv3", "7.42", "1.62", "0.027"),
                listOf("ANVIL-S", "6.91", "2.09", "0.027"),
                listOf("ANVIL-M", "6.87", "2.09", "0.027"),
                listOf("MV Blend", "6.13", "2.83", "0.026"),
            ),
            columnWeights = listOf(1.5f, 1f, 1f, 1f),
            rightAlignedColumns = setOf(1, 2, 3),
            monoColumns = setOf(1, 2, 3),
            highlightRows = setOf(2, 3),
            minTableWidth = 440.dp,
        )

        PaperBulletList(
            if (isZh) {
                listOf(
                    "编码参数与 B 帧鲁棒性" to "x264 预设（±0.07 dB）与 CRF 码率因子（+0.12 dB）几乎不影响画质，唯一显著因素是 B 帧（bframes=3 降 1.16 dB）；面对不可控含 B 帧流，播放器仅对相邻参考帧 d_ref = 1 执行补帧，其余直通，覆盖约 50% 帧对即 30 转 45 fps。",
                    "解码接口与功耗边界" to "由于 Android 硬件 MediaCodec 以及 FFmpeg 的 HEVC、VP9、AV1 解码器尚未开放宏块运动矢量导出接口，演示播放器依赖 H.264 软解，带来约 16% 的 30 分钟耗电；长期播放亦需引入温控自适应跳帧。",
                )
            } else {
                listOf(
                    "Encoding and B-frame robustness" to "x264 presets (±0.07 dB) and CRF (+0.12 dB) have negligible impact; B-frames are the only major factor (-1.16 dB at bframes=3), handled on uncontrolled streams by interpolating only d_ref = 1 frames (~50% coverage, 30 to 45 fps).",
                    "Decoder API and battery limits" to "Because Android MediaCodec and FFmpeg's HEVC/VP9/AV1 decoders do not expose macroblock MVs, deployment relies on H.264 software decode (~16% 30-minute battery draw); sustained playback beyond 22 minutes benefits from thermal frame skipping.",
                )
            },
        )
    }
}
