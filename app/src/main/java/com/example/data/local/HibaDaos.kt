package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UserAccountDao {
  @Query("SELECT * FROM user_accounts ORDER BY createdAt DESC")
  fun observeAllUsers(): Flow<List<UserAccountEntity>>

  @Query("SELECT * FROM user_accounts WHERE id = :id LIMIT 1")
  fun observeUserById(id: Long): Flow<UserAccountEntity?>

  @Query("SELECT * FROM user_accounts WHERE phone = :phone LIMIT 1")
  suspend fun findByPhone(phone: String): UserAccountEntity?

  @Query("SELECT COUNT(*) FROM user_accounts WHERE role = :role")
  suspend fun countByRole(role: String): Int

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insertUser(user: UserAccountEntity): Long

  @Query("UPDATE user_accounts SET passwordSalt = :salt, passwordHash = :hash WHERE phone = :phone")
  suspend fun updatePasswordByPhone(phone: String, salt: String, hash: String)
}

@Dao
interface BookingRecordDao {
  @Query("SELECT * FROM booking_records ORDER BY createdAt DESC")
  fun observeAllBookings(): Flow<List<BookingRecordEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertBooking(booking: BookingRecordEntity): Long

  @Query("UPDATE booking_records SET status = :status WHERE id = :bookingId")
  suspend fun updateStatus(bookingId: Long, status: String)

  @Query("DELETE FROM booking_records WHERE id = :bookingId")
  suspend fun deleteById(bookingId: Long)
}

@Dao
interface ManagedOfferDao {
  @Query("SELECT * FROM managed_offers ORDER BY sortOrder ASC")
  fun observeOffers(): Flow<List<ManagedOfferEntity>>

  @Query("SELECT COUNT(*) FROM managed_offers")
  suspend fun countOffers(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(offers: List<ManagedOfferEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertOffer(offer: ManagedOfferEntity)

  @Query("DELETE FROM managed_offers WHERE id = :offerId")
  suspend fun deleteOffer(offerId: String)
}
