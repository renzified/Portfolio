package com.rsalanga.knowledgebase.compose.mvvm.feature.checkoutflow.review

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rsalanga.knowledgebase.compose.mvvm.core.designsystem.component.RuleNote
import com.rsalanga.knowledgebase.compose.mvvm.feature.checkoutflow.CheckoutFlowViewModel
import com.rsalanga.knowledgebase.compose.mvvm.feature.checkoutflow.components.StepScaffold

@Composable
internal fun ReviewStepRoute(flowViewModel: CheckoutFlowViewModel, onBack: () -> Unit) {
    val state by flowViewModel.uiState.collectAsStateWithLifecycle()
    StepScaffold(title = "3 · Review", onBack = onBack) {
        Text("Ship to: ${state.address}")
        Text("Card: •••• ${state.cardLast4.orEmpty()}")
        Button(onClick = flowViewModel::placeOrder, enabled = !state.isPlacing) {
            Text(if (state.isPlacing) "Placing…" else "Place order")
        }
        RuleNote("Placing the order leaves the whole flow; the flow VM is cleared with it.")
    }
}
