package com.rsalanga.roadmap.shared.data.common

import kotlinx.coroutines.CoroutineDispatcher

/**
 * MVVM-P8 / R5: dispatchers are injected, never hardcoded. `dataModule` builds the production
 * instance; tests pass test dispatchers.
 *
 * @property default mapping rows to domain models.
 * @property io Room's query context.
 */
internal class DataDispatchers(val default: CoroutineDispatcher, val io: CoroutineDispatcher)
