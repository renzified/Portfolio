package com.rsalanga.knowledgebase.compose.mvvm.feature.checkoutflow

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object AddressStep : NavKey

@Serializable
data object PaymentStep : NavKey

@Serializable
data object ReviewStep : NavKey
