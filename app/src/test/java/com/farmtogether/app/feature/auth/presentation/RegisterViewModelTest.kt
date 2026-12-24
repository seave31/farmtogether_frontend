package com.farmtogether.app.feature.auth.presentation

import com.farmtogether.app.core.network.ApiError
import com.farmtogether.app.core.network.ApiResult
import com.farmtogether.app.feature.auth.domain.model.User
import com.farmtogether.app.feature.auth.domain.repository.AuthRepository
import com.farmtogether.app.feature.auth.presentation.register.RegisterStep
import com.farmtogether.app.feature.auth.presentation.register.RegisterViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RegisterViewModelTest
{
    private val repository = FakeAuthRepository()
    private val viewModel by lazy { RegisterViewModel(repository) }

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `the first step must be valid before the password step`()
    {
        viewModel.continueToPassword()
        assertEquals(RegisterStep.DETAILS, viewModel.state.value.step)
        assertNotNull(viewModel.state.value.phoneError)

        fillDetails()
        viewModel.continueToPassword()
        assertEquals(RegisterStep.PASSWORD, viewModel.state.value.step)
    }

    @Test
    fun `password problems stay on the password step and send nothing`()
    {
        fillDetails()
        viewModel.continueToPassword()
        viewModel.onPasswordChange("short")
        viewModel.register()

        with(viewModel.state.value) {
            assertEquals(RegisterStep.PASSWORD, step)
            assertTrue(passwordError != null && confirmPasswordError != null && termsError != null)
        }
        assertEquals(0, repository.registerCalls)
    }

    @Test
    fun `a complete form registers`()
    {
        fillEverything()
        viewModel.register()

        assertTrue(viewModel.state.value.isRegistered)
        assertEquals("+85512345678", repository.registeredPhone)
    }

    @Test
    fun `a phone number that is taken leads back to the first step`()
    {
        repository.result = ApiResult.Error(
            409, ApiError(ApiError.PHONE_TAKEN, fields = mapOf("phone" to "Already registered"))
        )
        fillEverything()
        viewModel.register()

        with(viewModel.state.value) {
            assertEquals(RegisterStep.DETAILS, step)
            assertNotNull(phoneError)
            assertFalse(isLoading)
        }
    }

    private fun fillDetails()
    {
        viewModel.onFullNameChange("Sok Dara")
        viewModel.onPhoneChange("012 345 678")
    }

    private fun fillEverything()
    {
        fillDetails()
        viewModel.continueToPassword()
        viewModel.onPasswordChange("password123")
        viewModel.onConfirmPasswordChange("password123")
        viewModel.onAgreedToTermsChange(true)
    }

    private class FakeAuthRepository: AuthRepository
    {
        var result: ApiResult<User> = ApiResult.Success(User("1", "Sok Dara", "+85512345678"))
        var registerCalls = 0
        var registeredPhone: String? = null

        override val currentUser = MutableStateFlow<User?>(null)
        override suspend fun login(phone: String, password: String) = result
        override suspend fun refreshUser() = result
        override suspend fun logout() = Unit

        override suspend fun register(
            fullName: String, phone: String, password: String, email: String?, language: String,
        ): ApiResult<User>
        {
            registerCalls++
            registeredPhone = phone
            return result
        }
    }
}
