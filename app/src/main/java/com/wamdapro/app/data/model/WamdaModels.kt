package com.wamdapro.app.data.model

import com.google.gson.annotations.SerializedName

data class ApiBasicResponse(
    val ok: Boolean = false,
    val message: String? = null,
    val error: String? = null,
    val token: String? = null,
    val isAdmin: Boolean = false
)

data class InitResponse(
    val ok: Boolean = false,
    val error: String? = null,
    val exchangeRate: Double = 2650.0,
    val offerSliderSeconds: Int = 5,
    val googleClientId: String = "",
    val publicStats: PublicStats? = null,
    val customPages: CustomPages? = null,
    val footerInfo: FooterInfo? = null,
    val rewardSettings: RewardSettings? = null,
    val categories: List<CategoryDto> = emptyList(),
    val products: List<ProductDto> = emptyList(),
    val paymentMethods: List<PaymentMethodDto> = emptyList(),
    val offers: List<OfferDto> = emptyList(),
    val user: UserProfileDto? = null,
    val orders: List<OrderDto> = emptyList(),
    val transactions: List<TransactionDto> = emptyList(),
    val reports: List<OrderReportDto> = emptyList(),
    val chats: List<SupportChatDto> = emptyList(),
    val exchangeData: ExchangeDataDto? = null
)

data class LiveSyncResponse(
    val ok: Boolean = false,
    val exchangeRate: Double = 2650.0,
    val user: UserProfileDto? = null,
    val orders: List<OrderDto> = emptyList(),
    val chats: List<SupportChatDto> = emptyList(),
    val reports: List<OrderReportDto> = emptyList(),
    val exchangeData: ExchangeDataDto? = null
)

data class PublicStats(
    val usersCount: Int = 0,
    val productsCount: Int = 0,
    val completedOrdersCount: Int = 0
)

data class CustomPages(
    val aboutStore: String = "",
    val terms: String = "",
    val privacy: String = ""
)

data class FooterInfo(
    val addressMain: String = "",
    val addressSub: String = "",
    val branches: String = "",
    val phone: String = "",
    val email: String = "",
    val telegram: String = ""
)

data class RewardSettings(
    val welcomePts: Double = 100.0,
    val welcomeEnabled: Boolean = true,
    val invitePts: Double = 10.0,
    val inviteEnabled: Boolean = true,
    val shopPtsPerOrder: Double = 5.0,
    val shopEnabled: Boolean = true,
    val ptValueSDG: Double = 5.0,
    val ptValueUSD: Double = 0.01
)

data class CategoryDto(
    val id: String = "",
    val title: String = "",
    val name: String = "",
    val icon: String = ""
)

data class ProductVariantDto(
    val id: String = "default",
    val name: String = "",
    val title: String = "",
    val label: String = "",
    val duration: String = "",
    val discountPercent: Double = 0.0,
    val originalPriceUSD: Double = 0.0,
    val originalPriceSDG: Double = 0.0,
    val priceUSD: Double = 0.0,
    val priceSDG: Double = 0.0,
    val deliveryType: String = "custom_account"
)

data class ProductReviewDto(
    val id: String = "",
    @SerializedName("user_name") val userName: String = "عميل",
    val rating: Int = 5,
    val comment: String = "",
    @SerializedName("created_at") val createdAt: String = ""
)

data class ProductDto(
    val id: String = "",
    val title: String = "",
    val name: String = "",
    val description: String = "",
    val usageInstructions: String = "",
    val duration: String = "",
    val warranty: String = "",
    val accountType: String = "",
    val category: String = "",
    val categoryId: String = "",
    val categoryName: String = "",
    val discountPercent: Double = 0.0,
    val originalPriceUSD: Double = 0.0,
    val originalPriceSDG: Double = 0.0,
    val priceUSD: Double = 0.0,
    val priceSDG: Double = 0.0,
    val variants: List<ProductVariantDto> = emptyList(),
    val requirements: List<String> = emptyList(),
    val deliveryType: String = "manual",
    val available: Boolean = true,
    val inStock: Boolean = true,
    val stockCount: Int = 0,
    val isLowStock: Boolean = false,
    val salesCount: Int = 0,
    val avgRating: Double = 5.0,
    val reviewsCount: Int = 0,
    val reviews: List<ProductReviewDto> = emptyList(),
    val image: String = ""
)

data class OfferDto(
    val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val description: String = "",
    val image: String = "",
    val productId: String? = null,
    val actionUrl: String? = null,
    val active: Boolean = true
)

data class PaymentMethodDto(
    val id: String = "",
    val key: String = "",
    val label: String = "",
    val name: String = "",
    val rawAccount: String = "",
    val account: String = "",
    val holder: String = "",
    val network: String = "",
    val instructions: String = "",
    val currency: String = "SDG",
    val active: Boolean = true
)

data class InvitedUserDto(
    val name: String = "",
    val date: String = "",
    val status: String = ""
)

data class NotifPrefsDto(
    val orders: Boolean = true,
    val exchange: Boolean = true,
    val wallet: Boolean = true,
    val offers: Boolean = true,
    val referrals: Boolean = true,
    val security: Boolean = true
)

data class NotificationDto(
    val id: String = "",
    val category: String = "orders",
    val title: String = "",
    val message: String = "",
    @SerializedName("order_id") val orderId: String? = null,
    @SerializedName("is_read") val isReadInt: Int = 0,
    val isRead: Boolean = false,
    @SerializedName("created_at") val createdAt: String = ""
) {
    val read: Boolean get() = isRead || isReadInt == 1
}

data class UserProfileDto(
    val id: String = "",
    val name: String = "",
    val username: String = "",
    val avatar: String = "",
    val email: String = "",
    val whatsapp: String = "",
    val country: String = "السودان",
    val preferredCurrency: String = "SDG",
    val telegramId: String? = null,
    val balanceSDG: Double = 0.0,
    val bonusBalanceSDG: Double = 0.0,
    val depositedBalanceSDG: Double = 0.0,
    val showWelcomeBonusPopup: Boolean = false,
    val balanceUSD: Double = 0.0,
    val points: Double = 0.0,
    val referralCode: String = "",
    val referralCount: Int = 0,
    val invitedUsers: List<InvitedUserDto> = emptyList(),
    val notifications: List<NotificationDto> = emptyList(),
    val notifPrefs: NotifPrefsDto = NotifPrefsDto(),
    val createdAt: String = "",
    val isAdmin: Boolean = false
)

data class OrderTimelineItem(
    val status: String = "",
    val note: String = "",
    val time: String = ""
)

data class OrderDto(
    val id: String = "",
    val userId: String? = null,
    val productId: String = "",
    val variantId: String? = null,
    val variantName: String? = null,
    val productName: String = "",
    val orderCategoryType: String = "product",
    val deliveryType: String? = null,
    val quantity: Int = 1,
    val currency: String = "SDG",
    val amount: Double = 0.0,
    val paymentMethod: String = "",
    val paymentStatus: String = "",
    val status: String = "pending",
    val deliveredSecret: String? = null,
    val handledByName: String? = null,
    val createdAt: String = "",
    val completedAt: String? = null,
    val timeline: List<OrderTimelineItem> = emptyList(),
    val inputs: Map<String, String>? = null
)

data class TransactionDto(
    val txId: String? = null,
    val orderId: String? = null,
    val type: String = "",
    val currency: String = "SDG",
    val amount: Double = 0.0,
    val balanceBefore: Double? = null,
    val balanceAfter: Double? = null,
    val desc: String? = null,
    val descr: String? = null,
    val hash: String? = null,
    val time: String = ""
)

data class OrderReportDto(
    val id: String = "",
    val type: String = "report",
    @SerializedName("order_id") val orderId: String = "",
    val reason: String = "",
    val status: String = "pending",
    @SerializedName("admin_reply") val adminReply: String? = null,
    @SerializedName("created_at") val createdAt: String = ""
)

data class ChatMessageDto(
    val id: String = "",
    val sender: String = "user",
    val senderName: String = "",
    val text: String = "",
    val image: String? = null,
    val orderId: String? = null,
    val time: String = ""
)

data class SupportChatDto(
    val id: String = "",
    @SerializedName("order_id") val orderId: String? = null,
    val status: String = "open",
    @SerializedName("updated_at") val updatedAt: String = "",
    val messages: List<ChatMessageDto> = emptyList()
)

// ==================== EXCHANGE (WAMDA P2P USDT) ====================
data class ExchangeConfigDto(
    val serviceEnabled: Boolean = true,
    val buyEnabled: Boolean = true,
    val sellEnabled: Boolean = true,
    val buyRateSDG: Double = 12500.0,
    val sellRateSDG: Double = 11500.0,
    val buyFeeSDG: Double = 0.0,
    val sellFeeSDG: Double = 0.0,
    val minBuyUSDT: Double = 5.0,
    val maxBuyUSDT: Double = 5000.0,
    val minSellUSDT: Double = 5.0,
    val maxSellUSDT: Double = 5000.0
)

data class ExchangePaymentMethodDto(
    val id: String = "",
    val name: String = "",
    @SerializedName("holder_name") val holderName: String = "",
    @SerializedName("account_number") val accountNumber: String = "",
    @SerializedName("phone_number") val phoneNumber: String? = null,
    val instructions: String? = null
)

data class ExchangePayoutFieldDto(
    val key: String = "",
    val label: String = "",
    val placeholder: String = "",
    val required: Boolean = true
)

data class ExchangePayoutMethodDto(
    val id: String = "",
    val name: String = "",
    val instructions: String? = null,
    @SerializedName("method_type") val methodType: String = "SDG",
    @SerializedName("receive_subtype") val receiveSubtype: String = "ADDRESS",
    val fields: List<ExchangePayoutFieldDto> = emptyList()
)

data class ExchangeNetworkDto(
    val id: String = "",
    val name: String = "",
    val symbol: String = "USDT",
    @SerializedName("wallet_address") val walletAddress: String = "",
    @SerializedName("memo_tag") val memoTag: String? = null,
    @SerializedName("min_amount") val minAmount: Double = 5.0,
    @SerializedName("network_fee") val networkFee: Double = 1.0,
    val instructions: String? = null,
    @SerializedName("warning_text") val warningText: String? = null
)

data class ExchangeOrderDto(
    val id: String = "",
    @SerializedName("order_type") val orderType: String = "BUY",
    @SerializedName("usdt_amount") val usdtAmount: Double = 0.0,
    @SerializedName("rate_sdg") val rateSdg: Double = 0.0,
    @SerializedName("net_sdg") val netSdg: Double = 0.0,
    @SerializedName("payment_method_name") val paymentMethodName: String? = null,
    @SerializedName("network_name") val networkName: String? = null,
    val status: String = "NEW",
    @SerializedName("admin_note") val adminNote: String? = null,
    @SerializedName("reject_reason") val rejectReason: String? = null,
    @SerializedName("created_at") val createdAt: String = ""
)

data class ExchangeDataDto(
    val config: ExchangeConfigDto = ExchangeConfigDto(),
    val paymentMethods: List<ExchangePaymentMethodDto> = emptyList(),
    val payoutMethods: List<ExchangePayoutMethodDto> = emptyList(),
    val networks: List<ExchangeNetworkDto> = emptyList(),
    val myOrders: List<ExchangeOrderDto> = emptyList()
)

// ==================== REQUEST BODIES ====================
data class EmailLoginRequest(
    val email: String,
    val password: String,
    val rememberMe: Boolean = true
)

data class EmailSendOtpRequest(val email: String)

data class EmailVerifyOtpRequest(val email: String, val code: String)

data class TelegramSendOtpRequest(val telegramId: String)

data class TelegramVerifyOtpRequest(val telegramId: String, val code: String)

data class RegisterStep1Request(val name: String, val email: String)

data class RegisterStep2Request(val email: String, val code: String)

data class RegisterCompleteRequest(
    val email: String,
    val password: String,
    val referralCode: String = "",
    val preferredCurrency: String = "SDG",
    val acceptedTerms: Boolean = true
)

data class ResetPasswordRequest(
    val email: String,
    val code: String,
    val newPassword: String
)

data class UpdateProfileRequest(
    val name: String,
    val whatsapp: String,
    val country: String,
    val preferredCurrency: String
)

data class ChangePasswordRequest(
    val currentPassword: String,
    val newPassword: String
)

data class CartItemLocal(
    val product: ProductDto,
    val variant: ProductVariantDto?,
    val quantity: Int = 1,
    val inputs: Map<String, String> = emptyMap()
) {
    val unitPriceSDG: Double get() = variant?.priceSDG ?: product.priceSDG
    val unitPriceUSD: Double get() = variant?.priceUSD ?: product.priceUSD
}

data class OrderItemRequest(
    val productId: String,
    val variantId: String? = null,
    val variantName: String? = null,
    val quantity: Int = 1,
    val inputs: Map<String, String> = emptyMap()
)

data class CreateOrderRequest(
    val items: List<OrderItemRequest>,
    val paymentMethod: String,
    val currency: String,
    val proofImageBase64: String? = null,
    val couponCode: String? = null
)

data class CreateOrderResponse(
    val ok: Boolean = false,
    val error: String? = null,
    val message: String? = null,
    val orders: List<OrderDto> = emptyList()
)

data class CouponVerifyRequest(
    val code: String,
    val subtotalUSD: Double,
    val items: List<OrderItemRequest>
)

data class CouponDto(
    val code: String = "",
    val percent: Double = 0.0
)

data class CouponVerifyResponse(
    val ok: Boolean = false,
    val coupon: CouponDto? = null,
    val message: String? = null,
    val error: String? = null
)

data class WalletTopupRequest(
    val amount: Double,
    val currency: String,
    val method: String,
    val proofImageBase64: String
)

data class RedeemPointsRequest(val currency: String)

data class MarkNotifReadRequest(val notifId: String)

data class SaveNotifPrefsRequest(
    val offers: Boolean,
    val referrals: Boolean
)

data class SendChatRequest(
    val text: String,
    val orderId: String? = null,
    val imageBase64: String? = null
)

data class AddReviewRequest(
    val productId: String,
    val rating: Int,
    val comment: String
)

data class OrderReportRequest(
    val orderId: String,
    val type: String,
    val issueCategory: String = "general",
    val reason: String
)

data class ExchangeCreateOrderRequest(
    val orderType: String,
    val usdtAmount: Double,
    val expectedRateSDG: Double,
    val paymentMethodId: String? = null,
    val networkId: String? = null,
    val receiveType: String? = null,
    val receiveDetails: Map<String, String> = emptyMap(),
    val incomingTxid: String? = null,
    val bankRef: String? = null,
    val customerNote: String? = null,
    val proofImageBase64: String? = null
)
