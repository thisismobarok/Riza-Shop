package com.example.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.CartItemEntity
import com.example.data.model.ProductEntity
import com.example.data.repository.RizaShopRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.net.URLEncoder

sealed interface SyncState {
    object Idle : SyncState
    object Loading : SyncState
    data class Success(val count: Int) : SyncState
    data class Error(val message: String) : SyncState
}

data class UserSession(
    val email: String,
    val username: String = "",
    val isGoogleLogin: Boolean = false
)

class RizaShopViewModel(private val repository: RizaShopRepository) : ViewModel() {

    // Filtering inputs
    val searchQuery = MutableStateFlow("")
    val selectedCategory = MutableStateFlow<String?>(null)

    // User session state
    val currentUser = MutableStateFlow<UserSession?>(null)

    // Sync state
    private val _syncState = MutableStateFlow<SyncState>(SyncState.Idle)
    val syncState: StateFlow<SyncState> = _syncState.asStateFlow()

    // Last sync timestamp
    private val _lastSyncedTime = MutableStateFlow<Long>(0)
    val lastSyncedTime: StateFlow<Long> = _lastSyncedTime.asStateFlow()

    // List of available categories
    val categories: StateFlow<List<String>> = repository.allCategories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Cart items
    val cartItems: StateFlow<List<CartItemEntity>> = repository.cartItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Total cart price
    val cartTotal: StateFlow<Double> = cartItems.map { items ->
        items.sumOf { it.price * it.quantity }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Combined filtered products
    val uiProductsState: StateFlow<List<ProductEntity>> = combine(
        repository.allProducts,
        selectedCategory,
        searchQuery
    ) { allProds, cat, query ->
        var filtered = allProds
        if (cat != null) {
            filtered = filtered.filter { it.primaryCategory.equals(cat, ignoreCase = true) }
        }
        if (query.isNotBlank()) {
            filtered = filtered.filter {
                it.name.contains(query, ignoreCase = true) ||
                it.description.contains(query, ignoreCase = true) ||
                it.shortDescription.contains(query, ignoreCase = true)
            }
        }
        filtered
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        // Automatically run initial sync when first created
        triggerSync()
    }

    fun triggerSync() {
        viewModelScope.launch {
            _syncState.value = SyncState.Loading
            val result = repository.syncProducts()
            result.onSuccess {
                val currentCount = repository.allProducts.firstOrNull()?.size ?: 0
                _syncState.value = SyncState.Success(currentCount)
                _lastSyncedTime.value = System.currentTimeMillis()
            }.onFailure { error ->
                _syncState.value = SyncState.Error(error.localizedMessage ?: "Unknown network error")
            }
        }
    }

    // ==========================================
    // User session management
    // ==========================================
    fun loadUserSession(context: Context) {
        val prefs = context.getSharedPreferences("rizashop_prefs", Context.MODE_PRIVATE)
        val email = prefs.getString("user_email", null)
        val username = prefs.getString("user_name", null)
        val isGoogle = prefs.getBoolean("user_is_google", false)
        if (email != null) {
            currentUser.value = UserSession(email = email, username = username ?: "", isGoogleLogin = isGoogle)
        }
    }

    fun saveUserSession(context: Context, email: String, username: String, isGoogle: Boolean = false) {
        val prefs = context.getSharedPreferences("rizashop_prefs", Context.MODE_PRIVATE)
        prefs.edit()
            .putString("user_email", email)
            .putString("user_name", username)
            .putBoolean("user_is_google", isGoogle)
            .apply()
        currentUser.value = UserSession(email = email, username = username, isGoogleLogin = isGoogle)
    }

    fun clearUserSession(context: Context) {
        val prefs = context.getSharedPreferences("rizashop_prefs", Context.MODE_PRIVATE)
        prefs.edit().clear().apply()
        currentUser.value = null
    }

    // ==========================================
    // Product list filtering
    // ==========================================
    fun setCategory(category: String?) {
        selectedCategory.value = category
    }

    fun setSearchQuery(query: String) {
        searchQuery.value = query
    }

    // ==========================================
    // Cart management
    // ==========================================
    fun addToCart(product: ProductEntity) {
        viewModelScope.launch {
            repository.addToCart(product)
        }
    }

    fun updateCartQuantity(productId: Int, quantity: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(productId, quantity)
        }
    }

    fun removeFromCart(productId: Int) {
        viewModelScope.launch {
            repository.removeFromCart(productId)
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            repository.clearCart()
        }
    }

    // ==========================================
    // Checkout & Order WhatsApp generation
    // ==========================================
    fun submitCheckout(
        context: Context,
        firstName: String,
        lastName: String,
        phone: String,
        email: String,
        streetAddress: String,
        apartment: String,
        city: String,
        postcode: String,
        paymentMethod: String,
        shippingCost: Double,
        orderNotes: String,
        onSuccess: () -> Unit
    ) {
        if (firstName.isBlank() || lastName.isBlank() || phone.isBlank() || streetAddress.isBlank() || city.isBlank()) {
            Toast.makeText(context, "Please complete all mandatory billing fields!", Toast.LENGTH_SHORT).show()
            return
        }

        val currentCart = cartItems.value
        if (currentCart.isEmpty()) {
            Toast.makeText(context, "Your cart is empty!", Toast.LENGTH_SHORT).show()
            return
        }

        val subtotal = cartTotal.value
        val grandTotal = subtotal + shippingCost

        // Formulate Order Bill message matching WooCommerce checkout style
        val sb = StringBuilder()
        sb.append("🛍️ *RIZA SHOP APP ORDER*\n")
        sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━\n\n")
        sb.append("👤 *BILLING DETAILS:*\n")
        sb.append("• Name: $firstName $lastName\n")
        sb.append("• Phone: $phone\n")
        if (email.isNotBlank()) {
            sb.append("• Email: $email\n")
        }
        sb.append("\n📍 *DELIVERY ADDRESS:*\n")
        sb.append("• Street: $streetAddress\n")
        if (apartment.isNotBlank()) {
            sb.append("• Flat/Apt/Suite: $apartment\n")
        }
        sb.append("• Town/City: $city\n")
        if (postcode.isNotBlank()) {
            sb.append("• Postcode/ZIP: $postcode\n")
        }
        if (orderNotes.isNotBlank()) {
            sb.append("\n📝 *ORDER NOTES:*\n• $orderNotes\n")
        }
        sb.append("\n📦 *ITEMS ORDERED:*\n")

        currentCart.forEachIndexed { index, item ->
            sb.append("${index + 1}. ${item.name}\n")
            sb.append("   Qty: ${item.quantity}   Price: ${item.currencySymbol}${String.format("%.0f", item.price)} each\n")
        }

        sb.append("\n💵 *FINANCIAL DETAILS:*\n")
        sb.append("• Subtotal: ৳${String.format("%.0f", subtotal)}\n")
        sb.append("• Shipping Fee: ৳${String.format("%.0f", shippingCost)}\n")
        sb.append("• Grand Total: ৳${String.format("%.0f", grandTotal)}\n")
        sb.append("• Payment Type: $paymentMethod\n")
        sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━\n\n")
        sb.append("Please confirm my order. Thank you! 🙏")

        try {
            val encodedMessage = URLEncoder.encode(sb.toString(), "UTF-8")
            // Rizashop WhatsApp number: +8801799208049
            val whatsAppNumber = "8801799208049"
            val uriStr = "https://api.whatsapp.com/send?phone=$whatsAppNumber&text=$encodedMessage"
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uriStr)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            onSuccess()
        } catch (e: Exception) {
            Toast.makeText(context, "Error launching WhatsApp: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }
}
