package com.possaas.android.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import com.possaas.android.data.repository.SaveModifierGroupRequest
import com.possaas.android.data.repository.SaveProductRequest
import com.possaas.android.domain.model.PricingCalculator
import com.possaas.android.domain.model.Product
import com.possaas.android.ui.components.CategoryManagementDialog
import com.possaas.android.ui.components.ModifierManagementDialog
import com.possaas.android.ui.components.PiloFilterPill
import com.possaas.android.ui.components.PiloLimeButton
import com.possaas.android.ui.components.PiloSecondaryButton
import com.possaas.android.ui.components.PiloTextField
import com.possaas.android.ui.components.PiloTwoToneTitle
import com.possaas.android.ui.components.ProductFormDialog
import com.possaas.android.ui.state.PosUiState
import com.possaas.android.ui.theme.PiloColors
import com.possaas.android.ui.theme.tabularNums

@Composable
fun MenuManagementScreen(
    uiState: PosUiState,
    onSaveCategory: (String) -> Unit,
    onRenameCategory: (String, String) -> Unit,
    onDeleteCategory: (String, String?) -> Unit,
    onSaveModifierGroup: (SaveModifierGroupRequest) -> Unit,
    onDeleteModifierGroup: (String) -> Unit,
    onSaveProduct: (SaveProductRequest) -> Unit,
    onToggleProductActive: (String, Boolean) -> Unit,
    onUpdateVariantStock: (String, Int) -> Unit,
    onDeleteProduct: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf<String?>(null) }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var showModifierDialog by remember { mutableStateOf(false) }
    var showProductForm by remember { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<Product?>(null) }
    var productToDelete by remember { mutableStateOf<Product?>(null) }

    val filteredProducts = remember(uiState.allProducts, searchQuery, selectedCategoryId) {
        val q = searchQuery.trim().lowercase()
        uiState.allProducts.filter { product ->
            val matchCat = selectedCategoryId == null || product.categoryId == selectedCategoryId
            val matchQuery = q.isBlank() ||
                product.name.lowercase().contains(q) ||
                product.sku.lowercase().contains(q)
            matchCat && matchQuery
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PiloColors.CanvasLight)
            .padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                PiloTwoToneTitle(primary = "Kelola", secondary = "Menu")
                Text(
                    text = "Tambah menu, ubah harga, atau atur stok harian restoran secara lokal.",
                    style = MaterialTheme.typography.bodySmall,
                    color = PiloColors.TextSecondary
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PiloSecondaryButton(onClick = { showCategoryDialog = true }, height = 46.dp) {
                    Icon(Icons.Rounded.Category, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Kategori")
                }
                PiloSecondaryButton(onClick = { showModifierDialog = true }, height = 46.dp) {
                    Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Topping & Opsi")
                }
                PiloLimeButton(
                    onClick = {
                        editingProduct = null
                        showProductForm = true
                    },
                    height = 46.dp
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Tambah Menu", fontWeight = FontWeight.Bold)
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PiloTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = "Cari menu atau SKU...",
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = PiloColors.MidGray) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Clear, contentDescription = "Bersihkan")
                        }
                    }
                },
                modifier = Modifier.weight(0.45f)
            )
            LazyRow(
                modifier = Modifier.weight(0.55f),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    PiloFilterPill(
                        text = "Semua",
                        selected = selectedCategoryId == null,
                        onClick = { selectedCategoryId = null }
                    )
                }
                items(uiState.categories, key = { it.id }) { category ->
                    PiloFilterPill(
                        text = category.name,
                        selected = selectedCategoryId == category.id,
                        onClick = {
                            selectedCategoryId = if (selectedCategoryId == category.id) null else category.id
                        }
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(filteredProducts, key = { it.id }) { product ->
                val defaultVariant = product.defaultVariant
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = PiloColors.PureWhite,
                    border = BorderStroke(1.dp, PiloColors.HairlineLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1.6f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = product.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = PiloColors.Black
                            )
                            Text(
                                text = "${product.categoryName} • SKU ${product.sku} • ${product.variants.size} varian",
                                style = MaterialTheme.typography.bodySmall,
                                color = PiloColors.TextSecondary
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = PricingCalculator.formatRupiah(defaultVariant.price),
                                style = MaterialTheme.typography.titleSmall.tabularNums(),
                                fontWeight = FontWeight.Bold,
                                color = PiloColors.Black
                            )
                            Text(
                                text = "HPP ${PricingCalculator.formatRupiah(defaultVariant.cogs)}",
                                style = MaterialTheme.typography.labelSmall.tabularNums(),
                                color = PiloColors.TextSecondary
                            )
                        }

                        Spacer(Modifier.width(16.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (product.trackStock) {
                                Surface(
                                    onClick = {
                                        onUpdateVariantStock(
                                            defaultVariant.id,
                                            (defaultVariant.stock - 1).coerceAtLeast(0)
                                        )
                                    },
                                    shape = CircleShape,
                                    color = PiloColors.SurfaceSubtle,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Remove,
                                        contentDescription = "Kurangi stok",
                                        tint = PiloColors.Black,
                                        modifier = Modifier.padding(7.dp)
                                    )
                                }
                                Text(
                                    text = "Stok ${defaultVariant.stock}",
                                    style = MaterialTheme.typography.bodySmall.tabularNums(),
                                    fontWeight = FontWeight.SemiBold,
                                    color = PiloColors.Black,
                                    modifier = Modifier.padding(horizontal = 6.dp)
                                )
                                Surface(
                                    onClick = {
                                        onUpdateVariantStock(defaultVariant.id, defaultVariant.stock + 1)
                                    },
                                    shape = CircleShape,
                                    color = PiloColors.Black,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Add,
                                        contentDescription = "Tambah stok",
                                        tint = PiloColors.ElectricGreen,
                                        modifier = Modifier.padding(7.dp)
                                    )
                                }
                            } else {
                                Text(
                                    text = "Tanpa batas stok",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PiloColors.TextSecondary
                                )
                            }
                        }

                        Spacer(Modifier.width(16.dp))

                        Switch(
                            checked = product.isActive,
                            onCheckedChange = { active -> onToggleProductActive(product.id, active) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = PiloColors.ElectricGreen,
                                checkedTrackColor = PiloColors.Black
                            )
                        )

                        Spacer(Modifier.width(10.dp))

                        Surface(
                            onClick = {
                                editingProduct = product
                                showProductForm = true
                            },
                            shape = CircleShape,
                            color = PiloColors.SurfaceSubtle,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Edit,
                                contentDescription = "Ubah menu",
                                tint = PiloColors.Black,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        Surface(
                            onClick = { productToDelete = product },
                            shape = CircleShape,
                            color = PiloColors.ErrorSoftBg,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Hapus menu",
                                tint = PiloColors.ErrorRed,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCategoryDialog) {
        CategoryManagementDialog(
            categories = uiState.categories,
            allProducts = uiState.allProducts,
            onAddCategory = onSaveCategory,
            onRenameCategory = onRenameCategory,
            onDeleteCategory = onDeleteCategory,
            onDismiss = { showCategoryDialog = false }
        )
    }

    if (showProductForm) {
        ProductFormDialog(
            editingProduct = editingProduct,
            categories = uiState.categories,
            modifierGroups = uiState.modifierGroups,
            onOpenModifierManager = { showModifierDialog = true },
            onDismiss = { showProductForm = false },
            onSave = { request ->
                onSaveProduct(request)
                showProductForm = false
            }
        )
    }

    if (showModifierDialog) {
        ModifierManagementDialog(
            modifierGroups = uiState.modifierGroups,
            onSaveModifierGroup = onSaveModifierGroup,
            onDeleteModifierGroup = onDeleteModifierGroup,
            onDismiss = { showModifierDialog = false }
        )
    }

    productToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { productToDelete = null },
            containerColor = PiloColors.PureWhite,
            title = { Text("Hapus Menu?", fontWeight = FontWeight.Bold) },
            text = { Text("Menu \"${target.name}\" akan dihapus dari daftar kasir offline.") },
            confirmButton = {
                PiloLimeButton(
                    onClick = {
                        onDeleteProduct(target.id)
                        productToDelete = null
                    },
                    height = 44.dp
                ) {
                    Text("Hapus", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { productToDelete = null }) {
                    Text("Batal", color = PiloColors.TextSecondary)
                }
            }
        )
    }
}
