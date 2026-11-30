package com.example.mobileapps2025_2401321047.data.repository

import com.example.mobileapps2025_2401321047.data.local.dao.UserProfileDao
import com.example.mobileapps2025_2401321047.data.local.entity.UserProfile
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Access to the user's profile. ViewModels depend on this interface, not on Room,
 * so unit tests can pass a simple fake implementation.
 */
interface ProfileRepository {
    fun observeProfile(): Flow<UserProfile?>
    suspend fun saveProfile(profile: UserProfile)
}

class RoomProfileRepository @Inject constructor(
    private val dao: UserProfileDao,
) : ProfileRepository {

    override fun observeProfile(): Flow<UserProfile?> = dao.observe()

    override suspend fun saveProfile(profile: UserProfile) {
        require(profile.emergencyMonths in UserProfile.ALLOWED_EMERGENCY_MONTHS) {
            "emergencyMonths must be 3 or 6, was ${profile.emergencyMonths}"
        }
        // Always the single row, whatever id the caller passed.
        dao.upsert(profile.copy(id = UserProfile.SINGLE_ROW_ID))
    }
}
