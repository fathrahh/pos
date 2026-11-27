<script lang="ts">
  import type { NavSection } from '../../types';
  import { Drawer } from 'vaul-svelte';
  import {
    Home,
    ShoppingBag,
    Package,
    SlidersHorizontal,
    Layers,
    Ticket,
    Store,
    Coffee,
    ChevronUp,
    ChevronDown,
    ChevronsLeft,
    ChevronsRight,
    LogOut,
    X
  } from '@lucide/svelte';

  let {
    activeNav,
    mobileOpen = $bindable(false),
    collapsed = $bindable(false),
    onSelectNav,
    onLogout
  }: {
    activeNav: NavSection;
    mobileOpen: boolean;
    collapsed: boolean;
    onSelectNav: (nav: NavSection) => void;
    onLogout: () => void;
  } = $props();

  let catalogOpen = $state(true);

  $effect(() => {
    if (activeNav === 'products' || activeNav === 'modifiers' || activeNav === 'packages') {
      catalogOpen = true;
    }
  });

  function handleSelect(nav: NavSection) {
    onSelectNav(nav);
    mobileOpen = false;
  }
</script>

{#snippet navList(isCompact: boolean)}
  <nav class="rail-nav" aria-label="Menu Backoffice">
    <button
      type="button"
      class="rail-item"
      class:active={activeNav === 'overview'}
      class:compact={isCompact}
      onclick={() => handleSelect('overview')}
      title={isCompact ? 'Overview' : undefined}
    >
      <span class="rail-icon" aria-hidden="true">
        <Home size={18} strokeWidth={activeNav === 'overview' ? 2.1 : 1.85} />
      </span>
      {#if !isCompact}
        <span class="rail-label">Overview</span>
      {/if}
    </button>

    {#if isCompact}
      <button
        type="button"
        class="rail-item compact"
        class:active={activeNav === 'products'}
        onclick={() => handleSelect('products')}
        title="Produk & HPP"
      >
        <span class="rail-icon" aria-hidden="true">
          <Package size={18} strokeWidth={activeNav === 'products' ? 2.1 : 1.85} />
        </span>
      </button>

      <button
        type="button"
        class="rail-item compact"
        class:active={activeNav === 'modifiers'}
        onclick={() => handleSelect('modifiers')}
        title="Topping & Modifier"
      >
        <span class="rail-icon" aria-hidden="true">
          <SlidersHorizontal size={18} strokeWidth={activeNav === 'modifiers' ? 2.1 : 1.85} />
        </span>
      </button>

      <button
        type="button"
        class="rail-item compact"
        class:active={activeNav === 'packages'}
        onclick={() => handleSelect('packages')}
        title="Paket & Bundle"
      >
        <span class="rail-icon" aria-hidden="true">
          <Layers size={18} strokeWidth={activeNav === 'packages' ? 2.1 : 1.85} />
        </span>
      </button>
    {:else}
      <div class="rail-group">
        <button
          type="button"
          class="rail-item rail-group-trigger"
          aria-expanded={catalogOpen}
          onclick={() => (catalogOpen = !catalogOpen)}
        >
          <span class="rail-icon" aria-hidden="true">
            <ShoppingBag size={18} strokeWidth={1.85} />
          </span>
          <span class="rail-label">Katalog</span>
          <span class="rail-chevron" aria-hidden="true">
            {#if catalogOpen}
              <ChevronUp size={15} strokeWidth={2} />
            {:else}
              <ChevronDown size={15} strokeWidth={2} />
            {/if}
          </span>
        </button>

        {#if catalogOpen}
          <div class="rail-sublist">
            <button
              type="button"
              class="rail-item rail-subitem"
              class:active={activeNav === 'products'}
              onclick={() => handleSelect('products')}
            >
              <span class="rail-icon" aria-hidden="true">
                <Package size={16} strokeWidth={activeNav === 'products' ? 2.1 : 1.8} />
              </span>
              <span class="rail-label">Produk &amp; HPP</span>
            </button>

            <button
              type="button"
              class="rail-item rail-subitem"
              class:active={activeNav === 'modifiers'}
              onclick={() => handleSelect('modifiers')}
            >
              <span class="rail-icon" aria-hidden="true">
                <SlidersHorizontal size={16} strokeWidth={activeNav === 'modifiers' ? 2.1 : 1.8} />
              </span>
              <span class="rail-label">Topping &amp; Modifier</span>
            </button>

            <button
              type="button"
              class="rail-item rail-subitem"
              class:active={activeNav === 'packages'}
              onclick={() => handleSelect('packages')}
            >
              <span class="rail-icon" aria-hidden="true">
                <Layers size={16} strokeWidth={activeNav === 'packages' ? 2.1 : 1.8} />
              </span>
              <span class="rail-label">Paket &amp; Bundle</span>
            </button>
          </div>
        {/if}
      </div>
    {/if}

    <button
      type="button"
      class="rail-item"
      class:active={activeNav === 'vouchers'}
      class:compact={isCompact}
      onclick={() => handleSelect('vouchers')}
      title={isCompact ? 'Voucher' : undefined}
    >
      <span class="rail-icon" aria-hidden="true">
        <Ticket size={18} strokeWidth={activeNav === 'vouchers' ? 2.1 : 1.85} />
      </span>
      {#if !isCompact}
        <span class="rail-label">Voucher</span>
      {/if}
    </button>

    <button
      type="button"
      class="rail-item"
      class:active={activeNav === 'outlets'}
      class:compact={isCompact}
      onclick={() => handleSelect('outlets')}
      title={isCompact ? 'Cabang' : undefined}
    >
      <span class="rail-icon" aria-hidden="true">
        <Store size={18} strokeWidth={activeNav === 'outlets' ? 2.1 : 1.85} />
      </span>
      {#if !isCompact}
        <span class="rail-label">Cabang</span>
      {/if}
    </button>
  </nav>
{/snippet}

{#snippet workspaceFooter(isCompact: boolean)}
  <div class="rail-footer">
    <button
      type="button"
      class="rail-logout-btn"
      class:compact={isCompact}
      onclick={() => {
        mobileOpen = false;
        onLogout();
      }}
      title={isCompact ? 'Keluar Akun' : undefined}
    >
      <LogOut size={17} strokeWidth={1.85} />
      {#if !isCompact}
        <span>Keluar Akun</span>
      {/if}
    </button>
  </div>
{/snippet}

<!-- Desktop Wise Clean Sidebar -->
<aside class="desktop-sidebar" class:is-collapsed={collapsed} aria-label="Navigasi Utama">
  <div class="rail-brand-row" class:compact={collapsed}>
    <div class="brand-lockup">
      <span class="brand-mark" aria-hidden="true">
        <Coffee size={20} strokeWidth={2.3} />
      </span>
      {#if !collapsed}
        <span class="brand-name bento-display">Kopi Nusantara</span>
      {/if}
    </div>

    <button
      type="button"
      class="collapse-toggle"
      onclick={() => (collapsed = !collapsed)}
      aria-label={collapsed ? 'Lebarkan sidebar' : 'Ciutkan sidebar'}
      title={collapsed ? 'Lebarkan sidebar' : 'Ciutkan sidebar'}
    >
      {#if collapsed}
        <ChevronsRight size={15} strokeWidth={2} />
      {:else}
        <ChevronsLeft size={15} strokeWidth={2} />
      {/if}
    </button>
  </div>

  {@render navList(collapsed)}
  {@render workspaceFooter(collapsed)}
</aside>

<!-- Mobile Navigation Drawer Powered by vaul-svelte -->
<Drawer.Root bind:open={mobileOpen} direction="left">
  <Drawer.Portal>
    <Drawer.Overlay class="vaul-overlay" />
    <Drawer.Content class="vaul-nav-drawer">
      <div class="mobile-drawer-head">
        <div class="brand-lockup">
          <span class="brand-mark" aria-hidden="true">
            <Coffee size={20} strokeWidth={2.3} />
          </span>
          <Drawer.Title class="brand-name bento-display">Kopi Nusantara</Drawer.Title>
        </div>
        <Drawer.Close class="drawer-close-btn" aria-label="Tutup navigasi">
          <X size={16} strokeWidth={2} />
        </Drawer.Close>
      </div>

      {@render navList(false)}
      {@render workspaceFooter(false)}
    </Drawer.Content>
  </Drawer.Portal>
</Drawer.Root>

<style>
  .desktop-sidebar {
    width: 248px;
    height: 100dvh;
    position: sticky;
    top: 0;
    background-color: var(--surface);
    border-right: 1px solid var(--ring);
    display: flex;
    flex-direction: column;
    padding: 1.6rem 1.05rem 1.25rem;
    flex-shrink: 0;
    transition: width var(--motion-base);
  }

  .desktop-sidebar.is-collapsed {
    width: 76px;
    padding: 1.6rem 0.65rem 1.25rem;
  }

  .rail-brand-row {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 0.5rem;
    padding: 0 0.55rem 1.65rem;
  }

  .rail-brand-row.compact {
    flex-direction: column;
    padding: 0 0 1.4rem;
    gap: 0.65rem;
  }

  .brand-lockup {
    display: inline-flex;
    align-items: center;
    gap: 0.55rem;
    min-width: 0;
  }

  .brand-mark {
    color: var(--brand-forest);
    display: inline-flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
  }

  :global(.brand-name) {
    margin: 0;
    font-size: 1.025rem;
    font-weight: 800;
    letter-spacing: -0.025em;
    color: var(--brand-forest);
    line-height: 1.1;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }

  .collapse-toggle {
    width: 28px;
    height: 28px;
    border-radius: var(--radius-pill);
    border: none;
    background: transparent;
    color: var(--ink-muted);
    display: inline-flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    flex-shrink: 0;
    transition: background-color var(--motion-fast), color var(--motion-fast);
  }

  .collapse-toggle:hover {
    background-color: var(--surface-hover);
    color: var(--ink);
  }

  .rail-nav {
    display: flex;
    flex-direction: column;
    gap: 0.3rem;
  }

  .rail-group {
    display: flex;
    flex-direction: column;
    gap: 0.2rem;
  }

  .rail-sublist {
    display: flex;
    flex-direction: column;
    gap: 0.2rem;
    margin-top: 0.05rem;
  }

  .rail-item {
    display: flex;
    align-items: center;
    gap: 0.85rem;
    width: 100%;
    min-height: 44px;
    padding: 0.55rem 1rem;
    border-radius: var(--radius-pill);
    border: none;
    background: transparent;
    color: var(--ink-secondary);
    font-size: var(--text-body);
    font-weight: 500;
    text-align: left;
    cursor: pointer;
    transition: background-color var(--motion-fast), color var(--motion-fast);
  }

  .rail-item.compact {
    justify-content: center;
    padding: 0.6rem;
  }

  .rail-item:hover {
    background-color: var(--surface-subtle);
    color: var(--ink);
  }

  .rail-item.active {
    background-color: var(--surface-hover);
    color: var(--brand-forest);
    font-weight: 600;
  }

  .rail-subitem {
    min-height: 40px;
    padding: 0.45rem 1rem 0.45rem 2.15rem;
    font-size: var(--text-sm);
    gap: 0.7rem;
  }

  .rail-icon {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
    color: currentColor;
  }

  .rail-label {
    flex: 1;
    min-width: 0;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }

  .rail-chevron {
    display: inline-flex;
    align-items: center;
    color: var(--ink-muted);
    flex-shrink: 0;
  }

  .rail-footer {
    margin-top: auto;
    display: flex;
    flex-direction: column;
    padding-top: 0.75rem;
  }

  .rail-logout-btn {
    display: flex;
    align-items: center;
    gap: 0.85rem;
    width: 100%;
    min-height: 42px;
    padding: 0.55rem 1rem;
    border-radius: var(--radius-pill);
    border: none;
    background: transparent;
    color: var(--ink-muted);
    font-size: var(--text-sm);
    font-weight: 500;
    cursor: pointer;
    transition: background-color var(--motion-fast), color var(--motion-fast);
  }

  .rail-logout-btn.compact {
    justify-content: center;
    padding: 0.55rem;
  }

  .rail-logout-btn:hover {
    background-color: var(--surface-hover);
    color: var(--ink);
  }

  .mobile-drawer-head {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 0.75rem;
    padding: 0.35rem 0.45rem 1.4rem;
  }

  :global(.drawer-close-btn) {
    width: 34px;
    height: 34px;
    border-radius: var(--radius-pill);
    border: 1px solid var(--ring);
    background-color: var(--surface-subtle);
    color: var(--ink-secondary);
    display: inline-flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    flex-shrink: 0;
    transition: background-color var(--motion-fast), color var(--motion-fast);
  }

  :global(.drawer-close-btn:hover) {
    background-color: var(--surface-hover);
    color: var(--ink);
  }

  @media (max-width: 959px) {
    .desktop-sidebar {
      display: none;
    }
  }
</style>
