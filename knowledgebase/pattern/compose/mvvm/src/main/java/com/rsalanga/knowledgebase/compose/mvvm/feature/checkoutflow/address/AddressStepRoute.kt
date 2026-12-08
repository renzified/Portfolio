package com.rsalanga.knowledgebase.compose.mvvm.feature.checkoutflow.address

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rsalanga.knowledgebase.compose.mvvm.core.designsystem.component.RuleNote
import com.rsalanga.knowledgebase.compose.mvvm.feature.checkoutflow.CheckoutFlowViewModel
import com.rsalanga.knowledgebase.compose.mvvm.feature.checkoutflow.components.StepScaffold

@Composable
internal fun AddressStepRoute(
    flowViewModel: CheckoutFlowViewModel,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    val state by flowViewModel.uiState.collectAsStateWithLifecycle()
    StepScaffold(title = "1 · Address", onBack = onBack) {
        OutlinedTextField(
            state = flowViewModel.address,
            label = { Text("Delivery address") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(onClick = onNext, enabled = state.hasAddress) { Text("Next") }
        RuleNote("V5: the address lives in the flow VM, so later steps can read it.")
    }
}
