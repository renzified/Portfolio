package com.rsalanga.knowledgebase.fragment.mvvm.feature.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rsalanga.knowledgebase.fragment.mvvm.core.designsystem.component.DemoScaffold
import com.rsalanga.knowledgebase.fragment.mvvm.core.designsystem.component.ErrorState
import com.rsalanga.knowledgebase.fragment.mvvm.core.designsystem.component.FullScreenLoading
import com.rsalanga.knowledgebase.fragment.mvvm.core.designsystem.component.RuleNote
import kotlinx.coroutines.flow.flow

@Composable
fun ProfileScreen(
    state: ProfileUiState,
    onRetryClick: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    DemoScaffold(title = "Profile", onBack = onBack, modifier = modifier) { padding ->
        val contentModifier = Modifier.padding(padding)
        when (state) {
            ProfileUiState.Loading -> FullScreenLoading(contentModifier)

            is ProfileUiState.Error -> ErrorState(state.message, onRetryClick, contentModifier)

            is ProfileUiState.Content -> Column(
                contentModifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(state.profile.name, style = MaterialTheme.typography.headlineSmall)
                Text(state.profile.email)
                OutlinedButton(onClick = onRetryClick) { Text("Reload") }
                RuleNote(
                    "P3: the first load failed on purpose; Retry bumped a trigger flow and the " +
                        "cold load ran again. Nothing runs in init {}."
                )
            }
        }
    }
}
