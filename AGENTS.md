# Repository Guidelines

`README.md` and `CLAUDE.md` are symlinks to this file. Edit `AGENTS.md` only; do not replace the symlinks with separate copies.

## Project Structure & Module Organization

This is a Kotlin Multiplatform + Compose Multiplatform (`wasmJs`) portfolio using Material 3 Expressive, deployed to GitHub Pages (`nihildigit.dev`):

- `src/wasmJsMain/kotlin/dev/nihildigit/portfolio/` contains the Compose Web application:
  - `Main.kt`: `ComposeViewport` entrypoint, font preloading, pathname/hash routing (`/`, `/tongxing`, `/anvil`, `/about`), and live GitHub stats hydration.
  - `BrowserInterop.kt`: `HtmlElementView` browser-composited `<img decoding="async">` (static and 30 fps animated AVIF) and `<video>` wrappers, DOM lightbox overlay, locale/theme persistence, and clipboard interop.
  - `theme/PortfolioTheme.kt` & `theme/CjkTypography.kt`: Material 3 Expressive light/dark palette, shapes, motion scheme, 30-step typography, and CLREQ dual-face CJK text composer (`Google Sans` + `HarmonyOS Sans SC`).
  - `ui/AdaptiveShell.kt`: Responsive single-canvas editorial frame (`SingleCanvasPortfolioFrame`, Compact/Medium/Expanded breakpoints).
  - `ui/Screens.kt`: Unified homepage (`Piko`, `Bilby`, `open-ani / animeko` & upstream patches, `TongXing` & `ANVIL` case-study cards) and `About` page using M3 Expressive `HorizontalUncontainedCarousel`, `SplitButtonLayout`, `SegmentedListItem`, and connected `ToggleButton`s.
  - `ui/ProjectPages.kt`: Dedicated product & engineering case-study pages for `TongXing` (`/tongxing`) and `ANVIL` (`/anvil`).
  - `data/PortfolioData.kt`: Bilingual structured portfolio data and live GitHub API fetchers (installer & delta package download filtering).
- `src/commonMain/composeResources/font/` contains subsetted static TTF weights for Google Sans, HarmonyOS Sans SC, and JetBrains Mono (`scripts/subset_fonts.py`).
- `src/wasmJsMain/resources/` contains static web assets copied into the distribution root: `index.html`, `CNAME`, `llms.txt`, favicons, `media/{piko,bilby}/*.avif`, `tongxing/**`, `anvil/**`, `data/openAniPullRequests.json`, and compiled CV PDFs.
- `cv/` contains the English (`Shibo_Liu_CV.typ`) and Chinese (`Shibo_Liu_CV_zh.typ`) Typst resumes (`vendor/grotesk-cv` submodule).

## Build, Test, and Development Commands

Use the Gradle wrapper (`./gradlew` or `.\gradlew.bat`) and Typst:

```bash
./gradlew compileKotlinWasmJs          # type-check and compile Kotlin/Wasm sources
./gradlew wasmJsBrowserDevelopmentRun  # start local webpack dev server
./gradlew wasmJsBrowserDistribution    # build production bundle into build/dist/wasmJs/productionExecutable

# Refresh subsetted UI fonts after adding new Chinese characters in src/ or cv/
uvx --from fonttools python scripts/subset_fonts.py

# Compile bilingual 1-page CV PDFs (optional --input phone=...)
python scripts/cv_inputs.py
typst compile --root . cv/Shibo_Liu_CV.typ src/wasmJsMain/resources/Shibo_Liu_CV.pdf
typst compile --root . cv/Shibo_Liu_CV_zh.typ src/wasmJsMain/resources/Shibo_Liu_CV_zh.pdf
```

## Coding Style & Design Guardrails

- Consult `rtx` (`expressive-ui` skill) before adopting unfamiliar Material 3 Expressive or Compose Web APIs, and respect documented upstream hazards (avoid `Popup` inside `SubcomposeLayout`, avoid M3 `ListItem` inside `LookaheadScope`).
- Keep UI prose concise, factual, and formal in both Chinese and English; never use middle dots (`·`) in copy.
- Keep `src/wasmJsMain/resources/CNAME` and `src/assets/icons/Icon{Mail,GitHub,Orcid}.svg` (referenced by `vendor/grotesk-cv`) intact.

## Verification & Deployment

Run `./gradlew wasmJsBrowserDistribution` after code, resource, or font changes and verify desktop and mobile viewport widths. GitHub Actions (`.github/workflows/deploy.yml`) compiles both Typst CVs and deploys `build/dist/wasmJs/productionExecutable` to GitHub Pages.
