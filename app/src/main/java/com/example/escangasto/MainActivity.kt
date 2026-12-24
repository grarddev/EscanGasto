package com.example.escangasto

import android.os.Bundle
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.escangasto.data.model.ExpenseEntity
import com.example.escangasto.ui.screens.ConfirmationScreen
import com.example.escangasto.ui.screens.HistoryScreen
import com.example.escangasto.ui.screens.HomeScreen
import com.example.escangasto.ui.screens.IncomeScreen
import com.example.escangasto.ui.screens.OnboardingScreen
import com.example.escangasto.ui.screens.ProfileScreen
import com.example.escangasto.ui.screens.ScanScreen
import com.example.escangasto.ui.screens.StatsScreen
import com.example.escangasto.ui.theme.EscanGastoTheme
import com.example.escangasto.ui.viewmodel.ExpenseViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val preferences = remember { context.getSharedPreferences("settings", MODE_PRIVATE) }
            var darkMode by rememberSaveable { mutableStateOf(preferences.getBoolean("dark_mode", false)) }
            EscanGastoTheme(darkTheme = darkMode) {
                EscanGastoApp(darkMode, { enabled -> darkMode = enabled; preferences.edit().putBoolean("dark_mode", enabled).apply() },
                    preferences.getString("display_name", "") ?: "", preferences.getBoolean("onboarding_complete", false)) { name ->
                    preferences.edit().putString("display_name", name.trim()).putBoolean("onboarding_complete", true).apply()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EscanGastoApp(darkMode: Boolean, onDarkModeChange: (Boolean) -> Unit, displayName: String, onboardingComplete: Boolean, onOnboardingComplete: (String) -> Unit) {
    val app = LocalContext.current.applicationContext as EscanGastoApplication
    val preferences = LocalContext.current.getSharedPreferences("settings", Context.MODE_PRIVATE)
    val viewModel: ExpenseViewModel = viewModel(factory = ExpenseViewModel.factory(app.repository))
    var finishedOnboarding by rememberSaveable { mutableStateOf(onboardingComplete) }
    var name by rememberSaveable { mutableStateOf(displayName) }
    var destination by rememberSaveable { mutableStateOf(AppDestination.HOME) }
    var showConfirmation by rememberSaveable { mutableStateOf(false) }
    var showScanner by rememberSaveable { mutableStateOf(false) }
    var showProfile by rememberSaveable { mutableStateOf(false) }
    var showCaptureSheet by rememberSaveable { mutableStateOf(false) }

    fun createExpense() { viewModel.pendingOcrResult = null; viewModel.editingExpense = null; showConfirmation = true }
    fun editExpense(expense: ExpenseEntity) { viewModel.startEditing(expense); showConfirmation = true }

    if (!finishedOnboarding) {
        OnboardingScreen { newName, paymentConcept, amount, date ->
            viewModel.saveIncome(paymentConcept, amount, date, "09:00", true)
            name = newName; onOnboardingComplete(newName); finishedOnboarding = true
        }
        return
    }

    when {
        showConfirmation -> ConfirmationScreen(viewModel, { showConfirmation = false }, { showConfirmation = false; destination = AppDestination.HOME })
        showScanner -> ScanScreen(viewModel, { showScanner = false }, { viewModel.editingExpense = null; showScanner = false; showConfirmation = true })
        showProfile -> ProfileScreen(name, darkMode, onDarkModeChange, { updated ->
            name = updated
            preferences.edit().putString("display_name", updated).apply()
        }, { showProfile = false })
        else -> {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                bottomBar = { EscanGastoNavigation(destination) { destination = it } },
                floatingActionButton = {
                    FloatingActionButton(onClick = { showCaptureSheet = true }, shape = RoundedCornerShape(20.dp),
                        containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary) {
                        Icon(Icons.Default.Add, "Registrar gasto")
                    }
                }
            ) { padding ->
                AnimatedContent(destination, modifier = Modifier.padding(padding), transitionSpec = {
                    fadeIn(tween(220, easing = FastOutSlowInEasing)) togetherWith fadeOut(tween(120))
                }, label = "destination") { target ->
                    when (target) {
                        AppDestination.HOME -> HomeScreen(viewModel, name, { showProfile = true }, { destination = AppDestination.HISTORY }, ::editExpense)
                        AppDestination.HISTORY -> HistoryScreen(viewModel, ::editExpense)
                        AppDestination.INCOME -> IncomeScreen(viewModel)
                        AppDestination.STATS -> StatsScreen(viewModel) { destination = AppDestination.HOME }
                    }
                }
            }
            if (showCaptureSheet) {
                ModalBottomSheet(onDismissRequest = { showCaptureSheet = false }, sheetState = rememberModalBottomSheetState()) {
                    Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Registrar gasto", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Text("Elige la forma más rápida para añadirlo.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        TextButton(onClick = { showCaptureSheet = false; showScanner = true }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.CameraAlt, null); Spacer(Modifier.size(8.dp)); Text("Escanear ticket")
                        }
                        TextButton(onClick = { showCaptureSheet = false; createExpense() }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.Add, null); Spacer(Modifier.size(8.dp)); Text("Registrar manualmente")
                        }
                        Spacer(Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun EscanGastoNavigation(selected: AppDestination, onSelect: (AppDestination) -> Unit) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer, tonalElevation = 3.dp, modifier = Modifier.fillMaxWidth()) {
        AppDestination.entries.forEach { item ->
            NavigationBarItem(selected = item == selected, onClick = { onSelect(item) }, icon = { Icon(item.icon, item.label) },
                label = { Text(item.label) }, colors = NavigationBarItemDefaults.colors(indicatorColor = MaterialTheme.colorScheme.primaryContainer))
        }
    }
}

enum class AppDestination(val label: String, val icon: ImageVector) {
    HOME("Inicio", Icons.Default.Home), HISTORY("Movimientos", Icons.Default.History),
    INCOME("Ingresos", Icons.Default.AccountBalanceWallet), STATS("Análisis", Icons.Default.QueryStats)
}
