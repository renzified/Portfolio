package com.rsalanga.knowledgebase.fragment.mvvm.feature.checkout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rsalanga.knowledgebase.fragment.mvvm.core.designsystem.component.DemoScaffold
import com.rsalanga.knowledgebase.fragment.mvvm.core.designsystem.component.RuleNote
import com.rsalanga.knowledgebase.fragment.mvvm.core.ui.asPrice
import com.rsalanga.knowledgebase.fragment.mvvm.core.ui.asString
import com.rsalanga.knowledgebase.fragment.mvvm.feature.section.cartbadge.CartBadge

@Suppress("LongParameterList") // A Screen with a text field + four callbacks; still small.
@Composable
fun CheckoutScreen(
    state: CheckoutUiState,
    cartCount: Int,
    promoCode: TextFieldState,
    onApplyPromoClick: () -> Unit,
    onContinueClick: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    DemoScaffold(title = "Checkout", onBack = onBack, modifier = modifier) { padding ->
        Column(
            Modifier.padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CartBadge(count = cartCount, onClick = {})
            state.lines.forEach { line ->
                Text(
                    "${line.quantity} × ${line.product.name} · ${line.product.priceCents.asPrice()}"
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    state = promoCode,
                    label = { Text("Promo code (try SAVE5)") },
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(onClick = onApplyPromoClick, enabled = !state.promo.isApplying) {
                    Text("Apply")
                }
            }
            state.promo.error?.let { Text(it.asString(), color = MaterialTheme.colorScheme.error) }
            state.promo.applied?.let { Text("Applied ${it.code}: −${it.amountCents.asPrice()}") }
            Text("Subtotal ${state.subtotalCents.asPrice()}")
            Text(
                "Total ${state.totalCents.asPrice()}",
                style = MaterialTheme.typography.titleMedium
            )
            Button(
                onClick = onContinueClick,
                enabled = state.canContinue,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Continue to checkout wizard") }
            RuleNote(
                "V2: PromoCodeController is a plain class owned by CheckoutViewModel. " +
                    "M2: subtotal and total are computed properties."
            )
        }
    }
}
