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
package org.isoron.uhabits.core.models

import org.isoron.platform.Synchronized
import org.isoron.platform.time.LocalDate
import org.isoron.platform.time.getToday
import kotlin.math.min

class StreakList {
    private val list = ArrayList<Streak>()

    @Synchronized
    fun getBest(limit: Int): List<Streak> {
        list.sortWith { s1: Streak, s2: Streak -> s2.compareLonger(s1) }
        return list.subList(0, min(list.size, limit)).apply {
            sortWith { s1: Streak, s2: Streak -> s2.compareNewer(s1) }
        }.toList()
    }

    @Synchronized
    fun recompute(
        computedEntries: EntryList,
        from: LocalDate,
        to: LocalDate,
        isNumerical: Boolean,
        targetValue: Double,
        targetType: NumericalHabitType
    ) {
        list.clear()
        val today = getToday()
        val entries = computedEntries
            .getByInterval(from, to)
            .filter {
                !it.date.isNewerThan(today) && it.completed
            }

        if (entries.isEmpty()) return

        var begin = entries[0].date
        var end = entries[0].date
        var count = if (entries[0].value == Entry.SKIP) 0 else 1
        for (i in 1 until entries.size) {
            val entry = entries[i]
            val current = entry.date
            if (current == begin.minus(1)) {
                begin = current
                if (entry.value != Entry.SKIP) count++
            } else {
                if (count > 0) list.add(Streak(begin, end, count))
                begin = current
                end = current
                count = if (entry.value == Entry.SKIP) 0 else 1
            }
        }
        if (count > 0) list.add(Streak(begin, end, count))
    }
}
