package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [
    UserAccountEntity::class,
    BookingRecordEntity::class,
    ManagedOfferEntity::class,
  ],
  version = 1,
  exportSchema = false,
)
abstract class HibaDatabase : RoomDatabase() {
  abstract fun userAccountDao(): UserAccountDao
  abstract fun bookingRecordDao(): BookingRecordDao
  abstract fun managedOfferDao(): ManagedOfferDao

  companion object {
    @Volatile private var INSTANCE: HibaDatabase? = null

    fun getInstance(context: Context): HibaDatabase {
      return INSTANCE
        ?: synchronized(this) {
          INSTANCE
            ?: Room.databaseBuilder(
                context.applicationContext,
                HibaDatabase::class.java,
                "hiba_cristal.db",
              )
              .fallbackToDestructiveMigration(dropAllTables = true)
              .build()
              .also { INSTANCE = it }
        }
    }
  }
}
