<script lang="ts">
  import { Eye, EyeOff, TrendingUp, ArrowRight } from '@lucide/svelte';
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
      badge: 'KATALOG & HPP',
      title: 'Kontrol Margin & COGS Setiap Menu.',
      sub: 'Pantau snapshot harga modal bahan baku dan profit kotor untuk setiap porsi yang terjual.',
      metricLabel: 'Gross Margin Rata-rata',
      metricVal: '63.0%',
      metricTrend: '+4.8% minggu ini',
      image: cogsArt,
      alt: 'Ilustrasi katalog produk kopi, pastry, dan blok profit HPP'
    },
    {
      badge: 'MULTI-OUTLET',
      title: 'Pantau Semua Cabang Dalam Satu Bento.',
      sub: 'Isolasi data per outlet terjamin dengan konsolidasi omzet harian seketika.',
      metricLabel: 'Omzet Konsolidasi (3 Cabang)',
      metricVal: 'Rp 18.420.000',
      metricTrend: '+14.2% hari ini',
      image: outletsArt,
      alt: 'Ilustrasi sinkronisasi multi-cabang outlet Kopi Nusantara'
    },
    {
      badge: 'PROMO & BUNDLE',
      title: 'Atur Voucher & Paket Hemat Lebih Cepat.',
      sub: 'Kelola kuota pemakaian, minimal transaksi, dan harga combo dari backoffice.',
      metricLabel: 'Voucher Aktif',
      metricVal: '2 Promo Berjalan',
      metricTrend: '276x dipakai',
      image: promoArt,
      alt: 'Ilustrasi voucher diskon dan paket bundle menu kafe'
    }
  ];

  let currentSlide = $state(0);

  $effect(() => {
    const timer = setInterval(() => {
      currentSlide = (currentSlide + 1) % slides.length;
    }, 4500);
    return () => clearInterval(timer);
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
          <span class="brand-square bento-display">KN</span>
          <span class="brand-word bento-display">Kopi Nusantara</span>
        </div>
        <span class="showcase-tag">{slides[currentSlide].badge}</span>
      </div>

      <!-- Custom Editorial Artwork + Live Bento Metric Strip -->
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
            <TrendingUp size={16} strokeWidth={2} />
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

  <!-- Right Auth Form Panel -->
  <main class="auth-form-col">
    <div class="mobile-brand-banner">
      <span class="brand-square bento-display">KN</span>
      <div>
        <div class="mobile-b-title bento-display">Kopi Nusantara</div>
        <div class="mobile-b-sub">SaaS POS Backoffice Dashboard</div>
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
    grid-template-columns: 1.05fr 1fr;
    min-height: 100dvh;
    width: 100%;
    background-color: var(--surface);
  }

  .auth-showcase {
    padding: 1.25rem;
    background-color: var(--canvas);
    display: flex;
  }

  .showcase-canvas {
    width: 100%;
    border-radius: 28px;
    background-color: var(--surface-forest);
    color: var(--ink-on-dark);
    padding: 1.75rem;
    display: flex;
    flex-direction: column;
    justify-content: space-between;
    gap: 1.5rem;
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
    gap: 0.625rem;
  }

  .brand-square {
    width: 36px;
    height: 36px;
    border-radius: 10px;
    background-color: var(--brand-bright);
    color: var(--ink-on-bright);
    font-weight: 800;
    font-size: 0.875rem;
    display: inline-flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
  }

  .brand-word {
    font-size: 0.95rem;
    font-weight: 800;
    color: var(--ink-on-dark);
  }

  .showcase-tag {
    background-color: var(--surface-forest-subtle);
    border: 1px solid var(--ring-on-dark);
    color: var(--brand-bright);
    font-size: 0.6875rem;
    font-weight: 700;
    padding: 0.28rem 0.7rem;
    border-radius: var(--radius-pill);
  }

  .preview-stage {
    display: flex;
    flex-direction: column;
    gap: 0.875rem;
    flex: 1;
    justify-content: center;
    min-height: 0;
  }

  .showcase-artwork-frame {
    position: relative;
    width: 100%;
    aspect-ratio: 4 / 3;
    max-height: 350px;
    border-radius: var(--radius-xl);
    overflow: hidden;
    border: 1px solid var(--ring-on-dark);
    background-color: var(--surface-forest);
  }

  .showcase-artwork-img {
    position: absolute;
    inset: 0;
    width: 100%;
    height: 100%;
    object-fit: cover;
    display: block;
    opacity: 0;
    transition: opacity 320ms cubic-bezier(0.16, 1, 0.3, 1);
  }

  .showcase-artwork-img.is-active {
    opacity: 1;
  }

  .showcase-kpi-card {
    border-radius: var(--radius-xl);
    padding: 0.95rem 1.15rem;
    background-color: var(--surface);
    color: var(--ink);
    border: 1px solid var(--ring);
    box-shadow: var(--shadow-card);
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 0.75rem;
  }

  .kpi-main-copy {
    display: flex;
    flex-direction: column;
    gap: 0.3rem;
    min-width: 0;
  }

  .kpi-label {
    font-size: var(--text-xs);
    font-weight: 600;
    color: var(--ink-secondary);
  }

  .kpi-value-row {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 0.55rem;
  }

  .pm-icon {
    width: 34px;
    height: 34px;
    border-radius: 50%;
    background-color: var(--surface-subtle);
    border: 1px solid var(--ring);
    display: inline-flex;
    align-items: center;
    justify-content: center;
    color: var(--ink);
    flex-shrink: 0;
  }

  .pm-val {
    font-size: 1.45rem;
    font-weight: 800;
    color: var(--ink);
    line-height: 1.1;
  }

  .pm-trend {
    display: inline-flex;
    align-items: center;
    font-size: var(--text-xs);
    font-weight: 700;
    padding: 0.18rem 0.55rem;
    border-radius: var(--radius-pill);
    background-color: var(--brand-tint);
    color: var(--status-ok-fg);
  }

  .showcase-bottom {
    display: flex;
    flex-direction: column;
    gap: 0.625rem;
  }

  .showcase-headline {
    margin: 0;
    font-size: clamp(1.5rem, 2.4vw, 2rem);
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
    width: 26px;
    background-color: var(--brand-bright);
  }

  /* Form Column */
  .auth-form-col {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 2rem 1.25rem;
    background-color: var(--surface);
  }

  .mobile-brand-banner {
    display: none;
  }

  .auth-card {
    width: 100%;
    max-width: 400px;
  }

  .form-intro {
    margin-bottom: 1.5rem;
  }

  .form-heading {
    margin: 0 0 0.45rem 0;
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
    transition: background-color var(--motion-fast);
  }

  .sso-pill-btn:hover {
    background-color: var(--surface-subtle);
  }

  .sso-icon {
    width: 18px;
    height: 18px;
    color: var(--ink);
  }

  .divider-line {
    display: flex;
    align-items: center;
    justify-content: center;
    position: relative;
    margin: 1.25rem 0;
  }

  .divider-line::before {
    content: '';
    position: absolute;
    inset-inline: 0;
    height: 1px;
    background-color: var(--ring);
  }

  .divider-line span {
    position: relative;
    background-color: var(--surface);
    padding: 0 0.75rem;
    font-size: 0.75rem;
    color: var(--ink-muted);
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
      padding: 1.5rem 1.25rem 2.5rem;
      gap: 1.5rem;
    }

    .mobile-brand-banner {
      display: flex;
      align-items: center;
      gap: 0.875rem;
      width: 100%;
      max-width: 400px;
      padding: 0.875rem 1rem;
      border-radius: var(--radius-lg);
      background-color: var(--surface-forest);
      color: var(--ink-on-dark);
    }

    .mobile-b-title {
      font-size: 0.95rem;
      font-weight: 800;
      color: var(--ink-on-dark);
    }

    .mobile-b-sub {
      font-size: 0.75rem;
      color: var(--ink-on-dark-muted);
    }
  }
</style>
