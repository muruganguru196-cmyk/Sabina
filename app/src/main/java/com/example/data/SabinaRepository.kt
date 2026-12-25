package com.example.data

import com.example.model.CartItemDetail
import com.example.model.CheckoutFormState
import com.example.model.ResellerQuote
import com.example.model.SabinaCatalog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.random.Random

class SabinaRepository(private val dao: SabinaDao) {

    val cartItems: Flow<List<CartItemDetail>> = dao.observeCartItems().map { entities ->
        entities.mapNotNull { entity ->
            val product = SabinaCatalog.getProductById(entity.productId) ?: return@mapNotNull null
            CartItemDetail(
                productId = entity.productId,
                product = product,
                selectedSize = entity.selectedSize,
                quantity = entity.quantity,
                resellerMarginPerUnit = entity.resellerMarginPerUnit
            )
        }
    }

    val wishlistIds: Flow<Set<String>> = dao.observeWishlist().map { list ->
        list.map { it.productId }.toSet()
    }

    val orders: Flow<List<OrderEntity>> = dao.observeOrders()

    val savedQuotes: Flow<List<ResellerQuote>> = dao.observeQuotes().map { list ->
        list.map {
            ResellerQuote(
                id = it.id,
                title = it.title,
                wholesalePrice = it.wholesalePrice,
                marginAmount = it.marginAmount,
                quantity = it.quantity,
                shippingFee = it.shippingFee,
                codFee = it.codFee,
                gstPercent = it.gstPercent,
                couponDiscount = it.couponDiscount,
                customerUnitTotal = it.customerUnitTotal,
                netProfitTotal = it.netProfitTotal,
                createdAt = it.createdAt
            )
        }
    }

    val appliedCouponCode: Flow<String?> = dao.observePrefs().map { it?.appliedCouponCode }
    val deliveryPincode: Flow<String> = dao.observePrefs().map { it?.deliveryPincode ?: "400001" }

    fun observeOrder(orderId: String): Flow<OrderEntity?> = dao.observeOrderById(orderId)

    suspend fun toggleWishlist(productId: String) {
        if (dao.isWishlisted(productId)) {
            dao.removeWishlist(productId)
        } else {
            dao.addWishlist(WishlistItemEntity(productId))
        }
    }

    suspend fun addToCart(productId: String, size: String, marginPerUnit: Int = 0) {
        val key = "${productId}__${size}"
        val existing = dao.getCartItemByKey(key)
        if (existing != null) {
            dao.upsertCartItem(
                existing.copy(
                    quantity = (existing.quantity + 1).coerceAtMost(10),
                    resellerMarginPerUnit = if (marginPerUnit > 0) marginPerUnit else existing.resellerMarginPerUnit
                )
            )
        } else {
            dao.upsertCartItem(
                CartItemEntity(
                    key = key,
                    productId = productId,
                    selectedSize = size,
                    quantity = 1,
                    resellerMarginPerUnit = marginPerUnit.coerceAtLeast(0)
                )
            )
        }
    }

    suspend fun updateCartQuantity(productId: String, size: String, newQty: Int) {
        val key = "${productId}__${size}"
        if (newQty <= 0) {
            dao.deleteCartItem(key)
            return
        }
        val existing = dao.getCartItemByKey(key) ?: return
        dao.upsertCartItem(existing.copy(quantity = newQty.coerceAtMost(10)))
    }

    suspend fun updateCartMargin(productId: String, size: String, marginPerUnit: Int) {
        val key = "${productId}__${size}"
        val existing = dao.getCartItemByKey(key) ?: return
        dao.upsertCartItem(existing.copy(resellerMarginPerUnit = marginPerUnit.coerceAtLeast(0)))
    }

    suspend fun removeFromCart(productId: String, size: String) {
        dao.deleteCartItem("${productId}__${size}")
    }

    suspend fun setCoupon(code: String?, currentPincode: String) {
        dao.savePrefs(StorePrefsEntity(id = 1, appliedCouponCode = code, deliveryPincode = currentPincode))
    }

    suspend fun setPincode(pincode: String, currentCoupon: String?) {
        dao.savePrefs(StorePrefsEntity(id = 1, appliedCouponCode = currentCoupon, deliveryPincode = pincode))
    }

    suspend fun placeOrder(
        items: List<CartItemDetail>,
        couponCode: String?,
        discountAmount: Int,
        form: CheckoutFormState
    ): OrderEntity {
        val orderNum = 1000 + Random.nextInt(8999)
        val orderId = "SAB-$orderNum"
        val subtotal = items.sumOf { it.lineCost }
        val resellerMargin = if (form.isResellerOrder || items.any { it.resellerMarginPerUnit > 0 }) {
            items.sumOf { it.lineMargin }
        } else {
            0
        }
        val total = (subtotal - discountAmount + resellerMargin).coerceAtLeast(0)
        val summary = if (items.size == 1) {
            "${items.first().quantity}× ${items.first().product.title}"
        } else {
            "${items.first().product.title} + ${items.size - 1} more item${if (items.size > 2) "s" else ""}"
        }
        val order = OrderEntity(
            orderId = orderId,
            placedAtMillis = System.currentTimeMillis(),
            itemsSummary = summary,
            itemCount = items.sumOf { it.quantity },
            subtotal = subtotal,
            couponCode = couponCode,
            discountAmount = discountAmount,
            resellerMarginTotal = resellerMargin,
            grandTotal = total,
            paymentMethod = form.paymentMethod,
            customerName = form.fullName.trim(),
            customerPhone = form.phone.trim(),
            addressLine = form.addressLine.trim(),
            city = form.city.trim(),
            state = form.state,
            pincode = form.pincode.trim(),
            statusStep = 0,
            isResellerOrder = form.isResellerOrder || resellerMargin > 0,
            heroImageRes = items.first().product.imageRes
        )
        dao.insertOrder(order)
        dao.clearCart()
        dao.savePrefs(StorePrefsEntity(id = 1, appliedCouponCode = null, deliveryPincode = form.pincode.trim().ifEmpty { "400001" }))
        return order
    }

    suspend fun advanceOrderStatus(orderId: String, currentStep: Int) {
        val next = (currentStep + 1).coerceAtMost(4)
        dao.updateOrderStatus(orderId, next)
    }

    suspend fun saveResellerQuote(quote: ResellerQuote) {
        dao.insertQuote(
            ResellerQuoteEntity(
                title = quote.title,
                wholesalePrice = quote.wholesalePrice,
                marginAmount = quote.marginAmount,
                quantity = quote.quantity,
                shippingFee = quote.shippingFee,
                codFee = quote.codFee,
                gstPercent = quote.gstPercent,
                couponDiscount = quote.couponDiscount,
                customerUnitTotal = quote.customerUnitTotal,
                netProfitTotal = quote.netProfitTotal
            )
        )
    }

    suspend fun deleteQuote(id: Long) {
        dao.deleteQuote(id)
    }
}
