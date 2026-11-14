<script lang="ts">
  import Button from '../atoms/Button.svelte';
  import ProductThumb from '../atoms/ProductThumb.svelte';
  import { ImagePlus, Trash2, Upload } from '@lucide/svelte';

  let {
    id,
    label = 'Foto Produk',
    hint = 'PNG, JPG, WebP (Maks. 5 MB)',
    alt = 'Preview produk',
    value = $bindable<string | undefined>(undefined)
  }: {
    id: string;
    label?: string;
    hint?: string;
    alt?: string;
    value?: string;
  } = $props();

  let fileInputEl = $state<HTMLInputElement | null>(null);
  let isDragging = $state(false);
  let errorMsg = $state('');

  const MAX_FILE_BYTES = 5 * 1024 * 1024;
  const MAX_DIMENSION = 640;

  function resizeDataUrl(rawUrl: string): Promise<string> {
    return new Promise((resolve) => {
      const img = new window.Image();
      img.onload = () => {
        const largest = Math.max(img.width, img.height);
        if (largest <= MAX_DIMENSION) {
          resolve(rawUrl);
          return;
        }
        const scale = MAX_DIMENSION / largest;
        const canvas = document.createElement('canvas');
        canvas.width = Math.round(img.width * scale);
        canvas.height = Math.round(img.height * scale);
        const ctx = canvas.getContext('2d');
        if (!ctx) {
          resolve(rawUrl);
          return;
        }
        ctx.drawImage(img, 0, 0, canvas.width, canvas.height);
        resolve(canvas.toDataURL('image/webp', 0.86));
      };
      img.onerror = () => resolve(rawUrl);
      img.src = rawUrl;
    });
  }

  function processFile(file: File | undefined) {
    if (!file) return;
    errorMsg = '';

    if (!file.type.startsWith('image/')) {
      errorMsg = 'Format file harus berupa gambar PNG, JPG, atau WebP.';
      return;
    }

    if (file.size > MAX_FILE_BYTES) {
      errorMsg = 'Ukuran gambar terlalu besar. Maksimal 5 MB.';
      return;
    }

    const reader = new FileReader();
    reader.onload = async () => {
      if (typeof reader.result !== 'string') return;
      value = await resizeDataUrl(reader.result);
    };
    reader.onerror = () => {
      errorMsg = 'Gagal membaca file gambar. Coba pilih ulang.';
    };
    reader.readAsDataURL(file);
  }

  function handleFileChange(e: Event) {
    const input = e.currentTarget as HTMLInputElement;
    processFile(input.files?.[0]);
    input.value = '';
  }

  function handleDrop(e: DragEvent) {
    e.preventDefault();
    isDragging = false;
    processFile(e.dataTransfer?.files?.[0]);
  }

  function clearImage() {
    value = undefined;
    errorMsg = '';
    if (fileInputEl) fileInputEl.value = '';
  }
</script>

<div class="bento-field">
  <div class="bento-label-row">
    <label for={id} class="bento-label">{label}</label>
    <span class="bento-label-hint">Opsional</span>
  </div>

  <input
    bind:this={fileInputEl}
    {id}
    type="file"
    accept="image/png,image/jpeg,image/webp"
    class="sr-only-input"
    onchange={handleFileChange}
  />

  {#if value}
    <div
      class={`upload-preview-card ${isDragging ? 'is-dragging' : ''}`}
      ondragover={(e) => {
        e.preventDefault();
        isDragging = true;
      }}
      ondragleave={() => (isDragging = false)}
      ondrop={handleDrop}
      role="group"
      aria-label="Preview foto produk"
    >
      <ProductThumb src={value} {alt} size="lg" />

      <div class="preview-meta">
        <span class="preview-title">Foto menu tersimpan</span>
        <span class="preview-hint">Seret foto baru atau klik Ganti</span>
      </div>

      <div class="preview-actions">
        <Button variant="subtle" size="sm" onclick={() => fileInputEl?.click()}>
          <Upload size={13} strokeWidth={2.1} />
          <span>Ganti</span>
        </Button>
        <Button
          variant="icon"
          onclick={clearImage}
          ariaLabel="Hapus foto menu"
          title="Hapus foto menu"
        >
          <Trash2 size={14} strokeWidth={2} />
        </Button>
      </div>
    </div>
  {:else}
    <button
      type="button"
      class={`upload-dropzone ${isDragging ? 'is-dragging' : ''}`}
      onclick={() => fileInputEl?.click()}
      ondragover={(e) => {
        e.preventDefault();
        isDragging = true;
      }}
      ondragleave={() => (isDragging = false)}
      ondrop={handleDrop}
    >
      <span class="upload-icon-badge" aria-hidden="true">
        <ImagePlus size={18} strokeWidth={1.9} />
      </span>
      <span class="upload-copy">
        <strong>Pilih atau seret foto produk</strong>
        <span>{hint}</span>
      </span>
    </button>
  {/if}

  {#if errorMsg}
    <p class="upload-error" role="alert">{errorMsg}</p>
  {/if}
</div>

<style>
  .sr-only-input {
    position: absolute;
    width: 1px;
    height: 1px;
    padding: 0;
    margin: -1px;
    overflow: hidden;
    clip: rect(0, 0, 0, 0);
    white-space: nowrap;
    border: 0;
  }

  .upload-dropzone {
    width: 100%;
    display: flex;
    align-items: center;
    gap: 0.85rem;
    padding: 0.85rem 1rem;
    background-color: var(--surface-subtle);
    border: 1.5px dashed var(--ring-strong);
    border-radius: var(--radius-md);
    cursor: pointer;
    text-align: left;
    transition:
      border-color var(--motion-fast),
      background-color var(--motion-fast);
  }

  .upload-dropzone:hover,
  .upload-dropzone.is-dragging,
  .upload-preview-card.is-dragging {
    border-color: var(--brand-forest);
    background-color: var(--brand-tint);
  }

  .upload-dropzone:focus-visible {
    outline: none;
    border-color: var(--focus-ring);
    box-shadow: 0 0 0 3px var(--focus-halo);
  }

  .upload-icon-badge {
    width: 40px;
    height: 40px;
    border-radius: var(--radius-md);
    background-color: var(--surface);
    border: 1px solid var(--ring);
    color: var(--brand-forest);
    display: inline-flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
  }

  .upload-copy {
    display: flex;
    flex-direction: column;
    gap: 0.15rem;
    min-width: 0;
  }

  .upload-copy strong {
    font-size: var(--text-body);
    font-weight: 600;
    color: var(--ink);
  }

  .upload-copy span {
    font-size: var(--text-xs);
    color: var(--ink-muted);
  }

  .upload-preview-card {
    display: flex;
    align-items: center;
    gap: 0.75rem;
    padding: 0.625rem 0.75rem;
    background-color: var(--surface-subtle);
    border: 1px solid var(--ring);
    border-radius: var(--radius-md);
    transition:
      border-color var(--motion-fast),
      background-color var(--motion-fast);
  }

  .preview-meta {
    flex: 1;
    min-width: 0;
    display: flex;
    flex-direction: column;
    gap: 0.125rem;
  }

  .preview-title {
    font-size: var(--text-body);
    font-weight: 600;
    color: var(--ink);
  }

  .preview-hint {
    font-size: var(--text-xs);
    color: var(--ink-muted);
  }

  .preview-actions {
    display: flex;
    align-items: center;
    gap: 0.4rem;
    flex-shrink: 0;
  }

  .upload-error {
    margin: 0.4rem 0 0;
    font-size: var(--text-xs);
    font-weight: 500;
    color: var(--status-danger-fg);
  }
</style>
