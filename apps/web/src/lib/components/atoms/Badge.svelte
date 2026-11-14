<script lang="ts">
  type BadgeStatus =
    | 'active'
    | 'ok'
    | 'low'
    | 'warn'
    | 'out'
    | 'danger'
    | 'expired'
    | 'info'
    | 'neutral'
    | 'bright'
    | 'tint';

  let {
    status,
    text,
    dot = true
  }: {
    status: BadgeStatus;
    text: string;
    dot?: boolean;
  } = $props();
</script>

<span class={`wise-badge ${status}`}>
  {#if dot}
    <span class="status-dot" aria-hidden="true"></span>
  {/if}
  <span>{text}</span>
</span>

<style>
  .wise-badge {
    display: inline-flex;
    align-items: center;
    gap: 0.35rem;
    padding: 0.22rem 0.58rem;
    border-radius: var(--radius-pill);
    font-size: var(--text-2xs);
    font-weight: 600;
    line-height: 1.2;
    white-space: nowrap;
  }

  .status-dot {
    width: 6px;
    height: 6px;
    border-radius: 50%;
    background-color: currentColor;
    flex-shrink: 0;
  }

  .wise-badge.active,
  .wise-badge.ok {
    background-color: var(--status-ok-bg);
    color: var(--status-ok-fg);
  }

  .wise-badge.low,
  .wise-badge.warn {
    background-color: var(--status-warn-bg);
    color: var(--status-warn-fg);
  }

  .wise-badge.out,
  .wise-badge.danger {
    background-color: var(--status-danger-bg);
    color: var(--status-danger-fg);
  }

  .wise-badge.expired,
  .wise-badge.info,
  .wise-badge.neutral {
    background-color: var(--status-neutral-bg);
    color: var(--status-neutral-fg);
  }

  .wise-badge.bright {
    background-color: var(--brand-bright);
    color: var(--ink-on-bright);
    font-weight: 700;
  }

  .wise-badge.tint {
    background-color: var(--brand-tint);
    color: var(--status-ok-fg);
    font-weight: 700;
  }
</style>
