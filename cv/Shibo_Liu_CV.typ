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
  contact-link("octicons/browser-16.svg", "https://nihildigit.dev", [#text(fill: link-ink, weight: "medium")[Portfolio: nihildigit.dev]]),
  contact-link("octicons/mark-github-16.svg", "https://github.com/NihilDigit", "github.com/NihilDigit"),
  if phone-input != "" {
    contact-phone(phone-input)
  } else {
    contact-link("brands/telegram.svg", "https://t.me/NihilDigit", "t.me/NihilDigit")
  },
)

#show: cv-doc.with(
  name: "Shibo Liu",
  contacts: contacts,
  lang: "en",
  font-size: 9.4pt,
  photo: photo-input,
)

#cv-section[Education]

#cv-entry(
  [North China University of Science and Technology],
  subtitle: [B.S., Intelligence Science & Technology],
  date: [2023 – 2027],
  above: 3pt,
  below: 4.5pt,
)
- Class of 2027; all coursework completed, immediately available for internships or full-time roles, on-site or remote. CET-6: 545.

#cv-section[Projects & Open Source]

#cv-entry(
  title-link("https://github.com/NihilDigit/piko", "Piko"),
  subtitle: [Cross-Platform PikPak Client],
  date: [2025 – 2026],
  meta: meta-row(
    [Sole author],
    stat-star[#thousands(piko-stars) stars],
    stat-dl[#thousands(piko-downloads) downloads],
    stat-issue[52 closed issues],
    stat-pr[9 external PRs],
  ),
  above: 3pt,
)
- *Cross-platform delivery*: Built in Kotlin and Compose Multiplatform for Android, Windows, macOS, Linux, iOS, and iPadOS, with CI builds and in-app delta updates.
- *Large-library workflows*: Multi-tab workspace with waterfall previews, pre-save magnet tree inspection, direct cloud archive browsing, and lossless clip cutting.

#cv-entry(
  title-link("https://github.com/open-ani/animeko", "open-ani / animeko"),
  subtitle: [Multiplatform Anime Player],
  date: [2026],
  meta: meta-row(
    [Organization member],
    stat-star[#compact(animeko-stars)-star repo],
    stat-pr[#animeko-merged merged PRs],
  ),
)
- *Platform & playback*: Contributed across animeko and #ext-link("https://github.com/open-ani/mediamp", "mediamp"), shipping Windows on Arm native builds with hardware decoding, Linux OpenGL fixes, Win32 touch/stylus input, and ExoPlayer speed audio.
- *Library extraction*: Built cloud torrent acquisition and extracted #ext-link("https://github.com/NihilDigit/pikpak-kotlin", "pikpak-kotlin") as a standalone Maven KMP library.

#cv-entry(
  title-link("https://nihildigit.dev/tongxing", "TongXing"),
  subtitle: [On-Device Assistive Vision & Voice Agent],
  date: [2025 – 2026],
  meta: meta-row(
    [Project lead],
    stat-award[2026 Chinese Collegiate Computing Competition National 2nd Prize],
    ext-link("https://github.com/NihilDigit/tongxing", "Code"),
    ext-link("https://nihildigit.dev/tongxing/tongxing-report.pdf", "Report"),
  ),
)
- *Heterogeneous runtime*: Runs 15 Hz obstacle perception on Hexagon NPU (35.16 ms mean), local Qwen3-1.7B on Adreno GPU, and offline ASR on CPU on one Snapdragon 8 Gen 3 phone, with safety-preemptive interruption.
- *On-device agent orchestration*: Reduces cognitive load for a 1.7B model within a 4K window by collapsing fragmented map, ride-hailing, and rail APIs into 11 intent-level composite tools, compacting tool outputs, and reusing layered KV-cache context to close offline tasks reliably.

#cv-entry(
  title-link("https://github.com/NihilDigit/bilby", "Bilby"),
  subtitle: [Subscription-Only Bilibili Client],
  date: [2026],
  meta: meta-row(
    [Sole author],
    stat-star[#bilby-stars stars],
    stat-dl[#thousands(bilby-downloads) downloads],
  ),
)
- *Focused product*: Built for Android and Windows x64/ARM64; removes algorithmic feeds and trending tabs in favor of chronological subscriptions, with zero-reload switching between video and synced-caption audio.
- *On-demand search agent*: Exposes 8 concurrent lookup tools (videos, creators, collections, and top comments) for active discovery, running side-by-side with standard search on wide screens with live step progress and clickable citations.

#cv-section[Research & Publications]

#cv-entry(
  title-link("https://nihildigit.dev/anvil", "ANVIL"),
  subtitle: [Decoder-Motion-Guided Video Frame Interpolation on Mobile NPUs],
  date: [2026],
  meta: meta-row(
    [Sole author],
    ext-link("https://arxiv.org/abs/2603.26835", "arXiv:2603.26835"),
    ext-link("https://github.com/NihilDigit/ANVIL", "Code"),
    ext-link("https://github.com/NihilDigit/mpv-android-anvil", "mpv-android player"),
  ),
  above: 3pt,
)
- *Method*: Reuses H.264 decoder motion vectors for block-level pre-alignment followed by pure-convolution INT8 NPU refinement, bypassing mobile resampling limits and optical-flow quantization collapse.
- *Validation*: Runs 1080p inference in 12.8 ms on Snapdragon 8 Gen 3 Hexagon NPU and sustains 30-minute real-time 1080p playback in mpv-android at 28.4 ms median frame time.

#cv-entry(
  title-link("https://github.com/NihilDigit/RAFNet", "RAFNet"),
  subtitle: [Multimodal Fusion Network for Dense Classroom Behavior Recognition],
  date: [2026],
  meta: [Third author, under review at #emph[The Visual Computer]],
  above: 8pt,
  below: 2pt,
)

#cv-section[Awards]

- *2026 Chinese Collegiate Computing Competition*: National Second Prize, Project Lead, #ext-link("https://nihildigit.dev/tongxing/4c2026-certificate.pdf", "No. 2026023242").
- *APMCM 2024*: Second Prize, Asia and Pacific Mathematical Contest in Modeling.
