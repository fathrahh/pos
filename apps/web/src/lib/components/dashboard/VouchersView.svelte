<script lang="ts">
  import type { VoucherItem } from '../../types';
  import { formatIDR } from '../../data/mock';
  import Button from '../atoms/Button.svelte';
  import Badge from '../atoms/Badge.svelte';
  import Chip from '../atoms/Chip.svelte';
  import InputField from '../atoms/InputField.svelte';
  import PageHeader from '../molecules/PageHeader.svelte';
  import DataListRow from '../molecules/DataListRow.svelte';
  import ActionDrawer from '../organisms/ActionDrawer.svelte';
  import { Plus } from '@lucide/svelte';

  let {
    vouchers,
    onSaveVoucher,
    onToggleStatus
  }: {
    vouchers: VoucherItem[];
    onSaveVoucher: (v: VoucherItem) => void;
    onToggleStatus: (code: string) => void;
  } = $props();

  let drawerOpen = $state(false);
  let formCode = $state('');
  let formName = $state('');
  let formDiscount = $state('15%');
  let formMinSpend = $state(50000);
  let formQuota = $state(200);

  function openCreate() {
    formCode = '';
    formName = '';
    formDiscount = '15%';
    formMinSpend = 50000;
    formQuota = 200;
    drawerOpen = true;
  }

  function handleSave(e: SubmitEvent) {
    e.preventDefault();
    const cleanCode = formCode.trim().toUpperCase().replace(/\s+/g, '');
    const cleanName = formName.trim();
    if (!cleanCode || !cleanName) return;

    onSaveVoucher({
      code: cleanCode,
      name: cleanName,
      discount: formDiscount.trim() || '10%',
      minSpend: Math.max(0, Math.round(Number(formMinSpend) || 0)),
      usage: `0 / ${Math.max(1, Math.round(Number(formQuota) || 100))}`,
      status: 'active'
    });
    drawerOpen = false;
  }
</script>

<div class="vouchers-page">
  <PageHeader
    title="Voucher & Promo"
    subtitle="Kelola kode voucher, batas minimum belanja, dan kuota pemakaian."
  >
    {#snippet action()}
      <Button variant="primary" onclick={openCreate}>
        <Plus size={15} strokeWidth={2.4} />
        <span>Buat Voucher</span>
      </Button>
    {/snippet}
  </PageHeader>

  <section class="bento-card" aria-label="Voucher Diskon dan Kupon Promosi">
    <div class="bento-table-wrap">
      <table class="bento-table">
        <thead>
          <tr>
            <th>Kode Kupon</th>
            <th>Nama Program</th>
            <th>Potongan</th>
            <th class="th-right">Min. Belanja</th>
            <th>Kuota Pemakaian</th>
            <th>Status</th>
            <th class="th-right">Aksi</th>
          </tr>
        </thead>
        <tbody>
          {#each vouchers as v (v.code)}
            <tr>
              <td><Chip variant="code" text={v.code} /></td>
              <td><strong>{v.name}</strong></td>
              <td class="bento-num"><strong>{v.discount}</strong></td>
              <td class="td-right bento-num">{formatIDR(v.minSpend)}</td>
              <td class="bento-num">{v.usage}</td>
              <td>
                <Badge status={v.status} text={v.status === 'active' ? 'Aktif' : 'Berakhir'} />
              </td>
              <td class="td-right">
                <Button variant="link" onclick={() => onToggleStatus(v.code)}>
                  {v.status === 'active' ? 'Nonaktifkan' : 'Aktifkan'}
                </Button>
              </td>
            </tr>
          {/each}
        </tbody>
      </table>
    </div>

    <div class="bento-mobile-list">
      {#each vouchers as v (v.code)}
        <DataListRow
          title={v.name}
          meta={`Min. ${formatIDR(v.minSpend)} · Kuota ${v.usage}`}
          alignTail="column"
        >
          {#snippet leading()}
            <Chip variant="code" text={v.code} />
            <Badge status={v.status} text={v.status === 'active' ? 'Aktif' : 'Berakhir'} />
          {/snippet}

          {#snippet trailing()}
            <strong class="bento-num mobile-v-disc">{v.discount}</strong>
          {/snippet}

          {#snippet action()}
            <Button variant="link" onclick={() => onToggleStatus(v.code)}>
              {v.status === 'active' ? 'Nonaktifkan' : 'Aktifkan'}
            </Button>
          {/snippet}
        </DataListRow>
      {/each}
    </div>
  </section>
</div>

<ActionDrawer
  bind:open={drawerOpen}
  title="Buat Voucher Promosi"
  subtitle="Kode voucher otomatis diubah ke huruf kapital tanpa spasi."
  onClose={() => (drawerOpen = false)}
>
  <form onsubmit={handleSave} class="drawer-form">
    <div class="form-grid-2">
      <InputField id="v-code" label="Kode Kupon" mono bind:value={formCode} required placeholder="NGOPIHEMAT" />
      <InputField id="v-disc" label="Nilai Potongan" bind:value={formDiscount} required placeholder="15% atau Rp 10.000" />
    </div>

    <InputField
      id="v-name"
      label="Nama Program Promo"
      bind:value={formName}
      required
      placeholder="Contoh: Promo Happy Hour Sore"
    />

    <div class="form-grid-2">
      <InputField id="v-min" label="Min. Belanja (Rp)" type="number" min={0} step={5000} tabular bind:value={formMinSpend} required />
      <InputField id="v-quota" label="Kuota Pemakaian" type="number" min={1} tabular bind:value={formQuota} required />
    </div>

    <div class="drawer-actions">
      <Button variant="subtle" onclick={() => (drawerOpen = false)}>Batal</Button>
      <Button type="submit" variant="primary">Terbitkan Voucher</Button>
    </div>
  </form>
</ActionDrawer>

<style>
  .vouchers-page {
    display: flex;
    flex-direction: column;
  }

  .mobile-v-disc {
    font-size: var(--text-lg);
    font-weight: 700;
    color: var(--ink);
  }
</style>
