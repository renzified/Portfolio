package com.rsalanga.knowledgebase.fragment.mvvm.feature.checkoutflow.review

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.rsalanga.knowledgebase.fragment.mvvm.core.designsystem.component.RuleNote
import com.rsalanga.knowledgebase.fragment.mvvm.feature.checkoutflow.CheckoutFlowUiState
import com.rsalanga.knowledgebase.fragment.mvvm.feature.checkoutflow.components.StepScaffold

@Composable
fun ReviewStepScreen(
    state: CheckoutFlowUiState,
    onPlaceOrderClick: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    StepScaffold(title = "3 · Review", onBack = onBack, modifier = modifier) {
        Text("Ship to: ${state.address}")
        Text("Card: •••• ${state.cardLast4.orEmpty()}")
        Button(onClick = onPlaceOrderClick, enabled = !state.isPlacing) {
            Text(if (state.isPlacing) "Placing…" else "Place order")
        }
        RuleNote("Placing the order pops the whole graph; the flow VM is cleared with it.")
    }
}
