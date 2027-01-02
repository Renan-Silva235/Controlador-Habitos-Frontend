package com.renansilva235.controlador_habitos.viewModel.profile

import com.renansilva235.controlador_habitos.R
import com.renansilva235.controlador_habitos.data.remote.api.UserApi
import com.renansilva235.controlador_habitos.data.remote.dto.response.UserResponse
import com.renansilva235.controlador_habitos.utils.localization.StringValue
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okhttp3.ResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {

    private val userApi = mockk<UserApi>()
    private lateinit var viewModel: ProfileViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
        viewModel = ProfileViewModel(userApi)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadUser fills user on success`() = runTest {
        coEvery { userApi.me() } returns UserResponse("Renan Silva", "renan@email.com")

        viewModel.loadUser()
        advanceUntilIdle()

        assertEquals("Renan Silva", viewModel.user?.name)
        assertEquals("renan@email.com", viewModel.user?.email)
        assertEquals(StringValue.Empty, viewModel.loadError)
        assertFalse(viewModel.isLoading)
    }

    @Test
    fun `loadUser sets unknown error on http failure`() = runTest {
        val response = Response.error<UserResponse>(500, ResponseBody.create(null, ""))
        coEvery { userApi.me() } throws HttpException(response)

        viewModel.loadUser()
        advanceUntilIdle()

        assertNull(viewModel.user)
        assertEquals(
            R.string.unknown_error,
            (viewModel.loadError as StringValue.StringResource).resId
        )
        assertFalse(viewModel.isLoading)
    }

    @Test
    fun `loadUser sets network error on io failure`() = runTest {
        coEvery { userApi.me() } throws IOException()

        viewModel.loadUser()
        advanceUntilIdle()

        assertNull(viewModel.user)
        assertEquals(
            R.string.network_error,
            (viewModel.loadError as StringValue.StringResource).resId
        )
        assertFalse(viewModel.isLoading)
    }
}