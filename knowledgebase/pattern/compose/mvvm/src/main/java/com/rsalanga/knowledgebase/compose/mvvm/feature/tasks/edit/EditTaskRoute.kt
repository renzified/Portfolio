package com.rsalanga.knowledgebase.compose.mvvm.feature.tasks.edit

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rsalanga.knowledgebase.compose.mvvm.core.ui.asString

/**
 * The VM is created in the entry block (it also needs it for the MVVM-N4 ResultEffect) and passed
 * in. Passing a VM *into a Route* is allowed; passing it below the Route is not (MVVM-L3).
 */
@Composable
fun EditTaskRoute(viewModel: EditTaskViewModel, onPickLabel: (Long?) -> Unit, onBack: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val currentOnBack by rememberUpdatedState(onBack) // MVVM-E6

    // MVVM-E3 + E5: the outcome is state; navigation runs here, in the Route.
    LaunchedEffect(state.navigateBack) {
        if (state.navigateBack) {
            viewModel.navigationHandled()
            currentOnBack()
        }
    }

    // MVVM-E3: message outcome.
    state.userMessage?.let { message ->
        val text = message.asString()
        LaunchedEffect(message) {
            snackbarHostState.showSnackbar(text)
            viewModel.messageShown()
        }
    }

    // MVVM-E6: permission launchers are UI effects. The VM set the outcome; the Route launches
    // and reports the result back through an intent.
    val cameraPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> viewModel.cameraPermissionResult(granted) }
    LaunchedEffect(state.requestCameraPermission) {
        if (state.requestCameraPermission) cameraPermission.launch(Manifest.permission.CAMERA)
    }

    val actions = remember(viewModel, onPickLabel, onBack) {
        EditTaskActions(
            onPickLabelClick = onPickLabel,
            onPrioritySelect = viewModel::selectPriority,
            onAttachPhotoClick = viewModel::attachPhoto,
            onSaveClick = viewModel::save,
            onBack = onBack
        )
    }

    EditTaskScreen(
        state = state,
        title = viewModel.title, // MVVM-I1: TextFieldState passed down as-is
        actions = actions,
        snackbarHostState = snackbarHostState
    )
}
