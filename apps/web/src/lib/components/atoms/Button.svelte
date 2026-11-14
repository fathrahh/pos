<script lang="ts">
  import type { Snippet } from 'svelte';

  type ButtonVariant = 'primary' | 'bright' | 'ink' | 'subtle' | 'outline' | 'link' | 'icon';

  let {
    variant = 'primary',
    size = 'md',
    type = 'button',
    disabled = false,
    class: extraClass = '',
    ariaLabel,
    title,
    onclick,
    children
  }: {
    variant?: ButtonVariant;
    size?: 'md' | 'sm';
    type?: 'button' | 'submit' | 'reset';
    disabled?: boolean;
    class?: string;
    ariaLabel?: string;
    title?: string;
    onclick?: (e: MouseEvent) => void;
    children: Snippet;
  } = $props();

  const variantClasses: Record<ButtonVariant, string> = {
    primary: 'bento-btn-primary',
    bright: 'bento-btn-bright',
    ink: 'bento-btn-ink',
    subtle: 'bento-btn-subtle',
    outline: 'bento-btn-outline',
    link: 'bento-link-btn',
    icon: 'row-icon-btn'
  };

  let classes = $derived(
    [
      variantClasses[variant],
      size === 'sm' && variant !== 'link' && variant !== 'icon' ? 'bento-btn-sm' : '',
      extraClass
    ]
      .filter(Boolean)
      .join(' ')
  );
</script>

<button
  {type}
  {disabled}
  class={classes}
  aria-label={ariaLabel}
  {title}
  {onclick}
>
  {@render children()}
</button>
