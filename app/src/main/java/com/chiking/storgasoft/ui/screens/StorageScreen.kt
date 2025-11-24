package com.chiking.storgasoft.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.chiking.storgasoft.data.model.EggBatch
import com.chiking.storgasoft.ui.components.BatchCard
import com.chiking.storgasoft.viewmodel.EggViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StorageScreen(
    onNavigateBack: () -> Unit,
    onNavigateToBatchDetails: (Long) -> Unit,
    viewModel: EggViewModel = viewModel()
) {
    val allBatches by viewModel.allBatches.collectAsState()
    var sortBy by remember { mutableStateOf(SortOption.DATE_DESC) }
    var showSortMenu by remember { mutableStateOf(false) }
    
    val sortedBatches = remember(allBatches, sortBy) {
        when (sortBy) {
            SortOption.DATE_DESC -> allBatches.sortedByDescending { it.collectionDate }
            SortOption.DATE_ASC -> allBatches.sortedBy { it.collectionDate }
            SortOption.QUANTITY_DESC -> allBatches.sortedByDescending { it.remainingQuantity }
            SortOption.QUANTITY_ASC -> allBatches.sortedBy { it.remainingQuantity }
            SortOption.FRESHNESS -> allBatches.sortedByDescending { it.daysUntilExpiration }
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Storage",
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${allBatches.size} batches",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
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
                    Box {
                        IconButton(onClick = { showSortMenu = true }) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "Sort"
                            )
                        }
                        DropdownMenu(
                            expanded = showSortMenu,
                            onDismissRequest = { showSortMenu = false }
                        ) {
                            SortOption.values().forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option.label) },
                                    onClick = {
                                        sortBy = option
                                        showSortMenu = false
                                    }
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { paddingValues ->
        if (sortedBatches.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "📦",
                        style = MaterialTheme.typography.displayLarge
                    )
                    Text(
                        text = "No batches in storage",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Add a batch to get started",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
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
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Total Eggs",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = sortedBatches.sumOf { it.remainingQuantity }.toString(),
                                    style = MaterialTheme.typography.headlineLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = "🥚",
                                style = MaterialTheme.typography.displaySmall
                            )
                        }
                    }
                }
                
                item {
                    Text(
                        text = "Sorted by: ${sortBy.label}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                items(sortedBatches) { batch ->
                    val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.ENGLISH)
                    val dateString = dateFormat.format(Date(batch.collectionDate))
                    
                    BatchCard(
                        collectionDate = dateString,
                        quantity = batch.remainingQuantity,
                        daysUntilExpiration = batch.daysUntilExpiration,
                        freshnessStatus = batch.freshnessStatus,
                        onClick = { onNavigateToBatchDetails(batch.id) }
                    )
                }
                
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

enum class SortOption(val label: String) {
    DATE_DESC("Date (Newest First)"),
    DATE_ASC("Date (Oldest First)"),
    QUANTITY_DESC("Quantity (High to Low)"),
    QUANTITY_ASC("Quantity (Low to High)"),
    FRESHNESS("Freshness (Best First)")
}

