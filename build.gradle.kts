import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.compose.multiplatform)
}

compose.resources {
    publicResClass = true
    packageOfResClass = "dev.nihildigit.portfolio.resources"
}

kotlin {
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        outputModuleName.set("portfolio")
        browser {
            commonWebpackConfig {
                outputFileName = "portfolio.js"
            }
        }
        binaries.executable()
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.cmp.runtime)
            implementation(libs.cmp.foundation)
            implementation(libs.cmp.ui)
            implementation(libs.cmp.material3)
            implementation(libs.cmp.components.resources)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
        }
        wasmJsMain.dependencies {
            implementation(libs.kotlinx.browser)
        }
    }
}

val distDirProvider = layout.buildDirectory.dir("dist/wasmJs/productionExecutable")
tasks.named("wasmJsBrowserDistribution") {
    val targetDir = distDirProvider
    doLast {
        val distDir = targetDir.get().asFile
        val indexFile = distDir.resolve("index.html")
        if (indexFile.exists()) {
            indexFile.copyTo(distDir.resolve("404.html"), overwrite = true)
            for (route in listOf("tongxing", "anvil", "about", "zh")) {
                val routeIndex = distDir.resolve(route).resolve("index.html")
                routeIndex.parentFile.mkdirs()
                indexFile.copyTo(routeIndex, overwrite = true)
            }
        }
    }
}
