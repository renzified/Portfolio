package com.rsalanga.knowledgebase.fragment.mvvm.feature.checkoutflow.address

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.rsalanga.knowledgebase.fragment.mvvm.core.designsystem.component.RuleNote
import com.rsalanga.knowledgebase.fragment.mvvm.feature.checkoutflow.components.StepScaffold

@Composable
fun AddressStepScreen(
    hasAddress: Boolean,
    address: TextFieldState,
    onNextClick: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    StepScaffold(title = "1 · Address", onBack = onBack, modifier = modifier) {
        OutlinedTextField(
            state = address,
            label = { Text("Delivery address") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(onClick = onNextClick, enabled = hasAddress) { Text("Next") }
        RuleNote(
            "V5: the address lives in the flow VM, scoped to the nested graph, so later steps " +
                "read the same instance."
        )
    }
}
