package com.rsalanga.knowledgebase.compose.mvvm.feature.account

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AccountRoute(onBack: () -> Unit, viewModel: AccountViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    AccountScreen(
        state = state,
        onSyncClick = viewModel::syncInBackground,
        onSignOutClick = viewModel::signOut,
        onExpireClick = viewModel::expireSession,
        onBack = onBack
    )
}
