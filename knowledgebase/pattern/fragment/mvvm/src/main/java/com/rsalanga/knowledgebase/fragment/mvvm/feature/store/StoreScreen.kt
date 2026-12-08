package com.rsalanga.knowledgebase.fragment.mvvm.feature.store

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rsalanga.knowledgebase.fragment.mvvm.core.designsystem.component.DemoScaffold
import com.rsalanga.knowledgebase.fragment.mvvm.core.designsystem.component.RuleNote
import com.rsalanga.knowledgebase.fragment.mvvm.core.ui.asPrice
import com.rsalanga.knowledgebase.fragment.mvvm.domain.store.CartRepository
import com.rsalanga.knowledgebase.fragment.mvvm.feature.section.cartbadge.CartBadge

@Composable
fun StoreScreen(
    state: StoreUiState,
    cartCount: Int,
    onAddClick: (Long) -> Unit,
    onCartClick: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    DemoScaffold(title = "Store", onBack = onBack, modifier = modifier) { padding ->
        LazyColumn(Modifier.padding(padding)) {
            item {
                Column {
                    CartBadge(cartCount, onCartClick, Modifier.padding(horizontal = 16.dp))
                    RuleNote(
                        "V3/V4: the badge has its own VM. It updates because both VMs observe " +
                            "CartRepository; the VMs never reference each other."
                    )
                }
            }
            items(items = state.products, key = { it.id }) { product ->
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(product.name)
                        Text("${product.priceCents.asPrice()} · in cart: ${product.inCart}")
                    }
                    OutlinedButton(onClick = { onAddClick(product.id) }) { Text("Add") }
                }
            }
        }
    }
}
