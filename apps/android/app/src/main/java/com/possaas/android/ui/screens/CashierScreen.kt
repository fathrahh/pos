package com.possaas.android.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Payment
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.possaas.android.domain.model.CartItem
import com.possaas.android.domain.model.OrderType
import com.possaas.android.domain.model.PricingCalculator
import com.possaas.android.domain.model.Product
import com.possaas.android.ui.components.PiloFilterPill
import com.possaas.android.ui.components.PiloLimeButton
import com.possaas.android.ui.components.PiloSecondaryButton
import com.possaas.android.ui.components.PiloSegmentedControl
import com.possaas.android.ui.components.PiloStatusPill
import com.possaas.android.ui.components.PiloTextField
import com.possaas.android.ui.components.PiloTwoToneTitle
import com.possaas.android.ui.state.PosUiState
import com.possaas.android.ui.theme.PiloColors
import com.possaas.android.ui.theme.tabularNums

@Composable
fun CashierScreen(
    uiState: PosUiState,
    onSelectCategory: (String?) -> Unit,
    onSearchChange: (String) -> Unit,
    onProductTap: (Product) -> Unit,
    onEditCartItem: (CartItem) -> Unit,
    onIncrementCartItem: (String) -> Unit,
    onDecrementCartItem: (String) -> Unit,
    onRemoveCartItem: (String) -> Unit,
    onClearCart: () -> Unit,
    onOrderTypeChange: (OrderType) -> Unit,
    onTableNumberChange: (String) -> Unit,
    onCustomerNameChange: (String) -> Unit,
    onDiscountChange: (Long) -> Unit,
    onOpenCheckout: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showDiscountDialog by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(PiloColors.CanvasLight)
    ) {
        val isSplitTablet = maxWidth >= 680.dp
        var compactPane by remember { mutableIntStateOf(0) }

        if (isSplitTablet) {
            Row(modifier = Modifier.fillMaxSize()) {
                CatalogPane(
                    uiState = uiState,
                    onSelectCategory = onSelectCategory,
                    onSearchChange = onSearchChange,
                    onProductTap = onProductTap,
                    modifier = Modifier
                        .weight(0.60f)
                        .fillMaxHeight()
                )
                VerticalDivider(color = PiloColors.HairlineLight)
                CartPane(
                    uiState = uiState,
                    onEditCartItem = onEditCartItem,
                    onIncrementCartItem = onIncrementCartItem,
                    onDecrementCartItem = onDecrementCartItem,
                    onRemoveCartItem = onRemoveCartItem,
                    onClearCart = onClearCart,
                    onOrderTypeChange = onOrderTypeChange,
                    onTableNumberChange = onTableNumberChange,
                    onCustomerNameChange = onCustomerNameChange,
                    onOpenDiscountDialog = { showDiscountDialog = true },
                    onOpenCheckout = onOpenCheckout,
                    modifier = Modifier
                        .weight(0.40f)
                        .widthIn(min = 330.dp)
                        .fillMaxHeight()
                )
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    PiloSegmentedControl(
                        items = listOf(0, 1),
                        selectedItem = compactPane,
                        labelProvider = { idx ->
                            if (idx == 0) "Menu (${uiState.filteredProducts.size})" else "Pesanan (${uiState.totals.itemCount})"
                        },
                        onSelect = { compactPane = it }
                    )
                }
                if (compactPane == 0) {
                    CatalogPane(
                        uiState = uiState,
                        onSelectCategory = onSelectCategory,
                        onSearchChange = onSearchChange,
                        onProductTap = onProductTap,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    CartPane(
                        uiState = uiState,
                        onEditCartItem = onEditCartItem,
                        onIncrementCartItem = onIncrementCartItem,
                        onDecrementCartItem = onDecrementCartItem,
                        onRemoveCartItem = onRemoveCartItem,
                        onClearCart = onClearCart,
                        onOrderTypeChange = onOrderTypeChange,
                        onTableNumberChange = onTableNumberChange,
                        onCustomerNameChange = onCustomerNameChange,
                        onOpenDiscountDialog = { showDiscountDialog = true },
                        onOpenCheckout = onOpenCheckout,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    if (showDiscountDialog) {
        DiscountDialog(
            subtotal = uiState.totals.subtotal,
            currentDiscount = uiState.discountAmount,
            onDismiss = { showDiscountDialog = false },
            onApply = { amount ->
                onDiscountChange(amount)
                showDiscountDialog = false
            }
        )
    }
}

@Composable
private fun CatalogPane(
    uiState: PosUiState,
    onSelectCategory: (String?) -> Unit,
    onSearchChange: (String) -> Unit,
    onProductTap: (Product) -> Unit,
    modifier: Modifier = Modifier
) {
    val qtyByProductId = remember(uiState.cartItems) {
        uiState.cartItems.groupBy { it.productId }.mapValues { (_, items) -> items.sumOf { it.quantity } }
    }

    val nameParts = remember(uiState.storeSettings.storeName) {
        val trimmed = uiState.storeSettings.storeName.trim()
        val firstSpace = trimmed.indexOf(' ')
        if (firstSpace > 0) {
            trimmed.substring(0, firstSpace) to trimmed.substring(firstSpace + 1)
        } else {
            trimmed to ""
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PiloColors.CanvasLight)
            .padding(horizontal = 22.dp, vertical = 18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PiloTwoToneTitle(
                        primary = nameParts.first,
                        secondary = nameParts.second
                    )
                    PiloStatusPill(text = "Offline Mode")
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Pilih menu untuk ditambahkan ke pesanan",
                    style = MaterialTheme.typography.bodySmall,
                    color = PiloColors.TextSecondary
                )
            }

            Spacer(Modifier.width(16.dp))

            PiloTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchChange,
                placeholder = "Cari menu atau SKU...",
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = PiloColors.MidGray) },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Rounded.Clear, contentDescription = "Bersihkan")
                        }
                    }
                },
                modifier = Modifier.widthIn(min = 240.dp, max = 310.dp)
            )
        }

        Spacer(Modifier.height(14.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 2.dp)
        ) {
            item {
                PiloFilterPill(
                    text = "Semua",
                    selected = uiState.selectedCategoryId == null,
                    onClick = { onSelectCategory(null) }
                )
            }
            items(uiState.categories, key = { it.id }) { category ->
                PiloFilterPill(
                    text = category.name,
                    selected = uiState.selectedCategoryId == category.id,
                    onClick = {
                        onSelectCategory(if (uiState.selectedCategoryId == category.id) null else category.id)
                    }
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        if (uiState.filteredProducts.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.RestaurantMenu,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = PiloColors.MidGray
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Tidak ada menu yang cocok",
                        style = MaterialTheme.typography.titleMedium,
                        color = PiloColors.TextSecondary
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 192.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(uiState.filteredProducts, key = { it.id }) { product ->
                    ProductGridCard(
                        product = product,
                        inCartQuantity = qtyByProductId[product.id] ?: 0,
                        onClick = { onProductTap(product) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ProductGridCard(
    product: Product,
    inCartQuantity: Int,
    onClick: () -> Unit
) {
    val isOutOfStock = product.trackStock && product.totalStock <= 0
    val isSelected = inCartQuantity > 0

    Surface(
        onClick = onClick,
        enabled = !isOutOfStock,
        shape = RoundedCornerShape(22.dp),
        color = if (isOutOfStock) PiloColors.SurfaceSubtle else PiloColors.PureWhite,
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) PiloColors.Black else PiloColors.HairlineLight
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(168.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = product.categoryName.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = PiloColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (isSelected) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = PiloColors.Black
                    ) {
                        Text(
                            text = "${inCartQuantity}x",
                            style = MaterialTheme.typography.labelSmall.tabularNums(),
                            fontWeight = FontWeight.Bold,
                            color = PiloColors.ElectricGreen,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                } else if (product.trackStock) {
                    val stockColor = when {
                        product.totalStock <= 0 -> PiloColors.ErrorRed
                        product.totalStock <= 10 -> PiloColors.WarningAmber
                        else -> PiloColors.TextSecondary
                    }
                    Text(
                        text = if (product.totalStock <= 0) "Habis" else "Stok ${product.totalStock}",
                        style = MaterialTheme.typography.labelSmall.tabularNums(),
                        color = stockColor
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isOutOfStock) PiloColors.MidGray else PiloColors.Black,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                val subtitle = buildString {
                    if (product.hasMultipleVariants) {
                        append("${product.variants.size} varian")
                    }
                    if (product.modifierGroups.isNotEmpty()) {
                        if (isNotEmpty()) append(" • ")
                        append("Bisa kustomisasi")
                    }
                    if (isEmpty()) {
                        append("Tap untuk tambah")
                    }
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = PiloColors.MidGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (product.hasMultipleVariants) {
                        "Mulai ${PricingCalculator.formatRupiah(product.displayPrice)}"
                    } else {
                        PricingCalculator.formatRupiah(product.displayPrice)
                    },
                    style = MaterialTheme.typography.titleSmall.tabularNums(),
                    fontWeight = FontWeight.Bold,
                    color = if (isOutOfStock) PiloColors.MidGray else PiloColors.Black
                )

                Surface(
                    onClick = onClick,
                    enabled = !isOutOfStock,
                    shape = CircleShape,
                    color = when {
                        isOutOfStock -> PiloColors.HairlineLight
                        isSelected -> PiloColors.ElectricGreen
                        else -> PiloColors.Black
                    },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Tambah ${product.name}",
                        tint = when {
                            isOutOfStock -> PiloColors.MidGray
                            isSelected -> PiloColors.Black
                            else -> PiloColors.ElectricGreen
                        },
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CartPane(
    uiState: PosUiState,
    onEditCartItem: (CartItem) -> Unit,
    onIncrementCartItem: (String) -> Unit,
    onDecrementCartItem: (String) -> Unit,
    onRemoveCartItem: (String) -> Unit,
    onClearCart: () -> Unit,
    onOrderTypeChange: (OrderType) -> Unit,
    onTableNumberChange: (String) -> Unit,
    onCustomerNameChange: (String) -> Unit,
    onOpenDiscountDialog: () -> Unit,
    onOpenCheckout: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = PiloColors.PureWhite
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PiloTwoToneTitle(primary = "Pesanan", secondary = "Aktif")
                    if (uiState.totals.itemCount > 0) {
                        Spacer(Modifier.width(10.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = PiloColors.Black
                        ) {
                            Text(
                                text = uiState.totals.itemCount.toString(),
                                style = MaterialTheme.typography.labelMedium.tabularNums(),
                                fontWeight = FontWeight.Bold,
                                color = PiloColors.ElectricGreen,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                if (uiState.cartItems.isNotEmpty()) {
                    TextButton(onClick = onClearCart) {
                        Text(
                            text = "Kosongkan",
                            color = PiloColors.TextSecondary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Order Type + Table / Customer
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PiloSegmentedControl(
                    items = OrderType.entries,
                    selectedItem = uiState.orderType,
                    labelProvider = { it.label },
                    onSelect = onOrderTypeChange
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (uiState.orderType == OrderType.DINE_IN) {
                        PiloTextField(
                            value = uiState.tableNumber,
                            onValueChange = onTableNumberChange,
                            label = "No. Meja",
                            placeholder = "Meja 01",
                            modifier = Modifier.weight(0.45f)
                        )
                        PiloTextField(
                            value = uiState.customerName,
                            onValueChange = onCustomerNameChange,
                            label = "Pelanggan",
                            placeholder = "Opsional",
                            modifier = Modifier.weight(0.55f)
                        )
                    } else {
                        PiloTextField(
                            value = uiState.customerName,
                            onValueChange = onCustomerNameChange,
                            label = "Nama Pelanggan / Catatan",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = PiloColors.HairlineLight)

            // Cart Item List
            if (uiState.cartItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            shape = CircleShape,
                            color = PiloColors.SurfaceSubtle,
                            modifier = Modifier.size(64.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ShoppingCart,
                                contentDescription = null,
                                tint = PiloColors.MidGray,
                                modifier = Modifier.padding(18.dp)
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "Keranjang masih kosong",
                            style = MaterialTheme.typography.titleMedium,
                            color = PiloColors.Black
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Tap menu di sebelah kiri untuk mulai mencatat pesanan.",
                            style = MaterialTheme.typography.bodySmall,
                            color = PiloColors.TextSecondary
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(uiState.cartItems, key = { it.cartKey }) { item ->
                        CartItemCard(
                            item = item,
                            onEdit = { onEditCartItem(item) },
                            onIncrement = { onIncrementCartItem(item.cartKey) },
                            onDecrement = { onDecrementCartItem(item.cartKey) },
                            onRemove = { onRemoveCartItem(item.cartKey) }
                        )
                    }
                }
            }

            // Signature Pilo Black Checkout Card
            Surface(
                color = PiloColors.Black,
                shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Subtotal",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PiloColors.MidGray
                        )
                        Text(
                            text = PricingCalculator.formatRupiah(uiState.totals.subtotal),
                            style = MaterialTheme.typography.bodyMedium.tabularNums(),
                            color = PiloColors.PureWhite
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = { if (uiState.cartItems.isNotEmpty()) onOpenDiscountDialog() },
                            enabled = uiState.cartItems.isNotEmpty(),
                            shape = RoundedCornerShape(50),
                            color = PiloColors.DarkSurface
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalOffer,
                                    contentDescription = null,
                                    tint = PiloColors.ElectricGreen,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (uiState.totals.discountAmount > 0L) "Ubah Diskon" else "Tambah Diskon",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (uiState.cartItems.isNotEmpty()) PiloColors.PureWhite else PiloColors.MidGray
                                )
                            }
                        }

                        if (uiState.totals.discountAmount > 0L) {
                            Text(
                                text = "-${PricingCalculator.formatRupiah(uiState.totals.discountAmount)}",
                                style = MaterialTheme.typography.bodyMedium.tabularNums(),
                                color = PiloColors.ElectricGreen
                            )
                        } else {
                            Text(
                                text = "Rp 0",
                                style = MaterialTheme.typography.bodySmall.tabularNums(),
                                color = PiloColors.MidGray
                            )
                        }
                    }

                    if (uiState.totals.taxRatePercent > 0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Pajak (${uiState.totals.taxRatePercent}%)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = PiloColors.MidGray
                            )
                            Text(
                                text = PricingCalculator.formatRupiah(uiState.totals.taxAmount),
                                style = MaterialTheme.typography.bodyMedium.tabularNums(),
                                color = PiloColors.PureWhite
                            )
                        }
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 2.dp),
                        color = PiloColors.HairlineDark
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Total",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = PiloColors.PureWhite
                        )
                        Text(
                            text = PricingCalculator.formatRupiah(uiState.totals.grandTotal),
                            style = MaterialTheme.typography.headlineSmall.tabularNums(),
                            fontWeight = FontWeight.Bold,
                            color = PiloColors.ElectricGreen
                        )
                    }

                    Spacer(Modifier.height(4.dp))

                    PiloLimeButton(
                        onClick = onOpenCheckout,
                        enabled = uiState.cartItems.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth(),
                        height = 52.dp
                    ) {
                        Icon(Icons.Rounded.Payment, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (uiState.cartItems.isEmpty()) {
                                "Pilih Menu Terlebih Dahulu"
                            } else {
                                "Bayar • ${PricingCalculator.formatRupiah(uiState.totals.grandTotal)}"
                            },
                            style = MaterialTheme.typography.titleSmall.tabularNums(),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CartItemCard(
    item: CartItem,
    onEdit: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onRemove: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = PiloColors.CanvasLight,
        border = BorderStroke(1.dp, PiloColors.HairlineLight),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    val title = if (item.variantName.isNotBlank() && item.variantName != "Standard") {
                        "${item.productName} (${item.variantName})"
                    } else {
                        item.productName
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = PiloColors.Black
                    )
                    if (item.selectedModifiers.isNotEmpty()) {
                        Text(
                            text = item.selectedModifiers.joinToString(", ") { mod ->
                                val qtyLabel = if (mod.quantity > 1) "${mod.quantity}x " else ""
                                if (mod.priceDelta > 0) {
                                    "$qtyLabel${mod.optionName} (+${PricingCalculator.formatRupiah(mod.totalPriceDelta)})"
                                } else {
                                    "$qtyLabel${mod.optionName}"
                                }
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = PiloColors.TextSecondary
                        )
                    }
                    if (item.note.isNotBlank()) {
                        Text(
                            text = "Catatan: ${item.note}",
                            style = MaterialTheme.typography.labelSmall,
                            color = PiloColors.Black
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Surface(
                        onClick = onEdit,
                        shape = CircleShape,
                        color = PiloColors.PureWhite,
                        border = BorderStroke(1.dp, PiloColors.HairlineLight),
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Ubah item",
                            tint = PiloColors.Black,
                            modifier = Modifier.padding(6.dp)
                        )
                    }
                    Surface(
                        onClick = onRemove,
                        shape = CircleShape,
                        color = PiloColors.PureWhite,
                        border = BorderStroke(1.dp, PiloColors.HairlineLight),
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Hapus item",
                            tint = PiloColors.ErrorRed,
                            modifier = Modifier.padding(6.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        onClick = onDecrement,
                        shape = CircleShape,
                        color = PiloColors.PureWhite,
                        border = BorderStroke(1.dp, PiloColors.HairlineLight),
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Remove,
                            contentDescription = "Kurangi",
                            tint = PiloColors.Black,
                            modifier = Modifier.padding(7.dp)
                        )
                    }
                    Text(
                        text = item.quantity.toString(),
                        style = MaterialTheme.typography.titleSmall.tabularNums(),
                        fontWeight = FontWeight.Bold,
                        color = PiloColors.Black,
                        modifier = Modifier.padding(horizontal = 14.dp)
                    )
                    Surface(
                        onClick = onIncrement,
                        shape = CircleShape,
                        color = PiloColors.Black,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Tambah",
                            tint = PiloColors.ElectricGreen,
                            modifier = Modifier.padding(7.dp)
                        )
                    }
                }

                Text(
                    text = PricingCalculator.formatRupiah(item.lineTotal),
                    style = MaterialTheme.typography.titleSmall.tabularNums(),
                    fontWeight = FontWeight.Bold,
                    color = PiloColors.Black
                )
            }
        }
    }
}

@Composable
private fun DiscountDialog(
    subtotal: Long,
    currentDiscount: Long,
    onDismiss: () -> Unit,
    onApply: (Long) -> Unit
) {
    var digits by remember(currentDiscount) {
        mutableStateOf(if (currentDiscount > 0L) currentDiscount.toString() else "")
    }
    val parsedAmount = (digits.toLongOrNull() ?: 0L).coerceIn(0L, subtotal)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PiloColors.PureWhite,
        title = { PiloTwoToneTitle(primary = "Diskon", secondary = "Pesanan") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Subtotal saat ini: ${PricingCalculator.formatRupiah(subtotal)}",
                    style = MaterialTheme.typography.bodySmall.tabularNums(),
                    color = PiloColors.TextSecondary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(5, 10, 15, 20).forEach { pct ->
                        val amountForPct = PricingCalculator.calculatePercentageDiscount(subtotal, pct)
                        PiloFilterPill(
                            text = "$pct%",
                            selected = parsedAmount == amountForPct && amountForPct > 0L,
                            onClick = { digits = amountForPct.toString() }
                        )
                    }
                }
                PiloTextField(
                    value = digits,
                    onValueChange = { raw -> digits = raw.filter { it.isDigit() }.take(10) },
                    label = "Nominal Diskon (Rp)",
                    prefix = { Text("Rp ") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            PiloLimeButton(onClick = { onApply(parsedAmount) }, height = 44.dp) {
                Text("Terapkan", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            Row {
                if (currentDiscount > 0L) {
                    PiloSecondaryButton(onClick = { onApply(0L) }, height = 44.dp) {
                        Text("Hapus Diskon")
                    }
                    Spacer(Modifier.width(8.dp))
                }
                TextButton(onClick = onDismiss) {
                    Text("Batal", color = PiloColors.TextSecondary)
                }
            }
        }
    )
}
