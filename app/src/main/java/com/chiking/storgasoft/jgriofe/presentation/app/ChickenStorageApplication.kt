package com.chiking.storgasoft.jgriofe.presentation.app

import android.app.Application
import android.util.Log
import android.view.WindowManager
import com.appsflyer.AppsFlyerConversionListener
import com.appsflyer.AppsFlyerLib
import com.appsflyer.attribution.AppsFlyerRequestListener
import com.appsflyer.deeplink.DeepLink
import com.appsflyer.deeplink.DeepLinkListener
import com.appsflyer.deeplink.DeepLinkResult
import com.chiking.storgasoft.jgriofe.presentation.di.chickenStorageModule
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level
import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.awaitResponse
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.create
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Query


sealed interface ChickenStorageAppsFlyerState {
    data object ChickenStorageDefault : ChickenStorageAppsFlyerState
    data class ChickenStorageSuccess(val chickenStorageData: MutableMap<String, Any>?) :
        ChickenStorageAppsFlyerState

    data object ChickenStorageError : ChickenStorageAppsFlyerState
}

interface ChickenStorageAppsApi {
    @Headers("Content-Type: application/json")
    @GET(CHICKEN_STORAGE_LIN)
    fun chickenStorageGetClient(
        @Query("devkey") devkey: String,
        @Query("device_id") deviceId: String,
    ): Call<MutableMap<String, Any>?>
}

private const val CHICKEN_STORAGE_APP_DEV = "ox56q2YTpJcASKy2HcxQGQ"
private const val CHICKEN_STORAGE_LIN = "com.chiking.storgasoft"

class ChickenStorageApplication : Application() {
    private var chickenStorageIsResumed = false
    private var chickenStorageConversionTimeoutJob: Job? = null
    private var chickenStorageDeepLinkData: MutableMap<String, Any>? = null

    override fun onCreate() {
        super.onCreate()

        val appsflyer = AppsFlyerLib.getInstance()
        chickenStorageSetDebufLogger(appsflyer)
        chickenStorageMinTimeBetween(appsflyer)

        AppsFlyerLib.getInstance().subscribeForDeepLink(object : DeepLinkListener {
            override fun onDeepLinking(p0: DeepLinkResult) {
                when (p0.status) {
                    DeepLinkResult.Status.FOUND -> {
                        chickenStorageExtractDeepMap(p0.deepLink)
                        Log.d(CHICKEN_STORAGE_MAIN_TAG, "onDeepLinking found: ${p0.deepLink}")

                    }

                    DeepLinkResult.Status.NOT_FOUND -> {
                        Log.d(CHICKEN_STORAGE_MAIN_TAG, "onDeepLinking not found: ${p0.deepLink}")
                    }

                    DeepLinkResult.Status.ERROR -> {
                        Log.d(CHICKEN_STORAGE_MAIN_TAG, "onDeepLinking error: ${p0.error}")
                    }
                }
            }

        })


        appsflyer.init(
            CHICKEN_STORAGE_APP_DEV,
            object : AppsFlyerConversionListener {
                override fun onConversionDataSuccess(p0: MutableMap<String, Any>?) {
                    chickenStorageConversionTimeoutJob?.cancel()
                    Log.d(CHICKEN_STORAGE_MAIN_TAG, "onConversionDataSuccess: $p0")

                    val afStatus = p0?.get("af_status")?.toString() ?: "null"
                    if (afStatus == "Organic") {
                        CoroutineScope(Dispatchers.IO).launch {
                            try {
                                delay(5000)
                                val api = chickenStorageGetApi(
                                    "https://gcdsdk.appsflyer.com/install_data/v4.0/",
                                    null
                                )
                                val response = api.chickenStorageGetClient(
                                    devkey = CHICKEN_STORAGE_APP_DEV,
                                    deviceId = chickenStorageGetAppsflyerId()
                                ).awaitResponse()

                                val resp = response.body()
                                Log.d(CHICKEN_STORAGE_MAIN_TAG, "After 5s: $resp")
                                if (resp?.get("af_status") == "Organic" || resp?.get("af_status") == null) {
                                    chickenStorageResume(ChickenStorageAppsFlyerState.ChickenStorageError)
                                } else {
                                    chickenStorageResume(
                                        ChickenStorageAppsFlyerState.ChickenStorageSuccess(resp)
                                    )
                                }
                            } catch (d: Exception) {
                                Log.d(CHICKEN_STORAGE_MAIN_TAG, "Error: ${d.message}")
                                chickenStorageResume(ChickenStorageAppsFlyerState.ChickenStorageError)
                            }
                        }
                    } else {
                        chickenStorageResume(ChickenStorageAppsFlyerState.ChickenStorageSuccess(p0))
                    }
                }

                override fun onConversionDataFail(p0: String?) {
                    chickenStorageConversionTimeoutJob?.cancel()
                    Log.d(CHICKEN_STORAGE_MAIN_TAG, "onConversionDataFail: $p0")
                    chickenStorageResume(ChickenStorageAppsFlyerState.ChickenStorageError)
                }

                override fun onAppOpenAttribution(p0: MutableMap<String, String>?) {
                    Log.d(CHICKEN_STORAGE_MAIN_TAG, "onAppOpenAttribution")
                }

                override fun onAttributionFailure(p0: String?) {
                    Log.d(CHICKEN_STORAGE_MAIN_TAG, "onAttributionFailure: $p0")
                }
            },
            this
        )

        appsflyer.start(this, CHICKEN_STORAGE_APP_DEV, object :
            AppsFlyerRequestListener {
            override fun onSuccess() {
                Log.d(CHICKEN_STORAGE_MAIN_TAG, "AppsFlyer started")
            }

            override fun onError(p0: Int, p1: String) {
                Log.d(CHICKEN_STORAGE_MAIN_TAG, "AppsFlyer start error: $p0 - $p1")
            }
        })
        chickenStorageStartConversionTimeout()
        startKoin {
            androidLogger(Level.DEBUG)
            androidContext(this@ChickenStorageApplication)
            modules(
                listOf(
                    chickenStorageModule
                )
            )
        }
    }

    private fun chickenStorageExtractDeepMap(dl: DeepLink) {
        val map = mutableMapOf<String, Any>()
        dl.deepLinkValue?.let { map["deep_link_value"] = it }
        dl.mediaSource?.let { map["media_source"] = it }
        dl.campaign?.let { map["campaign"] = it }
        dl.campaignId?.let { map["campaign_id"] = it }
        dl.afSub1?.let { map["af_sub1"] = it }
        dl.afSub2?.let { map["af_sub2"] = it }
        dl.afSub3?.let { map["af_sub3"] = it }
        dl.afSub4?.let { map["af_sub4"] = it }
        dl.afSub5?.let { map["af_sub5"] = it }
        dl.matchType?.let { map["match_type"] = it }
        dl.clickHttpReferrer?.let { map["click_http_referrer"] = it }
        dl.getStringValue("timestamp")?.let { map["timestamp"] = it }
        dl.isDeferred?.let { map["is_deferred"] = it }
        for (i in 1..10) {
            val key = "deep_link_sub$i"
            dl.getStringValue(key)?.let {
                if (!map.containsKey(key)) {
                    map[key] = it
                }
            }
        }
        Log.d(CHICKEN_STORAGE_MAIN_TAG, "Extracted DeepLink data: $map")
        chickenStorageDeepLinkData = map
    }

    private fun chickenStorageStartConversionTimeout() {
        chickenStorageConversionTimeoutJob = CoroutineScope(Dispatchers.Main).launch {
            delay(30000)
            if (!chickenStorageIsResumed) {
                Log.d(CHICKEN_STORAGE_MAIN_TAG, "TIMEOUT: No conversion data received in 30s")
                chickenStorageResume(ChickenStorageAppsFlyerState.ChickenStorageError)
            }
        }
    }

    private fun chickenStorageResume(state: ChickenStorageAppsFlyerState) {
        chickenStorageConversionTimeoutJob?.cancel()
        if (state is ChickenStorageAppsFlyerState.ChickenStorageSuccess) {
            val convData = state.chickenStorageData ?: mutableMapOf()
            val deepData = chickenStorageDeepLinkData ?: mutableMapOf()
            val merged = mutableMapOf<String, Any>().apply {
                putAll(convData)
                for ((key, value) in deepData) {
                    if (!containsKey(key)) {
                        put(key, value)
                    }
                }
            }
            if (!chickenStorageIsResumed) {
                chickenStorageIsResumed = true
                chickenStorageConversionFlow.value = ChickenStorageAppsFlyerState.ChickenStorageSuccess(merged)
            }
        } else {
            if (!chickenStorageIsResumed) {
                chickenStorageIsResumed = true
                chickenStorageConversionFlow.value = state
            }
        }
    }

    private fun chickenStorageGetAppsflyerId(): String {
        val appsflyrid = AppsFlyerLib.getInstance().getAppsFlyerUID(this) ?: ""
        Log.d(CHICKEN_STORAGE_MAIN_TAG, "AppsFlyer: AppsFlyer Id = $appsflyrid")
        return appsflyrid
    }

    private fun chickenStorageSetDebufLogger(appsflyer: AppsFlyerLib) {
        appsflyer.setDebugLog(true)
    }

    private fun chickenStorageMinTimeBetween(appsflyer: AppsFlyerLib) {
        appsflyer.setMinTimeBetweenSessions(0)
    }

    private fun chickenStorageGetApi(url: String, client: OkHttpClient?): ChickenStorageAppsApi {
        val retrofit = Retrofit.Builder()
            .baseUrl(url)
            .client(client ?: OkHttpClient.Builder().build())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        return retrofit.create()
    }

    companion object {
        var chickenStorageInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN
        val chickenStorageConversionFlow: MutableStateFlow<ChickenStorageAppsFlyerState> = MutableStateFlow(
            ChickenStorageAppsFlyerState.ChickenStorageDefault
        )
        var CHICKEN_STORAGE_FB_LI: String? = null
        const val CHICKEN_STORAGE_MAIN_TAG = "ChickenStorageMainTag"
    }
}