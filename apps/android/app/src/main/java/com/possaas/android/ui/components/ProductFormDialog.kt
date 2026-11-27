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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.possaas.android.data.repository.SaveProductRequest
import com.possaas.android.domain.model.Category
import com.possaas.android.domain.model.ModifierGroup
import com.possaas.android.domain.model.Product
import com.possaas.android.ui.theme.PiloColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductFormDialog(
    editingProduct: Product?,
    categories: List<Category>,
    modifierGroups: List<ModifierGroup>,
    onOpenModifierManager: (() -> Unit)? = null,
    onDismiss: () -> Unit,
    onSave: (SaveProductRequest) -> Unit
) {
    var name by remember(editingProduct) { mutableStateOf(editingProduct?.name ?: "") }
    var sku by remember(editingProduct) { mutableStateOf(editingProduct?.sku ?: "") }
    var description by remember(editingProduct) { mutableStateOf(editingProduct?.description ?: "") }
    var unit by remember(editingProduct) { mutableStateOf(editingProduct?.unit ?: "porsi") }
    var selectedCategoryId by remember(editingProduct, categories) {
        mutableStateOf(editingProduct?.categoryId ?: categories.firstOrNull()?.id.orEmpty())
    }
    var categoryExpanded by remember { mutableStateOf(false) }

    val defaultVariant = editingProduct?.defaultVariant
    var priceDigits by remember(editingProduct) { mutableStateOf(defaultVariant?.price?.toString() ?: "") }
    var cogsDigits by remember(editingProduct) { mutableStateOf(defaultVariant?.cogs?.toString() ?: "0") }
    var stockDigits by remember(editingProduct) { mutableStateOf(defaultVariant?.stock?.toString() ?: "25") }
    var trackStock by remember(editingProduct) { mutableStateOf(editingProduct?.trackStock ?: true) }
    var isActive by remember(editingProduct) { mutableStateOf(editingProduct?.isActive ?: true) }
    var selectedModifierIds by remember(editingProduct) {
        mutableStateOf(editingProduct?.modifierGroups?.map { it.id }?.toSet() ?: emptySet())
    }

    val selectedCategoryName = categories.firstOrNull { it.id == selectedCategoryId }?.name ?: "Pilih Kategori"
    val parsedPrice = priceDigits.toLongOrNull()
    val parsedCogs = cogsDigits.toLongOrNull() ?: 0L
    val parsedStock = stockDigits.toIntOrNull() ?: 0
    val isValid = name.isNotBlank() && selectedCategoryId.isNotBlank() && parsedPrice != null && parsedPrice >= 0L

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .padding(24.dp)
                .widthIn(min = 500.dp, max = 640.dp)
                .heightIn(max = 750.dp),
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
                        primary = if (editingProduct == null) "Tambah" else "Ubah",
                        secondary = "Menu"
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
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PiloTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = "Nama Menu *",
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ExposedDropdownMenuBox(
                            expanded = categoryExpanded,
                            onExpandedChange = { categoryExpanded = it },
                            modifier = Modifier.weight(1.4f)
                        ) {
                            OutlinedTextField(
                                value = selectedCategoryName,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Kategori *") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = PiloColors.PureWhite,
                                    unfocusedContainerColor = PiloColors.CanvasLight,
                                    focusedBorderColor = PiloColors.Black,
                                    unfocusedBorderColor = PiloColors.HairlineLight
                                ),
                                modifier = Modifier
                                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = categoryExpanded,
                                onDismissRequest = { categoryExpanded = false }
                            ) {
                                categories.forEach { category ->
                                    DropdownMenuItem(
                                        text = { Text(category.name) },
                                        onClick = {
                                            selectedCategoryId = category.id
                                            categoryExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        PiloTextField(
                            value = sku,
                            onValueChange = { sku = it },
                            label = "SKU (Opsional)",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PiloTextField(
                            value = priceDigits,
                            onValueChange = { priceDigits = it.filter { ch -> ch.isDigit() }.take(10) },
                            label = "Harga Jual (Rp) *",
                            prefix = { Text("Rp ") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        PiloTextField(
                            value = cogsDigits,
                            onValueChange = { cogsDigits = it.filter { ch -> ch.isDigit() }.take(10) },
                            label = "HPP / Modal (Rp)",
                            prefix = { Text("Rp ") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PiloTextField(
                            value = stockDigits,
                            onValueChange = { stockDigits = it.filter { ch -> ch.isDigit() }.take(6) },
                            label = "Stok Saat Ini",
                            enabled = trackStock,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        PiloTextField(
                            value = unit,
                            onValueChange = { unit = it },
                            label = "Satuan",
                            placeholder = "porsi / cup",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    PiloTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = "Deskripsi Singkat (Opsional)",
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Lacak Stok Otomatis", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            Text(
                                "Kurangi stok otomatis saat pesanan selesai",
                                style = MaterialTheme.typography.bodySmall,
                                color = PiloColors.TextSecondary
                            )
                        }
                        Switch(
                            checked = trackStock,
                            onCheckedChange = { trackStock = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = PiloColors.ElectricGreen,
                                checkedTrackColor = PiloColors.Black
                            )
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Menu Aktif di Kasir", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            Text(
                                "Tampilkan menu di halaman kasir",
                                style = MaterialTheme.typography.bodySmall,
                                color = PiloColors.TextSecondary
                            )
                        }
                        Switch(
                            checked = isActive,
                            onCheckedChange = { isActive = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = PiloColors.ElectricGreen,
                                checkedTrackColor = PiloColors.Black
                            )
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Opsi / Topping Tambahan",
                                style = MaterialTheme.typography.titleSmall,
                                color = PiloColors.Black
                            )
                            if (onOpenModifierManager != null) {
                                TextButton(onClick = onOpenModifierManager) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Kelola / Buat Baru", fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                        if (modifierGroups.isEmpty()) {
                            Text(
                                text = "Belum ada grup topping/opsi. Klik \"Kelola / Buat Baru\" untuk membuatnya.",
                                style = MaterialTheme.typography.bodySmall,
                                color = PiloColors.TextSecondary
                            )
                        }
                        modifierGroups.forEach { group ->
                            val checked = group.id in selectedModifierIds
                            Surface(
                                onClick = {
                                    selectedModifierIds = if (checked) {
                                        selectedModifierIds - group.id
                                    } else {
                                        selectedModifierIds + group.id
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = if (checked) PiloColors.CanvasLight else PiloColors.PureWhite,
                                border = BorderStroke(1.dp, if (checked) PiloColors.Black else PiloColors.HairlineLight)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = checked,
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = PiloColors.Black,
                                            checkmarkColor = PiloColors.ElectricGreen
                                        ),
                                        onCheckedChange = { want ->
                                            selectedModifierIds = if (want) {
                                                selectedModifierIds + group.id
                                            } else {
                                                selectedModifierIds - group.id
                                            }
                                        }
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = group.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium,
                                            color = PiloColors.Black
                                        )
                                        val desc = buildString {
                                            append(if (group.isRequired) "Pilih 1 (Wajib)" else "Topping (Bisa Qty)")
                                            if (group.options.isNotEmpty()) {
                                                append(" • ")
                                                append(group.options.joinToString(", ") { it.name })
                                            }
                                        }
                                        Text(
                                            text = desc,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = PiloColors.TextSecondary,
                                            maxLines = 1
                                        )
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
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    PiloSecondaryButton(onClick = onDismiss) {
                        Text("Batal", fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.width(10.dp))
                    PiloLimeButton(
                        onClick = {
                            onSave(
                                SaveProductRequest(
                                    id = editingProduct?.id,
                                    categoryId = selectedCategoryId,
                                    sku = sku.trim(),
                                    name = name.trim(),
                                    description = description.trim(),
                                    unit = unit.trim(),
                                    price = parsedPrice ?: 0L,
                                    cogs = parsedCogs,
                                    stock = parsedStock,
                                    trackStock = trackStock,
                                    isActive = isActive,
                                    modifierGroupIds = selectedModifierIds.toList()
                                )
                            )
                        },
                        enabled = isValid,
                        height = 48.dp
                    ) {
                        Text("Simpan Menu", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
