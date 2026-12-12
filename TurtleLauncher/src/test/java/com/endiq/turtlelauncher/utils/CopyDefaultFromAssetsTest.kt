package com.endiq.turtlelauncher.utils

import com.google.gson.JsonParser
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CopyDefaultFromAssetsTest {
    private val reference = """
        {"version":8,"scaledAt":100,"mControlInfoDataList":{"author":"Turtle Officials","name":"Default","desc":"New Controls for TurtleLauncher","version":"null"},"mControlDataList":[{"name":"W","keycodes":[87,0,0,0],"dynamicX":"0","dynamicY":"0"}],"mDrawerDataList":[],"mJoystickDataList":[]}
    """.trimIndent()

    @Test fun unchangedStockMatchesRegardlessOfFormatting() {
        val reordered = JsonParser.parseString(reference).asJsonObject
        val compact = reordered.toString()
        assertTrue(CopyDefaultFromAssets.isLegacyDefault(reference, compact))
    }

    @Test fun ignoresGlobalScaleAndEditorFileNameCache() {
        val current = JsonParser.parseString(reference).asJsonObject
        current.addProperty("scaledAt", 125)
        current.getAsJsonObject("mControlInfoDataList").addProperty("fileName", "default.json")
        assertTrue(CopyDefaultFromAssets.isLegacyDefault(current.toString(), reference))
    }

    @Test fun neverMigratesEditedControlsOrMetadata() {
        val moved = JsonParser.parseString(reference).asJsonObject
        moved.getAsJsonArray("mControlDataList")[0].asJsonObject.addProperty("dynamicX", "20")
        assertFalse(CopyDefaultFromAssets.isLegacyDefault(moved.toString(), reference))

        val renamed = JsonParser.parseString(reference).asJsonObject
        renamed.getAsJsonObject("mControlInfoDataList").addProperty("name", "My layout")
        assertFalse(CopyDefaultFromAssets.isLegacyDefault(renamed.toString(), reference))

        val author = JsonParser.parseString(reference).asJsonObject
        author.getAsJsonObject("mControlInfoDataList").addProperty("author", "Wurst Launcher")
        assertFalse(CopyDefaultFromAssets.isLegacyDefault(author.toString(), reference))
    }

    @Test fun malformedAndUnknownLayoutsAreNotMigrated() {
        assertFalse(CopyDefaultFromAssets.isLegacyDefault("not json", reference))
        assertFalse(CopyDefaultFromAssets.isLegacyDefault("{}", reference))
        assertFalse(CopyDefaultFromAssets.isLegacyDefault(reference.replace("\"version\":8", "\"version\":7"), reference))
    }
}
