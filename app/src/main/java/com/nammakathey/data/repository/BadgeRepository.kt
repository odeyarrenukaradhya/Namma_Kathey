package com.nammakathey.data.repository

import android.content.Context
import android.content.SharedPreferences

class BadgeRepository(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("badges_prefs", Context.MODE_PRIVATE)

    fun hasBadge(badgeId: String): Boolean {
        return prefs.contains(badgeId)
    }

    fun unlockBadge(badgeId: String) {
        val timestamp = System.currentTimeMillis()
        prefs.edit().putLong(badgeId, timestamp).apply()
    }

    fun getBadgeTimestamp(badgeId: String): Long? {
        return if (prefs.contains(badgeId)) prefs.getLong(badgeId, 0L) else null
    }

    fun getEarnedBadgesCount(): Int {
        return prefs.all.size
    }
}
