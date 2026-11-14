<script lang="ts">
  import type { OutletItem } from '../../types';
  import { formatIDR } from '../../data/mock';
  import Button from '../atoms/Button.svelte';
  import Badge from '../atoms/Badge.svelte';
  import Chip from '../atoms/Chip.svelte';
  import InputField from '../atoms/InputField.svelte';
  import ProgressBar from '../atoms/ProgressBar.svelte';
  import PageHeader from '../molecules/PageHeader.svelte';
  import ActionDrawer from '../organisms/ActionDrawer.svelte';
  import { Plus, MapPin } from '@lucide/svelte';

  let {
    outlets,
    onAddOutlet
  }: {
    outlets: OutletItem[];
    onAddOutlet: (outlet: OutletItem) => void;
  } = $props();

  let drawerOpen = $state(false);
  let formName = $state('');
  let formAddress = $state('');
  let formRegisters = $state(2);

  const totalRev = $derived(outlets.reduce((sum, o) => sum + o.todayRev, 0));

  function openCreate() {
    formName = '';
    formAddress = '';
    formRegisters = 2;
    drawerOpen = true;
  }

  function handleSave(e: SubmitEvent) {
    e.preventDefault();
    const name = formName.trim();
    const address = formAddress.trim();
    if (!name || !address) return;

    onAddOutlet({
      id: `out-${Date.now().toString(36)}`,
      name,
      address,
      registers: Math.max(1, Math.round(Number(formRegisters) || 1)),
      todayRev: 0
    });
    drawerOpen = false;
  }
</script>

<div class="outlets-page" aria-label="Manajemen Cabang dan Outlet">
  <PageHeader
    title="Manajemen Cabang"
    subtitle="Pantau lokasi fisik, register kasir aktif, dan kontribusi omzet cabang."
  >
    {#snippet action()}
      <Button variant="primary" onclick={openCreate}>
        <Plus size={15} strokeWidth={2.4} />
        <span>Cabang Baru</span>
      </Button>
    {/snippet}
  </PageHeader>

  <div class="outlets-cards-grid">
    {#each outlets as out (out.id)}
      {@const sharePct = totalRev > 0 ? Math.round((out.todayRev / totalRev) * 100) : 0}
      <article class="bento-card outlet-summary-card">
        <div class="outlet-top">
          <Badge status="active" text={`Buka • ${out.registers} Register`} />
          <Chip text={`${sharePct}% porsi`} />
        </div>

        <h2 class="outlet-name bento-display">{out.name}</h2>
        <p class="outlet-address">
          <MapPin size={13} strokeWidth={2} class="addr-pin" />
          <span>{out.address}</span>
        </p>

        <div class="outlet-rev-box">
          <span class="rev-label">Omzet Hari Ini</span>
          <strong class="rev-value bento-display bento-num">{formatIDR(out.todayRev)}</strong>
          <ProgressBar value={sharePct} minPct={6} height="7px" />
        </div>
      </article>
    {/each}
  </div>
</div>

<ActionDrawer
  bind:open={drawerOpen}
  title="Daftarkan Cabang Baru"
  subtitle="Cabang baru otomatis muncul di filter outlet atas untuk pemisahan inventori."
  onClose={() => (drawerOpen = false)}
>
  <form onsubmit={handleSave} class="drawer-form">
    <InputField
      id="out-name"
      label="Nama Cabang"
      bind:value={formName}
      required
      placeholder="Contoh: Cabang Menteng, Jakarta Pusat"
    />

    <InputField
      id="out-addr"
      label="Alamat Lengkap"
      bind:value={formAddress}
      required
      placeholder="Jl. HOS. Cokroaminoto No. 21"
    />

    <InputField
      id="out-reg"
      label="Jumlah Device Kasir / Register"
      type="number"
      min={1}
      max={20}
      tabular
      bind:value={formRegisters}
      required
    />

    <div class="drawer-actions">
      <Button variant="subtle" onclick={() => (drawerOpen = false)}>Batal</Button>
      <Button type="submit" variant="primary">Simpan Cabang</Button>
    </div>
  </form>
</ActionDrawer>

<style>
  .outlets-page {
    display: flex;
    flex-direction: column;
  }

  .outlets-cards-grid {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: 1rem;
  }

  .outlet-summary-card {
    display: flex;
    flex-direction: column;
    gap: 0.5rem;
  }

  .outlet-top {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 0.5rem;
    margin-bottom: 0.25rem;
  }

  .outlet-name {
    margin: 0;
    font-size: var(--text-h2);
    font-weight: 700;
    color: var(--ink);
    line-height: 1.25;
  }

  .outlet-address {
    margin: 0 0 0.5rem 0;
    font-size: var(--text-sm);
    color: var(--ink-secondary);
    line-height: 1.4;
    display: inline-flex;
    align-items: flex-start;
    gap: 0.35rem;
  }

  :global(.addr-pin) {
    margin-top: 2px;
    flex-shrink: 0;
    color: var(--ink-muted);
  }

  .outlet-rev-box {
    margin-top: auto;
    padding-top: 0.75rem;
    border-top: 1px solid var(--ring);
    display: flex;
    flex-direction: column;
    gap: 0.35rem;
  }

  .rev-label {
    font-size: var(--text-xs);
    font-weight: 600;
    color: var(--ink-secondary);
  }

  .rev-value {
    font-size: 1.25rem;
    font-weight: 700;
    color: var(--ink);
  }

  @media (max-width: 1099px) {
    .outlets-cards-grid {
      grid-template-columns: repeat(2, minmax(0, 1fr));
    }
  }

  @media (max-width: 679px) {
    .outlets-cards-grid {
      grid-template-columns: 1fr;
    }
  }
</style>
