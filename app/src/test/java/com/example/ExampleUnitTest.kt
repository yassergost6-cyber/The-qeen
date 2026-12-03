package com.example

import com.example.data.HibaRepository
import com.example.data.InMemoryHibaDataStore
import com.example.model.AuthResult
import com.example.model.BookingStatus
import com.example.model.PortfolioCategory
import com.example.model.RequestType
import com.example.model.UserRole
import com.example.security.PasswordHasher
import com.example.viewmodel.HibaViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun expertProfileAndCoursesMatchSpecification() {
    val profile = HibaRepository.expertProfile
    assertEquals("Hiba cristal", profile.brandName)
    assertEquals("الآنسة زيان صفاء سهام", profile.fullName)
    assertEquals("0553010990", profile.phone)
    assertEquals("zianesafaa6", profile.email)
    assertEquals(6, HibaRepository.courses.size)

    val beautyCourse = HibaRepository.courses.first { it.id == "beauty_pack" }
    assertEquals("17000 دج", beautyCourse.priceText)
    assertEquals("21000 دج", beautyCourse.originalPriceText)
  }

  @Test
  fun portfolioFilteringUpdatesFilteredItems() {
    val viewModel = HibaViewModel()
    assertEquals(HibaRepository.portfolioItems.size, viewModel.uiState.value.filteredPortfolio.size)

    viewModel.selectPortfolioCategory(PortfolioCategory.NAILS_HENNA)
    val filtered = viewModel.uiState.value.filteredPortfolio
    assertTrue(filtered.isNotEmpty())
    assertTrue(filtered.all { it.category == PortfolioCategory.NAILS_HENNA })
  }

  @Test
  fun bookingFormValidatesAndConfirmsSubmission() {
    val viewModel = HibaViewModel()
    viewModel.prepareBooking(RequestType.COURSE_BOOKING, "رشم الحنة — 3 أيام (700 ألف)")

    viewModel.submitBookingForm()
    assertNotNull(viewModel.uiState.value.formError)
    assertNull(viewModel.uiState.value.confirmationText)

    viewModel.updateClientName("سارة")
    viewModel.updateClientPhone("0550123456")
    viewModel.submitBookingForm()

    assertNull(viewModel.uiState.value.formError)
    assertNotNull(viewModel.uiState.value.confirmationText)
    assertTrue(viewModel.uiState.value.confirmationText!!.contains("0553010990"))
  }

  @Test
  fun contractedPartnersOffersAndSidiBelAbbesMapDataPresent() {
    val partnerNames = HibaRepository.contractedPartners.map { it.name }
    assertEquals(3, partnerNames.size)
    assertTrue(partnerNames.any { it.contains("Nibal", ignoreCase = true) })
    assertTrue(partnerNames.any { it.contains("حسناوي") })
    assertTrue(partnerNames.any { it.contains("Infinity", ignoreCase = true) })

    assertTrue(HibaRepository.animatedOffers.isNotEmpty())
    assertTrue(HibaRepository.animatedOffers.all { it.targetSubject in HibaRepository.bookingSubjectOptions })

    val cityInfo = HibaRepository.sidiBelAbbesInfo
    assertEquals("سيدي بلعباس", cityInfo.cityName)
    assertTrue(HibaRepository.sidiBelAbbesLandmarks.any { it.isMainStudio })
  }

  @Test
  fun adminSeedDigestMatchesExpectedCredential() {
    val computed =
      PasswordHasher.hashPassword(
        "sihem 1974",
        PasswordHasher.ADMIN_SEED_SALT_HEX,
      )
    assertEquals(PasswordHasher.ADMIN_SEED_HASH_HEX, computed)
  }

  @Test
  fun userRegistrationLoginAndAdminAccessControlWork() = runTest {
    val store = InMemoryHibaDataStore()

    // 1. Register a new member
    val regResult = store.registerUser("مريم بن علي", "0661223344", "meriem@mail.com", "pass123")
    assertTrue(regResult is AuthResult.Success)
    val userSession = (regResult as AuthResult.Success).session
    assertEquals(UserRole.USER, userSession.role)

    // Duplicate phone registration is rejected
    val dupResult = store.registerUser("مريم", "0661223344", "", "pass123")
    assertTrue(dupResult is AuthResult.Error)

    // Non-admin user cannot log into admin-only tab
    store.logout()
    val nonAdminAttempt = store.loginUser("0661223344", "pass123", adminOnly = true)
    assertTrue(nonAdminAttempt is AuthResult.Error)

    // Regular login works with Arabic digits too
    val memberLogin = store.loginUser("٠٦٦١٢٢٣٣٤٤", "pass123", adminOnly = false)
    assertTrue(memberLogin is AuthResult.Success)
    store.logout()

    // 2. Admin login fails with wrong password
    val wrongAdmin = store.loginUser("0553010990", "wrongpass", adminOnly = true)
    assertTrue(wrongAdmin is AuthResult.Error)

    // 3. Admin login succeeds with 0553010990 / sihem 1974
    val adminLogin = store.loginUser("0553010990", "sihem 1974", adminOnly = true)
    assertTrue(adminLogin is AuthResult.Success)
    val adminSession = (adminLogin as AuthResult.Success).session
    assertEquals(UserRole.ADMIN, adminSession.role)
    assertEquals("0553010990", adminSession.phone)

    // 4. Admin can manage bookings and animated offers
    store.saveBooking("سارة", "0550998877", RequestType.COURSE_BOOKING, "دورة التجميل", "", null)
    val booking = store.allBookings.first().first()
    store.updateBookingStatus(booking.id, BookingStatus.CONFIRMED)
    assertEquals(BookingStatus.CONFIRMED, store.allBookings.first().first().status)

    val beforeCount = store.offers.first().size
    store.addCustomOffer("عرض الأسبوع", "تخفيض خاص 20% للتسجيل المبكر", "دورة التجميل — 3 أيام (17000 دج)")
    assertEquals(beforeCount + 1, store.offers.first().size)
  }
}
