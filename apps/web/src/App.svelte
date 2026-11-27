<script lang="ts">
  import type {
    CategoryItem,
    FlowState,
    ModifierGroup,
    NavSection,
    OutletItem,
    PackageItem,
    ProductItem,
    VoucherItem
  } from './lib/types';
  import {
    mockCategories,
    mockModifierGroups,
    mockProducts,
    mockVouchers,
    mockPackages,
    mockOutlets
  } from './lib/data/mock';
  import { parseRoute, buildPath } from './lib/router';

  import AuthScreen from './lib/components/auth/AuthScreen.svelte';
  import Sidebar from './lib/components/organisms/Sidebar.svelte';
  import Topbar from './lib/components/organisms/Topbar.svelte';
  import OverviewView from './lib/components/dashboard/OverviewView.svelte';
  import ProductsView from './lib/components/dashboard/ProductsView.svelte';
  import ModifiersView from './lib/components/dashboard/ModifiersView.svelte';
  import PackagesView from './lib/components/dashboard/PackagesView.svelte';
  import VouchersView from './lib/components/dashboard/VouchersView.svelte';
  import OutletsView from './lib/components/dashboard/OutletsView.svelte';

  const initial = parseRoute(window.location.pathname, window.location.search);
  let currentStep = $state<FlowState>(initial.step);
  let activeNav = $state<NavSection>(initial.nav);
  let redirectTarget = $state<string | undefined>(initial.redirectUrl);
  let selectedOutlet = $state('all');
  let mobileNavOpen = $state(false);
  let sidebarCollapsed = $state(false);
  let globalSearch = $state('');

  let categories = $state<CategoryItem[]>([...mockCategories]);
  let modifierGroups = $state<ModifierGroup[]>([...mockModifierGroups]);
  let products = $state<ProductItem[]>([...mockProducts]);
  let vouchers = $state<VoucherItem[]>([...mockVouchers]);
  let packages = $state<PackageItem[]>([...mockPackages]);
  let outlets = $state<OutletItem[]>([...mockOutlets]);

  function navigate(step: FlowState, nav: NavSection = 'overview', redirect?: string) {
    currentStep = step;
    activeNav = nav;
    redirectTarget = redirect;

    const url = buildPath(step, nav, redirect);
    const currentFullUrl = window.location.pathname + window.location.search;
    if (currentFullUrl !== url) {
      window.history.pushState({ step, nav, redirect }, '', url);
    }
  }

  function handleLoginSuccess() {
    if (redirectTarget) {
      const target = parseRoute(redirectTarget);
      navigate(target.step, target.nav);
    } else {
      navigate('DASHBOARD', 'overview');
    }
  }

  function handleLogout() {
    const currentDashboardPath = buildPath('DASHBOARD', activeNav);
    navigate('LOGIN', 'overview', currentDashboardPath);
  }

  function onPopState() {
    const route = parseRoute(window.location.pathname, window.location.search);
    currentStep = route.step;
    activeNav = route.nav;
    redirectTarget = route.redirectUrl;
  }

  function handleSaveProduct(item: ProductItem) {
    const idx = products.findIndex((p) => p.id === item.id);
    if (idx >= 0) {
      products[idx] = item;
    } else {
      products = [item, ...products];
    }
  }

  function handleAddCategory(name: string): CategoryItem | null {
    const clean = name.trim();
    if (!clean) return null;
    const existing = categories.find((c) => c.name.toLowerCase() === clean.toLowerCase());
    if (existing) return existing;
    const created: CategoryItem = {
      id: `cat-${Date.now().toString(36)}`,
      name: clean
    };
    categories = [...categories, created];
    return created;
  }

  function handleSaveModifierGroup(group: ModifierGroup, assignedProductIds: string[]) {
    const idx = modifierGroups.findIndex((g) => g.id === group.id);
    if (idx >= 0) {
      modifierGroups[idx] = group;
    } else {
      modifierGroups = [group, ...modifierGroups];
    }

    products = products.map((p) => {
      const current = p.modifierGroupIds ?? [];
      const shouldHave = assignedProductIds.includes(p.id);
      const hasNow = current.includes(group.id);
      if (shouldHave && !hasNow) {
        return { ...p, modifierGroupIds: [...current, group.id] };
      }
      if (!shouldHave && hasNow) {
        return { ...p, modifierGroupIds: current.filter((id) => id !== group.id) };
      }
      return p;
    });
  }

  function handleSavePackage(pkg: PackageItem) {
    const idx = packages.findIndex((p) => p.id === pkg.id);
    if (idx >= 0) {
      packages[idx] = pkg;
    } else {
      packages = [pkg, ...packages];
    }
  }

  function handleSaveVoucher(v: VoucherItem) {
    const idx = vouchers.findIndex((item) => item.code === v.code);
    if (idx >= 0) {
      vouchers[idx] = v;
    } else {
      vouchers = [v, ...vouchers];
    }
  }

  function handleToggleVoucher(code: string) {
    vouchers = vouchers.map((v) =>
      v.code === code
        ? { ...v, status: v.status === 'active' ? 'expired' : 'active' }
        : v
    );
  }

  function handleAddOutlet(outlet: OutletItem) {
    outlets = [...outlets, outlet];
  }
</script>

<svelte:window onpopstate={onPopState} />

<div class="app-viewport">
  {#if currentStep === 'LOGIN'}
    <AuthScreen onLoginSuccess={handleLoginSuccess} />
  {:else if currentStep === 'DASHBOARD'}
    <div class="dash-shell">
      <Sidebar
        {activeNav}
        bind:mobileOpen={mobileNavOpen}
        bind:collapsed={sidebarCollapsed}
        onSelectNav={(nav) => {
          mobileNavOpen = false;
          navigate('DASHBOARD', nav);
        }}
        onLogout={handleLogout}
      />

      <main class="dash-main">
        <Topbar
          {activeNav}
          bind:selectedOutlet
          bind:globalSearch
          {outlets}
          onOpenMobileNav={() => (mobileNavOpen = true)}
          onLogout={handleLogout}
        />

        <div class="dash-body">
          {#if activeNav === 'overview'}
            <OverviewView
              {products}
              {vouchers}
              {outlets}
              {selectedOutlet}
              {globalSearch}
              onNavigate={(section) => navigate('DASHBOARD', section)}
            />
          {:else if activeNav === 'products'}
            <ProductsView
              {products}
              {categories}
              {modifierGroups}
              {outlets}
              {selectedOutlet}
              onSaveProduct={handleSaveProduct}
              onAddCategory={handleAddCategory}
            />
          {:else if activeNav === 'modifiers'}
            <ModifiersView
              {modifierGroups}
              {products}
              onSaveModifierGroup={handleSaveModifierGroup}
            />
          {:else if activeNav === 'packages'}
            <PackagesView {packages} {products} onSavePackage={handleSavePackage} />
          {:else if activeNav === 'vouchers'}
            <VouchersView
              {vouchers}
              onSaveVoucher={handleSaveVoucher}
              onToggleStatus={handleToggleVoucher}
            />
          {:else if activeNav === 'outlets'}
            <OutletsView {outlets} onAddOutlet={handleAddOutlet} />
          {/if}
        </div>
      </main>
    </div>
  {/if}
</div>

<style>
  .app-viewport {
    width: 100%;
    min-height: 100dvh;
    display: flex;
    background-color: transparent;
  }

  .dash-shell {
    display: flex;
    width: 100%;
    min-height: 100dvh;
  }

  .dash-main {
    flex: 1;
    min-width: 0;
    display: flex;
    flex-direction: column;
  }

  .dash-body {
    width: 100%;
    max-width: 1360px;
    margin: 0 auto;
    padding: 1.5rem 1.75rem 2.75rem;
    display: flex;
    flex-direction: column;
    gap: 1.25rem;
  }

  @media (max-width: 959px) {
    .dash-body {
      padding: 0.95rem 1rem 2.5rem;
      gap: 0.9rem;
    }
  }
</style>
