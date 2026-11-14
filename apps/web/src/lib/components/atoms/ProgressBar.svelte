<script lang="ts">
  let {
    value,
    minPct = 6,
    height = '7px'
  }: {
    value: number;
    minPct?: number;
    height?: string;
  } = $props();

  let clamped = $derived(Math.max(minPct, Math.min(100, Number(value) || 0)));
</script>

<div class="progress-track" style:height={height} aria-hidden="true">
  <div class="progress-fill" style:width={`${clamped}%`}></div>
</div>

<style>
  .progress-track {
    width: 100%;
    border-radius: var(--radius-pill);
    background-color: var(--ring-subtle);
    overflow: hidden;
  }

  .progress-fill {
    height: 100%;
    border-radius: var(--radius-pill);
    background-color: var(--brand-forest);
    transition: width var(--motion-base);
  }
</style>
