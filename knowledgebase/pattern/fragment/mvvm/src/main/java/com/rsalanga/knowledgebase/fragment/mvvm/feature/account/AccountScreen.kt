package com.rsalanga.knowledgebase.fragment.mvvm.feature.account

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rsalanga.knowledgebase.fragment.mvvm.core.designsystem.component.DemoScaffold
import com.rsalanga.knowledgebase.fragment.mvvm.core.designsystem.component.RuleNote
import com.rsalanga.knowledgebase.fragment.mvvm.domain.session.Session

@Composable
fun AccountScreen(
    state: AccountUiState,
    onSyncClick: () -> Unit,
    onSignOutClick: () -> Unit,
    onExpireClick: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    DemoScaffold(title = "Account", onBack = onBack, modifier = modifier) { padding ->
        Column(
            Modifier.padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Signed in as ${state.userName.orEmpty()}",
                style = MaterialTheme.typography.titleMedium
            )
            OutlinedButton(onClick = onSyncClick, modifier = Modifier.fillMaxWidth()) {
                Text("Sync in background, then go Back")
            }
            RuleNote(
                "N6: the result arrives 2 s later as an app-level snackbar, even if you've " +
                    "left this screen. No event bus (N8): it's a queue in UserMessages."
            )
            Button(onClick = onSignOutClick, modifier = Modifier.fillMaxWidth()) {
                Text("Sign out")
            }
            OutlinedButton(onClick = onExpireClick, modifier = Modifier.fillMaxWidth()) {
                Text("Simulate session expiry")
            }
            RuleNote(
                "N7: both only change Session state. MainActivity (the NavController owner) " +
                    "maps it with sessionRedirect() and clears the back stack."
            )
        }
    }
}
