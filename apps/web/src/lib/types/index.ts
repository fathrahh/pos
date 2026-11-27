export type FlowState = 'LOGIN' | 'DASHBOARD';

export type NavSection = 'overview' | 'products' | 'modifiers' | 'packages' | 'vouchers' | 'outlets';

export interface CategoryItem {
  id: string;
  name: string;
}

export interface ProductVariant {
  id: string;
  name: string;
  sku: string;
  cogs: number;
  price: number;
}

export interface ProductItem {
  id: string;
  sku?: string;
  unit?: string;
  name: string;
  category: string;
  cogs: number;
  price: number;
  margin: string;
  stock: number;
  outletStocks?: Record<string, number>;
  variants?: ProductVariant[];
  modifierGroupIds?: string[];
  status: 'active' | 'low' | 'out';
  imageUrl?: string;
}

export interface ModifierOption {
  id: string;
  name: string;
  priceDelta: number;
  cogs: number;
  trackStock: boolean;
  stock?: number;
}

export interface ModifierGroup {
  id: string;
  name: string;
  isRequired: boolean;
  minSelect: number;
  maxSelect: number;
  options: ModifierOption[];
}

export interface VoucherItem {
  code: string;
  name: string;
  discount: string;
  minSpend: number;
  usage: string;
  status: 'active' | 'expired';
}

export interface PackageComponentItem {
  productId: string;
  qty: number;
}

export interface PackageItem {
  id: string;
  name: string;
  items: string;
  components?: PackageComponentItem[];
  cogs: number;
  bundlePrice: number;
  normalPrice: number;
}

export interface OutletItem {
  id: string;
  name: string;
  address: string;
  registers: number;
  todayRev: number;
}
