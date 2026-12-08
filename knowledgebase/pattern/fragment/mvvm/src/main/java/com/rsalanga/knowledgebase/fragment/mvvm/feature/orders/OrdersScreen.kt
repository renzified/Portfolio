package com.rsalanga.knowledgebase.fragment.mvvm.feature.orders

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rsalanga.knowledgebase.fragment.mvvm.core.designsystem.component.DemoScaffold
import com.rsalanga.knowledgebase.fragment.mvvm.core.designsystem.component.RuleNote
import com.rsalanga.knowledgebase.fragment.mvvm.core.ui.asPrice
import com.rsalanga.knowledgebase.fragment.mvvm.domain.orders.model.OrderTab

@Composable
fun OrdersScreen(
    state: OrdersUiState,
    onTabSelect: (OrderTab) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    DemoScaffold(title = "Orders", onBack = onBack, modifier = modifier) { padding ->
        Column(Modifier.padding(padding)) {
            RuleNote("S6: the tab drives the query, so the VM owns it. Rotate: it survives.")
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OrderTab.entries.forEach { tab ->
                    FilterChip(
                        selected = tab == state.selectedTab,
                        onClick = { onTabSelect(tab) },
                        label = { Text(tab.name) }
                    )
                }
            }
            if (state.isLoading) LinearProgressIndicator(Modifier.padding(16.dp))
            LazyColumn {
                items(items = state.orders, key = { it.id }) { order ->
                    Text("${order.title} · ${order.totalCents.asPrice()}", Modifier.padding(16.dp))
                }
            }
        }
    }
}
