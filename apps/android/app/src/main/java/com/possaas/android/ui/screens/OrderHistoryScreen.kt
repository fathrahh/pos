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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.possaas.android.domain.model.Order
import com.possaas.android.domain.model.OrderType
import com.possaas.android.domain.model.PricingCalculator
import com.possaas.android.domain.receipt.ReceiptFormatter
import com.possaas.android.ui.components.PiloTextField
import com.possaas.android.ui.components.PiloTwoToneTitle
import com.possaas.android.ui.components.ReceiptActionBar
import com.possaas.android.ui.components.ReceiptPreviewCard
import com.possaas.android.ui.state.PosUiState
import com.possaas.android.ui.theme.PiloColors
import com.possaas.android.ui.theme.tabularNums
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@Composable
fun OrderHistoryScreen(
    uiState: PosUiState,
    onSelectOrder: (String) -> Unit,
    onSelectPrinter: (name: String, address: String) -> Unit,
    onFeedbackMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    val zoneId = remember { ZoneId.systemDefault() }
    val today = remember { LocalDate.now(zoneId) }

    val todayOrders = remember(uiState.orders, today, zoneId) {
        uiState.orders.filter { order ->
            Instant.ofEpochMilli(order.createdAtMillis).atZone(zoneId).toLocalDate() == today
        }
    }
    val todayRevenue = remember(todayOrders) { todayOrders.sumOf { it.totalAmount } }

    val filteredOrders = remember(uiState.orders, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isBlank()) {
            uiState.orders
        } else {
            uiState.orders.filter {
                it.invoiceNumber.lowercase().contains(q) ||
                    it.tableNumber.lowercase().contains(q) ||
                    it.customerName.lowercase().contains(q)
            }
        }
    }

    val selectedOrder = uiState.selectedHistoryOrder ?: filteredOrders.firstOrNull()

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(PiloColors.CanvasLight)
    ) {
        val isSplit = maxWidth >= 700.dp

        if (isSplit) {
            Row(modifier = Modifier.fillMaxSize()) {
                OrderListPane(
                    todayOrderCount = todayOrders.size,
                    todayRevenue = todayRevenue,
                    totalOrderCount = uiState.orders.size,
                    orders = filteredOrders,
                    selectedOrderId = selectedOrder?.id,
                    searchQuery = searchQuery,
                    onSearchChange = { searchQuery = it },
                    onSelectOrder = onSelectOrder,
                    modifier = Modifier
                        .weight(0.54f)
                        .fillMaxHeight()
                )
                VerticalDivider(color = PiloColors.HairlineLight)
                OrderReceiptPane(
                    order = selectedOrder,
                    uiState = uiState,
                    onSelectPrinter = onSelectPrinter,
                    onFeedbackMessage = onFeedbackMessage,
                    modifier = Modifier
                        .weight(0.46f)
                        .fillMaxHeight()
                )
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                OrderListPane(
                    todayOrderCount = todayOrders.size,
                    todayRevenue = todayRevenue,
                    totalOrderCount = uiState.orders.size,
                    orders = filteredOrders,
                    selectedOrderId = selectedOrder?.id,
                    searchQuery = searchQuery,
                    onSearchChange = { searchQuery = it },
                    onSelectOrder = onSelectOrder,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun OrderListPane(
    todayOrderCount: Int,
    todayRevenue: Long,
    totalOrderCount: Int,
    orders: List<Order>,
    selectedOrderId: String?,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onSelectOrder: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        PiloTwoToneTitle(primary = "Riwayat", secondary = "Pesanan")

        Surface(
            color = PiloColors.Black,
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$todayOrderCount",
                        style = MaterialTheme.typography.headlineSmall.tabularNums(),
                        fontWeight = FontWeight.Bold,
                        color = PiloColors.PureWhite
                    )
                    Text(
                        text = "Transaksi Hari Ini",
                        style = MaterialTheme.typography.labelSmall,
                        color = PiloColors.MidGray
                    )
                }

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(36.dp)
                        .background(PiloColors.HairlineDark)
                )

                Column(
                    modifier = Modifier
                        .weight(1.45f)
                        .padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = PricingCalculator.formatRupiah(todayRevenue),
                        style = MaterialTheme.typography.headlineSmall.tabularNums(),
                        fontWeight = FontWeight.Bold,
                        color = PiloColors.ElectricGreen
                    )
                    Text(
                        text = "Omzet Hari Ini",
                        style = MaterialTheme.typography.labelSmall,
                        color = PiloColors.MidGray
                    )
                }

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(36.dp)
                        .background(PiloColors.HairlineDark)
                )

                Column(
                    modifier = Modifier
                        .weight(0.95f)
                        .padding(start = 16.dp)
                ) {
                    Text(
                        text = "$totalOrderCount",
                        style = MaterialTheme.typography.headlineSmall.tabularNums(),
                        fontWeight = FontWeight.Bold,
                        color = PiloColors.PureWhite
                    )
                    Text(
                        text = "Total Struk",
                        style = MaterialTheme.typography.labelSmall,
                        color = PiloColors.MidGray
                    )
                }
            }
        }

        PiloTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = "Cari nomor struk, meja, atau nama pelanggan...",
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = PiloColors.MidGray) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }) {
                        Icon(Icons.Rounded.Clear, contentDescription = "Bersihkan")
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        if (orders.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ReceiptLong,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = PiloColors.MidGray
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Belum ada riwayat pesanan offline",
                        style = MaterialTheme.typography.titleMedium,
                        color = PiloColors.TextSecondary
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(orders, key = { it.id }) { order ->
                    val isSelected = order.id == selectedOrderId
                    Surface(
                        onClick = { onSelectOrder(order.id) },
                        shape = RoundedCornerShape(20.dp),
                        color = PiloColors.PureWhite,
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) PiloColors.Black else PiloColors.HairlineLight
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = order.invoiceNumber,
                                        style = MaterialTheme.typography.titleSmall.tabularNums(),
                                        fontWeight = FontWeight.Bold,
                                        color = PiloColors.Black
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (isSelected) PiloColors.ElectricGreen else PiloColors.SurfaceSubtle
                                    ) {
                                        Text(
                                            text = order.paymentMethod.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = PiloColors.Black,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                val subtitle = buildString {
                                    append(ReceiptFormatter.formatDateTime(order.createdAtMillis))
                                    append(" • ")
                                    append(order.orderType.label)
                                    if (order.orderType == OrderType.DINE_IN && order.tableNumber.isNotBlank()) {
                                        append(" (${order.tableNumber})")
                                    }
                                    if (order.customerName.isNotBlank()) {
                                        append(" • ${order.customerName}")
                                    }
                                }
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PiloColors.TextSecondary
                                )
                                Text(
                                    text = "${order.items.sumOf { it.quantity }} item",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PiloColors.MidGray
                                )
                            }

                            Text(
                                text = PricingCalculator.formatRupiah(order.totalAmount),
                                style = MaterialTheme.typography.titleMedium.tabularNums(),
                                fontWeight = FontWeight.Bold,
                                color = PiloColors.Black
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderReceiptPane(
    order: Order?,
    uiState: PosUiState,
    onSelectPrinter: (name: String, address: String) -> Unit,
    onFeedbackMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = PiloColors.PureWhite
    ) {
        if (order == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Pilih pesanan untuk melihat atau mencetak ulang struk",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PiloColors.TextSecondary
                )
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        PiloTwoToneTitle(primary = "Pratinjau", secondary = "Struk")
                        Text(
                            text = order.invoiceNumber,
                            style = MaterialTheme.typography.bodySmall.tabularNums(),
                            color = PiloColors.TextSecondary
                        )
                    }
                }

                HorizontalDivider(color = PiloColors.HairlineLight)

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(PiloColors.CanvasLight)
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp)
                ) {
                    ReceiptPreviewCard(
                        order = order,
                        storeSettings = uiState.storeSettings
                    )
                }

                HorizontalDivider(color = PiloColors.HairlineLight)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    ReceiptActionBar(
                        order = order,
                        storeSettings = uiState.storeSettings,
                        onSelectPrinter = onSelectPrinter,
                        onFeedbackMessage = onFeedbackMessage
                    )
                }
            }
        }
    }
}
