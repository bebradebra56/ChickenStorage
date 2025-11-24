package com.chiking.storgasoft.jgriofe.presentation.ui.load

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chiking.storgasoft.jgriofe.data.shar.ChickenStorageSharedPreference
import com.chiking.storgasoft.jgriofe.data.utils.ChickenStorageSystemService
import com.chiking.storgasoft.jgriofe.domain.usecases.ChickenStorageGetAllUseCase
import com.chiking.storgasoft.jgriofe.presentation.app.ChickenStorageAppsFlyerState
import com.chiking.storgasoft.jgriofe.presentation.app.ChickenStorageApplication
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ChickenStorageLoadViewModel(
    private val chickenStorageGetAllUseCase: ChickenStorageGetAllUseCase,
    private val chickenStorageSharedPreference: ChickenStorageSharedPreference,
    private val chickenStorageSystemService: ChickenStorageSystemService
) : ViewModel() {

    private val _chickenStorageHomeScreenState: MutableStateFlow<ChickenStorageHomeScreenState> =
        MutableStateFlow(ChickenStorageHomeScreenState.ChickenStorageLoading)
    val chickenStorageHomeScreenState = _chickenStorageHomeScreenState.asStateFlow()

    private var chickenStorageGetApps = false


    init {
        viewModelScope.launch {
            when (chickenStorageSharedPreference.chickenStorageAppState) {
                0 -> {
                    if (chickenStorageSystemService.chickenStorageIsOnline()) {
                        ChickenStorageApplication.chickenStorageConversionFlow.collect {
                            when(it) {
                                ChickenStorageAppsFlyerState.ChickenStorageDefault -> {}
                                ChickenStorageAppsFlyerState.ChickenStorageError -> {
                                    chickenStorageSharedPreference.chickenStorageAppState = 2
                                    _chickenStorageHomeScreenState.value =
                                        ChickenStorageHomeScreenState.ChickenStorageError
                                    chickenStorageGetApps = true
                                }
                                is ChickenStorageAppsFlyerState.ChickenStorageSuccess -> {
                                    if (!chickenStorageGetApps) {
                                        chickenStorageGetData(it.chickenStorageData)
                                        chickenStorageGetApps = true
                                    }
                                }
                            }
                        }
                    } else {
                        _chickenStorageHomeScreenState.value =
                            ChickenStorageHomeScreenState.ChickenStorageNotInternet
                    }
                }
                1 -> {
                    if (chickenStorageSystemService.chickenStorageIsOnline()) {
                        if (ChickenStorageApplication.CHICKEN_STORAGE_FB_LI != null) {
                            _chickenStorageHomeScreenState.value =
                                ChickenStorageHomeScreenState.ChickenStorageSuccess(
                                    ChickenStorageApplication.CHICKEN_STORAGE_FB_LI.toString()
                                )
                        } else if (System.currentTimeMillis() / 1000 > chickenStorageSharedPreference.chickenStorageExpired) {
                            Log.d(ChickenStorageApplication.CHICKEN_STORAGE_MAIN_TAG, "Current time more then expired, repeat request")
                            ChickenStorageApplication.chickenStorageConversionFlow.collect {
                                when(it) {
                                    ChickenStorageAppsFlyerState.ChickenStorageDefault -> {}
                                    ChickenStorageAppsFlyerState.ChickenStorageError -> {
                                        _chickenStorageHomeScreenState.value =
                                            ChickenStorageHomeScreenState.ChickenStorageSuccess(
                                                chickenStorageSharedPreference.chickenStorageSavedUrl
                                            )
                                        chickenStorageGetApps = true
                                    }
                                    is ChickenStorageAppsFlyerState.ChickenStorageSuccess -> {
                                        if (!chickenStorageGetApps) {
                                            chickenStorageGetData(it.chickenStorageData)
                                            chickenStorageGetApps = true
                                        }
                                    }
                                }
                            }
                        } else {
                            Log.d(ChickenStorageApplication.CHICKEN_STORAGE_MAIN_TAG, "Current time less then expired, use saved url")
                            _chickenStorageHomeScreenState.value =
                                ChickenStorageHomeScreenState.ChickenStorageSuccess(
                                    chickenStorageSharedPreference.chickenStorageSavedUrl
                                )
                        }
                    } else {
                        _chickenStorageHomeScreenState.value =
                            ChickenStorageHomeScreenState.ChickenStorageNotInternet
                    }
                }
                2 -> {
                    _chickenStorageHomeScreenState.value =
                        ChickenStorageHomeScreenState.ChickenStorageError
                }
            }
        }
    }


    private suspend fun chickenStorageGetData(conversation: MutableMap<String, Any>?) {
        val chickenStorageData = chickenStorageGetAllUseCase.invoke(conversation)
        if (chickenStorageSharedPreference.chickenStorageAppState == 0) {
            if (chickenStorageData == null) {
                chickenStorageSharedPreference.chickenStorageAppState = 2
                _chickenStorageHomeScreenState.value =
                    ChickenStorageHomeScreenState.ChickenStorageError
            } else {
                chickenStorageSharedPreference.chickenStorageAppState = 1
                chickenStorageSharedPreference.apply {
                    chickenStorageExpired = chickenStorageData.chickenStorageExpires
                    chickenStorageSavedUrl = chickenStorageData.chickenStorageUrl
                }
                _chickenStorageHomeScreenState.value =
                    ChickenStorageHomeScreenState.ChickenStorageSuccess(chickenStorageData.chickenStorageUrl)
            }
        } else  {
            if (chickenStorageData == null) {
                _chickenStorageHomeScreenState.value =
                    ChickenStorageHomeScreenState.ChickenStorageSuccess(chickenStorageSharedPreference.chickenStorageSavedUrl)
            } else {
                chickenStorageSharedPreference.apply {
                    chickenStorageExpired = chickenStorageData.chickenStorageExpires
                    chickenStorageSavedUrl = chickenStorageData.chickenStorageUrl
                }
                _chickenStorageHomeScreenState.value =
                    ChickenStorageHomeScreenState.ChickenStorageSuccess(chickenStorageData.chickenStorageUrl)
            }
        }
    }


    sealed class ChickenStorageHomeScreenState {
        data object ChickenStorageLoading : ChickenStorageHomeScreenState()
        data object ChickenStorageError : ChickenStorageHomeScreenState()
        data class ChickenStorageSuccess(val data: String) : ChickenStorageHomeScreenState()
        data object ChickenStorageNotInternet: ChickenStorageHomeScreenState()
    }
}