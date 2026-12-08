package com.rsalanga.knowledgebase.compose.mvvm.feature.signin

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

/** The SignIn destination has no Back: it is the whole back stack while signed out. */
@Composable
fun SignInRoute(viewModel: SignInViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    SignInScreen(state = state, name = viewModel.name, onSignInClick = viewModel::signIn)
}
