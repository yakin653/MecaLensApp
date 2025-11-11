package network

import DataClass.ForgotPasswordRequest
import DataClass.ForgotPasswordResponse
import DataClass.LoginRequest
import DataClass.LoginResponse
import DataClass.RegisterRequest
import DataClass.RegisterResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {

    @POST("auth/login")
    fun login(@Body request: LoginRequest): Call<LoginResponse>

    @POST("auth/register")
    fun register(@Body request: RegisterRequest): Call<RegisterResponse>

    @POST("auth/forgot-password")
    fun forgotPassword(@Body request: ForgotPasswordRequest): Call<ForgotPasswordResponse>

    // Ou selon votre API NestJS
    @POST("auth/reset-password")
    fun resetPassword(@Body request: ForgotPasswordRequest): Call<ForgotPasswordResponse>
    @GET("auth/test-connection")
    fun testConnection(): Call<Map<String, Any>>
    data class ForgotPasswordRequest(val email: String)
    data class VerifyCodeRequest(val email: String, val code: String)
    data class ResetPasswordRequest(val email: String, val code: String, val newPassword: String)
    data class MessageResponse(val message: String)
}