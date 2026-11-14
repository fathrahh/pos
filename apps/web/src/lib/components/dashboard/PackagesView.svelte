<script lang="ts">
  import type { PackageItem } from '../../types';
  import { calculateMarginPercent, formatIDR } from '../../data/mock';
  import Button from '../atoms/Button.svelte';
  import Chip from '../atoms/Chip.svelte';
  import InputField from '../atoms/InputField.svelte';
  import PageHeader from '../molecules/PageHeader.svelte';
  import DataListRow from '../molecules/DataListRow.svelte';
  import MarginPreview from '../molecules/MarginPreview.svelte';
  import ActionDrawer from '../organisms/ActionDrawer.svelte';
  import { Plus, Pencil } from '@lucide/svelte';

  let {
    packages,
    onSavePackage
  }: {
    packages: PackageItem[];
    onSavePackage: (pkg: PackageItem) => void;
  } = $props();

  let drawerOpen = $state(false);
  let editingId = $state<string | null>(null);
  let formName = $state('');
  let formItems = $state('');
  let formCogs = $state(18000);
  let formNormalPrice = $state(46000);
  let formBundlePrice = $state(38000);

  function openCreate() {
    editingId = null;
    formName = '';
    formItems = '';
    formCogs = 18000;
    formNormalPrice = 46000;
    formBundlePrice = 38000;
    drawerOpen = true;
  }

  function openEdit(pkg: PackageItem) {
    editingId = pkg.id;
    formName = pkg.name;
    formItems = pkg.items;
    formCogs = pkg.cogs;
    formNormalPrice = pkg.normalPrice;
    formBundlePrice = pkg.bundlePrice;
    drawerOpen = true;
  }

  function handleSave(e: SubmitEvent) {
    e.preventDefault();
    const name = formName.trim();
    const items = formItems.trim();
    if (!name || !items) return;

    onSavePackage({
      id: editingId ?? `pkg-${Date.now().toString(36)}`,
      name,
      items,
      cogs: Math.max(0, Math.round(Number(formCogs) || 0)),
      normalPrice: Math.max(0, Math.round(Number(formNormalPrice) || 0)),
      bundlePrice: Math.max(0, Math.round(Number(formBundlePrice) || 0))
    });
    drawerOpen = false;
  }
</script>

<div class="packages-page">
  <PageHeader
    title="Paket & Bundle"
    subtitle="Gabungkan beberapa item menjadi paket promo dengan kontrol total HPP."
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
  subtitle="Pastikan harga paket tetap menjaga margin di atas total HPP bahan baku."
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

    <InputField
      id="pkg-items"
      label="Isi Paket (Menu)"
      bind:value={formItems}
      required
      placeholder="Contoh: Matcha Latte + Croissant"
    />

    <div class="form-grid-3">
      <InputField id="pkg-cogs" label="Total HPP (Rp)" type="number" min={0} step={500} tabular bind:value={formCogs} required />
      <InputField id="pkg-normal" label="Harga Normal" type="number" min={0} step={500} tabular bind:value={formNormalPrice} required />
      <InputField id="pkg-bundle" label="Harga Paket" type="number" min={0} step={500} tabular bind:value={formBundlePrice} required />
    </div>

    <MarginPreview
      label="Estimasi Margin Paket:"
      value={calculateMarginPercent(Number(formBundlePrice), Number(formCogs))}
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

  .form-grid-3 {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: 0.875rem;
  }

  @media (max-width: 575px) {
    .form-grid-3 {
      grid-template-columns: 1fr;
    }
  }
</style>
