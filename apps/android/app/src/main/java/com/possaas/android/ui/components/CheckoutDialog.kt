package com.possaas.android.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.possaas.android.domain.model.OrderTotals
import com.possaas.android.domain.model.OrderType
import com.possaas.android.domain.model.PaymentMethod
import com.possaas.android.domain.model.PricingCalculator
import com.possaas.android.ui.theme.PiloColors
import com.possaas.android.ui.theme.tabularNums

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CheckoutDialog(
    totals: OrderTotals,
    orderType: OrderType,
    tableNumber: String,
    customerName: String,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onConfirmPayment: (
        paymentMethod: PaymentMethod,
        paidAmount: Long,
        paymentReference: String
    ) -> Unit
) {
    var selectedMethod by remember { mutableStateOf(PaymentMethod.CASH) }
    var cashInputDigits by remember(totals.grandTotal) { mutableStateOf(totals.grandTotal.toString()) }
    var paymentReference by remember { mutableStateOf("") }

    val cashReceived = cashInputDigits.toLongOrNull() ?: 0L
    val changeAmount = PricingCalculator.calculateCashChange(totals.grandTotal, cashReceived)
    val isPaymentValid = when (selectedMethod) {
        PaymentMethod.CASH -> cashReceived >= totals.grandTotal
        PaymentMethod.QRIS, PaymentMethod.TRANSFER -> true
    }

    val quickAmounts = remember(totals.grandTotal) {
        PricingCalculator.suggestCashAmounts(totals.grandTotal)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .padding(24.dp)
                .widthIn(min = 520.dp, max = 660.dp)
                .heightIn(max = 760.dp),
            shape = RoundedCornerShape(28.dp),
            color = PiloColors.PureWhite,
            border = BorderStroke(1.dp, PiloColors.HairlineLight),
            shadowElevation = 12.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 24.dp, end = 16.dp, top = 20.dp, bottom = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        PiloTwoToneTitle(primary = "Pembayaran", secondary = "Pesanan")
                        val contextSummary = buildString {
                            append(orderType.label)
                            if (tableNumber.isNotBlank()) append(" • $tableNumber")
                            if (customerName.isNotBlank()) append(" • $customerName")
                        }
                        Text(
                            text = contextSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = PiloColors.TextSecondary
                        )
                    }
                    Surface(
                        onClick = { if (!isSubmitting) onDismiss() },
                        shape = CircleShape,
                        color = PiloColors.SurfaceSubtle,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Tutup",
                            tint = PiloColors.Black,
                            modifier = Modifier.padding(9.dp)
                        )
                    }
                }

                HorizontalDivider(color = PiloColors.HairlineLight)

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Pilo High-Contrast Total + Change Summary Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = PiloColors.Black,
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.weight(1.25f)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Total Tagihan (${totals.itemCount} item)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PiloColors.MidGray
                                )
                                Text(
                                    text = PricingCalculator.formatRupiah(totals.grandTotal),
                                    style = MaterialTheme.typography.headlineSmall.tabularNums(),
                                    fontWeight = FontWeight.Bold,
                                    color = PiloColors.ElectricGreen
                                )
                                if (totals.discountAmount > 0L || totals.taxAmount > 0L) {
                                    Text(
                                        text = "Subtotal ${PricingCalculator.formatRupiah(totals.subtotal)}",
                                        style = MaterialTheme.typography.labelSmall.tabularNums(),
                                        color = PiloColors.PureWhite.copy(alpha = 0.72f)
                                    )
                                }
                            }
                        }

                        if (selectedMethod == PaymentMethod.CASH) {
                            val isEnough = changeAmount >= 0L
                            Surface(
                                color = if (isEnough) PiloColors.ElectricGreen else PiloColors.ErrorSoftBg,
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 18.dp, vertical = 14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = if (isEnough) "Kembalian" else "Kurang Bayar",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isEnough) PiloColors.Black else PiloColors.ErrorRed
                                    )
                                    Text(
                                        text = PricingCalculator.formatRupiah(kotlin.math.abs(changeAmount)),
                                        style = MaterialTheme.typography.headlineSmall.tabularNums(),
                                        fontWeight = FontWeight.Bold,
                                        color = if (isEnough) PiloColors.Black else PiloColors.ErrorRed
                                    )
                                }
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Metode Pembayaran",
                            style = MaterialTheme.typography.titleSmall,
                            color = PiloColors.Black
                        )
                        PiloSegmentedControl(
                            items = PaymentMethod.entries,
                            selectedItem = selectedMethod,
                            labelProvider = { it.label },
                            onSelect = { selectedMethod = it }
                        )
                    }

                    if (selectedMethod == PaymentMethod.CASH) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Uang Diterima",
                                style = MaterialTheme.typography.titleSmall,
                                color = PiloColors.Black
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                quickAmounts.forEachIndexed { idx, amount ->
                                    val label = if (idx == 0) {
                                        "Uang Pas (${PricingCalculator.formatRupiah(amount)})"
                                    } else {
                                        PricingCalculator.formatRupiah(amount)
                                    }
                                    PiloFilterPill(
                                        text = label,
                                        selected = cashReceived == amount,
                                        onClick = { cashInputDigits = amount.toString() }
                                    )
                                }
                            }

                            PiloTextField(
                                value = cashInputDigits,
                                onValueChange = { raw ->
                                    cashInputDigits = raw.filter { it.isDigit() }.take(12)
                                },
                                label = "Nominal Tunai (Rp)",
                                prefix = { Text("Rp ", fontWeight = FontWeight.SemiBold) },
                                trailingIcon = {
                                    if (cashInputDigits.isNotEmpty()) {
                                        IconButton(onClick = { cashInputDigits = "" }) {
                                            Icon(Icons.Rounded.Clear, contentDescription = "Kosongkan")
                                        }
                                    }
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth()
                            )

                            TabletNumericKeypad(
                                onDigit = { d ->
                                    if (cashInputDigits == "0" || cashInputDigits.isEmpty()) {
                                        cashInputDigits = if (d == "000") "0" else d
                                    } else if (cashInputDigits.length + d.length <= 12) {
                                        cashInputDigits += d
                                    }
                                },
                                onBackspace = {
                                    cashInputDigits = cashInputDigits.dropLast(1)
                                }
                            )
                        }
                    } else {
                        PiloTextField(
                            value = paymentReference,
                            onValueChange = { paymentReference = it },
                            label = "Referensi / Catatan Pembayaran (Opsional)",
                            placeholder = "Contoh: QRIS Statis Kasir / EDC BCA #4812",
                            modifier = Modifier.fillMaxWidth()
                        )
                        Surface(
                            color = PiloColors.CanvasLight,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, PiloColors.HairlineLight),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Mode Offline: pastikan pembayaran ${selectedMethod.label} sebesar ${PricingCalculator.formatRupiah(totals.grandTotal)} sudah diterima sebelum menyelesaikan pesanan.",
                                style = MaterialTheme.typography.bodySmall,
                                color = PiloColors.TextSecondary,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }

                HorizontalDivider(color = PiloColors.HairlineLight)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PiloSecondaryButton(onClick = onDismiss, enabled = !isSubmitting) {
                        Text("Batal", fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.width(10.dp))
                    PiloLimeButton(
                        onClick = {
                            val finalPaid = if (selectedMethod == PaymentMethod.CASH) cashReceived else totals.grandTotal
                            onConfirmPayment(selectedMethod, finalPaid, paymentReference.trim())
                        },
                        enabled = isPaymentValid && !isSubmitting,
                        height = 48.dp
                    ) {
                        Text(
                            text = if (isSubmitting) "Menyimpan..." else "Selesaikan & Buat Struk",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TabletNumericKeypad(
    onDigit: (String) -> Unit,
    onBackspace: () -> Unit
) {
    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("000", "0", "BACKSPACE")
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { key ->
                    if (key == "BACKSPACE") {
                        Surface(
                            onClick = onBackspace,
                            shape = RoundedCornerShape(14.dp),
                            color = PiloColors.Black,
                            contentColor = PiloColors.ElectricGreen,
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Backspace, contentDescription = "Hapus")
                            }
                        }
                    } else {
                        Surface(
                            onClick = { onDigit(key) },
                            shape = RoundedCornerShape(14.dp),
                            color = PiloColors.SurfaceSubtle,
                            contentColor = PiloColors.Black,
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = key,
                                    style = MaterialTheme.typography.titleMedium.tabularNums(),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
