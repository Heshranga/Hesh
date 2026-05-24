package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface WaterDao {
    // Settings Queries
    @Query("SELECT * FROM water_settings WHERE id = 1 LIMIT 1")
    fun getSettingsFlow(): Flow<WaterSettings?>

    @Query("SELECT * FROM water_settings WHERE id = 1 LIMIT 1")
    suspend fun getSettingsDirect(): WaterSettings?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSettings(settings: WaterSettings)

    // Slots Queries
    @Query("SELECT * FROM daily_plan_slots WHERE date = :date ORDER BY time ASC")
    fun getSlotsForDateFlow(date: String): Flow<List<DailyPlanSlot>>

    @Query("SELECT * FROM daily_plan_slots WHERE date = :date ORDER BY time ASC")
    suspend fun getSlotsForDateDirect(date: String): List<DailyPlanSlot>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSlot(slot: DailyPlanSlot)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSlots(slots: List<DailyPlanSlot>)

    @Update
    suspend fun updateSlot(slot: DailyPlanSlot)

    @Query("DELETE FROM daily_plan_slots WHERE id = :slotId")
    suspend fun deleteSlotById(slotId: Int)

    @Query("DELETE FROM daily_plan_slots WHERE date = :date")
    suspend fun deleteSlotsForDate(date: String)

    @Query("SELECT DISTINCT date FROM daily_plan_slots ORDER BY date DESC")
    fun getUniqueDatesFlow(): Flow<List<String>>
}
