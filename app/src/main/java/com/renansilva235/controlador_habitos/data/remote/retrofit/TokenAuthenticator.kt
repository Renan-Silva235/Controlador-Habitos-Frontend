package com.renansilva235.controlador_habitos.data.remote.retrofit

import com.renansilva235.controlador_habitos.data.remote.api.RefreshApi
import com.renansilva235.controlador_habitos.data.remote.dto.request.RefreshTokenRequest
import com.renansilva235.controlador_habitos.security.TokenStorage
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import retrofit2.HttpException
import java.io.IOException

class TokenAuthenticator(
    private val tokenStorage: TokenStorage,
    private val refreshApi: RefreshApi = RefreshApi.instance
) : Authenticator {

    @Synchronized
    override fun authenticate(route: Route?, response: Response): Request? {
        // se já tentou renovar e continuou dando 401, desiste
        if (responseCount(response) >= 2) return null

        val currentAccessToken = tokenStorage.getAccessToken()
        val requestAccessToken = response.request().header("Authorization")?.removePrefix("Bearer ")


        if (currentAccessToken != null && requestAccessToken != currentAccessToken) {
            return buildRequest(response, currentAccessToken)
        }

        val refreshToken = tokenStorage.getRefreshToken() ?: return null

        return try {
            val newTokens = runBlocking {
                refreshApi.refresh(RefreshTokenRequest(refreshToken))
            }
            tokenStorage.saveTokens(newTokens.accessToken, newTokens.refreshToken)
            buildRequest(response, newTokens.accessToken)
        } catch (error: HttpException) {
            tokenStorage.clear()
            null
        } catch (error: IOException) {
            null
        }
    }

    private fun buildRequest(response: Response, accessToken: String): Request {
        return response.request().newBuilder()
            .header("Authorization", "Bearer $accessToken")
            .build()
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse()
        while (prior != null) {
            count++
            prior = prior.priorResponse()
        }
        return count
    }
}