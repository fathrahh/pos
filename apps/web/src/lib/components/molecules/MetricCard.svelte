<script lang="ts">
  import type { Snippet } from 'svelte';
  import Badge from '../atoms/Badge.svelte';

  let {
    variant = 'surface',
    label,
    value,
    badgeText,
    badgeStatus = 'tint',
    footnote = '',
    bars = [],
    warnBars = false,
    onclick,
    icon
  }: {
    variant?: 'forest' | 'surface' | 'mini';
    label: string;
    value: string | number;
    badgeText: string;
    badgeStatus?: 'bright' | 'tint' | 'ok' | 'warn' | 'neutral';
    footnote?: string;
    bars?: number[];
    warnBars?: boolean;
    onclick?: () => void;
    icon?: Snippet;
  } = $props();
</script>

{#if variant === 'mini'}
  {#if onclick}
    <button type="button" class="mini-tile clickable" {onclick}>
      <div class="mini-tile-val bento-display bento-num">{value}</div>
      <div class="mini-tile-label">{label}</div>
      <div class="mini-tile-foot">
        <Badge status={badgeStatus} text={badgeText} dot={false} />
        {#if bars.length > 0}
          <div class="micro-bars" class:is-warn={warnBars} aria-hidden="true">
            {#each bars as height, i (i)}
              <span style:height={`${height}%`}></span>
            {/each}
          </div>
        {/if}
      </div>
    </button>
  {:else}
    <div class="mini-tile">
      <div class="mini-tile-val bento-display bento-num">{value}</div>
      <div class="mini-tile-label">{label}</div>
      <div class="mini-tile-foot">
        <Badge status={badgeStatus} text={badgeText} dot={false} />
        {#if bars.length > 0}
          <div class="micro-bars" class:is-warn={warnBars} aria-hidden="true">
            {#each bars as height, i (i)}
              <span style:height={`${height}%`}></span>
            {/each}
          </div>
        {/if}
      </div>
    </div>
  {/if}
{:else}
  {@const isForest = variant === 'forest'}
  <div class={`hero-card ${isForest ? 'hero-primary-card' : 'hero-secondary-card'}`}>
    <div class="hero-top-row">
      <span class={isForest ? 'hero-label-dark' : 'hero-label-light'}>{label}</span>
      {#if icon}
        <span class={isForest ? 'hero-icon-dark' : 'hero-icon-light'} aria-hidden="true">
          {@render icon()}
        </span>
      {/if}
    </div>
    <div class="hero-value-group">
      <div class={`${isForest ? 'hero-amount-dark' : 'hero-amount-light'} bento-display bento-num`}>{value}</div>
      <div class={isForest ? 'hero-footnote-dark' : 'hero-footnote-light'}>
        <Badge status={badgeStatus} text={badgeText} dot={false} />
        {#if footnote}
          <span>{footnote}</span>
        {/if}
      </div>
    </div>
  </div>
{/if}

<style>
  .hero-card {
    border-radius: var(--radius-xl);
    padding: 1.25rem;
    display: flex;
    flex-direction: column;
    justify-content: space-between;
    min-height: 164px;
    gap: 1rem;
  }

  .hero-primary-card {
    background-color: var(--surface-forest);
    color: var(--ink-on-dark);
  }

  .hero-secondary-card {
    background-color: var(--surface);
    border: 1px solid var(--ring);
    box-shadow: var(--shadow-subtle);
  }

  .hero-top-row {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    gap: 0.75rem;
  }

  .hero-label-dark,
  .hero-label-light {
    font-size: var(--text-sm);
    font-weight: 600;
    line-height: 1.3;
    white-space: pre-line;
  }

  .hero-label-dark {
    color: var(--ink-on-dark-muted);
  }

  .hero-label-light {
    color: var(--ink-secondary);
  }

  .hero-icon-dark,
  .hero-icon-light {
    width: 36px;
    height: 36px;
    border-radius: 50%;
    display: inline-flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
  }

  .hero-icon-dark {
    background-color: var(--surface-forest-subtle);
    border: 1px solid var(--ring-on-dark);
    color: var(--brand-bright);
  }

  .hero-icon-light {
    background-color: var(--surface-subtle);
    border: 1px solid var(--ring);
    color: var(--ink);
  }

  .hero-value-group {
    display: flex;
    flex-direction: column;
    gap: 0.45rem;
  }

  .hero-amount-dark,
  .hero-amount-light {
    font-size: var(--text-display);
    font-weight: 700;
    line-height: 1.08;
  }

  .hero-amount-dark {
    color: var(--ink-on-dark);
  }

  .hero-amount-light {
    color: var(--ink);
  }

  .hero-footnote-dark,
  .hero-footnote-light {
    display: flex;
    align-items: center;
    gap: 0.45rem;
    font-size: var(--text-xs);
    flex-wrap: wrap;
  }

  .hero-footnote-dark {
    color: var(--ink-on-dark-muted);
  }

  .hero-footnote-light {
    color: var(--ink-secondary);
  }

  .mini-tile {
    background-color: var(--surface-subtle);
    border: 1px solid var(--ring);
    border-radius: var(--radius-md);
    padding: 0.7rem 0.65rem;
    display: flex;
    flex-direction: column;
    justify-content: space-between;
    gap: 0.2rem;
    text-align: left;
    font-family: inherit;
  }

  .mini-tile.clickable {
    cursor: pointer;
    transition: background-color var(--motion-fast), border-color var(--motion-fast);
  }

  .mini-tile.clickable:hover {
    background-color: var(--surface);
    border-color: var(--ring-strong);
  }

  .mini-tile-val {
    font-size: var(--text-lg);
    font-weight: 700;
    color: var(--ink);
    line-height: 1.15;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }

  .mini-tile-label {
    font-size: var(--text-2xs);
    color: var(--ink-muted);
    line-height: 1.25;
  }

  .mini-tile-foot {
    display: flex;
    align-items: flex-end;
    justify-content: space-between;
    gap: 0.25rem;
    margin-top: 0.3rem;
  }

  .micro-bars {
    display: inline-flex;
    align-items: flex-end;
    gap: 2px;
    height: 16px;
    flex-shrink: 0;
  }

  .micro-bars span {
    width: 3px;
    border-radius: 2px;
    background-color: var(--brand-forest);
  }

  .micro-bars.is-warn span {
    background-color: var(--status-warn-fg);
  }

  @media (max-width: 639px) {
    .hero-card {
      min-height: 142px;
      padding: 1.125rem;
    }
  }
</style>
