package com.zenoscripter.vyora.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AutomaticBackupPolicyTest {
    @Test
    fun retentionKeepsNewestMatchingArchivesOnly() {
        val result = automaticBackupFilesToDelete(
            listOf(
                "vyora-auto-backup-100.vyora",
                "notes.txt",
                "vyora-auto-backup-300.vyora",
                "vyora-auto-backup-200.zip",
                "other-archive-500.vyora"
            ),
            retentionCount = 2
        )

        assertEquals(listOf("vyora-auto-backup-100.vyora"), result)
    }

    @Test
    fun retentionAcceptsThreeFiveTen() {
        val files = (1L..12L).map { "vyora-auto-backup-${1700000000000L + it}.vyora" }
        assertEquals(3, files.size - automaticBackupFilesToDelete(files, 3).size)
        assertEquals(5, files.size - automaticBackupFilesToDelete(files, 5).size)
        assertEquals(10, files.size - automaticBackupFilesToDelete(files, 10).size)
    }

    @Test
    fun automaticBackupNameMatchesVyoraNormalizedAndLegacyZip() {
        assertTrue(isAutomaticBackupName("vyora-auto-backup-1700000000000.vyora"))
        assertTrue(isAutomaticBackupName("vyora-auto-backup-1700000000000.vyora.zip"))
        assertTrue(isAutomaticBackupName("vyora-auto-backup-1700000000000.zip"))
        assertFalse(isAutomaticBackupName("vyora-auto-backup-.vyora"))
        assertFalse(isAutomaticBackupName("vyora-auto-backup-abc.vyora"))
        assertFalse(isAutomaticBackupName("vyora-auto-backup-1700000000000.txt"))
        assertFalse(isAutomaticBackupName("Vyora_2026-08-30_1255.vyora"))
        assertFalse(isAutomaticBackupName("../vyora-auto-backup-1.vyora"))
    }

    @Test
    fun retentionCoversProviderNormalizedNames() {
        val files = listOf(
            "vyora-auto-backup-1700000000010.vyora.zip",
            "vyora-auto-backup-1700000000020.vyora",
            "vyora-auto-backup-1700000000030.zip",
            "notes.txt",
            "Vyora_2026-08-30_1255.vyora"
        )
        val deleted = automaticBackupFilesToDelete(files, retentionCount = 2)
        assertEquals(listOf("vyora-auto-backup-1700000000010.vyora.zip"), deleted)
    }

    @Test
    fun vaultEntriesRejectTraversalAndUnknownNames() {
        assertTrue(vaultEntryAllowed("manifest.json"))
        assertTrue(vaultEntryAllowed("data/settings.json"))
        assertTrue(vaultEntryAllowed("data/favorites.json"))
        assertTrue(vaultEntryAllowed("data/followed_artists.json"))
        assertTrue(vaultEntryAllowed("data/playlists.json"))
        assertTrue(vaultEntryAllowed("data/history.json"))
        assertTrue(vaultEntryAllowed("data/downloads.json"))
        assertTrue(vaultEntryAllowed("data/queue.json"))
        assertTrue(vaultEntryAllowed("data/library_organization.json"))
        assertTrue(vaultEntryAllowed("payload.json"))
        assertFalse(vaultEntryAllowed("../manifest.json"))
        assertFalse(vaultEntryAllowed("/etc/passwd"))
        assertFalse(vaultEntryAllowed("data/../../secret.json"))
        assertFalse(vaultEntryAllowed("..\\manifest.json"))
        assertFalse(vaultEntryAllowed("data/evil.json"))
        assertFalse(vaultEntryAllowed(""))
    }

    @Test
    fun everyWrittenVaultSectionIsAcceptedOnRead() {
        val written = setOf(
            VyoraBackupManager.MANIFEST_ENTRY,
            VyoraBackupManager.SETTINGS_ENTRY,
            VyoraBackupManager.FAVORITES_ENTRY,
            VyoraBackupManager.FOLLOWED_ARTISTS_ENTRY,
            VyoraBackupManager.PLAYLISTS_ENTRY,
            VyoraBackupManager.ORGANIZATION_ENTRY,
            VyoraBackupManager.HISTORY_ENTRY,
            VyoraBackupManager.DOWNLOADS_ENTRY,
            VyoraBackupManager.QUEUE_ENTRY
        )
        written.forEach { entry ->
            assertTrue("$entry is written but rejected on read", vaultEntryAllowed(entry))
        }
        assertTrue(written.size <= VyoraBackupManager.MAX_ZIP_ENTRIES)
    }

    @Test
    fun optionalVaultSectionsAreNotRequiredForRestore() {
        val legacyEntries = REQUIRED_VAULT_ENTRIES + VyoraBackupManager.MANIFEST_ENTRY
        assertTrue(vaultStructureCompatible(legacyEntries))
        assertFalse(VyoraBackupManager.ORGANIZATION_ENTRY in REQUIRED_VAULT_ENTRIES)
        assertFalse(VyoraBackupManager.DOWNLOADS_ENTRY in REQUIRED_VAULT_ENTRIES)
    }

    @Test
    fun vaultFileNameUsesVyoraPrefixAndExtension() {
        val name = vyoraVaultFileName(0L)
        assertTrue(name.startsWith("Vyora_"))
        assertTrue(name.endsWith(".vyora"))
        assertFalse(name.contains(" "))
    }

    @Test
    fun missingRequiredVaultSectionIsRejected() {
        val complete = setOf(
            "manifest.json",
            "data/settings.json",
            "data/favorites.json",
            "data/followed_artists.json",
            "data/playlists.json",
            "data/history.json",
            "data/queue.json"
        )
        assertEquals(emptySet<String>(), missingRequiredVaultSections(complete))
        assertEquals(setOf("data/playlists.json"), missingRequiredVaultSections(complete - "data/playlists.json"))
        assertEquals(
            setOf("data/favorites.json", "data/queue.json"),
            missingRequiredVaultSections(complete - "data/favorites.json" - "data/queue.json")
        )
    }

    @Test
    fun previewStructuralCompatibilityMatchesRequiredSections() {
        val complete = setOf(
            "data/settings.json",
            "data/favorites.json",
            "data/followed_artists.json",
            "data/playlists.json",
            "data/history.json",
            "data/queue.json"
        )
        assertTrue(vaultStructureCompatible(complete))
        assertFalse(vaultStructureCompatible(complete - "data/playlists.json"))
        assertFalse(vaultStructureCompatible(complete - "data/favorites.json" - "data/queue.json"))
    }
}
