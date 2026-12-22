@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package dev.nihildigit.portfolio

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.HtmlElementView
import kotlinx.browser.document
import kotlinx.browser.localStorage
import kotlinx.browser.window
import kotlinx.coroutines.await
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import org.jetbrains.skia.Image as SkiaImage
import org.khronos.webgl.Int32Array
import org.khronos.webgl.Uint8Array
import org.khronos.webgl.get
import org.khronos.webgl.set
import kotlinx.coroutines.delay
import org.w3c.dom.HTMLElement
import org.w3c.dom.HTMLImageElement
import org.w3c.dom.HTMLVideoElement
import org.w3c.fetch.Response
import kotlin.js.JsAny
import kotlin.js.Promise

enum class AppLocale(val code: String) {
    EN("en"),
    ZH("zh"),
}

enum class AppRoute(val path: String) {
    HOME("/"),
    TONGXING("/tongxing"),
    ANVIL("/anvil"),
    ABOUT("/about");

    companion object {
        fun resolve(pathname: String, hash: String): AppRoute {
            val fromHash = hash.removePrefix("#").trim('/').lowercase()
            if (fromHash.isNotEmpty()) {
                entries.firstOrNull { it.path.trim('/') == fromHash }?.let { return it }
            }
            val cleanPath = pathname
                .removePrefix("/zh")
                .trim('/')
                .lowercase()
            return when (cleanPath) {
                "tongxing" -> TONGXING
                "anvil" -> ANVIL
                "about" -> ABOUT
                else -> HOME
            }
        }
    }
}

@JsFun("() => (navigator.languages && navigator.languages.length ? navigator.languages.join(',') : (navigator.language || 'en'))")
private external fun jsNavigatorLanguages(): String

@JsFun("() => window.matchMedia('(prefers-color-scheme: dark)').matches")
private external fun jsPrefersDark(): Boolean

@JsFun("() => window.matchMedia('(prefers-reduced-motion: reduce)').matches")
external fun jsPrefersReducedMotion(): Boolean

@JsFun("() => Date.now()")
external fun jsNowMs(): Double

@JsFun("(text) => { if (navigator.clipboard) { navigator.clipboard.writeText(text); } }")
external fun copyToClipboard(text: String)

@JsFun("(url) => { window.open(url, '_blank', 'noopener,noreferrer'); }")
external fun openExternalUrl(url: String)

@JsFun("() => { window.location.reload(); }")
external fun reloadPage()

@JsFun(
    """(path) => {
    try {
        if (window.location.pathname !== path || window.location.hash) {
            window.history.pushState(null, '', path);
        }
    } catch (_) {
        window.location.hash = '#' + path;
    }
}"""
)
private external fun jsPushPath(path: String)

@JsFun(
    """(src, title, closeText) => {
    if (window.__openPortfolioLightbox) {
        window.__openPortfolioLightbox(src, title || '');
    }
}"""
)
external fun openDomLightbox(src: String, title: String, closeText: String)

@JsFun(
    """(el) => {
    el.style.pointerEvents = 'none';
    const apply = () => {
        const p = el.parentElement;
        if (p && p.tagName === 'DIV' && p.id !== 'ComposeTarget' && !p.shadowRoot && !p.querySelector('canvas')) {
            p.style.pointerEvents = 'none';
        }
    };
    apply();
    requestAnimationFrame(apply);
}"""
)
private external fun jsPassThroughPointerEvents(el: HTMLElement)

fun detectInitialLocale(): AppLocale {
    val saved = runCatching { localStorage.getItem("portfolio-lang") }.getOrNull()
    if (saved == "zh") return AppLocale.ZH
    if (saved == "en") return AppLocale.EN
    if (runCatching { window.location.pathname.startsWith("/zh") }.getOrDefault(false)) {
        return AppLocale.ZH
    }

    val langs = runCatching { jsNavigatorLanguages() }.getOrDefault("en")
    for (part in langs.split(',')) {
        val tag = part.trim().lowercase()
        if (tag.startsWith("zh")) return AppLocale.ZH
        if (tag.startsWith("en")) return AppLocale.EN
    }
    return AppLocale.EN
}

fun persistLocale(locale: AppLocale) {
    runCatching { localStorage.setItem("portfolio-lang", locale.code) }
    syncDocumentMeta(locale, currentRouteFromLocation())
}

fun syncDocumentMeta(locale: AppLocale, route: AppRoute = AppRoute.HOME) {
    runCatching {
        document.documentElement?.setAttribute("lang", if (locale == AppLocale.ZH) "zh-CN" else "en")
        document.title = when (route) {
            AppRoute.HOME -> "NihilDigit"
            AppRoute.TONGXING -> if (locale == AppLocale.ZH) "同行（TongXing） | NihilDigit" else "TongXing | NihilDigit"
            AppRoute.ANVIL -> "ANVIL | NihilDigit"
            AppRoute.ABOUT -> if (locale == AppLocale.ZH) "关于 | NihilDigit" else "About | NihilDigit"
        }
    }
}

fun detectInitialDarkTheme(): Boolean {
    val saved = runCatching { localStorage.getItem("portfolio-theme") }.getOrNull()
    if (saved == "dark") return true
    if (saved == "light") return false
    return runCatching { jsPrefersDark() }.getOrDefault(false)
}

fun persistDarkTheme(dark: Boolean) {
    runCatching {
        localStorage.setItem("portfolio-theme", if (dark) "dark" else "light")
        document.documentElement?.setAttribute("data-theme", if (dark) "dark" else "light")
    }
}

fun dismissBootShell() {
    runCatching {
        val el = document.getElementById("boot-shell")
        el?.setAttribute("data-ready", "true")
    }
}

fun currentRouteFromLocation(): AppRoute =
    AppRoute.resolve(window.location.pathname, window.location.hash)

fun navigateToRoute(route: AppRoute, locale: AppLocale) {
    jsPushPath(route.path)
    syncDocumentMeta(locale, route)
}

suspend fun fetchText(url: String): String? = runCatching {
    val response = window.fetch(url).await<Response>()
    if (!response.ok) return null
    (response.text() as Promise<JsAny>).await<JsAny>().toString()
}.getOrNull()

@JsFun(
    """(src) => fetch(src).then(r => r.ok ? r.arrayBuffer() : null).then(b => b ? new Uint8Array(b) : null).catch(() => null)"""
)
private external fun jsFetchRawBytes(src: String): Promise<Uint8Array?>

@JsFun("(u8) => new Int32Array(u8.buffer, u8.byteOffset, u8.byteLength >> 2)")
private external fun jsAsInt32View(u8: Uint8Array): Int32Array

private fun copyUint8ToByteArray(u8: Uint8Array): ByteArray {
    val len = u8.length
    val out = ByteArray(len)
    val words = len ushr 2
    if (words > 0) {
        val i32 = jsAsInt32View(u8)
        var bi = 0
        for (wi in 0 until words) {
            val v = i32[wi]
            out[bi] = (v and 0xFF).toByte()
            out[bi + 1] = ((v ushr 8) and 0xFF).toByte()
            out[bi + 2] = ((v ushr 16) and 0xFF).toByte()
            out[bi + 3] = ((v ushr 24) and 0xFF).toByte()
            bi += 4
        }
    }
    var rem = words shl 2
    while (rem < len) {
        out[rem] = u8[rem]
        rem++
    }
    return out
}

private val decodedBitmapCache = HashMap<String, ImageBitmap>()
private val desktopDecodeGate = Semaphore(2)
private val mobileDecodeGate = Semaphore(1)

fun resolvePreviewUrl(src: String, compact: Boolean = window.innerWidth <= 840): String {
    if (src.endsWith(".avif")) {
        val size = if (compact) 640 else 1440
        return "${src.removeSuffix(".avif")}.$size.webp"
    }
    if (src.endsWith(".jpg") && (
            src.startsWith("/tongxing/posters/") ||
                src == "/anvil/teaser-poster.jpg" ||
                src == "/anvil/figures/qualitative.jpg" ||
                src == "/media/about/outside-the-wall.jpg"
            )
    ) {
        val size = if (compact) 640 else 800
        return "${src.removeSuffix(".jpg")}.$size.webp"
    }
    return src
}

suspend fun loadCachedAvifBitmap(src: String): ImageBitmap? {
    decodedBitmapCache[src]?.let { return it }
    val compact = window.innerWidth <= 840
    val gate = if (compact) mobileDecodeGate else desktopDecodeGate
    return gate.withPermit {
        decodedBitmapCache[src]?.let { return@withPermit it }
        val u8 = runCatching { jsFetchRawBytes(src).await<Uint8Array?>() }
            .getOrNull() ?: return@withPermit null
        if (u8.length <= 0) return@withPermit null
        val bytes = copyUint8ToByteArray(u8)
        val bmp = runCatching { SkiaImage.makeFromEncoded(bytes).toComposeImageBitmap() }.getOrNull()
            ?: return@withPermit null
        decodedBitmapCache[src] = bmp
        if (compact) {
            delay(16)
        }
        bmp
    }
}

suspend fun prewarmPreviewImages(sources: List<String>) {
    val compact = window.innerWidth <= 840
    for (src in sources) {
        val preview = resolvePreviewUrl(src, compact)
        if (decodedBitmapCache[preview] == null) {
            loadCachedAvifBitmap(preview)
            if (compact) delay(24)
        }
    }
}

@Composable
fun ComposeAvifImage(
    src: String,
    alt: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    transparentStage: Boolean = false,
) {
    val compact = window.innerWidth <= 840
    val preview = resolvePreviewUrl(src, compact)
    var bitmap by remember(preview) { mutableStateOf(decodedBitmapCache[preview]) }

    if (bitmap == null) {
        LaunchedEffect(preview) {
            bitmap = loadCachedAvifBitmap(preview)
        }
    }

    val bgMod = if (transparentStage) {
        Modifier
    } else {
        Modifier.background(MaterialTheme.colorScheme.surfaceContainer)
    }

    Box(modifier = modifier.then(bgMod)) {
        val content: @Composable (ImageBitmap?) -> Unit = { loaded ->
            if (loaded != null) {
                Image(
                    bitmap = loaded,
                    contentDescription = alt,
                    contentScale = contentScale,
                    filterQuality = FilterQuality.Low,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        if (compact) {
            content(bitmap)
        } else {
            Crossfade(targetState = bitmap, label = "avifFade", content = content)
        }
    }
}

/**
 * Hardware-composited browser `<img>` (supports static `.avif`, 30 fps animated `.avif`, `.png`, `.jpg`)
 * with pointer-events pass-through so wheel scrolling and Compose click handlers stay 100% responsive.
 */
@Composable
fun NativeMediaImage(
    src: String,
    alt: String,
    aspectRatio: Float? = null,
    modifier: Modifier = Modifier,
    cornerRadiusDp: Int = 20,
    fitContain: Boolean = true,
    transparentStage: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val shape = RoundedCornerShape(cornerRadiusDp.dp)
    val stageMod = if (transparentStage) {
        Modifier
    } else {
        Modifier.background(MaterialTheme.colorScheme.surfaceContainerLowest)
    }
    val clickMod = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else {
        Modifier
    }
    val ratioMod = if (aspectRatio != null) {
        Modifier.fillMaxWidth().aspectRatio(aspectRatio)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .then(ratioMod)
            .clip(shape)
            .then(stageMod)
            .then(clickMod),
    ) {
        HtmlElementView(
            factory = {
                (document.createElement("img") as HTMLImageElement).apply {
                    setAttribute("decoding", "async")
                    draggable = false
                    style.width = "100%"
                    style.height = "100%"
                    style.display = "block"
                    style.objectFit = if (fitContain) "contain" else "cover"
                    style.borderRadius = "${cornerRadiusDp}px"
                    style.setProperty("user-select", "none")
                    this.src = src
                    this.alt = alt
                    setAttribute("data-src", src)
                    jsPassThroughPointerEvents(this)
                }
            },
            modifier = Modifier.fillMaxSize(),
            update = { img ->
                if (img.getAttribute("data-src") != src) {
                    img.setAttribute("data-src", src)
                    img.src = src
                }
                img.alt = alt
                img.style.objectFit = if (fitContain) "contain" else "cover"
                jsPassThroughPointerEvents(img)
            },
        )
    }
}

/**
 * Hardware-composited silent looping `<video>` (`autoplay loop muted playsinline`) with pointer-events
 * pass-through so scrolling over inline video demos never traps wheel or touch gestures.
 */
@Composable
fun NativeLoopVideo(
    src: String,
    poster: String,
    aspectRatio: Float,
    modifier: Modifier = Modifier,
    cornerRadiusDp: Int = 20,
    onClick: (() -> Unit)? = null,
) {
    val shape = RoundedCornerShape(cornerRadiusDp.dp)
    val clickMod = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(aspectRatio)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .then(clickMod),
    ) {
        HtmlElementView(
            factory = {
                (document.createElement("video") as HTMLVideoElement).apply {
                    muted = true
                    defaultMuted = true
                    loop = true
                    autoplay = true
                    playsInline = true
                    preload = "metadata"
                    setAttribute("muted", "")
                    setAttribute("playsinline", "")
                    setAttribute("autoplay", "")
                    setAttribute("loop", "")
                    style.width = "100%"
                    style.height = "100%"
                    style.display = "block"
                    style.objectFit = "cover"
                    style.borderRadius = "${cornerRadiusDp}px"
                    this.poster = poster
                    this.src = src
                    setAttribute("data-src", src)
                    jsPassThroughPointerEvents(this)
                    runCatching { play() }
                }
            },
            modifier = Modifier.fillMaxSize(),
            update = { video ->
                if (video.getAttribute("data-src") != src) {
                    video.setAttribute("data-src", src)
                    video.poster = poster
                    video.src = src
                    video.load()
                    runCatching { video.play() }
                }
                jsPassThroughPointerEvents(video)
            },
        )
    }
}

@JsFun(
    """(bytes) => {
    try {
        const prev = window.__wallAudioSource;
        if (prev) { try { prev.stop(); } catch (_) {} window.__wallAudioSource = null; }
        const Ctx = window.AudioContext || window.webkitAudioContext;
        if (!Ctx) return;
        const ctx = window.__wallAudioCtx || (window.__wallAudioCtx = new Ctx());
        if (ctx.state === 'suspended') { ctx.resume(); }
        const copy = bytes.buffer.slice(bytes.byteOffset, bytes.byteOffset + bytes.byteLength);
        ctx.decodeAudioData(copy).then((audioBuf) => {
            const src = ctx.createBufferSource();
            src.buffer = audioBuf;
            const gain = ctx.createGain();
            gain.gain.value = 0.52;
            src.connect(gain);
            gain.connect(ctx.destination);
            window.__wallAudioSource = src;
            src.onended = () => { if (window.__wallAudioSource === src) window.__wallAudioSource = null; };
            src.start(0);
        }).catch(() => {});
    } catch (_) {}
}"""
)
private external fun jsPlayWavBytes(bytes: Uint8Array)

@JsFun(
    """() => {
    try {
        const prev = window.__wallAudioSource;
        if (prev) { try { prev.stop(); } catch (_) {} window.__wallAudioSource = null; }
    } catch (_) {}
}"""
)
external fun stopEasterEggAudio()

fun playWavBytes(wav: ByteArray) {
    val u8 = Uint8Array(wav.size)
    for (i in wav.indices) {
        u8[i] = wav[i]
    }
    jsPlayWavBytes(u8)
}
