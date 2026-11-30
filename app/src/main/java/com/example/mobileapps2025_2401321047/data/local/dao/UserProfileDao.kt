package com.example.mobileapps2025_2401321047.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.mobileapps2025_2401321047.data.local.entity.UserProfile
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {

    /** Emits the profile (or null if missing) and re-emits on every change. */
    @Query("SELECT * FROM user_profile WHERE id = ${UserProfile.SINGLE_ROW_ID}")
    fun observe(): Flow<UserProfile?>

    /** Insert or update the single profile row. */
    @Upsert
    suspend fun upsert(profile: UserProfile)
}
