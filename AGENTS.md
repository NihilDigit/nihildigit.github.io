# nihildigit.dev

Personal portfolio and bilingual Typst CV for **NihilDigit**, built with Kotlin Multiplatform + Compose Multiplatform (`wasmJs`) and Material 3 Expressive, deployed to GitHub Pages at [nihildigit.dev](https://nihildigit.dev).

> `README.md` and `CLAUDE.md` are symlinks to `AGENTS.md`. Edit `AGENTS.md` only; do not replace the symlinks with separate copies.

## Project Structure

- `src/wasmJsMain/kotlin/dev/nihildigit/portfolio/`: Compose Web (`wasmJs`) application:
  - `Main.kt`: `ComposeViewport` entrypoint, font preloading, pathname/hash routing (`/`, `/tongxing`, `/anvil`, `/about`), and live GitHub stats hydration.
  - `BrowserInterop.kt`: Browser-composited `<img>` / `<video>` wrappers, cached preview decoding, minimal DOM lightbox overlay, locale/theme persistence, and clipboard interop.
  - `theme/PortfolioTheme.kt` & `theme/CjkTypography.kt`: Material 3 Expressive light/dark palette, shapes, motion scheme, 30-step typography, and CLREQ dual-face CJK text composer (`Google Sans` + `HarmonyOS Sans SC`).
  - `ui/AdaptiveShell.kt`: Responsive single-canvas island frame (`SingleCanvasPortfolioFrame`, Compact/Medium/Expanded breakpoints), fish-style path prompt, and scroll restoration.
  - `ui/Screens.kt`: Unified homepage (`Piko`, `Bilby`, `open-ani / animeko`, and `TongXing` / `ANVIL` cards) using M3 Expressive `HorizontalUncontainedCarousel`, `SegmentedListItem`, and connected `ToggleButton`s.
  - `ui/TongXingPage.kt` & `ui/AnvilPage.kt`: Dedicated bilingual technical report (`/tongxing`) and full web paper reorganization (`/anvil`, `arXiv:2603.26835`).
  - `ui/ProjectPages.kt` & `ui/ProjectDiagrams.kt`: Shared academic/editorial layout primitives, click-to-play video cards, and native Compose `Canvas` vector diagrams.
  - `ui/AboutWallPage.kt`: Interactive Pink Floyd *The Wall* masonry `/about` page.
  - `ui/Icons.kt`: Custom vector icons for navigation, projects, and actions.
  - `data/PortfolioData.kt`: Bilingual portfolio data and live GitHub API fetchers (installer & delta package download filtering).
- `src/commonMain/composeResources/`: Subsetted static TTF weights (`Google Sans`, `HarmonyOS Sans SC`, `JetBrains Mono` via `scripts/subset_fonts.py`) and raster badges.
- `src/wasmJsMain/resources/`: Static web assets copied into the distribution root: `index.html`, `CNAME`, `llms.txt`, favicons, `media/{piko,bilby,animeko,about}/*`, `tongxing/**` (including `tongxing-report.pdf`), `anvil/**`, `data/openAniPullRequests.json`, and compiled CV PDFs.
- `cv/`: Single-column bilingual 1-page A4 Typst resumes (`Shibo_Liu_CV.typ`, `Shibo_Liu_CV_zh.typ`), shared template (`template.typ`), and SVG icons (`icons/`).

## Build & Development Commands

Use the Gradle wrapper (`./gradlew` or `.\gradlew.bat`), uv and Typst. Gradle runs `scripts/media_previews.py` through uv to generate WebP previews from AVIF files in `src/wasmJsMain/resources/media`. Playback and the lightbox use the originals.

```bash
./gradlew compileKotlinWasmJs          # type-check and compile Kotlin/Wasm sources
./gradlew wasmJsBrowserDevelopmentRun  # start local webpack dev server
./gradlew wasmJsBrowserDistribution    # build production bundle into build/dist/wasmJs/productionExecutable

# Refresh subsetted UI fonts after adding new Chinese characters in src/ or cv/
uvx --from fonttools python scripts/subset_fonts.py

# Compile bilingual 1-page CV PDFs (optional --input phone=... --input photo=...)
python scripts/cv_inputs.py
typst compile --root . cv/Shibo_Liu_CV.typ src/wasmJsMain/resources/Shibo_Liu_CV.pdf
typst compile --root . cv/Shibo_Liu_CV_zh.typ src/wasmJsMain/resources/Shibo_Liu_CV_zh.pdf
```

## Coding Style & Guardrails

- Consult `rtx` (`expressive-ui` skill) before adopting unfamiliar Material 3 Expressive or Compose Web APIs, and respect documented upstream hazards (avoid `Popup` inside `SubcomposeLayout`, avoid M3 `ListItem` inside `LookaheadScope`).
- Keep UI and CV prose concise, factual, and formal in both Chinese and English; never use middle dots (`·`) in copy.
- Keep `src/wasmJsMain/resources/CNAME` intact.

## Verification & Deployment

Run `./gradlew wasmJsBrowserDistribution` after code, resource, or font changes and verify desktop and mobile viewport widths. GitHub Actions (`.github/workflows/deploy.yml`) fetches live GitHub stats, compiles both Typst CVs, and deploys `build/dist/wasmJs/productionExecutable` to GitHub Pages.
