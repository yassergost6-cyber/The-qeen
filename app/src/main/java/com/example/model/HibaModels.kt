package com.example.model

import androidx.annotation.DrawableRes

enum class PortfolioCategory(val label: String) {
  ALL("الكل"),
  MAKEUP_LASHES("التجميل والرموش والحواجب"),
  NAILS_HENNA("الأظافر والحنة"),
  TRAINING("ورشات التكوين"),
}

enum class RequestType(val label: String) {
  COURSE_BOOKING("حجز دورة"),
  SERVICE_INQUIRY("الاستفسار عن خدمة"),
}

data class CourseItem(
  val id: String,
  val title: String,
  val duration: String,
  val priceText: String,
  val originalPriceText: String? = null,
  val priceNote: String,
  val description: String,
  val badgeLabel: String? = null,
  val isFeaturedOffer: Boolean = false,
)

data class ServiceItem(
  val id: String,
  val title: String,
  val description: String,
  val tag: String,
)

data class PortfolioItem(
  val id: String,
  val title: String,
  val categoryLabel: String,
  val category: PortfolioCategory,
  val description: String,
  @DrawableRes val imageRes: Int,
)

data class TraineeReview(
  val id: String,
  val quote: String,
  val author: String,
  val rating: Int = 5,
)

data class ExpertProfile(
  val brandName: String,
  val tagline: String,
  val fullName: String,
  val shortName: String,
  val specialty: String,
  val phone: String,
  val email: String,
  val quote: String,
  val experiences: List<String>,
  val specializations: List<String>,
)

data class PartnerCompany(
  val id: String,
  val name: String,
  val subtitle: String,
  val sectorTag: String,
)

data class OfferTickerItem(
  val id: String,
  val badge: String,
  val title: String,
  val targetSubject: String,
)

data class CityLandmark(
  val id: String,
  val name: String,
  val subtitle: String,
  val relX: Float,
  val relY: Float,
  val isMainStudio: Boolean = false,
)

data class CityLocationInfo(
  val cityName: String,
  val countryName: String,
  val districtName: String,
  val coordinatesText: String,
  val latitude: Double,
  val longitude: Double,
)

enum class UserRole(val label: String) {
  USER("عضوة / متدربة"),
  ADMIN("أدمن المنصة"),
}

enum class AuthTabMode(val label: String) {
  LOGIN("تسجيل الدخول"),
  REGISTER("تسجيل حساب"),
  ADMIN("دخول الأدمن"),
}

enum class BookingStatus(val label: String) {
  PENDING("قيد المراجعة"),
  CONFIRMED("مؤكد"),
  COMPLETED("مكتمل"),
}

data class UserSession(
  val id: Long,
  val fullName: String,
  val phone: String,
  val email: String,
  val role: UserRole,
)

data class BookingRecord(
  val id: Long,
  val clientName: String,
  val clientPhone: String,
  val requestType: RequestType,
  val subject: String,
  val message: String,
  val status: BookingStatus,
  val userId: Long?,
  val createdAt: Long,
)

sealed class AuthResult {
  data class Success(val session: UserSession) : AuthResult()
  data class Error(val message: String) : AuthResult()
}


