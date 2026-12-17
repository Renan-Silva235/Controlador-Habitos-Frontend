package com.renansilva235.controlador_habitos.data.remote.retrofit

import com.renansilva235.controlador_habitos.data.remote.api.RefreshApi
import com.renansilva235.controlador_habitos.data.remote.dto.response.LoginResponse
import com.renansilva235.controlador_habitos.security.TokenStorage
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import okhttp3.MediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import java.io.IOException

class TokenAuthenticatorTest {

    private lateinit var tokenStorage: TokenStorage
    private lateinit var refreshApi: RefreshApi
    private lateinit var authenticator: TokenAuthenticator

    @Before
    fun setUp() {
        tokenStorage = mockk(relaxed = true)
        refreshApi = mockk()
        authenticator = TokenAuthenticator(tokenStorage, refreshApi)
    }

    private fun buildResponse(authHeader: String?, prior: Response? = null): Response {
        val requestBuilder = Request.Builder().url("http://localhost/habits")
        if (authHeader != null) requestBuilder.header("Authorization", authHeader)

        val responseBuilder = Response.Builder()
            .request(requestBuilder.build())
            .protocol(Protocol.HTTP_1_1)
            .code(401)
            .message("Unauthorized")
        if (prior != null) responseBuilder.priorResponse(prior)

        return responseBuilder.build()
    }

    private fun httpError(): HttpException {
        val errorBody = ResponseBody.create(MediaType.parse("application/json"), "ERROR")
        return HttpException(retrofit2.Response.error<LoginResponse>(401, errorBody))
    }

    @Test
    fun `authenticate when already retried should give up`() {
        val prior = buildResponse("Bearer old-access")
        val response = buildResponse("Bearer old-access", prior)

        val result = authenticator.authenticate(null, response)

        assertNull(result)
        coVerify(exactly = 0) { refreshApi.refresh(any()) }
    }

    @Test
    fun `authenticate with valid refresh token should save new tokens and retry with new access token`() {
        every { tokenStorage.getAccessToken() } returns "old-access"
        every { tokenStorage.getRefreshToken() } returns "old-refresh"
        coEvery { refreshApi.refresh(any()) } returns LoginResponse("new-access", "new-refresh")

        val result = authenticator.authenticate(null, buildResponse("Bearer old-access"))

        assertEquals("Bearer new-access", result?.header("Authorization"))
        verify(exactly = 1) { tokenStorage.saveTokens("new-access", "new-refresh") }
        coVerify(exactly = 1) { refreshApi.refresh(match { it.refreshToken == "old-refresh" }) }
    }

    @Test
    fun `authenticate when token was already renewed by another request should reuse it without refreshing`() {
        every { tokenStorage.getAccessToken() } returns "newer-access"

        val result = authenticator.authenticate(null, buildResponse("Bearer old-access"))

        assertEquals("Bearer newer-access", result?.header("Authorization"))
        coVerify(exactly = 0) { refreshApi.refresh(any()) }
    }

    @Test
    fun `authenticate without saved refresh token should give up without calling api`() {
        every { tokenStorage.getAccessToken() } returns "old-access"
        every { tokenStorage.getRefreshToken() } returns null

        val result = authenticator.authenticate(null, buildResponse("Bearer old-access"))

        assertNull(result)
        coVerify(exactly = 0) { refreshApi.refresh(any()) }
    }

    @Test
    fun `authenticate with http error on refresh should clear tokens and give up`() {
        every { tokenStorage.getAccessToken() } returns "old-access"
        every { tokenStorage.getRefreshToken() } returns "old-refresh"
        coEvery { refreshApi.refresh(any()) } throws httpError()

        val result = authenticator.authenticate(null, buildResponse("Bearer old-access"))

        assertNull(result)
        verify(exactly = 1) { tokenStorage.clear() }
    }

    @Test
    fun `authenticate with network error on refresh should give up and keep tokens`() {
        every { tokenStorage.getAccessToken() } returns "old-access"
        every { tokenStorage.getRefreshToken() } returns "old-refresh"
        coEvery { refreshApi.refresh(any()) } throws IOException()

        val result = authenticator.authenticate(null, buildResponse("Bearer old-access"))

        assertNull(result)
        verify(exactly = 0) { tokenStorage.clear() }
    }
}