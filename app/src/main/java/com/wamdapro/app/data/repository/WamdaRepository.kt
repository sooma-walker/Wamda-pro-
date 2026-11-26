package com.wamdapro.app.data.repository

import com.google.gson.Gson
import com.wamdapro.app.core.auth.SessionManager
import com.wamdapro.app.core.network.WamdaApiService
import com.wamdapro.app.data.model.*
import retrofit2.Response

sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(val message: String, val code: Int = 0) : ApiResult<Nothing>()
}

class WamdaRepository(
    private val api: WamdaApiService,
    val sessionManager: SessionManager
) {
    private val gson = Gson()

    private suspend fun <T> safeCall(call: suspend () -> Response<T>): ApiResult<T> {
        return try {
            val resp = call()
            val body = resp.body()
            if (resp.isSuccessful && body != null) {
                ApiResult.Success(body)
            } else {
                val errRaw = resp.errorBody()?.string().orEmpty()
                val parsedErr = try {
                    gson.fromJson(errRaw, ApiBasicResponse::class.java)?.error
                } catch (_: Exception) {
                    null
                }
                if (resp.code() == 401) {
                    sessionManager.clearSession()
                }
                ApiResult.Error(
                    parsedErr ?: "تعذر إتمام الطلب حالياً (رمز ${resp.code()}).",
                    resp.code()
                )
            }
        } catch (e: Exception) {
            ApiResult.Error("تعذر الاتصال بخادم ومضة برو، تحقق من اتصال الإنترنت.")
        }
    }

    suspend fun fetchInit(): ApiResult<InitResponse> = safeCall { api.getInit() }

    suspend fun fetchLiveSync(): ApiResult<LiveSyncResponse> = safeCall { api.getLiveSync() }

    suspend fun loginWithEmail(email: String, password: String, rememberMe: Boolean): ApiResult<ApiBasicResponse> {
        val result = safeCall { api.emailLogin(EmailLoginRequest(email, password, rememberMe)) }
        if (result is ApiResult.Success && result.data.ok && !result.data.token.isNullOrBlank()) {
            sessionManager.saveToken(result.data.token)
        }
        return result
    }

    suspend fun sendEmailLoginOtp(email: String) = safeCall { api.sendEmailLoginOtp(EmailSendOtpRequest(email)) }

    suspend fun verifyEmailLoginOtp(email: String, code: String): ApiResult<ApiBasicResponse> {
        val result = safeCall { api.verifyEmailLoginOtp(EmailVerifyOtpRequest(email, code)) }
        if (result is ApiResult.Success && result.data.ok && !result.data.token.isNullOrBlank()) {
            sessionManager.saveToken(result.data.token)
        }
        return result
    }

    suspend fun sendTelegramOtp(telegramId: String) = safeCall { api.sendTelegramOtp(TelegramSendOtpRequest(telegramId)) }

    suspend fun verifyTelegramOtp(telegramId: String, code: String): ApiResult<ApiBasicResponse> {
        val result = safeCall { api.verifyTelegramOtp(TelegramVerifyOtpRequest(telegramId, code)) }
        if (result is ApiResult.Success && result.data.ok && !result.data.token.isNullOrBlank()) {
            sessionManager.saveToken(result.data.token)
        }
        return result
    }

    suspend fun registerStep1(name: String, email: String) =
        safeCall { api.registerStep1(RegisterStep1Request(name, email)) }

    suspend fun registerStep2(email: String, code: String) =
        safeCall { api.registerStep2(RegisterStep2Request(email, code)) }

    suspend fun registerComplete(
        email: String,
        password: String,
        referralCode: String,
        preferredCurrency: String
    ): ApiResult<ApiBasicResponse> {
        val result = safeCall {
            api.registerComplete(RegisterCompleteRequest(email, password, referralCode, preferredCurrency, true))
        }
        if (result is ApiResult.Success && result.data.ok && !result.data.token.isNullOrBlank()) {
            sessionManager.saveToken(result.data.token)
        }
        return result
    }

    suspend fun forgotPassword(email: String) = safeCall { api.forgotPassword(EmailSendOtpRequest(email)) }

    suspend fun resetPassword(email: String, code: String, newPassword: String) =
        safeCall { api.resetPassword(ResetPasswordRequest(email, code, newPassword)) }

    suspend fun logout() {
        try {
            api.logout()
        } catch (_: Exception) {
        } finally {
            sessionManager.clearSession()
        }
    }

    suspend fun updateProfile(name: String, whatsapp: String, country: String, preferredCurrency: String) =
        safeCall { api.updateProfile(UpdateProfileRequest(name, whatsapp, country, preferredCurrency)) }

    suspend fun changePassword(currentPassword: String, newPassword: String) =
        safeCall { api.changePassword(ChangePasswordRequest(currentPassword, newPassword)) }

    suspend fun verifyCoupon(code: String, subtotalUSD: Double, items: List<OrderItemRequest>) =
        safeCall { api.verifyCoupon(CouponVerifyRequest(code, subtotalUSD, items)) }

    suspend fun createOrder(req: CreateOrderRequest) = safeCall { api.createOrder(req) }

    suspend fun topupWallet(req: WalletTopupRequest) = safeCall { api.topupWallet(req) }

    suspend fun redeemPoints(currency: String) = safeCall { api.redeemPoints(RedeemPointsRequest(currency)) }

    suspend fun markNotificationRead(notifId: String) =
        safeCall { api.markNotificationRead(MarkNotifReadRequest(notifId)) }

    suspend fun saveNotificationPrefs(offers: Boolean, referrals: Boolean) =
        safeCall { api.saveNotificationPrefs(SaveNotifPrefsRequest(offers, referrals)) }

    suspend fun sendChatMessage(text: String, orderId: String?, imageBase64: String?) =
        safeCall { api.sendChatMessage(SendChatRequest(text, orderId, imageBase64)) }

    suspend fun addReview(productId: String, rating: Int, comment: String) =
        safeCall { api.addReview(AddReviewRequest(productId, rating, comment)) }

    suspend fun reportOrRefundOrder(orderId: String, type: String, reason: String) =
        safeCall { api.reportOrRefundOrder(OrderReportRequest(orderId, type, "general", reason)) }

    suspend fun createExchangeOrder(req: ExchangeCreateOrderRequest) =
        safeCall { api.createExchangeOrder(req) }
}
