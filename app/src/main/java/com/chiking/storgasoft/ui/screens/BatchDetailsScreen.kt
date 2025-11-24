package com.chiking.storgasoft.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.chiking.storgasoft.data.model.EggBatch
import com.chiking.storgasoft.ui.components.*
import com.chiking.storgasoft.viewmodel.EggViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BatchDetailsScreen(
    batchId: Long,
    onNavigateBack: () -> Unit,
    viewModel: EggViewModel = viewModel()
) {
    var batch by remember { mutableStateOf<EggBatch?>(null) }
    var usedQuantity by remember { mutableIntStateOf(0) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    
    LaunchedEffect(batchId) {
        batch = viewModel.getBatchById(batchId)
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Batch Details",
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
                actions = {
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { paddingValues ->
        batch?.let { currentBatch ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                }
                
                // Header card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "🥚",
                                style = MaterialTheme.typography.displayLarge
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "${currentBatch.remainingQuantity} eggs",
                                style = MaterialTheme.typography.displaySmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Remaining",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                
                // Freshness bar
                item {
                    InfoCard(
                        title = "Freshness Status",
                        content = {
                            LinearFreshnessBar(
                                daysRemaining = currentBatch.daysUntilExpiration,
                                totalDays = currentBatch.storageDays
                            )
                        }
                    )
                }
                
                // Details
                item {
                    InfoCard(
                        title = "Batch Information",
                        content = {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            DetailRow(
                                icon = "📅",
                                label = "Collection Date",
                                value = SimpleDateFormat("MMM dd, yyyy", Locale.ENGLISH)
                                    .format(Date(currentBatch.collectionDate))
                            )
                            Divider()
                            DetailRow(
                                icon = "🧮",
                                label = "Original Quantity",
                                value = "${currentBatch.quantity} eggs"
                            )
                            Divider()
                            DetailRow(
                                icon = "✅",
                                label = "Used",
                                value = "${currentBatch.usedQuantity} eggs"
                            )
                            Divider()
                            DetailRow(
                                icon = "⚖️",
                                label = "Average Weight",
                                value = if (currentBatch.averageWeight > 0) 
                                    "${currentBatch.averageWeight}g" else "Not specified"
                            )
                            Divider()
                            DetailRow(
                                icon = "📦",
                                label = "Storage Location",
                                value = currentBatch.storageLocation.name
                                    .lowercase()
                                    .replaceFirstChar { it.uppercase() }
                            )
                            Divider()
                            DetailRow(
                                icon = "🕓",
                                label = "Days Until Expiration",
                                value = when {
                                    currentBatch.daysUntilExpiration < 0 -> "Expired"
                                    currentBatch.daysUntilExpiration == 0 -> "Expires today"
                                    else -> "${currentBatch.daysUntilExpiration} days"
                                }
                            )
                        }
                    })
                }
                
                // Mark used eggs
                item {
                    InfoCard(
                        title = "Mark Eggs as Used",
                        content = {
                            NumberStepper(
                            value = usedQuantity,
                            onValueChange = { usedQuantity = it },
                            label = "Number of eggs used",
                            minValue = 0,
                            maxValue = currentBatch.remainingQuantity
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        PrimaryButton(
                            text = "Mark as Used",
                            onClick = {
                                if (usedQuantity > 0) {
                                    viewModel.markEggsUsed(currentBatch, usedQuantity)
                                    scope.launch {
                                        kotlinx.coroutines.delay(500)
                                        batch = viewModel.getBatchById(batchId)
                                        usedQuantity = 0
                                    }
                                }
                            },
                            enabled = usedQuantity > 0
                        )
                    }
                    )
                }
                
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        } ?: Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    }
    
    // Delete confirmation dialog
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            icon = { Text(text = "🗑️", style = MaterialTheme.typography.displaySmall) },
            title = { Text("Delete Batch?") },
            text = { Text("This action cannot be undone. All data for this batch will be permanently deleted.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        batch?.let { viewModel.deleteBatch(it) }
                        showDeleteDialog = false
                        onNavigateBack()
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun DetailRow(
    icon: String,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = icon,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

