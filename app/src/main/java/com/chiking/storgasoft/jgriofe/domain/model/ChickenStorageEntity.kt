package com.chiking.storgasoft.jgriofe.domain.model

import com.google.gson.annotations.SerializedName


data class ChickenStorageEntity (
    @SerializedName("ok")
    val chickenStorageOk: String,
    @SerializedName("url")
    val chickenStorageUrl: String,
    @SerializedName("expires")
    val chickenStorageExpires: Long,
)