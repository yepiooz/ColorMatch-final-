package com.efimov.colormatch.data.remote.api

import com.efimov.colormatch.data.remote.dto.GigaChatRequest
import com.efimov.colormatch.data.remote.dto.GigaChatResponse
import com.efimov.colormatch.data.remote.dto.GigaChatTokenResponse
import retrofit2.http.Body
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Url

/**
 * API интерфейс для GigaChat
 */
interface GigaChatApiService {
    
    /**
     * Получение токена доступа
     * @param authorization Basic auth (ClientID:ClientSecret base64)
     * @param scope GIGACHAT_API_PERS или GIGACHAT_API_CORP
     */
    @FormUrlEncoded
    @POST
    @Headers(
        "Content-Type: application/x-www-form-urlencoded",
        "Accept: application/json"
    )
    suspend fun getToken(
        @Url url: String = "https://ngw.devices.sberbank.ru:9443/api/v2/oauth",
        @Header("Authorization") authorization: String,
        @Header("RqUID") rqUid: String,
        @Field("scope") scope: String = "GIGACHAT_API_PERS"
    ): GigaChatTokenResponse

    /**
     * Генерация текста через GigaChat
     */
    @POST("api/v1/chat/completions")
    suspend fun generateContent(
        @Header("Authorization") authorization: String, // Bearer <token>
        @Body request: GigaChatRequest
    ): GigaChatResponse
    
    companion object {
        const val BASE_URL = "https://gigachat.devices.sberbank.ru/"
        const val AUTH_URL = "https://ngw.devices.sberbank.ru:9443/api/v2/oauth"
    }
}
