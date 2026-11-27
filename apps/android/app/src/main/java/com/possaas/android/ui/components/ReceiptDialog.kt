package com.possaas.android.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.possaas.android.domain.model.Order
import com.possaas.android.domain.model.OrderType
import com.possaas.android.domain.model.PaymentMethod
import com.possaas.android.domain.model.PricingCalculator
import com.possaas.android.domain.model.StoreSettings
import com.possaas.android.domain.receipt.EscPosReceiptBuilder
import com.possaas.android.domain.receipt.ReceiptFormatter
import com.possaas.android.ui.receipt.BluetoothThermalPrinter
import com.possaas.android.ui.receipt.ReceiptPrinter
import com.possaas.android.ui.theme.PiloColors
import com.possaas.android.ui.theme.tabularNums
import kotlinx.coroutines.launch

@Composable
fun ReceiptDialog(
    order: Order,
    storeSettings: StoreSettings,
    onSelectPrinter: (name: String, address: String) -> Unit,
    onDismiss: () -> Unit,
    onFeedbackMessage: (String) -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .padding(24.dp)
                .widthIn(min = 480.dp, max = 580.dp)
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = PiloColors.ElectricGreen,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = PiloColors.Black,
                                modifier = Modifier.padding(9.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            PiloTwoToneTitle(primary = "Struk", secondary = "Pesanan")
                            Text(
                                text = order.invoiceNumber,
                                style = MaterialTheme.typography.bodySmall.tabularNums(),
                                color = PiloColors.TextSecondary
                            )
                        }
                    }
                    Surface(
                        onClick = onDismiss,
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
                        .padding(horizontal = 24.dp, vertical = 16.dp)
                ) {
                    ReceiptPreviewCard(
                        order = order,
                        storeSettings = storeSettings
                    )
                }

                HorizontalDivider(color = PiloColors.HairlineLight)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ReceiptActionBar(
                        order = order,
                        storeSettings = storeSettings,
                        onSelectPrinter = onSelectPrinter,
                        onFeedbackMessage = onFeedbackMessage
                    )

                    PiloLimeButton(
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth(),
                        height = 48.dp
                    ) {
                        Text("Selesai • Pesanan Baru", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun ReceiptActionBar(
    order: Order,
    storeSettings: StoreSettings,
    onSelectPrinter: (name: String, address: String) -> Unit,
    onFeedbackMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isPrintingBluetooth by remember { mutableStateOf(false) }
    var showPrinterPicker by remember { mutableStateOf(false) }

    fun executeBluetoothPrint(targetAddress: String, targetName: String, settingsOverride: StoreSettings = storeSettings) {
        scope.launch {
            isPrintingBluetooth = true
            val payload = EscPosReceiptBuilder.buildReceiptBytes(order, settingsOverride)
            BluetoothThermalPrinter.printBytes(context, targetAddress, payload)
                .onSuccess {
                    onFeedbackMessage("Struk dicetak ke $targetName")
                }
                .onFailure { err ->
                    onFeedbackMessage(err.message ?: "Gagal mencetak ke printer Bluetooth")
                }
            isPrintingBluetooth = false
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        if (BluetoothThermalPrinter.hasPermission(context)) {
            if (storeSettings.hasConfiguredPrinter) {
                executeBluetoothPrint(storeSettings.printerAddress, storeSettings.printerName)
            } else {
                showPrinterPicker = true
            }
        } else {
            onFeedbackMessage("Izin Bluetooth ditolak, tidak dapat mencetak ke printer thermal")
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PiloDarkButton(
            onClick = {
                if (!BluetoothThermalPrinter.hasPermission(context)) {
                    val perms = BluetoothThermalPrinter.requiredPermissions()
                    if (perms.isNotEmpty()) {
                        permissionLauncher.launch(perms)
                        return@PiloDarkButton
                    }
                }
                if (storeSettings.hasConfiguredPrinter) {
                    executeBluetoothPrint(storeSettings.printerAddress, storeSettings.printerName)
                } else {
                    showPrinterPicker = true
                }
            },
            enabled = !isPrintingBluetooth,
            modifier = Modifier.fillMaxWidth(),
            height = 48.dp
        ) {
            Icon(
                imageVector = if (storeSettings.hasConfiguredPrinter) Icons.Rounded.Print else Icons.Rounded.Bluetooth,
                contentDescription = null,
                tint = PiloColors.ElectricGreen,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = when {
                    isPrintingBluetooth -> "Mengirim ke Printer..."
                    storeSettings.hasConfiguredPrinter -> "Cetak Struk (${storeSettings.printerName})"
                    else -> "Pilih & Cetak Printer Bluetooth"
                },
                fontWeight = FontWeight.Bold
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PiloSecondaryButton(
                onClick = {
                    copyReceiptToClipboard(context, order, storeSettings)
                    onFeedbackMessage("Teks struk disalin ke clipboard")
                },
                modifier = Modifier.weight(1f),
                height = 42.dp,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(5.dp))
                Text("Salin", style = MaterialTheme.typography.labelLarge)
            }
            PiloSecondaryButton(
                onClick = { shareReceiptText(context, order, storeSettings) },
                modifier = Modifier.weight(1f),
                height = 42.dp,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(5.dp))
                Text("Bagikan", style = MaterialTheme.typography.labelLarge)
            }
            PiloSecondaryButton(
                onClick = { ReceiptPrinter.printReceipt(context, order, storeSettings) },
                modifier = Modifier.weight(1f),
                height = 42.dp,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(5.dp))
                Text("PDF", style = MaterialTheme.typography.labelLarge)
            }
        }
    }

    if (showPrinterPicker) {
        BluetoothPrinterPickerDialog(
            selectedAddress = storeSettings.printerAddress,
            onDismiss = { showPrinterPicker = false },
            onSelectDevice = { device ->
                showPrinterPicker = false
                onSelectPrinter(device.name, device.address)
                val updatedSettings = storeSettings.copy(
                    printerName = device.name,
                    printerAddress = device.address
                )
                executeBluetoothPrint(device.address, device.name, updatedSettings)
            }
        )
    }
}

@Composable
fun ReceiptPreviewCard(
    order: Order,
    storeSettings: StoreSettings,
    modifier: Modifier = Modifier
) {
    val paperBackground = PiloColors.PureWhite
    val paperInk = PiloColors.Black
    val paperMuted = PiloColors.TextSecondary
    val paperDivider = PiloColors.HairlineLight

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = paperBackground,
        contentColor = paperInk,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, paperDivider)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = storeSettings.storeName.ifBlank { "POS Kasir" },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            if (storeSettings.storeAddress.isNotBlank()) {
                Text(
                    text = storeSettings.storeAddress,
                    style = MaterialTheme.typography.bodySmall,
                    color = paperMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (storeSettings.storePhone.isNotBlank()) {
                Text(
                    text = "Telp: ${storeSettings.storePhone}",
                    style = MaterialTheme.typography.bodySmall,
                    color = paperMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 6.dp),
                color = paperDivider
            )

            ReceiptMetaRow("No. Struk", order.invoiceNumber, paperMuted, paperInk)
            ReceiptMetaRow("Waktu", ReceiptFormatter.formatDateTime(order.createdAtMillis), paperMuted, paperInk)
            ReceiptMetaRow("Kasir", order.cashierName.ifBlank { "-" }, paperMuted, paperInk)
            val typeInfo = buildString {
                append(order.orderType.label)
                if (order.orderType == OrderType.DINE_IN && order.tableNumber.isNotBlank()) {
                    append(" (${order.tableNumber})")
                }
            }
            ReceiptMetaRow("Tipe", typeInfo, paperMuted, paperInk)
            if (order.customerName.isNotBlank()) {
                ReceiptMetaRow("Pelanggan", order.customerName, paperMuted, paperInk)
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 6.dp),
                color = paperDivider
            )

            order.items.forEach { item ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    val itemTitle = if (item.variantName.isNotBlank() && item.variantName != "Standard") {
                        "${item.productName} (${item.variantName})"
                    } else {
                        item.productName
                    }
                    Text(
                        text = itemTitle,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${item.quantity} x ${PricingCalculator.formatRupiah(item.unitPrice)}",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace).tabularNums(),
                            color = paperMuted
                        )
                        Text(
                            text = PricingCalculator.formatRupiah(item.unitPrice * item.quantity),
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace).tabularNums()
                        )
                    }
                    item.modifiers.forEach { mod ->
                        val qtyPrefix = if (mod.quantity > 1) "${mod.quantity}x " else ""
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "+ $qtyPrefix${mod.modifierOptionName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = paperMuted
                            )
                            if (mod.priceDelta > 0L) {
                                Text(
                                    text = PricingCalculator.formatRupiah(mod.totalPriceDelta * item.quantity),
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace).tabularNums(),
                                    color = paperMuted
                                )
                            }
                        }
                    }
                    if (item.note.isNotBlank()) {
                        Text(
                            text = "Catatan: ${item.note}",
                            style = MaterialTheme.typography.labelSmall,
                            color = paperMuted,
                            modifier = Modifier.padding(start = 10.dp)
                        )
                    }
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 6.dp),
                color = paperDivider
            )

            ReceiptAmountRow("Subtotal", PricingCalculator.formatRupiah(order.subtotal), paperMuted, paperInk)
            if (order.discountAmount > 0L) {
                ReceiptAmountRow("Diskon", "-${PricingCalculator.formatRupiah(order.discountAmount)}", paperMuted, paperInk)
            }
            if (order.taxAmount > 0L) {
                ReceiptAmountRow("Pajak (${order.taxRatePercent}%)", PricingCalculator.formatRupiah(order.taxAmount), paperMuted, paperInk)
            }

            Spacer(Modifier.height(4.dp))

            Surface(
                color = PiloColors.Black,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "TOTAL",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = PiloColors.PureWhite
                    )
                    Text(
                        text = PricingCalculator.formatRupiah(order.totalAmount),
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = FontFamily.Monospace).tabularNums(),
                        fontWeight = FontWeight.Bold,
                        color = PiloColors.ElectricGreen
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            ReceiptAmountRow("Pembayaran", order.paymentMethod.label, paperMuted, paperInk)
            ReceiptAmountRow("Dibayar", PricingCalculator.formatRupiah(order.paidAmount), paperMuted, paperInk)
            if (order.paymentMethod == PaymentMethod.CASH) {
                ReceiptAmountRow("Kembalian", PricingCalculator.formatRupiah(order.changeAmount), paperMuted, paperInk)
            }
            if (order.paymentReference.isNotBlank()) {
                ReceiptAmountRow("Referensi", order.paymentReference, paperMuted, paperInk)
            }

            if (order.notes.isNotBlank()) {
                Text(
                    text = "Catatan Order: ${order.notes}",
                    style = MaterialTheme.typography.bodySmall,
                    color = paperMuted,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (storeSettings.receiptFooter.isNotBlank()) {
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 6.dp),
                    color = paperDivider
                )
                Text(
                    text = storeSettings.receiptFooter,
                    style = MaterialTheme.typography.bodySmall,
                    color = paperMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun ReceiptMetaRow(
    label: String,
    value: String,
    labelColor: Color,
    valueColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = labelColor)
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.tabularNums(),
            color = valueColor,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun ReceiptAmountRow(
    label: String,
    value: String,
    labelColor: Color,
    valueColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = labelColor)
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace).tabularNums(),
            color = valueColor,
            fontWeight = FontWeight.Medium
        )
    }
}

fun copyReceiptToClipboard(context: Context, order: Order, settings: StoreSettings) {
    val text = ReceiptFormatter.formatPlainText(order, settings)
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    clipboard.setPrimaryClip(ClipData.newPlainText("Struk ${order.invoiceNumber}", text))
}

fun shareReceiptText(context: Context, order: Order, settings: StoreSettings) {
    val text = ReceiptFormatter.formatPlainText(order, settings)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Struk ${order.invoiceNumber} - ${settings.storeName}")
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "Bagikan Struk"))
}
