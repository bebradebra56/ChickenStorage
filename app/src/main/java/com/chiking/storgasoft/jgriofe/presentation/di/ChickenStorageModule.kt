package com.chiking.storgasoft.jgriofe.presentation.di

import com.chiking.storgasoft.jgriofe.data.repo.ChickenStorageRepository
import com.chiking.storgasoft.jgriofe.data.shar.ChickenStorageSharedPreference
import com.chiking.storgasoft.jgriofe.data.utils.ChickenStoragePushToken
import com.chiking.storgasoft.jgriofe.data.utils.ChickenStorageSystemService
import com.chiking.storgasoft.jgriofe.domain.usecases.ChickenStorageGetAllUseCase
import com.chiking.storgasoft.jgriofe.presentation.pushhandler.ChickenStoragePushHandler
import com.chiking.storgasoft.jgriofe.presentation.ui.load.ChickenStorageLoadViewModel
import com.chiking.storgasoft.jgriofe.presentation.ui.view.ChickenStorageViFun
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val chickenStorageModule = module {
    factory {
        ChickenStoragePushHandler()
    }
    single {
        ChickenStorageRepository()
    }
    single {
        ChickenStorageSharedPreference(get())
    }
    factory {
        ChickenStoragePushToken()
    }
    factory {
        ChickenStorageSystemService(get())
    }
    factory {
        ChickenStorageGetAllUseCase(
            get(), get(), get()
        )
    }
    factory {
        ChickenStorageViFun(get())
    }
    viewModel {
        ChickenStorageLoadViewModel(get(), get(), get())
    }
}