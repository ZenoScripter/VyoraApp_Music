import java.util.Properties
import org.gradle.language.jvm.tasks.ProcessResources
import org.gradle.api.tasks.Sync
import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.compose.desktop.application.tasks.AbstractJPackageTask

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose)
}

val versionFile = rootProject.file("../gradle.properties")
val vyoraDesktopVersion = Properties().apply {
    versionFile.inputStream().use(::load)
}.getProperty("vyoraVersionName")?.trim()
    ?: error("vyoraVersionName non trovato in gradle.properties")

require(vyoraDesktopVersion.matches(Regex("^[0-9]+\\.[0-9]+\\.[0-9]+([-.+][0-9A-Za-z.-]+)?$"))) {
    "Versione Vyora Desktop non valida: $vyoraDesktopVersion"
}

val generatedVersionResources = layout.buildDirectory.dir("generated/resources/desktopVersion")
val generateDesktopVersionResource = tasks.register("generateDesktopVersionResource") {
    inputs.property("vyoraDesktopVersion", vyoraDesktopVersion)
    outputs.dir(generatedVersionResources)
    doLast {
        val output = generatedVersionResources.get().file("vyora-desktop-version.properties").asFile
        output.parentFile.mkdirs()
        output.writeText("vyoraDesktopVersion=$vyoraDesktopVersion\n")
    }
}

apply(from = rootProject.file("../gradle/vyora-l10n.gradle.kts"))

@Suppress("UNCHECKED_CAST")
val registerVyoraL10nCompile = extra["registerVyoraL10nCompile"] as (
    String,
    String,
    java.io.File,
    org.gradle.api.provider.Provider<org.gradle.api.file.Directory>
) -> org.gradle.api.tasks.TaskProvider<out org.gradle.api.Task>

val generatedAppL10nResources = layout.buildDirectory.dir("generated/resources/vyoraL10nApp")
val compileAppL10n = registerVyoraL10nCompile(
    "compileAppL10n",
    "app",
    rootProject.file("../l10n/app"),
    generatedAppL10nResources
)

val generatedDesktopL10nResources = layout.buildDirectory.dir("generated/resources/vyoraL10nDesktop")
val compileDesktopL10n = registerVyoraL10nCompile(
    "compileDesktopL10n",
    "desktop",
    rootProject.file("../l10n/desktop"),
    generatedDesktopL10nResources
)

tasks.named<ProcessResources>("processResources") {
    dependsOn(generateDesktopVersionResource, compileAppL10n, compileDesktopL10n)
    from(generatedVersionResources)
    from(generatedAppL10nResources)
    from(generatedDesktopL10nResources)
}

kotlin {
    sourceSets.named("main") {
        val sharedAndroidSources = objects.sourceDirectorySet(
            "sharedAndroidSources",
            "Android sources shared with Vyora Desktop"
        ).apply {
            srcDir(rootProject.file("../app/src/main/java"))
            listOf("apple", "jiosaavn", "lastfm", "qobuz", "spotify", "tidal", "youtube").forEach {
                srcDir(rootProject.file("../providers/$it/android/src/main/java"))
            }
            include("com/zenoscripter/vyora/ui/i18n/**/*.kt")
            include("com/zenoscripter/vyora/data/playlistimport/PlaylistImportResolver.kt")
            include("com/zenoscripter/vyora/data/playlistimport/PlaylistImportSessionStore.kt")
            include("com/zenoscripter/vyora/data/playlistimport/PlaylistImportBatch.kt")
            include("com/zenoscripter/vyora/ui/playlistimport/SpotifyLibraryDialog.kt")
            include("com/zenoscripter/vyora/data/donation/DonationGoal.kt")
            include("com/zenoscripter/vyora/ui/support/DonationGoalVisuals.kt")
            include("com/zenoscripter/vyora/ui/update/VyoraReleaseContent.kt")
            include("com/zenoscripter/vyora/ui/theme/VyoraTypeRhythm.kt")
            include("com/zenoscripter/vyora/update/AppUpdateProgress.kt")
            include("com/zenoscripter/vyora/update/ReleaseHighlights.kt")
            include("com/zenoscripter/vyora/domain/VyoraAudio.kt")
            include("com/zenoscripter/vyora/domain/VyoraAppIcon.kt")
            include("com/zenoscripter/vyora/domain/SouthAsianMusic.kt")
            include("com/zenoscripter/vyora/ui/HomeSoundtrackPortraits.kt")
            include("com/zenoscripter/vyora/ui/CityLandmarks.kt")
            include("com/zenoscripter/vyora/ui/CityLandmarksWorld.kt")
            include("com/zenoscripter/vyora/ui/ChartVinyl.kt")
            include("com/zenoscripter/vyora/domain/ParametricEqualizer.kt")
            include("com/zenoscripter/vyora/domain/OrbitEqualizer.kt")
            include("com/zenoscripter/vyora/domain/PlaylistImportFailureKind.kt")
            include("com/zenoscripter/vyora/domain/DownloadQualityChoice.kt")
            include("com/zenoscripter/vyora/domain/NightListening.kt")
            include("com/zenoscripter/vyora/domain/SmartAudioProfiles.kt")
            include("com/zenoscripter/vyora/domain/SmartResume.kt")
            include("com/zenoscripter/vyora/domain/AdaptiveListening.kt")
            include("com/zenoscripter/vyora/domain/LyricsProviderPriority.kt")
            include("com/zenoscripter/vyora/domain/GoogleArtworkUrl.kt")
            include("com/zenoscripter/vyora/data/ArtworkResolution.kt")
            include("com/zenoscripter/vyora/data/ArtworkFetchStrategy.kt")
            include("com/zenoscripter/vyora/data/YoutubeAvatarFallbackInterceptor.kt")
            include("com/zenoscripter/vyora/data/editorial/EditorialPicks.kt")
            include("com/zenoscripter/vyora/feature/radio/RadioCategory.kt")
            include("com/zenoscripter/vyora/feature/radio/RadioFavoriteSort.kt")
            include("com/zenoscripter/vyora/domain/Models.kt")
            include("com/zenoscripter/vyora/domain/ArtistIdentity.kt")
            include("com/zenoscripter/vyora/domain/PlaybackManifest.kt")
            include("com/zenoscripter/vyora/domain/VideoQuality.kt")
            include("com/zenoscripter/vyora/domain/VyoraContentLocales.kt")
            include("com/zenoscripter/vyora/domain/VyoraMusicRegion.kt")
            include("com/zenoscripter/vyora/domain/SmartOffline.kt")
            include("com/zenoscripter/vyora/domain/PlaylistOrganization.kt")
            include("com/zenoscripter/vyora/domain/PlaylistAlbums.kt")
            include("com/zenoscripter/vyora/viewmodel/PlaybackTitleKey.kt")
            include("com/zenoscripter/vyora/feature/discovery/BubbleOrbit.kt")
            include("com/zenoscripter/vyora/feature/discovery/DiscoveryModels.kt")
            include("com/zenoscripter/vyora/feature/discovery/DiscoveryDeck.kt")
            include("com/zenoscripter/vyora/feature/discovery/DiscoveryEngine.kt")
            include("com/zenoscripter/vyora/feature/discovery/DiscoveryRanker.kt")
            include("com/zenoscripter/vyora/feature/discovery/DiscoveryFilmScores.kt")
            include("com/zenoscripter/vyora/feature/discovery/DiscoveryInteractionCodec.kt")
            include("com/zenoscripter/vyora/feature/discovery/MusicBrainzScout.kt")
            include("com/zenoscripter/vyora/data/lore/ArtistLoreRepository.kt")
            include("com/zenoscripter/vyora/data/ArtistBiographyRules.kt")
            include("com/zenoscripter/vyora/data/apple/AppleArtistPage.kt")
            include("com/zenoscripter/vyora/data/apple/AppleDeveloperTokenProvider.kt")
            include("com/zenoscripter/vyora/data/apple/AppleExploreCatalog.kt")
            include("com/zenoscripter/vyora/data/apple/AppleMatchScoring.kt")
            include("com/zenoscripter/vyora/data/apple/AppleMusicCatalogPage.kt")
            include("com/zenoscripter/vyora/data/apple/AppleMusicEditorialRepository.kt")
            include("com/zenoscripter/vyora/data/apple/AppleMusicHomeShelves.kt")
            include("com/zenoscripter/vyora/data/apple/AppleTitleMatcher.kt")
            include("com/zenoscripter/vyora/data/apple/AppleTrackMetadata.kt")
            include("com/zenoscripter/vyora/data/apple/AppleSongDetails.kt")
            include("com/zenoscripter/vyora/data/local/ArtistLoreEntity.kt")
            exclude("com/zenoscripter/vyora/ui/i18n/VyoraPersonalizedSearchStrings.kt")
            exclude("com/zenoscripter/vyora/ui/i18n/VyoraPersonalCollectionStrings.kt")
            exclude("com/zenoscripter/vyora/ui/i18n/VyoraSmartOfflineCount.kt")
            exclude("com/zenoscripter/vyora/ui/i18n/VyoraRadioLibraryStrings.kt")
            exclude("com/zenoscripter/vyora/ui/i18n/VyoraHomeCompositionStrings.kt")
            exclude("com/zenoscripter/vyora/ui/i18n/VyoraMoodStyleStrings.kt")
            exclude("com/zenoscripter/vyora/ui/i18n/VyoraFreshDiscoveryStrings.kt")
        }
        kotlin.source(sharedAndroidSources)
    }
}

val generatedComposeResources = layout.buildDirectory.dir("generated/composeResources/main")
val prepareComposeResources = tasks.register<Sync>("prepareComposeResources") {
    from(layout.projectDirectory.file("src/main/resources/icons/vyora.png"))
    from(layout.projectDirectory.file("src/main/resources/icons/vyora_mark.png"))
    from(layout.projectDirectory.dir("src/main/launcher-icons"))
    from(layout.projectDirectory.file("../../app/src/main/res/drawable/vyora_logo.png"))
    from(layout.projectDirectory.file("../../app/src/main/res/drawable-nodpi/onboarding_vyora_brand.webp"))
    into(generatedComposeResources.map { it.dir("drawable") })
}

dependencies {
    implementation(project(":core"))
    implementation(project(":player"))

    implementation(compose.desktop.currentOs)
    implementation(libs.compose.material3)
    implementation(libs.compose.foundation)
    implementation(libs.compose.ui)
    implementation(libs.compose.resources)

    implementation(libs.kotlinx.coroutines.swing)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.json)
    implementation(libs.okhttp)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    implementation(libs.okio)
    implementation(libs.jna)
    implementation(libs.jna.platform)
    implementation(libs.dbus.core)
    runtimeOnly(libs.dbus.unixsocket)

    implementation(libs.slf4j.api)
    compileOnly(libs.room.common)

    runtimeOnly(libs.slf4j.simple)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}

compose.resources {
    publicResClass = true
    packageOfResClass = "com.zenoscripter.vyora.desktop.app.generated.resources"
    customDirectory("main", prepareComposeResources.map { generatedComposeResources.get() })
}

tasks.withType<AbstractJPackageTask>().configureEach {
    if (name.endsWith("Rpm")) {
        freeArgs.addAll(
            "--linux-package-deps",
            "\"libvlc.so.5()(64bit), (vlc-plugins-base if vlc-libs), (vlc-plugins-extra if vlc-libs), " +
                "(vlc-plugin-ffmpeg if vlc-libs), (vlc-plugin-pulseaudio if vlc-libs)\"",
        )
    }
}

compose.desktop {
    application {
        mainClass = "com.zenoscripter.vyora.desktop.app.MainKt"

        buildTypes.release.proguard {
            isEnabled.set(false)
        }

        nativeDistributions {
            targetFormats(TargetFormat.Msi, TargetFormat.Exe, TargetFormat.Deb, TargetFormat.Rpm)
            packageName = "Vyora"
            packageVersion = vyoraDesktopVersion.substringBefore('-').substringBefore('+')
            description = "Vyora Desktop"
            copyright = "Copyright (c) LUC4N3X"
            vendor = "ZenoScripter"
            licenseFile.set(rootProject.file("packaging/windows/TERMS.txt"))
            includeAllModules = true
            appResourcesRootDir.set(project.layout.projectDirectory.dir("resources"))

            linux {
                iconFile.set(layout.projectDirectory.file("src/main/resources/icons/vyora.png"))
                packageName = "vyora"
                shortcut = true
                menuGroup = "AudioVideo"
                appCategory = "AudioVideo"
                debMaintainer = "ZenoScripter"
                rpmLicenseType = "GPL-3.0-only"
            }

            windows {
                iconFile.set(rootProject.file("packaging/windows/vyora.ico"))
                menu = true
                menuGroup = "Vyora"
                shortcut = true
                dirChooser = true
                perUserInstall = true
                upgradeUuid = "0f3f2d8c-2f1e-4a7b-9a51-6d9c2a1f5b74"
            }
        }
    }
}
