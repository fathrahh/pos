package com.possaas.android.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.PointOfSale
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.possaas.android.ui.components.CheckoutDialog
import com.possaas.android.ui.components.ProductCustomizationDialog
import com.possaas.android.ui.components.ReceiptDialog
import com.possaas.android.ui.state.AppTab
import com.possaas.android.ui.state.PosViewModel
import com.possaas.android.ui.theme.ManjariFontFamily
import com.possaas.android.ui.theme.PiloColors
import com.possaas.android.ui.theme.tabularNums
import kotlinx.coroutines.launch

@Composable
fun PosRootScreen(viewModel: PosViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var activeTab by rememberSaveable { mutableStateOf(AppTab.CASHIER) }

    LaunchedEffect(Unit) {
        viewModel.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val destinations = remember {
        listOf(
            NavDestination(AppTab.CASHIER, Icons.Rounded.PointOfSale),
            NavDestination(AppTab.ORDERS, Icons.AutoMirrored.Rounded.ReceiptLong),
            NavDestination(AppTab.MENU, Icons.Rounded.RestaurantMenu),
            NavDestination(AppTab.SETTINGS, Icons.Rounded.Settings)
        )
    }

    Scaffold(
        containerColor = PiloColors.CanvasLight,
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = PiloColors.Black,
                    contentColor = PiloColors.PureWhite,
                    actionColor = PiloColors.ElectricGreen,
                    shape = RoundedCornerShape(16.dp)
                )
            }
        },
        modifier = Modifier
            .fillMaxSize()
            .background(PiloColors.CanvasLight)
            .safeDrawingPadding()
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val useRail = maxWidth >= 600.dp

            if (useRail) {
                Row(modifier = Modifier.fillMaxSize()) {
                    // Pilo Circular Navigation Rail
                    Surface(
                        color = PiloColors.PureWhite,
                        modifier = Modifier
                            .width(88.dp)
                            .fillMaxHeight()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(vertical = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Brand Badge (matching Pilo lime app icon)
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = PiloColors.ElectricGreen,
                                    modifier = Modifier.size(46.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "P",
                                            style = MaterialTheme.typography.headlineSmall.copy(
                                                fontFamily = ManjariFontFamily
                                            ),
                                            fontWeight = FontWeight.Bold,
                                            color = PiloColors.Black
                                        )
                                    }
                                }
                                Text(
                                    text = "POS",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = PiloColors.Black
                                )
                            }

                            // Circular Nav Destinations
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(18.dp)
                            ) {
                                destinations.forEach { dest ->
                                    val badgeCount = when (dest.tab) {
                                        AppTab.CASHIER -> uiState.totals.itemCount
                                        AppTab.ORDERS -> uiState.orders.size
                                        else -> 0
                                    }
                                    PiloCircularNavItem(
                                        label = dest.tab.label,
                                        icon = dest.icon,
                                        selected = activeTab == dest.tab,
                                        badgeCount = badgeCount,
                                        onClick = { activeTab = dest.tab }
                                    )
                                }
                            }

                            // Offline dot indicator
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = PiloColors.Black
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(PiloColors.ElectricGreen)
                                    )
                                }
                            }
                        }
                    }

                    VerticalDivider(color = PiloColors.HairlineLight)

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        ActiveTabContent(
                            activeTab = activeTab,
                            uiState = uiState,
                            viewModel = viewModel,
                            onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                        )
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.weight(1f)) {
                        ActiveTabContent(
                            activeTab = activeTab,
                            uiState = uiState,
                            viewModel = viewModel,
                            onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                        )
                    }
                    Surface(
                        color = PiloColors.PureWhite,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp, horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            destinations.forEach { dest ->
                                val badgeCount = when (dest.tab) {
                                    AppTab.CASHIER -> uiState.totals.itemCount
                                    AppTab.ORDERS -> uiState.orders.size
                                    else -> 0
                                }
                                PiloCircularNavItem(
                                    label = dest.tab.label,
                                    icon = dest.icon,
                                    selected = activeTab == dest.tab,
                                    badgeCount = badgeCount,
                                    onClick = { activeTab = dest.tab }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    uiState.customizingProduct?.let { product ->
        ProductCustomizationDialog(
            product = product,
            editingItem = uiState.editingCartItem,
            onDismiss = viewModel::dismissCustomizationDialog,
            onConfirm = { variant, modifiers, qty, note ->
                viewModel.confirmCustomization(product, variant, modifiers, qty, note)
            }
        )
    }

    if (uiState.showCheckoutDialog) {
        CheckoutDialog(
            totals = uiState.totals,
            orderType = uiState.orderType,
            tableNumber = uiState.tableNumber,
            customerName = uiState.customerName,
            isSubmitting = uiState.isSubmittingOrder,
            onDismiss = viewModel::dismissCheckoutDialog,
            onConfirmPayment = viewModel::submitOrder
        )
    }

    uiState.activeReceiptOrder?.let { order ->
        ReceiptDialog(
            order = order,
            storeSettings = uiState.storeSettings,
            onSelectPrinter = viewModel::selectBluetoothPrinter,
            onDismiss = viewModel::dismissReceiptDialog,
            onFeedbackMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
        )
    }
}

@Composable
private fun PiloCircularNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    badgeCount: Int,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Surface(
                onClick = onClick,
                shape = CircleShape,
                color = if (selected) PiloColors.ElectricGreen else PiloColors.SurfaceSubtle,
                modifier = Modifier.size(50.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = PiloColors.Black,
                    modifier = Modifier.padding(13.dp)
                )
            }
            if (badgeCount > 0) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = PiloColors.Black,
                    modifier = Modifier.offset(x = 4.dp, y = (-4).dp)
                ) {
                    Text(
                        text = if (badgeCount > 99) "99+" else badgeCount.toString(),
                        style = MaterialTheme.typography.labelSmall.tabularNums(),
                        fontWeight = FontWeight.Bold,
                        color = PiloColors.ElectricGreen,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) PiloColors.Black else PiloColors.TextSecondary
        )
    }
}

@Composable
private fun ActiveTabContent(
    activeTab: AppTab,
    uiState: com.possaas.android.ui.state.PosUiState,
    viewModel: PosViewModel,
    onShowMessage: (String) -> Unit
) {
    when (activeTab) {
        AppTab.CASHIER -> CashierScreen(
            uiState = uiState,
            onSelectCategory = viewModel::selectCategory,
            onSearchChange = viewModel::updateSearchQuery,
            onProductTap = viewModel::onProductTapped,
            onEditCartItem = viewModel::openCustomizationForCartItem,
            onIncrementCartItem = viewModel::incrementCartItem,
            onDecrementCartItem = viewModel::decrementCartItem,
            onRemoveCartItem = viewModel::removeCartItem,
            onClearCart = viewModel::clearCart,
            onOrderTypeChange = viewModel::updateOrderType,
            onTableNumberChange = viewModel::updateTableNumber,
            onCustomerNameChange = viewModel::updateCustomerName,
            onDiscountChange = viewModel::updateDiscountAmount,
            onOpenCheckout = viewModel::openCheckoutDialog
        )

        AppTab.ORDERS -> OrderHistoryScreen(
            uiState = uiState,
            onSelectOrder = viewModel::selectHistoryOrder,
            onSelectPrinter = viewModel::selectBluetoothPrinter,
            onFeedbackMessage = onShowMessage
        )

        AppTab.MENU -> MenuManagementScreen(
            uiState = uiState,
            onSaveCategory = viewModel::saveCategory,
            onRenameCategory = viewModel::renameCategory,
            onDeleteCategory = viewModel::deleteCategory,
            onSaveModifierGroup = viewModel::saveModifierGroup,
            onDeleteModifierGroup = viewModel::deleteModifierGroup,
            onSaveProduct = viewModel::saveProduct,
            onToggleProductActive = viewModel::toggleProductActive,
            onUpdateVariantStock = viewModel::updateVariantStock,
            onDeleteProduct = viewModel::deleteProduct
        )

        AppTab.SETTINGS -> StoreSettingsScreen(
            settings = uiState.storeSettings,
            onSaveSettings = viewModel::updateStoreSettings,
            onSelectPrinter = viewModel::selectBluetoothPrinter,
            onClearPrinter = viewModel::clearBluetoothPrinter,
            onUpdatePaperWidth = viewModel::updatePrinterPaperWidth,
            onResetSampleCatalog = viewModel::resetSampleCatalog,
            onFeedbackMessage = onShowMessage
        )
    }
}

private data class NavDestination(
    val tab: AppTab,
    val icon: ImageVector
)
