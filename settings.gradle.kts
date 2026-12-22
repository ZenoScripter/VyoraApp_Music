pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
    resolutionStrategy {
        eachPlugin {
            if (requested.id.id == "com.spotify.ruler") {
                useModule("com.spotify.ruler:ruler-gradle-plugin:${requested.version ?: "2.0.0-beta-3"}")
            }
        }
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}

includeBuild("providers/youtube/extractor") {
    name = "VyoraExtractor"
    dependencySubstitution {
        substitute(module("com.github.ZenoScripter:VyoraExtractor")).using(project(":"))
    }
}

includeBuild("modules/nexus") {
    name = "VyoraNexus"
    dependencySubstitution {
        substitute(module("com.github.ZenoScripter:VyoraNexus")).using(project(":"))
    }
}

includeBuild("modules/automix") {
    name = "VyoraAutoMix"
    dependencySubstitution {
        substitute(module("com.github.ZenoScripter:VyoraAutoMix")).using(project(":"))
    }
}

rootProject.name = "Vyora"
include(":app")
include(":baselineprofile")
include(":vyora-recognition")
include(":vyora-native-audio")
include(":vyora-extraction")
include(":vyora-audio-dsp")
include(":vyora-js")

project(":vyora-recognition").projectDir = file("modules/recognition")
project(":vyora-native-audio").projectDir = file("modules/native-audio")
project(":vyora-extraction").projectDir = file("providers/youtube/player-analysis")
project(":vyora-audio-dsp").projectDir = file("modules/audio-dsp")
project(":vyora-js").projectDir = file("providers/youtube/js-runtime")
project(":baselineprofile").projectDir = file("modules/baselineprofile")
