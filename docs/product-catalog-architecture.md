# Product Catalog, Variants & Modifiers Architecture

Dokumen ini mendefinisikan struktur katalog produk, varian, topping/modifier, stok multi-outlet, dan paket/bundle untuk **SaaS POS Monorepo**. Desain ini mengacu pada standar industri POS F&B & Retail (Moka POS, Majoo, Qasir, Olsera, Toast, Square, Loyverse) serta menjaga aturan isolasi multi-tenant dan presisi finansial di [`AGENTS.md`](../AGENTS.md).

---

## 1. Prinsip Utama: Pemisahan 4 Entitas Katalog

Agar katalog mudah dikelola di Backoffice (`apps/web`) dan cepat digunakan di kasir (`apps/mobile`), item tidak disatukan dalam satu tabel flat, melainkan dipisah sesuai peran bisnisnya:

| Entitas | Peran Bisnis | Contoh Nyata | Masuk Menu Utama Kasir? |
|---|---|---|---|
| **Product** | Item utama yang dijual dan muncul di grid menu kasir | *Signature Aren Latte*, *Butter Croissant* | **Ya** |
| **Product Variant** | Versi wajib-pilih (*mutually exclusive*) dari satu produk | *Regular (Ice)*, *Large (Ice)*, *Hot* | Tidak (dipilih setelah klik produk) |
| **Modifier Group & Option** | Tambahan opsional (*add-on*), topping berbayar, atau instruksi | *Boba (+Rp 5.000)*, *Oat Milk (+Rp 8.000)*, *Less Sugar (+Rp 0)* | **Tidak** (grup modifier di-assign ke banyak produk) |
| **Package / Bundle** | Gabungan beberapa produk dengan harga paket khusus | *Paket Sarapan Hemat (Aren Latte + Croissant)* | **Ya** (tab/kategori Paket) |

> **Aturan Topping / Add-on:** Topping **tidak** dimasukkan sebagai Product di katalog utama agar daftar menu kasir tidak penuh sesak dan laporan penjualan item utama tetap bersih. Laporan performa topping dilacak terpisah melalui *Sales by Modifier*.

---

## 2. Model Data Konseptual (Multi-Tenant)

Semua entitas katalog utama di bawah wajib menyertakan `tenant_id UUID NOT NULL` (dan `outlet_id UUID NOT NULL` untuk data operasional per cabang).

### 2.1 Master Kategori (`categories`)
- `id`, `tenant_id`, `name`, `sort_order`, `is_active`
- Menggantikan daftar kategori statis agar setiap tenant dapat mengatur kategori sendiri (*Kopi Susu*, *Non-Coffee*, *Pastry*, dll.).

### 2.2 Produk & Varian (`products` & `product_variants`)
- **`products`**: identitas menu (`id`, `tenant_id`, `category_id`, `name`, `image_url`, `unit`, `track_stock`, `is_active`).
- **`product_variants`**: unit jual aktual (`id`, `tenant_id`, `product_id`, `name`, `sku`, `barcode`, `cogs`, `price`, `is_default`).
  - Produk tanpa variasi tetap memiliki minimal **1 default variant** secara internal agar struktur harga, HPP, SKU, dan stok seragam.
  - Semua nilai uang (`cogs`, `price`) menggunakan integer minor unit (`int64` Rupiah).

### 2.3 Stok Multi-Outlet (`outlet_inventories`)
- `id`, `tenant_id`, `outlet_id`, `variant_id`, `stock`, `low_stock_threshold`
- Memisahkan definisi katalog (level **Tenant**) dari jumlah stok fisik (level **Outlet**), sehingga satu produk master dapat memiliki stok berbeda di Cabang Kemang, Senopati, dan Bandung.

### 2.4 Topping & Modifier (`modifier_groups`, `modifier_options`, `product_modifier_groups`)
- **`modifier_groups`**: aturan pemilihan grup (`id`, `tenant_id`, `name`, `is_required`, `min_select`, `max_select`).
  - Contoh Wajib: *Level Gula* (`is_required: true, min_select: 1, max_select: 1`).
  - Contoh Opsional: *Topping Minuman* (`is_required: false, min_select: 0, max_select: 3`).
- **`modifier_options`**: opsi di dalam grup (`id`, `tenant_id`, `group_id`, `name`, `price_delta`, `cogs`, `track_stock`, `stock`, `linked_variant_id`).
  - `price_delta` dan `cogs` memakai `int64` Rupiah.
  - `linked_variant_id` (opsional): dipakai jika suatu topping juga dijual sebagai menu mandiri (pola *Toast "Modifiers from Items"*), sehingga pembelian topping ikut mengurangi stok item terkait.
- **`product_modifier_groups`**: relasi *many-to-many* agar satu grup modifier (mis. *Topping Minuman*) bisa dipasang ke banyak produk sekaligus.

### 2.5 Paket / Bundle (`packages` & `package_items`)
- **`packages`**: `id`, `tenant_id`, `name`, `bundle_price`, `is_active`.
- **`package_items`**: `package_id`, `variant_id`, `quantity`.
- Total HPP (`cogs`) dan harga normal dihitung dari komponen varian di dalamnya, sedangkan stok dipotong per komponen saat paket terjual.

---

## 3. Aturan Snapshot Transaksi & HPP

1. **Freeze Snapshot Saat Penjualan:**
   - Saat order dibuat, `order_items` wajib membekukan `unit_price` dan `cogs` dari `product_variant`.
   - Setiap topping/modifier yang dipilih wajib dibekukan ke `order_item_modifiers` (`option_name`, `price_delta`, `cogs`).
2. **Perhitungan Laba Kotor Item:**
   - `Total Harga Item = (variant.price + SUM(modifier.price_delta)) * qty`
   - `Total HPP Item = (variant.cogs + SUM(modifier.cogs)) * qty`
   - Perubahan harga modal bahan atau harga topping di masa depan tidak boleh mengubah histori profit transaksi lama.
