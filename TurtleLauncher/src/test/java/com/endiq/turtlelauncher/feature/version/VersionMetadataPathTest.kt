package com.endiq.turtlelauncher.feature.version

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class VersionMetadataPathTest {
    @get:Rule val temporary = TemporaryFolder()

    @Test fun newVersionsUseWurst() {
        val version = temporary.newFolder("new")
        assertEquals(File(version, "WurstLauncher"), VersionMetadataPath.resolve(version, "WurstLauncher"))
    }

    @Test fun legacyConfigIconAndInfoStayInPlace() {
        val version = temporary.newFolder("legacy")
        val legacy = File(version, "TurtleLauncher").apply { mkdirs() }
        val config = File(legacy, "VersionConfig.json").apply { writeText("saved settings") }
        assertEquals(legacy, VersionMetadataPath.resolve(version, "WurstLauncher"))
        assertEquals("saved settings", File(VersionMetadataPath.resolve(version, "WurstLauncher"), "VersionConfig.json").readText())
        assertTrue(config.exists())
    }

    @Test fun legacyDirectoryWinsIfBothExist() {
        val version = temporary.newFolder("both")
        val legacy = File(version, "TurtleLauncher").apply { mkdirs() }
        File(version, "WurstLauncher").mkdirs()
        assertEquals(legacy, VersionMetadataPath.resolve(version, "WurstLauncher"))
    }

    @Test fun alreadyBrandedVersionRemainsBranded() {
        val version = temporary.newFolder("wurst")
        val current = File(version, "WurstLauncher").apply { mkdirs() }
        assertEquals(current, VersionMetadataPath.resolve(version, "WurstLauncher"))
    }
}
