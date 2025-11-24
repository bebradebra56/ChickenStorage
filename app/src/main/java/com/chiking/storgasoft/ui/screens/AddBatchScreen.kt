package com.chiking.storgasoft.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.chiking.storgasoft.data.model.StorageLocation
import com.chiking.storgasoft.ui.components.*
import com.chiking.storgasoft.viewmodel.EggViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBatchScreen(
    onNavigateBack: () -> Unit,
    viewModel: EggViewModel = viewModel()
) {
    var quantity by remember { mutableIntStateOf(12) }
    var averageWeight by remember { mutableStateOf("") }
    var selectedLocation by remember { mutableStateOf("Refrigerator") }
    var storageDays by remember { mutableIntStateOf(28) }
    var showSuccessAnimation by remember { mutableStateOf(false) }
    
    val storageLocations = listOf("Refrigerator", "Basket", "Cellar")
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Add New Batch",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                }
                
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "🥚",
                                style = MaterialTheme.typography.displaySmall
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(
                                    text = "New Collection",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Fill in the details below",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                
                item {
                    NumberStepper(
                        value = quantity,
                        onValueChange = { quantity = it },
                        label = "🧮 Quantity",
                        minValue = 1,
                        maxValue = 999
                    )
                }
                
                item {
                    CustomTextField(
                        value = averageWeight,
                        onValueChange = { averageWeight = it },
                        label = "Average Weight (grams)",
                        leadingIcon = "⚖️",
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                            keyboardType = KeyboardType.Decimal
                        )
                    )
                }
                
                item {
                    Column {
                        Text(
                            text = "📦 Storage Location",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            storageLocations.forEach { location ->
                                FilterChip(
                                    selected = selectedLocation == location,
                                    onClick = { selectedLocation = location },
                                    label = { Text(location) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
                
                item {
                    NumberStepper(
                        value = storageDays,
                        onValueChange = { storageDays = it },
                        label = "🕓 Storage Days",
                        minValue = 1,
                        maxValue = 60
                    )
                }
                
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "💡", style = MaterialTheme.typography.titleLarge)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Eggs typically stay fresh for 28 days when properly stored",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }
                
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    PrimaryButton(
                        text = "Save Batch",
                        onClick = {
                            val location = when (selectedLocation) {
                                "Refrigerator" -> StorageLocation.REFRIGERATOR
                                "Basket" -> StorageLocation.BASKET
                                else -> StorageLocation.CELLAR
                            }
                            val weight = averageWeight.toFloatOrNull() ?: 0f
                            
                            viewModel.addBatch(
                                quantity = quantity,
                                averageWeight = weight,
                                storageLocation = location,
                                storageDays = storageDays
                            )
                            
                            showSuccessAnimation = true
                        }
                    )
                }
                
                item {
                    SecondaryButton(
                        text = "Cancel",
                        onClick = onNavigateBack
                    )
                }
                
                item {
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
            
            // Success animation
            AnimatedVisibility(
                visible = showSuccessAnimation,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background.copy(alpha = 0.95f)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "🐣",
                            style = MaterialTheme.typography.displayLarge
                        )
                        Text(
                            text = "Batch Added!",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "$quantity eggs added to storage",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
            
            LaunchedEffect(showSuccessAnimation) {
                if (showSuccessAnimation) {
                    delay(2000)
                    onNavigateBack()
                }
            }
        }
    }
}

