package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Publish
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.auth.AuthScreen
import com.example.ui.dashboard.DashboardScreen
import com.example.ui.import.BulkImportScreen
import com.example.ui.import.ImportHistoryScreen
import com.example.ui.product.ProductListScreen
import com.example.ui.settings.SettingsScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.ImportViewModel
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.ProductViewModel
import com.example.viewmodel.Screen
import com.example.viewmodel.SettingsViewModel
import kotlinx.coroutines.flow.collectLatest

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        val mainViewModel: MainViewModel = viewModel()
        val productViewModel: ProductViewModel = viewModel()
        val importViewModel: ImportViewModel = viewModel()
        val settingsViewModel: SettingsViewModel = viewModel()

        val isLoggedIn by mainViewModel.isLoggedIn.collectAsState()
        val activeScreen by mainViewModel.activeScreen.collectAsState()
        
        val context = LocalContext.current

        // Handle global toast notifications reactively
        LaunchedEffect(Unit) {
          mainViewModel.toastFlow.collectLatest { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
          }
        }

        Scaffold(
          modifier = Modifier.fillMaxSize(),
          bottomBar = {
            if (isLoggedIn) {
              SleekBottomBar(
                activeScreen = activeScreen,
                onNavigate = { screen -> mainViewModel.navigateTo(screen) }
              )
            }
          }
        ) { innerPadding ->
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(MaterialTheme.colorScheme.background)
              .padding(bottom = if (isLoggedIn) innerPadding.calculateBottomPadding() else 0.dp)
          ) {
            Crossfade(targetState = activeScreen, label = "ScreenTransition") { screen ->
              when (screen) {
                is Screen.Login -> AuthScreen(viewModel = mainViewModel)
                is Screen.Dashboard -> DashboardScreen(
                  mainViewModel = mainViewModel,
                  productViewModel = productViewModel
                )
                is Screen.ProductList -> ProductListScreen(
                  mainViewModel = mainViewModel,
                  productViewModel = productViewModel
                )
                is Screen.BulkImport -> BulkImportScreen(
                  mainViewModel = mainViewModel,
                  importViewModel = importViewModel
                )
                is Screen.ImportHistory -> ImportHistoryScreen(
                  settingsViewModel = settingsViewModel
                )
                is Screen.Settings -> SettingsScreen(
                  mainViewModel = mainViewModel,
                  settingsViewModel = settingsViewModel
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun SleekBottomBar(
  activeScreen: Screen,
  onNavigate: (Screen) -> Unit
) {
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .shadow(16.dp, RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
      .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
      .windowInsetsPadding(WindowInsets.navigationBars)
      .padding(horizontal = 24.dp, vertical = 14.dp)
      .testTag("app_bottom_navigation_bar")
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      // 1. Dashboard Tab
      BottomTabItem(
        isSelected = activeScreen is Screen.Dashboard,
        iconSelected = Icons.Filled.Home,
        iconUnselected = Icons.Outlined.Home,
        contentDescription = "Dashboard",
        onClick = { onNavigate(Screen.Dashboard) },
        testTag = "nav_dashboard_tab"
      )

      // 2. Product List Tab
      BottomTabItem(
        isSelected = activeScreen is Screen.ProductList,
        iconSelected = Icons.Filled.Inventory2,
        iconUnselected = Icons.Outlined.Inventory2,
        contentDescription = "Products",
        onClick = { onNavigate(Screen.ProductList) },
        testTag = "nav_products_tab"
      )

      // 3. Bulk Import Tab
      BottomTabItem(
        isSelected = activeScreen is Screen.BulkImport,
        iconSelected = Icons.Filled.Publish,
        iconUnselected = Icons.Outlined.Publish,
        contentDescription = "Bulk Import",
        onClick = { onNavigate(Screen.BulkImport) },
        testTag = "nav_bulk_import_tab"
      )

      // 4. Import History Tab
      BottomTabItem(
        isSelected = activeScreen is Screen.ImportHistory,
        iconSelected = Icons.Filled.History,
        iconUnselected = Icons.Outlined.History,
        contentDescription = "History",
        onClick = { onNavigate(Screen.ImportHistory) },
        testTag = "nav_history_tab"
      )

      // 5. Settings Tab
      BottomTabItem(
        isSelected = activeScreen is Screen.Settings,
        iconSelected = Icons.Filled.Settings,
        iconUnselected = Icons.Outlined.Settings,
        contentDescription = "Settings",
        onClick = { onNavigate(Screen.Settings) },
        testTag = "nav_settings_tab"
      )
    }
  }
}

@Composable
fun BottomTabItem(
  isSelected: Boolean,
  iconSelected: androidx.compose.ui.graphics.vector.ImageVector,
  iconUnselected: androidx.compose.ui.graphics.vector.ImageVector,
  contentDescription: String,
  onClick: () -> Unit,
  testTag: String
) {
  Box(
    modifier = Modifier
      .clip(CircleShape)
      .clickable { onClick() }
      .padding(4.dp)
      .testTag(testTag),
    contentAlignment = Alignment.Center
  ) {
    if (isSelected) {
      // Active Pill Style
      Box(
        modifier = Modifier
          .background(Color.Black, RoundedCornerShape(16.dp))
          .padding(horizontal = 14.dp, vertical = 10.dp)
      ) {
        Icon(
          imageVector = iconSelected,
          contentDescription = contentDescription,
          tint = Color.White,
          modifier = Modifier.size(20.dp)
        )
      }
    } else {
      // Inactive outline Icon
      Box(
        modifier = Modifier.padding(10.dp)
      ) {
        Icon(
          imageVector = iconUnselected,
          contentDescription = contentDescription,
          tint = Color.Gray,
          modifier = Modifier.size(22.dp)
        )
      }
    }
  }
}
