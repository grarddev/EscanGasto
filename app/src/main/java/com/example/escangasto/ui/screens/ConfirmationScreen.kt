package com.example.escangasto.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.escangasto.ui.theme.*
import com.example.escangasto.ui.viewmodel.ExpenseViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Categorías base cuando aún no hay datos sembrados en la base. */
private val DEFAULT_CATEGORIES = listOf("Comida", "Transporte", "Ocio", "Otros", "Salud", "Viajes")

/** Filtra la entrada del monto: solo dígitos y un punto decimal de manera interactiva. */
private fun sanitizeAmount(input: String): String {
    if (input.isEmpty()) return ""
    // Permite dígitos y opcionalmente un punto decimal seguido de hasta dos dígitos.
    if (input.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
        return input
    }
    // Si no coincide, limpiar caracteres extraños pero mantener el estado previo si ya era válido
    val cleaned = input.filter { it.isDigit() || it == '.' }
    if (cleaned.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
        return cleaned
    }
    return ""
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfirmationScreen(
    viewModel: ExpenseViewModel,
    onBackClick: () -> Unit = {},
    onSaveClick: () -> Unit = {}
) {
    val editing = viewModel.editingExpense
    val pendingOcr = viewModel.pendingOcrResult

    // Fecha y hora por defecto: momento actual
    val now = remember {
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale("es", "MX"))
        sdf.format(Date())
    }
    val nowTime = remember {
        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
        sdf.format(Date())
    }

    var comercio by remember(editing, pendingOcr) { mutableStateOf(editing?.merchant ?: pendingOcr?.merchant ?: "") }
    var fecha by remember(editing, pendingOcr) { mutableStateOf(editing?.date ?: pendingOcr?.date ?: now) }
    var hora by remember(editing, pendingOcr) { mutableStateOf(editing?.time ?: nowTime) }
    var monto by remember(editing, pendingOcr) {
        mutableStateOf(
            editing?.amount?.let { String.format(Locale.US, "%.2f", it) }
                ?: pendingOcr?.amount?.let { String.format(Locale.US, "%.2f", it) }
                ?: ""
        )
    }
    var selectedCategory by remember(editing, pendingOcr) {
        mutableStateOf(
            when {
                editing != null -> editing.category
                pendingOcr?.merchant != null -> {
                    val mLower = pendingOcr.merchant.lowercase()
                    when {
                        mLower.contains("uber") || mLower.contains("taxi") || mLower.contains("gasolinera") -> "Transporte"
                        mLower.contains("cine") || mLower.contains("netflix") || mLower.contains("spotify") -> "Ocio"
                        mLower.contains("farmacia") || mLower.contains("doctor") || mLower.contains("hospital") -> "Salud"
                        else -> "Comida"
                    }
                }
                else -> "Comida"
            }
        )
    }

    val dbCategories by viewModel.categories.collectAsState()
    val categories = remember(dbCategories) {
        val fromDb = dbCategories.map { it.name }
        (fromDb + DEFAULT_CATEGORIES).distinct()
    }

    var showNewCategoryDialog by remember { mutableStateOf(false) }
    var newCategoryName by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .statusBarsPadding()
    ) {
        // Encabezado
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Volver",
                    tint = OnBackground
                )
            }
            Text(
                text = if (editing != null) "Editar Gasto" else "Confirmar Gasto",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = OnBackground
            )
            if (editing != null) {
                IconButton(onClick = {
                    viewModel.deleteExpense(editing)
                    viewModel.editingExpense = null
                    onBackClick()
                }) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Eliminar gasto",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            } else {
                Box(modifier = Modifier.size(40.dp))
            }
        }

        // Formulario Scrolleable
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Sección Imagen del Ticket
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(SurfaceContainerHigh)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "VISTA PREVIA DEL TICKET",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = OnSurfaceVariant
                    )
                    Text(
                        text = if (comercio.isNotBlank() && monto.isNotBlank() && monto.toDoubleOrNull() != null)
                            "$comercio - Total: $${String.format(Locale.US, "%.2f", monto.toDouble())}"
                        else
                            "Llena los campos para ver la vista previa",
                        fontSize = 14.sp,
                        color = OnSurfaceVariant
                    )
                }
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp)
                        .background(Color.Black.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                        .clickable { }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.ZoomIn,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Ver Completo",
                        fontSize = 10.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Datos del Formulario
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Comercio
                    Column {
                        Text(
                            text = "COMERCIO",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Outline
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = comercio,
                            onValueChange = { comercio = it },
                            placeholder = { Text("Nombre del comercio") },
                            leadingIcon = { Icon(Icons.Default.Storefront, null, tint = Outline) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = SurfaceContainerLow,
                                unfocusedContainerColor = SurfaceContainerLow,
                                focusedBorderColor = Primary,
                                unfocusedBorderColor = Color.Transparent
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }

                    // Fecha y Hora
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "FECHA",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Outline
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = fecha,
                                onValueChange = { fecha = it },
                                singleLine = true,
                                leadingIcon = { Icon(Icons.Default.CalendarToday, null, tint = Outline) },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = SurfaceContainerLow,
                                    unfocusedContainerColor = SurfaceContainerLow,
                                    focusedBorderColor = Primary,
                                    unfocusedBorderColor = Color.Transparent
                                ),
                                shape = RoundedCornerShape(8.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "HORA",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Outline
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = hora,
                                onValueChange = { hora = it },
                                singleLine = true,
                                leadingIcon = { Icon(Icons.Default.Schedule, null, tint = Outline) },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = SurfaceContainerLow,
                                    unfocusedContainerColor = SurfaceContainerLow,
                                    focusedBorderColor = Primary,
                                    unfocusedBorderColor = Color.Transparent
                                ),
                                shape = RoundedCornerShape(8.dp)
                            )
                        }
                    }

                    HorizontalDivider(
                        color = SurfaceVariant,
                        thickness = 1.dp,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )

                    Column {
                        Text(
                            text = "MONTO TOTAL",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Outline
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "$",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = OnSurface
                            )
                            BasicTextField(
                                value = monto,
                                onValueChange = { monto = sanitizeAmount(it) },
                                textStyle = LocalTextStyle.current.copy(
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = OnSurface,
                                    textAlign = TextAlign.End
                                ),
                                decorationBox = { inner ->
                                    if (monto.isEmpty()) {
                                        Text(
                                            text = "0.00",
                                            fontSize = 28.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Outline,
                                            modifier = Modifier.fillMaxWidth(),
                                            textAlign = TextAlign.End
                                        )
                                    }
                                    inner()
                                },
                                modifier = Modifier.fillMaxWidth(),
                                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal
                                )
                            )
                        }
                    }
                }
            }

            // Selector de Categoría
            Column {
                Text(
                    text = "Categoría",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = OnBackground,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 8.dp)
                ) {
                    items(categories) { category ->
                        val isActive = category == selectedCategory
                        val bgColor = if (isActive) Primary else Color(0xFFEEE0C9)
                        val textColor = if (isActive) OnPrimary else Color(0xFF2D3436)

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(bgColor)
                                .clickable { selectedCategory = category }
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = category,
                                color = textColor,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Chip para crear una nueva categoría personalizada
                    item {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(SurfaceContainerHigh)
                                .clickable { showNewCategoryDialog = true }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    tint = Primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "+ Nueva",
                                    color = Primary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Botón Guardar — persiste en Room
            Button(
                onClick = {
                    val montoDouble = monto.toDoubleOrNull() ?: 0.0
                    if (comercio.isNotBlank() && montoDouble > 0) {
                        viewModel.saveExpense(
                            merchant = comercio.trim(),
                            amount = montoDouble,
                            category = selectedCategory,
                            date = fecha.trim(),
                            time = hora.trim(),
                            id = editing?.id
                        )
                        viewModel.pendingOcrResult = null
                        viewModel.editingExpense = null
                        onSaveClick()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Primary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(
                    text = if (editing != null) "Guardar Cambios" else "Guardar Gasto",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Botón Cancelar
            OutlinedButton(
                onClick = {
                    viewModel.pendingOcrResult = null
                    viewModel.editingExpense = null
                    onBackClick()
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .padding(bottom = 24.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Primary),
                border = ButtonDefaults.outlinedButtonBorder.copy(brush = androidx.compose.ui.graphics.SolidColor(Primary))
            ) {
                Text(text = "Cancelar", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(48.dp))
        }
    }

    // Diálogo para crear una nueva categoría personalizada
    if (showNewCategoryDialog) {
        AlertDialog(
            onDismissRequest = {
                showNewCategoryDialog = false
                newCategoryName = ""
            },
            containerColor = SurfaceContainerLowest,
            title = {
                Text("Nueva categoría", fontWeight = FontWeight.Bold, color = OnBackground)
            },
            text = {
                OutlinedTextField(
                    value = newCategoryName,
                    onValueChange = { newCategoryName = it },
                    placeholder = { Text("Nombre de la categoría") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val name = newCategoryName.trim()
                        if (name.isNotEmpty()) {
                            viewModel.addCategory(name)
                            selectedCategory = name
                        }
                        newCategoryName = ""
                        showNewCategoryDialog = false
                    }
                ) {
                    Text("Agregar", color = Primary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    newCategoryName = ""
                    showNewCategoryDialog = false
                }) {
                    Text("Cancelar", color = Outline)
                }
            }
        )
    }
}