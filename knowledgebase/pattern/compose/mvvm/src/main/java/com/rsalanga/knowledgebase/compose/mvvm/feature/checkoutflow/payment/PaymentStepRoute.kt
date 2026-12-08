package com.rsalanga.knowledgebase.compose.mvvm.feature.checkoutflow.payment

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.maxLength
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
import org.koin.compose.viewmodel.koinViewModel

private const val CARD_LENGTH = 16

@Composable
internal fun PaymentStepRoute(
    flowViewModel: CheckoutFlowViewModel,
    onNext: () -> Unit,
    onBack: () -> Unit,
    stepViewModel: PaymentViewModel = koinViewModel() // scoped to this inner entry
) {
    val state by stepViewModel.uiState.collectAsStateWithLifecycle()
    StepScaffold(title = "2 · Payment", onBack = onBack) {
        OutlinedTextField(
            state = stepViewModel.cardNumber,
            label = { Text("Card number (16 digits)") },
            inputTransformation = InputTransformation.maxLength(CARD_LENGTH),
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            // The step VM hands its result to the Route, which calls the flow VM (MVVM-L7).
            onClick = {
                flowViewModel.setCard(state.last4)
                onNext()
            },
            enabled = state.canContinue
        ) { Text("Next") }
        RuleNote("V5: card validation is step-local logic in PaymentViewModel.")
    }
}
