package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "water_settings")
data class WaterSettings(
    @PrimaryKey val id: Int = 1,
    val targetVolumeMl: Int = 2000,
    val standardCupMl: Int = 250,
    val dayStartTime: String = "07:00",
    val dayEndTime: String = "22:00",
    val breakfastStartTime: String = "08:00",
    val breakfastEndTime: String = "09:00",
    val lunchStartTime: String = "13:00",
    val lunchEndTime: String = "14:00",
    val dinnerStartTime: String = "19:00",
    val dinnerEndTime: String = "20:00",
    val notificationEnabled: Boolean = true
) {
    fun parseDayStartMinutes() = parseTimeToMinutes(dayStartTime)
    fun parseDayEndMinutes() = parseTimeToMinutes(dayEndTime)
    
    fun parseBreakfastStartMinutes() = parseTimeToMinutes(breakfastStartTime)
    fun parseBreakfastEndMinutes() = parseTimeToMinutes(breakfastEndTime)
    
    fun parseLunchStartMinutes() = parseTimeToMinutes(lunchStartTime)
    fun parseLunchEndMinutes() = parseTimeToMinutes(lunchEndTime)
    
    fun parseDinnerStartMinutes() = parseTimeToMinutes(dinnerStartTime)
    fun parseDinnerEndMinutes() = parseTimeToMinutes(dinnerEndTime)
    
    companion object {
        fun parseTimeToMinutes(timeStr: String): Int {
            val parts = timeStr.split(":")
            if (parts.size != 2) return 0
            val h = parts[0].toIntOrNull() ?: 0
            val m = parts[1].toIntOrNull() ?: 0
            return h * 60 + m
        }
        
        fun formatMinutesToTime(minutes: Int): String {
            val h = (minutes / 60) % 24
            val m = minutes % 60
            return String.format("%02d:%02d", h, m)
        }
    }
}

@Entity(tableName = "daily_plan_slots")
data class DailyPlanSlot(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String,             // Format: "YYYY-MM-DD"
    val time: String,             // Format: "HH:mm"
    val recommendedVolume: Int,   // Dynamically updated ml
    val status: String,           // "PENDING", "DRANK", "SKIPPED"
    val actualVolume: Int = 0,    // what was actually drank
    val timestamp: Long = 0L,      // Milliseconds timestamp of completion/action
    val isCustom: Boolean = false // If user drank an ad-hoc extra glass
)
