package com.rsalanga.knowledgebase.fragment.mvvm.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.rsalanga.knowledgebase.fragment.mvvm.core.UiText
import com.rsalanga.knowledgebase.fragment.mvvm.core.ui.asString

/**
 * FMVVM-U4: a design-system component. Used by many areas, so it takes only [UiText] and a
 * lambda, never a feature or domain type.
 */
@Composable
fun ErrorState(message: UiText, onRetryClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(message.asString())
        Button(onClick = onRetryClick) { Text("Retry") }
    }
}
