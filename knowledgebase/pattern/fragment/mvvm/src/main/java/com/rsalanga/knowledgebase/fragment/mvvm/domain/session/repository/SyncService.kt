package com.rsalanga.knowledgebase.fragment.mvvm.domain.session.repository

/**
 * FMVVM-O3: not a repository, but the data layer implements it, so it lives in `repository/`.
 * FMVVM-N6: work that finishes after the screen that started it is gone. The ViewModel depends on
 * this interface (FMVVM-A1); `SyncServiceImpl` in data runs it on the application scope.
 */
interface SyncService {
    fun syncInBackground()
}
