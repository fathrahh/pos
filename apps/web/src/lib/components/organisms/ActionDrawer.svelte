<script lang="ts">
  import type { Snippet } from 'svelte';
  import { Drawer } from 'vaul-svelte';
  import { X } from '@lucide/svelte';

  let {
    open = $bindable(false),
    title,
    subtitle = '',
    onClose,
    children
  }: {
    open: boolean;
    title: string;
    subtitle?: string;
    onClose: () => void;
    children: Snippet;
  } = $props();

  let isDesktop = $state(false);

  $effect(() => {
    if (typeof window === 'undefined') return;
    const mq = window.matchMedia('(min-width: 768px)');
    const sync = () => {
      isDesktop = mq.matches;
    };
    sync();
    mq.addEventListener('change', sync);
    return () => mq.removeEventListener('change', sync);
  });

  function handleOpenChange(nextOpen: boolean) {
    open = nextOpen;
    if (!nextOpen) {
      onClose();
    }
  }
</script>

<Drawer.Root
  bind:open
  direction={isDesktop ? 'right' : 'bottom'}
  onOpenChange={handleOpenChange}
>
  <Drawer.Portal>
    <Drawer.Overlay class="vaul-overlay" />
    <Drawer.Content class="vaul-action-drawer">
      {#if !isDesktop}
        <Drawer.Handle class="vaul-drag-handle" />
      {/if}

      <div class="drawer-head">
        <div class="drawer-head-text">
          <Drawer.Title class="bento-title">{title}</Drawer.Title>
          {#if subtitle}
            <Drawer.Description class="bento-subtitle">{subtitle}</Drawer.Description>
          {/if}
        </div>
        <Drawer.Close class="drawer-close-btn" aria-label="Tutup drawer">
          <X size={17} strokeWidth={2} />
        </Drawer.Close>
      </div>

      <div class="drawer-scroll-body">
        {@render children()}
      </div>
    </Drawer.Content>
  </Drawer.Portal>
</Drawer.Root>

<style>
  .drawer-head {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    gap: 0.875rem;
    padding-bottom: 1rem;
    border-bottom: 1px solid var(--ring);
    margin-bottom: 1rem;
    flex-shrink: 0;
  }

  .drawer-head-text {
    min-width: 0;
  }

  :global(.drawer-close-btn) {
    width: 34px;
    height: 34px;
    border-radius: var(--radius-pill);
    border: 1px solid var(--ring);
    background-color: var(--surface-subtle);
    color: var(--ink-secondary);
    display: inline-flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    flex-shrink: 0;
    transition: background-color var(--motion-fast), color var(--motion-fast);
  }

  :global(.drawer-close-btn:hover) {
    background-color: var(--surface-hover);
    color: var(--ink);
  }

  .drawer-scroll-body {
    overflow-y: auto;
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 1rem;
    padding-right: 0.125rem;
  }
</style>
