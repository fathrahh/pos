<script lang="ts">
  let {
    text,
    variant = 'tag',
    class: extraClass = ''
  }: {
    text: string;
    variant?: 'tag' | 'code';
    class?: string;
  } = $props();
</script>

{#if variant === 'code'}
  <code class={`bento-code-pill ${extraClass}`.trim()}>{text}</code>
{:else}
  <span class={`bento-chip bento-num ${extraClass}`.trim()}>{text}</span>
{/if}
