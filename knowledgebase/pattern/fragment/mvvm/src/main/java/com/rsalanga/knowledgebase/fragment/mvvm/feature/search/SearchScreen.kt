package com.rsalanga.knowledgebase.fragment.mvvm.feature.search

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rsalanga.knowledgebase.fragment.mvvm.core.designsystem.component.DemoScaffold
import com.rsalanga.knowledgebase.fragment.mvvm.core.designsystem.component.RuleNote
import com.rsalanga.knowledgebase.fragment.mvvm.core.ui.asString
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest

@Composable
fun SearchScreen(
    state: SearchUiState,
    query: TextFieldState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    DemoScaffold(title = "Search fruit", onBack = onBack, modifier = modifier) { padding ->
        Column(Modifier.padding(padding)) {
            OutlinedTextField(
                state = query,
                label = { Text("Query (type \"error\" to fail)") },
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            )
            RuleNote("I4: 300 ms debounce + flatMapLatest, in the VM.")
            when (state) {
                SearchUiState.Idle -> Unit

                SearchUiState.Searching -> LinearProgressIndicator(Modifier.fillMaxWidth())

                is SearchUiState.Error ->
                    Text(state.message.asString(), color = MaterialTheme.colorScheme.error)

                is SearchUiState.Results -> LazyColumn {
                    if (state.items.isEmpty()) item { Text("No matches", Modifier.padding(16.dp)) }
                    items(items = state.items, key = { it }) { fruit ->
                        Text(fruit, Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
                    }
                }
            }
        }
    }
}
