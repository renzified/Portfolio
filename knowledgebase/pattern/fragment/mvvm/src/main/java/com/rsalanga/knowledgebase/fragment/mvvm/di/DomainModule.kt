package com.rsalanga.knowledgebase.fragment.mvvm.di

import com.rsalanga.knowledgebase.fragment.mvvm.domain.task.usecase.RenameTaskUseCase
import com.rsalanga.knowledgebase.fragment.mvvm.domain.task.usecase.SaveTaskUseCase
import org.koin.dsl.module

/** FMVVM-D7: use cases are stateless, so `factory`: a new, cheap instance per injection. */
val domainModule = module {
    factory { SaveTaskUseCase(get()) }
    factory { RenameTaskUseCase(get()) }
}
