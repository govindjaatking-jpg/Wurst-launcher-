package com.endiq.turtlelauncher.utils

import android.content.Context
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.endiq.turtlelauncher.utils.path.PathManager
import net.endiq.launcher.Tools
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption

/** Installs bundled presets without replacing any user-created/edited layout. */
class CopyDefaultFromAssets {
    companion object {
        private const val DEFAULT = "default.json"
        private const val MOJO = "Mojo.json"
        private const val LEGACY = "turtle_control_presets/legacy-default.json"

        @JvmStatic
        @Throws(IOException::class)
        fun copyFromAssets(context: Context?) {
            if (context == null) return
            val dir = File(PathManager.DIR_CTRLMAP_PATH)
            if (!dir.isDirectory && !dir.mkdirs()) throw IOException("Could not create control layout directory: $dir")
            val defaultFile = File(dir, DEFAULT)
            if (!defaultFile.exists()) {
                copyDefault(context, defaultFile)
            } else if (isLegacyDefault(context, defaultFile)) {
                // Keep the old stock layout selectable and preserve its exact bytes before
                // replacing only a known, unchanged default. Never overwrite a user file.
                val backup = availableFile(dir, "Turtle-Classic")
                defaultFile.copyTo(backup, overwrite = false)
                copyDefault(context, defaultFile)
            }

            // A user who already has a custom default can opt in without losing it. If
            // Mojo.json itself belongs to the user, use a distinct name instead.
            val mojo = if (!File(dir, MOJO).exists()) File(dir, MOJO) else File(dir, "Wurst-Mojo.json")
            if (!mojo.exists()) Tools.copyAssetFile(context, DEFAULT, dir.absolutePath, mojo.name, false)
            Tools.copyAssetFile(context, "turtle_control_presets/survival.json", dir.absolutePath, "Survival.json", false)
        }

        private fun copyDefault(context: Context, destination: File) {
            // Same-directory replacement avoids leaving a truncated default on a failed write.
            val temporary = File(destination.parentFile, ".wurst-default.tmp")
            try {
                context.assets.open(DEFAULT).use { input ->
                    temporary.outputStream().use { output -> input.copyTo(output) }
                }
                Files.move(temporary.toPath(), destination.toPath(), StandardCopyOption.REPLACE_EXISTING)
            } finally {
                if (temporary.exists()) temporary.delete()
            }
        }

        private fun availableFile(dir: File, base: String): File {
            var candidate = File(dir, "$base.json")
            var suffix = 2
            while (candidate.exists()) candidate = File(dir, "$base-${suffix++}.json")
            return candidate
        }

        private fun isLegacyDefault(context: Context, file: File): Boolean = runCatching {
            val current = file.bufferedReader().use { it.readText() }
            // This is the exact previous bundled layout, not a user-editable setting.
            val reference = context.assets.open(LEGACY).bufferedReader().use { it.readText() }
            isLegacyDefault(current, reference)
        }.getOrDefault(false)

        /** Compare structure, ignoring formatting, global scale and the editor's fileName cache. */
        internal fun isLegacyDefault(current: String, reference: String): Boolean = runCatching {
            fun normalized(text: String): JsonObject? {
                val root = JsonParser.parseString(text).takeIf { it.isJsonObject }?.asJsonObject ?: return null
                val info = root.getAsJsonObject("mControlInfoDataList") ?: return null
                val copy = root.deepCopy()
                copy.remove("scaledAt")
                copy.getAsJsonObject("mControlInfoDataList")?.remove("fileName")
                // A layout that is not the stock v8 default must never be migrated.
                if (info.get("author")?.takeUnless { it.isJsonNull }?.asString != "Turtle Officials" ||
                    info.get("name")?.takeUnless { it.isJsonNull }?.asString != "Default") return null
                return copy
            }
            val expected = normalized(reference) ?: return@runCatching false
            val actual = normalized(current) ?: return@runCatching false
            actual == expected
        }.getOrDefault(false)
    }
}
