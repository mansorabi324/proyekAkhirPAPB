package com.example.satuhati.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.satuhati.data.local.entity.PregnancyProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PregnancyProfileDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertOrUpdateProfile(profile: PregnancyProfileEntity): Long

    @Query("SELECT * FROM pregnancy_profiles WHERE coupleId = :coupleId LIMIT 1")
    fun getProfile(coupleId: String): Flow<PregnancyProfileEntity?>

    @Query("SELECT * FROM pregnancy_profiles ORDER BY updatedAt DESC LIMIT 1")
    fun getLatestProfile(): Flow<PregnancyProfileEntity?>
}
