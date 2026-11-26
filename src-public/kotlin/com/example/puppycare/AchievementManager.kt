package com.example.puppycare

import android.content.Context
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object AchievementManager {
    private const val PREFS_NAME = "AchievementPrefs"

    private fun todayKey(): String {
        return SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
    }

    fun incrementProgress(context: Context, key: String, amount: Int = 1) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val currentProgress = prefs.getInt(key, 0)
        val newProgress = currentProgress + amount
        prefs.edit().putInt(key, newProgress).apply()

        checkAchievements(context, key, newProgress)
        evaluateComplexAchievements(context)
        updateMasterAchievements(context)
    }

    fun updateProgress(context: Context, key: String, value: Int) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val currentProgress = prefs.getInt(key, 0)
        if (value > currentProgress) {
            prefs.edit().putInt(key, value).apply()
            checkAchievements(context, key, value)
            evaluateComplexAchievements(context)
            updateMasterAchievements(context)
        }
    }

    /**
     * Tracks daily care actions (feed, water, snack, walk) for mix_83 and mix_84.
     */
    fun recordDailyCareAction(context: Context, actionType: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val today = todayKey()
        val savedDate = prefs.getString("daily_care_date", "")

        val editor = prefs.edit()
        var fed = prefs.getBoolean("daily_did_feed", false)
        var watered = prefs.getBoolean("daily_did_water", false)
        var snacked = prefs.getBoolean("daily_did_snack", false)
        var walked = prefs.getBoolean("daily_did_walk", false)
        var todayActions = prefs.getInt("daily_care_actions_today", 0)
        var perfectDayRecorded = prefs.getBoolean("daily_perfect_recorded", false)

        if (savedDate != today) {
            fed = false
            watered = false
            snacked = false
            walked = false
            todayActions = 0
            perfectDayRecorded = false
            editor.putString("daily_care_date", today)
        }

        when (actionType) {
            "feed" -> fed = true
            "water" -> watered = true
            "snack" -> snacked = true
            "walk" -> walked = true
        }
        todayActions++

        editor.putBoolean("daily_did_feed", fed)
        editor.putBoolean("daily_did_water", watered)
        editor.putBoolean("daily_did_snack", snacked)
        editor.putBoolean("daily_did_walk", walked)
        editor.putInt("daily_care_actions_today", todayActions)

        if (!perfectDayRecorded && fed && watered && snacked && walked) {
            perfectDayRecorded = true
            editor.putBoolean("daily_perfect_recorded", true)
            val newPerfectCount = prefs.getInt("achievement_perfect_day_count", 0) + 1
            editor.putInt("achievement_perfect_day_count", newPerfectCount)
            editor.apply()
            checkAchievements(context, "achievement_perfect_day_count", newPerfectCount)
        } else {
            editor.apply()
        }

        val currentMaxCare = prefs.getInt("achievement_daily_care_max", 0)
        if (todayActions > currentMaxCare) {
            prefs.edit().putInt("achievement_daily_care_max", todayActions).apply()
            checkAchievements(context, "achievement_daily_care_max", todayActions)
        }

        evaluateComplexAchievements(context)
        updateMasterAchievements(context)
    }

    /**
     * Evaluates cumulative multi-condition achievements (mix_85 ~ mix_90).
     */
    fun evaluateComplexAchievements(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val feeds = prefs.getInt("achievement_feed_count", 0)
        val waters = prefs.getInt("achievement_water_count", 0)
        val snacks = prefs.getInt("achievement_snack_count", 0)
        val walks = prefs.getInt("achievement_walk_count", 0)
        val playDays = prefs.getInt("achievement_play_days", 0)
        val level = prefs.getInt("achievement_level_reached", 1)
        val totalGold = prefs.getInt("achievement_gold_total", 0)

        fun setIfMet(key: String, condition: Boolean) {
            if (condition && prefs.getInt(key, 0) < 1) {
                prefs.edit().putInt(key, 1).apply()
                checkAchievements(context, key, 1)
            }
        }

        setIfMet("achievement_routine_happy_count", feeds >= 5 && waters >= 5 && snacks >= 3)
        setIfMet("achievement_health_manager_count", feeds >= 50 && waters >= 50)
        setIfMet("achievement_fun_day_count", snacks >= 10 && walks >= 5)
        setIfMet("achievement_reliable_owner_count", feeds >= 100 && waters >= 100 && walks >= 50)
        setIfMet("achievement_everyday_together_count", playDays >= 7 && walks >= 10)
        setIfMet("achievement_growth_record_count", level >= 10 && totalGold >= 10000)
    }

    private fun checkAchievements(context: Context, key: String, newValue: Int) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        AchievementData.achievements.forEach { achievement ->
            if (achievement.progressKey == key && newValue >= achievement.targetValue) {
                val notifyKey = "notified_${achievement.id}"
                if (!prefs.getBoolean(notifyKey, false)) {
                    prefs.edit().putBoolean(notifyKey, true).apply()
                    showAchievementToast(context, achievement)
                }
            }
        }
    }

    private fun showAchievementToast(context: Context, achievement: Achievement) {
        val title = context.getString(achievement.titleRes)
        val message = context.getString(R.string.achievement_unlocked_msg, title)
        Toast.makeText(
            context,
            "${context.getString(R.string.achievement_unlocked)}\n$message",
            Toast.LENGTH_SHORT
        ).show()
    }

    fun updateMasterAchievements(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        var careCompleted = 0
        var walkCompleted = 0
        var growthCompleted = 0
        var totalCompletedExcludingFinal = 0

        AchievementData.achievements.forEach { achievement ->
            if (achievement.id == "mas_100") return@forEach
            val progress = prefs.getInt(achievement.progressKey, 0)
            if (progress >= achievement.targetValue) {
                totalCompletedExcludingFinal++
                when (achievement.categoryRes) {
                    R.string.cat_care -> careCompleted++
                    R.string.cat_walk -> walkCompleted++
                    R.string.cat_growth -> growthCompleted++
                }
            }
        }

        prefs.edit().apply {
            putInt("completed_care_count", careCompleted)
            putInt("completed_walk_count", walkCompleted)
            putInt("completed_growth_count", growthCompleted)
            putInt("completed_total_count", totalCompletedExcludingFinal)
            apply()
        }

        checkAchievements(context, "completed_care_count", careCompleted)
        checkAchievements(context, "completed_walk_count", walkCompleted)
        checkAchievements(context, "completed_growth_count", growthCompleted)
        checkAchievements(context, "completed_total_count", totalCompletedExcludingFinal)
    }

    fun checkDailyPlay(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val today = todayKey()
        val lastDate = prefs.getString("last_play_date_for_achievement", "")

        if (today != lastDate) {
            prefs.edit().putString("last_play_date_for_achievement", today).apply()
            incrementProgress(context, "achievement_play_days", 1)
        }
    }
}
