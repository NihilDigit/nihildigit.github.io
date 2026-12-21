"""Generate HTTP-200 static HTML entrypoints for SPA subroutes with route-specific SEO metadata.

Reads the built `index.html` from the distribution directory and writes:
  - <dist>/tongxing/index.html
  - <dist>/anvil/index.html
  - <dist>/about/index.html
so GitHub Pages serves HTTP 200 (instead of 404 fallback), social link previews show
route-specific titles/images, and search crawlers index semantic content cleanly.
"""

from __future__ import annotations

import html
import json
import re
import sys
from pathlib import Path

ROUTES = [
    {
        "dir": "tongxing",
        "title": "TongXing (同行) — On-Device Assistive Vision & Voice Agent | NihilDigit",
        "description": (
            "Single-phone 15 Hz Hexagon NPU offline obstacle warning (35.16 ms mean) and local "
            "Qwen3-1.7B voice assistant on Snapdragon 8 Gen 3. 2026 Chinese Collegiate Computing "
            "Competition National Second Prize."
        ),
        "canonical": "https://nihildigit.dev/tongxing/",
        "og_type": "article",
        "image": "https://nihildigit.dev/tongxing/posters/street.jpg",
        "jsonld": {
            "@context": "https://schema.org",
            "@type": "SoftwareApplication",
            "name": "TongXing",
            "applicationCategory": "AccessibilityApplication",
            "operatingSystem": "Android",
            "url": "https://nihildigit.dev/tongxing/",
            "codeRepository": "https://github.com/NihilDigit/tongxing",
            "author": {"@type": "Person", "name": "Shibo Liu", "alternateName": "NihilDigit"},
            "award": "2026 Chinese Collegiate Computing Competition National Second Prize",
            "description": (
                "Single-phone offline assistive obstacle warning (15 Hz Hexagon NPU) and "
                "local Qwen3-1.7B voice assistant on Snapdragon 8 Gen 3."
            ),
        },
        "noscript": """
    <noscript>
      <main style="max-width: 680px; margin: 48px auto; padding: 0 20px; line-height: 1.65">
        <h1>TongXing (同行)</h1>
        <p>Single-phone offline assistive obstacle warning (15 Hz Hexagon NPU, 35.16 ms mean) and local Qwen3-1.7B voice assistant (Adreno GPU) on Snapdragon 8 Gen 3. Project lead, 2026 Chinese Collegiate Computing Competition National Second Prize.</p>
        <ul>
          <li><a href="https://github.com/NihilDigit/tongxing">Source Code (GitHub)</a></li>
          <li><a href="/tongxing/tongxing-report.pdf">Full Technical Report (PDF)</a></li>
          <li><a href="/tongxing/4c2026-certificate.pdf">Award Certificate (PDF)</a></li>
          <li><a href="/">Back to Portfolio</a></li>
        </ul>
      </main>
    </noscript>""",
    },
    {
        "dir": "anvil",
        "title": "ANVIL: Accelerator-Native Video Interpolation via Codec Motion Vector Priors | NihilDigit",
        "description": (
            "Sole-author preprint (arXiv:2603.26835): real-time 1080p60 mobile NPU video frame "
            "interpolation reusing H.264 decoder motion vectors with pure-convolution INT8 "
            "refinement (12.8 ms NPU, 28.4 ms median in mpv-android)."
        ),
        "canonical": "https://nihildigit.dev/anvil/",
        "og_type": "article",
        "image": "https://nihildigit.dev/anvil/figures/qualitative.jpg",
        "jsonld": {
            "@context": "https://schema.org",
            "@type": "ScholarlyArticle",
            "headline": "ANVIL: Accelerator-Native Video Interpolation via Codec Motion Vector Priors",
            "author": [{"@type": "Person", "name": "Shibo Liu", "alternateName": "NihilDigit"}],
            "datePublished": "2026-03",
            "url": "https://nihildigit.dev/anvil/",
            "sameAs": "https://arxiv.org/abs/2603.26835",
            "identifier": "arXiv:2603.26835",
            "description": (
                "Reuses H.264 decoder motion vectors for block-level pre-alignment followed by "
                "pure-convolution INT8 NPU residual refinement, achieving 12.8 ms 1080p inference "
                "and 30-minute real-time playback in mpv-android."
            ),
        },
        "noscript": """
    <noscript>
      <main style="max-width: 680px; margin: 48px auto; padding: 0 20px; line-height: 1.65">
        <h1>ANVIL: Accelerator-Native Video Interpolation via Codec Motion Vector Priors</h1>
        <p>Sole-author preprint (Shibo Liu, arXiv:2603.26835, 2026). Reuses H.264 decoder motion vectors for block-level pre-alignment followed by pure-convolution INT8 refinement on mobile Hexagon NPU, reaching 12.8 ms 1080p inference and 28.4 ms median end-to-end frame time in mpv-android.</p>
        <ul>
          <li><a href="https://arxiv.org/abs/2603.26835">arXiv:2603.26835</a></li>
          <li><a href="https://arxiv.org/pdf/2603.26835">Paper PDF</a></li>
          <li><a href="https://github.com/NihilDigit/ANVIL">Training &amp; Evaluation Code</a></li>
          <li><a href="https://github.com/NihilDigit/mpv-android-anvil">mpv-android Player</a></li>
          <li><a href="/">Back to Portfolio</a></li>
        </ul>
      </main>
    </noscript>""",
    },
    {
        "dir": "about",
        "title": "About | NihilDigit",
        "description": (
            "About NihilDigit (Shibo Liu): Class of 2027 undergraduate in Intelligence Science "
            "and Technology at NCST, papers, awards, resume PDFs, and contact links."
        ),
        "canonical": "https://nihildigit.dev/about/",
        "og_type": "profile",
        "image": "https://nihildigit.dev/favicon-192x192.png",
        "jsonld": {
            "@context": "https://schema.org",
            "@type": "ProfilePage",
            "url": "https://nihildigit.dev/about/",
            "mainEntity": {
                "@type": "Person",
                "name": "NihilDigit",
                "alternateName": "Shibo Liu",
                "email": "mailto:hi@nihildigit.dev",
                "url": "https://nihildigit.dev/",
            },
        },
        "noscript": """
    <noscript>
      <main style="max-width: 680px; margin: 48px auto; padding: 0 20px; line-height: 1.65">
        <h1>About NihilDigit</h1>
        <p>Class of 2027 undergraduate in Intelligence Science and Technology at North China University of Science and Technology (2023-2027), CET-6 545. Looking for internships and full-time roles in software engineering, cross-platform clients, and AI application engineering.</p>
        <ul>
          <li><a href="/Shibo_Liu_CV.pdf">Resume (English PDF)</a></li>
          <li><a href="/Shibo_Liu_CV_zh.pdf">中文简历 (PDF)</a></li>
          <li><a href="mailto:hi@nihildigit.dev">hi@nihildigit.dev</a></li>
          <li><a href="https://github.com/NihilDigit">GitHub</a></li>
          <li><a href="/">Back to Portfolio</a></li>
        </ul>
      </main>
    </noscript>""",
    },
]


def patch_html(base_html: str, route: dict) -> str:
    title = html.escape(route["title"], quote=True)
    desc = html.escape(route["description"], quote=True)
    canonical = html.escape(route["canonical"], quote=True)
    og_type = html.escape(route["og_type"], quote=True)
    image = html.escape(route["image"], quote=True)

    out = re.sub(r"<title>.*?</title>", f"<title>{title}</title>", base_html, count=1, flags=re.S)
    out = re.sub(
        r'<meta\s+name="description"\s+content="[^"]*"\s*/?>',
        f'<meta name="description" content="{desc}" />',
        out,
        count=1,
        flags=re.S,
    )
    out = re.sub(
        r'<link\s+rel="canonical"\s+href="[^"]*"\s*/?>',
        f'<link rel="canonical" href="{canonical}" />',
        out,
        count=1,
    )
    out = re.sub(
        r'<meta\s+property="og:type"\s+content="[^"]*"\s*/?>',
        f'<meta property="og:type" content="{og_type}" />',
        out,
        count=1,
    )
    out = re.sub(
        r'<meta\s+property="og:title"\s+content="[^"]*"\s*/?>',
        f'<meta property="og:title" content="{title}" />',
        out,
        count=1,
    )
    out = re.sub(
        r'<meta\s+property="og:description"\s+content="[^"]*"\s*/?>',
        f'<meta property="og:description" content="{desc}" />',
        out,
        count=1,
        flags=re.S,
    )
    out = re.sub(
        r'<meta\s+property="og:url"\s+content="[^"]*"\s*/?>',
        f'<meta property="og:url" content="{canonical}" />',
        out,
        count=1,
    )
    out = re.sub(
        r'<meta\s+property="og:image"\s+content="[^"]*"\s*/?>',
        f'<meta property="og:image" content="{image}" />',
        out,
        count=1,
    )
    out = re.sub(
        r'<meta\s+name="twitter:title"\s+content="[^"]*"\s*/?>',
        f'<meta name="twitter:title" content="{title}" />',
        out,
        count=1,
    )
    out = re.sub(
        r'<meta\s+name="twitter:description"\s+content="[^"]*"\s*/?>',
        f'<meta name="twitter:description" content="{desc}" />',
        out,
        count=1,
        flags=re.S,
    )
    out = re.sub(
        r'<meta\s+name="twitter:image"\s+content="[^"]*"\s*/?>',
        f'<meta name="twitter:image" content="{image}" />',
        out,
        count=1,
    )

    jsonld_block = (
        "<!-- seo-jsonld-start -->\n"
        '    <script type="application/ld+json">\n'
        f"{json.dumps(route['jsonld'], indent=2, ensure_ascii=False)}\n"
        "    </script>\n"
        "    <!-- seo-jsonld-end -->"
    )
    out = re.sub(
        r"<!-- seo-jsonld-start -->.*?<!-- seo-jsonld-end -->",
        lambda _: jsonld_block,
        out,
        count=1,
        flags=re.S,
    )

    noscript_block = (
        "<!-- seo-noscript-start -->"
        f"{route['noscript']}\n"
        "    <!-- seo-noscript-end -->"
    )
    out = re.sub(
        r"<!-- seo-noscript-start -->.*?<!-- seo-noscript-end -->",
        lambda _: noscript_block,
        out,
        count=1,
        flags=re.S,
    )
    return out


def main() -> None:
    if len(sys.argv) < 2:
        raise SystemExit("Usage: generate_seo_routes.py <dist_dir>")
    dist = Path(sys.argv[1])
    index_path = dist / "index.html"
    base_html = index_path.read_text(encoding="utf-8")

    for route in ROUTES:
        out_dir = dist / route["dir"]
        out_dir.mkdir(parents=True, exist_ok=True)
        out_file = out_dir / "index.html"
        out_file.write_text(patch_html(base_html, route), encoding="utf-8")
        print(f"[seo] generated {out_file}")


if __name__ == "__main__":
    main()
