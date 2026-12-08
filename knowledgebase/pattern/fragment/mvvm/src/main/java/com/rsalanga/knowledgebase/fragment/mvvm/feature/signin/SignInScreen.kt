package com.rsalanga.knowledgebase.fragment.mvvm.feature.signin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rsalanga.knowledgebase.fragment.mvvm.core.designsystem.component.DemoScaffold
import com.rsalanga.knowledgebase.fragment.mvvm.core.designsystem.component.RuleNote
import com.rsalanga.knowledgebase.fragment.mvvm.domain.session.Session

@Composable
fun SignInScreen(
    state: SignInUiState,
    name: TextFieldState,
    onSignInClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    DemoScaffold(title = "Sign in", onBack = null, modifier = modifier) { padding ->
        Column(
            Modifier.padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                state = name,
                label = { Text("Your name") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(onClick = onSignInClick, enabled = state.canSignIn) { Text("Sign in") }
            RuleNote(
                "N7: signing in changes Session; MainActivity swaps this stack for the catalog."
            )
        }
    }
}
