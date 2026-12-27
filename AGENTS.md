# nihildigit.dev

Personal portfolio and bilingual Typst CV for **NihilDigit**, built with **Astro** (static HTML + native CSS Material 3 Expressive tokens + zero-framework TypeScript islands) and deployed to GitHub Pages / Cloudflare Pages at [nihildigit.dev](https://nihildigit.dev).

> `README.md` and `CLAUDE.md` are symlinks to `AGENTS.md`. Edit `AGENTS.md` only; do not replace the symlinks with separate copies.

## Project Structure

- `src/`: Astro static application:
  - `layouts/PortfolioLayout.astro`: Single-canvas responsive desktop island (`>= 980px` anchor rail + rounded content island, mobile top bar), fish-style path prompt (`~/NihilDigit`, `~/N/tongxing`), zero-flicker locale/theme init, scroll spy, and global `<dialog>` lightbox.
  - `styles/theme.css` & `styles/case-study.css`: Material 3 Expressive light/dark palette, shape tokens, 30-step type scale, dual-face `@font-face` (`Google Sans` + `HarmonyOS Sans SC` + `JetBrains Mono`), and academic layout styles.
  - `lib/editorial.ts` & `components/BiText.astro`: Build-time CLREQ CJK text composer (`U+2006` CJK-Latin spacing, `-0.38em` consecutive fullwidth punctuation squeeze, `U+2060` kinsoku binding) with instant zero-flicker ZH/EN toggling.
  - `lib/outsideTheWallSynth.ts`: Pure TypeScript 16-bit PCM WAV synthesizer for Pink Floyd's *Outside the Wall* (Bars 1–8).
  - `data/portfolio.ts`: Bilingual portfolio data and build-time loader for `public/data/liveStats.json` and `public/data/openAniPullRequests.json`.
  - `components/MediaCarousel.astro`, `ClickToPlayVideo.astro`, `EditorialTable.astro`, `Icon.astro`: Interactive gallery carousels (including animated AVIF click-to-play), click-to-play demo videos, booktabs tables, and vector brand/UI icons.
  - `components/TongXingDiagrams.astro` & `AnvilDiagrams.astro`: Native inline SVG architecture and scaling diagrams synced with light/dark theme tokens and bilingual labels.
  - `pages/index.astro`, `tongxing.astro`, `anvil.astro`, `about.astro`: Unified homepage, `/tongxing` technical report, `/anvil` web paper (`arXiv:2603.26835`), and interactive Pink Floyd *The Wall* `/about` page.
- `public/`: Static web assets copied into `dist/`: `CNAME`, `_headers`, `llms.txt`, `robots.txt`, `sitemap.xml`, favicons, subsetted fonts (`fonts/`), `media/{piko,bilby,animeko,about}/*`, `tongxing/**`, `anvil/**`, `data/*`, and compiled CV PDFs.
- `cv/`: Single-column bilingual 1-page A4 Typst resumes (`Shibo_Liu_CV.typ`, `Shibo_Liu_CV_zh.typ`), shared template (`template.typ`), and SVG icons (`icons/`).

## Build & Development Commands

Use Bun, uv, and Typst.

```bash
bun install                            # install dependencies
uv run scripts/media_previews.py public # generate WebP static previews for AVIF & posters
bun run dev                            # start local Astro dev server
bun run check                          # run astro check & TypeScript verification
bun run build                          # build static site into dist/

# Refresh subsetted UI fonts after adding new Chinese characters in src/ or cv/
uvx --from fonttools python scripts/subset_fonts.py

# Compile bilingual 1-page CV PDFs
python scripts/cv_inputs.py --write-json public/data/liveStats.json
typst compile --root . cv/Shibo_Liu_CV.typ public/Shibo_Liu_CV.pdf
typst compile --root . cv/Shibo_Liu_CV_zh.typ public/Shibo_Liu_CV_zh.pdf
```

## Coding Style & Guardrails

- Keep UI and CV prose concise, factual, and formal in both Chinese and English; never use middle dots (`·`) in copy.
- Keep `public/CNAME` intact.

## Verification & Deployment

Run `bun run check && bun run build` after code, resource, or font changes and verify desktop and mobile viewport widths. GitHub Actions (`.github/workflows/deploy.yml`) fetches live GitHub stats, compiles both Typst CVs, generates WebP previews, builds `dist/`, and deploys to GitHub Pages and Cloudflare Pages.
