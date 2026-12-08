package com.rsalanga.knowledgebase.fragment.mvvm.domain.common

/**
 * FMVVM-D4: the root of every error type. Errors are values (`data object` / `data class`), not
 * exceptions: they say *what went wrong for the user*, never *which library threw*.
 */
interface DomainError
