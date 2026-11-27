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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.possaas.android.domain.model.CartItem
import com.possaas.android.domain.model.ModifierGroup
import com.possaas.android.domain.model.PricingCalculator
import com.possaas.android.domain.model.Product
import com.possaas.android.domain.model.ProductVariant
import com.possaas.android.domain.model.SelectedModifier
import com.possaas.android.ui.theme.PiloColors
import com.possaas.android.ui.theme.tabularNums

@Composable
fun ProductCustomizationDialog(
    product: Product,
    editingItem: CartItem?,
    onDismiss: () -> Unit,
    onConfirm: (
        variant: ProductVariant,
        modifiers: List<SelectedModifier>,
        quantity: Int,
        note: String
    ) -> Unit
) {
    val initialVariant = remember(product, editingItem) {
        if (editingItem != null) {
            product.variants.firstOrNull { it.id == editingItem.variantId } ?: product.defaultVariant
        } else {
            product.variants.firstOrNull { !product.trackStock || it.stock > 0 } ?: product.defaultVariant
        }
    }

    var selectedVariant by remember(product, editingItem) { mutableStateOf(initialVariant) }
    var quantity by remember(product, editingItem) { mutableIntStateOf(editingItem?.quantity ?: 1) }
    var note by remember(product, editingItem) { mutableStateOf(editingItem?.note ?: "") }

    val selectedQuantitiesByGroup = remember(product, editingItem) {
        mutableStateMapOf<String, Map<String, Int>>().apply {
            product.modifierGroups.forEach { group ->
                val preselected = if (editingItem != null) {
                    editingItem.selectedModifiers
                        .filter { it.groupId == group.id && it.quantity > 0 }
                        .associate { it.optionId to it.quantity }
                } else if (group.isRequired && group.maxSelect == 1 && group.options.isNotEmpty()) {
                    mapOf(group.options.first().id to 1)
                } else {
                    emptyMap()
                }
                put(group.id, preselected)
            }
        }
    }

    val chosenModifiers = remember(selectedQuantitiesByGroup.toMap(), product) {
        product.modifierGroups.flatMap { group ->
            val quantities = selectedQuantitiesByGroup[group.id].orEmpty()
            group.options.mapNotNull { opt ->
                val qty = quantities[opt.id] ?: 0
                if (qty > 0) {
                    SelectedModifier(
                        groupId = group.id,
                        groupName = group.name,
                        optionId = opt.id,
                        optionName = opt.name,
                        priceDelta = opt.priceDelta,
                        cogs = opt.cogs,
                        quantity = qty
                    )
                } else {
                    null
                }
            }
        }
    }

    val validationErrors = PricingCalculator.validateModifierQuantities(
        groups = product.modifierGroups,
        quantitiesByGroup = selectedQuantitiesByGroup
    )
    val maxStock = if (product.trackStock) selectedVariant.stock else Int.MAX_VALUE
    val unitTotal = selectedVariant.price + chosenModifiers.sumOf { it.totalPriceDelta }
    val lineTotal = unitTotal * quantity
    val isOutOfStock = product.trackStock && selectedVariant.stock <= 0

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .padding(24.dp)
                .widthIn(min = 480.dp, max = 600.dp)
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = product.name,
                            style = MaterialTheme.typography.headlineSmall,
                            color = PiloColors.Black
                        )
                        if (product.description.isNotBlank()) {
                            Text(
                                text = product.description,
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
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    if (product.variants.size > 1) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Pilih Varian",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = PiloColors.Black
                                )
                                PiloStatusPill(
                                    text = "Wajib",
                                    dotColor = PiloColors.ElectricGreen,
                                    containerColor = PiloColors.Black,
                                    contentColor = PiloColors.PureWhite
                                )
                            }
                            product.variants.forEach { variant ->
                                val disabled = product.trackStock && variant.stock <= 0
                                val isSelected = selectedVariant.id == variant.id
                                Surface(
                                    onClick = {
                                        if (!disabled) {
                                            selectedVariant = variant
                                            if (product.trackStock && quantity > variant.stock && variant.stock > 0) {
                                                quantity = variant.stock
                                            }
                                        }
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (isSelected) PiloColors.CanvasLight else PiloColors.PureWhite,
                                    border = BorderStroke(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) PiloColors.Black else PiloColors.HairlineLight
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = isSelected,
                                            enabled = !disabled,
                                            colors = RadioButtonDefaults.colors(
                                                selectedColor = PiloColors.Black,
                                                unselectedColor = PiloColors.MidGray
                                            ),
                                            onClick = {
                                                if (!disabled) {
                                                    selectedVariant = variant
                                                    if (product.trackStock && quantity > variant.stock && variant.stock > 0) {
                                                        quantity = variant.stock
                                                    }
                                                }
                                            }
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = variant.name,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (disabled) PiloColors.MidGray else PiloColors.Black
                                            )
                                            if (product.trackStock) {
                                                Text(
                                                    text = if (variant.stock > 0) "Stok: ${variant.stock}" else "Habis",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (variant.stock > 0) PiloColors.TextSecondary else PiloColors.ErrorRed
                                                )
                                            }
                                        }
                                        Text(
                                            text = PricingCalculator.formatRupiah(variant.price),
                                            style = MaterialTheme.typography.titleSmall.tabularNums(),
                                            color = PiloColors.Black
                                        )
                                    }
                                }
                            }
                        }
                    }

                    product.modifierGroups.forEach { group ->
                        ModifierGroupSection(
                            group = group,
                            optionQuantities = selectedQuantitiesByGroup[group.id].orEmpty(),
                            onQuantitiesChanged = { updated ->
                                selectedQuantitiesByGroup[group.id] = updated
                            }
                        )
                    }

                    PiloTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = "Catatan Dapur / Kasir (Opsional)",
                        placeholder = "Contoh: Jangan pakai daun bawang",
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (validationErrors.isNotEmpty()) {
                    Text(
                        text = validationErrors.first(),
                        style = MaterialTheme.typography.labelMedium,
                        color = PiloColors.ErrorRed,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
                    )
                }

                HorizontalDivider(color = PiloColors.HairlineLight)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            onClick = { if (quantity > 1) quantity-- },
                            enabled = quantity > 1,
                            shape = CircleShape,
                            color = PiloColors.SurfaceSubtle,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Remove,
                                contentDescription = "Kurangi",
                                tint = if (quantity > 1) PiloColors.Black else PiloColors.MidGray,
                                modifier = Modifier.padding(11.dp)
                            )
                        }
                        Text(
                            text = quantity.toString(),
                            style = MaterialTheme.typography.titleLarge.tabularNums(),
                            fontWeight = FontWeight.Bold,
                            color = PiloColors.Black,
                            modifier = Modifier.padding(horizontal = 18.dp)
                        )
                        Surface(
                            onClick = { if (quantity < maxStock) quantity++ },
                            enabled = !isOutOfStock && quantity < maxStock,
                            shape = CircleShape,
                            color = PiloColors.Black,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Tambah",
                                tint = PiloColors.ElectricGreen,
                                modifier = Modifier.padding(11.dp)
                            )
                        }
                    }

                    Spacer(Modifier.width(16.dp))

                    PiloLimeButton(
                        onClick = {
                            onConfirm(selectedVariant, chosenModifiers, quantity, note.trim())
                        },
                        enabled = validationErrors.isEmpty() && !isOutOfStock,
                        height = 50.dp
                    ) {
                        Text(
                            text = if (editingItem != null) {
                                "Simpan • ${PricingCalculator.formatRupiah(lineTotal)}"
                            } else {
                                "Tambah • ${PricingCalculator.formatRupiah(lineTotal)}"
                            },
                            style = MaterialTheme.typography.labelLarge.tabularNums(),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ModifierGroupSection(
    group: ModifierGroup,
    optionQuantities: Map<String, Int>,
    onQuantitiesChanged: (Map<String, Int>) -> Unit
) {
    val isSingleChoice = group.maxSelect == 1
    val totalInGroup = optionQuantities.values.sum()
    val subtitle = buildString {
        append(if (group.isRequired) "Wajib pilih 1" else "Opsional")
        if (!isSingleChoice) {
            if (group.maxSelect > 0) append(" • maks. ${group.maxSelect}") else append(" • bisa atur jumlah")
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = group.name,
                style = MaterialTheme.typography.titleSmall,
                color = PiloColors.Black
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = if (group.isRequired) PiloColors.Black else PiloColors.SurfaceSubtle
            ) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (group.isRequired) PiloColors.ElectricGreen else PiloColors.TextSecondary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        group.options.filter { it.isAvailable }.forEach { option ->
            val currentQty = optionQuantities[option.id] ?: 0
            val isSelected = currentQty > 0
            val canIncrement = group.maxSelect <= 0 || totalInGroup < group.maxSelect

            Surface(
                onClick = {
                    if (isSingleChoice) {
                        onQuantitiesChanged(mapOf(option.id to 1))
                    } else if (canIncrement) {
                        onQuantitiesChanged(optionQuantities + (option.id to currentQty + 1))
                    }
                },
                shape = RoundedCornerShape(14.dp),
                color = if (isSelected) PiloColors.CanvasLight else PiloColors.PureWhite,
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) PiloColors.Black else PiloColors.HairlineLight
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = if (isSingleChoice) 6.dp else 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isSingleChoice) {
                        RadioButton(
                            selected = isSelected,
                            colors = RadioButtonDefaults.colors(
                                selectedColor = PiloColors.Black,
                                unselectedColor = PiloColors.MidGray
                            ),
                            onClick = { onQuantitiesChanged(mapOf(option.id to 1)) }
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = option.name,
                            style = MaterialTheme.typography.bodyMedium,
                            color = PiloColors.Black,
                            modifier = Modifier.weight(1f)
                        )
                        if (option.priceDelta > 0L) {
                            Text(
                                text = "+${PricingCalculator.formatRupiah(option.priceDelta)}",
                                style = MaterialTheme.typography.labelLarge.tabularNums(),
                                color = PiloColors.Black
                            )
                        }
                    } else {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = option.name,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                color = PiloColors.Black
                            )
                            if (option.priceDelta > 0L) {
                                val priceText = if (currentQty > 1) {
                                    "+${PricingCalculator.formatRupiah(option.priceDelta)}/pcs (${PricingCalculator.formatRupiah(option.priceDelta * currentQty)})"
                                } else {
                                    "+${PricingCalculator.formatRupiah(option.priceDelta)}"
                                }
                                Text(
                                    text = priceText,
                                    style = MaterialTheme.typography.labelSmall.tabularNums(),
                                    color = if (isSelected) PiloColors.Black else PiloColors.TextSecondary
                                )
                            } else {
                                Text(
                                    text = "Gratis",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PiloColors.MidGray
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (currentQty > 0) {
                                Surface(
                                    onClick = {
                                        val nextQty = currentQty - 1
                                        val updated = if (nextQty <= 0) {
                                            optionQuantities - option.id
                                        } else {
                                            optionQuantities + (option.id to nextQty)
                                        }
                                        onQuantitiesChanged(updated)
                                    },
                                    shape = CircleShape,
                                    color = PiloColors.PureWhite,
                                    border = BorderStroke(1.dp, PiloColors.HairlineLight),
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Remove,
                                        contentDescription = "Kurangi ${option.name}",
                                        tint = PiloColors.Black,
                                        modifier = Modifier.padding(7.dp)
                                    )
                                }
                                Text(
                                    text = currentQty.toString(),
                                    style = MaterialTheme.typography.titleSmall.tabularNums(),
                                    fontWeight = FontWeight.Bold,
                                    color = PiloColors.Black
                                )
                            }

                            Surface(
                                onClick = {
                                    if (canIncrement) {
                                        onQuantitiesChanged(optionQuantities + (option.id to currentQty + 1))
                                    }
                                },
                                enabled = canIncrement,
                                shape = CircleShape,
                                color = if (isSelected) PiloColors.ElectricGreen else PiloColors.Black,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Tambah ${option.name}",
                                    tint = if (isSelected) PiloColors.Black else PiloColors.ElectricGreen,
                                    modifier = Modifier.padding(7.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
