package com.example.data

import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class WaterRepository(private val waterDao: WaterDao) {

    val settingsFlow: Flow<WaterSettings?> = waterDao.getSettingsFlow()
    val uniqueDatesFlow: Flow<List<String>> = waterDao.getUniqueDatesFlow()

    fun getSlotsForDateFlow(date: String): Flow<List<DailyPlanSlot>> {
        return waterDao.getSlotsForDateFlow(date)
    }

    suspend fun getSettings(): WaterSettings {
        return waterDao.getSettingsDirect() ?: WaterSettings().also {
            waterDao.insertSettings(it)
        }
    }

    suspend fun updateSettings(settings: WaterSettings) {
        waterDao.insertSettings(settings)
    }

    suspend fun clearSlotsForDate(date: String) {
        waterDao.deleteSlotsForDate(date)
    }

    /**
     * Complete a pending slot.
     * We record the actual drank volume. If actualVolume > recommendedVolume,
     * we subtract the difference (excess) from the remaining PENDING slots of that day.
     */
    suspend fun markSlotAsDrank(id: Int, actualVolume: Int) {
        val dateSlots = waterDao.getSlotsForDateDirect(getTodayString())
        val targetSlot = dateSlots.find { it.id == id } ?: return
        
        val diff = actualVolume - targetSlot.recommendedVolume
        
        // Update the clicked slot
        val updatedSlot = targetSlot.copy(
            status = "DRANK",
            actualVolume = actualVolume,
            timestamp = System.currentTimeMillis()
        )
        waterDao.insertSlot(updatedSlot)
        
        // If there's an excess, reduce subsequent pending slots
        if (diff > 0) {
            val remainingPending = dateSlots.filter { it.id != id && it.status == "PENDING" }
            if (remainingPending.isNotEmpty()) {
                val reductionPerSlot = diff / remainingPending.size
                val updatedPending = remainingPending.map { slot ->
                    val newRec = (slot.recommendedVolume - reductionPerSlot).coerceAtLeast(0)
                    slot.copy(recommendedVolume = newRec)
                }
                waterDao.insertSlots(updatedPending)
            }
        }
    }

    /**
     * Skip a pending slot.
     * Its recommended volume is distributed and added to all other remaining PENDING slots of today.
     */
    suspend fun markSlotAsSkipped(id: Int) {
        val dateSlots = waterDao.getSlotsForDateDirect(getTodayString())
        val targetSlot = dateSlots.find { it.id == id } ?: return
        
        // Update clicked slot to SKIPPED
        val updatedSlot = targetSlot.copy(
            status = "SKIPPED",
            timestamp = System.currentTimeMillis()
        )
        waterDao.insertSlot(updatedSlot)
        
        val valueToDistribute = targetSlot.recommendedVolume
        val remainingPending = dateSlots.filter { it.id != id && it.status == "PENDING" }
        
        if (remainingPending.isNotEmpty() && valueToDistribute > 0) {
            val additionPerSlot = valueToDistribute / remainingPending.size
            val remainder = valueToDistribute % remainingPending.size
            
            val updatedPending = remainingPending.mapIndexed { idx, slot ->
                val extra = if (idx == 0) additionPerSlot + remainder else additionPerSlot
                slot.copy(recommendedVolume = slot.recommendedVolume + extra)
            }
            waterDao.insertSlots(updatedPending)
        }
    }

    /**
     * Add an ad-hoc custom drink slot for today.
     */
    suspend fun addCustomDrink(volume: Int, timeStr: String) {
        val today = getTodayString()
        val customSlot = DailyPlanSlot(
            date = today,
            time = timeStr,
            recommendedVolume = volume,
            status = "DRANK",
            actualVolume = volume,
            timestamp = System.currentTimeMillis(),
            isCustom = true
        )
        waterDao.insertSlot(customSlot)
    }

    /**
     * Generates the plan slots for a specific date if they don't exist yet.
     */
    suspend fun generatePlanForDateIfNeeded(date: String, forceRegenerate: Boolean = false) {
        val existing = waterDao.getSlotsForDateDirect(date)
        if (existing.isNotEmpty() && !forceRegenerate) {
            return // already generated
        }
        
        if (forceRegenerate) {
            waterDao.deleteSlotsForDate(date)
        }
        
        val settings = getSettings()
        val targetVolume = settings.targetVolumeMl
        val cupSize = settings.standardCupMl
        
        if (targetVolume <= 0 || cupSize <= 0) return
        
        // Number of cups to drink
        var numCups = targetVolume / cupSize
        if (numCups <= 0) numCups = 1
        
        // Determine available time bounds in minutes
        val startMin = settings.parseDayStartMinutes()
        val endMin = settings.parseDayEndMinutes()
        
        if (endMin <= startMin) return // invalid times
        
        // Determine meal minute blocks to skip
        val bStart = settings.parseBreakfastStartMinutes()
        val bEnd = settings.parseBreakfastEndMinutes()
        
        val lStart = settings.parseLunchStartMinutes()
        val lEnd = settings.parseLunchEndMinutes()
        
        val dStart = settings.parseDinnerStartMinutes()
        val dEnd = settings.parseDinnerEndMinutes()
        
        // Check if a minute is in a meal block
        fun isInMeal(min: Int): Boolean {
            val inBreakfast = min in bStart..bEnd
            val inLunch = min in lStart..lEnd
            val inDinner = min in dStart..dEnd
            return inBreakfast || inLunch || inDinner
        }
        
        // Let's find all the viable minutes from startMin to endMin that do NOT overlap with meals
        val viableMinutes = mutableListOf<Int>()
        for (m in startMin..endMin) {
            if (!isInMeal(m)) {
                viableMinutes.add(m)
            }
        }
        
        if (viableMinutes.isEmpty()) return // No valid slots
        
        val generatedSlots = mutableListOf<DailyPlanSlot>()
        
        if (numCups == 1) {
            // Put it in the middle of viable minutes
            val midIndex = viableMinutes.size / 2
            val midTime = viableMinutes[midIndex]
            generatedSlots.add(
                DailyPlanSlot(
                    date = date,
                    time = WaterSettings.formatMinutesToTime(midTime),
                    recommendedVolume = cupSize,
                    status = "PENDING"
                )
            )
        } else {
            // Evenly spaces the N cups across the viable minutes.
            // Spacing index logic:
            val step = (viableMinutes.size - 1).toDouble() / (numCups - 1)
            for (i in 0 until numCups) {
                val index = (i * step).toInt().coerceIn(0, viableMinutes.size - 1)
                val m = viableMinutes[index]
                generatedSlots.add(
                    DailyPlanSlot(
                        date = date,
                        time = WaterSettings.formatMinutesToTime(m),
                        recommendedVolume = cupSize,
                        status = "PENDING"
                    )
                )
            }
        }
        
        if (generatedSlots.isNotEmpty()) {
            waterDao.insertSlots(generatedSlots)
        }
    }

    companion object {
        fun getTodayString(): String {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            return sdf.format(Date())
        }
    }
}
