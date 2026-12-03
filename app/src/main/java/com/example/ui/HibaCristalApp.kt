package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.model.RequestType
import com.example.ui.screens.AboutExpertScreen
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.ContactScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.viewmodel.HibaViewModel
import kotlinx.coroutines.launch

sealed class HibaDestination(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
) {
  data object Home :
    HibaDestination(
      route = "home",
      label = "الرئيسية",
      selectedIcon = Icons.Filled.Home,
      unselectedIcon = Icons.Outlined.Home,
    )

  data object About :
    HibaDestination(
      route = "about",
      label = "عن المحترفة",
      selectedIcon = Icons.Filled.Person,
      unselectedIcon = Icons.Outlined.Person,
    )

  data object Contact :
    HibaDestination(
      route = "contact",
      label = "تواصلي معنا",
      selectedIcon = Icons.Filled.Phone,
      unselectedIcon = Icons.Outlined.Phone,
    )

  data object Account :
    HibaDestination(
      route = "account",
      label = "حسابي",
      selectedIcon = Icons.Filled.AccountCircle,
      unselectedIcon = Icons.Outlined.AccountCircle,
    )
}

private val TopDestinations =
  listOf(
    HibaDestination.Home,
    HibaDestination.About,
    HibaDestination.Contact,
    HibaDestination.Account,
  )

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HibaCristalApp() {
  val context = LocalContext.current
  val viewModel: HibaViewModel = viewModel(factory = HibaViewModel.factory(context))
  val navController = rememberNavController()
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentDestination = navBackStackEntry?.destination
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  val showSnackbar: (String) -> Unit = { msg ->
    scope.launch { snackbarHostState.showSnackbar(msg) }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavRail = maxWidth >= 600.dp

    Scaffold(
      modifier = Modifier.fillMaxSize(),
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      topBar = {
        CenterAlignedTopAppBar(
          title = {
            Text(
              text = "Hiba cristal",
              fontFamily = PlayfairDisplayFontFamily,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
            )
          },
          actions = {
            val activeUser = uiState.currentUser
            val accountButtonText =
              when {
                activeUser == null -> "دخول"
                uiState.isAdmin -> "الأدمن"
                else -> activeUser.fullName.substringBefore(" ")
              }
            TextButton(
              onClick = { navigateToTopDestination(navController, HibaDestination.Account.route) },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("topbar_account_button"),
            ) {
              Icon(
                imageVector =
                  if (uiState.isAdmin) Icons.Filled.AdminPanelSettings
                  else Icons.Filled.AccountCircle,
                contentDescription = "الحساب وتسجيل الدخول",
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = accountButtonText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.labelLarge,
              )
            }
          },
          colors =
            TopAppBarDefaults.centerAlignedTopAppBarColors(
              containerColor = MaterialTheme.colorScheme.background,
              titleContentColor = MaterialTheme.colorScheme.primary,
            ),
        )
      },
      bottomBar = {
        if (!useNavRail) {
          NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
          ) {
            TopDestinations.forEach { destination ->
              val selected =
                currentDestination?.hierarchy?.any { it.route == destination.route } == true
              NavigationBarItem(
                selected = selected,
                onClick = { navigateToTopDestination(navController, destination.route) },
                icon = {
                  Icon(
                    imageVector =
                      if (selected) destination.selectedIcon else destination.unselectedIcon,
                    contentDescription = destination.label,
                  )
                },
                label = { Text(destination.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.testTag("nav_${destination.route}"),
                colors =
                  NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                  ),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (useNavRail) {
          NavigationRail(
            modifier = Modifier.fillMaxHeight(),
            containerColor = MaterialTheme.colorScheme.surface,
          ) {
            TopDestinations.forEach { destination ->
              val selected =
                currentDestination?.hierarchy?.any { it.route == destination.route } == true
              NavigationRailItem(
                selected = selected,
                onClick = { navigateToTopDestination(navController, destination.route) },
                icon = {
                  Icon(
                    imageVector =
                      if (selected) destination.selectedIcon else destination.unselectedIcon,
                    contentDescription = destination.label,
                  )
                },
                label = { Text(destination.label) },
                modifier = Modifier.testTag("nav_${destination.route}"),
                colors =
                  NavigationRailItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                  ),
              )
            }
          }
        }

        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
          NavHost(
            navController = navController,
            startDestination = HibaDestination.Home.route,
          ) {
            composable(HibaDestination.Home.route) {
              HomeScreen(
                offers = uiState.offers,
                onNavigateToAbout = {
                  navigateToTopDestination(navController, HibaDestination.About.route)
                },
                onNavigateToContact = {
                  navigateToTopDestination(navController, HibaDestination.Contact.route)
                },
                onBookCourse = { course ->
                  val subject =
                    course?.let { "${it.title} — ${it.duration} (${it.priceText})" } ?: ""
                  viewModel.prepareBooking(RequestType.COURSE_BOOKING, subject)
                  navigateToTopDestination(navController, HibaDestination.Contact.route)
                },
                onBookOffer = { offer ->
                  viewModel.prepareBooking(RequestType.COURSE_BOOKING, offer.targetSubject)
                  navigateToTopDestination(navController, HibaDestination.Contact.route)
                },
                onShowMessage = showSnackbar,
              )
            }

            composable(HibaDestination.About.route) {
              AboutExpertScreen(
                uiState = uiState,
                onSelectCategory = viewModel::selectPortfolioCategory,
                onOpenPortfolioItem = viewModel::openPortfolioDetail,
                onDismissPortfolioItem = viewModel::closePortfolioDetail,
                onBookCourse = { course ->
                  val subject =
                    course?.let { "${it.title} — ${it.duration} (${it.priceText})" } ?: ""
                  viewModel.prepareBooking(RequestType.COURSE_BOOKING, subject)
                  navigateToTopDestination(navController, HibaDestination.Contact.route)
                },
                onInquireService = { serviceTitle ->
                  viewModel.prepareBooking(RequestType.SERVICE_INQUIRY, serviceTitle)
                  navigateToTopDestination(navController, HibaDestination.Contact.route)
                },
                onNavigateToContact = {
                  navigateToTopDestination(navController, HibaDestination.Contact.route)
                },
                onShowMessage = showSnackbar,
              )
            }

            composable(HibaDestination.Contact.route) {
              ContactScreen(
                uiState = uiState,
                onSelectRequestType = viewModel::updateRequestType,
                onClientNameChange = viewModel::updateClientName,
                onClientPhoneChange = viewModel::updateClientPhone,
                onSelectedSubjectChange = viewModel::updateSelectedSubject,
                onMessageChange = viewModel::updateMessage,
                onSubmitForm = viewModel::submitBookingForm,
                onShowMessage = showSnackbar,
              )
            }

            composable(HibaDestination.Account.route) {
              AccountScreen(
                uiState = uiState,
                onSelectAuthTab = viewModel::selectAuthTab,
                onAuthFullNameChange = viewModel::updateAuthFullName,
                onAuthPhoneChange = viewModel::updateAuthPhone,
                onAuthEmailChange = viewModel::updateAuthEmail,
                onAuthPasswordChange = viewModel::updateAuthPassword,
                onAuthConfirmPasswordChange = viewModel::updateAuthConfirmPassword,
                onSubmitRegister = viewModel::submitRegister,
                onSubmitLogin = viewModel::submitLogin,
                onLogout = viewModel::logout,
                onNavigateToBooking = {
                  viewModel.prepareBooking(RequestType.COURSE_BOOKING)
                  navigateToTopDestination(navController, HibaDestination.Contact.route)
                },
                onUpdateBookingStatus = viewModel::updateBookingStatus,
                onDeleteBooking = viewModel::deleteBooking,
                onOfferBadgeChange = viewModel::updateAdminNewOfferBadge,
                onOfferTitleChange = viewModel::updateAdminNewOfferTitle,
                onAddOffer = viewModel::addCustomOffer,
                onDeleteOffer = viewModel::deleteOffer,
                onAdminNewPasswordChange = viewModel::updateAdminNewPassword,
                onSaveAdminPassword = viewModel::saveAdminPassword,
                onShowMessage = showSnackbar,
              )
            }
          }
        }
      }
    }
  }
}

private fun navigateToTopDestination(navController: NavHostController, route: String) {
  navController.navigate(route) {
    popUpTo(navController.graph.findStartDestination().id) {
      saveState = true
    }
    launchSingleTop = true
    restoreState = true
  }
}
