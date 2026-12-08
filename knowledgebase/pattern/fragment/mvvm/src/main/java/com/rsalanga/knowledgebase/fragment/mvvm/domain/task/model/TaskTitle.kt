package com.rsalanga.knowledgebase.fragment.mvvm.domain.task.model

/**
 * FMVVM-O2: a top-level rule function lives in a file named after its concept.
 * FMVVM-D6: a business rule, written once. Both `SaveTaskUseCase` and `RenameTaskUseCase` use it;
 * no ViewModel or repository repeats it.
 *
 * @return the title to store, or null if it is not a valid title.
 */
fun normalizeTaskTitle(raw: String): String? = raw.trim().takeIf { it.isNotEmpty() }
