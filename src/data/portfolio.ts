import fs from 'node:fs';
import path from 'node:path';

export interface PrLink {
  label: string;
  href: string;
}

export interface ContributionItem {
  status: string;
  diffstat: string;
  label: string;
  date?: string | null;
  links: PrLink[];
  sortLines: number;
  sortTime: number;
}

export interface GalleryShot {
  labelEn: string;
  labelZh: string;
  lightEn: string;
  darkEn: string;
  lightZh: string;
  darkZh: string;
  aspectRatio: number;
}

export interface ActionLink {
  labelEn: string;
  labelZh: string;
  href: string;
}

export interface UpstreamPatch {
  project: string;
  descEn: string;
  descZh: string;
  diffstat: string;
  links: PrLink[];
}

export interface PaperItem {
  year: string;
  title: string;
  authors: string;
  venueEn: string;
  venueZh: string;
  statusEn: string;
  statusZh: string;
  isPreprint: boolean;
  summaryEn: string;
  summaryZh: string;
  metrics: [string, string][];
  metricsZh: [string, string][];
  links: ActionLink[];
}

export interface VideoDemoItem {
  labelEn: string;
  labelZh: string;
  videoSrc: string;
  posterSrc: string;
  captionEn: string;
  captionZh: string;
  aspectRatio: number;
}

export interface ScreenShotCaption {
  labelEn: string;
  labelZh: string;
  src: string;
  aspectRatio: number;
}

export interface LiveStats {
  pikoStars: number;
  pikoForks: number;
  pikoClosedIssues: number;
  pikoExternalPrs: number;
  pikoDownloads: number;
  bilbyStars: number;
  bilbyForks: number;
  bilbyClosedIssues: number;
  bilbyExternalPrs: number;
  bilbyDownloads: number;
  animekoStars: number;
  animekoForks: number;
  openAniPrs: ContributionItem[];
}

export function formatExactCount(n: number): string {
  return n.toLocaleString('en-US');
}

export function loadBuildStats(): LiveStats {
  const base: LiveStats = {
    pikoStars: 1934,
    pikoForks: 101,
    pikoClosedIssues: 52,
    pikoExternalPrs: 9,
    pikoDownloads: 61497,
    bilbyStars: 82,
    bilbyForks: 4,
    bilbyClosedIssues: 2,
    bilbyExternalPrs: 10,
    bilbyDownloads: 2588,
    animekoStars: 22716,
    animekoForks: 707,
    openAniPrs: [],
  };

  try {
    const statsPath = path.resolve(process.cwd(), 'public/data/liveStats.json');
    if (fs.existsSync(statsPath)) {
      const obj = JSON.parse(fs.readFileSync(statsPath, 'utf-8'));
      const optInt = (k: string, fb: number) =>
        typeof obj[k] === 'number' && Number.isFinite(obj[k]) ? obj[k] : fb;
      base.pikoStars = optInt('piko_stars', base.pikoStars);
      base.pikoForks = optInt('piko_forks', base.pikoForks);
      base.pikoClosedIssues = optInt('piko_closed_issues', base.pikoClosedIssues);
      base.pikoExternalPrs = optInt('piko_external_prs', base.pikoExternalPrs);
      base.pikoDownloads = optInt('piko_downloads', base.pikoDownloads);
      base.bilbyStars = optInt('bilby_stars', base.bilbyStars);
      base.bilbyForks = optInt('bilby_forks', base.bilbyForks);
      base.bilbyClosedIssues = optInt('bilby_closed_issues', base.bilbyClosedIssues);
      base.bilbyExternalPrs = optInt('bilby_external_prs', base.bilbyExternalPrs);
      base.bilbyDownloads = optInt('bilby_downloads', base.bilbyDownloads);
      base.animekoStars = optInt('animeko_stars', base.animekoStars);
      base.animekoForks = optInt('animeko_forks', base.animekoForks);
    }
  } catch {
    // fallback to defaults
  }

  try {
    const prsPath = path.resolve(process.cwd(), 'public/data/openAniPullRequests.json');
    if (fs.existsSync(prsPath)) {
      const list = JSON.parse(fs.readFileSync(prsPath, 'utf-8')) as ContributionItem[];
      base.openAniPrs = list.filter((it) => it.status === 'done');
    }
  } catch {
    // fallback to empty
  }

  return base;
}

export const PortfolioContent = {
  PRIMARY_EMAIL: 'hi@nihildigit.dev',
  SCHOOL_EMAIL: 'spencerliu@stu.ncst.edu.cn',
  GITHUB_URL: 'https://github.com/NihilDigit',
  TELEGRAM_URL: 'https://t.me/NihilDigit',
  ORCID_URL: 'https://orcid.org/0009-0004-9426-3713',

  pikoGallery: [
    {
      labelEn: 'Waterfall & feed',
      labelZh: '瀑布流与信息流',
      lightEn: '/media/piko/feed-en.avif',
      darkEn: '/media/piko/feed-en-dark.avif',
      lightZh: '/media/piko/feed.avif',
      darkZh: '/media/piko/feed-dark.avif',
      aspectRatio: 1572 / 996,
    },
    {
      labelEn: 'Adaptive workspace',
      labelZh: '自适应工作区',
      lightEn: '/media/piko/hero-en.avif',
      darkEn: '/media/piko/hero-en-dark.avif',
      lightZh: '/media/piko/hero.avif',
      darkZh: '/media/piko/hero-dark.avif',
      aspectRatio: 1760 / 1040,
    },
    {
      labelEn: 'Links & archives',
      labelZh: '链接与压缩包',
      lightEn: '/media/piko/links-en.avif',
      darkEn: '/media/piko/links-en-dark.avif',
      lightZh: '/media/piko/links.avif',
      darkZh: '/media/piko/links-dark.avif',
      aspectRatio: 1552 / 996,
    },
    {
      labelEn: 'File & media tools',
      labelZh: '文件与媒体工具',
      lightEn: '/media/piko/tools-en.avif',
      darkEn: '/media/piko/tools-en-dark.avif',
      lightZh: '/media/piko/tools.avif',
      darkZh: '/media/piko/tools-dark.avif',
      aspectRatio: 1600 / 1020,
    },
    {
      labelEn: 'Layout & player customization',
      labelZh: '界面与播放器自定义',
      lightEn: '/media/piko/customize-en.avif',
      darkEn: '/media/piko/customize-en-dark.avif',
      lightZh: '/media/piko/customize.avif',
      darkZh: '/media/piko/customize-dark.avif',
      aspectRatio: 1600 / 1020,
    },
  ] satisfies GalleryShot[],

  bilbyGallery: [
    {
      labelEn: 'Subscriptions',
      labelZh: '订阅流',
      lightEn: '/media/bilby/feed.avif',
      darkEn: '/media/bilby/feed-dark.avif',
      lightZh: '/media/bilby/feed.avif',
      darkZh: '/media/bilby/feed-dark.avif',
      aspectRatio: 2560 / 1618,
    },
    {
      labelEn: 'Agent search',
      labelZh: 'Agent 检索',
      lightEn: '/media/bilby/agent.avif',
      darkEn: '/media/bilby/agent-dark.avif',
      lightZh: '/media/bilby/agent.avif',
      darkZh: '/media/bilby/agent-dark.avif',
      aspectRatio: 2560 / 1618,
    },
    {
      labelEn: 'Library',
      labelZh: '媒体库',
      lightEn: '/media/bilby/library.avif',
      darkEn: '/media/bilby/library-dark.avif',
      lightZh: '/media/bilby/library.avif',
      darkZh: '/media/bilby/library-dark.avif',
      aspectRatio: 2560 / 1618,
    },
    {
      labelEn: 'Dual-pane player',
      labelZh: '双栏播放',
      lightEn: '/media/bilby/video.avif',
      darkEn: '/media/bilby/video-dark.avif',
      lightZh: '/media/bilby/video.avif',
      darkZh: '/media/bilby/video-dark.avif',
      aspectRatio: 2560 / 1618,
    },
  ] satisfies GalleryShot[],

  animekoGallery: [
    {
      labelEn: 'Desktop home',
      labelZh: '桌面端追番主页',
      lightEn: '/media/animeko/pc-home.avif',
      darkEn: '/media/animeko/pc-home.avif',
      lightZh: '/media/animeko/pc-home.avif',
      darkZh: '/media/animeko/pc-home.avif',
      aspectRatio: 16 / 10,
    },
    {
      labelEn: 'Danmaku player',
      labelZh: '弹幕全屏播放',
      lightEn: '/media/animeko/player-fullscreen.avif',
      darkEn: '/media/animeko/player-fullscreen.avif',
      lightZh: '/media/animeko/player-fullscreen.avif',
      darkZh: '/media/animeko/player-fullscreen.avif',
      aspectRatio: 16 / 10,
    },
    {
      labelEn: 'Search & discovery',
      labelZh: '新番检索',
      lightEn: '/media/animeko/pc-search.avif',
      darkEn: '/media/animeko/pc-search.avif',
      lightZh: '/media/animeko/pc-search.avif',
      darkZh: '/media/animeko/pc-search.avif',
      aspectRatio: 16 / 10,
    },
    {
      labelEn: 'Subject details',
      labelZh: '番剧详情',
      lightEn: '/media/animeko/pc-search-detail.avif',
      darkEn: '/media/animeko/pc-search-detail.avif',
      lightZh: '/media/animeko/pc-search-detail.avif',
      darkZh: '/media/animeko/pc-search-detail.avif',
      aspectRatio: 16 / 10,
    },
  ] satisfies GalleryShot[],

  tongxingSafetyDemos: [
    {
      labelEn: 'Street walking',
      labelZh: '街道行走降噪',
      videoSrc: '/tongxing/videos/street.mp4',
      posterSrc: '/tongxing/posters/street.jpg',
      captionEn: 'Parked roadside objects stay silent while approaching pedestrians trigger an upgraded warning.',
      captionZh: '路边静止物体保持静音，迎面靠近的行人触发告警升级。',
      aspectRatio: 1302 / 1280,
    },
    {
      labelEn: 'Thin pole obstacle',
      labelZh: '细杆障碍兜底',
      videoSrc: '/tongxing/videos/pole.mp4',
      posterSrc: '/tongxing/posters/pole.jpg',
      captionEn: 'A narrow pole missed by standard bounding-box detection is recovered by foreground segmentation.',
      captionZh: '常规目标检测框漏掉的路边细杆，由前景语义分割补充检出。',
      aspectRatio: 1302 / 1280,
    },
    {
      labelEn: 'Crowded flow',
      labelZh: '密集人流跟踪',
      videoSrc: '/tongxing/videos/pedestrian.mp4',
      posterSrc: '/tongxing/posters/pedestrian.jpg',
      captionEn: 'Multi-object tracking stabilizes target identities across frames so voice alerts do not flicker.',
      captionZh: '多目标跟踪跨帧维持目标身份，避免人多时语音提示频繁跳变。',
      aspectRatio: 1302 / 1280,
    },
  ] satisfies VideoDemoItem[],

  tongxingAppScreens: [
    {
      labelEn: 'Ride hailing',
      labelZh: '语音打车结果',
      src: '/tongxing/screens/call-taxi-result.jpg',
      aspectRatio: 1264 / 2780,
    },
    {
      labelEn: 'Train tickets',
      labelZh: '车票查询',
      src: '/tongxing/screens/train.jpg',
      aspectRatio: 1264 / 2780,
    },
    {
      labelEn: 'Screen reading',
      labelZh: '屏幕内容朗读',
      src: '/tongxing/screens/screen-reading-result.jpg',
      aspectRatio: 1264 / 2780,
    },
  ] satisfies ScreenShotCaption[],

  upstreamPatches: [
    {
      project: 'CMake',
      descEn: 'Enable ARM64 BCJ filters in bundled liblzma',
      descZh: '为内置 liblzma 启用 ARM64 BCJ 过滤器以提升压缩率',
      diffstat: '+54/-0',
      links: [{ label: '!12202', href: 'https://gitlab.kitware.com/cmake/cmake/-/merge_requests/12202' }],
    },
    {
      project: 'fresh',
      descEn: 'Vi-mode register behavior and Windows ARM64 releases',
      descZh: '完善终端编辑器 Vi 模式寄存器行为并构建 Windows ARM64 发布版',
      diffstat: '+847/-179',
      links: [
        { label: '#2368', href: 'https://github.com/sinelaw/fresh/pull/2368' },
        { label: '#2353', href: 'https://github.com/sinelaw/fresh/pull/2353' },
      ],
    },
    {
      project: 'pikpakcli',
      descEn: 'Download a clipped time range of a remote video',
      descZh: '支持按指定时间区间流式截取并下载远端视频片段',
      diffstat: '+496/-140',
      links: [{ label: '#64', href: 'https://github.com/52funny/pikpakcli/pull/64' }],
    },
    {
      project: 'media-kit',
      descEn: 'Windows ARM64 libmpv support for Kazumi',
      descZh: '为 Kazumi 补齐 Windows ARM64 架构下的 libmpv 原生播放支持',
      diffstat: '+45/-4',
      links: [{ label: '#34', href: 'https://github.com/Predidit/media-kit/pull/34' }],
    },
    {
      project: 'DankMaterialShell',
      descEn: 'Show WiFi connection progress feedback',
      descZh: '在 Linux 桌面外壳中补齐 WiFi 连接过程状态反馈',
      diffstat: '+59/-13',
      links: [{ label: '#2684', href: 'https://github.com/AvengeMedia/DankMaterialShell/pull/2684' }],
    },
    {
      project: 'llama.cpp',
      descEn: 'Diagnose CJK tool-call history pollution',
      descZh: '定位并复现中文工具调用多轮历史污染问题',
      diffstat: 'Issue',
      links: [{ label: '#19391', href: 'https://github.com/ggml-org/llama.cpp/issues/19391' }],
    },
  ] satisfies UpstreamPatch[],

  papers: [
    {
      year: '2026',
      title: 'ANVIL: Accelerator-Native Video Interpolation via Codec Motion Vector Priors',
      authors: 'Shibo Liu',
      venueEn: 'arXiv:2603.26835',
      venueZh: 'arXiv:2603.26835',
      statusEn: 'Preprint (sole author)',
      statusZh: '独立一作预印本',
      isPreprint: true,
      summaryEn:
        'Reuses H.264/AVC decoder motion vectors to pre-align input frames instead of running INT8-fragile optical flow networks on mobile NPUs. Sustains real-time 30-to-60 fps playback inside a fork of mpv-android on Snapdragon 8 Gen 3.',
      summaryZh:
        '复用 H.264 解码器运动矢量预对齐输入帧，绕开在 8 位整数量化下崩溃的光流估计与迭代采样算子，在骁龙 8 Gen 3 NPU 与 mpv-android 播放器中实现 1080p 实时 30 转 60 帧插帧。',
      metrics: [
        ['12.8 ms', '1080p INT8 NPU inference'],
        ['28.4 ms', 'Median end-to-end playback'],
        ['94.9%', 'Frames within 33.3 ms budget'],
      ],
      metricsZh: [
        ['12.8 ms', '1080p INT8 NPU 单帧推理'],
        ['28.4 ms', '播放器端到端中位延迟'],
        ['94.9%', '满足 33.3 ms 实时预算比例'],
      ],
      links: [
        { labelEn: 'arXiv', labelZh: 'arXiv 论文', href: 'https://arxiv.org/abs/2603.26835' },
        { labelEn: 'Training code', labelZh: '训练代码', href: 'https://github.com/NihilDigit/anvil' },
        { labelEn: 'Mobile player', labelZh: '端侧播放器', href: 'https://github.com/NihilDigit/mpv-android-anvil' },
      ],
    },
    {
      year: '2026',
      title: 'RAFNet: A Relation-Aware Adaptive Fusion Network for Dense Classroom Student Behavior Recognition',
      authors: 'Yongying Xia*, Elankovan A. Sundararajan, Shibo Liu, Lei Xiao',
      venueEn: 'The Visual Computer (Springer)',
      venueZh: 'The Visual Computer (Springer)',
      statusEn: 'Under review (3rd author)',
      statusZh: '审稿中（第三作者）',
      isPreprint: false,
      summaryEn:
        'Fuses pretrained hypergraph peer-relation embeddings with ConvNeXt-Base visual features through a sample-wise entropy-regularized gate. Third-author contribution covering experiment design, evaluation, and ablation studies.',
      summaryZh:
        '通过样本级门控融合超图同伴关系嵌入与 ConvNeXt-Base 视觉特征，用于密集课堂场景下的学生行为识别。本人为第三作者，负责实验设计、评估与消融分析。',
      metrics: [
        ['63.08', 'Macro F1 on NCST Classroom'],
        ['96.76', 'Cross-dataset Macro F1 on SCB3-U'],
      ],
      metricsZh: [
        ['63.08', 'NCST Classroom Macro F1'],
        ['96.76', 'SCB3-U 跨数据集 Macro F1'],
      ],
      links: [{ labelEn: 'GitHub', labelZh: '代码仓库', href: 'https://github.com/NihilDigit/RAFNet' }],
    },
  ] satisfies PaperItem[],
};
