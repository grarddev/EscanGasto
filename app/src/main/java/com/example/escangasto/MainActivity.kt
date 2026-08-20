package com.example.escangasto

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material3.*
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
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
    var fabMenuOpen by remember { mutableStateOf(false) }

    fun openConfirmationForCreate() {
        viewModel.pendingOcrResult = null
        viewModel.editingExpense = null
        showConfirmationScreen = true
    }

    fun openConfirmationForEdit(expense: com.example.escangasto.data.model.ExpenseEntity) {
        viewModel.startEditing(expense)
        showConfirmationScreen = true
    }

    if (showConfirmationScreen) {
        ConfirmationScreen(
            viewModel = viewModel,
            onBackClick = {
                viewModel.pendingOcrResult = null
                viewModel.editingExpense = null
                showConfirmationScreen = false
            },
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
                        onClick = {
                            fabMenuOpen = false
                            currentDestination = destination
                        }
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
                        Column(
                            modifier = Modifier
                                .padding(end = 20.dp, bottom = 16.dp),
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (fabMenuOpen) {
                                // Agregar gasto manualmente
                                SmallFloatingActionButton(
                                    onClick = {
                                        fabMenuOpen = false
                                        openConfirmationForCreate()
                                    },
                                    containerColor = Primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                    shape = CircleShape
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Agregar Manual"
                                    )
                                }
                                Text(
                                    text = "Manual",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier
                                        .background(
                                            MaterialTheme.colorScheme.surfaceContainerHigh,
                                            CircleShape
                                        )
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                                // Escanear ticket
                                SmallFloatingActionButton(
                                    onClick = {
                                        fabMenuOpen = false
                                        viewModel.pendingOcrResult = null
                                        viewModel.editingExpense = null
                                        currentDestination = AppDestinations.QR
                                    },
                                    containerColor = Primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                    shape = CircleShape
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.QrCode,
                                        contentDescription = "Escanear Ticket"
                                    )
                                }
                                Text(
                                    text = "Escanear",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier
                                        .background(
                                            MaterialTheme.colorScheme.surfaceContainerHigh,
                                            CircleShape
                                        )
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            FloatingActionButton(
                                onClick = { fabMenuOpen = !fabMenuOpen },
                                shape = CircleShape,
                                containerColor = Primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ) {
                                Icon(
                                    imageVector = if (fabMenuOpen) Icons.Default.Close else Icons.Default.Add,
                                    contentDescription = if (fabMenuOpen) "Cerrar menú" else "Agregar gasto"
                                )
                            }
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
                            onTicketClick = { expense -> openConfirmationForEdit(expense) }
                        )
                        AppDestinations.HISTORY -> HistoryScreen(
                            viewModel = viewModel,
                            onExpenseClick = { expense -> openConfirmationForEdit(expense) }
                        )
                        AppDestinations.INCOME -> IncomeScreen(viewModel = viewModel)
                        AppDestinations.QR -> ScanScreen(
                            viewModel = viewModel,
                            onBackClick = { currentDestination = AppDestinations.HOME },
                            onCaptureSuccess = {
                                viewModel.editingExpense = null
                                showConfirmationScreen = true
                            }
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
    INCOME("Ingresos", Icons.Default.AccountBalanceWallet),
    STATS("Gráficas", Icons.Default.QueryStats),
    PROFILE("Perfil", Icons.Default.AccountBox),
    QR("Escanear", Icons.Default.QrCode),
}