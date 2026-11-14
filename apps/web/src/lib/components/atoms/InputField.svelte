<script lang="ts" generics="T extends string | number = string">
  import type { Snippet } from 'svelte';
  import { ChevronDown } from '@lucide/svelte';

  let {
    id,
    label,
    value = $bindable(),
    type = 'text',
    placeholder = '',
    required = false,
    min,
    max,
    step,
    tabular = false,
    mono = false,
    options = [],
    labelRight
  }: {
    id: string;
    label: string;
    value: T;
    type?: 'text' | 'number' | 'email' | 'password' | 'select';
    placeholder?: string;
    required?: boolean;
    min?: number | string;
    max?: number | string;
    step?: number | string;
    tabular?: boolean;
    mono?: boolean;
    options?: { value: string; label: string }[];
    labelRight?: Snippet;
  } = $props();

  let inputClass = $derived(
    ['bento-input', tabular ? 'bento-num' : '', mono ? 'code-input' : ''].filter(Boolean).join(' ')
  );
</script>

<div class="bento-field">
  {#if labelRight}
    <div class="bento-label-row">
      <label for={id} class="bento-label">{label}</label>
      {@render labelRight()}
    </div>
  {:else}
    <label for={id} class="bento-label">{label}</label>
  {/if}

  {#if type === 'select'}
    <div class="bento-select-wrap">
      <select {id} class="bento-select" bind:value>
        {#each options as opt (opt.value)}
          <option value={opt.value}>{opt.label}</option>
        {/each}
      </select>
      <ChevronDown size={15} strokeWidth={2.1} class="bento-select-chevron" aria-hidden="true" />
    </div>
  {:else if type === 'number'}
    <input
      {id}
      type="number"
      {min}
      {max}
      {step}
      {required}
      {placeholder}
      class={inputClass}
      bind:value
    />
  {:else if type === 'email'}
    <input
      {id}
      type="email"
      {required}
      {placeholder}
      class={inputClass}
      bind:value
    />
  {:else if type === 'password'}
    <input
      {id}
      type="password"
      {required}
      {placeholder}
      class={inputClass}
      bind:value
    />
  {:else}
    <input
      {id}
      type="text"
      {required}
      {placeholder}
      class={inputClass}
      bind:value
    />
  {/if}
</div>

<style>
  .code-input {
    font-family: var(--font-mono);
    text-transform: uppercase;
    font-weight: 600;
  }
</style>
