#import "template.typ": *

#let phone-input = sys.inputs.at("phone", default: "")
#let photo-input = sys.inputs.at("photo", default: "")

#let animeko-merged = live("animeko_merged", 44)
#let animeko-stars = live("animeko_stars", 22716)
#let piko-stars = live("piko_stars", 1934)
#let piko-downloads = live("piko_downloads", 61497)
#let bilby-stars = live("bilby_stars", 82)
#let bilby-downloads = live("bilby_downloads", 2588)

#let contacts = (
  contact-link("octicons/mail-16.svg", "mailto:hi@nihildigit.dev", "hi@nihildigit.dev"),
  contact-link("octicons/browser-16.svg", "https://nihildigit.dev", [#text(fill: link-ink, weight: "medium")[作品集 nihildigit.dev]]),
  contact-link("octicons/mark-github-16.svg", "https://github.com/NihilDigit", "github.com/NihilDigit"),
  if phone-input != "" {
    contact-phone(phone-input)
  } else {
    contact-link("brands/telegram.svg", "https://t.me/NihilDigit", "t.me/NihilDigit")
  },
)

#show: cv-doc.with(
  name: "刘士博",
  name-sub: "Shibo Liu",
  contacts: contacts,
  lang: "zh",
  font-size: 9.6pt,
  photo: photo-input,
)

#cv-section[教育经历]

#cv-entry(
  [华北理工大学],
  subtitle: [智能科学与技术，理学学士],
  date: [2023 – 2027],
  above: 3pt,
  below: 4.5pt,
)
- 2027 届本科，专业课程已修完，可随时到岗实习或全职，地点不限、支持远程。大学英语六级 545 分。

#cv-section[项目与开源经历]

#cv-entry(
  title-link("https://github.com/NihilDigit/piko", "Piko"),
  subtitle: [跨平台 PikPak 客户端],
  date: [2025 – 2026],
  meta: meta-row(
    [独立作者],
    stat-star[#thousands(piko-stars) Stars],
    stat-dl[#thousands(piko-downloads) 次下载],
    stat-issue[已解决 52 Issue],
    stat-pr[合入 9 外部 PR],
  ),
  above: 3pt,
)
- *全平台交付*：用 Kotlin 与 Compose Multiplatform 覆盖 Android、Windows、macOS、Linux、iOS 与 iPadOS，配套 CI 自动构建与应用内增量更新。
- *大目录与媒体*：提供多标签工作区与瀑布流预览，支持磁力保存前目录预解析、云端压缩包直读及无损视频截取。

#cv-entry(
  title-link("https://github.com/open-ani/animeko", "open-ani / animeko"),
  subtitle: [跨平台番剧播放器],
  date: [2026],
  meta: meta-row(
    [open-ani 组织成员],
    stat-star[#compact(animeko-stars) 星社区],
    stat-pr[合入 #animeko-merged 个 PR],
  ),
)
- *平台与播放内核*：参与 animeko 与 #ext-link("https://github.com/open-ani/mediamp", "mediamp") 开发，交付 Windows on Arm 原生硬解构建、Linux OpenGL 渲染修复、Win32 触控手写笔与 ExoPlayer 倍速音频。
- *独立库抽离*：实现云端离线下载模块，拆分为独立 Maven KMP 库 #ext-link("https://github.com/NihilDigit/pikpak-kotlin", "pikpak-kotlin")。

#cv-entry(
  title-link("https://nihildigit.dev/tongxing", "TongXing 同行"),
  subtitle: [手机端离线视障避障与本地语音助理],
  date: [2025 – 2026],
  meta: meta-row(
    [项目负责人],
    stat-award[2026 中国大学生计算机设计大赛全国二等奖],
    ext-link("https://github.com/NihilDigit/tongxing", "源码"),
    ext-link("https://nihildigit.dev/tongxing/tongxing-report.pdf", "开发报告"),
  ),
)
- *异构并行与安全抢占*：在骁龙 8 Gen 3 上按硬件单元隔离运行 15 Hz 视觉避障（Hexagon NPU，均值 35.16 ms）、本地 Qwen3-1.7B 语音助理（Adreno GPU）与离线语音识别（CPU），避障告警可即时中断对话播报。
- *端侧 Agent 编排*：针对 1.7B 模型与 4K 窗口易出错、多轮退化的边界，将地图、打车与查票接口按用户意图收拢为 11 个语义组合工具，压缩外部返回并分层复用常驻上下文，降低小模型认知负荷，稳定闭环离线出行任务。

#cv-entry(
  title-link("https://github.com/NihilDigit/bilby", "Bilby"),
  subtitle: [订阅制哔哩哔哩客户端],
  date: [2026],
  meta: meta-row(
    [独立作者],
    stat-star[#bilby-stars Stars],
    stat-dl[#thousands(bilby-downloads) 次下载],
  ),
)
- *产品形态*：面向 Android 与 Windows x64/ARM64，去掉算法推荐与热搜，以主动订阅流承载日常观看，支持视频与同步字幕听视频无重载切换。
- *按需检索 Agent*：围绕主动查找内容的场景封装 8 个并发检索工具（视频、UP 主、合集与热评），宽屏下与常规搜索并排对照，实时展示检索过程并附带可点击出处。

#cv-section[研究与论文]

#cv-entry(
  title-link("https://nihildigit.dev/anvil", "ANVIL"),
  subtitle: [基于解码器运动矢量的手机 NPU 实时视频插帧],
  date: [2026],
  meta: meta-row(
    [独立第一作者],
    ext-link("https://arxiv.org/abs/2603.26835", "arXiv:2603.26835"),
    ext-link("https://github.com/NihilDigit/ANVIL", "训练与评测代码"),
    ext-link("https://github.com/NihilDigit/mpv-android-anvil", "mpv-android 播放器"),
  ),
  above: 3pt,
)
- *方法*：复用 H.264 解码器运动矢量完成块级预对齐，再由纯卷积网络在 NPU 上做 INT8 残差细化，避开移动端空间重采样受限与光流量化崩溃。
- *实测*：骁龙 8 Gen 3 NPU 上 1080p 推理 12.8 ms，接入 mpv-android 实现 30 分钟 1080p 实时播放，中位帧耗时 28.4 ms。

#cv-entry(
  title-link("https://github.com/NihilDigit/RAFNet", "RAFNet"),
  subtitle: [密集课堂行为识别多模态融合网络],
  date: [2026],
  meta: [第三作者，在投 #emph[The Visual Computer]],
  above: 8pt,
  below: 2pt,
)

#cv-section[竞赛与荣誉]

- *2026 中国大学生计算机设计大赛*：全国二等奖，项目负责人，#ext-link("https://nihildigit.dev/tongxing/4c2026-certificate.pdf", "证书编号 2026023242")。
- *2024 亚太地区大学生数学建模竞赛（APMCM）*：二等奖。
