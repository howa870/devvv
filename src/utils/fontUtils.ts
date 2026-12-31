export type FontFileKind = 'ttf' | 'otf' | 'ttc' | 'unknown';

/** Inspect first 4 magic bytes matching ifl_a_look.java */
export function detectFontKind(buffer: ArrayBuffer): FontFileKind {
  const bytes = new Uint8Array(buffer.slice(0, 4));
  if (bytes.length < 4) return 'unknown';
  if (bytes[0] === 0x4f && bytes[1] === 0x54 && bytes[2] === 0x54 && bytes[3] === 0x4f) {
    return 'otf';
  }
  if (bytes[0] === 0x00 && bytes[1] === 0x01 && bytes[2] === 0x00 && bytes[3] === 0x00) {
    return 'ttf';
  }
  if (bytes[0] === 0x74 && bytes[1] === 0x74 && bytes[2] === 0x63 && bytes[3] === 0x66) {
    return 'ttc';
  }
  return 'unknown';
}

export function fontKindLabel(kind: FontFileKind): string {
  switch (kind) {
    case 'otf':
      return 'OpenType (CFF) .otf';
    case 'ttf':
      return 'TrueType .ttf';
    case 'ttc':
      return 'TrueType collection .ttc';
    default:
      return 'Font file';
  }
}

export function sanitizeFontFamily(name: string): string {
  return `InstafionFont_${name.replace(/[^a-zA-Z0-9_-]/g, '_')}`;
}

export async function loadFontFaceFromBuffer(
  family: string,
  buffer: ArrayBuffer
): Promise<boolean> {
  try {
    const face = new FontFace(family, buffer);
    const loaded = await face.load();
    document.fonts.add(loaded);
    return true;
  } catch {
    return false;
  }
}

export async function loadFontFaceFromUrl(
  family: string,
  url: string
): Promise<boolean> {
  try {
    const face = new FontFace(family, `url("${url}")`);
    const loaded = await face.load();
    document.fonts.add(loaded);
    return true;
  } catch {
    return false;
  }
}

/** Count JSON leaf entries matching ifl_a_metaconfig.java entries() */
export function countJsonEntries(value: unknown): number {
  if (value === null || value === undefined) return 0;
  if (Array.isArray(value)) {
    return value.reduce((sum: number, item) => {
      if (item !== null && typeof item === 'object') {
        return sum + countJsonEntries(item);
      }
      return sum + 1;
    }, 0);
  }
  if (typeof value === 'object') {
    return Object.values(value as Record<string, unknown>).reduce(
      (sum: number, item) => {
        if (item !== null && typeof item === 'object') {
          return sum + countJsonEntries(item);
        }
        return sum + 1;
      },
      0
    );
  }
  return 0;
}

export function formatBytes(bytes: number): string {
  if (bytes >= 1048576) return `${(bytes / 1048576).toFixed(2)} MB`;
  if (bytes >= 1024) return `${(bytes / 1024).toFixed(1)} KB`;
  return `${bytes} B`;
}

export function formatTimestamp(ms: number): string {
  const d = new Date(ms);
  const pad = (n: number) => String(n).padStart(2, '0');
  return `${d.getFullYear()}/${pad(d.getMonth() + 1)}/${pad(d.getDate())} ${pad(
    d.getHours()
  )}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`;
}

export function downloadTextFile(filename: string, content: string, mime = 'text/plain'): void {
  const blob = new Blob([content], { type: `${mime};charset=utf-8` });
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = filename;
  document.body.appendChild(a);
  a.click();
  document.body.removeChild(a);
  URL.revokeObjectURL(url);
}
