package com.rsalanga.knowledgebase.compose.mvvm.domain.common

/**
 * MVVM-D4: the root of every error type. Errors are values (`data object` / `data class`), not
 * exceptions: they say *what went wrong for the user*, never *which library threw*.
 */
interface DomainError
