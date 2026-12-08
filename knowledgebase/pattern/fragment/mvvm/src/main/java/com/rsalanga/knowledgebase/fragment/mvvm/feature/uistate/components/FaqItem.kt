package com.rsalanga.knowledgebase.fragment.mvvm.feature.uistate.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

internal data class FaqUi(val id: Int, val question: String, val answer: String)

/** FMVVM-S2 + S5: state that only this item uses stays in this item. */
@Composable
internal fun StatefulFaqItem(faq: FaqUi, modifier: Modifier = Modifier) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    FaqItem(
        faq = faq,
        expanded = expanded,
        onToggle = { expanded = !expanded },
        modifier = modifier
    )
}

/** Stateless variant: `expanded` is a parameter once a parent needs to control it (FMVVM-S4). */
@Composable
internal fun FaqItem(
    faq: FaqUi,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(16.dp)
    ) {
        Text(faq.question, style = MaterialTheme.typography.titleSmall)
        AnimatedVisibility(expanded) { Text(faq.answer) }
    }
}
