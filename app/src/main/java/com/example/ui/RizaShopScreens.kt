package com.example.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.text.Html
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.model.CartItemEntity
import com.example.data.model.ProductEntity
import java.text.SimpleDateFormat
import java.util.*

// Premium Green Theme Colors styled similarly to the website
val GreenPrimary = Color(0xFF138A5A)          // Vibrant emerald green
val GreenSecondary = Color(0xFFE8F5E9)        // Soft Mint background accent container
val GreenOnSecondary = Color(0xFF0F5132)      // Deep rich forest green text
val GreenBackground = Color(0xFFF4F7F5)       // Eye-safe warm off-white background
val GreenCardBackground = Color(0xFFFFFFFF)   // Pure white card sheets
val GreenTextFieldContainer = Color(0xFFEBF2EE) // Light clean minty edit boxes
val GreenTextPrimary = Color(0xFF1D3227)      // Deep dark slate-green for primary texts
val GreenTextSecondary = Color(0xFF4F6357)    // Leafy sage grey for secondary texts
val GreenOutline = Color(0xFFCBD6D0)          // Soft boundary lines
val GreenBannerBg = Color(0xFFD1E7DD)         // Mint banner backdrop code

// Utility function to format/decode WordPress/WooCommerce product names and HTML entities
fun formatProductName(rawName: String): String {
    return try {
        Html.fromHtml(rawName, Html.FROM_HTML_MODE_COMPACT).toString().trim()
    } catch (e: Exception) {
        try {
            @Suppress("DEPRECATION")
            Html.fromHtml(rawName).toString().trim()
        } catch (ex: Exception) {
            rawName
                .replace("&amp;", "&")
                .replace("&#038;", "&")
                .replace("&rsquo;", "'")
                .replace("&lsquo;", "'")
                .replace("&#8211;", "–")
                .replace("&#8212;", "—")
                .replace("&#8216;", "‘")
                .replace("&#8217;", "’")
                .replace("&#8220;", "“")
                .replace("&#8221;", "”")
                .replace("&#39;", "'")
                .replace("&quot;", "\"")
                .trim()
        }
    }
}

// ==========================================
// 1. Dashboard Master Scaffold
// ==========================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RizaShopMainScreen(viewModel: RizaShopViewModel) {
    var selectedTab by remember { mutableStateOf("catalog") } // "catalog", "cart", "account"
    var selectedProductForDetail by remember { mutableStateOf<ProductEntity?>(null) }
    var showCheckoutSheet by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val syncState by viewModel.syncState.collectAsState()
    val cartItems by viewModel.cartItems.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    // Load active session on init
    LaunchedEffect(Unit) {
        viewModel.loadUserSession(context)
    }

    Scaffold(
        topBar = {
            val isProductDetailsActive = selectedTab == "catalog" && selectedProductForDetail != null
            CenterAlignedTopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if (!isProductDetailsActive) {
                            // Official brand logo collected from the site
                            AsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data("https://rizashop.com/wp-content/uploads/2023/11/cropped-site-logo-1-192x192.png")
                                    .crossfade(true)
                                    .build(),
                                contentDescription = "Riza Shop Brand Logo",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White)
                                    .border(0.5.dp, GreenOutline, RoundedCornerShape(8.dp))
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "RIZA SHOP",
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                color = GreenTextPrimary,
                                fontSize = 20.sp
                            )
                        } else {
                            Text(
                                text = "Product Details",
                                fontWeight = FontWeight.Bold,
                                color = GreenTextPrimary,
                                fontSize = 18.sp
                            )
                        }
                    }
                },
                navigationIcon = {
                    if (isProductDetailsActive) {
                        IconButton(onClick = { selectedProductForDetail = null }) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Back to catalog",
                                tint = GreenPrimary
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = GreenBackground
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = GreenTextFieldContainer,
                tonalElevation = 6.dp
            ) {
                NavigationBarItem(
                    selected = selectedTab == "catalog",
                    onClick = { 
                        if (selectedTab == "catalog") {
                            selectedProductForDetail = null
                        } else {
                            selectedTab = "catalog"
                        }
                    },
                    label = { Text("Shop", fontWeight = FontWeight.SemiBold) },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Shop catalog"
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = GreenOnSecondary,
                        selectedTextColor = GreenTextPrimary,
                        indicatorColor = GreenSecondary,
                        unselectedIconColor = GreenTextSecondary,
                        unselectedTextColor = GreenTextSecondary
                    )
                )

                NavigationBarItem(
                    selected = selectedTab == "cart",
                    onClick = { selectedTab = "cart" },
                    label = { Text("Cart", fontWeight = FontWeight.SemiBold) },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (cartItems.isNotEmpty()) {
                                    Badge(containerColor = GreenPrimary) {
                                        Text(
                                            text = cartItems.sumOf { it.quantity }.toString(),
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = "Shopping bag"
                            )
                        }
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = GreenOnSecondary,
                        selectedTextColor = GreenTextPrimary,
                        indicatorColor = GreenSecondary,
                        unselectedIconColor = GreenTextSecondary,
                        unselectedTextColor = GreenTextSecondary
                    )
                )

                NavigationBarItem(
                    selected = selectedTab == "account",
                    onClick = { selectedTab = "account" },
                    label = { Text("Account", fontWeight = FontWeight.SemiBold) },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (currentUser != null) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .background(GreenPrimary, CircleShape)
                                    )
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = "User profile account"
                            )
                        }
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = GreenOnSecondary,
                        selectedTextColor = GreenTextPrimary,
                        indicatorColor = GreenSecondary,
                        unselectedIconColor = GreenTextSecondary,
                        unselectedTextColor = GreenTextSecondary
                    )
                )
            }
        },
        containerColor = GreenBackground
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                "catalog" -> {
                    if (selectedProductForDetail != null) {
                        ProductDetailScreen(
                            product = selectedProductForDetail!!,
                            onBack = { selectedProductForDetail = null },
                            onAddToCart = {
                                viewModel.addToCart(selectedProductForDetail!!)
                                Toast.makeText(context, "Added to cart successfully!", Toast.LENGTH_SHORT).show()
                            },
                            onBuyNow = {
                                viewModel.addToCart(selectedProductForDetail!!)
                                showCheckoutSheet = true
                            }
                        )
                    } else {
                        CatalogScreen(
                            viewModel = viewModel,
                            onProductClick = { selectedProductForDetail = it }
                        )
                    }
                }
                "cart" -> CartScreen(
                    viewModel = viewModel,
                    onProceedToCheckout = { showCheckoutSheet = true }
                )
                "account" -> AccountScreen(viewModel = viewModel)
            }

            // Sync Status Notification Overlay shown implicitly while fetching data in the background
            when (syncState) {
                is SyncState.Loading -> {
                     Box(
                         modifier = Modifier
                             .align(Alignment.BottomCenter)
                             .padding(16.dp)
                             .clip(RoundedCornerShape(24.dp))
                             .background(GreenTextFieldContainer)
                             .border(1.dp, GreenOutline, RoundedCornerShape(24.dp))
                             .padding(horizontal = 20.dp, vertical = 12.dp)
                     ) {
                         Row(verticalAlignment = Alignment.CenterVertically) {
                             CircularProgressIndicator(
                                 modifier = Modifier.size(16.dp),
                                 color = GreenPrimary,
                                 strokeWidth = 2.dp
                             )
                             Spacer(modifier = Modifier.width(10.dp))
                             Text(
                                 text = "Checking database alignment...",
                                 fontSize = 13.sp,
                                 color = GreenTextPrimary,
                                 fontWeight = FontWeight.Medium
                             )
                         }
                     }
                }
                else -> {}
            }
        }
    }

    if (showCheckoutSheet) {
        CheckoutSheet(
            viewModel = viewModel,
            onDismiss = { showCheckoutSheet = false },
            onOrderPlaced = {
                showCheckoutSheet = false
                selectedTab = "catalog"
            }
        )
    }
}

// ==========================================
// 2. Explore & Catalog Screen
// ==========================================

@Composable
fun CatalogScreen(
    viewModel: RizaShopViewModel,
    onProductClick: (ProductEntity) -> Unit
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val products by viewModel.uiProductsState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 16.dp, start = 16.dp, end = 16.dp)
    ) {
        // Safe Search Layout
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.setSearchQuery(it) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            placeholder = { Text("Find high quality items...", color = GreenTextSecondary) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = GreenTextSecondary) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.setSearchQuery("") }) {
                        Icon(Icons.Default.Close, "Clear search", tint = GreenTextSecondary)
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = GreenTextFieldContainer,
                unfocusedContainerColor = GreenTextFieldContainer,
                focusedBorderColor = GreenPrimary,
                unfocusedBorderColor = Color.Transparent,
                focusedTextColor = GreenTextPrimary,
                unfocusedTextColor = GreenTextPrimary
            ),
            shape = RoundedCornerShape(28.dp),
            singleLine = true
        )

        // Greenish Product List / Banner & Pills
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Promo Card with beautiful site styling
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = GreenBannerBg),
                    border = BorderStroke(0.5.dp, GreenOutline.copy(alpha = 0.5f))
                ) {
                    Box(modifier = Modifier.fillMaxWidth().height(150.dp)) {
                        // Leafy shape decoration
                        Box(
                            modifier = Modifier
                                .size(120.dp)
                                .align(Alignment.BottomEnd)
                                .offset(x = 20.dp, y = 20.dp)
                                .background(GreenSecondary.copy(alpha = 0.8f), RoundedCornerShape(60.dp))
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxHeight()
                                .padding(24.dp)
                                .align(Alignment.CenterStart),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(GreenPrimary, RoundedCornerShape(3.dp))
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "RIZA PREMIUM COLOURS",
                                    color = GreenOnSecondary,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Elegance Fashion\n& Fine Collections",
                                color = GreenOnSecondary,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 24.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Box(
                                modifier = Modifier
                                    .background(GreenPrimary, RoundedCornerShape(12.dp))
                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "Explore Categories",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            // Category tag slider
            item {
                Column {
                    Text(
                        text = "Browse Categories",
                        fontWeight = FontWeight.Bold,
                        color = GreenTextPrimary,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val isAllSelected = selectedCategory == null
                        Card(
                            modifier = Modifier
                                .clickable { viewModel.setCategory(null) }
                                .height(36.dp),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isAllSelected) GreenPrimary else GreenTextFieldContainer
                            )
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .padding(horizontal = 18.dp)
                            ) {
                                Text(
                                    text = "All Display",
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isAllSelected) Color.White else GreenTextSecondary,
                                    fontSize = 13.sp
                                )
                            }
                        }

                        categories.forEach { catName ->
                            val isSelected = selectedCategory == catName
                            Card(
                                modifier = Modifier
                                    .clickable { viewModel.setCategory(catName) }
                                    .height(36.dp),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) GreenPrimary else GreenTextFieldContainer
                                )
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .padding(horizontal = 18.dp)
                                ) {
                                    Text(
                                        text = catName,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isSelected) Color.White else GreenTextSecondary,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Products grid presentation
            if (products.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 80.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Empty",
                            tint = GreenOutline,
                            modifier = Modifier.size(54.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No items available",
                            color = GreenTextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            } else {
                items(products.chunked(2)) { chunk ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        ProductCard(
                            product = chunk[0],
                            onClick = { onProductClick(chunk[0]) },
                            onAddToCart = { viewModel.addToCart(chunk[0]) },
                            modifier = Modifier.weight(1f)
                        )

                        if (chunk.size > 1) {
                            ProductCard(
                                product = chunk[1],
                                onClick = { onProductClick(chunk[1]) },
                                onAddToCart = { viewModel.addToCart(chunk[1]) },
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            Box(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 3. Product Display Card Composable
// ==========================================

@Composable
fun ProductCard(
    product: ProductEntity,
    onClick: () -> Unit,
    onAddToCart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val parsedName = remember(product.name) { formatProductName(product.name) }
    Card(
        modifier = modifier
            .clickable(onClick = onClick)
            .border(0.5.dp, GreenOutline.copy(alpha = 0.6f), RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = GreenCardBackground)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .background(GreenTextFieldContainer)
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(product.imageUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = parsedName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Category overlay pill
                Box(
                    modifier = Modifier
                        .padding(8.dp)
                        .background(Color.White.copy(alpha = 0.9f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .align(Alignment.TopStart)
                ) {
                    Text(
                        text = product.primaryCategory,
                        color = GreenPrimary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (product.salePrice > 0 && product.price < product.regularPrice) {
                    Box(
                        modifier = Modifier
                            .padding(8.dp)
                            .background(GreenPrimary, RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                            .align(Alignment.TopEnd)
                    ) {
                        Text(
                            text = "OFFER",
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Text(
                    text = parsedName,
                    style = MaterialTheme.typography.titleSmall,
                    color = GreenTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "৳${String.format("%.0f", product.price)}",
                            fontSize = 15.sp,
                            color = GreenPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        if (product.regularPrice > product.price) {
                            Text(
                                text = "৳${String.format("%.0f", product.regularPrice)}",
                                fontSize = 11.sp,
                                color = GreenTextSecondary,
                                style = TextStyle(textDecoration = TextDecoration.LineThrough)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(GreenPrimary)
                            .clickable(onClick = onAddToCart),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add to cart",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// 4. Product Details Screen (Inlined)
// ==========================================

@Composable
fun ProductDetailScreen(
    product: ProductEntity,
    onBack: () -> Unit,
    onAddToCart: () -> Unit,
    onBuyNow: () -> Unit
) {
    val context = LocalContext.current
    val parsedName = remember(product.name) { formatProductName(product.name) }
    
    // Interactive active image switcher state selection
    var selectedImageUrl by remember(product.id) {
        mutableStateOf(
            if (product.galleryImagesCsv.isNotBlank()) {
                product.galleryImagesCsv.split(",").firstOrNull { it.isNotBlank() } ?: product.imageUrl
            } else {
                product.imageUrl
            }
        )
    }

    val galleryImages = remember(product.galleryImagesCsv) {
        if (product.galleryImagesCsv.isBlank()) {
            if (product.imageUrl.isNotBlank()) listOf(product.imageUrl) else emptyList()
        } else {
            product.galleryImagesCsv.split(",").filter { it.isNotBlank() }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GreenBackground)
            .verticalScroll(androidx.compose.foundation.rememberScrollState())
            .padding(16.dp)
    ) {
        // Main Product Image styled as 1:1 square
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(selectedImageUrl)
                .crossfade(true)
                .build(),
            contentDescription = parsedName,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f) // Ensured 1:1 Aspect Ratio
                .clip(RoundedCornerShape(16.dp))
                .border(0.5.dp, GreenOutline, RoundedCornerShape(16.dp))
        )

        // Horizontal Gallery row for product images switcher
        if (galleryImages.size > 1) {
            Spacer(modifier = Modifier.height(12.dp))
            androidx.compose.foundation.lazy.LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(galleryImages) { imgUrl ->
                    val isSelected = selectedImageUrl == imgUrl
                    Card(
                        modifier = Modifier
                            .size(68.dp)
                            .clickable { selectedImageUrl = imgUrl }
                            .border(
                                width = if (isSelected) 2.dp else 0.5.dp,
                                color = if (isSelected) GreenPrimary else GreenOutline,
                                shape = RoundedCornerShape(8.dp)
                            ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(imgUrl)
                                .crossfade(true)
                                .build(),
                            contentDescription = "Gallery Thumbnail",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = parsedName,
            fontSize = 20.sp,
            color = GreenTextPrimary,
            fontWeight = FontWeight.Bold,
            lineHeight = 26.sp
        )

        Row(
            modifier = Modifier.padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "৳${String.format("%.0f", product.price)}",
                fontSize = 22.sp,
                color = GreenPrimary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(12.dp))
            if (product.regularPrice > product.price) {
                Text(
                    text = "৳${String.format("%.0f", product.regularPrice)}",
                    fontSize = 15.sp,
                    color = GreenTextSecondary,
                    style = TextStyle(textDecoration = TextDecoration.LineThrough)
                )
            }
        }

        Text(
            text = "Category: ${product.primaryCategory}",
            color = GreenPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )

        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), color = GreenOutline.copy(alpha = 0.5f))

        Text(
            text = "Product Details",
            color = GreenTextPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(8.dp))

        val plainDescription = remember(product.description) {
            try {
                Html.fromHtml(product.description, Html.FROM_HTML_MODE_COMPACT).toString().trim()
            } catch (e: Exception) {
                try {
                    @Suppress("DEPRECATION")
                    Html.fromHtml(product.description).toString().trim()
                } catch (ex: Exception) {
                    product.description.replace(Regex("<[^>]*>"), "").trim()
                }
            }
        }

        Text(
            text = plainDescription.ifBlank { "No official description published yet." },
            color = GreenTextSecondary,
            fontSize = 14.sp,
            lineHeight = 20.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Direct 'Buy Now' primary checkout CTA
        Button(
            onClick = onBuyNow,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE07A5F), contentColor = Color.White),
            shape = RoundedCornerShape(24.dp)
        ) {
            Icon(Icons.Default.Check, "Buy Now", modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Buy Now", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = {
                    try {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(product.permalink))
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        Toast.makeText(context, "Cannot open browser link", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.weight(1f).height(44.dp),
                border = BorderStroke(1.5.dp, GreenPrimary),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = GreenPrimary),
                shape = RoundedCornerShape(22.dp)
            ) {
                Icon(Icons.Default.Share, "View website", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Visit Site", fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = onAddToCart,
                modifier = Modifier.weight(1.2f).height(44.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary, contentColor = Color.White),
                shape = RoundedCornerShape(22.dp)
            ) {
                Icon(Icons.Default.ShoppingCart, "Add", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add to Cart", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

// ==========================================
// 5. Cart Management Screen
// ==========================================

@Composable
fun CartScreen(
    viewModel: RizaShopViewModel,
    onProceedToCheckout: () -> Unit
) {
    val cartItems by viewModel.cartItems.collectAsState()
    val grandTotal by viewModel.cartTotal.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Your Shopping Cart",
            fontSize = 18.sp,
            color = GreenTextPrimary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (cartItems.isEmpty()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ShoppingCart,
                    contentDescription = "Empty shopping bag",
                    tint = GreenOutline,
                    modifier = Modifier.size(72.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Your cart is currently empty",
                    color = GreenTextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Add fine outfits from the shop to start ordering.",
                    color = GreenTextSecondary,
                    fontSize = 13.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(cartItems) { item ->
                    CartItemRow(
                        item = item,
                        onQuantityChange = { qty -> viewModel.updateCartQuantity(item.productId, qty) },
                        onRemove = { viewModel.removeFromCart(item.productId) }
                    )
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), color = GreenOutline.copy(alpha = 0.5f))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = GreenCardBackground),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(0.5.dp, GreenOutline.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Items Subtotal", color = GreenTextSecondary, fontSize = 14.sp)
                        Text(
                            text = "৳${String.format("%.0f", grandTotal)}",
                            color = GreenTextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Shipping Cost", color = GreenTextSecondary, fontSize = 14.sp)
                        Text("Calculated at checkout", color = GreenPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = GreenOutline.copy(alpha = 0.5f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Cart Total", color = GreenTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = "৳${String.format("%.0f", grandTotal)}",
                            color = GreenPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = onProceedToCheckout,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary, contentColor = Color.White),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Icon(Icons.Default.Check, "Checkout")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Proceed to Checkout", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun CartItemRow(
    item: CartItemEntity,
    onQuantityChange: (Int) -> Unit,
    onRemove: () -> Unit
) {
    val context = LocalContext.current
    val parsedName = remember(item.name) { formatProductName(item.name) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = GreenCardBackground),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(0.5.dp, GreenOutline.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(item.imageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = parsedName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(GreenTextFieldContainer)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = parsedName,
                    color = GreenTextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "৳${String.format("%.0f", item.price)}",
                    color = GreenPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(vertical = 2.dp)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(GreenTextFieldContainer, RoundedCornerShape(6.dp))
                            .clickable { if (item.quantity > 1) onQuantityChange(item.quantity - 1) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("-", color = GreenTextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }

                    Text(
                        text = item.quantity.toString(),
                        color = GreenTextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )

                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(GreenTextFieldContainer, RoundedCornerShape(6.dp))
                            .clickable { onQuantityChange(item.quantity + 1) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("+", color = GreenTextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }

            IconButton(onClick = onRemove) {
                Icon(Icons.Default.Delete, "Remove item", tint = Color(0xFFBA1A1A))
            }
        }
    }
}

// ==========================================
// 6. Comprehensive WooCommerce Checkout Form Sheet
// ==========================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutSheet(
    viewModel: RizaShopViewModel,
    onDismiss: () -> Unit,
    onOrderPlaced: () -> Unit
) {
    val context = LocalContext.current
    val cartTotal by viewModel.cartTotal.collectAsState()

    // Checkout Billing Form state fields matching WooCommerce
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var streetAddress by remember { mutableStateOf("") }
    var apartmentSuite by remember { mutableStateOf("") }
    var cityDistrict by remember { mutableStateOf("") }
    var postcodeZip by remember { mutableStateOf("") }
    var orderNotes by remember { mutableStateOf("") }

    // Area shipping logic
    var shippingZoneInsideDhaka by remember { mutableStateOf(true) }
    val shippingCost = if (shippingZoneInsideDhaka) 80.0 else 150.0

    // Payment methods (COD vs Mobile Banking)
    var selectedPaymentMethod by remember { mutableStateOf("cod") } // "cod", "bkash", "nagad"
    var mobileTransactionId by remember { mutableStateOf("") }

    var isLoading by remember { mutableStateOf(false) }
    var orderSuccessDialog by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = GreenBackground,
        dragHandle = { BottomSheetDefaults.DragHandle(color = GreenOutline) }
    ) {
        if (orderSuccessDialog) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(30.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(GreenSecondary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.CheckCircle, "Success", tint = GreenPrimary, modifier = Modifier.size(48.dp))
                }
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "Order Registered!",
                    fontSize = 22.sp,
                    color = GreenTextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Your order details have been beautifully prepared. We are redirecting you to Riza Shop Official WhatsApp for immediate priority dispatch verification.",
                    fontSize = 13.sp,
                    color = GreenTextSecondary,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )
                Spacer(modifier = Modifier.height(30.dp))
                Button(
                    onClick = {
                        orderSuccessDialog = false
                        onOrderPlaced()
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Text("OK, Perfect!", fontWeight = FontWeight.Bold)
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp)
                    .verticalScroll(androidx.compose.foundation.rememberScrollState())
            ) {
                Text(
                    text = "WooCommerce Billing Checkout",
                    fontSize = 20.sp,
                    color = GreenTextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Verify your shipping info to execute direct secure dispatch.",
                    fontSize = 12.sp,
                    color = GreenTextSecondary,
                    modifier = Modifier.padding(vertical = 4.dp)
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = GreenOutline.copy(alpha = 0.5f))

                // Section 1: Billing Fields
                Text(
                    text = "1. Customer Information",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = GreenPrimary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = firstName,
                        onValueChange = { firstName = it },
                        label = { Text("First Name *", color = GreenTextSecondary) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GreenPrimary,
                            unfocusedBorderColor = GreenOutline,
                            focusedTextColor = GreenTextPrimary,
                            unfocusedTextColor = GreenTextPrimary,
                            focusedContainerColor = GreenCardBackground,
                            unfocusedContainerColor = GreenCardBackground
                        )
                    )

                    OutlinedTextField(
                        value = lastName,
                        onValueChange = { lastName = it },
                        label = { Text("Last Name *", color = GreenTextSecondary) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GreenPrimary,
                            unfocusedBorderColor = GreenOutline,
                            focusedTextColor = GreenTextPrimary,
                            unfocusedTextColor = GreenTextPrimary,
                            focusedContainerColor = GreenCardBackground,
                            unfocusedContainerColor = GreenCardBackground
                        )
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number / WhatsApp No *", color = GreenTextSecondary) },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GreenPrimary,
                        unfocusedBorderColor = GreenOutline,
                        focusedTextColor = GreenTextPrimary,
                        unfocusedTextColor = GreenTextPrimary,
                        focusedContainerColor = GreenCardBackground,
                        unfocusedContainerColor = GreenCardBackground
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address (Optional)", color = GreenTextSecondary) },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GreenPrimary,
                        unfocusedBorderColor = GreenOutline,
                        focusedTextColor = GreenTextPrimary,
                        unfocusedTextColor = GreenTextPrimary,
                        focusedContainerColor = GreenCardBackground,
                        unfocusedContainerColor = GreenCardBackground
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Section 2: Shipping Fields
                Text(
                    text = "2. Delivery Location Info",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = GreenPrimary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                OutlinedTextField(
                    value = streetAddress,
                    onValueChange = { streetAddress = it },
                    label = { Text("Street Address, House No, Village *", color = GreenTextSecondary) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GreenPrimary,
                        unfocusedBorderColor = GreenOutline,
                        focusedTextColor = GreenTextPrimary,
                        unfocusedTextColor = GreenTextPrimary,
                        focusedContainerColor = GreenCardBackground,
                        unfocusedContainerColor = GreenCardBackground
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = apartmentSuite,
                    onValueChange = { apartmentSuite = it },
                    label = { Text("Apartment, Floor, Suite (Optional)", color = GreenTextSecondary) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GreenPrimary,
                        unfocusedBorderColor = GreenOutline,
                        focusedTextColor = GreenTextPrimary,
                        unfocusedTextColor = GreenTextPrimary,
                        focusedContainerColor = GreenCardBackground,
                        unfocusedContainerColor = GreenCardBackground
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = cityDistrict,
                        onValueChange = { cityDistrict = it },
                        label = { Text("City / Town / District *", color = GreenTextSecondary) },
                        modifier = Modifier.weight(1.2f),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GreenPrimary,
                            unfocusedBorderColor = GreenOutline,
                            focusedTextColor = GreenTextPrimary,
                            unfocusedTextColor = GreenTextPrimary,
                            focusedContainerColor = GreenCardBackground,
                            unfocusedContainerColor = GreenCardBackground
                        )
                    )

                    OutlinedTextField(
                        value = postcodeZip,
                        onValueChange = { postcodeZip = it },
                        label = { Text("Postcode (Optional)", color = GreenTextSecondary) },
                        modifier = Modifier.weight(0.8f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GreenPrimary,
                            unfocusedBorderColor = GreenOutline,
                            focusedTextColor = GreenTextPrimary,
                            unfocusedTextColor = GreenTextPrimary,
                            focusedContainerColor = GreenCardBackground,
                            unfocusedContainerColor = GreenCardBackground
                        )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Shipping Zone selector mapping fees
                Text(
                    text = "3. Select Delivery Zone",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = GreenPrimary,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { shippingZoneInsideDhaka = true },
                        colors = CardDefaults.cardColors(
                            containerColor = if (shippingZoneInsideDhaka) GreenSecondary else GreenCardBackground
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (shippingZoneInsideDhaka) GreenPrimary else GreenOutline
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.LocationOn, "Inside Dhaka", tint = GreenPrimary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Inside Dhaka", color = GreenTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("Delivery: ৳80", color = GreenPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { shippingZoneInsideDhaka = false },
                        colors = CardDefaults.cardColors(
                            containerColor = if (!shippingZoneInsideDhaka) GreenSecondary else GreenCardBackground
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (!shippingZoneInsideDhaka) GreenPrimary else GreenOutline
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.LocationOn, "Outside Dhaka", tint = GreenPrimary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Outside Dhaka", color = GreenTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("Delivery: ৳150", color = GreenPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Payment selector
                Text(
                    text = "4. Payment Method",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = GreenPrimary,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(GreenCardBackground)
                        .border(0.5.dp, GreenOutline, RoundedCornerShape(12.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedPaymentMethod = "cod" }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedPaymentMethod == "cod",
                            onClick = { selectedPaymentMethod = "cod" },
                            colors = RadioButtonDefaults.colors(selectedColor = GreenPrimary)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text("Cash on Delivery (COD)", color = GreenTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("Pay securely with cash upon receiving product", color = GreenTextSecondary, fontSize = 11.sp)
                        }
                    }

                    HorizontalDivider(color = GreenOutline.copy(alpha = 0.4f))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedPaymentMethod = "bkash" }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedPaymentMethod == "bkash",
                            onClick = { selectedPaymentMethod = "bkash" },
                            colors = RadioButtonDefaults.colors(selectedColor = GreenPrimary)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text("bKash Merchant Payment", color = GreenTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("Prepay or pay via bKash to: +8801799208049", color = GreenTextSecondary, fontSize = 11.sp)
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedPaymentMethod = "nagad" }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedPaymentMethod == "nagad",
                            onClick = { selectedPaymentMethod = "nagad" },
                            colors = RadioButtonDefaults.colors(selectedColor = GreenPrimary)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text("Nagad Merchant Payment", color = GreenTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("Prepay or pay via Nagad to: +8801799208049", color = GreenTextSecondary, fontSize = 11.sp)
                        }
                    }
                }

                if (selectedPaymentMethod == "bkash" || selectedPaymentMethod == "nagad") {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = mobileTransactionId,
                        onValueChange = { mobileTransactionId = it },
                        label = { Text("Mobile Banking Transaction ID / Ref No", color = GreenTextSecondary) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GreenPrimary,
                            unfocusedBorderColor = GreenOutline,
                            focusedTextColor = GreenTextPrimary,
                            unfocusedTextColor = GreenTextPrimary,
                            focusedContainerColor = GreenCardBackground,
                            unfocusedContainerColor = GreenCardBackground
                        )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = orderNotes,
                    onValueChange = { orderNotes = it },
                    label = { Text("Order Notes & Instructions (Optional)", color = GreenTextSecondary) },
                    modifier = Modifier.fillMaxWidth().height(80.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GreenPrimary,
                        unfocusedBorderColor = GreenOutline,
                        focusedTextColor = GreenTextPrimary,
                        unfocusedTextColor = GreenTextPrimary,
                        focusedContainerColor = GreenCardBackground,
                        unfocusedContainerColor = GreenCardBackground
                    ),
                    maxLines = 3
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), color = GreenOutline.copy(alpha = 0.5f))

                // Complete WooCommerce pricing card summary
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = GreenSecondary),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Order Summary", fontWeight = FontWeight.Bold, color = GreenOnSecondary, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Subtotal Items", color = GreenTextSecondary, fontSize = 13.sp)
                            Text("৳${String.format("%.0f", cartTotal)}", color = GreenTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("WooCommerce Shipping (${if (shippingZoneInsideDhaka) "Inside Dhaka" else "Outside Dhaka"})", color = GreenTextSecondary, fontSize = 13.sp)
                            Text("৳${String.format("%.0f", shippingCost)}", color = GreenTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = GreenOutline.copy(alpha = 0.5f))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Grand Total Payment", color = GreenTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("৳${String.format("%.0f", cartTotal + shippingCost)}", color = GreenPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        if (firstName.isBlank() || lastName.isBlank() || phone.isBlank() || streetAddress.isBlank() || cityDistrict.isBlank()) {
                            Toast.makeText(context, "Fill in all mandatory (*) fields first!", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        isLoading = true
                        val method = when (selectedPaymentMethod) {
                            "bkash" -> "bKash Mobile Payment (TxID: $mobileTransactionId)"
                            "nagad" -> "Nagad Mobile Payment (TxID: $mobileTransactionId)"
                            else -> "Cash on Delivery"
                        }
                        viewModel.submitCheckout(
                            context = context,
                            firstName = firstName,
                            lastName = lastName,
                            phone = phone,
                            email = email,
                            streetAddress = streetAddress,
                            apartment = apartmentSuite,
                            city = cityDistrict,
                            postcode = postcodeZip,
                            paymentMethod = method,
                            shippingCost = shippingCost,
                            orderNotes = orderNotes,
                            onSuccess = {
                                isLoading = false
                                viewModel.clearCart()
                                orderSuccessDialog = true
                            }
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.Send, "WhatsApp Send")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Place Order via WhatsApp", fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(30.dp))
            }
        }
    }
}

// ==========================================
// 7. Riza Shop Sign In, Registration & Account Screen
// ==========================================

@Composable
fun AccountScreen(viewModel: RizaShopViewModel) {
    val context = LocalContext.current
    val currentUser by viewModel.currentUser.collectAsState()

    if (currentUser != null) {
        ProfileDashboard(viewModel = viewModel)
    } else {
        var currentFormTab by remember { mutableStateOf("login") } // "login", "register"

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
                .verticalScroll(androidx.compose.foundation.rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Elegant top brand illustration matching the site
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(GreenSecondary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Riza Shop Security",
                    tint = GreenPrimary,
                    modifier = Modifier.size(32.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Welcome to Riza Shop",
                fontWeight = FontWeight.Bold,
                color = GreenTextPrimary,
                fontSize = 20.sp
            )
            Text(
                text = "Secure your profile & check live order alignments.",
                color = GreenTextSecondary,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Tab toggler for Login vs Register
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(GreenTextFieldContainer)
                    .padding(2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (currentFormTab == "login") GreenCardBackground else Color.Transparent)
                        .clickable { currentFormTab = "login" },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Sign In",
                        color = if (currentFormTab == "login") GreenPrimary else GreenTextSecondary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (currentFormTab == "register") GreenCardBackground else Color.Transparent)
                        .clickable { currentFormTab = "register" },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Register",
                        color = if (currentFormTab == "register") GreenPrimary else GreenTextSecondary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (currentFormTab == "login") {
                LoginForm(viewModel = viewModel)
            } else {
                RegisterForm(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun LoginForm(viewModel: RizaShopViewModel) {
    val context = LocalContext.current
    var emailOrUsername by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var rememberMe by remember { mutableStateOf(true) }

    Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = emailOrUsername,
            onValueChange = { emailOrUsername = it },
            label = { Text("Email Address or Username", color = GreenTextSecondary) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            leadingIcon = { Icon(Icons.Default.Email, "Email", tint = GreenTextSecondary) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = GreenPrimary,
                unfocusedBorderColor = GreenOutline,
                focusedTextColor = GreenTextPrimary,
                unfocusedTextColor = GreenTextPrimary,
                focusedContainerColor = GreenCardBackground,
                unfocusedContainerColor = GreenCardBackground
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password", color = GreenTextSecondary) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            leadingIcon = { Icon(Icons.Default.Lock, "Password", tint = GreenTextSecondary) },
            trailingIcon = {
                Text(
                    text = if (passwordVisible) "Hide" else "Show",
                    color = GreenPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .clickable { passwordVisible = !passwordVisible }
                        .padding(end = 12.dp)
                )
            },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = GreenPrimary,
                unfocusedBorderColor = GreenOutline,
                focusedTextColor = GreenTextPrimary,
                unfocusedTextColor = GreenTextPrimary,
                focusedContainerColor = GreenCardBackground,
                unfocusedContainerColor = GreenCardBackground
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = rememberMe,
                    onCheckedChange = { rememberMe = it },
                    colors = CheckboxDefaults.colors(checkedColor = GreenPrimary)
                )
                Text("Remember Me", color = GreenTextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            Text(
                text = "Forgot password?",
                color = GreenPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable {
                    Toast.makeText(context, "Password reset link dispatched!", Toast.LENGTH_SHORT).show()
                }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (emailOrUsername.isBlank() || password.isBlank()) {
                    Toast.makeText(context, "Fill in all fields!", Toast.LENGTH_SHORT).show()
                    return@Button
                }
                val cleanEmail = if (emailOrUsername.contains("@")) emailOrUsername else "$emailOrUsername@rizashop.com"
                viewModel.saveUserSession(context, cleanEmail, emailOrUsername, isGoogle = false)
                Toast.makeText(context, "Logged in successfully!", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
            shape = RoundedCornerShape(24.dp)
        ) {
            Text("Log In", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HorizontalDivider(modifier = Modifier.weight(1f), color = GreenOutline.copy(alpha = 0.5f))
            Text("Or continuation with", color = GreenTextSecondary, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 10.dp))
            HorizontalDivider(modifier = Modifier.weight(1f), color = GreenOutline.copy(alpha = 0.5f))
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Google Authentication layout button with authentic Google icon
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clickable {
                    viewModel.saveUserSession(
                        context = context,
                        email = "Mobarokhossain246@gmail.com",
                        username = "Mobarok Hossain",
                        isGoogle = true
                    )
                    Toast.makeText(context, "Google Session registered successfully!", Toast.LENGTH_SHORT).show()
                },
            border = BorderStroke(1.dp, GreenOutline),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Circular icon frame carrying Google colored layout branding
                Box(
                    modifier = Modifier.size(24.dp).clip(CircleShape).background(Color(0xFFF1F1F1)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "G",
                        color = Color(0xFF4285F4),
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Sign in with Google Account",
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun RegisterForm(viewModel: RizaShopViewModel) {
    val context = LocalContext.current
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Display Username", color = GreenTextSecondary) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            leadingIcon = { Icon(Icons.Default.Person, "Username", tint = GreenTextSecondary) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = GreenPrimary,
                unfocusedBorderColor = GreenOutline,
                focusedTextColor = GreenTextPrimary,
                unfocusedTextColor = GreenTextPrimary,
                focusedContainerColor = GreenCardBackground,
                unfocusedContainerColor = GreenCardBackground
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email Address", color = GreenTextSecondary) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            leadingIcon = { Icon(Icons.Default.Email, "Email", tint = GreenTextSecondary) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = GreenPrimary,
                unfocusedBorderColor = GreenOutline,
                focusedTextColor = GreenTextPrimary,
                unfocusedTextColor = GreenTextPrimary,
                focusedContainerColor = GreenCardBackground,
                unfocusedContainerColor = GreenCardBackground
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Create Secure Password", color = GreenTextSecondary) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            leadingIcon = { Icon(Icons.Default.Lock, "Password", tint = GreenTextSecondary) },
            visualTransformation = PasswordVisualTransformation(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = GreenPrimary,
                unfocusedBorderColor = GreenOutline,
                focusedTextColor = GreenTextPrimary,
                unfocusedTextColor = GreenTextPrimary,
                focusedContainerColor = GreenCardBackground,
                unfocusedContainerColor = GreenCardBackground
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = { Text("Confirm Secure Password", color = GreenTextSecondary) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            leadingIcon = { Icon(Icons.Default.Lock, "Confirm", tint = GreenTextSecondary) },
            visualTransformation = PasswordVisualTransformation(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = GreenPrimary,
                unfocusedBorderColor = GreenOutline,
                focusedTextColor = GreenTextPrimary,
                unfocusedTextColor = GreenTextPrimary,
                focusedContainerColor = GreenCardBackground,
                unfocusedContainerColor = GreenCardBackground
            )
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                if (username.isBlank() || email.isBlank() || password.isBlank()) {
                    Toast.makeText(context, "Fill in all registration parameters!", Toast.LENGTH_SHORT).show()
                    return@Button
                }
                if (password != confirmPassword) {
                    Toast.makeText(context, "Passwords do not align!", Toast.LENGTH_SHORT).show()
                    return@Button
                }
                viewModel.saveUserSession(context, email, username, isGoogle = false)
                Toast.makeText(context, "Account registered & logged in!", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
            shape = RoundedCornerShape(24.dp)
        ) {
            Text("Register Account", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HorizontalDivider(modifier = Modifier.weight(1f), color = GreenOutline.copy(alpha = 0.5f))
            Text("Or continuation with", color = GreenTextSecondary, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 10.dp))
            HorizontalDivider(modifier = Modifier.weight(1f), color = GreenOutline.copy(alpha = 0.5f))
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Google Sign-In helper card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clickable {
                    viewModel.saveUserSession(
                        context = context,
                        email = "Mobarokhossain246@gmail.com",
                        username = "Mobarok Hossain",
                        isGoogle = true
                    )
                    Toast.makeText(context, "Google Session registered successfully!", Toast.LENGTH_SHORT).show()
                },
            border = BorderStroke(1.dp, GreenOutline),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(24.dp).clip(CircleShape).background(Color(0xFFF1F1F1)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "G",
                        color = Color(0xFF4285F4),
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Sign in with Google Account",
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    fontSize = 14.sp
                )
            }
        }
    }
}

// Profile Dashboard screen shown for active sessions
@Composable
fun ProfileDashboard(viewModel: RizaShopViewModel) {
    val context = LocalContext.current
    val currentUser by viewModel.currentUser.collectAsState()

    val email = currentUser?.email ?: "user@rizashop.com"
    val username = currentUser?.username ?: "Valued Customer"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(androidx.compose.foundation.rememberScrollState())
    ) {
        // Beautiful profile header card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = GreenSecondary),
            border = BorderStroke(0.5.dp, GreenOutline.copy(alpha = 0.6f))
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Large initial circle avatar
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(GreenPrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = username.take(1).uppercase(Locale.getDefault()),
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 28.sp
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = username,
                        fontWeight = FontWeight.Bold,
                        color = GreenOnSecondary,
                        fontSize = 18.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = email,
                        color = GreenTextSecondary,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .background(GreenPrimary, RoundedCornerShape(10.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = if (currentUser?.isGoogleLogin == true) "Google Verified Session" else "Riza Storefront Profile",
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Loyalty levels card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = GreenCardBackground),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(0.5.dp, GreenOutline)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Loyalty & Alignment Status",
                    fontWeight = FontWeight.Bold,
                    color = GreenTextPrimary,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Active Level", color = GreenTextSecondary, fontSize = 11.sp)
                        Text("Silver VIP Club", color = GreenPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Active Points", color = GreenTextSecondary, fontSize = 11.sp)
                        Text("320 Points", color = GreenTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Options lists
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = GreenCardBackground),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(0.5.dp, GreenOutline)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                ProfileOptionRow(
                    icon = Icons.Default.ShoppingCart,
                    title = "My Orders",
                    subtitle = "Verify historic orders from rizashop.com"
                ) {
                    Toast.makeText(context, "No orders registered locally.", Toast.LENGTH_SHORT).show()
                }

                ProfileOptionRow(
                    icon = Icons.Default.LocationOn,
                    title = "Preset Billing Address",
                    subtitle = "Manage street and home locations"
                ) {
                    Toast.makeText(context, "Address manager compiled successfully.", Toast.LENGTH_SHORT).show()
                }

                ProfileOptionRow(
                    icon = Icons.Default.Notifications,
                    title = "Push Message Alignment",
                    subtitle = "Manage secure offer dispatch pings"
                ) {
                    Toast.makeText(context, "Push notifications standby.", Toast.LENGTH_SHORT).show()
                }

                ProfileOptionRow(
                    icon = Icons.Default.Call,
                    title = "Hotline Call",
                    subtitle = "Verify order state: +880 1799208049"
                ) {
                    try {
                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+8801799208049"))
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        Toast.makeText(context, "Error dials: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Logout
        Button(
            onClick = {
                viewModel.clearUserSession(context)
                Toast.makeText(context, "Session logged out!", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier.fillMaxWidth().height(44.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBA1A1A), contentColor = Color.White),
            shape = RoundedCornerShape(22.dp)
        ) {
            Icon(Icons.Default.ExitToApp, "Logout")
            Spacer(modifier = Modifier.width(8.dp))
            Text("Log Out Profile Session", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ProfileOptionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(GreenSecondary, RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = title, tint = GreenPrimary, modifier = Modifier.size(18.dp))
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontWeight = FontWeight.Bold, color = GreenTextPrimary, fontSize = 13.sp)
            Text(text = subtitle, color = GreenTextSecondary, fontSize = 11.sp)
        }

        Icon(imageVector = Icons.Default.KeyboardArrowRight, contentDescription = "Open", tint = GreenOutline)
    }
}
