package com.rsalanga.knowledgebase.fragment.mvvm.feature.section.cartbadge

import androidx.compose.material3.AssistChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** Stateless; each host Fragment obtains [CartBadgeViewModel] and passes the count down. */
@Composable
fun CartBadge(count: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    AssistChip(onClick = onClick, label = { Text("Cart · $count") }, modifier = modifier)
}
