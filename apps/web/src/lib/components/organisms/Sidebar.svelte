<script lang="ts">
  import type { NavSection } from '../../types';
  import { Drawer } from 'vaul-svelte';
  import {
    LayoutGrid,
    ShoppingBag,
    Layers,
    Ticket,
    Store,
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

  const navItems: Array<{
    id: NavSection;
    label: string;
  }> = [
    { id: 'overview', label: 'Overview & Finansial' },
    { id: 'products', label: 'Produk & HPP' },
    { id: 'packages', label: 'Paket & Bundle' },
    { id: 'vouchers', label: 'Voucher Diskon' },
    { id: 'outlets', label: 'Manajemen Cabang' }
  ];

  function handleSelect(nav: NavSection) {
    onSelectNav(nav);
    mobileOpen = false;
  }
</script>

{#snippet navIcon(id: NavSection)}
  {#if id === 'overview'}
    <LayoutGrid size={17} strokeWidth={1.9} />
  {:else if id === 'products'}
    <ShoppingBag size={17} strokeWidth={1.9} />
  {:else if id === 'packages'}
    <Layers size={17} strokeWidth={1.9} />
  {:else if id === 'vouchers'}
    <Ticket size={17} strokeWidth={1.9} />
  {:else}
    <Store size={17} strokeWidth={1.9} />
  {/if}
{/snippet}

{#snippet navList(isCompact: boolean)}
  <nav class="rail-nav" aria-label="Menu Backoffice">
    {#each navItems as item (item.id)}
      <button
        type="button"
        class="rail-item"
        class:active={activeNav === item.id}
        class:compact={isCompact}
        onclick={() => handleSelect(item.id)}
        title={isCompact ? item.label : undefined}
      >
        <span class="rail-icon" aria-hidden="true">
          {@render navIcon(item.id)}
        </span>
        {#if !isCompact}
          <span class="rail-label">{item.label}</span>
        {/if}
      </button>
    {/each}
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
      <LogOut size={16} strokeWidth={1.9} />
      {#if !isCompact}
        <span>Keluar Akun</span>
      {/if}
    </button>
  </div>
{/snippet}

<!-- Desktop Collapsible Rail -->
<aside class="desktop-sidebar" class:is-collapsed={collapsed} aria-label="Navigasi Utama">
  <div class="rail-brand-row" class:compact={collapsed}>
    <div class="owner-pill">
      <div class="owner-avatar bento-display" aria-hidden="true">KN</div>
      {#if !collapsed}
        <div class="owner-meta">
          <span class="brand-name bento-display">Kopi Nusantara</span>
          <span class="brand-role">Budi Santoso • Owner</span>
        </div>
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
        <ChevronsRight size={16} strokeWidth={2} />
      {:else}
        <ChevronsLeft size={16} strokeWidth={2} />
      {/if}
    </button>
  </div>

  {#if !collapsed}
    <div class="rail-section-title">Menu Utama</div>
  {/if}

  {@render navList(collapsed)}
  {@render workspaceFooter(collapsed)}
</aside>

<!-- Mobile Navigation Drawer Powered by vaul-svelte -->
<Drawer.Root bind:open={mobileOpen} direction="left">
  <Drawer.Portal>
    <Drawer.Overlay class="vaul-overlay" />
    <Drawer.Content class="vaul-nav-drawer">
      <div class="mobile-drawer-head">
        <div class="owner-pill">
          <div class="owner-avatar bento-display" aria-hidden="true">KN</div>
          <div class="owner-meta">
            <Drawer.Title class="brand-name bento-display">Kopi Nusantara</Drawer.Title>
            <Drawer.Description class="brand-role">Backoffice • Tenant Owner</Drawer.Description>
          </div>
        </div>
        <Drawer.Close class="drawer-close-btn" aria-label="Tutup navigasi">
          <X size={16} strokeWidth={2} />
        </Drawer.Close>
      </div>

      <div class="rail-section-title">Navigasi Backoffice</div>
      {@render navList(false)}
      {@render workspaceFooter(false)}
    </Drawer.Content>
  </Drawer.Portal>
</Drawer.Root>

<style>
  .desktop-sidebar {
    width: 244px;
    height: 100dvh;
    position: sticky;
    top: 0;
    background-color: var(--surface);
    border-right: 1px solid var(--ring);
    display: flex;
    flex-direction: column;
    padding: 1.125rem 0.875rem;
    flex-shrink: 0;
    transition: width var(--motion-base);
  }

  .desktop-sidebar.is-collapsed {
    width: 78px;
    padding: 1.125rem 0.625rem;
  }

  .rail-brand-row {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 0.5rem;
    padding-bottom: 1rem;
    margin-bottom: 0.75rem;
    border-bottom: 1px solid var(--ring);
  }

  .rail-brand-row.compact {
    flex-direction: column;
    gap: 0.625rem;
  }

  .owner-pill {
    display: flex;
    align-items: center;
    gap: 0.625rem;
    min-width: 0;
  }

  .owner-avatar {
    width: 34px;
    height: 34px;
    border-radius: 10px;
    background-color: var(--brand-forest);
    color: var(--brand-bright);
    font-weight: 700;
    font-size: var(--text-sm);
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
  }

  .owner-meta {
    display: flex;
    flex-direction: column;
    min-width: 0;
  }

  :global(.brand-name) {
    margin: 0;
    font-size: var(--text-body);
    font-weight: 700;
    color: var(--ink);
    line-height: 1.2;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }

  :global(.brand-role) {
    margin: 0;
    font-size: var(--text-2xs);
    color: var(--ink-muted);
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }

  .collapse-toggle {
    width: 28px;
    height: 28px;
    border-radius: var(--radius-sm);
    border: 1px solid var(--ring);
    background-color: var(--surface);
    color: var(--ink-muted);
    display: inline-flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    flex-shrink: 0;
    transition: background-color var(--motion-fast), color var(--motion-fast);
  }

  .collapse-toggle:hover {
    background-color: var(--surface-subtle);
    color: var(--ink);
  }

  .rail-section-title {
    font-size: var(--text-2xs);
    font-weight: 600;
    color: var(--ink-muted);
    padding: 0 0.5rem 0.5rem;
    letter-spacing: 0.02em;
  }

  .rail-nav {
    display: flex;
    flex-direction: column;
    gap: 0.25rem;
  }

  .rail-item {
    display: flex;
    align-items: center;
    gap: 0.7rem;
    width: 100%;
    padding: 0.6rem 0.75rem;
    border-radius: var(--radius-md);
    border: none;
    background: transparent;
    color: var(--ink-secondary);
    font-size: var(--text-sm);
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
    background-color: var(--brand-tint);
    color: var(--brand-forest);
    font-weight: 600;
  }

  .rail-icon {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
    color: currentColor;
  }

  .rail-label {
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }

  .rail-footer {
    margin-top: auto;
    display: flex;
    flex-direction: column;
    padding-top: 1rem;
    border-top: 1px solid var(--ring);
  }

  .rail-logout-btn {
    display: flex;
    align-items: center;
    gap: 0.65rem;
    width: 100%;
    padding: 0.55rem 0.75rem;
    border-radius: var(--radius-md);
    border: none;
    background: transparent;
    color: var(--ink-secondary);
    font-size: var(--text-sm);
    font-weight: 600;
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
    padding-bottom: 1rem;
    margin-bottom: 0.875rem;
    border-bottom: 1px solid var(--ring);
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
