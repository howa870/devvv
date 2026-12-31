import type { AppIconId } from '../types';

export interface AppIconDef {
  id: AppIconId;
  nameAr: string;
  nameEn: string;
  descAr: string;
  descEn: string;
  bg: [string, string, string?];
  fg: string;
  accent: string;
  ring?: string;
}

export const APP_ICONS: AppIconDef[] = [
  {
    id: 'aurora',
    nameAr: 'الشفق',
    nameEn: 'Aurora',
    descAr: 'بنفسجي ووردي مع لمعان ناعم',
    descEn: 'Violet & rose gradient',
    bg: ['#5B21B6', '#BE185D', '#F59E0B'],
    fg: '#FFFFFF',
    accent: '#FDE68A',
  },
  {
    id: 'obsidian',
    nameAr: 'أوبسيديان',
    nameEn: 'Obsidian',
    descAr: 'أسود فاخر مع إطار فضي',
    descEn: 'Luxury dark matte',
    bg: ['#0A0B0F', '#1E2230'],
    fg: '#F8FAFC',
    accent: '#8B5CF6',
    ring: '#334155',
  },
  {
    id: 'sunset',
    nameAr: 'الغروب',
    nameEn: 'Sunset',
    descAr: 'تدرج دافئ يشبه الكلاسيك',
    descEn: 'Warm classic sunset',
    bg: ['#F97316', '#EC4899', '#7C3AED'],
    fg: '#FFFFFF',
    accent: '#FEF08A',
  },
  {
    id: 'emerald',
    nameAr: 'الزمرد',
    nameEn: 'Emerald',
    descAr: 'أخضر هادئ وعصري',
    descEn: 'Clean emerald green',
    bg: ['#064E3B', '#10B981'],
    fg: '#FFFFFF',
    accent: '#A7F3D0',
  },
  {
    id: 'crimson',
    nameAr: 'القرمزي',
    nameEn: 'Crimson',
    descAr: 'أحمر داكن متدرج',
    descEn: 'Deep crimson red',
    bg: ['#7F1D1D', '#E11D48'],
    fg: '#FFFFFF',
    accent: '#FECDD3',
  },
  {
    id: 'cyber',
    nameAr: 'سايبر',
    nameEn: 'Cyber',
    descAr: 'نيون سماوي وأرجواني',
    descEn: 'Cyan & violet glow',
    bg: ['#0F172A', '#0284C7', '#7C3AED'],
    fg: '#E0F2FE',
    accent: '#22D3EE',
  },
  {
    id: 'gold',
    nameAr: 'الذهبي',
    nameEn: 'Royal Gold',
    descAr: 'أسود ملكي مع ذهبي',
    descEn: 'Black & metallic gold',
    bg: ['#18181B', '#27272A'],
    fg: '#FBBF24',
    accent: '#FDE68A',
    ring: '#B45309',
  },
  {
    id: 'ice',
    nameAr: 'الثلجي',
    nameEn: 'Frost Ice',
    descAr: 'أبيض لؤلؤي مع أزرق فاتح',
    descEn: 'Pearlescent sky frost',
    bg: ['#E0F2FE', '#FFFFFF', '#C7D2FE'],
    fg: '#1E293B',
    accent: '#0284C7',
    ring: '#CBD5E1',
  },
  {
    id: 'plum',
    nameAr: 'البرقوقي',
    nameEn: 'Midnight Plum',
    descAr: 'ليلي عميق بدرجات الخوخي',
    descEn: 'Deep plum night',
    bg: ['#1E1B4B', '#6B21A8', '#9D174D'],
    fg: '#F5F3FF',
    accent: '#E879F9',
  },
  {
    id: 'minimal',
    nameAr: 'مينيمال',
    nameEn: 'Minimal Line',
    descAr: 'تصميم خطوط نقي وبسيط',
    descEn: 'Clean monochrome frame',
    bg: ['#111827', '#111827'],
    fg: '#F9FAFB',
    accent: '#9CA3AF',
    ring: '#374151',
  },
];

export function getAppIcon(id: AppIconId): AppIconDef {
  return APP_ICONS.find((icon) => icon.id === id) ?? APP_ICONS[0];
}

export function buildIconSvg(id: AppIconId, size = 128): string {
  const def = getAppIcon(id);
  const stop3 = def.bg[2] ? `<stop offset="100%" stop-color="${def.bg[2]}"/>` : '';
  const midOffset = def.bg[2] ? '52%' : '100%';
  const ringEl = def.ring
    ? `<rect x="4" y="4" width="120" height="120" rx="28" fill="none" stroke="${def.ring}" stroke-width="3"/>`
    : '';
  const minimalDot = id === 'minimal' ? 4.5 : 6;
  const strokeW = id === 'minimal' ? 6.5 : 8;

  return `<svg xmlns="http://www.w3.org/2000/svg" width="${size}" height="${size}" viewBox="0 0 128 128">
  <defs>
    <linearGradient id="g-${id}" x1="0%" y1="100%" x2="100%" y2="0%">
      <stop offset="0%" stop-color="${def.bg[0]}"/>
      <stop offset="${midOffset}" stop-color="${def.bg[1]}"/>
      ${stop3}
    </linearGradient>
  </defs>
  <rect width="128" height="128" rx="30" fill="url(#g-${id})"/>
  ${ringEl}
  <rect x="24" y="24" width="80" height="80" rx="22" fill="none" stroke="${def.fg}" stroke-width="${strokeW}"/>
  <circle cx="64" cy="64" r="19" fill="none" stroke="${def.fg}" stroke-width="${strokeW}"/>
  <circle cx="88.5" cy="39.5" r="${minimalDot}" fill="${def.accent}"/>
</svg>`;
}

export function getIconDataUrl(id: AppIconId): string {
  return `data:image/svg+xml;charset=utf-8,${encodeURIComponent(buildIconSvg(id, 128))}`;
}

export function applyFavicon(id: AppIconId): void {
  const link = document.getElementById('instafion-favicon') as HTMLLinkElement | null;
  if (link) {
    link.href = getIconDataUrl(id);
  }
}
