<script lang="ts">
  import type { NavSection, OutletItem } from '../../types';
  import SearchInput from '../molecules/SearchInput.svelte';
  import { Menu, ChevronDown, LogOut, Store } from '@lucide/svelte';

  const navLabels: Record<NavSection, string> = {
    overview: 'Overview',
    products: 'Produk & HPP',
    modifiers: 'Topping & Modifier',
    packages: 'Paket',
    vouchers: 'Voucher',
    outlets: 'Cabang'
  };

  let {
    activeNav,
    selectedOutlet = $bindable(),
    globalSearch = $bindable(''),
    outlets,
    onOpenMobileNav,
    onLogout
  }: {
    activeNav: NavSection;
    selectedOutlet: string;
    globalSearch?: string;
    outlets: OutletItem[];
    onOpenMobileNav: () => void;
    onLogout: () => void;
  } = $props();
</script>

<header class="bento-topbar">
  <div class="topbar-left">
    <div class="topbar-nav-group">
      <button
        type="button"
        class="mobile-menu-btn"
        onclick={onOpenMobileNav}
        aria-label="Buka menu navigasi"
      >
        <Menu size={18} strokeWidth={2} />
      </button>

      <span class="mobile-nav-label bento-display">{navLabels[activeNav]}</span>
    </div>

    <div class="branch-picker-shell">
      <Store size={14} strokeWidth={2} class="branch-icon" />
      <select
        id="outlet-select"
        bind:value={selectedOutlet}
        class="branch-select"
        aria-label="Pilih cabang aktif"
      >
        <option value="all">Semua Cabang ({outlets.length})</option>
        {#each outlets as out (out.id)}
          <option value={out.id}>{out.name}</option>
        {/each}
      </select>
      <ChevronDown size={14} strokeWidth={2.2} class="branch-chevron" />
    </div>
  </div>

  <div class="topbar-center">
    <SearchInput
      bind:value={globalSearch}
      surface="solid"
      placeholder="Cari menu, HPP, atau voucher..."
      ariaLabel="Pencarian cepat dashboard"
    />
  </div>

  <div class="topbar-right">
    <div class="owner-status-pill" title="Budi Santoso (Tenant Owner)">
      <span class="status-pulse" aria-hidden="true"></span>
      <span class="owner-chip-label">Budi S. • Owner</span>
    </div>

    <button
      type="button"
      class="topbar-circle-btn"
      onclick={onLogout}
      aria-label="Keluar Akun"
      title="Keluar Akun"
    >
      <LogOut size={16} strokeWidth={1.9} />
    </button>
  </div>
</header>

<style>
  .bento-topbar {
    min-height: 64px;
    position: sticky;
    top: 0;
    z-index: 30;
    background-color: var(--surface-glass);
    backdrop-filter: blur(12px);
    -webkit-backdrop-filter: blur(12px);
    border-bottom: 1px solid var(--ring);
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 0.75rem;
    padding: 0.625rem 1.75rem;
  }

  .topbar-left {
    display: flex;
    align-items: center;
    gap: 0.5rem;
    min-width: 0;
  }

  .topbar-nav-group {
    display: none;
    align-items: center;
    gap: 0.55rem;
    min-width: 0;
  }

  .mobile-menu-btn {
    display: none;
    width: 36px;
    height: 36px;
    border-radius: var(--radius-md);
    border: 1px solid var(--ring);
    background-color: var(--surface);
    color: var(--ink);
    align-items: center;
    justify-content: center;
    cursor: pointer;
    flex-shrink: 0;
    box-shadow: var(--shadow-subtle);
  }

  .mobile-nav-label {
    display: none;
    font-size: var(--text-body);
    font-weight: 700;
    color: var(--ink);
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }

  .branch-picker-shell {
    position: relative;
    display: inline-flex;
    align-items: center;
    min-width: 0;
    max-width: 100%;
  }

  :global(.branch-icon) {
    position: absolute;
    left: 0.8rem;
    color: var(--ink-secondary);
    pointer-events: none;
  }

  .branch-select {
    appearance: none;
    -webkit-appearance: none;
    min-height: 38px;
    padding: 0.42rem 2rem 0.42rem 2.15rem;
    border: 1px solid var(--ring);
    border-radius: var(--radius-md);
    background-color: var(--surface);
    color: var(--ink);
    font-size: var(--text-sm);
    font-weight: 600;
    cursor: pointer;
    max-width: 260px;
    text-overflow: ellipsis;
    overflow: hidden;
    white-space: nowrap;
    box-shadow: var(--shadow-subtle);
  }

  .branch-select:hover {
    background-color: var(--surface-subtle);
  }

  :global(.branch-chevron) {
    position: absolute;
    right: 0.75rem;
    pointer-events: none;
    color: var(--ink-muted);
  }

  .topbar-center {
    flex: 1;
    max-width: 360px;
    margin: 0 auto;
  }

  .topbar-right {
    display: flex;
    align-items: center;
    gap: 0.5rem;
    flex-shrink: 0;
  }

  .owner-status-pill {
    display: inline-flex;
    align-items: center;
    gap: 0.45rem;
    padding: 0.42rem 0.875rem;
    border-radius: var(--radius-pill);
    background-color: var(--surface);
    border: 1px solid var(--ring);
    font-size: var(--text-xs);
    font-weight: 600;
    color: var(--ink);
    box-shadow: var(--shadow-subtle);
  }

  .status-pulse {
    width: 7px;
    height: 7px;
    border-radius: 50%;
    background-color: var(--status-ok-fg);
    box-shadow: 0 0 0 3px var(--status-ok-bg);
  }

  .topbar-circle-btn {
    width: 38px;
    height: 38px;
    border-radius: var(--radius-pill);
    border: 1px solid var(--ring);
    background-color: var(--surface);
    color: var(--ink-secondary);
    display: inline-flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    box-shadow: var(--shadow-subtle);
    transition: background-color var(--motion-fast), color var(--motion-fast);
  }

  .topbar-circle-btn:hover {
    background-color: var(--surface-hover);
    color: var(--ink);
  }

  @media (max-width: 959px) {
    .bento-topbar {
      padding: 0.55rem 1rem;
    }

    .topbar-left {
      flex: 1;
      justify-content: space-between;
    }

    .topbar-nav-group {
      display: inline-flex;
    }

    .mobile-menu-btn {
      display: inline-flex;
    }

    .mobile-nav-label {
      display: inline-block;
    }

    .topbar-center,
    .topbar-right,
    .owner-status-pill,
    .topbar-circle-btn {
      display: none;
    }

    .branch-select {
      min-height: 36px;
      padding: 0.35rem 1.85rem 0.35rem 2rem;
      max-width: 175px;
      font-size: var(--text-xs);
    }
  }
</style>
