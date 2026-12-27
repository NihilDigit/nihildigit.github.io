"""Build compact static TTF subsets for Compose Multiplatform wasmJs.

Pairs Google Sans (Latin/numerals) with HarmonyOS Sans SC (CJK/fullwidth
punctuation) and JetBrains Mono (code/diffstats), preserving OpenType kerning,
tabular numerals (`tnum`), and CLREQ spacing/kinsoku codepoints (`U+2006`,
`U+2060`).
"""

from __future__ import annotations

import pathlib
import re
import urllib.request
from fontTools.ttLib import TTFont
from fontTools.subset import Options, Subsetter

ROOT = pathlib.Path(__file__).resolve().parent.parent
OUT_DIR = ROOT / "public" / "fonts"
CACHE_DIR = ROOT / ".cache" / "font-cache"

USER_FONTS = pathlib.Path.home() / r"AppData\Local\Microsoft\Windows\Fonts"
SYS_FONTS = pathlib.Path(r"C:\Windows\Fonts")


def find_local_font(filename: str) -> pathlib.Path:
    for d in (USER_FONTS, SYS_FONTS):
        p = d / filename
        if p.exists():
            return p
    raise FileNotFoundError(f"Local font not found: {filename}")


def ensure_google_sans_weights() -> dict[int, pathlib.Path]:
    CACHE_DIR.mkdir(parents=True, exist_ok=True)
    needed = {400, 500, 600}
    paths = {w: CACHE_DIR / f"google_sans_{w}.ttf" for w in needed}
    if all(p.exists() for p in paths.values()):
        return paths

    url = "https://fonts.googleapis.com/css2?family=Google+Sans:wght@400;500;600&display=swap"
    req = urllib.request.Request(url, headers={"User-Agent": "Mozilla/5.0"})
    css = urllib.request.urlopen(req, timeout=20).read().decode("utf-8")

    # Parse @font-face blocks to map font-weight -> ttf URL
    blocks = re.findall(r"@font-face\s*\{([^}]+)\}", css)
    for blk in blocks:
        wm = re.search(r"font-weight:\s*(\d+)", blk)
        um = re.search(r"url\((https://fonts\.gstatic\.com/[^)]+\.ttf)\)", blk)
        if not wm or not um:
            continue
        w = int(wm.group(1))
        if w in needed and not paths[w].exists():
            urllib.request.urlretrieve(um.group(1), paths[w])
            print(f"Downloaded Google Sans {w} -> {paths[w].name}")

    return paths


def collect_repo_codepoints() -> set[int]:
    cps: set[int] = {
        0x2006,  # SIX-PER-EM SPACE (CLREQ CJK-Latin spacing)
        0x2009,  # THIN SPACE
        0x2060,  # WORD JOINER (CLREQ kinsoku bind)
        0x00A0,  # NO-BREAK SPACE
    }
    for start, end in (
        (0x0020, 0x00FF),
        (0x2000, 0x206F),
        (0x2190, 0x21FF),
        (0x2500, 0x25FF),
        (0x2600, 0x26FF),
        (0x3000, 0x303F),
        (0xFF00, 0xFFEF),
    ):
        cps.update(range(start, end + 1))

    for folder in ("src", "cv"):
        base = ROOT / folder
        if not base.exists():
            continue
        for p in base.rglob("*"):
            if p.is_file() and p.suffix.lower() in {
                ".astro",
                ".ts",
                ".tsx",
                ".json",
                ".typ",
                ".html",
                ".txt",
                ".md",
            }:
                try:
                    for ch in p.read_text(encoding="utf-8"):
                        cps.add(ord(ch))
                except Exception:
                    pass
    return cps


def subset_font(
    src_path: pathlib.Path,
    codepoints: set[int],
    out_path: pathlib.Path,
    features: list[str],
) -> None:
    font = TTFont(str(src_path))
    opts = Options()
    opts.layout_features = features
    opts.name_IDs = [1, 2, 3, 4, 6]
    opts.notdef_outline = True
    subsetter = Subsetter(options=opts)
    subsetter.populate(unicodes=codepoints)
    subsetter.subset(font)
    font.flavor = None
    font.save(str(out_path))
    print(f"Wrote {out_path.name}: {out_path.stat().st_size // 1024} KB")


def main() -> None:
    OUT_DIR.mkdir(parents=True, exist_ok=True)
    # Remove retired Noto Sans SC subsets if present
    for old in OUT_DIR.glob("noto_sans_sc_*.ttf"):
        old.unlink()

    all_cps = collect_repo_codepoints()
    latin_cps = {
        cp
        for cp in all_cps
        if cp <= 0x024F or (0x2000 <= cp <= 0x26FF)
    }

    gs_weights = ensure_google_sans_weights()
    for w, out_name in (
        (400, "google_sans_regular.ttf"),
        (500, "google_sans_medium.ttf"),
        (600, "google_sans_semibold.ttf"),
    ):
        subset_font(
            gs_weights[w],
            latin_cps,
            OUT_DIR / out_name,
            ["kern", "liga", "calt", "tnum", "case", "ccmp"],
        )

    for src_name, out_name in (
        ("HarmonyOS_Sans_SC_Regular.ttf", "harmonyos_sans_sc_regular.ttf"),
        ("HarmonyOS_Sans_SC_Medium.ttf", "harmonyos_sans_sc_medium.ttf"),
        ("HarmonyOS_Sans_SC_Bold.ttf", "harmonyos_sans_sc_bold.ttf"),
    ):
        subset_font(
            find_local_font(src_name),
            all_cps,
            OUT_DIR / out_name,
            ["kern", "liga", "calt", "locl", "ccmp", "tnum", "case", "halt", "palt"],
        )

    for src_name, out_name in (
        ("JetBrainsMonoNL-Regular.ttf", "jetbrains_mono_regular.ttf"),
        ("JetBrainsMonoNL-Medium.ttf", "jetbrains_mono_medium.ttf"),
    ):
        subset_font(
            find_local_font(src_name),
            latin_cps,
            OUT_DIR / out_name,
            ["kern", "liga", "tnum", "cv11", "ss01"],
        )


if __name__ == "__main__":
    main()
