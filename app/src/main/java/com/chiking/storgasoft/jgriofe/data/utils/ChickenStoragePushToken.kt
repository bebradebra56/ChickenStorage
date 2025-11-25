package com.chiking.storgasoft.jgriofe.data.utils

import android.util.Log
import com.chiking.storgasoft.jgriofe.presentation.app.ChickenStorageApplication
import com.google.firebase.messaging.FirebaseMessaging
import java.lang.Exception
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

class ChickenStoragePushToken {

    suspend fun chickenStorageGetToken(): String = suspendCoroutine { continuation ->
        try {
            FirebaseMessaging.getInstance().token.addOnCompleteListener {
                if (it.isSuccessful) {
                    continuation.resume(it.result ?: "")
                } else {
                    Log.d(ChickenStorageApplication.CHICKEN_STORAGE_MAIN_TAG, "Token error: ${it.exception}")
                    continuation.resume("null")
                }
            }
        } catch (e: Exception) {
            Log.d(ChickenStorageApplication.CHICKEN_STORAGE_MAIN_TAG, "FirebaseMessagingPushToken = null")
            continuation.resume("null")
        }
    }


}