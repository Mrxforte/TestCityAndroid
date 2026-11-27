package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.TestCityPillBadge
import com.example.ui.components.TestCityPrimaryButton
import com.example.ui.components.TestCitySecondaryButton
import com.example.ui.state.TestCityUiState
import com.example.ui.theme.TestCityColors
import com.example.ui.theme.TestCityTheme
import com.example.ui.viewmodel.TestCityViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScreenCatalogBottomSheet(
    state: TestCityUiState,
    viewModel: TestCityViewModel
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = { viewModel.toggleScreenCatalog(false) },
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .padding(horizontal = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "100 ekranli UI oqimi",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = "Joriy: ${state.currentScreen.id}. ${state.currentScreen.title}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = { viewModel.toggleScreenCatalog(false) },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Yopish")
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = state.screenSearchQuery,
                onValueChange = { viewModel.updateScreenSearchQuery(it) },
                placeholder = { Text("100 ekran ichidan qidirish…") },
                singleLine = true,
                shape = TestCityTheme.styles.chipShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("catalog_search_input")
            )
            Spacer(modifier = Modifier.height(10.dp))

            val filteredScreens = state.allScreens.filter { s ->
                state.screenSearchQuery.isBlank() ||
                    s.title.contains(state.screenSearchQuery, ignoreCase = true) ||
                    s.group.contains(state.screenSearchQuery, ignoreCase = true) ||
                    s.id.toString() == state.screenSearchQuery.trim()
            }
            val grouped = filteredScreens.groupBy { it.group }

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                grouped.forEach { (groupName, groupScreens) ->
                    item(key = "header_$groupName") {
                        Text(
                            text = "$groupName (${groupScreens.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = TestCityColors.Blue,
                            modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
                        )
                    }
                    items(groupScreens, key = { it.id }) { item ->
                        val isSelected = item.id == state.currentScreenId
                        Surface(
                            onClick = { viewModel.navigateToScreenId(item.id) },
                            shape = TestCityTheme.styles.chipShape,
                            color = if (isSelected) TestCityColors.Navy else MaterialTheme.colorScheme.surface,
                            contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("catalog_screen_item_${item.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${item.id}. ${item.title}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                                Text(
                                    text = item.kind,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) TestCityColors.Lime else TestCityColors.Muted
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApiAuditAndCacheBottomSheet(
    state: TestCityUiState,
    viewModel: TestCityViewModel
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = { viewModel.toggleAuditDialog(false) },
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
                .padding(horizontal = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "API auditi va Local-First Kesh",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = "SOLID · MVVM · Hilt DI · Room TTL + LRU Xotira Himoyasi",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = { viewModel.toggleAuditDialog(false) },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Yopish")
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Card(
                        shape = TestCityTheme.styles.cardShape,
                        colors = CardDefaults.cardColors(containerColor = TestCityColors.Navy),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(
                                text = "Room Local-First Kesh Diagnostikasi",
                                style = MaterialTheme.typography.titleMedium,
                                color = TestCityColors.Lime
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "• Faol kesh yozuvlari: ${state.activeCacheEntries.size} / 64 (Room) · 24 (RAM LRU)\n" +
                                    "• Offline paketlar: ${state.offlinePacks.size} ta\n" +
                                    "• Saqlangan savollar: ${state.savedQuestions.size} ta\n" +
                                    "• Test urinishlari: ${state.attempts.size} ta\n" +
                                    "• Sinxron navbatidagi o‘zgarishlar: ${state.dirtyCacheCount} ta",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TestCityPrimaryButton(
                                    text = "Sinxronlash (${state.dirtyCacheCount})",
                                    onClick = { viewModel.triggerLocalFirstSync() },
                                    modifier = Modifier.weight(1f)
                                )
                                TestCitySecondaryButton(
                                    text = "TTL Tozalash",
                                    onClick = { viewModel.triggerCacheMaintenance() },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "API Kod Auditi va Arxitektura Topilmalari",
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }

                items(state.auditFindings, key = { it.area }) { finding ->
                    Card(
                        shape = TestCityTheme.styles.cardShape,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = finding.area,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                TestCityPillBadge(text = finding.sourcePath)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = finding.finding,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }

                item {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    Text(
                        text = "Faol Room Kesh Yozuvlari (TTL & Access Count)",
                        style = MaterialTheme.typography.headlineSmall
                    )
                }

                items(state.activeCacheEntries, key = { it.cacheKey }) { entry ->
                    Surface(
                        shape = TestCityTheme.styles.chipShape,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = entry.cacheKey,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "Hits: ${entry.accessCount} · ${if (entry.isDirtyForSync) "Dirty" else "Synced"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TestCityColors.Blue
                                )
                            }
                            Text(
                                text = entry.payloadJson,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
