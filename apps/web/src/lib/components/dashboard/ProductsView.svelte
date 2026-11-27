<script lang="ts">
  import type {
    CategoryItem,
    ModifierGroup,
    OutletItem,
    ProductItem,
    ProductVariant
  } from '../../types';
  import {
    calculateMarginPercent,
    deriveStockStatus,
    formatIDR,
    resolveProductOutletStock
  } from '../../data/mock';
  import Button from '../atoms/Button.svelte';
  import Badge from '../atoms/Badge.svelte';
  import Chip from '../atoms/Chip.svelte';
  import InputField from '../atoms/InputField.svelte';
  import ProductThumb from '../atoms/ProductThumb.svelte';
  import PageHeader from '../molecules/PageHeader.svelte';
  import SearchInput from '../molecules/SearchInput.svelte';
  import SegmentedControl from '../molecules/SegmentedControl.svelte';
  import DataListRow from '../molecules/DataListRow.svelte';
  import ImageUploadField from '../molecules/ImageUploadField.svelte';
  import MarginPreview from '../molecules/MarginPreview.svelte';
  import ActionDrawer from '../organisms/ActionDrawer.svelte';
  import { Plus, Pencil, Trash2, Check } from '@lucide/svelte';

  let {
    products,
    categories,
    modifierGroups,
    outlets,
    selectedOutlet = 'all',
    onSaveProduct,
    onAddCategory
  }: {
    products: ProductItem[];
    categories: CategoryItem[];
    modifierGroups: ModifierGroup[];
    outlets: OutletItem[];
    selectedOutlet?: string;
    onSaveProduct: (item: ProductItem) => void;
    onAddCategory: (name: string) => CategoryItem | null;
  } = $props();

  type StatusFilter = 'all' | 'active' | 'low' | 'out';

  const statusFilterItems: ReadonlyArray<{ key: StatusFilter; label: string }> = [
    { key: 'all', label: 'Semua' },
    { key: 'active', label: 'Aman' },
    { key: 'low', label: 'Menipis' },
    { key: 'out', label: 'Habis' }
  ];

  const unitOptions = [
    { value: 'cup', label: 'Cup' },
    { value: 'pcs', label: 'Pcs' },
    { value: 'porsi', label: 'Porsi' },
    { value: 'botol', label: 'Botol' }
  ];

  let searchQuery = $state('');
  let categoryFilter = $state('all');
  let statusFilter = $state<StatusFilter>('all');

  let drawerOpen = $state(false);
  let editingId = $state<string | null>(null);
  let formName = $state('');
  let formSku = $state('');
  let formUnit = $state('cup');
  let formCategory = $state('Kopi Susu');
  let newCategoryOpen = $state(false);
  let newCategoryName = $state('');
  let formCogs = $state(10000);
  let formPrice = $state(25000);
  let formImageUrl = $state<string | undefined>(undefined);
  let formHasVariants = $state(false);
  let formVariants = $state<ProductVariant[]>([]);
  let formOutletStocks = $state<Record<string, number>>({});
  let formModifierIds = $state<string[]>([]);

  const categoryOptions = $derived(
    categories.map((c) => ({ value: c.name, label: c.name }))
  );

  const activeOutletLabel = $derived(
    selectedOutlet === 'all'
      ? 'Semua Cabang'
      : outlets.find((o) => o.id === selectedOutlet)?.name.replace('Cabang ', '').split(',')[0] ?? 'Cabang'
  );

  const enrichedProducts = $derived(
    products.map((p) => {
      const effectiveStock = resolveProductOutletStock(p, selectedOutlet);
      return {
        ...p,
        effectiveStock,
        effectiveStatus: deriveStockStatus(effectiveStock)
      };
    })
  );

  const filteredProducts = $derived(
    enrichedProducts.filter((p) => {
      const q = searchQuery.trim().toLowerCase();
      const matchesQuery =
        !q ||
        p.name.toLowerCase().includes(q) ||
        p.category.toLowerCase().includes(q) ||
        (p.sku && p.sku.toLowerCase().includes(q));
      const matchesCat = categoryFilter === 'all' || p.category === categoryFilter;
      const matchesStatus = statusFilter === 'all' || p.effectiveStatus === statusFilter;
      return matchesQuery && matchesCat && matchesStatus;
    })
  );

  const totalFormStock = $derived(
    Object.values(formOutletStocks).reduce((sum, val) => sum + Math.max(0, Number(val) || 0), 0)
  );

  const previewMargin = $derived(calculateMarginPercent(Number(formPrice), Number(formCogs)));

  function buildInitialOutletStocks(existing?: Record<string, number>, fallbackTotal = 50): Record<string, number> {
    const map: Record<string, number> = {};
    outlets.forEach((o, index) => {
      if (existing && o.id in existing) {
        map[o.id] = existing[o.id];
      } else {
        map[o.id] = index === 0 ? fallbackTotal : 0;
      }
    });
    return map;
  }

  function openCreateDrawer() {
    editingId = null;
    formName = '';
    formSku = '';
    formUnit = 'cup';
    formCategory = categories[0]?.name ?? 'Kopi Susu';
    newCategoryOpen = false;
    newCategoryName = '';
    formCogs = 10000;
    formPrice = 25000;
    formImageUrl = undefined;
    formHasVariants = false;
    formVariants = [
      { id: `var-${Date.now().toString(36)}-1`, name: 'Regular', sku: '', cogs: 10000, price: 25000 },
      { id: `var-${Date.now().toString(36)}-2`, name: 'Large', sku: '', cogs: 13000, price: 32000 }
    ];
    formOutletStocks = buildInitialOutletStocks(undefined, 30);
    formModifierIds = [];
    drawerOpen = true;
  }

  function openEditDrawer(item: ProductItem) {
    editingId = item.id;
    formName = item.name;
    formSku = item.sku ?? '';
    formUnit = item.unit ?? 'cup';
    formCategory = item.category;
    newCategoryOpen = false;
    newCategoryName = '';
    formCogs = item.cogs;
    formPrice = item.price;
    formImageUrl = item.imageUrl;
    formHasVariants = Boolean(item.variants && item.variants.length > 0);
    formVariants = item.variants?.length
      ? item.variants.map((v) => ({ ...v }))
      : [
          {
            id: `var-${Date.now().toString(36)}-1`,
            name: 'Regular',
            sku: item.sku ? `${item.sku}-R` : '',
            cogs: item.cogs,
            price: item.price
          }
        ];
    formOutletStocks = buildInitialOutletStocks(item.outletStocks, item.stock);
    formModifierIds = [...(item.modifierGroupIds ?? [])];
    drawerOpen = true;
  }

  function handleCreateCategory() {
    const created = onAddCategory(newCategoryName);
    if (created) {
      formCategory = created.name;
      newCategoryName = '';
      newCategoryOpen = false;
    }
  }

  function addVariantRow() {
    formVariants = [
      ...formVariants,
      {
        id: `var-${Date.now().toString(36)}-${formVariants.length}`,
        name: '',
        sku: formSku ? `${formSku}-${formVariants.length + 1}` : '',
        cogs: formCogs,
        price: formPrice
      }
    ];
  }

  function removeVariantRow(index: number) {
    if (formVariants.length <= 1) return;
    formVariants = formVariants.filter((_, i) => i !== index);
  }

  function toggleModifierGroup(groupId: string) {
    if (formModifierIds.includes(groupId)) {
      formModifierIds = formModifierIds.filter((id) => id !== groupId);
    } else {
      formModifierIds = [...formModifierIds, groupId];
    }
  }

  function handleSave(e: SubmitEvent) {
    e.preventDefault();
    const cleanName = formName.trim();
    if (!cleanName) return;

    const normalizedOutletStocks: Record<string, number> = {};
    for (const o of outlets) {
      normalizedOutletStocks[o.id] = Math.max(0, Math.round(Number(formOutletStocks[o.id]) || 0));
    }
    const totalStock = Object.values(normalizedOutletStocks).reduce((sum, n) => sum + n, 0);

    let finalVariants: ProductVariant[] | undefined = undefined;
    let baseCogs = Math.max(0, Math.round(Number(formCogs) || 0));
    let basePrice = Math.max(0, Math.round(Number(formPrice) || 0));

    if (formHasVariants) {
      const cleaned = formVariants
        .map((v) => ({
          ...v,
          name: v.name.trim(),
          sku: v.sku.trim(),
          cogs: Math.max(0, Math.round(Number(v.cogs) || 0)),
          price: Math.max(0, Math.round(Number(v.price) || 0))
        }))
        .filter((v) => v.name.length > 0);

      if (cleaned.length > 0) {
        finalVariants = cleaned;
        baseCogs = cleaned[0].cogs;
        basePrice = cleaned[0].price;
      }
    }

    onSaveProduct({
      id: editingId ?? `prd-${Date.now().toString(36)}`,
      sku: formSku.trim() || undefined,
      unit: formUnit,
      name: cleanName,
      category: formCategory,
      cogs: baseCogs,
      price: basePrice,
      margin: calculateMarginPercent(basePrice, baseCogs),
      stock: totalStock,
      outletStocks: normalizedOutletStocks,
      variants: finalVariants,
      modifierGroupIds: formModifierIds,
      status: deriveStockStatus(totalStock),
      imageUrl: formImageUrl
    });
    drawerOpen = false;
  }

  function formatProductSubMeta(p: ProductItem): string {
    const parts: string[] = [];
    if (p.sku) parts.push(p.sku);
    if (p.variants && p.variants.length > 0) parts.push(`${p.variants.length} varian`);
    if (p.modifierGroupIds && p.modifierGroupIds.length > 0) {
      parts.push(`${p.modifierGroupIds.length} grup topping`);
    }
    return parts.join(' · ');
  }
</script>

<div class="products-page">
  <PageHeader
    title="Katalog Produk"
    subtitle={`Atur harga jual, varian ukuran, HPP (COGS), topping terpasang, dan stok (${activeOutletLabel}).`}
  >
    {#snippet action()}
      <Button variant="primary" onclick={openCreateDrawer}>
        <Plus size={15} strokeWidth={2.4} />
        <span>Tambah Produk</span>
      </Button>
    {/snippet}
  </PageHeader>

  <section class="bento-card" aria-label="Katalog Produk dan HPP">
    <div class="toolbar-row">
      <div class="toolbar-left">
        <div class="toolbar-search">
          <SearchInput
            bind:value={searchQuery}
            placeholder="Cari nama menu, SKU, atau kategori..."
            ariaLabel="Cari produk"
          />
        </div>

        <select
          class="bento-select cat-filter-select"
          bind:value={categoryFilter}
          aria-label="Filter kategori produk"
        >
          <option value="all">Semua Kategori</option>
          {#each categories as cat (cat.id)}
            <option value={cat.name}>{cat.name}</option>
          {/each}
        </select>
      </div>

      <SegmentedControl
        items={statusFilterItems}
        bind:value={statusFilter}
        ariaLabel="Filter status stok"
        class="filter-segment"
      />
    </div>

    <div class="bento-table-wrap">
      <table class="bento-table">
        <thead>
          <tr>
            <th>Menu</th>
            <th>Kategori</th>
            <th class="th-right">HPP Bahan Baku</th>
            <th class="th-right">Harga Jual</th>
            <th class="th-right">Margin Laba</th>
            <th>Stok ({activeOutletLabel})</th>
            <th class="th-right">Aksi</th>
          </tr>
        </thead>
        <tbody>
          {#each filteredProducts as p (p.id)}
            {@const subMeta = formatProductSubMeta(p)}
            <tr>
              <td>
                <div class="menu-name-cell">
                  <ProductThumb src={p.imageUrl} alt={p.name} size="sm" />
                  <div class="menu-title-col">
                    <strong>{p.name}</strong>
                    {#if subMeta}
                      <span class="meta-sub">{subMeta}</span>
                    {/if}
                  </div>
                </div>
              </td>
              <td><Chip text={p.category} /></td>
              <td class="td-right bento-num">{formatIDR(p.cogs)}</td>
              <td class="td-right bento-num">
                <strong>{formatIDR(p.price)}</strong>
                {#if p.variants && p.variants.length > 1}
                  <div class="meta-sub">mulai dari</div>
                {/if}
              </td>
              <td class="td-right bento-num margin-val">{p.margin}</td>
              <td>
                <Badge
                  status={p.effectiveStatus}
                  text={p.effectiveStatus === 'out'
                    ? 'Habis'
                    : p.effectiveStatus === 'low'
                      ? `Sisa ${p.effectiveStock}`
                      : `${p.effectiveStock} ${p.unit ?? 'porsi'}`}
                />
              </td>
              <td class="td-right">
                <Button variant="link" onclick={() => openEditDrawer(p)}>
                  <Pencil size={12} strokeWidth={2.1} />
                  <span>Ubah</span>
                </Button>
              </td>
            </tr>
          {:else}
            <tr>
              <td colspan="7" class="empty-cell">Tidak ada menu yang cocok dengan filter.</td>
            </tr>
          {/each}
        </tbody>
      </table>
    </div>

    <div class="bento-mobile-list">
      {#each filteredProducts as p (p.id)}
        {@const subMeta = formatProductSubMeta(p)}
        <DataListRow
          title={p.name}
          subtitle={subMeta}
          meta={`${p.category} · HPP ${formatIDR(p.cogs)} · ${p.margin}`}
        >
          {#snippet thumbnail()}
            <ProductThumb src={p.imageUrl} alt={p.name} size="md" />
          {/snippet}

          {#snippet trailing()}
            <div class="mobile-right-col">
              <strong class="bento-num mobile-price-val">{formatIDR(p.price)}</strong>
              <Badge
                status={p.effectiveStatus}
                text={p.effectiveStatus === 'out'
                  ? 'Habis'
                  : p.effectiveStatus === 'low'
                    ? `Sisa ${p.effectiveStock}`
                    : `${p.effectiveStock} ${p.unit ?? 'porsi'}`}
              />
            </div>
          {/snippet}

          {#snippet action()}
            <Button
              variant="icon"
              onclick={() => openEditDrawer(p)}
              ariaLabel={`Ubah ${p.name}`}
              title="Ubah menu & varian"
            >
              <Pencil size={14} strokeWidth={2} />
            </Button>
          {/snippet}
        </DataListRow>
      {:else}
        <div class="empty-mobile">Tidak ada menu yang cocok dengan filter.</div>
      {/each}
    </div>
  </section>
</div>

<ActionDrawer
  bind:open={drawerOpen}
  title={editingId ? 'Ubah Produk, Varian & Stok' : 'Tambah Produk Baru'}
  subtitle="Kelola harga, varian ukuran, stok per cabang, dan grup topping yang berlaku."
  onClose={() => (drawerOpen = false)}
>
  <form onsubmit={handleSave} class="drawer-form">
    <ImageUploadField
      id="prd-image"
      label="Foto Menu"
      bind:value={formImageUrl}
      alt={formName || 'Preview menu'}
    />

    <InputField
      id="prd-name"
      label="Nama Menu"
      bind:value={formName}
      required
      placeholder="Contoh: Caramel Macchiato"
    />

    <div class="form-grid-2">
      <InputField
        id="prd-sku"
        label="Kode SKU Dasar"
        bind:value={formSku}
        placeholder="Contoh: KPS-CRM"
      />

      <InputField
        id="prd-unit"
        label="Satuan Jual"
        type="select"
        options={unitOptions}
        bind:value={formUnit}
      />
    </div>

    <div class="category-block">
      <InputField
        id="prd-cat"
        label="Kategori"
        type="select"
        options={categoryOptions}
        bind:value={formCategory}
      >
        {#snippet labelRight()}
          <button
            type="button"
            class="inline-text-action"
            onclick={() => (newCategoryOpen = !newCategoryOpen)}
          >
            {newCategoryOpen ? 'Tutup' : '+ Kategori Baru'}
          </button>
        {/snippet}
      </InputField>

      {#if newCategoryOpen}
        <div class="inline-cat-row">
          <input
            type="text"
            class="bento-input inline-cat-input"
            bind:value={newCategoryName}
            placeholder="Nama kategori baru..."
            aria-label="Nama kategori baru"
          />
          <Button variant="subtle" size="sm" onclick={handleCreateCategory}>Simpan</Button>
        </div>
      {/if}
    </div>

    <div class="section-box">
      <div class="section-head">
        <div class="section-head-text">
          <span class="bento-label">Harga &amp; Varian Produk</span>
          <span class="meta-sub">Aktifkan varian jika menu punya ukuran/suhu berbeda.</span>
        </div>

        <label class="switch-check">
          <input type="checkbox" bind:checked={formHasVariants} />
          <span>Multi-Varian</span>
        </label>
      </div>

      {#if !formHasVariants}
        <div class="form-grid-2">
          <InputField
            id="prd-cogs"
            label="HPP / COGS (Rp)"
            type="number"
            min={0}
            step={500}
            tabular
            bind:value={formCogs}
            required
          />

          <InputField
            id="prd-price"
            label="Harga Jual (Rp)"
            type="number"
            min={0}
            step={500}
            tabular
            bind:value={formPrice}
            required
          />
        </div>

        <MarginPreview label="Estimasi Gross Margin:" value={previewMargin} />
      {:else}
        <div class="variant-list">
          {#each formVariants as variant, idx (variant.id)}
            <div class="variant-card">
              <div class="variant-top-row">
                <div class="variant-fields-2">
                  <InputField
                    id={`var-name-${idx}`}
                    label={`Varian #${idx + 1}`}
                    bind:value={variant.name}
                    required
                    placeholder="Regular / Large"
                  />
                  <InputField
                    id={`var-sku-${idx}`}
                    label="SKU Varian"
                    bind:value={variant.sku}
                    placeholder="KPS-ARN-L"
                  />
                </div>
                {#if formVariants.length > 1}
                  <button
                    type="button"
                    class="remove-row-btn"
                    onclick={() => removeVariantRow(idx)}
                    aria-label="Hapus varian"
                  >
                    <Trash2 size={14} strokeWidth={2} />
                  </button>
                {/if}
              </div>

              <div class="form-grid-2">
                <InputField
                  id={`var-cogs-${idx}`}
                  label="HPP (Rp)"
                  type="number"
                  min={0}
                  step={500}
                  tabular
                  bind:value={variant.cogs}
                  required
                />
                <InputField
                  id={`var-price-${idx}`}
                  label="Harga Jual (Rp)"
                  type="number"
                  min={0}
                  step={500}
                  tabular
                  bind:value={variant.price}
                  required
                />
              </div>

              <div class="variant-foot">
                <span class="meta-sub">Estimasi Margin Varian</span>
                <strong class="bento-num margin-val">
                  {calculateMarginPercent(Number(variant.price), Number(variant.cogs))}
                </strong>
              </div>
            </div>
          {/each}

          <Button variant="subtle" size="sm" onclick={addVariantRow}>
            <Plus size={13} strokeWidth={2.2} />
            <span>Tambah Varian</span>
          </Button>
        </div>
      {/if}
    </div>

    <div class="section-box">
      <div class="section-head">
        <span class="bento-label">Stok Per Cabang</span>
        <span class="meta-sub bento-num">Total: {totalFormStock} {formUnit}</span>
      </div>

      <div class="outlet-stock-list">
        {#each outlets as outlet (outlet.id)}
          {@const shortOutlet = outlet.name.replace('Cabang ', '').split(',')[0]}
          <div class="outlet-stock-row">
            <span class="outlet-stock-name">{shortOutlet}</span>
            <input
              type="number"
              min={0}
              class="bento-input bento-num outlet-stock-input"
              bind:value={formOutletStocks[outlet.id]}
              aria-label={`Stok di ${outlet.name}`}
            />
          </div>
        {/each}
      </div>
    </div>

    <div class="section-box">
      <div class="section-head">
        <div class="section-head-text">
          <span class="bento-label">Topping &amp; Modifier Terpasang</span>
          <span class="meta-sub">Pilih grup add-on/topping yang muncul saat menu ini dipesan.</span>
        </div>
      </div>

      <div class="modifier-assign-list">
        {#each modifierGroups as grp (grp.id)}
          {@const active = formModifierIds.includes(grp.id)}
          <button
            type="button"
            class="modifier-pill"
            class:active
            onclick={() => toggleModifierGroup(grp.id)}
          >
            <span class="modifier-check" aria-hidden="true">
              {#if active}
                <Check size={12} strokeWidth={2.5} />
              {/if}
            </span>
            <span>{grp.name} ({grp.options.length})</span>
          </button>
        {:else}
          <span class="meta-sub">Belum ada grup modifier. Buat di menu Topping &amp; Modifier.</span>
        {/each}
      </div>
    </div>

    <div class="drawer-actions">
      <Button variant="subtle" onclick={() => (drawerOpen = false)}>Batal</Button>
      <Button type="submit" variant="primary">
        {editingId ? 'Simpan Perubahan' : 'Tambahkan Produk'}
      </Button>
    </div>
  </form>
</ActionDrawer>

<style>
  .products-page {
    display: flex;
    flex-direction: column;
  }

  .toolbar-row {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 0.75rem;
    flex-wrap: wrap;
    margin-bottom: 1rem;
  }

  .toolbar-left {
    display: flex;
    align-items: center;
    gap: 0.55rem;
    flex: 1;
    min-width: 240px;
    flex-wrap: wrap;
  }

  .toolbar-search {
    flex: 1;
    min-width: 200px;
    max-width: 300px;
  }

  .cat-filter-select {
    width: auto;
    min-width: 155px;
    height: 38px;
    font-size: var(--text-sm);
    font-weight: 600;
  }

  .margin-val {
    color: var(--status-ok-fg);
    font-weight: 700;
  }

  .menu-name-cell {
    display: flex;
    align-items: center;
    gap: 0.65rem;
    min-width: 0;
  }

  .menu-title-col {
    display: flex;
    flex-direction: column;
    gap: 0.12rem;
    min-width: 0;
  }

  .empty-cell,
  .empty-mobile {
    text-align: center;
    padding: 2rem 1rem;
    color: var(--ink-muted);
    font-size: var(--text-body);
  }

  .mobile-right-col {
    display: flex;
    flex-direction: column;
    align-items: flex-end;
    gap: 0.25rem;
  }

  .mobile-price-val {
    font-size: var(--text-body);
    font-weight: 700;
    color: var(--ink);
  }

  .category-block {
    display: flex;
    flex-direction: column;
    gap: 0.5rem;
  }

  .inline-text-action {
    background: none;
    border: none;
    padding: 0;
    color: var(--brand-forest);
    font-size: var(--text-xs);
    font-weight: 600;
    cursor: pointer;
  }

  .inline-cat-row {
    display: flex;
    align-items: center;
    gap: 0.5rem;
  }

  .inline-cat-input {
    height: 36px;
    font-size: var(--text-sm);
  }

  .section-box {
    display: flex;
    flex-direction: column;
    gap: 0.7rem;
    padding: 0.875rem;
    border-radius: var(--radius-md);
    background-color: var(--surface-subtle);
    border: 1px solid var(--ring);
  }

  .section-head {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 0.5rem;
  }

  .section-head-text {
    display: flex;
    flex-direction: column;
    gap: 0.12rem;
  }

  .switch-check {
    display: inline-flex;
    align-items: center;
    gap: 0.4rem;
    font-size: var(--text-xs);
    font-weight: 600;
    color: var(--ink);
    cursor: pointer;
    flex-shrink: 0;
  }

  .switch-check input {
    accent-color: var(--brand-forest);
    width: 15px;
    height: 15px;
    cursor: pointer;
  }

  .variant-list {
    display: flex;
    flex-direction: column;
    gap: 0.65rem;
  }

  .variant-card {
    background-color: var(--surface);
    border: 1px solid var(--ring);
    border-radius: var(--radius-md);
    padding: 0.75rem;
    display: flex;
    flex-direction: column;
    gap: 0.65rem;
  }

  .variant-top-row {
    display: flex;
    align-items: flex-end;
    gap: 0.5rem;
  }

  .variant-fields-2 {
    flex: 1;
    min-width: 0;
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 0.65rem;
  }

  .remove-row-btn {
    width: 38px;
    height: 44px;
    border-radius: var(--radius-md);
    border: 1px solid var(--ring);
    background-color: var(--surface-subtle);
    color: var(--status-danger-fg);
    display: inline-flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    flex-shrink: 0;
  }

  .remove-row-btn:hover {
    background-color: var(--status-danger-bg);
  }

  .variant-foot {
    display: flex;
    justify-content: space-between;
    align-items: center;
    font-size: var(--text-xs);
  }

  .outlet-stock-list {
    display: flex;
    flex-direction: column;
    gap: 0.45rem;
  }

  .outlet-stock-row {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 0.75rem;
    background-color: var(--surface);
    border: 1px solid var(--ring);
    border-radius: var(--radius-sm);
    padding: 0.45rem 0.65rem;
  }

  .outlet-stock-name {
    font-size: var(--text-sm);
    font-weight: 600;
    color: var(--ink);
  }

  .outlet-stock-input {
    width: 96px;
    height: 34px;
    padding: 0 0.6rem;
    font-size: var(--text-sm);
    text-align: right;
  }

  .modifier-assign-list {
    display: flex;
    flex-wrap: wrap;
    gap: 0.45rem;
  }

  .modifier-pill {
    display: inline-flex;
    align-items: center;
    gap: 0.4rem;
    padding: 0.38rem 0.68rem;
    border-radius: var(--radius-pill);
    border: 1px solid var(--ring-strong);
    background-color: var(--surface);
    color: var(--ink-secondary);
    font-size: var(--text-xs);
    font-weight: 600;
    cursor: pointer;
    transition: background-color var(--motion-fast), border-color var(--motion-fast), color var(--motion-fast);
  }

  .modifier-pill.active {
    background-color: var(--brand-tint);
    border-color: var(--brand-forest);
    color: var(--brand-forest);
  }

  .modifier-check {
    width: 15px;
    height: 15px;
    border-radius: var(--radius-pill);
    border: 1px solid var(--ring-strong);
    background-color: var(--surface);
    display: inline-flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
  }

  .modifier-pill.active .modifier-check {
    background-color: var(--brand-forest);
    border-color: var(--brand-forest);
    color: var(--ink-on-dark);
  }

  @media (max-width: 639px) {
    .toolbar-search,
    .cat-filter-select {
      max-width: 100%;
      min-width: 100%;
    }

    :global(.filter-segment) {
      width: 100%;
    }

    :global(.filter-segment .segment-btn) {
      padding: 0 0.35rem;
    }

    .variant-fields-2 {
      grid-template-columns: 1fr;
    }
  }
</style>
