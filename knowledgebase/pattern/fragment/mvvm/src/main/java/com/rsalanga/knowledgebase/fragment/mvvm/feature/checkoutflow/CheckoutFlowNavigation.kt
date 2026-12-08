package com.rsalanga.knowledgebase.fragment.mvvm.feature.checkoutflow

import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.rsalanga.knowledgebase.fragment.mvvm.navigation.CheckoutFlowKey
import com.rsalanga.knowledgebase.fragment.mvvm.navigation.graphOwner

/*
 * FMVVM-V5: the wizard is a nested graph (`navigation<CheckoutFlowKey> { … }` in AppNavGraph).
 * Each step is its own Fragment destination. The shared, not-yet-saved draft lives in
 * CheckoutFlowViewModel, scoped to the *graph's* back-stack entry with `graphOwner<…>()`:
 * every step gets the same instance, and it is cleared when the graph is popped, i.e. when the
 * user leaves the whole flow.
 *
 * Each step Fragment obtains the flow VM itself; it is never passed between Fragments or below
 * the Fragment (FMVVM-L3).
 */

/** Leaves the whole flow: pops the graph entry, which clears the flow VM. */
internal fun Fragment.exitCheckoutFlow() {
    findNavController().popBackStack<CheckoutFlowKey>(inclusive = true)
}
