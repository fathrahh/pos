# DESIGN.md — Wise Editorial Bento (SaaS POS Backoffice)

Design system specification for the **SaaS POS Backoffice Dashboard** (`apps/web/`), combining **structured Bento grids** with **Wise Fintech Clarity**: flat monochrome surfaces, clean architectural typography, a disciplined single brand accent family (Wise Forest `#163300` & Wise Bright Green `#9FE870`), zero gradients, and gesture-driven `vaul-svelte` drawers.

---

## 1. Visual Theme, Hierarchy & Anti-AI-Slop Rules

Every screen maintains strict **3-tier visual hierarchy** without decorative clutter:
1. **Tier 1 — Primary Financial Anchor:** One primary KPI focal card (`--surface-forest` background, `--ink-on-dark` figures, `--brand-bright` positive delta badge) establishes clear top-left eye entry.
2. **Tier 2 — Structured Bento Workspaces:** Supporting metrics, charts, and data containers sit on crisp pure white `--surface` cards with `1px solid var(--ring)` outlines over a calm `#F2F5F2` stone-mist `--canvas`. Nested inset summary tiles use `--surface-subtle`.
3. **Tier 3 — Restrained Semantic Signals:** Status indicators appear only on meaningful operational states (`ok`, `warn`, `danger`, `neutral`), never on navigation icons or decorative badges.

### Mandatory Guardrails
- **100% CSS Variable Rule:** Every color property (`color`, `background-color`, `border-color`, `stroke`, `fill`, shadows, overlays) outside `:root` in `apps/web/src/app.css` MUST reference a CSS custom property (`var(--...)`). Hardcoded `#hex`, `rgb()`, or `rgba()` literals in Svelte components or non-`:root` CSS rules are strictly forbidden.
- **Zero Gradients:** `linear-gradient` and `radial-gradient` are banned across backgrounds, cards, progress bars, avatars, and buttons.
- **Anti-AI-Slop Standards:**
  - Never use decorative sparkle icons (`<Sparkles>`) anywhere in the UI.
  - Never add marketing/upsell promo cards or decorative status callout boxes inside sidebars or login panels.
  - Never assign per-item rainbow icon backgrounds in navigation menus; inactive icons use `--ink-secondary`, active pill uses `--brand-forest` on `--surface-hover` (`--radius-pill`).
  - Never highlight words in `<h1>` headings with colored marker spans.
  - Never introduce purple/lavender pills for promo codes or categories; promo codes use neutral stone `--surface-subtle` with `1px solid var(--ring)`.

> **Domain Boundary (`AGENTS.md`):** `apps/web/` is strictly an **Owner & Branch Manager Backoffice Dashboard**. Never introduce a POS cashier terminal keypad or shift checkout UI here.

---

## 2. Color Palette & CSS Custom Properties

All color tokens are defined solely inside `:root` of `apps/web/src/app.css`.

### Neutral Surfaces & Canvas
| Token | Value | Role |
|---|---|---|
| `--canvas` | `#F2F5F2` | Flat stone-mist application backdrop |
| `--surface` | `#FFFFFF` | Primary Bento cards, sidebar, modals, drawers |
| `--surface-subtle` | `#F7F9F7` | Inset 4-tile strips, search bars, segmented tracks, promo code badges |
| `--surface-hover` | `#EDF1ED` | Active Wise sidebar pill background and subtle row/button hover |
| `--surface-forest` | `#163300` | Primary focal hero KPI card and auth brand showcase |
| `--surface-forest-subtle` | `#1E4204` | Icon container surface on forest hero card |
| `--surface-glass` | `rgba(242, 245, 242, 0.88)` | Sticky blurred topbar backdrop |
| `--glass-panel` / `--glass-border` | `rgba(255,255,255,0.78)` / `0.92` | Frosted glass auth card & specular highlight rim |
| `--glass-on-dark` | `rgba(255, 255, 255, 0.06)` | Frosted dark glass metric strip on Wise Forest canvas |
| `--glass-shape-tint` / `-sage` | `#E2F2D8` / `#E6EDE5` | Crisp geometric architectural planes behind frosted auth panel |

### Typography & Ink Hierarchy
| Token | Value | Role |
|---|---|---|
| `--ink` | `#0E0F0C` | Primary charcoal headings, metric figures, body emphasis |
| `--ink-secondary` | `#454745` | Subtitles, table metadata, inactive navigation labels |
| `--ink-muted` | `#6A6C6A` | Table headers, timestamps, micro-labels |
| `--ink-on-dark` | `#FFFFFF` | Primary text on `--surface-forest` or active dark pills |
| `--ink-on-dark-muted` | `rgba(255, 255, 255, 0.72)` | Secondary captions on dark forest panels |
| `--ink-on-bright` | `#163300` | High-contrast ink on `--brand-bright` pills/CTAs |

### Wise Brand Accent (Single Hue Family)
| Token | Value | Role |
|---|---|---|
| `--brand-bright` | `#9FE870` | Hero delta badges, dark-surface / login submit CTA (`.bento-btn-bright`), CTA icon accent |
| `--brand-bright-hover` | `#8ADD56` | Bright CTA hover state |
| `--brand-forest` | `#163300` | Primary structured CTA (`.bento-btn-primary`), active navigation highlight, progress fill |
| `--brand-forest-hover` | `#214705` | Hover state on forest CTAs |
| `--brand-tint` | `#E8F5E0` | Secondary profit margin pill, overview delta badge, hatched margin preview row |
| `--hatch-stripe` | `rgba(22, 51, 0, 0.085)` | Diagonal SVG hatch stripes for `MarginPreview` banner |
| `--hatch-ring` | `rgba(22, 51, 0, 0.16)` | Crisp outline for hatched `MarginPreview` banner |

### Borders, Focus & Semantic Status
| Token | Value | Role |
|---|---|---|
| `--ring` | `#E2E7E2` | Hairline Bento card and input divider outlines |
| `--ring-subtle` | `#EDF1ED` | Quiet table row dividers |
| `--ring-strong` | `#C8D0C8` | Input borders and secondary outlined buttons |
| `--ring-on-dark` | `rgba(255, 255, 255, 0.14)` | Hairline borders inside dark forest panels |
| `--focus-ring` | `#163300` | Keyboard `:focus-visible` outline |
| `--focus-halo` | `rgba(22, 51, 0, 0.14)` | Focused input glow |
| `--status-ok-bg` / `-fg` | `#E8F5E0` / `#163300` | Active / healthy stock states |
| `--status-warn-bg` / `-fg` | `#FEF3C7` / `#78350F` | Low stock alerts only |
| `--status-danger-bg` / `-fg` | `#FEE2E2` / `#991B1B` | Out-of-stock / expired errors only |
| `--status-neutral-bg` / `-fg` | `#EEF1EE` / `#454745` | Expired/inactive neutral states |

### Charts & Drawers
- Chart tokens: `--chart-grid` (`#E4E9E4`), `--chart-rev` (`#163300`), `--chart-rev-halo` (`rgba(159, 232, 112, 0.45)`), `--chart-node-idle` (`#9CA69C`), `--chart-cogs` (`#8C948C`).
- Overlay & drawer tokens: `--overlay-scrim` (`rgba(14, 15, 12, 0.44)`), `--drag-handle` (`#C8D0C8`).

---

## 3. Typography Rules (`General Sans` + `Geist` + `Geist Mono`)

Loaded in `apps/web/index.html`:
- **Display & Headings (`--font-display`):** `'General Sans', 'Geist', sans-serif` (`600`, `700`) via Fontshare — strictly reserved for Page Titles (`h1`), Card Titles (`h2`), brand lockups, and focal Hero KPI numbers (`.bento-display`).
- **UI, Data & Tabular Numerals (`--font-sans`):** `'Geist', sans-serif` (`400`, `500`, `600`, `700`) — clean Swiss-style sans for all UI copy, product names, sub-metadata (`.meta-sub`), form inputs, navigation, and financial table numerals (`.bento-num` with `tabular-nums`).
- **Coupon Codes Only (`--font-mono`):** `'Geist Mono', monospace` (`500`, `600`) — strictly limited to voucher codes (`<Chip variant="code">` / `.bento-code-pill`) and code inputs, never general row descriptions.

### Typography Scale (`:root`)
- `--text-display`: `clamp(1.45rem, 2.2vw, 1.85rem)`
- `--text-h1`: `clamp(1.25rem, 2vw, 1.5rem)`
- `--text-h2`: `1rem`
- `--text-lg`: `0.9375rem`
- `--text-body`: `0.875rem`
- `--text-sm`: `0.8125rem`
- `--text-xs`: `0.75rem`
- `--text-2xs`: `0.6875rem`

---

## 4. Atomic Design System & Component Hierarchy

Reusable components live in `apps/web/src/lib/components/`:
- **`atoms/`**: `Button.svelte`, `Badge.svelte`, `Chip.svelte`, `InputField.svelte`, `ProgressBar.svelte`, `ProductThumb.svelte`
- **`molecules/`**: `PageHeader.svelte`, `CardHeader.svelte`, `SearchInput.svelte`, `SegmentedControl.svelte`, `MetricCard.svelte`, `DataListRow.svelte`, `ImageUploadField.svelte`, `MarginPreview.svelte`
- **`organisms/`**: `ActionDrawer.svelte` (`vaul-svelte`), `Sidebar.svelte` (`vaul-svelte`), `Topbar.svelte`, `HourlySalesChart.svelte`
- **`dashboard/`**: `OverviewView.svelte`, `ProductsView.svelte`, `ModifiersView.svelte`, `PackagesView.svelte`, `VouchersView.svelte`, `OutletsView.svelte`
- **`auth/`**: `AuthScreen.svelte`

- **Structured 3-Tier Button & Control Hierarchy:**
  1. **Tier 1 — Primary Action CTA:** Structured `10px` (`--radius-md`) `<Button variant="primary">`: Wise Forest `--brand-forest` fill with white text and `--brand-bright` icon accent inside canvas page headers; `<Button variant="bright">` (`--brand-bright` fill) is reserved for dark surfaces and login submission.
  2. **Tier 2 — Segmented Filter Tabs:** `<SegmentedControl>` renders an inset `--surface-subtle` track (`--radius-md`) with elevated white active thumb (`Semua | Aman | Menipis | Habis`).
  3. **Tier 3 — Row Actions:** Compact `32×32` `<Button variant="icon">` or quiet `<Button variant="link">` inline inside `<DataListRow>` instead of full-width pill buttons.
- **Canvas Headers & Clean Divided Lists:**
  - Every section renders `<PageHeader>` directly on `--canvas` outside `.bento-card`.
  - Mobile views compose `<DataListRow>` separated by `1px solid var(--ring-subtle)` inside a single `.bento-card`; `OutletsView` cards sit directly on `--canvas`.
- **Icons (`@lucide/svelte`):** Uniform stroke weight (`1.9–2.2`), inheriting text color via `currentColor`.

---

## 5. Breakpoints & Responsive Rules

| Breakpoint | Width | Layout Behavior |
|---|---|---|
| **Mobile** | `< 768px` | Clean topbar (menu drawer button, active section indicator, branch selector — no duplicate pill strip), stacked hero cards, `2x2` mini-tiles, edge-to-edge divided data rows inside `.bento-card`, Vaul left nav drawer & bottom action sheet |
| **Tablet** | `768px – 959px` | Vaul left navigation drawer, tables visible, Vaul right-side action drawer |
| **Desktop** | `>= 960px` | Persistent collapsible left rail (`248px` <-> `76px`) with Wise pill nav, Bento top hero grid (`1401px+` 3-col, `<= 1400px` 2+1 full strip), spline + branch/voucher stack, Vaul right-side action drawer |
