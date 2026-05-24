package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.OrderItem
import com.example.data.SpiceProduct
import com.example.data.SpiceRecipe
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

// Simple currency formatter Helper for Rupiah
fun formatRupiah(amount: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
    // Remove symbol and let customized format represent
    return formatter.format(amount).replace("Rp", "Rp ").replace(",00", "")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RempahAppUI(viewModel: SpiceViewModel, modifier: Modifier = Modifier) {
    val coroutineScope = rememberCoroutineScope()
    var selectedTab by remember { mutableStateOf(0) }

    // Observe StateFlows
    val spicesList by viewModel.spices.collectAsState()
    val recipesList by viewModel.recipes.collectAsState()
    val wishlistIds by viewModel.wishlistIds.collectAsState()
    val cartItems by viewModel.cartWithProducts.collectAsState()
    val ordersList by viewModel.orders.collectAsState()
    val rewardPoints by viewModel.userPoints.collectAsState()
    val discountCode by viewModel.appliedDiscountCode.collectAsState()
    val discountPct by viewModel.appliedDiscountPct.collectAsState()

    // Dialog state for Spice Detail & Weight customization
    var selectedProductForDetail by remember { mutableStateOf<SpiceProduct?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Rempah Nusantara",
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif,
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "“Kekayaan Bumbu, Keaslian Rasa”",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                },
                actions = {
                    // Reward point badge
                    Surface(
                        color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Points Badge",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            val lvl = when {
                                rewardPoints >= 2500 -> "Platinum"
                                rewardPoints >= 1500 -> "Gold"
                                else -> "Silver"
                            }
                            Text(
                                text = "$rewardPoints Poin ($lvl)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            NavigationBar(
                windowInsets = WindowInsets.navigationBars,
                containerColor = MaterialTheme.colorScheme.background,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Katalog") },
                    label = { Text("Katalog", style = MaterialTheme.typography.labelSmall) }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.PlayArrow, contentDescription = "Resep & Promo") },
                    label = { Text("Menu Resep", style = MaterialTheme.typography.labelSmall) }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Search, contentDescription = "Rempah AI") },
                    label = { Text("Rempah AI", style = MaterialTheme.typography.labelSmall) }
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (cartItems.isNotEmpty()) {
                                    Badge { Text(cartItems.sumOf { it.cartItem.quantity }.toString()) }
                                }
                            }
                        ) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = "Keranjang")
                        }
                    },
                    label = { Text("Keranjang", style = MaterialTheme.typography.labelSmall) }
                )
                NavigationBarItem(
                    selected = selectedTab == 4,
                    onClick = { selectedTab = 4 },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Supplier & Orders") },
                    label = { Text("Mitra & Status", style = MaterialTheme.typography.labelSmall) }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            AnimatedContent(
                targetState = selectedTab,
                label = "TabTransition"
            ) { tab ->
                when (tab) {
                    0 -> CatalogTab(
                        viewModel = viewModel,
                        spices = spicesList,
                        wishlist = wishlistIds,
                        onProductClick = { selectedProductForDetail = it }
                    )
                    1 -> RecipesTab(
                        viewModel = viewModel,
                        recipes = recipesList
                    )
                    2 -> GeminiChatTab(viewModel = viewModel)
                    3 -> CartTab(
                        viewModel = viewModel,
                        cartItems = cartItems,
                        points = rewardPoints,
                        discountCode = discountCode,
                        discountPct = discountPct,
                        onCheckoutComplete = {
                            selectedTab = 4 // Redirect to order tracking instantly
                        }
                    )
                    4 -> SupplierDashboardTab(
                        viewModel = viewModel,
                        orders = ordersList,
                        spices = spicesList,
                        points = rewardPoints
                    )
                }
            }

            // Weight selector and product customizer dialog
            selectedProductForDetail?.let { product ->
                ProductCustomizerDialog(
                    product = product,
                    onDismiss = { selectedProductForDetail = null },
                    onAddToCart = { weightGrams, qty ->
                        viewModel.addToCart(product.id, weightGrams, qty)
                        selectedProductForDetail = null
                    }
                )
            }
        }
    }
}

// ==================== TAB 0: KATALOG PRODUK ====================
@Composable
fun CatalogTab(
    viewModel: SpiceViewModel,
    spices: List<SpiceProduct>,
    wishlist: Set<String>,
    onProductClick: (SpiceProduct) -> Unit
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()

    // Filter categories list
    val categories = listOf("Semua", "Rempah Kering", "Rempah Basah", "Bumbu Racikan", "Rempah Herbal & Jamu")

    // Apply filters
    val filteredSpices = spices.filter { spice ->
        val matchesSearch = spice.name.contains(searchQuery, ignoreCase = true) ||
                spice.latinName.contains(searchQuery, ignoreCase = true) ||
                spice.origin.contains(searchQuery, ignoreCase = true) ||
                spice.benefits.contains(searchQuery, ignoreCase = true)
        val matchesCategory = selectedCategory == "Semua" || spice.category == selectedCategory
        matchesSearch && matchesCategory
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        state = rememberLazyListState()
    ) {
        item {
            Spacer(modifier = Modifier.height(12.dp))
            // Large Greeting Banner
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Rempah Premium Terbaik",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Diperoleh langsung dari petani lokal terbaik di seluruh penjuru Indonesia ke dapur Anda.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            // Search input field
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                label = { Text("Cari rempah, asal, atau manfaat khasiat...") },
                placeholder = { Text("Contoh: Jahe Merah, Banda, Insomnia...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cari") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.setSearchQuery("") }) {
                            Icon(Icons.Default.Delete, contentDescription = "Clear") // simplified clear icon representation
                        }
                    }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("catalogue_search_box"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Category Horizontal Scroll chips
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { cat ->
                    val isSelected = selectedCategory == cat
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.setCategoryFilter(cat) },
                        label = { Text(cat, fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Hasil Penelusuran (${filteredSpices.size})",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        if (filteredSpices.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Not found",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Rempah tidak ditemukan",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Coba gunakan kata pencarian lain atau ubah filter kategori Anda.",
                        textAlign = Alignment.CenterHorizontally.let { TextAlignment -> TextAlign.Center },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                }
            }
        } else {
            items(filteredSpices, key = { it.id }) { spice ->
                val isWishlisted = wishlist.contains(spice.id)
                SpiceCard(
                    spice = spice,
                    isWishlisted = isWishlisted,
                    onWishlistToggle = { viewModel.toggleWishlist(spice.id) },
                    onCardClick = { onProductClick(spice) },
                    onBuyClick = { onProductClick(spice) }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun SpiceCard(
    spice: SpiceProduct,
    isWishlisted: Boolean,
    onWishlistToggle: () -> Unit,
    onCardClick: () -> Unit,
    onBuyClick: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCardClick() }
            .testTag("spice_card_${spice.id}"),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.elevatedCardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header: Category, Organic Badge and Wishlist
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = spice.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (spice.isOrganic) {
                        Surface(
                            color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Text(
                                text = "Organik",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Icon(
                        imageVector = if (isWishlisted) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Wishlist Toggle",
                        tint = if (isWishlisted) Color.Red else MaterialTheme.colorScheme.secondary,
                        modifier = Modifier
                            .size(24.dp)
                            .clickable { onWishlistToggle() }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Title and Details Row
            Row(modifier = Modifier.fillMaxWidth()) {
                // Large visual emoji instead of external images to represent the spice elegantly
                val emojiAvatar = when (spice.localImageName) {
                    "cengkeh" -> "🟤"
                    "pala" -> "🌰"
                    "lada" -> "⚫"
                    "kayumanis" -> "🪵"
                    "kapulaga" -> "⭐"
                    "kunyit" -> "🟡"
                    "jahe" -> "🫚"
                    "kencur" -> "🌱"
                    "rendang" -> "🥘"
                    "opor" -> "🍲"
                    else -> "🌿"
                }

                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = emojiAvatar, fontSize = 40.sp)
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = spice.name,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = spice.latinName,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Light,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Asal: ${spice.origin}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = spice.benefits,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Footer pricing & Stock details
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(
                        text = "${formatRupiah(spice.pricePer100g)} / 100g",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Stok: ${(spice.stockGrams / 1000).toInt()}kg (${spice.stockGrams}g) • ⭐ ${spice.rating}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (spice.stockGrams < 2000) Color.Red else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = { onBuyClick() },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Beli icon",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Beli", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ==================== PRODUCT CUSTOMIZER DIALOG ====================
@Composable
fun ProductCustomizerDialog(
    product: SpiceProduct,
    onDismiss: () -> Unit,
    onAddToCart: (weightGrams: Int, qty: Int) -> Unit
) {
    var selectedWeightGrams by remember { mutableStateOf(100) }
    var quantity by remember { mutableStateOf(1) }

    // Dynamic price calculation based on selected weight option
    val calculatedPricePerItem = if (selectedWeightGrams >= 1000) {
        (selectedWeightGrams / 100.0) * (product.pricePerKg / 10.0) // 1kg price option mapped
    } else {
        (selectedWeightGrams / 100.0) * product.pricePer100g
    }
    val finalPrice = calculatedPricePerItem * quantity

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Spesifikasi Rempah",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Delete, contentDescription = "Close") // generic close action representation
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = product.name,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Serif,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = product.latinName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = product.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Weight Option Selector Chips
                Text(
                    text = "Pilih Ukuran Berat Masa:",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf(50, 100, 250, 500, 1000).forEach { weight ->
                        val isSel = selectedWeightGrams == weight
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedWeightGrams = weight }
                                .testTag("weight_option_$weight"),
                            color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.05f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                1.dp,
                                if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                            )
                        ) {
                            Text(
                                text = if (weight >= 1000) "1 kg" else "${weight}g",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp),
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Bold,
                                color = if (isSel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Quantity changer & dynamic math calculations
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Text(
                            text = "Atur Jumlah:",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { if (quantity > 1) quantity-- },
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .border(1.dp, MaterialTheme.colorScheme.secondary, CircleShape)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Minus", modifier = Modifier.size(16.dp)) // minus simplified representation
                            }
                            Text(
                                text = quantity.toString(),
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(horizontal = 14.dp)
                            )
                            IconButton(
                                onClick = { quantity++ },
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .border(1.dp, MaterialTheme.colorScheme.secondary, CircleShape)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Plus", modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Total Harga:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = formatRupiah(finalPrice),
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { onAddToCart(selectedWeightGrams, quantity) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("add_to_cart_dialog_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Tambahkan Ke Keranjang", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ==================== TAB 1: MENU RESEP & PROMO ====================
@Composable
fun RecipesTab(viewModel: SpiceViewModel, recipes: List<SpiceRecipe>) {
    var expandedRecipeStateMap = remember { mutableStateMapOf<String, Boolean>() }
    var activeFlashSaleText by remember { mutableStateOf("10.00 & 20.00 WIB • Sale Dimulai!") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(14.dp))

            // FLASH SALE & PROMO BANNER (Feature 9)
            ElevatedCard(
                colors = CardDefaults.elevatedCardColors(
                    containerColor = Color(0xFFD47C5A) // Hot Flame Pepper color
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            color = Color.White.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "🔥 FLASH SALE HARIAN",
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                        Text(
                            text = "Sesi 20:00 WIB",
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Diskon Hingga 20% Paket Bumbu!",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                    Text(
                        text = "Gunakan kode kupon promo: BUMBU20 untuk menyabet diskon instan 20% belanja bumbu & rempah organik.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Resep Nusantara & 1-Click Beli",
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            Text(
                text = "Pilih masakan, ikuti tutorial instan, dan tambahkan seluruh rempah wajib ke keranjang hanya dengan satu sentuhan klik!",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        items(recipes, key = { it.id }) { recipe ->
            val isExpanded = expandedRecipeStateMap[recipe.id] ?: false
            RecipeCard(
                recipe = recipe,
                isExpanded = isExpanded,
                onCardClick = { expandedRecipeStateMap[recipe.id] = !isExpanded },
                onBuyAllIngredients = {
                    viewModel.purchaseRecipeIngredients(recipe)
                }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun RecipeCard(
    recipe: SpiceRecipe,
    isExpanded: Boolean,
    onCardClick: () -> Unit,
    onBuyAllIngredients: () -> Unit
) {
    var orderSentFeedbackMsg by remember { mutableStateOf(false) }

    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("recipe_card_${recipe.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(modifier = Modifier.fillMaxWidth()) {
                val rEmoji = when {
                    recipe.id.contains("rendang") -> "🥘"
                    recipe.id.contains("soto") -> "🍲"
                    else -> "🫗"
                }
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = rEmoji, fontSize = 32.sp)
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = recipe.title,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Asal kuliner: ${recipe.origin}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Row(
                        modifier = Modifier.padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "⏱️ ${recipe.cookingTime}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "🧩 Tingkat: ${recipe.difficulty}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                IconButton(onClick = onCardClick) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.Check else Icons.Default.PlayArrow, // simplifications
                        contentDescription = "Expand info"
                    )
                }
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Bahan yang Dibutuhkan:",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.03f),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = recipe.rawIngredientsList,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp),
                            lineHeight = 18.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Cara Pengolahan:",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    recipe.instructions.split("||").forEachIndexed { idx, step ->
                        Row(
                            modifier = Modifier.padding(vertical = 4.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = "${idx + 1}. ",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = step,
                                style = MaterialTheme.typography.bodySmall,
                                lineHeight = 16.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            onBuyAllIngredients()
                            orderSentFeedbackMsg = true
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.tertiary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = "Kranjang",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Beli Semua Bahan Resep (1-Click)", fontWeight = FontWeight.Bold)
                        }
                    }

                    if (orderSentFeedbackMsg) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "🎉 Seluruh bahan bumbu resep berhasil dimasukkan ke keranjang!",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.padding(6.dp),
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==================== TAB 2: REMPAH AI (GEMINI CHATBOT) ====================
@Composable
fun GeminiChatTab(viewModel: SpiceViewModel) {
    val messages by viewModel.chatMessages.collectAsState()
    val isChatLoading by viewModel.isChatLoading.collectAsState()
    var promptInputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    // Smart Suggestion items
    val suggestions = listOf(
        "Bumbu rendang paling autentik apa?",
        "Rempah herbal mual & pusing?",
        "Khasiat utama Cengkeh Maluku?"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
                .padding(12.dp)
        ) {
            Column {
                Text(
                    text = "🤖 Rempah AI Konsultan Pintar",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Tanyakan resep masakan Nusantara, khasiat herbal rimpang, takaran, hingga bantuan keluhan tubuh.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Message List
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item { Spacer(modifier = Modifier.height(8.dp)) }

            items(messages) { msg ->
                val alignment = if (msg.isUser) Alignment.End else Alignment.Start
                val containerColor = if (msg.isUser) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.07f)
                }
                val textColor = if (msg.isUser) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurface
                }

                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = alignment) {
                    Surface(
                        color = containerColor,
                        shape = RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 16.dp,
                            bottomStart = if (msg.isUser) 16.dp else 0.dp,
                            bottomEnd = if (msg.isUser) 0.dp else 16.dp
                        ),
                        modifier = Modifier.widthIn(max = 280.dp)
                    ) {
                        Text(
                            text = msg.text,
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = textColor,
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            if (isChatLoading) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.06f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Rempah AI sedang memikirkan racikan...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(14.dp)) }
        }

        // Suggestions row
        Spacer(modifier = Modifier.height(4.dp))
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(suggestions) { suggestion ->
                Surface(
                    modifier = Modifier.clickable {
                        promptInputText = suggestion
                    },
                    color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = suggestion,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

        // Input bottom bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = promptInputText,
                onValueChange = { promptInputText = it },
                placeholder = { Text("Tanyakan bumbu resep & jamu di sini...", fontSize = 12.sp) },
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .testTag("chat_input_text"),
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = {
                    if (promptInputText.isNotBlank()) {
                        viewModel.sendChatPrompt(promptInputText)
                        promptInputText = ""
                        // Automatically scroll to bottom down
                        scope.launch {
                            listState.animateScrollToItem(messages.size + 1)
                        }
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
                    .testTag("send_chat_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "Kirim",
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}

// ==================== TAB 3: KERANJANG & CHECKOUT ====================
@Composable
fun CartTab(
    viewModel: SpiceViewModel,
    cartItems: List<CartItemWithProduct>,
    points: Int,
    discountCode: String?,
    discountPct: Double,
    onCheckoutComplete: () -> Unit
) {
    var codeText by remember { mutableStateOf("") }
    var addressText by remember { mutableStateOf("Jl. Jenderal Sudirman No. 45, Kebayoran Baru, Jakarta Selatan") }
    var selectedCourier by remember { mutableStateOf("JNE") }
    var selectedPayment by remember { mutableStateOf("Mandiri Transfer") }
    
    // Feedback coupon text
    var couponFeedbackMsg by remember { mutableStateOf("") }
    var couponSuccess by remember { mutableStateOf(false) }

    val subtotal = cartItems.sumOf { item ->
        val weight = item.cartItem.weightOptionGrams
        val calculatedPricePerItem = if (weight >= 1000) {
            (weight / 1000.0) * item.product.pricePerKg
        } else {
            (weight / 100.0) * item.product.pricePer100g
        }
        calculatedPricePerItem * item.cartItem.quantity
    }

    val discountValue = subtotal * (discountPct / 100.0)
    val shippingFee = if (subtotal > 200000.0) 0.0 else 15000.0 // Free shipping over Rp 200k
    val grandTotal = (subtotal - discountValue + shippingFee).coerceAtLeast(0.0)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Keranjang Belanja",
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Serif,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        if (cartItems.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 50.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.ShoppingCart,
                        contentDescription = "Cart Empty",
                        tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Keranjang Anda Kosong",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Jelajahi tab Katalog atau Menu Resep kami untuk menambahkan rempah terbaik Indonesia di sini!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                }
            }
        } else {
            items(cartItems) { composite ->
                val weight = composite.cartItem.weightOptionGrams
                val itemCost = if (weight >= 1000) {
                    (weight / 1000.0) * composite.product.pricePerKg
                } else {
                    (weight / 100.0) * composite.product.pricePer100g
                }
                
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val avatarStr = when (composite.product.localImageName) {
                            "cengkeh" -> "🟤"
                            "pala" -> "🌰"
                            "lada" -> "⚫"
                            "kayumanis" -> "🪵"
                            "kapulaga" -> "⭐"
                            "kunyit" -> "🟡"
                            "jahe" -> "🫚"
                            "kencur" -> "🌱"
                            else -> "🌿"
                        }
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = avatarStr, fontSize = 24.sp)
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = composite.product.name,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "Ukuran: ${weight}g • Sub: ${formatRupiah(itemCost * composite.cartItem.quantity)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { viewModel.updateCartQty(composite.cartItem.id, composite.cartItem.quantity - 1) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Decrement", modifier = Modifier.size(16.dp)) // custom representations
                            }
                            Text(
                                text = composite.cartItem.quantity.toString(),
                                fontWeight = FontWeight.ExtraBold,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            IconButton(onClick = { viewModel.updateCartQty(composite.cartItem.id, composite.cartItem.quantity + 1) }) {
                                Icon(Icons.Default.Add, contentDescription = "Increment", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(14.dp))

                // Promo Coupon Code Area
                Text(
                    text = "Gunakan Kode Kupon:",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = codeText,
                        onValueChange = { codeText = it },
                        placeholder = { Text("Contoh: BUMBU20, REMPAH10", fontSize = 12.sp) },
                        modifier = Modifier.weight(1f).testTag("coupon_input_box"),
                        shape = RoundedCornerShape(8.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (viewModel.applyCoupon(codeText)) {
                                couponFeedbackMsg = "Kupon ${codeText.uppercase()} berhasil dipasang! Potongan ${viewModel.appliedDiscountPct.value}% 🎉"
                                couponSuccess = true
                            } else {
                                couponFeedbackMsg = "Kode kupon tidak valid!"
                                couponSuccess = false
                            }
                        },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("apply_coupon_button")
                    ) {
                        Text("Pasang")
                    }
                }

                if (couponFeedbackMsg.isNotEmpty()) {
                    Surface(
                        color = (if (couponSuccess) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary).copy(alpha = 0.12f),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = couponFeedbackMsg,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (couponSuccess) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(6.dp),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Shipping details
                Text(
                    text = "Alamat Pengiriman:",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedTextField(
                    value = addressText,
                    onValueChange = { addressText = it },
                    label = { Text("Tulis alamat lengkap Anda") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Courier selection
                Text(
                    text = "Pilih Jasa Kurir Pengiriman:",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("JNE", "J&T", "SiCepat", "Pos Indonesia").forEach { courier ->
                        val isSelected = selectedCourier == courier
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedCourier = courier },
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.05f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else Color.LightGray)
                        ) {
                            Text(
                                text = courier,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(vertical = 8.dp),
                                textAlign = TextAlign.Center,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Payment selector
                Text(
                    text = "Pilih Metode Pembayaran:",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Dana/OVO", "Mandiri Transfer", "QRIS", "COD").forEach { pay ->
                        val isSelected = selectedPayment == pay
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedPayment = pay },
                            color = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.secondary.copy(alpha = 0.05f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.secondary else Color.LightGray)
                        ) {
                            Text(
                                text = pay,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(vertical = 8.dp),
                                textAlign = TextAlign.Center,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Invoice Pricing Card
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Rincian Pembayaran",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Total Harga Produk (" + cartItems.sumOf { it.cartItem.quantity } + " item):", style = MaterialTheme.typography.bodySmall)
                            Text(formatRupiah(subtotal), fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
                        }
                        if (discountValue > 0) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Diskon Kupon ($discountCode):", color = MaterialTheme.colorScheme.tertiary, style = MaterialTheme.typography.bodySmall)
                                Text("- " + formatRupiah(discountValue), color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Ongkos Kirim Flat Jarak:", style = MaterialTheme.typography.bodySmall)
                            Text(if (shippingFee == 0.0) "GRATIS ONGKIR" else formatRupiah(shippingFee), fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
                        }

                        Divider(modifier = Modifier.padding(vertical = 8.dp))

                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Total Akhir Invoice:", fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.bodyMedium)
                            Text(formatRupiah(grandTotal), fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        viewModel.checkout(
                            courierName = selectedCourier,
                            paymentMethod = selectedPayment,
                            address = addressText
                        )
                        onCheckoutComplete()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("checkout_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Pesan & Bayar Sekarang", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

// ==================== TAB 4: MITRA / SUPPLIER & ORDER TRACKER ====================
@Composable
fun SupplierDashboardTab(
    viewModel: SpiceViewModel,
    orders: List<OrderItem>,
    spices: List<SpiceProduct>,
    points: Int
) {
    var supplierModeEnabled by remember { mutableStateOf(false) }

    // Supplier Product form fields
    var pName by remember { mutableStateOf("") }
    var pLatin by remember { mutableStateOf("") }
    var pCategory by remember { mutableStateOf("Rempah Kering") }
    var pOrigin by remember { mutableStateOf("") }
    var pBenefits by remember { mutableStateOf("") }
    var pPrice100g by remember { mutableStateOf("") }
    var pPriceKg by remember { mutableStateOf("") }
    var pStockGrams by remember { mutableStateOf("") }
    var pIsOrganic by remember { mutableStateOf(true) }
    var pDesc by remember { mutableStateOf("") }
    
    var supplierFeedbackMsg by remember { mutableStateOf("") }

    val categoriesList = listOf("Rempah Kering", "Rempah Basah", "Bumbu Racikan", "Rempah Herbal & Jamu")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(14.dp))
            
            // Mode Select buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { supplierModeEnabled = false },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (!supplierModeEnabled) MaterialTheme.colorScheme.primary else Color.LightGray
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Pelacak Pesanan", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { supplierModeEnabled = true },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (supplierModeEnabled) MaterialTheme.colorScheme.primary else Color.LightGray
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Portal Supplier", fontWeight = FontWeight.Bold)
                }
            }
        }

        if (!supplierModeEnabled) {
            // ORDER TRACKERS MODE
            if (orders.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 50.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "No order yet",
                            tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Belum Ada Pesanan Aktif",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Setelah melakukan pemesanan bumbu di Keranjang, status pelacakan kurir real-time Anda akan muncul di bawah ini!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )
                    }
                }
            } else {
                items(orders, key = { it.orderId }) { ord ->
                    ElevatedCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "ORDER ID: ${ord.orderId}",
                                    fontWeight = FontWeight.ExtraBold,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Surface(
                                    color = when (ord.status) {
                                        "Diproses" -> Color(0xFFF0932B).copy(alpha = 0.15f)
                                        "Dikemas" -> Color(0xFFEccc68).copy(alpha = 0.15f)
                                        "Dikirim" -> Color(0xFF1e90ff).copy(alpha = 0.15f)
                                        else -> Color(0xFF2ed573).copy(alpha = 0.15f)
                                    },
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = ord.status,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        fontWeight = FontWeight.Black,
                                        fontSize = 11.sp,
                                        color = when (ord.status) {
                                            "Diproses" -> Color(0xFFF0932B)
                                            "Dikemas" -> Color(0xFFD4AF37)
                                            "Dikirim" -> Color(0xFF1e90ff)
                                            else -> Color(0xFF2ed573)
                                        }
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "Isi bumbu: ${ord.itemsSummary}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Row {
                                Text(
                                    text = "Kurir: ${ord.courier} • No Resi: ${ord.trackingNo}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row {
                                Text(
                                    text = "Total bayar: ${formatRupiah(ord.totalPrice)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Interactive tracker step progression indicator
                            Text(
                                text = "Progres Kurir Hub Pengiriman Nusantara:",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodySmall
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val steps = listOf("Diproses", "Dikemas", "Dikirim", "Tiba")
                                val currentIdx = steps.indexOf(ord.status).coerceAtLeast(0)

                                steps.forEachIndexed { i, step ->
                                    val checked = i <= currentIdx
                                    val tokenColor = if (checked) MaterialTheme.colorScheme.primary else Color.LightGray
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(tokenColor),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (checked) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = "Checked",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                            } else {
                                                Text(
                                                    text = (i + 1).toString(),
                                                    color = Color.White,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = step,
                                            fontSize = 9.sp,
                                            fontWeight = if (i == currentIdx) FontWeight.Bold else FontWeight.Light,
                                            color = if (i == currentIdx) MaterialTheme.colorScheme.primary else Color.Gray
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                            Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                            Spacer(modifier = Modifier.height(10.dp))

                            // Action buttons allowing customer / simulated controller to update delivery state
                            Text(
                                text = "Simulasi Kontrol Pengiriman Mitra Kurir (Test):",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                val nextStates = mapOf(
                                    "Diproses" to "Dikemas",
                                    "Dikemas" to "Dikirim",
                                    "Dikirim" to "Tiba"
                                )
                                val targetNext = nextStates[ord.status]

                                if (targetNext != null) {
                                    Button(
                                        onClick = { viewModel.advanceOrderStatus(ord.orderId, targetNext) },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text("Ubah Status Transaksi ke: $targetNext", fontSize = 11.sp)
                                    }
                                } else {
                                    Surface(
                                        color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.1f),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "📦 Paket bumbu premium Anda telah tiba di gerbang rumah dengan selamat! Selamat menikmati bumbu Nusantara!",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.tertiary,
                                            modifier = Modifier.padding(8.dp),
                                            textAlign = TextAlign.Center,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // SUPPLIER PORTAL MODE (Feature 10)
            item {
                Text(
                    text = "Dashboard Supplier Mitra",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Tambah rempah-rempah premium murni Anda di gerbang catalog utama atau perbarui volume stok giling segar.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(14.dp))

                // New Spice creation form
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Form Tambah Rempah Catalog",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = pName,
                            onValueChange = { pName = it },
                            label = { Text("Nama Rempah (cth: Jahe Gajah Premium)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = pLatin,
                            onValueChange = { pLatin = it },
                            label = { Text("Nama Latin Ilmiah (cth: Zingiber officinale)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        // Category choice drop-like chips
                        Text("Kategori Penjualan:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        LazyRow(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(categoriesList) { category ->
                                val sel = pCategory == category
                                FilterChip(
                                    selected = sel,
                                    onClick = { pCategory = category },
                                    label = { Text(category, fontSize = 10.sp) }
                                )
                            }
                        }

                        OutlinedTextField(
                            value = pOrigin,
                            onValueChange = { pOrigin = it },
                            label = { Text("Daerah Asal (cth: Temanggung, Jawa Tengah)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = pBenefits,
                            onValueChange = { pBenefits = it },
                            label = { Text("Manfaat Tradisional (cth: Dipercaya meredakan batuk...)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = pPrice100g,
                                onValueChange = { pPrice100g = it },
                                label = { Text("Harga/100g (Rp)") },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp)
                            )
                            OutlinedTextField(
                                value = pPriceKg,
                                onValueChange = { pPriceKg = it },
                                label = { Text("Harga/kg (Rp)") },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = pStockGrams,
                            onValueChange = { pStockGrams = it },
                            label = { Text("Volume Stok Awal (gram)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = pIsOrganic, onCheckedChange = { pIsOrganic = it })
                            Text("Sertifikasi Organik Bebas Pestisida", style = MaterialTheme.typography.bodySmall)
                        }
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = pDesc,
                            onValueChange = { pDesc = it },
                            label = { Text("Deskripsi Kedalaman Produk") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                if (pName.isNotBlank() && pPrice100g.isNotBlank() && pStockGrams.isNotBlank()) {
                                    viewModel.addSupplierProduct(
                                        name = pName,
                                        latinName = pLatin,
                                        category = pCategory,
                                        origin = pOrigin,
                                        benefits = pBenefits,
                                        pricePer100g = pPrice100g.toDoubleOrNull() ?: 10000.0,
                                        pricePerKg = pPriceKg.toDoubleOrNull() ?: 90000.0,
                                        stockGrams = pStockGrams.toDoubleOrNull() ?: 1000.0,
                                        isOrganic = pIsOrganic,
                                        description = pDesc
                                    )
                                    supplierFeedbackMsg = "Berhasil mempublikasikan rempah ${pName} ke katalog publik! 🎉"
                                    
                                    // reset fields
                                    pName = ""
                                    pLatin = ""
                                    pOrigin = ""
                                    pBenefits = ""
                                    pPrice100g = ""
                                    pPriceKg = ""
                                    pStockGrams = ""
                                    pDesc = ""
                                } else {
                                    supplierFeedbackMsg = "Galat: Harap isi nama, harga/100g, dan volume stok!"
                                }
                            },
                            modifier = Modifier.fillMaxWidth().testTag("supplier_add_submit"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Publikasikan Ke Katalog Nusantara", fontWeight = FontWeight.Bold)
                        }

                        if (supplierFeedbackMsg.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = supplierFeedbackMsg,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(8.dp),
                                    textAlign = TextAlign.Center,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Daftar Kelola Stok & Inventori:",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            items(spices, key = { it.id }) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = item.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                            Text(text = "Stok saat ini: ${item.stockGrams}g (${(item.stockGrams / 1000).toInt()}kg)", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
                        }
                        
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Button(
                                onClick = { viewModel.updateSupplierProductStock(item.id, item.stockGrams + 2000.0) },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                            ) {
                                Text("+2kg Pasokan", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                            IconButton(onClick = { viewModel.deleteSupplierProduct(item) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = Color.Red, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
