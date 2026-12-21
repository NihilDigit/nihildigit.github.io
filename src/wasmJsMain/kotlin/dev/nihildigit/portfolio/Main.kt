package dev.nihildigit.portfolio

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.window.ComposeViewport
import dev.nihildigit.portfolio.data.LiveStats
import dev.nihildigit.portfolio.data.PortfolioContent
import dev.nihildigit.portfolio.data.PortfolioRepository
import dev.nihildigit.portfolio.resources.Res
import dev.nihildigit.portfolio.resources.google_sans_medium
import dev.nihildigit.portfolio.resources.google_sans_regular
import dev.nihildigit.portfolio.resources.google_sans_semibold
import dev.nihildigit.portfolio.resources.harmonyos_sans_sc_bold
import dev.nihildigit.portfolio.resources.harmonyos_sans_sc_medium
import dev.nihildigit.portfolio.resources.harmonyos_sans_sc_regular
import dev.nihildigit.portfolio.resources.jetbrains_mono_medium
import dev.nihildigit.portfolio.resources.jetbrains_mono_regular
import dev.nihildigit.portfolio.theme.PortfolioTheme
import dev.nihildigit.portfolio.ui.AboutPage
import dev.nihildigit.portfolio.ui.AnvilPage
import dev.nihildigit.portfolio.ui.HomePage
import dev.nihildigit.portfolio.ui.SingleCanvasPortfolioFrame
import dev.nihildigit.portfolio.ui.TongXingPage
import dev.nihildigit.portfolio.ui.homePageMobileItems
import kotlinx.browser.window
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.preloadFont
import org.w3c.dom.events.Event

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    ComposeViewport(viewportContainerId = "ComposeTarget") {
        PortfolioApp()
    }
}

@OptIn(ExperimentalResourceApi::class)
@Composable
private fun PortfolioApp() {
    val latinRegular by preloadFont(Res.font.google_sans_regular, FontWeight.Normal)
    val latinMedium by preloadFont(Res.font.google_sans_medium, FontWeight.Medium)
    val latinSemiBold by preloadFont(Res.font.google_sans_semibold, FontWeight.SemiBold)
    val cjkRegular by preloadFont(Res.font.harmonyos_sans_sc_regular, FontWeight.Normal)
    val cjkMedium by preloadFont(Res.font.harmonyos_sans_sc_medium, FontWeight.Medium)
    val cjkSemiBold by preloadFont(Res.font.harmonyos_sans_sc_bold, FontWeight.SemiBold)
    val monoRegular by preloadFont(Res.font.jetbrains_mono_regular, FontWeight.Normal)
    val monoMedium by preloadFont(Res.font.jetbrains_mono_medium, FontWeight.Medium)

    val fontsReady = latinRegular != null &&
        latinMedium != null &&
        latinSemiBold != null &&
        cjkRegular != null &&
        cjkMedium != null &&
        cjkSemiBold != null &&
        monoRegular != null &&
        monoMedium != null

    if (!fontsReady) {
        return
    }

    var locale by remember { mutableStateOf(detectInitialLocale()) }
    var darkTheme by remember { mutableStateOf(detectInitialDarkTheme()) }
    val reducedMotion = remember { jsPrefersReducedMotion() }
    var route by remember { mutableStateOf(currentRouteFromLocation()) }
    var stats by remember { mutableStateOf(LiveStats()) }
    var emailCopied by remember { mutableStateOf(false) }
    var copyResetJob by remember { mutableStateOf<Job?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        syncDocumentMeta(locale, route)
        persistDarkTheme(darkTheme)
        dismissBootShell()

        val prs = PortfolioRepository.loadBundledPrs()
        if (prs.isNotEmpty()) {
            stats = stats.copy(openAniPrs = prs)
        }

        coroutineScope {
            val pikoMetaDef = async { PortfolioRepository.fetchRepoMeta("NihilDigit/piko") }
            val pikoClosedDef = async { PortfolioRepository.fetchClosedIssueCount("NihilDigit/piko") }
            val pikoExtPrDef = async { PortfolioRepository.fetchExternalMergedPrCount("NihilDigit/piko") }
            val pikoDlDef = async { PortfolioRepository.fetchReleaseDownloads("NihilDigit/piko") }
            val bilbyMetaDef = async { PortfolioRepository.fetchRepoMeta("NihilDigit/Bilby") }
            val bilbyClosedDef = async { PortfolioRepository.fetchClosedIssueCount("NihilDigit/Bilby") }
            val bilbyExtPrDef = async { PortfolioRepository.fetchExternalMergedPrCount("NihilDigit/Bilby") }
            val bilbyDlDef = async { PortfolioRepository.fetchReleaseDownloads("NihilDigit/Bilby") }
            val animekoMetaDef = async { PortfolioRepository.fetchRepoMeta("open-ani/animeko") }

            val pikoMeta = pikoMetaDef.await()
            val bilbyMeta = bilbyMetaDef.await()
            val animekoMeta = animekoMetaDef.await()

            stats = stats.copy(
                pikoStars = pikoMeta?.first ?: stats.pikoStars,
                pikoForks = pikoMeta?.second ?: stats.pikoForks,
                pikoClosedIssues = pikoClosedDef.await() ?: stats.pikoClosedIssues,
                pikoExternalPrs = pikoExtPrDef.await() ?: stats.pikoExternalPrs,
                pikoDownloads = pikoDlDef.await() ?: stats.pikoDownloads,
                bilbyStars = bilbyMeta?.first ?: stats.bilbyStars,
                bilbyForks = bilbyMeta?.second ?: stats.bilbyForks,
                bilbyClosedIssues = bilbyClosedDef.await() ?: stats.bilbyClosedIssues,
                bilbyExternalPrs = bilbyExtPrDef.await() ?: stats.bilbyExternalPrs,
                bilbyDownloads = bilbyDlDef.await() ?: stats.bilbyDownloads,
                animekoStars = animekoMeta?.first ?: stats.animekoStars,
                animekoForks = animekoMeta?.second ?: stats.animekoForks,
            )
        }
    }

    DisposableEffect(locale) {
        val listener: (Event) -> Unit = {
            val next = currentRouteFromLocation()
            route = next
            syncDocumentMeta(locale, next)
        }
        window.addEventListener("popstate", listener)
        window.addEventListener("hashchange", listener)
        onDispose {
            window.removeEventListener("popstate", listener)
            window.removeEventListener("hashchange", listener)
        }
    }

    val latinFamily = remember(latinRegular, latinMedium, latinSemiBold) {
        FontFamily(latinRegular!!, latinMedium!!, latinSemiBold!!)
    }
    val cjkFamily = remember(cjkRegular, cjkMedium, cjkSemiBold) {
        FontFamily(cjkRegular!!, cjkMedium!!, cjkSemiBold!!)
    }
    val monoFamily = remember(monoRegular, monoMedium) {
        FontFamily(monoRegular!!, monoMedium!!)
    }

    val triggerCopyEmail: () -> Unit = {
        copyToClipboard(PortfolioContent.PRIMARY_EMAIL)
        emailCopied = true
        copyResetJob?.cancel()
        copyResetJob = scope.launch {
            delay(1800)
            emailCopied = false
        }
    }

    val goTo: (AppRoute) -> Unit = { target ->
        route = target
        navigateToRoute(target, locale)
    }

    PortfolioTheme(
        darkTheme = darkTheme,
        reducedMotion = reducedMotion,
        latinFamily = latinFamily,
        cjkFamily = cjkFamily,
        monoFamily = monoFamily,
    ) {
        SingleCanvasPortfolioFrame(
            locale = locale,
            darkTheme = darkTheme,
            route = route,
            emailCopied = emailCopied,
            onCopyEmail = triggerCopyEmail,
            onNavigate = goTo,
            onToggleLocale = {
                val next = if (locale == AppLocale.ZH) AppLocale.EN else AppLocale.ZH
                locale = next
                persistLocale(next)
            },
            onToggleDarkTheme = {
                val next = !darkTheme
                darkTheme = next
                persistDarkTheme(next)
            },
            mobileHomeLazyContent = { sizeClass ->
                homePageMobileItems(
                    locale = locale,
                    sizeClass = sizeClass,
                    stats = stats,
                    emailCopied = emailCopied,
                    onCopyEmail = triggerCopyEmail,
                    onNavigate = goTo,
                )
            },
        ) { sizeClass, anchors ->
            when (route) {
                AppRoute.HOME -> HomePage(
                    locale = locale,
                    sizeClass = sizeClass,
                    anchors = anchors,
                    stats = stats,
                    emailCopied = emailCopied,
                    onCopyEmail = triggerCopyEmail,
                    onNavigate = goTo,
                )
                AppRoute.TONGXING -> TongXingPage(
                    locale = locale,
                    sizeClass = sizeClass,
                )
                AppRoute.ANVIL -> AnvilPage(
                    locale = locale,
                    sizeClass = sizeClass,
                )
                AppRoute.ABOUT -> AboutPage(
                    locale = locale,
                    emailCopied = emailCopied,
                    onCopyEmail = triggerCopyEmail,
                    onNavigate = goTo,
                )
            }
        }
    }
}
