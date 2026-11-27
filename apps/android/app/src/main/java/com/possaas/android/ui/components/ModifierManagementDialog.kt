package com.possaas.android.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.possaas.android.data.repository.SaveModifierGroupRequest
import com.possaas.android.data.repository.SaveModifierOptionInput
import com.possaas.android.domain.model.ModifierGroup
import com.possaas.android.domain.model.PricingCalculator
import com.possaas.android.ui.theme.PiloColors
import com.possaas.android.ui.theme.tabularNums

@Composable
fun ModifierManagementDialog(
    modifierGroups: List<ModifierGroup>,
    initialOpenCreateForm: Boolean = false,
    onSaveModifierGroup: (SaveModifierGroupRequest) -> Unit,
    onDeleteModifierGroup: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var editingGroup by remember { mutableStateOf<ModifierGroup?>(null) }
    var showForm by remember { mutableStateOf(initialOpenCreateForm) }
    var deletingGroup by remember { mutableStateOf<ModifierGroup?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .padding(24.dp)
                .widthIn(min = 520.dp, max = 660.dp)
                .heightIn(max = 720.dp),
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
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = null,
                                tint = PiloColors.Black,
                                modifier = Modifier.padding(9.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            PiloTwoToneTitle(primary = "Topping", secondary = "& Opsi")
                            Text(
                                text = "Atur pilihan tambahan makanan, saus, level pedas, dan minuman",
                                style = MaterialTheme.typography.bodySmall,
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
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${modifierGroups.size} Grup Opsi Tersedia",
                            style = MaterialTheme.typography.titleSmall.tabularNums(),
                            color = PiloColors.Black
                        )
                        PiloLimeButton(
                            onClick = {
                                editingGroup = null
                                showForm = true
                            },
                            height = 42.dp
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Buat Grup Baru", fontWeight = FontWeight.Bold)
                        }
                    }

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(modifierGroups, key = { it.id }) { group ->
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = PiloColors.CanvasLight,
                                border = BorderStroke(1.dp, PiloColors.HairlineLight),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = group.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = PiloColors.Black
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = if (group.isRequired) PiloColors.Black else PiloColors.ElectricGreen
                                            ) {
                                                Text(
                                                    text = if (group.isRequired) "Pilih 1 (Wajib)" else "Topping (Bisa Qty)",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = if (group.isRequired) PiloColors.ElectricGreen else PiloColors.Black,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        val preview = group.options.joinToString(" • ") { opt ->
                                            if (opt.priceDelta > 0L) {
                                                "${opt.name} (+${PricingCalculator.formatRupiah(opt.priceDelta)})"
                                            } else {
                                                opt.name
                                            }
                                        }
                                        Text(
                                            text = preview,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = PiloColors.TextSecondary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Spacer(Modifier.width(10.dp))

                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Surface(
                                            onClick = {
                                                editingGroup = group
                                                showForm = true
                                            },
                                            shape = CircleShape,
                                            color = PiloColors.PureWhite,
                                            border = BorderStroke(1.dp, PiloColors.HairlineLight),
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Edit,
                                                contentDescription = "Ubah ${group.name}",
                                                tint = PiloColors.Black,
                                                modifier = Modifier.padding(8.dp)
                                            )
                                        }
                                        Surface(
                                            onClick = { deletingGroup = group },
                                            shape = CircleShape,
                                            color = PiloColors.ErrorSoftBg,
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = "Hapus ${group.name}",
                                                tint = PiloColors.ErrorRed,
                                                modifier = Modifier.padding(8.dp)
                                            )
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
                    horizontalArrangement = Arrangement.End
                ) {
                    PiloSecondaryButton(onClick = onDismiss, height = 44.dp) {
                        Text("Tutup", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }

    if (showForm) {
        ModifierGroupFormDialog(
            editingGroup = editingGroup,
            onDismiss = { showForm = false },
            onSave = { request ->
                onSaveModifierGroup(request)
                showForm = false
            }
        )
    }

    deletingGroup?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingGroup = null },
            containerColor = PiloColors.PureWhite,
            title = { Text("Hapus Grup \"${target.name}\"?", fontWeight = FontWeight.Bold) },
            text = {
                Text("Grup opsi ini akan dilepas dari semua menu yang memakainya (transaksi lama di riwayat tetap aman).")
            },
            confirmButton = {
                PiloLimeButton(
                    onClick = {
                        onDeleteModifierGroup(target.id)
                        deletingGroup = null
                    },
                    height = 44.dp
                ) {
                    Text("Hapus", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingGroup = null }) {
                    Text("Batal", color = PiloColors.TextSecondary)
                }
            }
        )
    }
}

private data class OptionDraftRow(
    val id: String? = null,
    val name: String = "",
    val priceDigits: String = "0"
)

@Composable
private fun ModifierGroupFormDialog(
    editingGroup: ModifierGroup?,
    onDismiss: () -> Unit,
    onSave: (SaveModifierGroupRequest) -> Unit
) {
    var groupName by remember(editingGroup) { mutableStateOf(editingGroup?.name ?: "") }
    var isRequired by remember(editingGroup) { mutableStateOf(editingGroup?.isRequired ?: false) }

    val optionRows = remember(editingGroup) {
        mutableStateListOf<OptionDraftRow>().apply {
            if (editingGroup != null && editingGroup.options.isNotEmpty()) {
                editingGroup.options.forEach { opt ->
                    add(OptionDraftRow(id = opt.id, name = opt.name, priceDigits = opt.priceDelta.toString()))
                }
            } else {
                add(OptionDraftRow(name = "", priceDigits = "0"))
            }
        }
    }

    val validOptions = optionRows.filter { it.name.trim().isNotBlank() }
    val isValid = groupName.trim().isNotBlank() && validOptions.isNotEmpty()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .padding(24.dp)
                .widthIn(min = 500.dp, max = 620.dp)
                .heightIn(max = 720.dp),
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
                    PiloTwoToneTitle(
                        primary = if (editingGroup == null) "Buat Grup" else "Ubah Grup",
                        secondary = "Opsi"
                    )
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
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    PiloTextField(
                        value = groupName,
                        onValueChange = { groupName = it },
                        label = "Nama Grup Opsi / Topping *",
                        placeholder = "Contoh: Topping Mie, Saus Steak, Level Kematangan",
                        modifier = Modifier.fillMaxWidth()
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Tipe Pilihan",
                            style = MaterialTheme.typography.titleSmall,
                            color = PiloColors.Black
                        )
                        PiloSegmentedControl(
                            items = listOf(false, true),
                            selectedItem = isRequired,
                            labelProvider = { required ->
                                if (required) "Pilih 1 (Wajib)" else "Tambahan / Topping (Bisa Qty)"
                            },
                            onSelect = { isRequired = it }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Daftar Pilihan (${optionRows.size})",
                            style = MaterialTheme.typography.titleSmall,
                            color = PiloColors.Black
                        )
                        PiloSecondaryButton(
                            onClick = { optionRows.add(OptionDraftRow(name = "", priceDigits = "0")) },
                            height = 38.dp
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Tambah Pilihan", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    optionRows.forEachIndexed { idx, row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PiloTextField(
                                value = row.name,
                                onValueChange = { newName ->
                                    optionRows[idx] = row.copy(name = newName)
                                },
                                label = "Nama Pilihan ${idx + 1}",
                                placeholder = "Contoh: Extra Telur",
                                modifier = Modifier.weight(1.4f)
                            )
                            PiloTextField(
                                value = row.priceDigits,
                                onValueChange = { raw ->
                                    optionRows[idx] = row.copy(priceDigits = raw.filter { it.isDigit() }.take(8))
                                },
                                label = "Harga +",
                                prefix = { Text("Rp ") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(0.9f)
                            )
                            if (optionRows.size > 1) {
                                Surface(
                                    onClick = { optionRows.removeAt(idx) },
                                    shape = CircleShape,
                                    color = PiloColors.ErrorSoftBg,
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Hapus pilihan",
                                        tint = PiloColors.ErrorRed,
                                        modifier = Modifier.padding(9.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = PiloColors.HairlineLight)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    PiloSecondaryButton(onClick = onDismiss) {
                        Text("Batal", fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.width(10.dp))
                    PiloLimeButton(
                        onClick = {
                            onSave(
                                SaveModifierGroupRequest(
                                    id = editingGroup?.id,
                                    name = groupName.trim(),
                                    isRequired = isRequired,
                                    options = validOptions.map { row ->
                                        SaveModifierOptionInput(
                                            id = row.id,
                                            name = row.name.trim(),
                                            priceDelta = row.priceDigits.toLongOrNull() ?: 0L
                                        )
                                    }
                                )
                            )
                        },
                        enabled = isValid,
                        height = 48.dp
                    ) {
                        Text("Simpan Grup", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
