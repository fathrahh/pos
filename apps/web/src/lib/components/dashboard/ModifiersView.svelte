<script lang="ts">
  import type { ModifierGroup, ModifierOption, ProductItem } from '../../types';
  import { calculateMarginPercent, formatIDR } from '../../data/mock';
  import Button from '../atoms/Button.svelte';
  import Badge from '../atoms/Badge.svelte';
  import Chip from '../atoms/Chip.svelte';
  import InputField from '../atoms/InputField.svelte';
  import PageHeader from '../molecules/PageHeader.svelte';
  import SearchInput from '../molecules/SearchInput.svelte';
  import SegmentedControl from '../molecules/SegmentedControl.svelte';
  import DataListRow from '../molecules/DataListRow.svelte';
  import ActionDrawer from '../organisms/ActionDrawer.svelte';
  import { Plus, Pencil, Trash2, Check } from '@lucide/svelte';

  let {
    modifierGroups,
    products,
    onSaveModifierGroup
  }: {
    modifierGroups: ModifierGroup[];
    products: ProductItem[];
    onSaveModifierGroup: (group: ModifierGroup, assignedProductIds: string[]) => void;
  } = $props();

  type RuleFilter = 'all' | 'required' | 'optional';

  const ruleFilterItems: ReadonlyArray<{ key: RuleFilter; label: string }> = [
    { key: 'all', label: 'Semua' },
    { key: 'required', label: 'Wajib Pilih' },
    { key: 'optional', label: 'Opsional' }
  ];

  let searchQuery = $state('');
  let ruleFilter = $state<RuleFilter>('all');

  let drawerOpen = $state(false);
  let editingId = $state<string | null>(null);
  let formName = $state('');
  let formRequired = $state(false);
  let formMinSelect = $state(0);
  let formMaxSelect = $state(3);
  let formOptions = $state<ModifierOption[]>([]);
  let formAssignedIds = $state<string[]>([]);

  const filteredGroups = $derived(
    modifierGroups.filter((g) => {
      const q = searchQuery.trim().toLowerCase();
      const matchesQuery =
        !q ||
        g.name.toLowerCase().includes(q) ||
        g.options.some((o) => o.name.toLowerCase().includes(q));
      const matchesRule =
        ruleFilter === 'all' ||
        (ruleFilter === 'required' && g.isRequired) ||
        (ruleFilter === 'optional' && !g.isRequired);
      return matchesQuery && matchesRule;
    })
  );

  function countAssignedProducts(groupId: string): number {
    return products.filter((p) => p.modifierGroupIds?.includes(groupId)).length;
  }

  function openCreateDrawer() {
    editingId = null;
    formName = '';
    formRequired = false;
    formMinSelect = 0;
    formMaxSelect = 3;
    formOptions = [
      {
        id: `opt-${Date.now().toString(36)}`,
        name: '',
        priceDelta: 5000,
        cogs: 1500,
        trackStock: false,
        stock: 0
      }
    ];
    formAssignedIds = [];
    drawerOpen = true;
  }

  function openEditDrawer(group: ModifierGroup) {
    editingId = group.id;
    formName = group.name;
    formRequired = group.isRequired;
    formMinSelect = group.minSelect;
    formMaxSelect = group.maxSelect;
    formOptions = group.options.map((o) => ({ ...o }));
    formAssignedIds = products
      .filter((p) => p.modifierGroupIds?.includes(group.id))
      .map((p) => p.id);
    drawerOpen = true;
  }

  function toggleRequired(nextRequired: boolean) {
    formRequired = nextRequired;
    if (nextRequired && formMinSelect < 1) {
      formMinSelect = 1;
    }
    if (!nextRequired && formMinSelect > 0) {
      formMinSelect = 0;
    }
    if (formMaxSelect < formMinSelect) {
      formMaxSelect = formMinSelect;
    }
  }

  function addOptionRow() {
    formOptions = [
      ...formOptions,
      {
        id: `opt-${Date.now().toString(36)}-${formOptions.length}`,
        name: '',
        priceDelta: 0,
        cogs: 0,
        trackStock: false,
        stock: 0
      }
    ];
  }

  function removeOptionRow(index: number) {
    if (formOptions.length <= 1) return;
    formOptions = formOptions.filter((_, i) => i !== index);
  }

  function toggleAssignedProduct(productId: string) {
    if (formAssignedIds.includes(productId)) {
      formAssignedIds = formAssignedIds.filter((id) => id !== productId);
    } else {
      formAssignedIds = [...formAssignedIds, productId];
    }
  }

  function handleSave(e: SubmitEvent) {
    e.preventDefault();
    const cleanName = formName.trim();
    if (!cleanName) return;

    const validOptions = formOptions
      .map((o) => ({
        ...o,
        name: o.name.trim(),
        priceDelta: Math.max(0, Math.round(Number(o.priceDelta) || 0)),
        cogs: Math.max(0, Math.round(Number(o.cogs) || 0)),
        stock: o.trackStock ? Math.max(0, Math.round(Number(o.stock) || 0)) : undefined
      }))
      .filter((o) => o.name.length > 0);

    if (validOptions.length === 0) return;

    const minSelect = formRequired
      ? Math.max(1, Math.round(Number(formMinSelect) || 1))
      : Math.max(0, Math.round(Number(formMinSelect) || 0));
    const maxSelect = Math.max(minSelect, Math.round(Number(formMaxSelect) || minSelect));

    onSaveModifierGroup(
      {
        id: editingId ?? `mod-${Date.now().toString(36)}`,
        name: cleanName,
        isRequired: formRequired,
        minSelect,
        maxSelect,
        options: validOptions
      },
      formAssignedIds
    );
    drawerOpen = false;
  }

  function summarizeOptions(options: ModifierOption[]): string {
    return options
      .slice(0, 3)
      .map((o) => (o.priceDelta > 0 ? `${o.name} (+${formatIDR(o.priceDelta)})` : o.name))
      .join(', ');
  }
</script>

<div class="modifiers-page">
  <PageHeader
    title="Topping & Modifier"
    subtitle="Kelola topping berbayar, add-on, dan preferensi rasa di luar menu utama kasir."
  >
    {#snippet action()}
      <Button variant="primary" onclick={openCreateDrawer}>
        <Plus size={15} strokeWidth={2.4} />
        <span>Buat Grup Modifier</span>
      </Button>
    {/snippet}
  </PageHeader>

  <section class="bento-card" aria-label="Daftar Grup Topping dan Modifier">
    <div class="toolbar-row">
      <div class="toolbar-search">
        <SearchInput
          bind:value={searchQuery}
          placeholder="Cari grup atau nama topping..."
          ariaLabel="Cari grup modifier"
        />
      </div>

      <SegmentedControl
        items={ruleFilterItems}
        bind:value={ruleFilter}
        ariaLabel="Filter aturan pilihan"
        class="filter-segment"
      />
    </div>

    <div class="bento-table-wrap">
      <table class="bento-table">
        <thead>
          <tr>
            <th>Grup Modifier</th>
            <th>Aturan Pilih</th>
            <th>Opsi &amp; Harga Tambah</th>
            <th class="th-right">Dipasang Ke</th>
            <th class="th-right">Aksi</th>
          </tr>
        </thead>
        <tbody>
          {#each filteredGroups as g (g.id)}
            {@const assignedCount = countAssignedProducts(g.id)}
            <tr>
              <td>
                <div class="group-title-col">
                  <strong>{g.name}</strong>
                  <span class="meta-sub">{g.options.length} opsi tersedia</span>
                </div>
              </td>
              <td>
                <div class="rule-cell">
                  <Badge
                    status={g.isRequired ? 'ok' : 'neutral'}
                    text={g.isRequired ? 'Wajib' : 'Opsional'}
                  />
                  <span class="meta-sub bento-num">Min {g.minSelect} · Maks {g.maxSelect}</span>
                </div>
              </td>
              <td>
                <div class="options-chip-row">
                  {#each g.options.slice(0, 3) as opt (opt.id)}
                    <Chip
                      text={opt.priceDelta > 0 ? `${opt.name} +${formatIDR(opt.priceDelta)}` : opt.name}
                    />
                  {/each}
                  {#if g.options.length > 3}
                    <Chip text={`+${g.options.length - 3} lainnya`} />
                  {/if}
                </div>
              </td>
              <td class="td-right bento-num">
                <strong>{assignedCount} menu</strong>
              </td>
              <td class="td-right">
                <Button variant="link" onclick={() => openEditDrawer(g)}>
                  <Pencil size={12} strokeWidth={2.1} />
                  <span>Ubah</span>
                </Button>
              </td>
            </tr>
          {:else}
            <tr>
              <td colspan="5" class="empty-cell">Tidak ada grup modifier yang cocok dengan filter.</td>
            </tr>
          {/each}
        </tbody>
      </table>
    </div>

    <div class="bento-mobile-list">
      {#each filteredGroups as g (g.id)}
        {@const assignedCount = countAssignedProducts(g.id)}
        <DataListRow
          title={g.name}
          subtitle={summarizeOptions(g.options)}
          meta={`${g.options.length} opsi · Min ${g.minSelect} Maks ${g.maxSelect} · ${assignedCount} menu`}
        >
          {#snippet leading()}
            <Badge
              status={g.isRequired ? 'ok' : 'neutral'}
              text={g.isRequired ? 'Wajib' : 'Opsional'}
            />
          {/snippet}

          {#snippet action()}
            <Button
              variant="icon"
              onclick={() => openEditDrawer(g)}
              ariaLabel={`Ubah ${g.name}`}
              title="Ubah grup modifier"
            >
              <Pencil size={14} strokeWidth={2} />
            </Button>
          {/snippet}
        </DataListRow>
      {:else}
        <div class="empty-mobile">Tidak ada grup modifier yang cocok dengan filter.</div>
      {/each}
    </div>
  </section>
</div>

<ActionDrawer
  bind:open={drawerOpen}
  title={editingId ? 'Ubah Grup Topping & Modifier' : 'Buat Grup Modifier Baru'}
  subtitle="Grup ini dapat dipasang ke banyak menu sekaligus tanpa menduplikasi katalog utama."
  onClose={() => (drawerOpen = false)}
>
  <form onsubmit={handleSave} class="drawer-form">
    <InputField
      id="mod-name"
      label="Nama Grup Modifier"
      bind:value={formName}
      required
      placeholder="Contoh: Topping Minuman"
    />

    <div class="rule-box">
      <div class="rule-head">
        <span class="bento-label">Aturan Pemilihan di Kasir</span>
        <div class="rule-toggle-group">
          <button
            type="button"
            class="rule-toggle-btn"
            class:active={!formRequired}
            onclick={() => toggleRequired(false)}
          >
            Opsional
          </button>
          <button
            type="button"
            class="rule-toggle-btn"
            class:active={formRequired}
            onclick={() => toggleRequired(true)}
          >
            Wajib Pilih
          </button>
        </div>
      </div>

      <div class="form-grid-2">
        <InputField
          id="mod-min"
          label="Min Pilih"
          type="number"
          min={formRequired ? 1 : 0}
          tabular
          bind:value={formMinSelect}
          required
        />
        <InputField
          id="mod-max"
          label="Maks Pilih"
          type="number"
          min={1}
          tabular
          bind:value={formMaxSelect}
          required
        />
      </div>
    </div>

    <div class="section-block">
      <div class="section-head">
        <span class="bento-label">Daftar Opsi / Topping</span>
        <Button variant="subtle" size="sm" onclick={addOptionRow}>
          <Plus size={13} strokeWidth={2.2} />
          <span>Tambah Opsi</span>
        </Button>
      </div>

      <div class="option-list">
        {#each formOptions as opt, idx (opt.id)}
          <div class="option-card">
            <div class="option-card-top">
              <div class="option-name-wrap">
                <InputField
                  id={`opt-name-${idx}`}
                  label={`Opsi #${idx + 1}`}
                  bind:value={opt.name}
                  required
                  placeholder="Contoh: Boba Brown Sugar"
                />
              </div>
              {#if formOptions.length > 1}
                <button
                  type="button"
                  class="remove-row-btn"
                  onclick={() => removeOptionRow(idx)}
                  aria-label="Hapus opsi"
                  title="Hapus opsi"
                >
                  <Trash2 size={14} strokeWidth={2} />
                </button>
              {/if}
            </div>

            <div class="form-grid-2">
              <InputField
                id={`opt-cogs-${idx}`}
                label="HPP Tambahan (Rp)"
                type="number"
                min={0}
                step={500}
                tabular
                bind:value={opt.cogs}
              />
              <InputField
                id={`opt-price-${idx}`}
                label="Harga Tambah (Rp)"
                type="number"
                min={0}
                step={500}
                tabular
                bind:value={opt.priceDelta}
              />
            </div>

            <div class="option-card-foot">
              <label class="track-stock-check">
                <input type="checkbox" bind:checked={opt.trackStock} />
                <span>Lacak stok topping</span>
              </label>

              {#if opt.trackStock}
                <div class="inline-stock-input">
                  <span class="meta-sub">Stok:</span>
                  <input
                    type="number"
                    min={0}
                    class="bento-input bento-num mini-num-input"
                    bind:value={opt.stock}
                    aria-label={`Stok ${opt.name || 'opsi'}`}
                  />
                </div>
              {:else if opt.priceDelta > 0}
                <span class="meta-sub bento-num">
                  Margin: {calculateMarginPercent(opt.priceDelta, opt.cogs)}
                </span>
              {:else}
                <span class="meta-sub">Gratis (Rp 0)</span>
              {/if}
            </div>
          </div>
        {/each}
      </div>
    </div>

    <div class="section-block">
      <div class="section-head">
        <span class="bento-label">Pasang ke Menu ({formAssignedIds.length} dipilih)</span>
      </div>

      <div class="assign-grid">
        {#each products as prod (prod.id)}
          {@const selected = formAssignedIds.includes(prod.id)}
          <button
            type="button"
            class="assign-pill"
            class:selected
            onclick={() => toggleAssignedProduct(prod.id)}
          >
            <span class="assign-check" aria-hidden="true">
              {#if selected}
                <Check size={12} strokeWidth={2.5} />
              {/if}
            </span>
            <span class="assign-name">{prod.name}</span>
          </button>
        {/each}
      </div>
    </div>

    <div class="drawer-actions">
      <Button variant="subtle" onclick={() => (drawerOpen = false)}>Batal</Button>
      <Button type="submit" variant="primary">Simpan Grup Modifier</Button>
    </div>
  </form>
</ActionDrawer>

<style>
  .modifiers-page {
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

  .group-title-col {
    display: flex;
    flex-direction: column;
    gap: 0.15rem;
  }

  .rule-cell {
    display: flex;
    flex-direction: column;
    align-items: flex-start;
    gap: 0.25rem;
  }

  .options-chip-row {
    display: flex;
    flex-wrap: wrap;
    gap: 0.35rem;
  }

  .empty-cell,
  .empty-mobile {
    text-align: center;
    padding: 2rem 1rem;
    color: var(--ink-muted);
    font-size: var(--text-body);
  }

  .rule-box,
  .section-block {
    display: flex;
    flex-direction: column;
    gap: 0.65rem;
    padding: 0.875rem;
    border-radius: var(--radius-md);
    background-color: var(--surface-subtle);
    border: 1px solid var(--ring);
  }

  .rule-head,
  .section-head {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 0.5rem;
    flex-wrap: wrap;
  }

  .rule-toggle-group {
    display: inline-flex;
    background-color: var(--surface);
    border: 1px solid var(--ring);
    border-radius: var(--radius-sm);
    padding: 2px;
    gap: 2px;
  }

  .rule-toggle-btn {
    padding: 0.3rem 0.65rem;
    border: none;
    border-radius: var(--radius-sm);
    background-color: transparent;
    color: var(--ink-secondary);
    font-size: var(--text-xs);
    font-weight: 600;
    cursor: pointer;
    transition: background-color var(--motion-fast), color var(--motion-fast);
  }

  .rule-toggle-btn.active {
    background-color: var(--brand-forest);
    color: var(--ink-on-dark);
  }

  .option-list {
    display: flex;
    flex-direction: column;
    gap: 0.65rem;
  }

  .option-card {
    background-color: var(--surface);
    border: 1px solid var(--ring);
    border-radius: var(--radius-md);
    padding: 0.75rem;
    display: flex;
    flex-direction: column;
    gap: 0.65rem;
  }

  .option-card-top {
    display: flex;
    align-items: flex-end;
    gap: 0.5rem;
  }

  .option-name-wrap {
    flex: 1;
    min-width: 0;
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

  .option-card-foot {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 0.5rem;
    padding-top: 0.25rem;
  }

  .track-stock-check {
    display: inline-flex;
    align-items: center;
    gap: 0.45rem;
    font-size: var(--text-xs);
    font-weight: 600;
    color: var(--ink-secondary);
    cursor: pointer;
  }

  .track-stock-check input {
    accent-color: var(--brand-forest);
    width: 15px;
    height: 15px;
    cursor: pointer;
  }

  .inline-stock-input {
    display: inline-flex;
    align-items: center;
    gap: 0.4rem;
  }

  .mini-num-input {
    width: 78px;
    height: 32px;
    padding: 0 0.5rem;
    font-size: var(--text-sm);
  }

  .assign-grid {
    display: flex;
    flex-wrap: wrap;
    gap: 0.45rem;
  }

  .assign-pill {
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

  .assign-pill.selected {
    background-color: var(--brand-tint);
    border-color: var(--brand-forest);
    color: var(--brand-forest);
  }

  .assign-check {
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

  .assign-pill.selected .assign-check {
    background-color: var(--brand-forest);
    border-color: var(--brand-forest);
    color: var(--ink-on-dark);
  }

  .assign-name {
    white-space: nowrap;
  }

  @media (max-width: 639px) {
    .toolbar-search {
      max-width: 100%;
      min-width: 100%;
    }

    :global(.filter-segment) {
      width: 100%;
    }
  }
</style>
