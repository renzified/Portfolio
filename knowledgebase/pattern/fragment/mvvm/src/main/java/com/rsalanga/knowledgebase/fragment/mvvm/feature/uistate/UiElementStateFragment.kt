package com.rsalanga.knowledgebase.fragment.mvvm.feature.uistate

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.fragment.app.Fragment
import com.rsalanga.knowledgebase.fragment.mvvm.core.designsystem.component.DemoScaffold
import com.rsalanga.knowledgebase.fragment.mvvm.core.designsystem.component.RuleNote
import com.rsalanga.knowledgebase.fragment.mvvm.core.ui.composeScreen
import com.rsalanga.knowledgebase.fragment.mvvm.feature.uistate.components.FaqItem
import com.rsalanga.knowledgebase.fragment.mvvm.feature.uistate.components.FaqUi
import com.rsalanga.knowledgebase.fragment.mvvm.feature.uistate.components.PasswordField
import com.rsalanga.knowledgebase.fragment.mvvm.feature.uistate.components.StatefulFaqItem
import com.rsalanga.knowledgebase.fragment.mvvm.navigation.navigateUp

private const val FILLER_ROWS = 40

private val Faqs = listOf(
    FaqUi(1, "Why no ViewModel here?", "Nothing on this screen touches business logic (S2)."),
    FaqUi(2, "Why rememberSaveable?", "Losing an expanded section on rotation is annoying (S5)."),
    FaqUi(3, "Why hoist expandedIds?", "\"Expand all\" needs it, so it lives in the parent (S4).")
)

/** Chapter 3: all of this is UI element state, so there is deliberately no ViewModel. */
class UiElementStateFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = composeScreen { Content() }

    @Composable
    private fun Content() {
        val feed = rememberFeedListState()
        // FMVVM-I1 table: text only the UI cares about → rememberTextFieldState in the composable.
        val password = rememberTextFieldState()
        // FMVVM-S4: hoisted to the lowest common ancestor — the "Expand all" button needs it.
        // FMVVM-S5: rememberSaveable, so it survives rotation and process death.
        var expandedIds by rememberSaveable { mutableStateOf(setOf<Int>()) }

        DemoScaffold(
            title = "UI element state",
            onBack = { navigateUp() },
            floatingActionButton = {
                if (feed.showScrollToTop) {
                    FloatingActionButton(onClick = feed::scrollToTop) { Text("Top") }
                }
            }
        ) { padding ->
            LazyColumn(state = feed.listState, modifier = Modifier.padding(padding).fillMaxSize()) {
                item { RuleNote("S2: password visibility is local remember state.") }
                item { PasswordField(password, Modifier.padding(horizontal = 16.dp)) }
                item { RuleNote("S2: this FAQ keeps its own expanded state.") }
                item { StatefulFaqItem(Faqs.first()) }
                item {
                    Column {
                        RuleNote("S4: these share hoisted state so \"Expand all\" can drive them.")
                        TextButton(onClick = { expandedIds = Faqs.map { it.id }.toSet() }) {
                            Text("Expand all")
                        }
                    }
                }
                items(items = Faqs, key = { it.id }) { faq ->
                    FaqItem(
                        faq = faq,
                        expanded = faq.id in expandedIds,
                        onToggle = { expandedIds = expandedIds.toggle(faq.id) }
                    )
                }
                item { RuleNote("S3: scroll down — the Top button comes from FeedListState.") }
                items(count = FILLER_ROWS, key = { "row-$it" }) { index ->
                    Text("Row ${index + 1}", Modifier.padding(16.dp))
                }
            }
        }
    }
}

private fun Set<Int>.toggle(id: Int): Set<Int> = if (id in this) this - id else this + id
