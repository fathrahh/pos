package com.possaas.android.ui.components

import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.BluetoothSearching
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.possaas.android.ui.receipt.BluetoothThermalPrinter
import com.possaas.android.ui.receipt.PairedBluetoothDevice
import com.possaas.android.ui.theme.PiloColors
import com.possaas.android.ui.theme.tabularNums

@Composable
fun BluetoothPrinterPickerDialog(
    selectedAddress: String,
    onDismiss: () -> Unit,
    onSelectDevice: (PairedBluetoothDevice) -> Unit,
    onClearPrinter: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var devices by remember { mutableStateOf<List<PairedBluetoothDevice>>(emptyList()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var needsPermission by remember { mutableStateOf(!BluetoothThermalPrinter.hasPermission(context)) }

    fun loadPaired() {
        needsPermission = !BluetoothThermalPrinter.hasPermission(context)
        if (needsPermission) {
            devices = emptyList()
            errorMessage = "Izinkan akses Bluetooth agar daftar printer yang sudah di-pair bisa dibaca."
            return
        }
        BluetoothThermalPrinter.getPairedDevices(context)
            .onSuccess { list ->
                devices = list
                errorMessage = if (list.isEmpty()) {
                    "Belum ada printer Bluetooth yang di-pair di tablet ini. Pair printer lewat Pengaturan Bluetooth Android dulu."
                } else {
                    null
                }
            }
            .onFailure { err ->
                devices = emptyList()
                errorMessage = err.message ?: "Gagal membaca perangkat Bluetooth"
            }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        loadPaired()
    }

    LaunchedEffect(Unit) {
        if (needsPermission) {
            val perms = BluetoothThermalPrinter.requiredPermissions()
            if (perms.isNotEmpty()) {
                permissionLauncher.launch(perms)
            } else {
                loadPaired()
            }
        } else {
            loadPaired()
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .padding(24.dp)
                .widthIn(min = 460.dp, max = 560.dp)
                .heightIn(max = 640.dp),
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
                                imageVector = Icons.Rounded.Bluetooth,
                                contentDescription = null,
                                tint = PiloColors.Black,
                                modifier = Modifier.padding(9.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            PiloTwoToneTitle(primary = "Printer", secondary = "Bluetooth")
                            Text(
                                text = "Pilih printer thermal yang sudah di-pair",
                                style = MaterialTheme.typography.bodySmall,
                                color = PiloColors.TextSecondary
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            onClick = { loadPaired() },
                            shape = CircleShape,
                            color = PiloColors.SurfaceSubtle,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Muat ulang",
                                tint = PiloColors.Black,
                                modifier = Modifier.padding(9.dp)
                            )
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
                }

                HorizontalDivider(color = PiloColors.HairlineLight)

                Box(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp)
                ) {
                    if (errorMessage != null) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = PiloColors.SurfaceSubtle,
                                modifier = Modifier.size(56.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.BluetoothSearching,
                                    contentDescription = null,
                                    tint = PiloColors.Black,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                            Text(
                                text = errorMessage.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = PiloColors.TextSecondary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                if (needsPermission) {
                                    PiloLimeButton(
                                        onClick = {
                                            val perms = BluetoothThermalPrinter.requiredPermissions()
                                            if (perms.isNotEmpty()) permissionLauncher.launch(perms)
                                        },
                                        height = 44.dp
                                    ) {
                                        Text("Izinkan Bluetooth", fontWeight = FontWeight.Bold)
                                    }
                                }
                                PiloDarkButton(
                                    onClick = {
                                        context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
                                    },
                                    height = 44.dp
                                ) {
                                    Text("Pengaturan Bluetooth")
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(devices, key = { it.address }) { device ->
                                val isSelected = device.address == selectedAddress
                                Surface(
                                    onClick = { onSelectDevice(device) },
                                    shape = RoundedCornerShape(18.dp),
                                    color = if (isSelected) PiloColors.CanvasLight else PiloColors.PureWhite,
                                    border = BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) PiloColors.Black else PiloColors.HairlineLight
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = device.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = PiloColors.Black
                                            )
                                            Text(
                                                text = device.address,
                                                style = MaterialTheme.typography.bodySmall.tabularNums(),
                                                color = PiloColors.TextSecondary
                                            )
                                        }
                                        if (isSelected) {
                                            Surface(
                                                shape = CircleShape,
                                                color = PiloColors.ElectricGreen,
                                                modifier = Modifier.size(30.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = "Terpilih",
                                                    tint = PiloColors.Black,
                                                    modifier = Modifier.padding(6.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = PiloColors.HairlineLight)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = {
                            context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
                        }
                    ) {
                        Text("Pair Printer Baru", color = PiloColors.Black, fontWeight = FontWeight.SemiBold)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (selectedAddress.isNotBlank() && onClearPrinter != null) {
                            PiloSecondaryButton(
                                onClick = {
                                    onClearPrinter()
                                    onDismiss()
                                },
                                height = 42.dp
                            ) {
                                Text("Hapus Printer")
                            }
                        }
                        PiloSecondaryButton(onClick = onDismiss, height = 42.dp) {
                            Text("Tutup")
                        }
                    }
                }
            }
        }
    }
}
