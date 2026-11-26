package com.example.puppycare

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object AttendanceManager {
    private const val KEY_STREAK = "attendance_streak_day"
    private const val KEY_LAST_CLAIM_DATE = "attendance_last_claim_date"

    data class DayReward(
        val day: Int,
        val gold: Int = 0,
        val food: Int = 0,
        val water: Int = 0,
        val snack: Int = 0,
        val energyPack: Int = 0,
        val exp: Int = 0,
        val labelRes: Int
    )

    val rewards = listOf(
        DayReward(1, gold = 100, labelRes = R.string.att_day_1_reward),
        DayReward(2, food = 5, water = 5, labelRes = R.string.att_day_2_reward),
        DayReward(3, gold = 250, labelRes = R.string.att_day_3_reward),
        DayReward(4, snack = 5, labelRes = R.string.att_day_4_reward),
        DayReward(5, gold = 500, labelRes = R.string.att_day_5_reward),
        DayReward(6, energyPack = 2, labelRes = R.string.att_day_6_reward),
        DayReward(7, gold = 1000, snack = 10, exp = 100, labelRes = R.string.att_day_7_reward)
    )

    private fun formatDate(date: Date): String =
        SimpleDateFormat("yyyyMMdd", Locale.US).format(date)

    private fun todayString(): String = formatDate(Date())

    private fun yesterdayString(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        return formatDate(cal.time)
    }

    fun canClaimToday(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PetHelper.GLOBAL_PREFS, Context.MODE_PRIVATE)
        val lastDate = prefs.getString(KEY_LAST_CLAIM_DATE, "") ?: ""
        return lastDate != todayString()
    }

    /**
     * Returns which day (1..7) is next to claim, or the last claimed day if already claimed today.
     */
    fun getDisplayDay(context: Context): Int {
        val prefs = context.getSharedPreferences(PetHelper.GLOBAL_PREFS, Context.MODE_PRIVATE)
        val lastDate = prefs.getString(KEY_LAST_CLAIM_DATE, "") ?: ""
        val savedStreak = prefs.getInt(KEY_STREAK, 0)

        return when {
            lastDate == todayString() -> savedStreak.coerceIn(1, 7)
            lastDate == yesterdayString() -> if (savedStreak >= 7) 1 else (savedStreak + 1)
            else -> 1
        }
    }

    fun claimTodayReward(context: Context): DayReward? {
        if (!canClaimToday(context)) return null
        val targetDay = getDisplayDay(context)
        val reward = rewards[targetDay - 1]

        val globalPrefs = context.getSharedPreferences(PetHelper.GLOBAL_PREFS, Context.MODE_PRIVATE)
        val dogType = PetHelper.getSelectedDog(context)
        val petPrefs = context.getSharedPreferences(PetHelper.getPrefsName(dogType), Context.MODE_PRIVATE)

        // Apply gold
        if (reward.gold > 0) {
            val currentGold = globalPrefs.getInt(PetHelper.KEY_SHARED_GOLD, 0)
            globalPrefs.edit().putInt(PetHelper.KEY_SHARED_GOLD, currentGold + reward.gold).apply()
            AchievementManager.incrementProgress(context, "achievement_gold_total", reward.gold)
        }

        // Apply consumable items to currently selected dog
        with(petPrefs.edit()) {
            if (reward.food > 0) putInt("foodCount", petPrefs.getInt("foodCount", 5) + reward.food)
            if (reward.water > 0) putInt("waterCount", petPrefs.getInt("waterCount", 5) + reward.water)
            if (reward.snack > 0) putInt("snackCount", petPrefs.getInt("snackCount", 2) + reward.snack)
            if (reward.energyPack > 0) putInt("energyPackCount", petPrefs.getInt("energyPackCount", 0) + reward.energyPack)
            apply()
        }

        // Apply EXP
        if (reward.exp > 0) {
            PetHelper.grantExp(context, dogType, reward.exp)
        }

        globalPrefs.edit()
            .putInt(KEY_STREAK, targetDay)
            .putString(KEY_LAST_CLAIM_DATE, todayString())
            .apply()

        return reward
    }
}
