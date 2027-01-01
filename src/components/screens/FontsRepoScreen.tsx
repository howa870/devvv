import React, { useEffect, useMemo, useState } from 'react';
import { Check, Download, Search, Smile, Type } from 'lucide-react';
import type { FontCatalogItem, FontCatalogManifest, VenistaState } from '../../types';
import { tr } from '../../data/i18n';
import { ActionButton, Card, ScreenShell } from '../ui';
import {
  detectFontKind,
  formatBytes,
  loadFontFaceFromBuffer,
  sanitizeFontFamily,
} from '../../utils/fontUtils';

function resolveLocalAsset(rawUrl: string, folder: 'previews' | 'files'): string {
  const filename = rawUrl.split('/').pop()?.split('?')[0] ?? '';
  if (!filename) return rawUrl;
  // Use bundled local asset for repo fonts/previews; keep Google fonts URL for external items
  if (rawUrl.includes('WWGTR-Insta')) {
    return `/fonts/${folder}/${filename}`;
  }
  if (folder === 'previews') {
    return `/fonts/previews/${filename}`;
  }
  return rawUrl;
}

export function FontsRepoScreen({
  state,
  onBack,
  onSetTextFont,
  onSetEmojiFont,
  onToast,
}: {
  state: VenistaState;
  onBack: () => void;
  onSetTextFont: (font: VenistaState['textFont']) => void;
  onSetEmojiFont: (font: VenistaState['emojiFont']) => void;
  onToast: (msg: string) => void;
}) {
  const lang = state.language;
  const [items, setItems] = useState<FontCatalogItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [query, setQuery] = useState('');
  const [filterKind, setFilterKind] = useState<'all' | 'font' | 'emoji'>('all');
  const [progressMap, setProgressMap] = useState<Record<string, number>>({});
  const [appliedName, setAppliedName] = useState<Record<string, boolean>>({});
  const [brokenThumbs, setBrokenThumbs] = useState<Record<string, boolean>>({});

  useEffect(() => {
    let active = true;
    fetch('/fonts/manifest.json')
      .then((res) => {
        if (!res.ok) throw new Error('Failed to load manifest');
        return res.json() as Promise<FontCatalogManifest>;
      })
      .then((data) => {
        if (active) setItems(Array.isArray(data.items) ? data.items : []);
      })
      .catch(() => {
        if (active) {
          setError(
            tr(
              lang,
              "Couldn't reach the store — check your connection",
              'تعذر الوصول إلى المتجر'
            )
          );
        }
      })
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => {
      active = false;
    };
  }, [lang]);

  const filtered = useMemo(() => {
    const q = query.trim().toLowerCase();
    return items.filter((it) => {
      if (filterKind === 'font' && it.kind !== 'font') return false;
      if (filterKind === 'emoji' && it.kind !== 'emoji') return false;
      if (q && !it.name.toLowerCase().includes(q)) return false;
      return true;
    });
  }, [items, query, filterKind]);

  const handleDownloadAndApply = async (item: FontCatalogItem) => {
    const key = `${item.kind}:${item.name}`;
    const targetUrl = resolveLocalAsset(item.url, 'files');
    setProgressMap((prev) => ({ ...prev, [key]: 12 }));

    try {
      const res = await fetch(targetUrl);
      if (!res.ok) throw new Error(`HTTP ${res.status}`);
      setProgressMap((prev) => ({ ...prev, [key]: 45 }));

      const buffer = await res.arrayBuffer();
      setProgressMap((prev) => ({ ...prev, [key]: 80 }));

      const kind = detectFontKind(buffer);
      const family = sanitizeFontFamily(item.name);
      await loadFontFaceFromBuffer(family, buffer);

      const fontInfo = {
        name: item.name,
        family,
        size: buffer.byteLength || item.size,
        kind,
        sourceUrl: targetUrl,
        appliedAt: Date.now(),
      };

      if (item.kind === 'emoji') {
        onSetEmojiFont(fontInfo);
      } else {
        onSetTextFont(fontInfo);
      }

      setProgressMap((prev) => {
        const next = { ...prev };
        delete next[key];
        return next;
      });
      setAppliedName((prev) => ({ ...prev, [key]: true }));
      onToast(
        tr(
          lang,
          `Applied ${item.name}.`,
          `تم تطبيق ${item.name} بنجاح.`
        )
      );
    } catch {
      setProgressMap((prev) => {
        const next = { ...prev };
        delete next[key];
        return next;
      });
      onToast(
        tr(
          lang,
          'Font file is not bundled locally or could not be fetched.',
          'تعذر تحميل ملف الخط.'
        )
      );
    }
  };

  return (
    <ScreenShell
      lang={lang}
      title={tr(lang, 'Fonts & emoji store', 'متجر الخطوط والإيموجي')}
      subtitle={tr(
        lang,
        'Previews load without downloading the whole font; tapping download fetches it in the background with a progress bar, then sets it.',
        'تُعرض المعاينات دون تنزيل كامل الخط؛ عند الضغط على تحميل يُنزّل ويُطبّق مباشرة.'
      )}
      onBack={onBack}
    >
      {/* Search & Filter */}
      <div className="space-y-2.5">
        <div className="relative">
          <Search className="pointer-events-none absolute start-3.5 top-1/2 h-4 w-4 -translate-y-1/2 text-[var(--v-sub)]" />
          <input
            type="text"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder={tr(lang, 'Search fonts…', 'بحث…')}
            className="w-full rounded-[14px] border border-[var(--v-border)] bg-[var(--v-card)] py-2.5 ps-10 pe-4 text-sm text-[var(--v-text)] placeholder:text-[var(--v-sub)] focus:border-[#0095F6] focus:outline-none"
          />
        </div>

        <div className="flex items-center gap-2">
          {(
            [
              { id: 'all', label: tr(lang, 'All', 'الكل') },
              { id: 'font', label: tr(lang, 'Fonts', 'خطوط') },
              { id: 'emoji', label: tr(lang, 'Emoji', 'إيموجي') },
            ] as const
          ).map((tab) => {
            const active = filterKind === tab.id;
            return (
              <button
                key={tab.id}
                type="button"
                onClick={() => setFilterKind(tab.id)}
                className={`min-h-[36px] rounded-[14px] px-4 py-1.5 text-[13px] font-semibold transition-colors whitespace-nowrap shrink-0 ${
                  active
                    ? 'bg-[#0095F6] text-white'
                    : 'border border-[var(--v-border)] bg-[var(--v-card)] text-[var(--v-text)] hover:bg-[var(--v-card-hover)]'
                }`}
              >
                {tab.label}
              </button>
            );
          })}
          <span className="ms-auto font-mono text-xs tabular-nums text-[var(--v-sub)]">
            {filtered.length}
          </span>
        </div>
      </div>

      {loading ? (
        <p className="py-12 text-center text-sm text-[var(--v-sub)]">
          {tr(lang, 'Loading…', 'جارٍ التحميل…')}
        </p>
      ) : error ? (
        <p className="py-12 text-center text-sm text-[#ED4956]">{error}</p>
      ) : filtered.length === 0 ? (
        <p className="py-12 text-center text-sm text-[var(--v-sub)]">
          {tr(lang, 'No items in the store yet', 'لا توجد عناصر مطابقة')}
        </p>
      ) : (
        <div className="grid gap-3 sm:grid-cols-2">
          {filtered.map((item) => {
            const key = `${item.kind}:${item.name}`;
            const isEmoji = item.kind === 'emoji';
            const previewSrc = resolveLocalAsset(item.preview, 'previews');
            const pct = progressMap[key];
            const busy = pct !== undefined;
            const isApplied =
              appliedName[key] ||
              (isEmoji
                ? state.emojiFont?.name === item.name
                : state.textFont?.name === item.name);

            return (
              <Card key={`${key}_${item.url}`} className="flex flex-col justify-between p-3.5">
                <div>
                  <div className="flex items-start justify-between gap-2">
                    <h3 className="truncate text-[15px] font-bold text-[var(--v-text)]">
                      {item.name}
                    </h3>
                    <div className="flex items-center gap-1.5 font-mono text-xs tabular-nums text-[var(--v-sub)] shrink-0">
                      {isEmoji ? (
                        <Smile className="h-3.5 w-3.5" />
                      ) : (
                        <Type className="h-3.5 w-3.5" />
                      )}
                      <span>{formatBytes(item.size)}</span>
                    </div>
                  </div>
                  {item.by && (
                    <p className="mt-0.5 truncate text-[11px] text-[var(--v-sub)]">
                      {item.by}
                    </p>
                  )}

                  {/* Preview */}
                  <div className="mt-2.5 flex h-[72px] items-center justify-center overflow-hidden rounded-xl bg-black/15 px-3 dark:bg-white/[0.06]">
                    {!brokenThumbs[key] ? (
                      <img
                        src={previewSrc}
                        alt={`${item.name} preview`}
                        loading="lazy"
                        referrerPolicy="no-referrer"
                        onError={() =>
                          setBrokenThumbs((prev) => ({ ...prev, [key]: true }))
                        }
                        className="max-h-full max-w-full object-contain"
                      />
                    ) : (
                      <span className="truncate text-lg font-medium text-[var(--v-text)]">
                        {isEmoji ? '😀 ❤️ 🔥 👍' : 'أبجد هوز — Aa Bb'}
                      </span>
                    )}
                  </div>
                </div>

                <div className="mt-3 space-y-2">
                  {busy && (
                    <div className="h-1.5 w-full overflow-hidden rounded-full bg-white/10">
                      <div
                        className="h-full bg-[#0095F6] transition-all duration-150"
                        style={{ width: `${pct}%` }}
                      />
                    </div>
                  )}
                  <ActionButton
                    variant={isApplied ? 'success' : 'primary'}
                    disabled={busy}
                    onClick={() => handleDownloadAndApply(item)}
                    className="w-full"
                  >
                    {isApplied ? (
                      <>
                        <Check className="h-4 w-4" />
                        <span>{tr(lang, 'Applied', 'مطبّق')}</span>
                      </>
                    ) : busy ? (
                      <span>{tr(lang, 'Downloading…', 'جارٍ التحميل…')}</span>
                    ) : (
                      <>
                        <Download className="h-4 w-4" />
                        <span>{tr(lang, 'Download', 'تحميل')}</span>
                      </>
                    )}
                  </ActionButton>
                </div>
              </Card>
            );
          })}
        </div>
      )}
    </ScreenShell>
  );
}
