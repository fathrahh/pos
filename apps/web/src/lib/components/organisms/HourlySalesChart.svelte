<script lang="ts">
  import { formatIDR, mockHourlyTraffic } from '../../data/mock';
  import Chip from '../atoms/Chip.svelte';
  import CardHeader from '../molecules/CardHeader.svelte';

  let {
    revScale = 1
  }: {
    revScale?: number;
  } = $props();

  let selectedHour = $state<string | null>(null);

  const hourlyPoints = $derived(
    mockHourlyTraffic.map((point, idx) => {
      const scaledRev = Math.round(point.revenue * revScale);
      const scaledCogs = Math.round(scaledRev * 0.37);
      return {
        ...point,
        idx,
        scaledRev,
        scaledCogs
      };
    })
  );

  const maxHourlyRev = $derived(Math.max(...hourlyPoints.map((b) => b.scaledRev), 1));
  const inspectedHour = $derived(
    hourlyPoints.find((b) => b.hour === selectedHour) ??
      hourlyPoints.find((b) => b.isPeak) ??
      hourlyPoints[0]
  );

  function buildSmoothPath(coords: Array<{ x: number; y: number }>): string {
    if (coords.length === 0) return '';
    if (coords.length === 1) return `M ${coords[0].x} ${coords[0].y}`;
    let d = `M ${coords[0].x.toFixed(1)} ${coords[0].y.toFixed(1)}`;
    for (let i = 0; i < coords.length - 1; i++) {
      const p0 = coords[Math.max(0, i - 1)];
      const p1 = coords[i];
      const p2 = coords[i + 1];
      const p3 = coords[Math.min(coords.length - 1, i + 2)];
      const cp1x = p1.x + (p2.x - p0.x) / 6;
      const cp1y = p1.y + (p2.y - p0.y) / 6;
      const cp2x = p2.x - (p3.x - p1.x) / 6;
      const cp2y = p2.y - (p3.y - p1.y) / 6;
      d += ` C ${cp1x.toFixed(1)} ${cp1y.toFixed(1)}, ${cp2x.toFixed(1)} ${cp2y.toFixed(1)}, ${p2.x.toFixed(1)} ${p2.y.toFixed(1)}`;
    }
    return d;
  }

  const CHART_W = 560;
  const CHART_H = 185;
  const PAD_X = 24;
  const PAD_TOP = 32;
  const PAD_BOTTOM = 26;

  const splineGeometry = $derived.by(() => {
    const plotW = CHART_W - PAD_X * 2;
    const plotH = CHART_H - PAD_TOP - PAD_BOTTOM;
    const n = Math.max(1, hourlyPoints.length - 1);

    const revCoords = hourlyPoints.map((p, i) => ({
      ...p,
      x: PAD_X + (i / n) * plotW,
      y: PAD_TOP + plotH - (p.scaledRev / maxHourlyRev) * (plotH * 0.88)
    }));

    const cogsCoords = hourlyPoints.map((p, i) => ({
      x: PAD_X + (i / n) * plotW,
      y: PAD_TOP + plotH - (p.scaledCogs / maxHourlyRev) * (plotH * 0.88)
    }));

    return {
      revCoords,
      cogsCoords,
      revPath: buildSmoothPath(revCoords),
      cogsPath: buildSmoothPath(cogsCoords)
    };
  });

  const activeNode = $derived(
    splineGeometry.revCoords.find((n) => n.hour === inspectedHour.hour) ?? splineGeometry.revCoords[0]
  );
</script>

<section class="bento-card spline-card" aria-label="Analitik Penjualan Per Jam">
  <CardHeader title="Penjualan Per Jam" subtitle="Klik titik jam untuk inspeksi omzet & beban HPP">
    {#snippet action()}
      <Chip text={`Jam ${inspectedHour.hour}:00`} />
    {/snippet}
  </CardHeader>

  <div class="spline-svg-wrap">
    <svg viewBox={`0 0 ${CHART_W} ${CHART_H}`} class="spline-svg" role="img" aria-label="Grafik spline penjualan per jam">
      {#each splineGeometry.revCoords as pt}
        <line
          x1={pt.x}
          y1={PAD_TOP}
          x2={pt.x}
          y2={CHART_H - PAD_BOTTOM}
          stroke="var(--chart-grid)"
          stroke-dasharray="2 4"
        />
      {/each}

      <!-- COGS curve (Muted Stone) -->
      <path
        d={splineGeometry.cogsPath}
        fill="none"
        stroke="var(--chart-cogs)"
        stroke-width="2"
        stroke-linecap="round"
        stroke-dasharray="4 3"
      />

      <!-- Revenue curve (Wise Forest) -->
      <path
        d={splineGeometry.revPath}
        fill="none"
        stroke="var(--chart-rev)"
        stroke-width="2.8"
        stroke-linecap="round"
      />

      {#each splineGeometry.revCoords as pt}
        {@const isCurrent = pt.hour === inspectedHour.hour}
        <g
          class="chart-hit-group"
          onclick={() => (selectedHour = pt.hour)}
          onkeydown={(e) => {
            if (e.key === 'Enter' || e.key === ' ') {
              e.preventDefault();
              selectedHour = pt.hour;
            }
          }}
          role="button"
          tabindex="0"
          aria-label={`Jam ${pt.hour}:00 ${formatIDR(pt.scaledRev)}`}
        >
          <circle cx={pt.x} cy={pt.y} r="14" fill="transparent" />
          {#if isCurrent}
            <circle cx={pt.x} cy={pt.y} r="8" fill="var(--chart-rev-halo)" />
            <circle cx={pt.x} cy={pt.y} r="4.5" fill="var(--surface)" stroke="var(--chart-rev)" stroke-width="2.5" />
          {:else}
            <circle cx={pt.x} cy={pt.y} r="3" fill="var(--surface)" stroke="var(--chart-node-idle)" stroke-width="2" />
          {/if}

          <text
            x={pt.x}
            y={CHART_H - 6}
            text-anchor="middle"
            class="svg-hour-label bento-num"
            class:is-active={isCurrent}
          >
            {pt.hour}
          </text>
        </g>
      {/each}
    </svg>

    {#if activeNode}
      <div class="floating-node-pill">
        <span class="pill-hour bento-num">Jam {activeNode.hour}:00</span>
        <strong class="pill-rev bento-num">{formatIDR(activeNode.scaledRev)}</strong>
      </div>
    {/if}
  </div>

  <div class="spline-footer">
    <div class="legend-row">
      <span class="legend-item">
        <span class="legend-dot rev"></span>
        Omzet Kotor
      </span>
      <span class="legend-item">
        <span class="legend-dot cogs"></span>
        Estimasi HPP
      </span>
    </div>

    <div class="peak-callout">
      <div class="peak-num bento-display bento-num">{formatIDR(inspectedHour.scaledRev)}</div>
      <div class="peak-sub">{inspectedHour.isPeak ? 'Jam Puncak (Peak)' : `Traffic Jam ${inspectedHour.hour}:00`}</div>
    </div>
  </div>
</section>

<style>
  .spline-card {
    display: flex;
    flex-direction: column;
    justify-content: space-between;
  }

  .spline-svg-wrap {
    position: relative;
    width: 100%;
    padding-top: 0.25rem;
  }

  .spline-svg {
    width: 100%;
    height: auto;
    display: block;
    overflow: visible;
  }

  .chart-hit-group {
    cursor: pointer;
    outline: none;
  }

  .svg-hour-label {
    font-size: 11px;
    font-weight: 500;
    fill: var(--ink-muted);
    font-family: var(--font-sans);
  }

  .svg-hour-label.is-active {
    fill: var(--brand-forest);
    font-weight: 700;
  }

  .floating-node-pill {
    position: absolute;
    top: 2px;
    right: 8px;
    background-color: var(--surface);
    border: 1px solid var(--ring);
    border-radius: var(--radius-pill);
    padding: 0.3rem 0.75rem;
    box-shadow: var(--shadow-card);
    display: inline-flex;
    align-items: center;
    gap: 0.45rem;
    font-size: var(--text-xs);
  }

  .pill-hour {
    color: var(--ink-muted);
    font-weight: 600;
  }

  .pill-rev {
    color: var(--ink);
  }

  .spline-footer {
    display: flex;
    justify-content: space-between;
    align-items: flex-end;
    gap: 0.75rem;
    flex-wrap: wrap;
    margin-top: 0.75rem;
    padding-top: 0.75rem;
    border-top: 1px solid var(--ring);
  }

  .legend-row {
    display: flex;
    align-items: center;
    gap: 1rem;
    flex-wrap: wrap;
  }

  .legend-item {
    display: inline-flex;
    align-items: center;
    gap: 0.4rem;
    font-size: var(--text-xs);
    color: var(--ink-secondary);
    font-weight: 500;
  }

  .legend-dot {
    width: 9px;
    height: 9px;
    border-radius: 3px;
  }

  .legend-dot.rev {
    background-color: var(--chart-rev);
  }

  .legend-dot.cogs {
    background-color: var(--chart-cogs);
  }

  .peak-callout {
    text-align: right;
  }

  .peak-num {
    font-size: 1.25rem;
    font-weight: 700;
    color: var(--ink);
    line-height: 1.1;
  }

  .peak-sub {
    font-size: var(--text-2xs);
    color: var(--ink-muted);
  }

  @media (max-width: 639px) {
    .floating-node-pill {
      position: static;
      margin-top: 0.5rem;
    }

    .peak-callout {
      text-align: left;
    }
  }
</style>
