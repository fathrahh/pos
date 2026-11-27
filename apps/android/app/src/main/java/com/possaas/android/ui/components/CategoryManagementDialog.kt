package com.possaas.android.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.possaas.android.domain.model.Category
import com.possaas.android.domain.model.Product
import com.possaas.android.ui.theme.PiloColors
import com.possaas.android.ui.theme.tabularNums

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryManagementDialog(
    categories: List<Category>,
    allProducts: List<Product>,
    onAddCategory: (String) -> Unit,
    onRenameCategory: (categoryId: String, name: String) -> Unit,
    onDeleteCategory: (categoryId: String, fallbackCategoryId: String?) -> Unit,
    onDismiss: () -> Unit
) {
    var newCategoryName by remember { mutableStateOf("") }
    var renamingCategory by remember { mutableStateOf<Category?>(null) }
    var deletingCategory by remember { mutableStateOf<Category?>(null) }

    val countByCategory = remember(allProducts) {
        allProducts.groupingBy { it.categoryId }.eachCount()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .padding(24.dp)
                .widthIn(min = 480.dp, max = 600.dp)
                .heightIn(max = 680.dp),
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
                                imageVector = Icons.Rounded.Category,
                                contentDescription = null,
                                tint = PiloColors.Black,
                                modifier = Modifier.padding(9.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            PiloTwoToneTitle(primary = "Kelola", secondary = "Kategori")
                            Text(
                                text = "Tambah, ubah nama, atau hapus kategori menu",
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
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Quick Add Category Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PiloTextField(
                            value = newCategoryName,
                            onValueChange = { newCategoryName = it },
                            placeholder = "Nama kategori baru...",
                            modifier = Modifier.weight(1f)
                        )
                        PiloLimeButton(
                            onClick = {
                                onAddCategory(newCategoryName)
                                newCategoryName = ""
                            },
                            enabled = newCategoryName.isNotBlank(),
                            height = 52.dp
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Tambah", fontWeight = FontWeight.Bold)
                        }
                    }

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(categories, key = { it.id }) { category ->
                            val itemCount = countByCategory[category.id] ?: 0
                            val canDelete = categories.size > 1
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
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = category.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = PiloColors.Black
                                        )
                                        Text(
                                            text = if (itemCount > 0) "$itemCount menu" else "Belum ada menu",
                                            style = MaterialTheme.typography.labelSmall.tabularNums(),
                                            color = PiloColors.TextSecondary
                                        )
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Surface(
                                            onClick = { renamingCategory = category },
                                            shape = CircleShape,
                                            color = PiloColors.PureWhite,
                                            border = BorderStroke(1.dp, PiloColors.HairlineLight),
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Edit,
                                                contentDescription = "Ubah ${category.name}",
                                                tint = PiloColors.Black,
                                                modifier = Modifier.padding(8.dp)
                                            )
                                        }

                                        Surface(
                                            onClick = { if (canDelete) deletingCategory = category },
                                            enabled = canDelete,
                                            shape = CircleShape,
                                            color = if (canDelete) PiloColors.ErrorSoftBg else PiloColors.SurfaceSubtle,
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = "Hapus ${category.name}",
                                                tint = if (canDelete) PiloColors.ErrorRed else PiloColors.MidGray,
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

    renamingCategory?.let { target ->
        var editedName by remember(target) { mutableStateOf(target.name) }
        AlertDialog(
            onDismissRequest = { renamingCategory = null },
            containerColor = PiloColors.PureWhite,
            title = { PiloTwoToneTitle(primary = "Ubah", secondary = "Kategori") },
            text = {
                PiloTextField(
                    value = editedName,
                    onValueChange = { editedName = it },
                    label = "Nama Kategori",
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                PiloLimeButton(
                    onClick = {
                        onRenameCategory(target.id, editedName)
                        renamingCategory = null
                    },
                    enabled = editedName.isNotBlank(),
                    height = 44.dp
                ) {
                    Text("Simpan", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { renamingCategory = null }) {
                    Text("Batal", color = PiloColors.TextSecondary)
                }
            }
        )
    }

    deletingCategory?.let { target ->
        val itemCount = countByCategory[target.id] ?: 0
        val otherCategories = remember(categories, target) {
            categories.filter { it.id != target.id }
        }
        var selectedFallbackId by remember(target, otherCategories) {
            mutableStateOf(otherCategories.firstOrNull()?.id)
        }

        AlertDialog(
            onDismissRequest = { deletingCategory = null },
            containerColor = PiloColors.PureWhite,
            title = { Text("Hapus Kategori \"${target.name}\"?", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (itemCount == 0) {
                        Text("Kategori ini belum memiliki menu dan akan langsung dihapus.")
                    } else {
                        Text(
                            "Masih ada $itemCount menu di kategori ini. Pilih kategori tujuan untuk memindahkan menu tersebut sebelum dihapus:"
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            otherCategories.forEach { option ->
                                PiloFilterPill(
                                    text = option.name,
                                    selected = selectedFallbackId == option.id,
                                    onClick = { selectedFallbackId = option.id }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                PiloLimeButton(
                    onClick = {
                        onDeleteCategory(target.id, selectedFallbackId)
                        deletingCategory = null
                    },
                    enabled = itemCount == 0 || selectedFallbackId != null,
                    height = 44.dp
                ) {
                    Text(
                        text = if (itemCount > 0) "Pindahkan & Hapus" else "Hapus",
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingCategory = null }) {
                    Text("Batal", color = PiloColors.TextSecondary)
                }
            }
        )
    }
}
