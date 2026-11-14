<script lang="ts">
  import type { Snippet } from 'svelte';

  let {
    title,
    subtitle = '',
    compact = false,
    action
  }: {
    title: string;
    subtitle?: string;
    compact?: boolean;
    action?: Snippet;
  } = $props();
</script>

<div class="bento-card-head" class:compact-head={compact}>
  <div>
    <h2 class="bento-title">{title}</h2>
    {#if subtitle}
      <p class="bento-subtitle">{subtitle}</p>
    {/if}
  </div>

  {#if action}
    {@render action()}
  {/if}
</div>

<style>
  .compact-head {
    margin-bottom: 0.875rem;
  }
</style>
