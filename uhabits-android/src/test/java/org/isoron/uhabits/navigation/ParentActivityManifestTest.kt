/*
 * Copyright (C) 2016-2025 Álinson Santos Xavier <git@axavier.org>
 *
 * This file is part of Loop Habit Tracker.
 *
 * Loop Habit Tracker is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by the
 * Free Software Foundation, either version 3 of the License, or (at your
 * option) any later version.
 *
 * Loop Habit Tracker is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY
 * or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public License for
 * more details.
 *
 * You should have received a copy of the GNU General Public License along
 * with this program. If not, see <http://www.gnu.org/licenses/>.
 */
package org.isoron.uhabits.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class ParentActivityManifestTest {

    private fun readParentActivityEntries(): List<Pair<String, String>> {
        val manifest = File("src/main/AndroidManifest.xml")
        assertTrue("Expected manifest at ${manifest.absolutePath}", manifest.exists())
        val doc = DocumentBuilderFactory.newInstance().apply {
            isNamespaceAware = true
        }.newDocumentBuilder().parse(manifest)

        val androidNs = "http://schemas.android.com/apk/res/android"
        val metaNodes = doc.getElementsByTagName("meta-data")
        val results = mutableListOf<Pair<String, String>>()
        for (i in 0 until metaNodes.length) {
            val meta = metaNodes.item(i) as Element
            val name = meta.getAttributeNS(androidNs, "name")
            if (name == "android.support.PARENT_ACTIVITY") {
                val parentActivity = meta.parentNode as Element
                val activityName = parentActivity.getAttributeNS(androidNs, "name")
                val value = meta.getAttributeNS(androidNs, "value")
                results.add(activityName to value)
            }
        }
        return results
    }

    private fun resolveLikeNavUtils(applicationId: String, rawParentValue: String): String {
        return if (rawParentValue.startsWith(".")) {
            applicationId + rawParentValue
        } else {
            rawParentValue
        }
    }

    @Test
    fun testParentActivityMetadataUsesFullyQualifiedExistingClassNames() {
        val entries = readParentActivityEntries()
        assertEquals(4, entries.size)

        val expectedActivities = setOf(
            ".activities.habits.edit.EditHabitActivity",
            ".activities.habits.show.ShowHabitActivity",
            ".activities.settings.SettingsActivity",
            ".activities.about.AboutActivity"
        )
        assertEquals(expectedActivities, entries.map { it.first }.toSet())

        val expectedParent = "org.isoron.uhabits.activities.habits.list.ListHabitsActivity"
        for ((activityName, parentValue) in entries) {
            assertFalse(
                "PARENT_ACTIVITY for $activityName must not start with '.' " +
                    "because NavUtils prepends applicationId (which breaks with applicationIdSuffix)",
                parentValue.startsWith(".")
            )
            assertEquals("Unexpected parent for $activityName", expectedParent, parentValue)
            Class.forName(parentValue)
        }
    }

    @Test
    fun testParentActivityResolvesAcrossDebugAndCustomApplicationIds() {
        val entries = readParentActivityEntries()
        val applicationIds = listOf(
            "org.isoron.uhabits",
            "org.isoron.uhabits.arinze",
            "com.example.krisuhabits"
        )
        for (appId in applicationIds) {
            for ((activityName, rawParent) in entries) {
                val resolved = resolveLikeNavUtils(appId, rawParent)
                assertEquals(
                    "Resolved parent mismatch for $activityName under applicationId=$appId",
                    "org.isoron.uhabits.activities.habits.list.ListHabitsActivity",
                    resolved
                )
                Class.forName(resolved)
            }
        }
    }
}
