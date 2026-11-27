<script lang="ts">
  import type { PackageComponentItem, PackageItem, ProductItem } from '../../types';
  import { calculateMarginPercent, formatIDR } from '../../data/mock';
  import Button from '../atoms/Button.svelte';
  import Chip from '../atoms/Chip.svelte';
  import InputField from '../atoms/InputField.svelte';
  import PageHeader from '../molecules/PageHeader.svelte';
  import DataListRow from '../molecules/DataListRow.svelte';
  import MarginPreview from '../molecules/MarginPreview.svelte';
  import ActionDrawer from '../organisms/ActionDrawer.svelte';
  import { Plus, Pencil, Trash2 } from '@lucide/svelte';

  let {
    packages,
    products = [],
    onSavePackage
  }: {
    packages: PackageItem[];
    products?: ProductItem[];
    onSavePackage: (pkg: PackageItem) => void;
  } = $props();

  let drawerOpen = $state(false);
  let editingId = $state<string | null>(null);
  let formName = $state('');
  let formComponents = $state<PackageComponentItem[]>([]);
  let formBundlePrice = $state(38000);

  const computedCogs = $derived(
    formComponents.reduce((sum, comp) => {
      const prod = products.find((p) => p.id === comp.productId);
      return sum + (prod ? prod.cogs * Math.max(1, Number(comp.qty) || 1) : 0);
    }, 0)
  );

  const computedNormalPrice = $derived(
    formComponents.reduce((sum, comp) => {
      const prod = products.find((p) => p.id === comp.productId);
      return sum + (prod ? prod.price * Math.max(1, Number(comp.qty) || 1) : 0);
    }, 0)
  );

  const computedItemsText = $derived(
    formComponents
      .map((comp) => {
        const prod = products.find((p) => p.id === comp.productId);
        if (!prod) return '';
        return `${Math.max(1, Number(comp.qty) || 1)}x ${prod.name}`;
      })
      .filter(Boolean)
      .join(' + ')
  );

  function openCreate() {
    editingId = null;
    formName = '';
    formComponents = products[0] ? [{ productId: products[0].id, qty: 1 }] : [];
    formBundlePrice = products[0] ? Math.max(0, products[0].price - 3000) : 38000;
    drawerOpen = true;
  }

  function openEdit(pkg: PackageItem) {
    editingId = pkg.id;
    formName = pkg.name;
    if (pkg.components && pkg.components.length > 0) {
      formComponents = pkg.components.map((c) => ({ ...c }));
    } else if (products[0]) {
      formComponents = [{ productId: products[0].id, qty: 1 }];
    } else {
      formComponents = [];
    }
    formBundlePrice = pkg.bundlePrice;
    drawerOpen = true;
  }

  function addComponentRow() {
    if (products.length === 0) return;
    const unused = products.find((p) => !formComponents.some((c) => c.productId === p.id)) ?? products[0];
    formComponents = [...formComponents, { productId: unused.id, qty: 1 }];
  }

  function removeComponentRow(index: number) {
    if (formComponents.length <= 1) return;
    formComponents = formComponents.filter((_, i) => i !== index);
  }

  function handleSave(e: SubmitEvent) {
    e.preventDefault();
    const name = formName.trim();
    if (!name || formComponents.length === 0) return;

    const normalizedComponents = formComponents.map((c) => ({
      productId: c.productId,
      qty: Math.max(1, Math.round(Number(c.qty) || 1))
    }));

    onSavePackage({
      id: editingId ?? `pkg-${Date.now().toString(36)}`,
      name,
      items: computedItemsText || name,
      components: normalizedComponents,
      cogs: computedCogs,
      normalPrice: computedNormalPrice,
      bundlePrice: Math.max(0, Math.round(Number(formBundlePrice) || 0))
    });
    drawerOpen = false;
  }
</script>

<div class="packages-page">
  <PageHeader
    title="Paket & Bundle"
    subtitle="Gabungkan beberapa menu katalog menjadi paket promo dengan kalkulasi HPP otomatis."
  >
    {#snippet action()}
      <Button variant="primary" onclick={openCreate}>
        <Plus size={15} strokeWidth={2.4} />
        <span>Buat Paket</span>
      </Button>
    {/snippet}
  </PageHeader>

  <section class="bento-card" aria-label="Paket Menu dan Combo Bundle">
    <div class="bento-table-wrap">
      <table class="bento-table">
        <thead>
          <tr>
            <th>Nama Paket</th>
            <th>Isi Paket (Menu)</th>
            <th class="th-right">Total HPP</th>
            <th class="th-right">Harga Normal</th>
            <th class="th-right">Harga Paket</th>
            <th class="th-right">Margin</th>
            <th class="th-right">Aksi</th>
          </tr>
        </thead>
        <tbody>
          {#each packages as pkg (pkg.id)}
            <tr>
              <td><strong>{pkg.name}</strong></td>
              <td><Chip text={pkg.items} /></td>
              <td class="td-right bento-num">{formatIDR(pkg.cogs)}</td>
              <td class="td-right bento-num strike">{formatIDR(pkg.normalPrice)}</td>
              <td class="td-right bento-num bundle-price"><strong>{formatIDR(pkg.bundlePrice)}</strong></td>
              <td class="td-right bento-num margin-val">{calculateMarginPercent(pkg.bundlePrice, pkg.cogs)}</td>
              <td class="td-right">
                <Button variant="link" onclick={() => openEdit(pkg)}>
                  <Pencil size={12} strokeWidth={2.1} />
                  <span>Edit</span>
                </Button>
              </td>
            </tr>
          {/each}
        </tbody>
      </table>
    </div>

    <div class="bento-mobile-list">
      {#each packages as pkg (pkg.id)}
        <DataListRow
          title={pkg.name}
          subtitle={pkg.items}
          meta={`HPP ${formatIDR(pkg.cogs)} · Margin ${calculateMarginPercent(pkg.bundlePrice, pkg.cogs)}`}
        >
          {#snippet trailing()}
            <div class="mobile-price-col">
              <span class="bento-num strike mobile-normal">{formatIDR(pkg.normalPrice)}</span>
              <strong class="bento-num bundle-price">{formatIDR(pkg.bundlePrice)}</strong>
            </div>
          {/snippet}

          {#snippet action()}
            <Button
              variant="icon"
              onclick={() => openEdit(pkg)}
              ariaLabel={`Edit ${pkg.name}`}
              title="Edit paket"
            >
              <Pencil size={14} strokeWidth={2} />
            </Button>
          {/snippet}
        </DataListRow>
      {/each}
    </div>
  </section>
</div>

<ActionDrawer
  bind:open={drawerOpen}
  title={editingId ? 'Edit Paket Combo' : 'Buat Paket Combo Baru'}
  subtitle="Total HPP dan harga normal dihitung otomatis dari menu yang terhubung."
  onClose={() => (drawerOpen = false)}
>
  <form onsubmit={handleSave} class="drawer-form">
    <InputField
      id="pkg-name"
      label="Nama Paket"
      bind:value={formName}
      required
      placeholder="Contoh: Paket Sore Nyantai"
    />

    <div class="section-box">
      <div class="section-head">
        <span class="bento-label">Komponen Menu Paket</span>
        <Button variant="subtle" size="sm" onclick={addComponentRow}>
          <Plus size={13} strokeWidth={2.2} />
          <span>Tambah Menu</span>
        </Button>
      </div>

      <div class="comp-list">
        {#each formComponents as comp, idx (idx)}
          <div class="comp-row">
            <div class="bento-select-wrap comp-select-wrap">
              <select
                class="bento-select comp-select"
                bind:value={comp.productId}
                aria-label={`Menu komponen #${idx + 1}`}
              >
                {#each products as prod (prod.id)}
                  <option value={prod.id}>{prod.name} ({formatIDR(prod.price)})</option>
                {/each}
              </select>
            </div>

            <input
              type="number"
              min={1}
              class="bento-input bento-num comp-qty"
              bind:value={comp.qty}
              aria-label={`Jumlah komponen #${idx + 1}`}
            />

            {#if formComponents.length > 1}
              <button
                type="button"
                class="remove-row-btn"
                onclick={() => removeComponentRow(idx)}
                aria-label="Hapus komponen"
              >
                <Trash2 size={14} strokeWidth={2} />
              </button>
            {/if}
          </div>
        {/each}
      </div>

      <div class="summary-strip">
        <div class="summary-cell">
          <span class="meta-sub">Total HPP</span>
          <strong class="bento-num">{formatIDR(computedCogs)}</strong>
        </div>
        <div class="summary-cell">
          <span class="meta-sub">Harga Normal</span>
          <strong class="bento-num strike">{formatIDR(computedNormalPrice)}</strong>
        </div>
      </div>
    </div>

    <InputField
      id="pkg-bundle"
      label="Harga Jual Paket (Rp)"
      type="number"
      min={0}
      step={500}
      tabular
      bind:value={formBundlePrice}
      required
    />

    <MarginPreview
      label="Estimasi Margin Paket:"
      value={calculateMarginPercent(Number(formBundlePrice), computedCogs)}
    />

    <div class="drawer-actions">
      <Button variant="subtle" onclick={() => (drawerOpen = false)}>Batal</Button>
      <Button type="submit" variant="primary">Simpan Paket</Button>
    </div>
  </form>
</ActionDrawer>

<style>
  .packages-page {
    display: flex;
    flex-direction: column;
  }

  .strike {
    text-decoration: line-through;
    color: var(--ink-muted);
  }

  .bundle-price {
    color: var(--ink);
    font-weight: 700;
  }

  .margin-val {
    color: var(--status-ok-fg);
    font-weight: 700;
  }

  .mobile-price-col {
    display: flex;
    flex-direction: column;
    align-items: flex-end;
    gap: 0.1rem;
  }

  .mobile-normal {
    font-size: var(--text-xs);
  }

  .section-box {
    display: flex;
    flex-direction: column;
    gap: 0.65rem;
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

  .comp-list {
    display: flex;
    flex-direction: column;
    gap: 0.5rem;
  }

  .comp-row {
    display: flex;
    align-items: center;
    gap: 0.45rem;
  }

  .comp-select-wrap {
    flex: 1;
    min-width: 0;
  }

  .comp-select {
    height: 38px;
    font-size: var(--text-sm);
    padding-right: 1.75rem;
  }

  .comp-qty {
    width: 64px;
    height: 38px;
    padding: 0 0.5rem;
    font-size: var(--text-sm);
    text-align: center;
    flex-shrink: 0;
  }

  .remove-row-btn {
    width: 36px;
    height: 38px;
    border-radius: var(--radius-md);
    border: 1px solid var(--ring);
    background-color: var(--surface);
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

  .summary-strip {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 0.65rem;
    padding-top: 0.35rem;
    border-top: 1px solid var(--ring);
  }

  .summary-cell {
    display: flex;
    flex-direction: column;
    gap: 0.1rem;
    font-size: var(--text-sm);
  }
</style>
