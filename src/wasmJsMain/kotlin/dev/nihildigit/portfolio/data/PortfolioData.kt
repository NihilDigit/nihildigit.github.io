package dev.nihildigit.portfolio.data

import dev.nihildigit.portfolio.AppLocale
import dev.nihildigit.portfolio.fetchText
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

@Serializable
data class PrLink(
    val label: String,
    val href: String,
)

@Serializable
data class ContributionItem(
    val status: String = "done",
    val diffstat: String = "",
    val label: String,
    val date: String? = null,
    val links: List<PrLink> = emptyList(),
    val sortLines: Int = 0,
    val sortTime: Long = 0L,
)

data class GalleryShot(
    val labelEn: String,
    val labelZh: String,
    val lightEn: String,
    val darkEn: String,
    val lightZh: String = lightEn,
    val darkZh: String = darkEn,
    val aspectRatio: Float,
) {
    fun label(locale: AppLocale): String = if (locale == AppLocale.ZH) labelZh else labelEn
    fun url(locale: AppLocale, dark: Boolean): String = when {
        locale == AppLocale.ZH && dark -> darkZh
        locale == AppLocale.ZH && !dark -> lightZh
        dark -> darkEn
        else -> lightEn
    }
}

data class ActionLink(
    val labelEn: String,
    val labelZh: String,
    val href: String,
) {
    fun label(locale: AppLocale): String = if (locale == AppLocale.ZH) labelZh else labelEn
}

data class UpstreamPatch(
    val project: String,
    val descEn: String,
    val descZh: String,
    val diffstat: String,
    val links: List<PrLink>,
) {
    fun desc(locale: AppLocale): String = if (locale == AppLocale.ZH) descZh else descEn
}

data class PaperItem(
    val year: String,
    val title: String,
    val authors: String,
    val venueEn: String,
    val venueZh: String,
    val statusEn: String,
    val statusZh: String,
    val isPreprint: Boolean,
    val summaryEn: String,
    val summaryZh: String,
    val metrics: List<Pair<String, String>>,
    val metricsZh: List<Pair<String, String>>,
    val links: List<ActionLink>,
)

data class VideoDemoItem(
    val labelEn: String,
    val labelZh: String,
    val videoSrc: String,
    val posterSrc: String,
    val captionEn: String,
    val captionZh: String,
    val aspectRatio: Float,
) {
    fun label(locale: AppLocale): String = if (locale == AppLocale.ZH) labelZh else labelEn
    fun caption(locale: AppLocale): String = if (locale == AppLocale.ZH) captionZh else captionEn
}

data class ScreenShotCaption(
    val labelEn: String,
    val labelZh: String,
    val src: String,
    val aspectRatio: Float,
) {
    fun label(locale: AppLocale): String = if (locale == AppLocale.ZH) labelZh else labelEn
}

data class LiveStats(
    val pikoStars: Int = 1934,
    val pikoForks: Int = 101,
    val pikoClosedIssues: Int = 52,
    val pikoExternalPrs: Int = 9,
    val pikoDownloads: Int = 61497,
    val bilbyStars: Int = 82,
    val bilbyForks: Int = 4,
    val bilbyClosedIssues: Int = 2,
    val bilbyExternalPrs: Int = 10,
    val bilbyDownloads: Int = 2588,
    val animekoStars: Int = 22716,
    val animekoForks: Int = 707,
    val openAniPrs: List<ContributionItem> = emptyList(),
)

private val PACKAGE_ASSET_SUFFIXES = listOf(
    ".apk",
    ".aab",
    ".msi",
    ".exe",
    ".msix",
    ".zip",
    ".7z",
    ".ipa",
    ".dmg",
    ".pkg",
    ".appimage",
    ".deb",
    ".rpm",
    ".tar.gz",
    ".tar.xz",
    ".patch",
    ".delta",
)

private fun isInstallablePackageAsset(name: String): Boolean {
    val low = name.lowercase()
    return PACKAGE_ASSET_SUFFIXES.any { low.endsWith(it) }
}

object PortfolioRepository {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun loadBundledPrs(): List<ContributionItem> {
        val raw = fetchText("/data/openAniPullRequests.json") ?: return emptyList()
        return runCatching {
            json.decodeFromString<List<ContributionItem>>(raw)
                .filter { it.status == "done" }
        }.getOrDefault(emptyList())
    }

    suspend fun loadBundledLiveStats(base: LiveStats): LiveStats {
        val raw = fetchText("/data/liveStats.json") ?: return base
        return runCatching {
            val obj = json.parseToJsonElement(raw).jsonObject
            fun optInt(key: String, fallback: Int): Int =
                obj[key]?.jsonPrimitive?.intOrNull ?: fallback
            base.copy(
                pikoStars = optInt("piko_stars", base.pikoStars),
                pikoForks = optInt("piko_forks", base.pikoForks),
                pikoClosedIssues = optInt("piko_closed_issues", base.pikoClosedIssues),
                pikoExternalPrs = optInt("piko_external_prs", base.pikoExternalPrs),
                pikoDownloads = optInt("piko_downloads", base.pikoDownloads),
                bilbyStars = optInt("bilby_stars", base.bilbyStars),
                bilbyForks = optInt("bilby_forks", base.bilbyForks),
                bilbyClosedIssues = optInt("bilby_closed_issues", base.bilbyClosedIssues),
                bilbyExternalPrs = optInt("bilby_external_prs", base.bilbyExternalPrs),
                bilbyDownloads = optInt("bilby_downloads", base.bilbyDownloads),
                animekoStars = optInt("animeko_stars", base.animekoStars),
                animekoForks = optInt("animeko_forks", base.animekoForks),
            )
        }.getOrDefault(base)
    }

    suspend fun fetchRepoMeta(repo: String): Pair<Int, Int>? {
        val raw = fetchText("https://api.github.com/repos/$repo") ?: return null
        return runCatching {
            val obj = json.parseToJsonElement(raw).jsonObject
            val stars = obj["stargazers_count"]?.jsonPrimitive?.intOrNull ?: return null
            val forks = obj["forks_count"]?.jsonPrimitive?.intOrNull ?: 0
            stars to forks
        }.getOrNull()
    }

    suspend fun fetchClosedIssueCount(repo: String): Int? {
        val raw = fetchText("https://api.github.com/search/issues?q=repo:$repo+type:issue+is:closed+reason:completed&per_page=1")
            ?: return null
        return runCatching {
            json.parseToJsonElement(raw).jsonObject["total_count"]?.jsonPrimitive?.intOrNull
        }.getOrNull()
    }

    suspend fun fetchExternalMergedPrCount(repo: String): Int? {
        val raw = fetchText("https://api.github.com/search/issues?q=repo:$repo+type:pr+is:merged+-author:NihilDigit&per_page=1")
            ?: return null
        return runCatching {
            json.parseToJsonElement(raw).jsonObject["total_count"]?.jsonPrimitive?.intOrNull
        }.getOrNull()
    }

    suspend fun fetchReleaseDownloads(repo: String): Int? {
        val raw = fetchText("https://api.github.com/repos/$repo/releases?per_page=100") ?: return null
        return runCatching {
            val arr = json.parseToJsonElement(raw).jsonArray
            var sum = 0
            for (rel in arr) {
                val assets = rel.jsonObject["assets"]?.jsonArray ?: continue
                for (asset in assets) {
                    val obj = asset.jsonObject
                    val name = obj["name"]?.jsonPrimitive?.content.orEmpty()
                    if (isInstallablePackageAsset(name)) {
                        sum += obj["download_count"]?.jsonPrimitive?.intOrNull ?: 0
                    }
                }
            }
            sum.takeIf { it > 0 }
        }.getOrNull()
    }
}

fun formatExactCount(n: Int): String {
    val s = n.toString()
    if (s.length <= 3) return s
    val out = StringBuilder(s.length + s.length / 3)
    val firstGroup = s.length % 3
    if (firstGroup > 0) {
        out.append(s, 0, firstGroup)
    }
    var i = firstGroup
    while (i < s.length) {
        if (out.isNotEmpty()) out.append(',')
        out.append(s, i, i + 3)
        i += 3
    }
    return out.toString()
}

object PortfolioContent {
    const val PRIMARY_EMAIL = "hi@nihildigit.dev"
    const val SCHOOL_EMAIL = "spencerliu@stu.ncst.edu.cn"
    const val GITHUB_URL = "https://github.com/NihilDigit"
    const val TELEGRAM_URL = "https://t.me/NihilDigit"
    const val ORCID_URL = "https://orcid.org/0009-0004-9426-3713"

    val pikoGallery = listOf(
        GalleryShot(
            labelEn = "Waterfall & feed",
            labelZh = "瀑布流与信息流",
            lightEn = "/media/piko/feed-en.avif",
            darkEn = "/media/piko/feed-en-dark.avif",
            lightZh = "/media/piko/feed.avif",
            darkZh = "/media/piko/feed-dark.avif",
            aspectRatio = 1572f / 996f,
        ),
        GalleryShot(
            labelEn = "Adaptive workspace",
            labelZh = "自适应工作区",
            lightEn = "/media/piko/hero-en.avif",
            darkEn = "/media/piko/hero-en-dark.avif",
            lightZh = "/media/piko/hero.avif",
            darkZh = "/media/piko/hero-dark.avif",
            aspectRatio = 1760f / 1040f,
        ),
        GalleryShot(
            labelEn = "Links & archives",
            labelZh = "链接与压缩包",
            lightEn = "/media/piko/links-en.avif",
            darkEn = "/media/piko/links-en-dark.avif",
            lightZh = "/media/piko/links.avif",
            darkZh = "/media/piko/links-dark.avif",
            aspectRatio = 1552f / 996f,
        ),
        GalleryShot(
            labelEn = "File & media tools",
            labelZh = "文件与媒体工具",
            lightEn = "/media/piko/tools-en.avif",
            darkEn = "/media/piko/tools-en-dark.avif",
            lightZh = "/media/piko/tools.avif",
            darkZh = "/media/piko/tools-dark.avif",
            aspectRatio = 1600f / 1020f,
        ),
        GalleryShot(
            labelEn = "Layout & player customization",
            labelZh = "界面与播放器自定义",
            lightEn = "/media/piko/customize-en.avif",
            darkEn = "/media/piko/customize-en-dark.avif",
            lightZh = "/media/piko/customize.avif",
            darkZh = "/media/piko/customize-dark.avif",
            aspectRatio = 1600f / 1020f,
        ),
    )

    val bilbyGallery = listOf(
        GalleryShot(
            labelEn = "Subscriptions",
            labelZh = "订阅流",
            lightEn = "/media/bilby/feed.avif",
            darkEn = "/media/bilby/feed-dark.avif",
            aspectRatio = 2560f / 1618f,
        ),
        GalleryShot(
            labelEn = "Agent search",
            labelZh = "Agent 检索",
            lightEn = "/media/bilby/agent.avif",
            darkEn = "/media/bilby/agent-dark.avif",
            aspectRatio = 2560f / 1618f,
        ),
        GalleryShot(
            labelEn = "Library",
            labelZh = "媒体库",
            lightEn = "/media/bilby/library.avif",
            darkEn = "/media/bilby/library-dark.avif",
            aspectRatio = 2560f / 1618f,
        ),
        GalleryShot(
            labelEn = "Dual-pane player",
            labelZh = "双栏播放",
            lightEn = "/media/bilby/video.avif",
            darkEn = "/media/bilby/video-dark.avif",
            aspectRatio = 2560f / 1618f,
        ),
    )

    val animekoGallery = listOf(
        GalleryShot(
            labelEn = "Desktop home",
            labelZh = "桌面端追番主页",
            lightEn = "/media/animeko/pc-home.avif",
            darkEn = "/media/animeko/pc-home.avif",
            aspectRatio = 16f / 10f,
        ),
        GalleryShot(
            labelEn = "Danmaku player",
            labelZh = "弹幕全屏播放",
            lightEn = "/media/animeko/player-fullscreen.avif",
            darkEn = "/media/animeko/player-fullscreen.avif",
            aspectRatio = 16f / 10f,
        ),
        GalleryShot(
            labelEn = "Search & discovery",
            labelZh = "新番检索",
            lightEn = "/media/animeko/pc-search.avif",
            darkEn = "/media/animeko/pc-search.avif",
            aspectRatio = 16f / 10f,
        ),
        GalleryShot(
            labelEn = "Subject details",
            labelZh = "番剧详情",
            lightEn = "/media/animeko/pc-search-detail.avif",
            darkEn = "/media/animeko/pc-search-detail.avif",
            aspectRatio = 16f / 10f,
        ),
    )

    val tongxingSafetyDemos = listOf(
        VideoDemoItem(
            labelEn = "Street walking",
            labelZh = "街道行走降噪",
            videoSrc = "/tongxing/videos/street.mp4",
            posterSrc = "/tongxing/posters/street.jpg",
            captionEn = "Parked roadside objects stay silent while approaching pedestrians trigger an upgraded warning.",
            captionZh = "路边静止物体保持静音，迎面靠近的行人触发告警升级。",
            aspectRatio = 1302f / 1280f,
        ),
        VideoDemoItem(
            labelEn = "Thin pole obstacle",
            labelZh = "细杆障碍兜底",
            videoSrc = "/tongxing/videos/pole.mp4",
            posterSrc = "/tongxing/posters/pole.jpg",
            captionEn = "A narrow pole missed by standard bounding-box detection is recovered by foreground segmentation.",
            captionZh = "常规目标检测框漏掉的路边细杆，由前景语义分割补充检出。",
            aspectRatio = 1302f / 1280f,
        ),
        VideoDemoItem(
            labelEn = "Crowded flow",
            labelZh = "密集人流跟踪",
            videoSrc = "/tongxing/videos/pedestrian.mp4",
            posterSrc = "/tongxing/posters/pedestrian.jpg",
            captionEn = "Multi-object tracking stabilizes target identities across frames so voice alerts do not flicker.",
            captionZh = "多目标跟踪跨帧维持目标身份，避免人多时语音提示频繁跳变。",
            aspectRatio = 1302f / 1280f,
        ),
    )

    val tongxingAppScreens = listOf(
        ScreenShotCaption(
            labelEn = "Ride hailing",
            labelZh = "语音打车结果",
            src = "/tongxing/screens/call-taxi-result.jpg",
            aspectRatio = 1264f / 2780f,
        ),
        ScreenShotCaption(
            labelEn = "Train tickets",
            labelZh = "车票查询",
            src = "/tongxing/screens/train.jpg",
            aspectRatio = 1264f / 2780f,
        ),
        ScreenShotCaption(
            labelEn = "Screen reading",
            labelZh = "屏幕内容朗读",
            src = "/tongxing/screens/screen-reading-result.jpg",
            aspectRatio = 1264f / 2780f,
        ),
    )

    val upstreamPatches = listOf(
        UpstreamPatch(
            project = "CMake",
            descEn = "Enable ARM64 BCJ filters in bundled liblzma",
            descZh = "为内置 liblzma 启用 ARM64 BCJ 过滤器以提升压缩率",
            diffstat = "+54/-0",
            links = listOf(PrLink("!12202", "https://gitlab.kitware.com/cmake/cmake/-/merge_requests/12202")),
        ),
        UpstreamPatch(
            project = "fresh",
            descEn = "Vi-mode register behavior and Windows ARM64 releases",
            descZh = "完善终端编辑器 Vi 模式寄存器行为并构建 Windows ARM64 发布版",
            diffstat = "+847/-179",
            links = listOf(
                PrLink("#2368", "https://github.com/sinelaw/fresh/pull/2368"),
                PrLink("#2353", "https://github.com/sinelaw/fresh/pull/2353"),
            ),
        ),
        UpstreamPatch(
            project = "pikpakcli",
            descEn = "Download a clipped time range of a remote video",
            descZh = "支持按指定时间区间流式截取并下载远端视频片段",
            diffstat = "+496/-140",
            links = listOf(PrLink("#64", "https://github.com/52funny/pikpakcli/pull/64")),
        ),
        UpstreamPatch(
            project = "media-kit",
            descEn = "Windows ARM64 libmpv support for Kazumi",
            descZh = "为 Kazumi 补齐 Windows ARM64 架构下的 libmpv 原生播放支持",
            diffstat = "+45/-4",
            links = listOf(PrLink("#34", "https://github.com/Predidit/media-kit/pull/34")),
        ),
        UpstreamPatch(
            project = "DankMaterialShell",
            descEn = "Show WiFi connection progress feedback",
            descZh = "在 Linux 桌面外壳中补齐 WiFi 连接过程状态反馈",
            diffstat = "+59/-13",
            links = listOf(PrLink("#2684", "https://github.com/AvengeMedia/DankMaterialShell/pull/2684")),
        ),
        UpstreamPatch(
            project = "llama.cpp",
            descEn = "Diagnose CJK tool-call history pollution",
            descZh = "定位并复现中文工具调用多轮历史污染问题",
            diffstat = "Issue",
            links = listOf(PrLink("#19391", "https://github.com/ggml-org/llama.cpp/issues/19391")),
        ),
    )

    val papers = listOf(
        PaperItem(
            year = "2026",
            title = "ANVIL: Accelerator-Native Video Interpolation via Codec Motion Vector Priors",
            authors = "Shibo Liu",
            venueEn = "arXiv:2603.26835",
            venueZh = "arXiv:2603.26835",
            statusEn = "Preprint (sole author)",
            statusZh = "独立一作预印本",
            isPreprint = true,
            summaryEn = "Reuses H.264/AVC decoder motion vectors to pre-align input frames instead of running INT8-fragile optical flow networks on mobile NPUs. Sustains real-time 30-to-60 fps playback inside a fork of mpv-android on Snapdragon 8 Gen 3.",
            summaryZh = "复用 H.264 解码器运动矢量预对齐输入帧，绕开在 8 位整数量化下崩溃的光流估计与迭代采样算子，在骁龙 8 Gen 3 NPU 与 mpv-android 播放器中实现 1080p 实时 30 转 60 帧插帧。",
            metrics = listOf(
                "12.8 ms" to "1080p INT8 NPU inference",
                "28.4 ms" to "Median end-to-end playback",
                "94.9%" to "Frames within 33.3 ms budget",
            ),
            metricsZh = listOf(
                "12.8 ms" to "1080p INT8 NPU 单帧推理",
                "28.4 ms" to "播放器端到端中位延迟",
                "94.9%" to "满足 33.3 ms 实时预算比例",
            ),
            links = listOf(
                ActionLink("arXiv", "arXiv 论文", "https://arxiv.org/abs/2603.26835"),
                ActionLink("Training code", "训练代码", "https://github.com/NihilDigit/anvil"),
                ActionLink("Mobile player", "端侧播放器", "https://github.com/NihilDigit/mpv-android-anvil"),
            ),
        ),
        PaperItem(
            year = "2026",
            title = "RAFNet: A Relation-Aware Adaptive Fusion Network for Dense Classroom Student Behavior Recognition",
            authors = "Yongying Xia*, Elankovan A. Sundararajan, Shibo Liu, Lei Xiao",
            venueEn = "The Visual Computer (Springer)",
            venueZh = "The Visual Computer (Springer)",
            statusEn = "Under review (3rd author)",
            statusZh = "审稿中（第三作者）",
            isPreprint = false,
            summaryEn = "Fuses pretrained hypergraph peer-relation embeddings with ConvNeXt-Base visual features through a sample-wise entropy-regularized gate. Third-author contribution covering experiment design, evaluation, and ablation studies.",
            summaryZh = "通过样本级门控融合超图同伴关系嵌入与 ConvNeXt-Base 视觉特征，用于密集课堂场景下的学生行为识别。本人为第三作者，负责实验设计、评估与消融分析。",
            metrics = listOf(
                "63.08" to "Macro F1 on NCST Classroom",
                "96.76" to "Cross-dataset Macro F1 on SCB3-U",
            ),
            metricsZh = listOf(
                "63.08" to "NCST Classroom Macro F1",
                "96.76" to "SCB3-U 跨数据集 Macro F1",
            ),
            links = listOf(
                ActionLink("GitHub", "代码仓库", "https://github.com/NihilDigit/RAFNet"),
            ),
        ),
    )
}
