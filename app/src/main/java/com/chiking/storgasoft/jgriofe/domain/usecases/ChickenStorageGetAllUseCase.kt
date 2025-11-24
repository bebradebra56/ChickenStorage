package com.chiking.storgasoft.jgriofe.domain.usecases

import android.util.Log
import com.chiking.storgasoft.jgriofe.data.repo.ChickenStorageRepository
import com.chiking.storgasoft.jgriofe.data.utils.ChickenStoragePushToken
import com.chiking.storgasoft.jgriofe.data.utils.ChickenStorageSystemService
import com.chiking.storgasoft.jgriofe.domain.model.ChickenStorageEntity
import com.chiking.storgasoft.jgriofe.domain.model.ChikenStorageParam
import com.chiking.storgasoft.jgriofe.presentation.app.ChickenStorageApplication

class ChickenStorageGetAllUseCase(
    private val chickenStorageRepository: ChickenStorageRepository,
    private val chickenStorageSystemService: ChickenStorageSystemService,
    private val chickenStoragePushToken: ChickenStoragePushToken,
) {
    suspend operator fun invoke(conversion: MutableMap<String, Any>?) : ChickenStorageEntity?{
        val params = ChikenStorageParam(
            chickenStorageLocale = chickenStorageSystemService.chickenStorageGetLocale(),
            chickenStoragePushToken = chickenStoragePushToken.chickenStorageGetToken(),
            chickenStorageAfId = chickenStorageSystemService.chickenStorageGetAppsflyerId()
        )
        Log.d(ChickenStorageApplication.CHICKEN_STORAGE_MAIN_TAG, "Params for request: $params")
        return chickenStorageRepository.chickenStorageGetClient(params, conversion)
    }



}