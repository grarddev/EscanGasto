package com.example.escangasto

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material3.*
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.escangasto.ui.screens.*
import com.example.escangasto.ui.theme.EscanGastoTheme
import com.example.escangasto.ui.theme.Primary
import com.example.escangasto.ui.viewmodel.ExpenseViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EscanGastoTheme {
                EscanGastoApp()
            }
        }
    }
}

@Composable
fun EscanGastoApp() {
    val app = androidx.compose.ui.platform.LocalContext.current.applicationContext as EscanGastoApplication

    // ViewModel único compartido entre todas las pantallas
    val viewModel: ExpenseViewModel = viewModel(
        factory = ExpenseViewModel.factory(app.repository)
    )

    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.HOME) }
    var showConfirmationScreen by rememberSaveable { mutableStateOf(false) }

    if (showConfirmationScreen) {
        ConfirmationScreen(
            viewModel = viewModel,
            onBackClick = { showConfirmationScreen = false },
            onSaveClick = {
                showConfirmationScreen = false
                currentDestination = AppDestinations.HOME
            }
        )
    } else {
        NavigationSuiteScaffold(
            navigationSuiteItems = {
                AppDestinations.entries.forEach { destination ->
                    item(
                        icon = {
                            Icon(
                                destination.icon,
                                contentDescription = destination.label
                            )
                        },
                        label = { Text(destination.label, fontSize = 10.sp, maxLines = 1) },
                        selected = destination == currentDestination,
                        onClick = { currentDestination = destination }
                    )
                }
            },
            containerColor = com.example.escangasto.ui.theme.Background
        ) {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = com.example.escangasto.ui.theme.Background,
                floatingActionButton = {
                    if (currentDestination == AppDestinations.HOME) {
                        FloatingActionButton(
                            onClick = { currentDestination = AppDestinations.QR },
                            shape = CircleShape,
                            containerColor = Primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(bottom = 16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Escanear Ticket"
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (currentDestination) {
                        AppDestinations.HOME -> HomeScreen(
                            viewModel = viewModel,
                            onNavigateToAllTickets = { currentDestination = AppDestinations.HISTORY },
                            onTicketClick = { showConfirmationScreen = true }
                        )
                        AppDestinations.HISTORY -> HistoryScreen(
                            viewModel = viewModel,
                            onExpenseClick = { showConfirmationScreen = true }
                        )
                        AppDestinations.QR -> ScanScreen(
                            viewModel = viewModel,
                            onBackClick = { currentDestination = AppDestinations.HOME },
                            onCaptureSuccess = { showConfirmationScreen = true }
                        )
                        AppDestinations.STATS -> StatsScreen(
                            viewModel = viewModel,
                            onBackClick = { currentDestination = AppDestinations.HOME }
                        )
                        AppDestinations.PROFILE -> ProfileScreen()
                    }
                }
            }
        }
    }
}

/** Destinos principales de navegación de la barra inferior. */
enum class AppDestinations(
    val label: String,
    val icon: ImageVector,
) {
    HOME("Home", Icons.Default.Home),
    HISTORY("Historial", Icons.Default.History),
    QR("Escanear", Icons.Default.QrCode),
    STATS("Estadísticas", Icons.Default.QueryStats),
    PROFILE("Perfil", Icons.Default.AccountBox),
}