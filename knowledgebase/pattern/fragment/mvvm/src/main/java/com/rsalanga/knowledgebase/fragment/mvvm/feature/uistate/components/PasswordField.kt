package com.rsalanga.knowledgebase.fragment.mvvm.feature.uistate.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

/** FMVVM-S2: nobody else cares whether the password is visible. */
@Composable
internal fun PasswordField(state: TextFieldState, modifier: Modifier = Modifier) {
    var visible by remember { mutableStateOf(false) }
    val mode = if (visible) TextObfuscationMode.Visible else TextObfuscationMode.RevealLastTyped
    OutlinedSecureTextField(
        state = state,
        label = { Text("Password") },
        textObfuscationMode = mode,
        trailingIcon = {
            TextButton(onClick = { visible = !visible }) { Text(if (visible) "Hide" else "Show") }
        },
        modifier = modifier.fillMaxWidth()
    )
}
