<script lang="ts">
  import type { Snippet } from 'svelte';

  let {
    title,
    subtitle = '',
    meta = '',
    alignTail = 'center',
    thumbnail,
    leading,
    trailing,
    action
  }: {
    title: string;
    subtitle?: string;
    meta?: string;
    alignTail?: 'center' | 'column';
    thumbnail?: Snippet;
    leading?: Snippet;
    trailing?: Snippet;
    action?: Snippet;
  } = $props();
</script>

<div class="bento-mobile-card">
  <div class="mobile-row-grid">
    {#if thumbnail}
      <div class="mobile-row-thumb">
        {@render thumbnail()}
      </div>
    {/if}

    <div class="mobile-row-main">
      {#if leading}
        <div class="mobile-row-leading">
          {@render leading()}
        </div>
      {/if}
      <div class="mobile-item-name">{title}</div>
      {#if subtitle}
        <div class="mobile-item-subtitle">{subtitle}</div>
      {/if}
      {#if meta}
        <div class="meta-sub">{meta}</div>
      {/if}
    </div>

    {#if trailing || action}
      <div class={`mobile-row-tail tail-${alignTail}`}>
        {#if trailing}
          {@render trailing()}
        {/if}
        {#if action}
          {@render action()}
        {/if}
      </div>
    {/if}
  </div>
</div>

<style>
  .mobile-row-grid {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 0.75rem;
  }

  .mobile-row-thumb {
    flex-shrink: 0;
    display: flex;
    align-items: center;
  }

  .mobile-row-main {
    min-width: 0;
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 0.22rem;
  }

  .mobile-row-leading {
    display: flex;
    align-items: center;
    gap: 0.45rem;
    flex-wrap: wrap;
    margin-bottom: 0.08rem;
  }

  .mobile-item-name {
    font-size: var(--text-body);
    font-weight: 600;
    color: var(--ink);
    line-height: 1.25;
  }

  .mobile-item-subtitle {
    font-size: var(--text-xs);
    color: var(--ink-secondary);
    line-height: 1.3;
  }

  .mobile-row-tail {
    display: flex;
    align-items: center;
    gap: 0.55rem;
    flex-shrink: 0;
  }

  .mobile-row-tail.tail-column {
    flex-direction: column;
    align-items: flex-end;
    gap: 0.4rem;
  }
</style>
