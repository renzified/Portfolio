package com.rsalanga.knowledgebase.fragment.mvvm.feature.report

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.rsalanga.knowledgebase.fragment.mvvm.core.AppDispatchers
import com.rsalanga.knowledgebase.fragment.mvvm.core.designsystem.component.DemoScaffold
import com.rsalanga.knowledgebase.fragment.mvvm.core.designsystem.component.RuleNote

@Composable
fun ReportScreen(
    state: ReportUiState,
    snackbarHostState: SnackbarHostState,
    onExportClick: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    DemoScaffold(
        title = "Report",
        onBack = onBack,
        modifier = modifier,
        snackbarHostState = snackbarHostState
    ) { padding ->
        Column(
            Modifier.padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(onClick = onExportClick, enabled = !state.isExporting) {
                Text(if (state.isExporting) "Exporting…" else "Export CSV")
            }
            if (state.csv != null) {
                Text("${state.rowCount} rows")
                Text(state.preview, fontFamily = FontFamily.Monospace)
            }
            RuleNote("P8: buildCsv runs on AppDispatchers.default, injected by Koin.")
        }
    }
}
