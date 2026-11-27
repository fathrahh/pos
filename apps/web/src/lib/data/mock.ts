import type {
  CategoryItem,
  ModifierGroup,
  OutletItem,
  PackageItem,
  ProductItem,
  VoucherItem
} from '../types';

export interface HourlySalesPoint {
  hour: string;
  revenue: number;
  isPeak?: boolean;
}

export const mockCategories: CategoryItem[] = [
  { id: 'cat-01', name: 'Kopi Susu' },
  { id: 'cat-02', name: 'Kopi Hitam' },
  { id: 'cat-03', name: 'Non-Coffee' },
  { id: 'cat-04', name: 'Pastry' }
];

export const mockModifierGroups: ModifierGroup[] = [
  {
    id: 'mod-topping',
    name: 'Topping Minuman',
    isRequired: false,
    minSelect: 0,
    maxSelect: 3,
    options: [
      { id: 'opt-boba', name: 'Boba Brown Sugar', priceDelta: 5000, cogs: 1500, trackStock: true, stock: 64 },
      { id: 'opt-shot', name: 'Extra Espresso Shot', priceDelta: 6000, cogs: 2200, trackStock: false },
      { id: 'opt-jelly', name: 'Grass Jelly', priceDelta: 4000, cogs: 1200, trackStock: true, stock: 42 },
      { id: 'opt-oat', name: 'Upgrade Oat Milk', priceDelta: 8000, cogs: 4500, trackStock: true, stock: 28 }
    ]
  },
  {
    id: 'mod-sugar',
    name: 'Level Gula',
    isRequired: true,
    minSelect: 1,
    maxSelect: 1,
    options: [
      { id: 'opt-sugar-normal', name: 'Normal Sugar', priceDelta: 0, cogs: 0, trackStock: false },
      { id: 'opt-sugar-less', name: 'Less Sugar', priceDelta: 0, cogs: 0, trackStock: false },
      { id: 'opt-sugar-no', name: 'No Sugar', priceDelta: 0, cogs: 0, trackStock: false }
    ]
  },
  {
    id: 'mod-ice',
    name: 'Level Es',
    isRequired: true,
    minSelect: 1,
    maxSelect: 1,
    options: [
      { id: 'opt-ice-normal', name: 'Normal Ice', priceDelta: 0, cogs: 0, trackStock: false },
      { id: 'opt-ice-less', name: 'Less Ice', priceDelta: 0, cogs: 0, trackStock: false },
      { id: 'opt-ice-no', name: 'No Ice', priceDelta: 0, cogs: 0, trackStock: false }
    ]
  },
  {
    id: 'mod-pastry',
    name: 'Ekstra Saus & Butter',
    isRequired: false,
    minSelect: 0,
    maxSelect: 2,
    options: [
      { id: 'opt-cream-cheese', name: 'Cream Cheese Dip', priceDelta: 6000, cogs: 2400, trackStock: true, stock: 18 },
      { id: 'opt-butter', name: 'Salted Butter', priceDelta: 4000, cogs: 1400, trackStock: true, stock: 35 }
    ]
  }
];

export const mockProducts: ProductItem[] = [
  {
    id: 'prd-01',
    sku: 'KPS-ARN',
    unit: 'cup',
    name: 'Signature Aren Latte',
    category: 'Kopi Susu',
    cogs: 8500,
    price: 24000,
    margin: '64.6%',
    stock: 142,
    outletStocks: { 'out-1': 58, 'out-2': 54, 'out-3': 30 },
    variants: [
      { id: 'var-01-r', name: 'Regular (Ice)', sku: 'KPS-ARN-R', cogs: 8500, price: 24000 },
      { id: 'var-01-l', name: 'Large (Ice)', sku: 'KPS-ARN-L', cogs: 11200, price: 30000 },
      { id: 'var-01-h', name: 'Hot', sku: 'KPS-ARN-H', cogs: 8000, price: 24000 }
    ],
    modifierGroupIds: ['mod-topping', 'mod-sugar', 'mod-ice'],
    status: 'active'
  },
  {
    id: 'prd-02',
    sku: 'KPH-CBO',
    unit: 'cup',
    name: 'Cold Brew Oat Milk',
    category: 'Kopi Hitam',
    cogs: 11000,
    price: 32000,
    margin: '65.6%',
    stock: 84,
    outletStocks: { 'out-1': 32, 'out-2': 38, 'out-3': 14 },
    variants: [
      { id: 'var-02-r', name: 'Regular 250ml', sku: 'KPH-CBO-R', cogs: 11000, price: 32000 },
      { id: 'var-02-l', name: 'Botol 500ml', sku: 'KPH-CBO-L', cogs: 20500, price: 58000 }
    ],
    modifierGroupIds: ['mod-topping', 'mod-sugar'],
    status: 'active'
  },
  {
    id: 'prd-03',
    sku: 'PST-CRS',
    unit: 'pcs',
    name: 'Butter Croissant Artisanal',
    category: 'Pastry',
    cogs: 9500,
    price: 22000,
    margin: '56.8%',
    stock: 19,
    outletStocks: { 'out-1': 8, 'out-2': 7, 'out-3': 4 },
    modifierGroupIds: ['mod-pastry'],
    status: 'low'
  },
  {
    id: 'prd-04',
    sku: 'NCF-MTC',
    unit: 'cup',
    name: 'Matcha Kyoto Fusion',
    category: 'Non-Coffee',
    cogs: 12000,
    price: 28000,
    margin: '57.1%',
    stock: 65,
    outletStocks: { 'out-1': 24, 'out-2': 29, 'out-3': 12 },
    variants: [
      { id: 'var-04-r', name: 'Regular', sku: 'NCF-MTC-R', cogs: 12000, price: 28000 },
      { id: 'var-04-l', name: 'Large', sku: 'NCF-MTC-L', cogs: 15500, price: 35000 }
    ],
    modifierGroupIds: ['mod-topping', 'mod-sugar', 'mod-ice'],
    status: 'active'
  },
  {
    id: 'prd-05',
    sku: 'PST-PAC',
    unit: 'pcs',
    name: 'Pain au Chocolat',
    category: 'Pastry',
    cogs: 11500,
    price: 26000,
    margin: '55.8%',
    stock: 0,
    outletStocks: { 'out-1': 0, 'out-2': 0, 'out-3': 0 },
    modifierGroupIds: ['mod-pastry'],
    status: 'out'
  }
];

export const mockVouchers: VoucherItem[] = [
  { code: 'SENINSEGAR', name: 'Diskon 20% Awal Pekan', discount: '20%', minSpend: 50000, usage: '184 / 300', status: 'active' },
  { code: 'BARISTAFAV', name: 'Potongan Flat Rp 10.000', discount: 'Rp 10.000', minSpend: 60000, usage: '92 / 150', status: 'active' },
  { code: 'PAYDAYFEST', name: 'Cashback Gajian Member', discount: '25%', minSpend: 100000, usage: 'Expired', status: 'expired' }
];

export const mockPackages: PackageItem[] = [
  {
    id: 'pkg-01',
    name: 'Paket Sarapan Hemat',
    items: '1x Signature Aren Latte + 1x Butter Croissant Artisanal',
    components: [
      { productId: 'prd-01', qty: 1 },
      { productId: 'prd-03', qty: 1 }
    ],
    cogs: 18000,
    bundlePrice: 38000,
    normalPrice: 46000
  },
  {
    id: 'pkg-02',
    name: 'Work From Cafe Duo',
    items: '2x Cold Brew Oat Milk + 2x Pain au Chocolat',
    components: [
      { productId: 'prd-02', qty: 2 },
      { productId: 'prd-05', qty: 2 }
    ],
    cogs: 45000,
    bundlePrice: 95000,
    normalPrice: 116000
  }
];

export const mockOutlets: OutletItem[] = [
  { id: 'out-1', name: 'Cabang Kemang, Jakarta Selatan', address: 'Jl. Kemang Raya No. 14', registers: 2, todayRev: 7850000 },
  { id: 'out-2', name: 'Cabang Senopati, Jakarta Selatan', address: 'Jl. Senopati No. 88', registers: 3, todayRev: 8120000 },
  { id: 'out-3', name: 'Cabang Riau, Bandung', address: 'Jl. L.L.R.E. Martadinata No. 42', registers: 1, todayRev: 2450000 }
];

export const mockHourlyTraffic: HourlySalesPoint[] = [
  { hour: '09', revenue: 1120000 },
  { hour: '10', revenue: 1640000 },
  { hour: '11', revenue: 1480000 },
  { hour: '12', revenue: 2210000 },
  { hour: '13', revenue: 2050000 },
  { hour: '14', revenue: 2340000 },
  { hour: '15', revenue: 2490000 },
  { hour: '16', revenue: 2740000, isPeak: true },
  { hour: '17', revenue: 1520000 },
  { hour: '18', revenue: 830000 }
];

export function formatIDR(num: number): string {
  return 'Rp ' + num.toLocaleString('id-ID');
}

export function calculateMarginPercent(price: number, cogs: number): string {
  if (price <= 0) return '0.0%';
  const pct = Math.round(((price - cogs) / price) * 1000) / 10;
  return `${pct.toFixed(1)}%`;
}

export function deriveStockStatus(stock: number): 'active' | 'low' | 'out' {
  if (stock <= 0) return 'out';
  if (stock <= 20) return 'low';
  return 'active';
}

export function resolveProductOutletStock(product: ProductItem, selectedOutlet: string): number {
  if (selectedOutlet !== 'all' && product.outletStocks && selectedOutlet in product.outletStocks) {
    return product.outletStocks[selectedOutlet];
  }
  if (product.outletStocks) {
    return Object.values(product.outletStocks).reduce((sum, val) => sum + val, 0);
  }
  return product.stock;
}
