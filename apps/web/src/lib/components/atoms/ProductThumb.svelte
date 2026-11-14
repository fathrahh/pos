<script lang="ts">
  import { Image } from '@lucide/svelte';

  let {
    src,
    alt = 'Foto produk',
    size = 'sm'
  }: {
    src?: string;
    alt?: string;
    size?: 'sm' | 'md' | 'lg';
  } = $props();

  const iconSizes: Record<'sm' | 'md' | 'lg', number> = {
    sm: 15,
    md: 18,
    lg: 22
  };
</script>

<span class={`product-thumb size-${size}`} aria-hidden={!src}>
  {#if src}
    <img {src} {alt} loading="lazy" />
  {:else}
    <Image size={iconSizes[size]} strokeWidth={1.8} />
  {/if}
</span>

<style>
  .product-thumb {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
    overflow: hidden;
    background-color: var(--surface-subtle);
    border: 1px solid var(--ring);
    color: var(--ink-muted);
  }

  .product-thumb.size-sm {
    width: 34px;
    height: 34px;
    border-radius: var(--radius-sm);
  }

  .product-thumb.size-md {
    width: 42px;
    height: 42px;
    border-radius: var(--radius-md);
  }

  .product-thumb.size-lg {
    width: 64px;
    height: 64px;
    border-radius: var(--radius-md);
  }

  .product-thumb img {
    width: 100%;
    height: 100%;
    object-fit: cover;
    display: block;
  }
</style>
