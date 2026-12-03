package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
  tableName = "user_accounts",
  indices = [Index(value = ["phone"], unique = true)],
)
data class UserAccountEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val fullName: String,
  val phone: String,
  val email: String,
  val passwordSalt: String,
  val passwordHash: String,
  val role: String,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "booking_records")
data class BookingRecordEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val clientName: String,
  val clientPhone: String,
  val requestType: String,
  val subject: String,
  val message: String,
  val status: String,
  val userId: Long?,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "managed_offers")
data class ManagedOfferEntity(
  @PrimaryKey val id: String,
  val badge: String,
  val title: String,
  val targetSubject: String,
  val sortOrder: Int,
)
