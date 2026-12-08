package com.rsalanga.knowledgebase.compose.mvvm.domain.session.repository

/**
 * MVVM-O3: not a repository, but the data layer implements it, so it lives in `repository/`.
 * MVVM-N6: work that finishes after the screen that started it is gone. The ViewModel depends on
 * this interface (MVVM-A1); `SyncServiceImpl` in data runs it on the application scope.
 */
interface SyncService {
    fun syncInBackground()
}
