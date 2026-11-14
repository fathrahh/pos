<script lang="ts">
  import { Eye, EyeOff, TrendingUp, ArrowRight, Coffee } from '@lucide/svelte';
  import Button from '../atoms/Button.svelte';
  import InputField from '../atoms/InputField.svelte';
  import cogsArt from '../../../assets/showcase-cogs.jpg';
  import outletsArt from '../../../assets/showcase-outlets.jpg';
  import promoArt from '../../../assets/showcase-promo.jpg';

  let { onLoginSuccess }: { onLoginSuccess: () => void } = $props();

  let email = $state('owner@nusantara-fnb.id');
  let password = $state('••••••••••••');
  let showPassword = $state(false);
  let isSubmitting = $state(false);

  const slides = [
    {
      indexLabel: '01 / 03',
      badge: 'Katalog & HPP',
      title: 'Kontrol Margin Setiap Menu.',
      sub: 'Pantau snapshot harga modal bahan baku dan profit kotor untuk setiap porsi yang terjual.',
      metricLabel: 'Gross Margin Rata-rata',
      metricVal: '63.0%',
      metricTrend: '+4.8% minggu ini',
      image: cogsArt,
      alt: 'Ilustrasi katalog produk kopi, pastry, dan blok profit HPP'
    },
    {
      indexLabel: '02 / 03',
      badge: 'Multi-Outlet',
      title: 'Semua Cabang Satu Kendali.',
      sub: 'Isolasi data per outlet terjamin dengan konsolidasi omzet harian seketika.',
      metricLabel: 'Omzet Konsolidasi (3 Cabang)',
      metricVal: 'Rp 18.420.000',
      metricTrend: '+14.2% hari ini',
      image: outletsArt,
      alt: 'Ilustrasi sinkronisasi multi-cabang outlet Kopi Nusantara'
    },
    {
      indexLabel: '03 / 03',
      badge: 'Promo & Bundle',
      title: 'Voucher & Bundle Lebih Cepat.',
      sub: 'Kelola kuota pemakaian, minimal transaksi, dan harga combo langsung dari backoffice.',
      metricLabel: 'Voucher Aktif',
      metricVal: '2 Promo Berjalan',
      metricTrend: '276x dipakai',
      image: promoArt,
      alt: 'Ilustrasi voucher diskon dan paket bundle menu kafe'
    }
  ];

  let currentSlide = $state(0);

  $effect(() => {
    const active = currentSlide;
    const timer = setTimeout(() => {
      currentSlide = (active + 1) % slides.length;
    }, 5500);
    return () => clearTimeout(timer);
  });

  function handleSubmit(e: SubmitEvent) {
    e.preventDefault();
    isSubmitting = true;
    setTimeout(() => {
      isSubmitting = false;
      onLoginSuccess();
    }, 280);
  }
</script>

<div class="auth-shell">
  <!-- Left Wise Forest Showcase -->
  <aside class="auth-showcase">
    <div class="showcase-canvas">
      <div class="showcase-top">
        <div class="brand-lockup">
          <Coffee size={18} strokeWidth={2.2} class="brand-icon" />
          <span class="brand-word bento-display">Kopi Nusantara</span>
        </div>

        <span class="showcase-index bento-num">{slides[currentSlide].indexLabel}</span>
      </div>

      <!-- Centered 4:3 Editorial Artwork + Dark Frosted Metric Strip -->
      <div class="preview-stage">
        <div class="showcase-artwork-frame">
          {#each slides as slide, i (slide.badge)}
            <img
              src={slide.image}
              alt={slide.alt}
              class="showcase-artwork-img"
              class:is-active={currentSlide === i}
            />
          {/each}
        </div>

        <div class="showcase-kpi-card">
          <div class="kpi-main-copy">
            <span class="kpi-label">{slides[currentSlide].metricLabel}</span>
            <div class="kpi-value-row">
              <strong class="pm-val bento-display bento-num">{slides[currentSlide].metricVal}</strong>
              <span class="pm-trend bento-num">{slides[currentSlide].metricTrend}</span>
            </div>
          </div>
          <span class="pm-icon" aria-hidden="true">
            <TrendingUp size={15} strokeWidth={2.2} />
          </span>
        </div>
      </div>

      <div class="showcase-bottom">
        <h2 class="showcase-headline bento-display">{slides[currentSlide].title}</h2>
        <p class="showcase-sub">{slides[currentSlide].sub}</p>

        <div class="slide-dots">
          {#each slides as _, i}
            <button
              type="button"
              class="s-dot"
              class:active={currentSlide === i}
              onclick={() => (currentSlide = i)}
              aria-label={`Slide ${i + 1}`}
            ></button>
          {/each}
        </div>
      </div>
    </div>
  </aside>

  <!-- Right Auth Panel — Crisp Architectural Wise Planes + Frosted Glass Sheet -->
  <main class="auth-form-col">
    <div class="auth-ambient-layer" aria-hidden="true">
      <div class="arch-plane arch-top-right"></div>
      <div class="arch-plane arch-bottom-left"></div>
    </div>

    <div class="mobile-brand-banner">
      <Coffee size={18} strokeWidth={2.2} class="brand-icon" />
      <div>
        <div class="mobile-b-title bento-display">Kopi Nusantara</div>
        <div class="mobile-b-sub">Backoffice POS</div>
      </div>
    </div>

    <div class="auth-card">
      <div class="form-intro">
        <h1 class="form-heading bento-display">Masuk ke Dasbor</h1>
        <p class="bento-subtitle">Portal terpusat untuk Tenant Owner &amp; Branch Manager</p>
      </div>

      <button type="button" class="sso-pill-btn" onclick={onLoginSuccess}>
        <svg class="sso-icon" viewBox="0 0 24 24" aria-hidden="true">
          <path
            fill="currentColor"
            d="M21.8 12.2c0-.7-.1-1.4-.2-2H12v4h5.5c-.2 1.3-1 2.4-2.1 3.1v2.6h3.4c2-1.8 3-4.6 3-7.7zM12 22c2.7 0 5-.9 6.6-2.4l-3.4-2.6c-.9.6-2 .9-3.2.9-2.5 0-4.6-1.7-5.4-4H3.1v2.7C4.8 19.9 8.1 22 12 22zM6.6 13.9c-.2-.6-.3-1.2-.3-1.9s.1-1.3.3-1.9V7.4H3.1C2.4 8.8 2 10.4 2 12s.4 3.2 1.1 4.6l3.5-2.7zM12 6.1c1.5 0 2.8.5 3.8 1.5l2.8-2.8C16.9 3.1 14.7 2 12 2 8.1 2 4.8 4.1 3.1 7.4l3.5 2.7c.8-2.3 2.9-4 5.4-4z"
          />
        </svg>
        <span>Lanjut dengan Google</span>
      </button>

      <div class="divider-line">
        <span>atau masuk dengan email</span>
      </div>

      <form onsubmit={handleSubmit} class="auth-form">
        <InputField
          id="email"
          type="email"
          label="Email akun bisnis"
          bind:value={email}
          required
          placeholder="owner@kopinusantara.id"
        />

        <div class="bento-field">
          <div class="pw-head">
            <label for="password" class="bento-label">Kata sandi</label>
            <a href="#reset" class="forgot-link" onclick={(e) => e.preventDefault()}>Lupa sandi?</a>
          </div>
          <div class="pw-input-wrap">
            <input
              id="password"
              type={showPassword ? 'text' : 'password'}
              class="bento-input pw-field"
              bind:value={password}
              required
            />
            <button
              type="button"
              class="pw-toggle"
              onclick={() => (showPassword = !showPassword)}
              aria-label={showPassword ? 'Sembunyikan sandi' : 'Lihat sandi'}
            >
              {#if showPassword}
                <EyeOff size={15} strokeWidth={2} />
              {:else}
                <Eye size={15} strokeWidth={2} />
              {/if}
            </button>
          </div>
        </div>

        <Button type="submit" variant="bright" disabled={isSubmitting} class="auth-submit-btn">
          <span>{isSubmitting ? 'Memverifikasi...' : 'Masuk ke Dasbor'}</span>
          <ArrowRight size={16} strokeWidth={2.2} />
        </Button>
      </form>

      <div class="auth-foot-note">
        Belum punya tenant bisnis?
        <a href="#register" onclick={(e) => e.preventDefault()}>Daftarkan brand</a>
      </div>
    </div>
  </main>
</div>

<style>
  .auth-shell {
    display: grid;
    grid-template-columns: 1.04fr 1fr;
    min-height: 100dvh;
    width: 100%;
    background-color: var(--canvas);
  }

  .auth-showcase {
    padding: 1.25rem;
    background-color: var(--canvas);
    display: flex;
  }

  .showcase-canvas {
    width: 100%;
    border-radius: 26px;
    background-color: var(--surface-forest);
    color: var(--ink-on-dark);
    padding: 1.85rem 2rem;
    display: grid;
    grid-template-rows: auto minmax(0, 1fr) 128px;
    gap: 1rem;
  }

  .showcase-top {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 0.75rem;
  }

  .brand-lockup {
    display: inline-flex;
    align-items: center;
    gap: 0.55rem;
  }

  :global(.brand-icon) {
    color: var(--brand-bright);
    flex-shrink: 0;
  }

  .brand-word {
    font-size: 0.95rem;
    font-weight: 700;
    letter-spacing: -0.015em;
    color: var(--ink-on-dark);
    line-height: 1;
  }

  .showcase-index {
    font-family: var(--font-mono);
    font-size: var(--text-xs);
    font-weight: 500;
    color: var(--ink-on-dark-muted);
    letter-spacing: 0.04em;
  }

  .preview-stage {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 0.9rem;
    min-height: 0;
  }

  /* Locked 4:3 proportions matching 1200x896 artwork so nothing shifts or crops */
  .showcase-artwork-frame {
    position: relative;
    width: 100%;
    max-width: 472px;
    height: 352px;
    border-radius: var(--radius-xl);
    overflow: hidden;
    background-color: var(--surface-forest);
  }

  .showcase-artwork-frame::after {
    content: '';
    position: absolute;
    inset: 0;
    pointer-events: none;
    box-shadow: inset 0 0 26px 8px var(--surface-forest);
    z-index: 2;
  }

  .showcase-artwork-img {
    position: absolute;
    inset: 0;
    width: 100%;
    height: 100%;
    object-fit: cover;
    display: block;
    opacity: 0;
    transform: scale(1.015);
    transition:
      opacity 150ms cubic-bezier(0.2, 0.9, 0.3, 1),
      transform 180ms cubic-bezier(0.2, 0.9, 0.3, 1);
  }

  .showcase-artwork-img.is-active {
    opacity: 1;
    transform: scale(1);
    z-index: 1;
  }

  /* Dark Smoked Glass KPI Bar — keeps forest harmony & lets artwork stay focal */
  .showcase-kpi-card {
    width: 100%;
    max-width: 472px;
    height: 76px;
    border-radius: var(--radius-lg);
    padding: 0 1.15rem;
    background-color: var(--glass-on-dark);
    backdrop-filter: blur(14px);
    -webkit-backdrop-filter: blur(14px);
    border: 1px solid var(--ring-on-dark);
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 0.75rem;
    flex-shrink: 0;
  }

  .kpi-main-copy {
    display: flex;
    flex-direction: column;
    gap: 0.28rem;
    min-width: 0;
  }

  .kpi-label {
    font-size: var(--text-xs);
    font-weight: 500;
    color: var(--ink-on-dark-muted);
  }

  .kpi-value-row {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 0.55rem;
  }

  .pm-val {
    font-size: 1.35rem;
    font-weight: 700;
    color: var(--ink-on-dark);
    line-height: 1.1;
  }

  .pm-trend {
    display: inline-flex;
    align-items: center;
    font-size: var(--text-2xs);
    font-weight: 700;
    padding: 0.16rem 0.52rem;
    border-radius: var(--radius-pill);
    background-color: var(--surface-forest-subtle);
    color: var(--brand-bright);
    border: 1px solid var(--ring-on-dark);
  }

  .pm-icon {
    width: 32px;
    height: 32px;
    border-radius: 50%;
    background-color: var(--glass-on-dark);
    border: 1px solid var(--ring-on-dark);
    display: inline-flex;
    align-items: center;
    justify-content: center;
    color: var(--brand-bright);
    flex-shrink: 0;
  }

  .showcase-bottom {
    display: flex;
    flex-direction: column;
    justify-content: flex-end;
    gap: 0.5rem;
    height: 100%;
  }

  .showcase-headline {
    margin: 0;
    font-size: clamp(1.5rem, 2.3vw, 1.9rem);
    font-weight: 800;
    line-height: 1.08;
    color: var(--ink-on-dark);
  }

  .showcase-sub {
    margin: 0;
    font-size: 0.875rem;
    line-height: 1.5;
    color: var(--ink-on-dark-muted);
    max-width: 440px;
  }

  .slide-dots {
    display: flex;
    gap: 0.4rem;
    margin-top: 0.25rem;
  }

  .s-dot {
    width: 8px;
    height: 8px;
    border-radius: var(--radius-pill);
    border: none;
    padding: 0;
    background-color: var(--ring-on-dark);
    cursor: pointer;
    transition: all var(--motion-base);
  }

  .s-dot.active {
    width: 24px;
    background-color: var(--brand-bright);
  }

  /* Right Auth Column — Architectural Crisp Geometry + True Frosted Card Refraction */
  .auth-form-col {
    position: relative;
    overflow: hidden;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 2rem 1.75rem;
    background-color: var(--canvas);
  }

  .auth-ambient-layer {
    position: absolute;
    inset: 0;
    pointer-events: none;
    overflow: hidden;
  }

  .arch-plane {
    position: absolute;
    border-radius: 50%;
    border: 1px solid var(--ring);
  }

  .arch-top-right {
    width: 420px;
    height: 420px;
    top: -120px;
    right: -120px;
    background-color: var(--glass-shape-tint);
  }

  .arch-bottom-left {
    width: 460px;
    height: 460px;
    bottom: -150px;
    left: -130px;
    background-color: var(--glass-shape-sage);
  }

  .mobile-brand-banner {
    display: none;
    position: relative;
    z-index: 1;
  }

  .auth-card {
    position: relative;
    z-index: 1;
    width: 100%;
    max-width: 432px;
    padding: 2.25rem 2.15rem;
    border-radius: 22px;
    background-color: var(--glass-panel);
    backdrop-filter: blur(28px) saturate(140%);
    -webkit-backdrop-filter: blur(28px) saturate(140%);
    border: 1px solid var(--glass-border);
    box-shadow: var(--shadow-glass);
  }

  .form-intro {
    margin-bottom: 1.5rem;
  }

  .form-heading {
    margin: 0 0 0.4rem 0;
    font-size: 1.75rem;
    font-weight: 800;
    color: var(--ink);
  }

  .sso-pill-btn {
    width: 100%;
    min-height: 46px;
    border-radius: var(--radius-md);
    border: 1px solid var(--ring-strong);
    background-color: var(--surface);
    color: var(--ink);
    font-size: 0.875rem;
    font-weight: 600;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 0.625rem;
    cursor: pointer;
    transition: background-color var(--motion-fast), border-color var(--motion-fast);
  }

  .sso-pill-btn:hover {
    background-color: var(--surface-subtle);
    border-color: var(--ink-muted);
  }

  .sso-icon {
    width: 18px;
    height: 18px;
    color: var(--ink);
  }

  .divider-line {
    display: flex;
    align-items: center;
    gap: 0.75rem;
    margin: 1.25rem 0;
  }

  .divider-line::before,
  .divider-line::after {
    content: '';
    flex: 1;
    height: 1px;
    background-color: var(--ring-strong);
    opacity: 0.65;
  }

  .divider-line span {
    font-size: 0.75rem;
    font-weight: 500;
    color: var(--ink-muted);
    white-space: nowrap;
  }

  .auth-form {
    display: flex;
    flex-direction: column;
    gap: 1rem;
  }

  .pw-head {
    display: flex;
    justify-content: space-between;
    align-items: baseline;
  }

  .forgot-link {
    font-size: 0.78rem;
    font-weight: 600;
    color: var(--brand-forest);
    text-decoration: none;
  }

  .pw-input-wrap {
    position: relative;
    display: flex;
    align-items: center;
  }

  .pw-field {
    padding-right: 3rem;
  }

  .pw-toggle {
    position: absolute;
    right: 0.6rem;
    width: 32px;
    height: 32px;
    border-radius: var(--radius-pill);
    border: none;
    background-color: var(--surface-subtle);
    color: var(--ink-secondary);
    display: inline-flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
  }

  :global(.auth-submit-btn) {
    width: 100%;
    min-height: 46px;
    font-size: var(--text-lg);
    margin-top: 0.35rem;
  }

  .auth-foot-note {
    margin-top: 1.25rem;
    text-align: center;
    font-size: 0.8125rem;
    color: var(--ink-secondary);
  }

  .auth-foot-note a {
    color: var(--brand-forest);
    font-weight: 600;
    text-decoration: none;
    margin-left: 0.25rem;
  }

  @media (max-width: 900px) {
    .auth-shell {
      grid-template-columns: 1fr;
    }

    .auth-showcase {
      display: none;
    }

    .auth-form-col {
      justify-content: flex-start;
      padding: 1.5rem 1rem 2.5rem;
      gap: 1.25rem;
    }

    .auth-card {
      padding: 1.5rem 1.25rem;
      border-radius: 20px;
    }

    .mobile-brand-banner {
      display: flex;
      align-items: center;
      gap: 0.75rem;
      width: 100%;
      max-width: 432px;
      padding: 0.875rem 1rem;
      border-radius: var(--radius-lg);
      background-color: var(--surface-forest);
      color: var(--ink-on-dark);
    }

    .mobile-b-title {
      font-size: 0.9375rem;
      font-weight: 700;
      color: var(--ink-on-dark);
    }

    .mobile-b-sub {
      font-size: 0.75rem;
      color: var(--ink-on-dark-muted);
    }
  }
</style>
