package com.rsalanga.knowledgebase.fragment.mvvm.feature.checkoutflow.payment

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.maxLength
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.rsalanga.knowledgebase.fragment.mvvm.core.designsystem.component.RuleNote
import com.rsalanga.knowledgebase.fragment.mvvm.feature.checkoutflow.components.StepScaffold

private const val CARD_LENGTH = 16

@Composable
fun PaymentStepScreen(
    canContinue: Boolean,
    cardNumber: TextFieldState,
    onNextClick: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    StepScaffold(title = "2 · Payment", onBack = onBack, modifier = modifier) {
        OutlinedTextField(
            state = cardNumber,
            label = { Text("Card number (16 digits)") },
            inputTransformation = InputTransformation.maxLength(CARD_LENGTH),
            modifier = Modifier.fillMaxWidth()
        )
        Button(onClick = onNextClick, enabled = canContinue) { Text("Next") }
        RuleNote("V5: card validation is step-local logic in PaymentViewModel.")
    }
}
