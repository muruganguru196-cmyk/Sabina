package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.OrderEntity
import com.example.data.SabinaDatabase
import com.example.data.SabinaRepository
import com.example.model.CartItemDetail
import com.example.model.CheckoutFormState
import com.example.model.Coupon
import com.example.model.Product
import com.example.model.ResellerQuote
import com.example.model.SabinaCatalog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class SortOption(val label: String) {
    TRENDING("Trending"),
    PRICE_LOW("Price: Low–High"),
    PRICE_HIGH("Price: High–Low"),
    TOP_RATED("Top Rated"),
    BEST_MARGIN("Highest Margin")
}

enum class PriceFilter(val label: String) {
    ALL("All"),
    UNDER_500("Under ₹500"),
    MID("₹500–₹1,200"),
    PREMIUM("₹1,200+")
}

data class CartPricingSummary(
    val mrpTotal: Int = 0,
    val subtotal: Int = 0,
    val sabinaSavings: Int = 0,
    val coupon: Coupon? = null,
    val couponDiscount: Int = 0,
    val resellerMarginTotal: Int = 0,
    val finalPayable: Int = 0,
    val totalItemCount: Int = 0
)

class SabinaViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: SabinaRepository

    init {
        val db = SabinaDatabase.getInstance(application)
        repository = SabinaRepository(db.sabinaDao())
    }

    val cartItems: StateFlow<List<CartItemDetail>> = repository.cartItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val wishlistIds: StateFlow<Set<String>> = repository.wishlistIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val orders: StateFlow<List<OrderEntity>> = repository.orders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedQuotes: StateFlow<List<ResellerQuote>> = repository.savedQuotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val appliedCouponCode: StateFlow<String?> = repository.appliedCouponCode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val deliveryPincode: StateFlow<String> = repository.deliveryPincode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "400001")

    val cartSummary: StateFlow<CartPricingSummary> = combine(
        cartItems,
        appliedCouponCode
    ) { items, code ->
        val mrpTotal = items.sumOf { it.lineMrp }
        val subtotal = items.sumOf { it.lineCost }
        val coupon = code?.let { SabinaCatalog.getCouponByCode(it) }
        val discount = coupon?.computeDiscount(subtotal) ?: 0
        val marginTotal = items.sumOf { it.lineMargin }
        CartPricingSummary(
            mrpTotal = mrpTotal,
            subtotal = subtotal,
            sabinaSavings = (mrpTotal - subtotal).coerceAtLeast(0),
            coupon = if (discount > 0) coupon else null,
            couponDiscount = discount,
            resellerMarginTotal = marginTotal,
            finalPayable = (subtotal - discount + marginTotal).coerceAtLeast(0),
            totalItemCount = items.sumOf { it.quantity }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CartPricingSummary())

    // Filtering & search state
    private val _selectedCategoryId = MutableStateFlow("all")
    val selectedCategoryId: StateFlow<String> = _selectedCategoryId.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _recentSearches = MutableStateFlow(listOf("Kanjivaram", "Anarkali", "Kundan"))
    val recentSearches: StateFlow<List<String>> = _recentSearches.asStateFlow()

    private val _sortOption = MutableStateFlow(SortOption.TRENDING)
    val sortOption: StateFlow<SortOption> = _sortOption.asStateFlow()

    private val _priceFilter = MutableStateFlow(PriceFilter.ALL)
    val priceFilter: StateFlow<PriceFilter> = _priceFilter.asStateFlow()

    private val _couponFeedback = MutableStateFlow<Pair<Boolean, String>?>(null)
    val couponFeedback: StateFlow<Pair<Boolean, String>?> = _couponFeedback.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _checkoutForm = MutableStateFlow(CheckoutFormState())
    val checkoutForm: StateFlow<CheckoutFormState> = _checkoutForm.asStateFlow()

    private val _lastPlacedOrder = MutableStateFlow<OrderEntity?>(null)
    val lastPlacedOrder: StateFlow<OrderEntity?> = _lastPlacedOrder.asStateFlow()

    val filteredProducts: StateFlow<List<Product>> = combine(
        _selectedCategoryId,
        _sortOption,
        _priceFilter
    ) { categoryId, sort, price ->
        var list = if (categoryId == "all") {
            SabinaCatalog.products
        } else {
            SabinaCatalog.products.filter { it.categoryId == categoryId }
        }
        list = when (price) {
            PriceFilter.ALL -> list
            PriceFilter.UNDER_500 -> list.filter { it.price < 500 }
            PriceFilter.MID -> list.filter { it.price in 500..1200 }
            PriceFilter.PREMIUM -> list.filter { it.price > 1200 }
        }
        when (sort) {
            SortOption.TRENDING -> list
            SortOption.PRICE_LOW -> list.sortedBy { it.price }
            SortOption.PRICE_HIGH -> list.sortedByDescending { it.price }
            SortOption.TOP_RATED -> list.sortedByDescending { it.rating }
            SortOption.BEST_MARGIN -> list.sortedByDescending { it.suggestedMargin }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SabinaCatalog.products)

    val searchResults: StateFlow<List<Product>> = combine(_searchQuery) { (query) ->
        val q = query.trim().lowercase()
        if (q.isEmpty()) {
            SabinaCatalog.products
        } else if (q.contains("499") || q.contains("under")) {
            SabinaCatalog.products.filter { it.price <= 499 }
        } else {
            SabinaCatalog.products.filter {
                it.title.lowercase().contains(q) ||
                    it.categoryName.lowercase().contains(q) ||
                    it.fabricOrMaterial.lowercase().contains(q) ||
                    it.supplierCity.lowercase().contains(q) ||
                    (it.tag?.lowercase()?.contains(q) == true)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SabinaCatalog.products)

    fun selectCategory(categoryId: String) {
        _selectedCategoryId.value = categoryId
    }

    fun updateSort(option: SortOption) {
        _sortOption.value = option
    }

    fun updatePriceFilter(filter: PriceFilter) {
        _priceFilter.value = filter
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun commitRecentSearch(query: String) {
        val clean = query.trim()
        if (clean.length < 2) return
        _recentSearches.update { prev ->
            (listOf(clean) + prev.filterNot { it.equals(clean, ignoreCase = true) }).take(6)
        }
    }

    fun toggleWishlist(product: Product) {
        viewModelScope.launch {
            val currentlySaved = wishlistIds.value.contains(product.id)
            repository.toggleWishlist(product.id)
            _snackbarMessage.value = if (currentlySaved) {
                "Removed from Wishlist"
            } else {
                "Saved to Wishlist"
            }
        }
    }

    fun addToCart(product: Product, size: String = product.sizes.first(), marginPerUnit: Int = 0) {
        viewModelScope.launch {
            repository.addToCart(product.id, size, marginPerUnit)
            _snackbarMessage.value = if (marginPerUnit > 0) {
                "Added with ₹$marginPerUnit reseller margin"
            } else {
                "Added to Bag"
            }
        }
    }

    fun updateCartQuantity(item: CartItemDetail, newQty: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(item.productId, item.selectedSize, newQty)
        }
    }

    fun updateCartMargin(item: CartItemDetail, marginPerUnit: Int) {
        viewModelScope.launch {
            repository.updateCartMargin(item.productId, item.selectedSize, marginPerUnit)
        }
    }

    fun removeFromCart(item: CartItemDetail) {
        viewModelScope.launch {
            repository.removeFromCart(item.productId, item.selectedSize)
            _snackbarMessage.value = "Removed from Bag"
        }
    }

    fun applyCoupon(rawCode: String) {
        val code = rawCode.trim().uppercase()
        if (code.isEmpty()) {
            _couponFeedback.value = false to "Please enter a coupon code."
            return
        }
        val coupon = SabinaCatalog.getCouponByCode(code)
        if (coupon == null) {
            _couponFeedback.value = false to "Code \"$code\" not found. Try SABINA150 or FIRST20."
            return
        }
        val subtotal = cartItems.value.sumOf { it.lineCost }
        if (subtotal < coupon.minOrderAmount) {
            val need = coupon.minOrderAmount - subtotal
            _couponFeedback.value = false to "Add ₹$need more to unlock ${coupon.code}."
            return
        }
        val discount = coupon.computeDiscount(subtotal)
        viewModelScope.launch {
            repository.setCoupon(coupon.code, deliveryPincode.value)
            _couponFeedback.value = true to "${coupon.code} applied! You saved ₹$discount."
        }
    }

    fun removeCoupon() {
        viewModelScope.launch {
            repository.setCoupon(null, deliveryPincode.value)
            _couponFeedback.value = null
            _snackbarMessage.value = "Coupon removed"
        }
    }

    fun clearCouponFeedback() {
        _couponFeedback.value = null
    }

    fun updatePincode(pin: String) {
        if (pin.length == 6 && pin.all { it.isDigit() }) {
            viewModelScope.launch {
                repository.setPincode(pin, appliedCouponCode.value)
                _snackbarMessage.value = "Delivery updated to pincode $pin"
            }
        }
    }

    fun updateCheckoutForm(transform: (CheckoutFormState) -> CheckoutFormState) {
        _checkoutForm.update(transform)
    }

    fun placeOrder(onSuccess: (String) -> Unit) {
        val items = cartItems.value
        if (items.isEmpty()) return
        val summary = cartSummary.value
        val form = _checkoutForm.value
        viewModelScope.launch {
            val order = repository.placeOrder(
                items = items,
                couponCode = summary.coupon?.code,
                discountAmount = summary.couponDiscount,
                form = form
            )
            _lastPlacedOrder.value = order
            _couponFeedback.value = null
            onSuccess(order.orderId)
        }
    }

    fun clearLastPlacedOrder() {
        _lastPlacedOrder.value = null
    }

    fun advanceOrderStatus(order: OrderEntity) {
        if (order.statusStep >= 4) return
        viewModelScope.launch {
            repository.advanceOrderStatus(order.orderId, order.statusStep)
            _snackbarMessage.value = "Order ${order.orderId} status updated"
        }
    }

    fun saveResellerQuote(quote: ResellerQuote) {
        viewModelScope.launch {
            repository.saveResellerQuote(quote)
            _snackbarMessage.value = "Quote saved to Reseller History"
        }
    }

    fun deleteResellerQuote(id: Long) {
        viewModelScope.launch {
            repository.deleteQuote(id)
        }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }
}
