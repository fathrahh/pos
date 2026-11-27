package com.possaas.android.data.local

import androidx.room.withTransaction
import com.possaas.android.data.local.entities.CategoryEntity
import com.possaas.android.data.local.entities.ModifierGroupEntity
import com.possaas.android.data.local.entities.ModifierOptionEntity
import com.possaas.android.data.local.entities.ProductEntity
import com.possaas.android.data.local.entities.ProductModifierGroupCrossRef
import com.possaas.android.data.local.entities.ProductVariantEntity
import com.possaas.android.data.local.entities.StoreSettingsEntity

object SeedDataInitializer {

    suspend fun ensureSeeded(database: PosDatabase) {
        val catalogDao = database.catalogDao()
        val settingsDao = database.storeSettingsDao()

        if (settingsDao.getSettings() == null) {
            settingsDao.upsertSettings(defaultSettings())
        }

        if (catalogDao.countCategories() == 0) {
            seedCatalog(database)
        }
    }

    suspend fun resetSampleCatalog(database: PosDatabase) {
        database.withTransaction {
            val catalogDao = database.catalogDao()
            catalogDao.clearProductModifierCrossRefs()
            catalogDao.clearModifierOptions()
            catalogDao.clearModifierGroups()
            catalogDao.clearVariants()
            catalogDao.clearProducts()
            catalogDao.clearCategories()
            insertSampleCatalog(catalogDao)
        }
    }

    private suspend fun seedCatalog(database: PosDatabase) {
        database.withTransaction {
            insertSampleCatalog(database.catalogDao())
        }
    }

    private suspend fun insertSampleCatalog(catalogDao: com.possaas.android.data.local.dao.CatalogDao) {
        val categories = listOf(
            CategoryEntity(id = "cat-food", name = "Makanan Utama", sortOrder = 1),
            CategoryEntity(id = "cat-snack", name = "Snack & Pastry", sortOrder = 2),
            CategoryEntity(id = "cat-kopi-susu", name = "Kopi Susu", sortOrder = 3),
            CategoryEntity(id = "cat-kopi-hitam", name = "Kopi Hitam", sortOrder = 4),
            CategoryEntity(id = "cat-non-coffee", name = "Non-Coffee", sortOrder = 5)
        )

        val modifierGroups = listOf(
            ModifierGroupEntity(
                id = "mod-spice",
                name = "Level Pedas",
                isRequired = true,
                minSelect = 1,
                maxSelect = 1
            ),
            ModifierGroupEntity(
                id = "mod-food-addon",
                name = "Tambahan Lauk",
                isRequired = false,
                minSelect = 0,
                maxSelect = 0
            ),
            ModifierGroupEntity(
                id = "mod-sugar",
                name = "Level Gula",
                isRequired = true,
                minSelect = 1,
                maxSelect = 1
            ),
            ModifierGroupEntity(
                id = "mod-ice",
                name = "Level Es",
                isRequired = true,
                minSelect = 1,
                maxSelect = 1
            ),
            ModifierGroupEntity(
                id = "mod-drink-topping",
                name = "Topping Minuman",
                isRequired = false,
                minSelect = 0,
                maxSelect = 0
            )
        )

        val modifierOptions = listOf(
            // Level Pedas
            ModifierOptionEntity("opt-spice-0", "mod-spice", "Tidak Pedas", 0L, 0L),
            ModifierOptionEntity("opt-spice-1", "mod-spice", "Sedang", 0L, 0L),
            ModifierOptionEntity("opt-spice-2", "mod-spice", "Pedas", 0L, 0L),
            ModifierOptionEntity("opt-spice-3", "mod-spice", "Ekstra Pedas", 2000L, 500L),
            // Tambahan Lauk
            ModifierOptionEntity("opt-food-egg", "mod-food-addon", "Telur Mata Sapi", 5000L, 2200L),
            ModifierOptionEntity("opt-food-chicken", "mod-food-addon", "Ekstra Ayam Suwir", 8000L, 4000L),
            ModifierOptionEntity("opt-food-cracker", "mod-food-addon", "Kerupuk Udang", 3000L, 1000L),
            ModifierOptionEntity("opt-food-cheese", "mod-food-addon", "Keju Parut", 5000L, 2000L),
            // Level Gula
            ModifierOptionEntity("opt-sugar-normal", "mod-sugar", "Normal Sugar", 0L, 0L),
            ModifierOptionEntity("opt-sugar-less", "mod-sugar", "Less Sugar", 0L, 0L),
            ModifierOptionEntity("opt-sugar-no", "mod-sugar", "No Sugar", 0L, 0L),
            // Level Es
            ModifierOptionEntity("opt-ice-normal", "mod-ice", "Normal Ice", 0L, 0L),
            ModifierOptionEntity("opt-ice-less", "mod-ice", "Less Ice", 0L, 0L),
            ModifierOptionEntity("opt-ice-no", "mod-ice", "No Ice", 0L, 0L),
            // Topping Minuman
            ModifierOptionEntity("opt-drink-boba", "mod-drink-topping", "Boba Brown Sugar", 5000L, 1500L),
            ModifierOptionEntity("opt-drink-shot", "mod-drink-topping", "Extra Espresso Shot", 6000L, 2200L),
            ModifierOptionEntity("opt-drink-jelly", "mod-drink-topping", "Grass Jelly", 4000L, 1200L),
            ModifierOptionEntity("opt-drink-oat", "mod-drink-topping", "Upgrade Oat Milk", 8000L, 4500L)
        )

        val products = listOf(
            ProductEntity(
                id = "prd-nasgor",
                categoryId = "cat-food",
                sku = "MKN-NSG",
                name = "Nasi Goreng Kampung",
                description = "Nasi goreng bumbu terasi rumahan dengan acar dan emping",
                unit = "porsi",
                trackStock = true,
                isActive = true,
                sortOrder = 1
            ),
            ProductEntity(
                id = "prd-ayambakar",
                categoryId = "cat-food",
                sku = "MKN-AYB",
                name = "Ayam Bakar Madu + Nasi",
                description = "Ayam bakar bumbu madu lengkap dengan lalapan dan sambal",
                unit = "porsi",
                trackStock = true,
                isActive = true,
                sortOrder = 2
            ),
            ProductEntity(
                id = "prd-mietek",
                categoryId = "cat-food",
                sku = "MKN-MTT",
                name = "Mie Tek-Tek Spesial",
                description = "Mie kuning dimasak tradisional dengan sayuran dan bakso",
                unit = "porsi",
                trackStock = true,
                isActive = true,
                sortOrder = 3
            ),
            ProductEntity(
                id = "prd-sate",
                categoryId = "cat-food",
                sku = "MKN-SAT",
                name = "Sate Ayam Madura (10 Tusuk)",
                description = "Sate ayam bumbu kacang kental + lontong",
                unit = "porsi",
                trackStock = true,
                isActive = true,
                sortOrder = 4
            ),
            ProductEntity(
                id = "prd-soto",
                categoryId = "cat-food",
                sku = "MKN-SOT",
                name = "Soto Betawi Daging",
                description = "Kuah santan susu gurih dengan potongan daging sapi empuk",
                unit = "porsi",
                trackStock = true,
                isActive = true,
                sortOrder = 5
            ),
            ProductEntity(
                id = "prd-croissant",
                categoryId = "cat-snack",
                sku = "PST-CRS",
                name = "Butter Croissant Artisanal",
                description = "Croissant mentega renyah dipanggang segar setiap pagi",
                unit = "pcs",
                trackStock = true,
                isActive = true,
                sortOrder = 6
            ),
            ProductEntity(
                id = "prd-fries",
                categoryId = "cat-snack",
                sku = "SNK-FRY",
                name = "Kentang Goreng Truffle",
                description = "Shoestring fries renyah dengan minyak truffle dan parmesan",
                unit = "porsi",
                trackStock = true,
                isActive = true,
                sortOrder = 7
            ),
            ProductEntity(
                id = "prd-pisang",
                categoryId = "cat-snack",
                sku = "SNK-PSG",
                name = "Pisang Goreng Keju Coklat",
                description = "Pisang kepok goreng krispi dengan topping susu keju coklat",
                unit = "porsi",
                trackStock = true,
                isActive = true,
                sortOrder = 8
            ),
            ProductEntity(
                id = "prd-aren",
                categoryId = "cat-kopi-susu",
                sku = "KPS-ARN",
                name = "Signature Aren Latte",
                description = "Espresso house blend dengan susu segar dan gula aren organik",
                unit = "cup",
                trackStock = true,
                isActive = true,
                sortOrder = 9
            ),
            ProductEntity(
                id = "prd-caramel",
                categoryId = "cat-kopi-susu",
                sku = "KPS-CRM",
                name = "Caramel Macchiato",
                description = "Espresso dengan saus karamel lembut dan foam susu",
                unit = "cup",
                trackStock = true,
                isActive = true,
                sortOrder = 10
            ),
            ProductEntity(
                id = "prd-coldbrew",
                categoryId = "cat-kopi-hitam",
                sku = "KPH-CBO",
                name = "Cold Brew Oat Milk",
                description = "Seduhan dingin 14 jam dipadukan dengan oat milk creamy",
                unit = "cup",
                trackStock = true,
                isActive = true,
                sortOrder = 11
            ),
            ProductEntity(
                id = "prd-americano",
                categoryId = "cat-kopi-hitam",
                sku = "KPH-AMR",
                name = "Iced Americano",
                description = "Double shot arabica dengan air mineral dingin",
                unit = "cup",
                trackStock = true,
                isActive = true,
                sortOrder = 12
            ),
            ProductEntity(
                id = "prd-matcha",
                categoryId = "cat-non-coffee",
                sku = "NCF-MTC",
                name = "Matcha Kyoto Fusion",
                description = "Uji matcha Jepang autentik dengan susu segar",
                unit = "cup",
                trackStock = true,
                isActive = true,
                sortOrder = 13
            ),
            ProductEntity(
                id = "prd-esteh",
                categoryId = "cat-non-coffee",
                sku = "NCF-TEH",
                name = "Es Teh Manis Jumbo",
                description = "Teh melati seduh segar ukuran gelas jumbo",
                unit = "gelas",
                trackStock = false,
                isActive = true,
                sortOrder = 14
            ),
            ProductEntity(
                id = "prd-mineral",
                categoryId = "cat-non-coffee",
                sku = "NCF-AIR",
                name = "Air Mineral 600ml",
                description = "Air mineral botol dingin/biasa",
                unit = "botol",
                trackStock = true,
                isActive = true,
                sortOrder = 15
            )
        )

        val variants = listOf(
            ProductVariantEntity("var-nasgor-reg", "prd-nasgor", "Porsi Regular", "MKN-NSG-R", 28_000L, 11_500L, 45, true),
            ProductVariantEntity("var-nasgor-jmb", "prd-nasgor", "Porsi Jumbo", "MKN-NSG-J", 36_000L, 14_500L, 25, false),
            ProductVariantEntity("var-ayambakar-std", "prd-ayambakar", "Standard", "MKN-AYB-S", 38_000L, 16_000L, 30, true),
            ProductVariantEntity("var-mietek-grg", "prd-mietek", "Goreng", "MKN-MTT-G", 26_000L, 10_000L, 35, true),
            ProductVariantEntity("var-mietek-kuh", "prd-mietek", "Kuah", "MKN-MTT-K", 26_000L, 10_000L, 35, false),
            ProductVariantEntity("var-sate-std", "prd-sate", "Standard", "MKN-SAT-S", 35_000L, 15_500L, 24, true),
            ProductVariantEntity("var-soto-no", "prd-soto", "Tanpa Nasi", "MKN-SOT-0", 34_000L, 15_000L, 20, false),
            ProductVariantEntity("var-soto-nasi", "prd-soto", "Dengan Nasi", "MKN-SOT-1", 40_000L, 17_000L, 20, true),
            ProductVariantEntity("var-croissant-std", "prd-croissant", "Standard", "PST-CRS-S", 22_000L, 9_500L, 19, true),
            ProductVariantEntity("var-fries-std", "prd-fries", "Standard", "SNK-FRY-S", 25_000L, 9_000L, 30, true),
            ProductVariantEntity("var-pisang-std", "prd-pisang", "Standard", "SNK-PSG-S", 20_000L, 7_500L, 28, true),
            ProductVariantEntity("var-aren-r", "prd-aren", "Regular (Ice)", "KPS-ARN-R", 24_000L, 8_500L, 60, true),
            ProductVariantEntity("var-aren-l", "prd-aren", "Large (Ice)", "KPS-ARN-L", 30_000L, 11_200L, 40, false),
            ProductVariantEntity("var-aren-h", "prd-aren", "Hot", "KPS-ARN-H", 24_000L, 8_000L, 45, false),
            ProductVariantEntity("var-caramel-r", "prd-caramel", "Regular (Ice)", "KPS-CRM-R", 28_000L, 10_000L, 38, true),
            ProductVariantEntity("var-caramel-h", "prd-caramel", "Hot", "KPS-CRM-H", 28_000L, 9_500L, 30, false),
            ProductVariantEntity("var-coldbrew-r", "prd-coldbrew", "Regular 250ml", "KPH-CBO-R", 32_000L, 11_000L, 32, true),
            ProductVariantEntity("var-coldbrew-l", "prd-coldbrew", "Botol 500ml", "KPH-CBO-L", 58_000L, 20_500L, 16, false),
            ProductVariantEntity("var-americano-r", "prd-americano", "Regular", "KPH-AMR-R", 20_000L, 5_500L, 70, true),
            ProductVariantEntity("var-matcha-r", "prd-matcha", "Regular", "NCF-MTC-R", 28_000L, 12_000L, 36, true),
            ProductVariantEntity("var-matcha-l", "prd-matcha", "Large", "NCF-MTC-L", 35_000L, 15_500L, 24, false),
            ProductVariantEntity("var-esteh-std", "prd-esteh", "Standard", "NCF-TEH-S", 10_000L, 2_000L, 999, true),
            ProductVariantEntity("var-mineral-std", "prd-mineral", "Standard", "NCF-AIR-S", 6_000L, 2_500L, 80, true)
        )

        val crossRefs = listOf(
            ProductModifierGroupCrossRef("prd-nasgor", "mod-spice"),
            ProductModifierGroupCrossRef("prd-nasgor", "mod-food-addon"),
            ProductModifierGroupCrossRef("prd-ayambakar", "mod-spice"),
            ProductModifierGroupCrossRef("prd-ayambakar", "mod-food-addon"),
            ProductModifierGroupCrossRef("prd-mietek", "mod-spice"),
            ProductModifierGroupCrossRef("prd-mietek", "mod-food-addon"),
            ProductModifierGroupCrossRef("prd-soto", "mod-spice"),
            ProductModifierGroupCrossRef("prd-aren", "mod-sugar"),
            ProductModifierGroupCrossRef("prd-aren", "mod-ice"),
            ProductModifierGroupCrossRef("prd-aren", "mod-drink-topping"),
            ProductModifierGroupCrossRef("prd-caramel", "mod-sugar"),
            ProductModifierGroupCrossRef("prd-caramel", "mod-ice"),
            ProductModifierGroupCrossRef("prd-caramel", "mod-drink-topping"),
            ProductModifierGroupCrossRef("prd-coldbrew", "mod-sugar"),
            ProductModifierGroupCrossRef("prd-coldbrew", "mod-drink-topping"),
            ProductModifierGroupCrossRef("prd-americano", "mod-sugar"),
            ProductModifierGroupCrossRef("prd-americano", "mod-ice"),
            ProductModifierGroupCrossRef("prd-matcha", "mod-sugar"),
            ProductModifierGroupCrossRef("prd-matcha", "mod-ice"),
            ProductModifierGroupCrossRef("prd-matcha", "mod-drink-topping")
        )

        catalogDao.upsertCategories(categories)
        catalogDao.upsertModifierGroups(modifierGroups)
        catalogDao.upsertModifierOptions(modifierOptions)
        catalogDao.upsertProducts(products)
        catalogDao.upsertVariants(variants)
        catalogDao.upsertProductModifierCrossRefs(crossRefs)
    }

    private fun defaultSettings() = StoreSettingsEntity(
        id = 1,
        storeName = "Restoran Nusantara",
        storeAddress = "Jl. Kemang Raya No. 14, Jakarta Selatan",
        storePhone = "0812-3456-7890",
        cashierName = "Kasir Utama",
        taxRatePercent = 0,
        receiptFooter = "Terima kasih atas kunjungan Anda!\nSimpan struk ini sebagai bukti pembayaran."
    )
}
