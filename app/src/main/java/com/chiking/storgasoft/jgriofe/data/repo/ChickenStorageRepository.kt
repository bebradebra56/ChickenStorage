package com.chiking.storgasoft.jgriofe.data.repo

import android.util.Log
import com.chiking.storgasoft.jgriofe.domain.model.ChickenStorageEntity
import com.chiking.storgasoft.jgriofe.domain.model.ChikenStorageParam
import com.chiking.storgasoft.jgriofe.presentation.app.ChickenStorageApplication.Companion.CHICKEN_STORAGE_MAIN_TAG
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import okhttp3.OkHttpClient
import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.awaitResponse
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.create
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST

interface ChickenStorageApi {
    @Headers("Content-Type: application/json")
    @POST("config.php")
    fun chickenStorageGetClient(
        @Body jsonString: JsonObject,
    ): Call<ChickenStorageEntity>
}


private const val CHICKEN_STORAGE_MAIN = "https://pullsebreath.com/"
class ChickenStorageRepository {

    suspend fun chickenStorageGetClient(
        chikenStorageParam: ChikenStorageParam,
        chickenStorageConversion: MutableMap<String, Any>?
    ): ChickenStorageEntity? {
        val gson = Gson()
        val api = chickenStorageGetApi(CHICKEN_STORAGE_MAIN, null)

        val chickenStorageJsonObject = gson.toJsonTree(chikenStorageParam).asJsonObject
        chickenStorageConversion?.forEach { (key, value) ->
            val element: JsonElement = gson.toJsonTree(value)
            chickenStorageJsonObject.add(key, element)
        }
        return try {
            val chickenStorageRequest: Call<ChickenStorageEntity> = api.chickenStorageGetClient(
                jsonString = chickenStorageJsonObject,
            )
            val chickenStorageResult = chickenStorageRequest.awaitResponse()
            Log.d(CHICKEN_STORAGE_MAIN_TAG, "Retrofit: Result code: ${chickenStorageResult.code()}")
            if (chickenStorageResult.code() == 200) {
                Log.d(CHICKEN_STORAGE_MAIN_TAG, "Retrofit: Get request success")
                Log.d(CHICKEN_STORAGE_MAIN_TAG, "Retrofit: Code = ${chickenStorageResult.code()}")
                Log.d(CHICKEN_STORAGE_MAIN_TAG, "Retrofit: ${chickenStorageResult.body()}")
                chickenStorageResult.body()
            } else {
                null
            }
        } catch (e: java.lang.Exception) {
            Log.d(CHICKEN_STORAGE_MAIN_TAG, "Retrofit: Get request failed")
            Log.d(CHICKEN_STORAGE_MAIN_TAG, "Retrofit: ${e.message}")
            null
        }
    }


    private fun chickenStorageGetApi(url: String, client: OkHttpClient?) : ChickenStorageApi {
        val retrofit = Retrofit.Builder()
            .baseUrl(url)
            .client(client ?: OkHttpClient.Builder().build())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        return retrofit.create()
    }


}
