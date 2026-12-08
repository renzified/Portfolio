package com.rsalanga.knowledgebase.compose.mvvm.feature.orders

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun OrdersRoute(onBack: () -> Unit, viewModel: OrdersViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    OrdersScreen(state = state, onTabSelect = viewModel::selectTab, onBack = onBack)
}
