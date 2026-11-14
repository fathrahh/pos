<script lang="ts">
  let {
    label,
    value
  }: {
    label: string;
    value: string;
  } = $props();

  const uid = $props.id();
  const patternId = `hatch-${uid}`;
</script>

<div class="margin-preview-banner">
  <svg class="hatch-overlay" aria-hidden="true">
    <defs>
      <pattern
        id={patternId}
        width="10"
        height="10"
        patternUnits="userSpaceOnUse"
        patternTransform="rotate(-45)"
      >
        <line x1="0" y1="0" x2="0" y2="10" stroke="var(--hatch-stripe)" stroke-width="4" />
      </pattern>
    </defs>
    <rect width="100%" height="100%" fill={`url(#${patternId})`} />
  </svg>

  <span class="preview-label">{label}</span>
  <strong class="bento-num preview-value">{value}</strong>
</div>

<style>
  .margin-preview-banner {
    position: relative;
    overflow: hidden;
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 0.75rem;
    padding: 0.75rem 1rem;
    border-radius: var(--radius-md);
    background-color: var(--brand-tint);
    border: 1px solid var(--hatch-ring);
    color: var(--status-ok-fg);
    font-size: var(--text-body);
  }

  .hatch-overlay {
    position: absolute;
    inset: 0;
    width: 100%;
    height: 100%;
    pointer-events: none;
  }

  .preview-label,
  .preview-value {
    position: relative;
    z-index: 1;
  }

  .preview-value {
    font-weight: 700;
  }
</style>
