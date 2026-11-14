<script lang="ts">
  import type { NavSection, OutletItem, ProductItem, VoucherItem } from '../../types';
  import { formatIDR } from '../../data/mock';
  import Button from '../atoms/Button.svelte';
  import Badge from '../atoms/Badge.svelte';
  import Chip from '../atoms/Chip.svelte';
  import ProgressBar from '../atoms/ProgressBar.svelte';
  import ProductThumb from '../atoms/ProductThumb.svelte';
  import PageHeader from '../molecules/PageHeader.svelte';
  import CardHeader from '../molecules/CardHeader.svelte';
  import MetricCard from '../molecules/MetricCard.svelte';
  import DataListRow from '../molecules/DataListRow.svelte';
  import HourlySalesChart from '../organisms/HourlySalesChart.svelte';
  import { Plus, TrendingUp, Wallet, ArrowUpRight, Store } from '@lucide/svelte';

  let {
    products,
    vouchers,
    outlets,
    selectedOutlet,
    globalSearch = '',
    onNavigate
  }: {
    products: ProductItem[];
    vouchers: VoucherItem[];
    outlets: OutletItem[];
    selectedOutlet: string;
    globalSearch?: string;
    onNavigate: (section: NavSection) => void;
  } = $props();

  const activeOutlet = $derived(
    selectedOutlet === 'all' ? null : outlets.find((o) => o.id === selectedOutlet) ?? null
  );

  const totalAllRev = $derived(outlets.reduce((sum, o) => sum + o.todayRev, 0));
  const displayedRev = $derived(activeOutlet ? activeOutlet.todayRev : totalAllRev);
  const revScale = $derived(totalAllRev > 0 ? displayedRev / totalAllRev : 1);
  const displayedProfit = $derived(Math.round(displayedRev * 0.63));
  const displayedTxCount = $derived(Math.max(1, Math.round(524 * revScale)));
  const avgBasket = $derived(displayedTxCount > 0 ? Math.round(displayedRev / displayedTxCount) : 0);
  const lowOrOutCount = $derived(products.filter((p) => p.status !== 'active').length);
  const activeVouchers = $derived(vouchers.filter((v) => v.status === 'active'));

  const filteredSnapshot = $derived(() => {
    const q = globalSearch.trim().toLowerCase();
    if (!q) return products;
    return products.filter(
      (p) => p.name.toLowerCase().includes(q) || p.category.toLowerCase().includes(q)
    );
  });

  const outletContributions = $derived(
    outlets.map((o) => {
      const pct = totalAllRev > 0 ? Math.round((o.todayRev / totalAllRev) * 100) : 0;
      const shortName = o.name.replace('Cabang ', '').split(',')[0];
      return {
        ...o,
        shortName,
        pct
      };
    })
  );
</script>

<div class="overview-wrap">
  <PageHeader
    title="Halo, Kopi Nusantara"
    subtitle={`${activeOutlet ? activeOutlet.name : `Konsolidasi ${outlets.length} Cabang`} • Ringkasan performa hari ini`}
    class="overview-top-header"
  >
    {#snippet action()}
      <Button variant="primary" onclick={() => onNavigate('products')}>
        <Plus size={15} strokeWidth={2.4} />
        <span>Produk &amp; HPP</span>
      </Button>
    {/snippet}
  </PageHeader>

  <!-- Top Bento Row: Forest Hero + Clean Surface Hero + 4-Tile Operational Strip -->
  <div class="hero-bento-grid">
    <MetricCard
      variant="forest"
      label={'Omzet\nHari Ini'}
      value={formatIDR(displayedRev)}
      badgeText="+14.2%"
      badgeStatus="bright"
      footnote="vs target harian"
    >
      {#snippet icon()}
        <TrendingUp size={17} strokeWidth={2} />
      {/snippet}
    </MetricCard>

    <MetricCard
      variant="surface"
      label={'Gross\nProfit'}
      value={formatIDR(displayedProfit)}
      badgeText="63.0% margin"
      badgeStatus="tint"
      footnote="net HPP terhitung"
    >
      {#snippet icon()}
        <Wallet size={17} strokeWidth={2} />
      {/snippet}
    </MetricCard>

    <div class="bento-card mini-reports-card">
      <div class="mini-reports-head">
        <span class="mini-reports-title">Ringkasan Operasional</span>
        <button type="button" class="mini-reports-link" onclick={() => onNavigate('products')}>
          Lihat stok <ArrowUpRight size={13} strokeWidth={2.2} />
        </button>
      </div>

      <div class="mini-tiles-grid">
        <MetricCard
          variant="mini"
          value={displayedTxCount}
          label="Transaksi Struk"
          badgeText="+8.4%"
          badgeStatus="ok"
          bars={[45, 68, 56, 92]}
        />

        <MetricCard
          variant="mini"
          value={formatIDR(avgBasket)}
          label="Rata-rata Basket"
          badgeText="Stabil"
          badgeStatus="neutral"
          bars={[60, 75, 64, 82]}
        />

        <MetricCard
          variant="mini"
          value={`${lowOrOutCount} item`}
          label="Alert Inventori"
          badgeText={lowOrOutCount > 0 ? 'Menipis' : 'Aman'}
          badgeStatus={lowOrOutCount > 0 ? 'warn' : 'ok'}
          bars={[88, 45, 30, 60]}
          warnBars={lowOrOutCount > 0}
          onclick={() => onNavigate('products')}
        />

        <MetricCard
          variant="mini"
          value={outlets.length}
          label="Cabang Online"
          badgeText="Aktif"
          badgeStatus="ok"
          bars={[70, 85, 90, 95]}
          onclick={() => onNavigate('outlets')}
        />
      </div>
    </div>
  </div>

  <!-- Middle Row: Hourly Spline Analytics + Branch Contributions & Active Vouchers -->
  <div class="middle-bento-grid">
    <HourlySalesChart {revScale} />

    <div class="right-rail-stack">
      <section class="bento-card" aria-label="Kontribusi Cabang">
        <CardHeader compact title="Kontribusi Cabang" subtitle="Porsi omzet harian antar outlet">
          {#snippet action()}
            <Button variant="link" onclick={() => onNavigate('outlets')}>
              Detail <ArrowUpRight size={13} strokeWidth={2.2} />
            </Button>
          {/snippet}
        </CardHeader>

        <div class="contrib-list">
          {#each outletContributions as branch (branch.id)}
            <div class="contrib-row">
              <div class="contrib-name-col">
                <Store size={14} strokeWidth={2} class="contrib-store-icon" />
                <span class="contrib-name">{branch.shortName}</span>
              </div>
              <ProgressBar value={branch.pct} minPct={8} height="8px" />
              <span class="contrib-pct bento-num">{branch.pct}%</span>
            </div>
          {/each}
        </div>
      </section>

      <section class="bento-card" aria-label="Voucher Aktif">
        <CardHeader compact title="Voucher Aktif" subtitle={`${activeVouchers.length} promo berjalan`}>
          {#snippet action()}
            <Button variant="link" onclick={() => onNavigate('vouchers')}>
              Kelola <ArrowUpRight size={13} strokeWidth={2.2} />
            </Button>
          {/snippet}
        </CardHeader>

        <div class="voucher-list">
          {#each activeVouchers.slice(0, 3) as v (v.code)}
            <button type="button" class="voucher-row" onclick={() => onNavigate('vouchers')}>
              <div class="v-left">
                <Chip variant="code" text={v.code} class="v-code-compact" />
                <div class="v-text-col">
                  <span class="v-title">{v.name}</span>
                  <span class="v-meta bento-num">Min. {formatIDR(v.minSpend)} · {v.usage}</span>
                </div>
              </div>
              <div class="v-right">
                <strong class="v-disc bento-num">{v.discount}</strong>
                <ArrowUpRight size={15} strokeWidth={2} class="v-arrow" />
              </div>
            </button>
          {/each}
        </div>
      </section>
    </div>
  </div>

  <!-- Bottom Bento Card: Menu & HPP Snapshot -->
  <section class="bento-card" aria-label="Performa Menu Utama">
    <CardHeader title="Performa Menu & HPP" subtitle="Snapshot kalkulasi harga modal (COGS) & ketersediaan stok">
      {#snippet action()}
        <Button variant="outline" size="sm" onclick={() => onNavigate('products')}>
          Semua Katalog <ArrowUpRight size={14} strokeWidth={2} />
        </Button>
      {/snippet}
    </CardHeader>

    <div class="bento-table-wrap">
      <table class="bento-table">
        <thead>
          <tr>
            <th>Nama Menu</th>
            <th>Kategori</th>
            <th class="th-right">HPP (COGS)</th>
            <th class="th-right">Harga Jual</th>
            <th class="th-right">Margin</th>
            <th>Status Stok</th>
          </tr>
        </thead>
        <tbody>
          {#each filteredSnapshot() as p (p.id)}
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
              <td class="td-right bento-num margin-cell">{p.margin}</td>
              <td>
                <Badge
                  status={p.status}
                  text={p.status === 'out' ? 'Habis' : p.status === 'low' ? `Sisa ${p.stock}` : `${p.stock} porsi`}
                />
              </td>
            </tr>
          {/each}
        </tbody>
      </table>
    </div>

    <div class="bento-mobile-list">
      {#each filteredSnapshot() as p (p.id)}
        <DataListRow title={p.name} meta={`${p.category} · HPP ${formatIDR(p.cogs)} · ${p.margin}`}>
          {#snippet thumbnail()}
            <ProductThumb src={p.imageUrl} alt={p.name} size="md" />
          {/snippet}

          {#snippet trailing()}
            <div class="mobile-price-col">
              <strong class="bento-num mobile-price-val">{formatIDR(p.price)}</strong>
              <Badge
                status={p.status}
                text={p.status === 'out' ? 'Habis' : p.status === 'low' ? `Sisa ${p.stock}` : `${p.stock} porsi`}
              />
            </div>
          {/snippet}
        </DataListRow>
      {/each}
    </div>
  </section>
</div>

<style>
  .overview-wrap {
    display: flex;
    flex-direction: column;
    gap: 1.125rem;
  }

  :global(.overview-top-header) {
    margin-bottom: 0;
  }

  .hero-bento-grid {
    display: grid;
    grid-template-columns: minmax(0, 1fr) minmax(0, 1fr) minmax(0, 1.45fr);
    gap: 1rem;
  }

  .mini-reports-card {
    padding: 1.125rem;
    display: flex;
    flex-direction: column;
    gap: 0.75rem;
  }

  .mini-reports-head {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 0.5rem;
  }

  .mini-reports-title {
    font-size: var(--text-sm);
    font-weight: 700;
    color: var(--ink);
  }

  .mini-reports-link {
    display: inline-flex;
    align-items: center;
    gap: 0.25rem;
    background: none;
    border: none;
    color: var(--brand-forest);
    font-size: var(--text-xs);
    font-weight: 600;
    cursor: pointer;
    padding: 0;
  }

  .mini-tiles-grid {
    display: grid;
    grid-template-columns: repeat(4, minmax(0, 1fr));
    gap: 0.55rem;
    flex: 1;
  }

  .middle-bento-grid {
    display: grid;
    grid-template-columns: minmax(0, 1.35fr) minmax(0, 1fr);
    gap: 1rem;
  }

  .right-rail-stack {
    display: flex;
    flex-direction: column;
    gap: 1rem;
  }

  .contrib-list {
    display: flex;
    flex-direction: column;
    gap: 0.75rem;
  }

  .contrib-row {
    display: grid;
    grid-template-columns: minmax(80px, 100px) 1fr auto;
    align-items: center;
    gap: 0.65rem;
  }

  .contrib-name-col {
    display: inline-flex;
    align-items: center;
    gap: 0.35rem;
    min-width: 0;
  }

  :global(.contrib-store-icon) {
    color: var(--ink-muted);
    flex-shrink: 0;
  }

  .contrib-name {
    font-size: var(--text-sm);
    font-weight: 600;
    color: var(--ink);
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }

  .contrib-pct {
    font-size: var(--text-xs);
    font-weight: 700;
    color: var(--ink-secondary);
    min-width: 34px;
    text-align: right;
  }

  .voucher-list {
    display: flex;
    flex-direction: column;
  }

  .voucher-row {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 0.75rem;
    padding: 0.65rem 0.35rem;
    background: none;
    border: none;
    border-bottom: 1px solid var(--ring);
    text-align: left;
    cursor: pointer;
    transition: background-color var(--motion-fast);
  }

  .voucher-row:last-child {
    border-bottom: none;
    padding-bottom: 0;
  }

  .voucher-row:hover {
    background-color: var(--surface-subtle);
    border-radius: var(--radius-sm);
  }

  .v-left {
    display: flex;
    align-items: center;
    gap: 0.625rem;
    min-width: 0;
    flex: 1;
  }

  .v-text-col {
    display: flex;
    flex-direction: column;
    min-width: 0;
  }

  :global(.v-code-compact) {
    font-size: var(--text-2xs);
    padding: 0.22rem 0.45rem;
    flex-shrink: 0;
  }

  .v-title {
    font-size: var(--text-sm);
    font-weight: 600;
    color: var(--ink);
    line-height: 1.25;
  }

  .v-meta {
    font-size: var(--text-2xs);
    color: var(--ink-muted);
    white-space: nowrap;
  }

  .v-right {
    display: inline-flex;
    align-items: center;
    gap: 0.45rem;
    flex-shrink: 0;
  }

  .v-disc {
    font-size: var(--text-sm);
    color: var(--ink);
  }

  :global(.v-arrow) {
    color: var(--ink-muted);
  }

  .margin-cell {
    color: var(--status-ok-fg);
    font-weight: 700;
  }

  .menu-name-cell {
    display: flex;
    align-items: center;
    gap: 0.65rem;
    min-width: 0;
  }

  .mobile-price-col {
    display: flex;
    flex-direction: column;
    align-items: flex-end;
    gap: 0.25rem;
  }

  .mobile-price-val {
    font-size: var(--text-body);
    color: var(--ink);
  }

  @media (max-width: 1400px) {
    .hero-bento-grid {
      grid-template-columns: repeat(2, minmax(0, 1fr));
    }

    .mini-reports-card {
      grid-column: 1 / -1;
    }
  }

  @media (max-width: 1023px) {
    .middle-bento-grid {
      grid-template-columns: minmax(0, 1fr);
    }
  }

  @media (max-width: 639px) {
    .hero-bento-grid {
      grid-template-columns: minmax(0, 1fr);
      gap: 0.75rem;
    }

    .mini-tiles-grid {
      grid-template-columns: repeat(2, minmax(0, 1fr));
    }
  }
</style>
