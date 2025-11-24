package com.chiking.storgasoft.jgriofe.presentation.pushhandler

import android.os.Bundle
import android.util.Log
import com.chiking.storgasoft.jgriofe.presentation.app.ChickenStorageApplication

class ChickenStoragePushHandler {
    fun chickenStorageHandlePush(extras: Bundle?) {
        Log.d(ChickenStorageApplication.CHICKEN_STORAGE_MAIN_TAG, "Extras from Push = ${extras?.keySet()}")
        if (extras != null) {
            val map = chickenStorageBundleToMap(extras)
            Log.d(ChickenStorageApplication.CHICKEN_STORAGE_MAIN_TAG, "Map from Push = $map")
            map?.let {
                if (map.containsKey("url")) {
                    ChickenStorageApplication.CHICKEN_STORAGE_FB_LI = map["url"]
                    Log.d(ChickenStorageApplication.CHICKEN_STORAGE_MAIN_TAG, "UrlFromActivity = $map")
                }
            }
        } else {
            Log.d(ChickenStorageApplication.CHICKEN_STORAGE_MAIN_TAG, "Push data no!")
        }
    }

    private fun chickenStorageBundleToMap(extras: Bundle): Map<String, String?>? {
        val map: MutableMap<String, String?> = HashMap()
        val ks = extras.keySet()
        val iterator: Iterator<String> = ks.iterator()
        while (iterator.hasNext()) {
            val key = iterator.next()
            map[key] = extras.getString(key)
        }
        return map
    }

}