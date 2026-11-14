<script lang="ts" generics="T extends string = string">
  let {
    items,
    value = $bindable(),
    ariaLabel,
    class: extraClass = ''
  }: {
    items: readonly { key: T; label: string }[];
    value: T;
    ariaLabel: string;
    class?: string;
  } = $props();
</script>

<div class={`segmented-control ${extraClass}`.trim()} role="group" aria-label={ariaLabel}>
  {#each items as item (item.key)}
    <button
      type="button"
      class="segment-btn"
      class:active={value === item.key}
      onclick={() => (value = item.key)}
    >
      {item.label}
    </button>
  {/each}
</div>
