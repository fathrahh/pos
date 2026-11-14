<script lang="ts">
  import { Search } from '@lucide/svelte';

  let {
    value = $bindable(''),
    placeholder,
    ariaLabel,
    surface = 'subtle',
    class: extraClass = ''
  }: {
    value: string;
    placeholder: string;
    ariaLabel: string;
    surface?: 'subtle' | 'solid';
    class?: string;
  } = $props();
</script>

<div class={`search-shell surface-${surface} ${extraClass}`.trim()}>
  <Search size={15} strokeWidth={2} class="search-shell-icon" />
  <input
    type="search"
    bind:value
    class="search-shell-input"
    {placeholder}
    aria-label={ariaLabel}
  />
</div>

<style>
  .search-shell {
    position: relative;
    display: flex;
    align-items: center;
    gap: 0.5rem;
    height: 38px;
    padding: 0 0.875rem;
    border-radius: var(--radius-md);
    border: 1px solid var(--ring);
    width: 100%;
  }

  .search-shell.surface-subtle {
    background-color: var(--surface-subtle);
  }

  .search-shell.surface-solid {
    background-color: var(--surface);
    box-shadow: var(--shadow-subtle);
  }

  :global(.search-shell-icon) {
    color: var(--ink-muted);
    flex-shrink: 0;
  }

  .search-shell-input {
    width: 100%;
    border: none;
    background: transparent;
    color: var(--ink);
    font-size: var(--text-sm);
    outline: none;
  }

  .search-shell-input::placeholder {
    color: var(--ink-muted);
  }
</style>
