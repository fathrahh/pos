<script lang="ts">
  import type { Snippet } from 'svelte';

  let {
    title,
    subtitle = '',
    class: extraClass = '',
    action
  }: {
    title: string;
    subtitle?: string;
    class?: string;
    action?: Snippet;
  } = $props();
</script>

<header class={`page-header ${extraClass}`.trim()}>
  <div class="page-header-text">
    <h1 class="page-title">{title}</h1>
    {#if subtitle}
      <p class="page-subtitle">{subtitle}</p>
    {/if}
  </div>

  {#if action}
    {@render action()}
  {/if}
</header>
