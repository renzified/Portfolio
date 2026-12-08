package com.rsalanga.knowledgebase.fragment.mvvm.feature.signin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.getValue
import androidx.fragment.app.Fragment
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rsalanga.knowledgebase.fragment.mvvm.core.ui.composeScreen
import org.koin.androidx.viewmodel.ext.android.viewModel

/** The SignIn destination has no Back: it is the whole back stack while signed out. */
class SignInFragment : Fragment() {
    private val viewModel: SignInViewModel by viewModel()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = composeScreen {
        val state by viewModel.uiState.collectAsStateWithLifecycle()
        SignInScreen(state = state, name = viewModel.name, onSignInClick = viewModel::signIn)
    }
}
