pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
        google()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        mavenCentral()
        google()
        maven("https://jitpack.io")
    }
}

includeBuild("../providers/youtube/extractor") {
    name = "VyoraExtractor"
    dependencySubstitution {
        substitute(module("com.github.ZenoScripter:VyoraExtractor")).using(project(":"))
    }
}

rootProject.name = "vyora-desktop"

include(":core")
include(":player")
include(":app")
include(":vyora-audio-dsp")
project(":vyora-audio-dsp").projectDir = file("../modules/audio-dsp")
