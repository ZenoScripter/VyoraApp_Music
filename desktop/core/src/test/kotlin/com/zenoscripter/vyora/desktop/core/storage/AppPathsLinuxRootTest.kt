package com.zenoscripter.vyora.desktop.core.storage

import java.nio.file.Paths
import org.junit.Assert.assertEquals
import org.junit.Test

class AppPathsLinuxRootTest {

    @Test
    fun nativeInstallFollowsXdgDataHome() {
        val environment = mapOf("XDG_DATA_HOME" to "/data")
        assertEquals(Paths.get("/data", "Vyora"), AppPaths.linuxRoot("/home/user", environment::get))
        assertEquals(Paths.get("/home/user", ".local", "share", "Vyora"), AppPaths.linuxRoot("/home/user", emptyMap<String, String>()::get))
    }

    @Test
    fun flatpakSharesTheNativeDataDirectory() {
        val sandbox = mapOf("FLATPAK_ID" to "io.github.ZenoScripter.Vyora", "XDG_DATA_HOME" to "/home/user/.var/app/io.github.ZenoScripter.Vyora/data")
        assertEquals(Paths.get("/home/user", ".local", "share", "Vyora"), AppPaths.linuxRoot("/home/user", sandbox::get))
        assertEquals(Paths.get("/host", "Vyora"), AppPaths.linuxRoot("/home/user", (sandbox + ("HOST_XDG_DATA_HOME" to "/host"))::get))
    }
}
