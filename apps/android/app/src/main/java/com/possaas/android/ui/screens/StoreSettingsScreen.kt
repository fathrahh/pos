package com.possaas.android.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.possaas.android.domain.model.StoreSettings
import com.possaas.android.domain.receipt.EscPosReceiptBuilder
import com.possaas.android.ui.components.BluetoothPrinterPickerDialog
import com.possaas.android.ui.components.PiloDarkButton
import com.possaas.android.ui.components.PiloFilterPill
import com.possaas.android.ui.components.PiloLimeButton
import com.possaas.android.ui.components.PiloSecondaryButton
import com.possaas.android.ui.components.PiloStatusPill
import com.possaas.android.ui.components.PiloTextField
import com.possaas.android.ui.components.PiloTwoToneTitle
import com.possaas.android.ui.receipt.BluetoothThermalPrinter
import com.possaas.android.ui.theme.PiloColors
import com.possaas.android.ui.theme.tabularNums
import kotlinx.coroutines.launch

@Composable
fun StoreSettingsScreen(
    settings: StoreSettings,
    onSaveSettings: (StoreSettings) -> Unit,
    onSelectPrinter: (name: String, address: String) -> Unit,
    onClearPrinter: () -> Unit,
    onUpdatePaperWidth: (Int) -> Unit,
    onResetSampleCatalog: () -> Unit,
    onFeedbackMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var storeName by remember(settings) { mutableStateOf(settings.storeName) }
    var storeAddress by remember(settings) { mutableStateOf(settings.storeAddress) }
    var storePhone by remember(settings) { mutableStateOf(settings.storePhone) }
    var cashierName by remember(settings) { mutableStateOf(settings.cashierName) }
    var taxDigits by remember(settings) { mutableStateOf(settings.taxRatePercent.toString()) }
    var receiptFooter by remember(settings) { mutableStateOf(settings.receiptFooter) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var showPrinterPicker by remember { mutableStateOf(false) }
    var isTestingPrinter by remember { mutableStateOf(false) }

    fun testBluetoothPrint() {
        scope.launch {
            isTestingPrinter = true
            val bytes = EscPosReceiptBuilder.buildTestPageBytes(settings)
            BluetoothThermalPrinter.printBytes(context, settings.printerAddress, bytes)
                .onSuccess { onFeedbackMessage("Tes cetak berhasil dikirim ke ${settings.printerName}") }
                .onFailure { err -> onFeedbackMessage(err.message ?: "Gagal tes cetak printer") }
            isTestingPrinter = false
        }
    }

    val testPrintPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        if (BluetoothThermalPrinter.hasPermission(context)) {
            testBluetoothPrint()
        } else {
            onFeedbackMessage("Izin Bluetooth diperlukan untuk mencetak ke printer")
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PiloColors.CanvasLight)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier.widthIn(max = 680.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column {
                PiloTwoToneTitle(primary = "Pengaturan", secondary = "Restoran")
                Text(
                    text = "Atur identitas struk serta koneksi printer thermal Bluetooth untuk cetak langsung.",
                    style = MaterialTheme.typography.bodySmall,
                    color = PiloColors.TextSecondary
                )
            }

            // Bluetooth Thermal Printer Card
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = PiloColors.PureWhite,
                border = BorderStroke(1.dp, PiloColors.HairlineLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Printer Thermal Bluetooth",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = PiloColors.Black
                            )
                            Text(
                                text = if (settings.hasConfiguredPrinter) {
                                    "${settings.printerName} • ${settings.printerAddress}"
                                } else {
                                    "Belum ada printer thermal yang dipilih"
                                },
                                style = MaterialTheme.typography.bodySmall.tabularNums(),
                                color = PiloColors.TextSecondary
                            )
                        }
                        PiloStatusPill(
                            text = if (settings.hasConfiguredPrinter) "Siap Cetak" else "Belum Dipilih",
                            dotColor = if (settings.hasConfiguredPrinter) PiloColors.ElectricGreen else PiloColors.MidGray
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Ukuran Kertas Struk",
                            style = MaterialTheme.typography.titleSmall,
                            color = PiloColors.Black
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PiloFilterPill(
                                text = "58 mm (32 kolom)",
                                selected = settings.printerPaperWidthMm != 80,
                                onClick = { onUpdatePaperWidth(58) }
                            )
                            PiloFilterPill(
                                text = "80 mm (48 kolom)",
                                selected = settings.printerPaperWidthMm == 80,
                                onClick = { onUpdatePaperWidth(80) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PiloDarkButton(
                            onClick = { showPrinterPicker = true },
                            height = 46.dp,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bluetooth,
                                contentDescription = null,
                                tint = PiloColors.ElectricGreen,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (settings.hasConfiguredPrinter) "Ganti Printer" else "Pilih Printer Bluetooth",
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        if (settings.hasConfiguredPrinter) {
                            PiloLimeButton(
                                onClick = {
                                    if (!BluetoothThermalPrinter.hasPermission(context)) {
                                        val perms = BluetoothThermalPrinter.requiredPermissions()
                                        if (perms.isNotEmpty()) {
                                            testPrintPermissionLauncher.launch(perms)
                                            return@PiloLimeButton
                                        }
                                    }
                                    testBluetoothPrint()
                                },
                                enabled = !isTestingPrinter,
                                height = 46.dp,
                                modifier = Modifier.weight(0.85f)
                            ) {
                                Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (isTestingPrinter) "Mencetak..." else "Tes Cetak",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Store Profile & Tax Card
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = PiloColors.PureWhite,
                border = BorderStroke(1.dp, PiloColors.HairlineLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    PiloTextField(
                        value = storeName,
                        onValueChange = { storeName = it },
                        label = "Nama Restoran / Usaha",
                        modifier = Modifier.fillMaxWidth()
                    )
                    PiloTextField(
                        value = storeAddress,
                        onValueChange = { storeAddress = it },
                        label = "Alamat Restoran",
                        singleLine = false,
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PiloTextField(
                            value = storePhone,
                            onValueChange = { storePhone = it },
                            label = "Nomor Telepon",
                            modifier = Modifier.weight(1f)
                        )
                        PiloTextField(
                            value = cashierName,
                            onValueChange = { cashierName = it },
                            label = "Nama Kasir Default",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 2.dp),
                        color = PiloColors.HairlineLight
                    )

                    Text(
                        text = "Pajak Restoran (PB1 / PPN)",
                        style = MaterialTheme.typography.titleSmall,
                        color = PiloColors.Black
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(0, 10, 11).forEach { pct ->
                            PiloFilterPill(
                                text = if (pct == 0) "Tanpa Pajak (0%)" else "$pct%",
                                selected = taxDigits.toIntOrNull() == pct,
                                onClick = { taxDigits = pct.toString() }
                            )
                        }
                        PiloTextField(
                            value = taxDigits,
                            onValueChange = { raw ->
                                taxDigits = raw.filter { it.isDigit() }.take(3)
                            },
                            label = "Custom %",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.width(110.dp)
                        )
                    }

                    PiloTextField(
                        value = receiptFooter,
                        onValueChange = { receiptFooter = it },
                        label = "Catatan Footer Struk",
                        singleLine = false,
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        PiloLimeButton(
                            onClick = {
                                onSaveSettings(
                                    settings.copy(
                                        storeName = storeName,
                                        storeAddress = storeAddress,
                                        storePhone = storePhone,
                                        cashierName = cashierName,
                                        taxRatePercent = (taxDigits.toIntOrNull() ?: 0).coerceIn(0, 100),
                                        receiptFooter = receiptFooter
                                    )
                                )
                            },
                            height = 48.dp
                        ) {
                            Text("Simpan Pengaturan", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = PiloColors.PureWhite,
                border = BorderStroke(1.dp, PiloColors.HairlineLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Data Katalog Contoh",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = PiloColors.Black
                        )
                        Text(
                            text = "Kembalikan daftar menu bawaan (riwayat pesanan & struk tidak akan terhapus).",
                            style = MaterialTheme.typography.bodySmall,
                            color = PiloColors.TextSecondary
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    PiloSecondaryButton(onClick = { showResetConfirm = true }) {
                        Text("Reset Menu Contoh", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }

    if (showPrinterPicker) {
        BluetoothPrinterPickerDialog(
            selectedAddress = settings.printerAddress,
            onDismiss = { showPrinterPicker = false },
            onSelectDevice = { device ->
                onSelectPrinter(device.name, device.address)
                showPrinterPicker = false
            },
            onClearPrinter = onClearPrinter
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = PiloColors.PureWhite,
            title = { Text("Reset Menu Contoh?", fontWeight = FontWeight.Bold) },
            text = {
                Text("Daftar kategori & menu akan dikembalikan ke data awal. Riwayat pesanan & struk tetap tersimpan.")
            },
            confirmButton = {
                PiloLimeButton(
                    onClick = {
                        onResetSampleCatalog()
                        showResetConfirm = false
                    },
                    height = 44.dp
                ) {
                    Text("Ya, Reset Menu", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Batal", color = PiloColors.TextSecondary)
                }
            }
        )
    }
}
