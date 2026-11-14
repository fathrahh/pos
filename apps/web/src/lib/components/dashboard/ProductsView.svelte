<script lang="ts">
  import type { ProductItem } from '../../types';
  import { calculateMarginPercent, deriveStockStatus, formatIDR } from '../../data/mock';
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
  import { Plus, Pencil } from '@lucide/svelte';

  let {
    products,
    onSaveProduct
  }: {
    products: ProductItem[];
    onSaveProduct: (item: ProductItem) => void;
  } = $props();

  type StatusFilter = 'all' | 'active' | 'low' | 'out';

  const statusFilterItems: ReadonlyArray<{ key: StatusFilter; label: string }> = [
    { key: 'all', label: 'Semua' },
    { key: 'active', label: 'Aman' },
    { key: 'low', label: 'Menipis' },
    { key: 'out', label: 'Habis' }
  ];

  const categoryOptions = [
    { value: 'Kopi Susu', label: 'Kopi Susu' },
    { value: 'Kopi Hitam', label: 'Kopi Hitam' },
    { value: 'Non-Coffee', label: 'Non-Coffee' },
    { value: 'Pastry', label: 'Pastry' }
  ];

  let searchQuery = $state('');
  let statusFilter = $state<StatusFilter>('all');

  let drawerOpen = $state(false);
  let editingId = $state<string | null>(null);
  let formName = $state('');
  let formCategory = $state('Kopi Susu');
  let formCogs = $state(10000);
  let formPrice = $state(25000);
  let formStock = $state(50);
  let formImageUrl = $state<string | undefined>(undefined);

  const filteredProducts = $derived(
    products.filter((p) => {
      const q = searchQuery.trim().toLowerCase();
      const matchesQuery =
        !q || p.name.toLowerCase().includes(q) || p.category.toLowerCase().includes(q);
      const matchesStatus = statusFilter === 'all' || p.status === statusFilter;
      return matchesQuery && matchesStatus;
    })
  );

  const previewMargin = $derived(calculateMarginPercent(Number(formPrice), Number(formCogs)));

  function openCreateDrawer() {
    editingId = null;
    formName = '';
    formCategory = 'Kopi Susu';
    formCogs = 10000;
    formPrice = 25000;
    formStock = 50;
    formImageUrl = undefined;
    drawerOpen = true;
  }

  function openEditDrawer(item: ProductItem) {
    editingId = item.id;
    formName = item.name;
    formCategory = item.category;
    formCogs = item.cogs;
    formPrice = item.price;
    formStock = item.stock;
    formImageUrl = item.imageUrl;
    drawerOpen = true;
  }

  function handleSave(e: SubmitEvent) {
    e.preventDefault();
    const cleanName = formName.trim();
    if (!cleanName) return;
    const cogs = Math.max(0, Math.round(Number(formCogs) || 0));
    const price = Math.max(0, Math.round(Number(formPrice) || 0));
    const stock = Math.max(0, Math.round(Number(formStock) || 0));

    onSaveProduct({
      id: editingId ?? `prd-${Date.now().toString(36)}`,
      name: cleanName,
      category: formCategory,
      cogs,
      price,
      margin: calculateMarginPercent(price, cogs),
      stock,
      status: deriveStockStatus(stock),
      imageUrl: formImageUrl
    });
    drawerOpen = false;
  }
</script>

<div class="products-page">
  <PageHeader
    title="Katalog Produk"
    subtitle="Atur harga jual retail, HPP bahan baku (COGS), dan stok per menu."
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
      <div class="toolbar-search">
        <SearchInput
          bind:value={searchQuery}
          placeholder="Cari nama menu atau kategori..."
          ariaLabel="Cari produk"
        />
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
            <th>Status Stok</th>
            <th class="th-right">Aksi</th>
          </tr>
        </thead>
        <tbody>
          {#each filteredProducts as p (p.id)}
            <tr>
              <td>
                <div class="menu-name-cell">
                  <ProductThumb src={p.imageUrl} alt={p.name} size="sm" />
                  <strong>{p.name}</strong>
                </div>
              </td>
              <td><Chip text={p.category} /></td>
              <td class="td-right bento-num">{formatIDR(p.cogs)}</td>
              <td class="td-right bento-num"><strong>{formatIDR(p.price)}</strong></td>
              <td class="td-right bento-num margin-val">{p.margin}</td>
              <td>
                <Badge
                  status={p.status}
                  text={p.status === 'out' ? 'Habis' : p.status === 'low' ? `Sisa ${p.stock}` : `${p.stock} porsi`}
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
        <DataListRow title={p.name} meta={`${p.category} · HPP ${formatIDR(p.cogs)} · ${p.margin}`}>
          {#snippet thumbnail()}
            <ProductThumb src={p.imageUrl} alt={p.name} size="md" />
          {/snippet}

          {#snippet trailing()}
            <div class="mobile-right-col">
              <strong class="bento-num mobile-price-val">{formatIDR(p.price)}</strong>
              <Badge
                status={p.status}
                text={p.status === 'out' ? 'Habis' : p.status === 'low' ? `Sisa ${p.stock}` : `${p.stock} porsi`}
              />
            </div>
          {/snippet}

          {#snippet action()}
            <Button
              variant="icon"
              onclick={() => openEditDrawer(p)}
              ariaLabel={`Ubah ${p.name}`}
              title="Ubah harga & stok"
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
  title={editingId ? 'Ubah Harga & Stok Menu' : 'Tambah Produk Baru'}
  subtitle="Margin laba kotor otomatis dihitung dari selisih harga jual dan HPP."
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
        id="prd-cat"
        label="Kategori"
        type="select"
        options={categoryOptions}
        bind:value={formCategory}
      />

      <InputField
        id="prd-stock"
        label="Stok Tersedia"
        type="number"
        min={0}
        tabular
        bind:value={formStock}
        required
      />
    </div>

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

  .toolbar-search {
    flex: 1;
    min-width: 220px;
    max-width: 340px;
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

  @media (max-width: 639px) {
    .toolbar-search {
      max-width: 100%;
      min-width: 100%;
    }

    :global(.filter-segment) {
      width: 100%;
    }

    :global(.filter-segment .segment-btn) {
      padding: 0 0.35rem;
    }
  }
</style>
