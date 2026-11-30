package com.example.mobileapps2025_2401321047.data.local.seed

import androidx.room.RoomDatabase
import androidx.room.withTransaction
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.mobileapps2025_2401321047.data.local.AppDatabase
import com.example.mobileapps2025_2401321047.di.ApplicationScope
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Provider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Room calls [onCreate] only once – when the database file is created on the first app start.
 * We then insert the demo data.
 *
 * - [database] is a Provider (lazy), because the database itself is built with this callback:
 *   asking for AppDatabase directly would be a circular dependency.
 * - The insert runs in the injected application-wide [scope] (not GlobalScope); Room's suspend
 *   DAO functions run on Room's own background threads, never on the main thread.
 */
class SeedDatabaseCallback @Inject constructor(
    private val database: Provider<AppDatabase>,
    @param:ApplicationScope private val scope: CoroutineScope,
) : RoomDatabase.Callback() {

    override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)
        scope.launch { seed(database.get(), SeedData(LocalDate.now())) }
    }

    private suspend fun seed(db: AppDatabase, data: SeedData) {
        // One transaction: either all demo data is saved, or none.
        db.withTransaction {
            db.userProfileDao().upsert(data.profile)
            db.categoryDao().insertAll(data.categories) // before expenses (foreign key)
            db.expenseDao().insertAll(data.expenses)
            db.goalDao().upsert(data.goal)
            db.savingsBucketDao().upsertAll(data.buckets)
        }
    }
}
