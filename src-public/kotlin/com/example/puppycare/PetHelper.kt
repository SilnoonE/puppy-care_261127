package com.example.puppycare

import android.content.Context
import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

object PetHelper {
    const val GLOBAL_PREFS = "GlobalPrefs"
    const val KEY_SELECTED_DOG = "selectedDog"
    const val KEY_SHARED_GOLD = "sharedGold"
    const val KEY_IS_SOUND_ON = "isSoundOn"
    const val KEY_IS_BGM_ON = "isBgmOn"
    const val KEY_IS_SFX_ON = "isSfxOn"

    const val DOG_POODLE = "poodle"
    const val DOG_SHIBA = "shiba"
    const val DOG_CORGI = "corgi"
    const val DOG_BICHON = "bichon"

    // Rebalanced Economy Constants
    const val PRICE_FOOD = 100
    const val PRICE_WATER = 100
    const val PRICE_SNACK = 180
    const val PRICE_ENERGY_PACK = 300

    val OUTFIT_PRICES = intArrayOf(300, 1000, 2500, 6000, 15000)

    const val CORGI_UNLOCK_GOLD = 1500
    const val CORGI_UNLOCK_ACH = 5
    const val BICHON_UNLOCK_GOLD = 3000
    const val BICHON_UNLOCK_ACH = 15

    data class LevelUpResult(
        val leveledUp: Boolean,
        val newLevel: Int,
        val newExp: Int,
        val newMaxExp: Int,
        val newMaxHunger: Int,
        val newMaxThirst: Int,
        val newMaxMood: Int
    )

    fun getSelectedDog(context: Context): String {
        val globalPref = context.getSharedPreferences(GLOBAL_PREFS, Context.MODE_PRIVATE)
        return globalPref.getString(KEY_SELECTED_DOG, DOG_POODLE) ?: DOG_POODLE
    }

    fun setSelectedDog(context: Context, dogType: String) {
        context.getSharedPreferences(GLOBAL_PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_SELECTED_DOG, dogType).apply()
    }

    fun getPrefsName(dogType: String): String {
        return when (dogType) {
            DOG_SHIBA -> "PetCarePrefs_shiba"
            DOG_CORGI -> "PetCarePrefs_corgi"
            DOG_BICHON -> "PetCarePrefs_bichon"
            else -> "PetCarePrefs"
        }
    }

    fun getPrefsName(context: Context): String = getPrefsName(getSelectedDog(context))

    fun getDefaultDogName(context: Context, dogType: String): String {
        return when (dogType) {
            DOG_SHIBA -> context.getString(R.string.default_name_shiba)
            DOG_CORGI -> context.getString(R.string.default_name_corgi)
            DOG_BICHON -> context.getString(R.string.default_name_bichon)
            else -> context.getString(R.string.default_name_poodle)
        }
    }

    fun getBreedDisplayName(context: Context, dogType: String): String {
        return when (dogType) {
            DOG_SHIBA -> context.getString(R.string.dog_shiba)
            DOG_CORGI -> context.getString(R.string.dog_corgi)
            DOG_BICHON -> context.getString(R.string.dog_bichon)
            else -> context.getString(R.string.dog_poodle)
        }
    }

    fun getDogName(context: Context, dogType: String): String {
        val pref = context.getSharedPreferences(getPrefsName(dogType), Context.MODE_PRIVATE)
        val saved = pref.getString("dogName", null)
        return if (saved.isNullOrBlank()) getDefaultDogName(context, dogType) else saved
    }

    fun isBreedUnlocked(context: Context, dogType: String): Boolean {
        if (dogType == DOG_POODLE || dogType == DOG_SHIBA) return true
        val globalPref = context.getSharedPreferences(GLOBAL_PREFS, Context.MODE_PRIVATE)
        if (globalPref.getBoolean("unlocked_$dogType", false)) return true

        val achPref = context.getSharedPreferences("AchievementPrefs", Context.MODE_PRIVATE)
        val completedTotal = achPref.getInt("completed_total_count", 0)
        val unlockedByAch = when (dogType) {
            DOG_CORGI -> completedTotal >= CORGI_UNLOCK_ACH
            DOG_BICHON -> completedTotal >= BICHON_UNLOCK_ACH
            else -> false
        }
        if (unlockedByAch) {
            globalPref.edit().putBoolean("unlocked_$dogType", true).apply()
        }
        return unlockedByAch
    }

    fun unlockBreedWithGold(context: Context, dogType: String): Boolean {
        val cost = when (dogType) {
            DOG_CORGI -> CORGI_UNLOCK_GOLD
            DOG_BICHON -> BICHON_UNLOCK_GOLD
            else -> 0
        }
        val globalPref = context.getSharedPreferences(GLOBAL_PREFS, Context.MODE_PRIVATE)
        val currentGold = globalPref.getInt(KEY_SHARED_GOLD, 0)
        if (currentGold < cost) return false
        globalPref.edit()
            .putInt(KEY_SHARED_GOLD, currentGold - cost)
            .putBoolean("unlocked_$dogType", true)
            .apply()
        return true
    }

    fun isBgmOn(context: Context): Boolean {
        val globalPref = context.getSharedPreferences(GLOBAL_PREFS, Context.MODE_PRIVATE)
        if (globalPref.contains(KEY_IS_BGM_ON)) return globalPref.getBoolean(KEY_IS_BGM_ON, true)
        if (globalPref.contains(KEY_IS_SOUND_ON)) return globalPref.getBoolean(KEY_IS_SOUND_ON, true)
        return context.getSharedPreferences(getPrefsName(context), Context.MODE_PRIVATE)
            .getBoolean(KEY_IS_SOUND_ON, true)
    }

    fun setBgmOn(context: Context, enabled: Boolean) {
        context.getSharedPreferences(GLOBAL_PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_IS_BGM_ON, enabled).apply()
    }

    fun isSfxOn(context: Context): Boolean {
        val globalPref = context.getSharedPreferences(GLOBAL_PREFS, Context.MODE_PRIVATE)
        if (globalPref.contains(KEY_IS_SFX_ON)) return globalPref.getBoolean(KEY_IS_SFX_ON, true)
        if (globalPref.contains(KEY_IS_SOUND_ON)) return globalPref.getBoolean(KEY_IS_SOUND_ON, true)
        return context.getSharedPreferences(getPrefsName(context), Context.MODE_PRIVATE)
            .getBoolean(KEY_IS_SOUND_ON, true)
    }

    fun setSfxOn(context: Context, enabled: Boolean) {
        context.getSharedPreferences(GLOBAL_PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_IS_SFX_ON, enabled).apply()
    }

    fun getOutfitIdsForDog(dogType: String): List<String> {
        return when (dogType) {
            DOG_SHIBA -> listOf("tshirt2_01", "tshirt2_02", "tshirt2_03", "tshirt2_04", "tshirt2_05")
            DOG_CORGI -> listOf("corgi_acc_01", "corgi_acc_02", "corgi_acc_03", "corgi_acc_04", "corgi_acc_05")
            DOG_BICHON -> listOf("bichon_acc_01", "bichon_acc_02", "bichon_acc_03", "bichon_acc_04", "bichon_acc_05")
            else -> listOf("tshirt01", "tshirt02", "tshirt03", "tshirt04", "tshirt05")
        }
    }

    fun getOutfitTier(outfitId: String?): Int {
        if (outfitId.isNullOrEmpty()) return 0
        return when {
            outfitId.endsWith("01") -> 1
            outfitId.endsWith("02") -> 2
            outfitId.endsWith("03") -> 3
            outfitId.endsWith("04") -> 4
            outfitId.endsWith("05") -> 5
            else -> 0
        }
    }

    fun resolveTshirtDrawable(tshirtId: String?): Int {
        return when (tshirtId) {
            "tshirt01" -> R.drawable.tshirt01
            "tshirt02" -> R.drawable.tshirt02
            "tshirt03" -> R.drawable.tshirt03
            "tshirt04" -> R.drawable.tshirt04
            "tshirt05" -> R.drawable.tshirt05
            "tshirt2_01" -> R.drawable.tshirt2_01
            "tshirt2_02" -> R.drawable.tshirt2_02
            "tshirt2_03" -> R.drawable.tshirt2_03
            "tshirt2_04" -> R.drawable.tshirt2_04
            "tshirt2_05" -> R.drawable.tshirt2_05
            else -> 0
        }
    }

    fun resolveAccessoryDrawable(outfitId: String?): Int {
        if (outfitId == null || (!outfitId.startsWith("corgi_acc_") && !outfitId.startsWith("bichon_acc_"))) {
            return 0
        }
        return when (getOutfitTier(outfitId)) {
            1 -> R.drawable.acc_tier_1
            2 -> R.drawable.acc_tier_2
            3 -> R.drawable.acc_tier_3
            4 -> R.drawable.acc_tier_4
            5 -> R.drawable.acc_tier_5
            else -> 0
        }
    }

    fun resolveDogPoseDrawable(dogType: String, stamina: Int, mood: Int): Int {
        val state = when {
            stamina >= 80 && mood >= 80 -> 3
            stamina <= 50 || mood <= 50 -> 2
            else -> 1
        }
        return when (dogType) {
            DOG_SHIBA -> when (state) {
                3 -> R.drawable.puppy02_3
                2 -> R.drawable.puppy02_2
                else -> R.drawable.puppy02_1
            }
            DOG_CORGI -> when (state) {
                3 -> R.drawable.corgi_3
                2 -> R.drawable.corgi_2
                else -> R.drawable.corgi_1
            }
            DOG_BICHON -> when (state) {
                3 -> R.drawable.bichon_3
                2 -> R.drawable.bichon_2
                else -> R.drawable.bichon_1
            }
            else -> when (state) {
                3 -> R.drawable.puppy_3
                2 -> R.drawable.puppy_2
                else -> R.drawable.puppy_1
            }
        }
    }

    fun grantExp(context: Context, dogType: String, amount: Int): LevelUpResult {
        val petPrefs = context.getSharedPreferences(getPrefsName(dogType), Context.MODE_PRIVATE)
        var level = petPrefs.getInt("level", 1)
        var exp = petPrefs.getInt("exp", 0) + amount
        var maxExp = petPrefs.getInt("maxExp", 100)
        var maxHunger = petPrefs.getInt("maxHunger", 100)
        var maxThirst = petPrefs.getInt("maxThirst", 100)
        var maxMood = petPrefs.getInt("maxMood", 100)
        var leveledUp = false

        while (exp >= maxExp) {
            level++
            exp -= maxExp
            maxHunger += 10
            maxThirst += 10
            maxMood += 10
            maxExp += 20
            leveledUp = true
        }

        petPrefs.edit().apply {
            putInt("level", level)
            putInt("exp", exp)
            putInt("maxExp", maxExp)
            putInt("maxHunger", maxHunger)
            putInt("maxThirst", maxThirst)
            putInt("maxMood", maxMood)
            apply()
        }

        if (leveledUp) {
            AchievementManager.updateProgress(context, "achievement_level_reached", level)
        }

        return LevelUpResult(leveledUp, level, exp, maxExp, maxHunger, maxThirst, maxMood)
    }

    data class DogPosition(val x: Float, val y: Float)

    /**
     * Clamps a dog stage's top-left (x, y) coordinates strictly inside the visible room safe zone.
     */
    fun clampDogPosition(
        targetX: Float,
        targetY: Float,
        stageWidth: Float,
        stageHeight: Float,
        minX: Float,
        maxRight: Float,
        minY: Float,
        maxBottom: Float
    ): DogPosition {
        val allowedMaxX = (maxRight - stageWidth).coerceAtLeast(minX)
        val allowedMaxY = (maxBottom - stageHeight).coerceAtLeast(minY)
        return DogPosition(
            x = targetX.coerceIn(minX, allowedMaxX),
            y = targetY.coerceIn(minY, allowedMaxY)
        )
    }

    /**
     * Converts pixel coordinates to normalized [0f..1f] ratios across the full room bounds,
     * allowing per-breed positions to persist across screen sizes and panel expand/collapse states.
     */
    fun normalizeDogPosition(
        x: Float,
        y: Float,
        stageWidth: Float,
        stageHeight: Float,
        minX: Float,
        maxRight: Float,
        minY: Float,
        roomBottom: Float
    ): DogPosition {
        val spanX = (maxRight - stageWidth - minX).coerceAtLeast(1f)
        val spanY = (roomBottom - stageHeight - minY).coerceAtLeast(1f)
        return DogPosition(
            x = ((x - minX) / spanX).coerceIn(0f, 1f),
            y = ((y - minY) / spanY).coerceIn(0f, 1f)
        )
    }

    /**
     * Restores normalized [0f..1f] ratios back into clamped screen coordinates given the current panel top.
     */
    fun denormalizeDogPosition(
        normX: Float,
        normY: Float,
        stageWidth: Float,
        stageHeight: Float,
        minX: Float,
        maxRight: Float,
        minY: Float,
        roomBottom: Float,
        currentBottomLimit: Float
    ): DogPosition {
        val spanX = (maxRight - stageWidth - minX).coerceAtLeast(0f)
        val spanY = (roomBottom - stageHeight - minY).coerceAtLeast(0f)
        val rawX = minX + normX.coerceIn(0f, 1f) * spanX
        val rawY = minY + normY.coerceIn(0f, 1f) * spanY
        return clampDogPosition(rawX, rawY, stageWidth, stageHeight, minX, maxRight, minY, currentBottomLimit)
    }

    fun applyEdgeToEdgeInsets(rootView: View) {
        val initialLeft = rootView.paddingLeft
        val initialTop = rootView.paddingTop
        val initialRight = rootView.paddingRight
        val initialBottom = rootView.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(rootView) { view, windowInsets ->
            val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(
                initialLeft + insets.left,
                initialTop + insets.top,
                initialRight + insets.right,
                initialBottom + insets.bottom
            )
            windowInsets
        }
        ViewCompat.requestApplyInsets(rootView)
    }
}
