package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.api.GeminiClient
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

data class CartItemWithProduct(
    val cartItem: CartItem,
    val product: SpiceProduct
)

data class ChatMessage(
    val isUser: Boolean,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

class SpiceViewModel(private val repository: SpiceRepository) : ViewModel() {

    init {
        viewModelScope.launch {
            repository.prepopulateIfEmpty()
        }
    }

    // Spices
    val spices: StateFlow<List<SpiceProduct>> = repository.allSpices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Recipes
    val recipes: StateFlow<List<SpiceRecipe>> = repository.allRecipes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Wishlist Product IDs
    val wishlistIds: StateFlow<Set<String>> = repository.wishlistItems
        .map { list -> list.map { it.productId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    // Cart combined with SpiceProduct
    val cartWithProducts: StateFlow<List<CartItemWithProduct>> = combine(
        repository.cartItems,
        repository.allSpices
    ) { cartItems, spicesList ->
        cartItems.mapNotNull { cartItem ->
            val product = spicesList.find { it.id == cartItem.productId }
            if (product != null) {
                CartItemWithProduct(cartItem = cartItem, product = product)
            } else {
                null
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Completed Orders
    val orders: StateFlow<List<OrderItem>> = repository.allOrders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // User reward states
    private val _userPoints = MutableStateFlow(1250)
    val userPoints = _userPoints.asStateFlow()

    // Active discount code applied
    private val _appliedDiscountCode = MutableStateFlow<String?>(null)
    val appliedDiscountCode = _appliedDiscountCode.asStateFlow()

    private val _appliedDiscountPct = MutableStateFlow(0.0)
    val appliedDiscountPct = _appliedDiscountPct.asStateFlow()

    // Chat states
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                isUser = false,
                text = "🌿 Sapaan hangat dari Rempah Nusantara! ✨ Saya adalah asisten kuliner Rempah AI Anda. Saya siap merekomendasikan rempah autentik, cara penyimpanan bumbu, menjelaskan khasiat tradisional jamu, atau membantu menuangkan resep lezat! Ada yang bisa saya bantu hari ini? 🌶️✨"
            )
        )
    )
    val chatMessages = _chatMessages.asStateFlow()

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading = _isChatLoading.asStateFlow()

    // Search query
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    // Selected Category Filter
    private val _selectedCategory = MutableStateFlow("Semua")
    val selectedCategory = _selectedCategory.asStateFlow()

    // Wishlist Toggle
    fun toggleWishlist(productId: String) {
        viewModelScope.launch {
            repository.toggleWishlist(productId)
        }
    }

    // Add to Cart with weighting
    fun addToCart(productId: String, weightGrams: Int, qty: Int) {
        viewModelScope.launch {
            repository.addToCart(productId, weightGrams, qty)
        }
    }

    // Edit Cart quantity
    fun updateCartQty(cartId: Int, qty: Int) {
        viewModelScope.launch {
            repository.updateCartQty(cartId, qty)
        }
    }

    fun removeFromCart(cartId: Int) {
        viewModelScope.launch {
            repository.removeFromCart(cartId)
        }
    }

    // Promo code validation
    fun applyCoupon(code: String): Boolean {
        val ucode = code.uppercase().trim()
        return if (ucode == "REMPAH10" || ucode == "PESONA10") {
            _appliedDiscountCode.value = ucode
            _appliedDiscountPct.value = 10.0
            true
        } else if (ucode == "BUMBU20" || ucode == "Premium20") {
            _appliedDiscountCode.value = ucode
            _appliedDiscountPct.value = 20.0
            true
        } else {
            false
        }
    }

    fun clearCoupon() {
        _appliedDiscountCode.value = null
        _appliedDiscountPct.value = 0.0
    }

    // 1-Click Buy recipe ingredients
    fun purchaseRecipeIngredients(recipe: SpiceRecipe) {
        viewModelScope.launch {
            // Summary format of recipe: id:weight||id:weight
            val pairs = recipe.ingredientsSummary.split("||")
            for (pair in pairs) {
                val tokens = pair.split(":")
                if (tokens.size == 2) {
                    val pId = tokens[0]
                    val weight = tokens[1].toIntOrNull() ?: 100
                    repository.addToCart(productId = pId, weightGrams = weight, quantity = 1)
                }
            }
        }
    }

    // Checkout process
    fun checkout(courierName: String, paymentMethod: String, address: String) {
        viewModelScope.launch {
            val itemsList = cartWithProducts.value
            if (itemsList.isEmpty()) return@launch

            var subTotal = 0.0
            val summaryStringBuilder = StringBuilder()

            for (item in itemsList) {
                val weight = item.cartItem.weightOptionGrams
                val price = if (weight >= 1000) {
                    (weight / 1000.0) * item.product.pricePerKg
                } else {
                    (weight / 100.0) * item.product.pricePer100g
                }
                val itemCost = price * item.cartItem.quantity
                subTotal += itemCost

                summaryStringBuilder.append("${item.product.name} (${weight}g) x${item.cartItem.quantity} || ")

                // Subtract from local stock and update
                val updatedStock = (item.product.stockGrams - (weight * item.cartItem.quantity)).coerceAtLeast(0.0)
                repository.updateSpice(item.product.copy(stockGrams = updatedStock))
            }

            val rawSummary = summaryStringBuilder.toString().removeSuffix(" || ")
            val discountValue = subTotal * (_appliedDiscountPct.value / 100.0)
            val netTotal = (subTotal - discountValue + 15000.0).coerceAtLeast(0.0) // 15k flat shipping rate

            val orderId = "RN-${System.currentTimeMillis().toString().takeLast(6)}"

            repository.createOrder(
                orderId = orderId,
                itemsSummary = rawSummary,
                totalPrice = netTotal,
                courier = "$courierName (Reguler)",
                discountName = _appliedDiscountCode.value,
                discountValue = discountValue
            )

            // Add rewards points: 1 point for every Rp 1.000 spent
            val pointsEarned = (netTotal / 1000).toInt()
            _userPoints.value = _userPoints.value + pointsEarned

            // reset promo
            clearCoupon()
        }
    }

    // Simulate supplier order progress
    fun advanceOrderStatus(orderId: String, nextStatus: String) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, nextStatus)
        }
    }

    // Supplier inventory management actions
    fun addSupplierProduct(
        name: String,
        latinName: String,
        category: String,
        origin: String,
        benefits: String,
        pricePer100g: Double,
        pricePerKg: Double,
        stockGrams: Double,
        isOrganic: Boolean,
        description: String
    ) {
        viewModelScope.launch {
            val customId = "custom_${name.lowercase().replace(" ", "_")}_${System.currentTimeMillis().toString().takeLast(4)}"
            val dummySpice = SpiceProduct(
                id = customId,
                name = name,
                latinName = latinName,
                category = category,
                origin = origin,
                benefits = benefits,
                pricePer100g = pricePer100g,
                pricePerKg = pricePerKg,
                stockGrams = stockGrams,
                rating = 4.5f,
                isOrganic = isOrganic,
                description = description,
                localImageName = "bumbu"
            )
            repository.addSpice(dummySpice)
        }
    }

    fun updateSupplierProductStock(productId: String, newStockGrams: Double) {
        viewModelScope.launch {
            val existing = repository.getSpiceById(productId)
            if (existing != null) {
                repository.updateSpice(existing.copy(stockGrams = newStockGrams))
            }
        }
    }

    fun deleteSupplierProduct(product: SpiceProduct) {
        viewModelScope.launch {
            repository.deleteSpice(product)
        }
    }

    // Set Search Query
    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    // Set Filter Category
    fun setCategoryFilter(category: String) {
        _selectedCategory.value = category
    }

    // Send AI assistant chat message
    fun sendChatPrompt(prompt: String) {
        val userMsg = ChatMessage(isUser = true, text = prompt)
        _chatMessages.update { it + userMsg }
        _isChatLoading.value = true

        viewModelScope.launch {
            val activeCatalog = spices.value.joinToString("\n- ") {
                "${it.name} (${it.latinName}). Asal: ${it.origin}, Harga: Rp ${it.pricePer100g}/100g, Rp ${it.pricePerKg}/kg. Stok: ${it.stockGrams}g. Manfaat: ${it.benefits}"
            }

            val systemInstruction = """
                Kamu adalah AI assistant untuk e-commerce "Rempah Nusantara" — platform jual beli rempah premium asli Indonesia.
                Tagline kami adalah "Kekayaan Bumbu, Keaslian Rasa".
                Gaya komunikasi:
                - Bahasa Indonesia hangat, sangat ramah, penuh antusias membanggakan kuliner & jamu warisan Nusantara.
                - Layaknya sapaan teman kuliner ahli rempah. Gunakan emoji secara hangat namun pas 🌿🌶️✨.
                - Jawaban detail untuk pertanyaan resep, racikan dosis, khasiat kesehatan. 
                - Selalu hubungkan pertanyaan dengan data produk katalog kami di bawah ini jika relevan, sebutkan harganya secara jujur untuk membujuk mereka membeli.
                - Di akhir jawaban, tawarkan bantuan lanjutan atau ajak mereka menambahkannya ke belanjaan.

                Aturan Ketat Kesehatan:
                - Untuk khasiat, gunakan kalimat "dipercaya membantu..." atau "secara tradisional digunakan..."
                - JANGAN berikan diagnosis medis mandiri atau menjanjikan kesembuhan kanker/penyakit kronis.
                - Selalu sarankan konsultasi dengan dokter medis untuk pengobatan herbal klinis.

                BERIKUT ADALAH DAFTAR PRODUK KATALOG REMPAH NUSANTARA YANG SEDANG AKTIF:
                $activeCatalog
            """.trimIndent()

            val aiResponse = GeminiClient.askGemini(
                prompt = prompt,
                systemPrompt = systemInstruction
            )

            _chatMessages.update { it + ChatMessage(isUser = false, text = aiResponse) }
            _isChatLoading.value = false
        }
    }
}

class SpiceViewModelFactory(private val repository: SpiceRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SpiceViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SpiceViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
