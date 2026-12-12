package com.endiq.turtlelauncher.feature.version

import java.io.File

/** Keeps existing version configs, loader info and icons when a launcher is rebranded. */
internal object VersionMetadataPath {
    private const val LEGACY_FOLDER = "TurtleLauncher"

    fun resolve(version: File, launcherName: String): File {
        val legacy = File(version, LEGACY_FOLDER)
        val current = File(version, launcherName)
        // An existing legacy directory wins, even if an empty current directory exists.
        // New versions use the current brand; never move or delete old metadata.
        return if (legacy.isDirectory) legacy else current
    }
}
