package com.chiking.storgasoft.jgriofe.domain.model

import com.google.gson.annotations.SerializedName


private const val CHICKEN_STORAGE_A = "com.chiking.storgasoft"
private const val CHICKEN_STORAGE_B = "chickenstorage-3e4fd"
data class ChikenStorageParam (
    @SerializedName("af_id")
    val chickenStorageAfId: String,
    @SerializedName("bundle_id")
    val chickenStorageBundleId: String = CHICKEN_STORAGE_A,
    @SerializedName("os")
    val chickenStorageOs: String = "Android",
    @SerializedName("store_id")
    val chickenStorageStoreId: String = CHICKEN_STORAGE_A,
    @SerializedName("locale")
    val chickenStorageLocale: String,
    @SerializedName("push_token")
    val chickenStoragePushToken: String,
    @SerializedName("firebase_project_id")
    val chickenStorageFirebaseProjectId: String = CHICKEN_STORAGE_B,

    )