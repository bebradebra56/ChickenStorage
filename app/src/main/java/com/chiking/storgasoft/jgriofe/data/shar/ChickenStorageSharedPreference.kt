package com.chiking.storgasoft.jgriofe.data.shar

import android.content.Context
import androidx.core.content.edit

class ChickenStorageSharedPreference(context: Context) {
    private val chickenStoragePrefs = context.getSharedPreferences("chickenStorageSharedPrefsAb", Context.MODE_PRIVATE)

    var chickenStorageSavedUrl: String
        get() = chickenStoragePrefs.getString(CHICKEN_STORAGE_SAVED_URL, "") ?: ""
        set(value) = chickenStoragePrefs.edit { putString(CHICKEN_STORAGE_SAVED_URL, value) }

    var chickenStorageExpired : Long
        get() = chickenStoragePrefs.getLong(CHICKEN_STORAGE_EXPIRED, 0L)
        set(value) = chickenStoragePrefs.edit { putLong(CHICKEN_STORAGE_EXPIRED, value) }

    var chickenStorageAppState: Int
        get() = chickenStoragePrefs.getInt(CHICKEN_STORAGE_APPLICATION_STATE, 0)
        set(value) = chickenStoragePrefs.edit { putInt(CHICKEN_STORAGE_APPLICATION_STATE, value) }

    var chickenStorageNotificationRequest: Long
        get() = chickenStoragePrefs.getLong(CHICKEN_STORAGE_NOTIFICAITON_REQUEST, 0L)
        set(value) = chickenStoragePrefs.edit { putLong(CHICKEN_STORAGE_NOTIFICAITON_REQUEST, value) }

    var chickenStorageNotificationRequestedBefore: Boolean
        get() = chickenStoragePrefs.getBoolean(CHICKEN_STORAGE_NOTIFICATION_REQUEST_BEFORE, false)
        set(value) = chickenStoragePrefs.edit { putBoolean(
            CHICKEN_STORAGE_NOTIFICATION_REQUEST_BEFORE, value) }

    companion object {
        private const val CHICKEN_STORAGE_SAVED_URL = "chickenStorageSavedUrl"
        private const val CHICKEN_STORAGE_EXPIRED = "chickenStorageExpired"
        private const val CHICKEN_STORAGE_APPLICATION_STATE = "chickenStorageApplicationState"
        private const val CHICKEN_STORAGE_NOTIFICAITON_REQUEST = "chickenStorageNotificationRequest"
        private const val CHICKEN_STORAGE_NOTIFICATION_REQUEST_BEFORE = "chickenStorageNotificationRequestedBefore"
    }
}