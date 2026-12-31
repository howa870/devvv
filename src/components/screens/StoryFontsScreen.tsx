import React, { useRef, useState } from 'react';
import { Trash2, Upload } from 'lucide-react';
import type { InstafionState, StoryFontItem } from '../../types';
import { tr } from '../../data/i18n';
import { ActionButton, Card, ScreenShell } from '../ui';
import {
  detectFontKind,
  formatBytes,
  loadFontFaceFromBuffer,
  sanitizeFontFamily,
} from '../../utils/fontUtils';

export function StoryFontsScreen({
  state,
  onBack,
  onAddStoryFonts,
  onRemoveStoryFont,
  onClearStoryFonts,
  onToast,
}: {
  state: InstafionState;
  onBack: () => void;
  onAddStoryFonts: (items: StoryFontItem[]) => void;
  onRemoveStoryFont: (id: string) => void;
  onClearStoryFonts: () => void;
  onToast: (msg: string) => void;
}) {
  const lang = state.language;
  const inputRef = useRef<HTMLInputElement>(null);
  const [busy, setBusy] = useState(false);

  const handleFiles = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const files = Array.from(e.target.files ?? []);
    e.target.value = '';
    if (files.length === 0) return;

    setBusy(true);
    let added = 0;
    let existing = 0;
    let rejected = 0;
    const newItems: StoryFontItem[] = [];
    const existingNames = new Set(state.storyFonts.map((f) => f.name.toLowerCase()));

    for (const file of files) {
      if (existingNames.has(file.name.toLowerCase())) {
        existing += 1;
        continue;
      }
      const buffer = await file.arrayBuffer();
      const kind = detectFontKind(buffer);
      if (kind === 'unknown' && !/\.(ttf|otf|ttc)$/i.test(file.name)) {
        rejected += 1;
        continue;
      }
      const family = sanitizeFontFamily(`Story_${file.name}`);
      await loadFontFaceFromBuffer(family, buffer);
      newItems.push({
        id: `sf_${Date.now()}_${added}`,
        name: file.name,
        size: file.size,
        family,
        addedAt: Date.now(),
      });
      existingNames.add(file.name.toLowerCase());
      added += 1;
    }

    if (newItems.length > 0) onAddStoryFonts(newItems);
    setBusy(false);
    onToast(
      tr(
        lang,
        `Added ${added} · already there ${existing} · rejected ${rejected}`,
        `تمت إضافة ${added} · موجود مسبقاً ${existing} · مرفوض ${rejected}`
      )
    );
  };

  return (
    <ScreenShell
      lang={lang}
      title={tr(lang, 'Story fonts', 'خطوط الستوري')}
      subtitle={tr(
        lang,
        "Pick as many .ttf or .otf fonts as you like at once. In the story text tool your fonts appear right above Instagram's fonts.",
        'يمكنك إضافة عدة ملفات خطوط .ttf أو .otf دفعة واحدة مع معاينة فورية.'
      )}
      onBack={onBack}
    >
      <input
        ref={inputRef}
        type="file"
        multiple
        accept=".ttf,.otf,.ttc"
        className="hidden"
        onChange={handleFiles}
      />

      <div className="flex flex-wrap gap-2">
        <ActionButton
          variant="primary"
          disabled={busy}
          onClick={() => inputRef.current?.click()}
        >
          <Upload className="h-4 w-4" />
          <span>{tr(lang, 'Add fonts', 'إضافة خطوط')}</span>
        </ActionButton>
        <ActionButton
          variant="danger"
          disabled={state.storyFonts.length === 0 || busy}
          onClick={() => {
            onClearStoryFonts();
            onToast(tr(lang, 'All story fonts removed.', 'تم حذف جميع خطوط الستوري.'));
          }}
        >
          <Trash2 className="h-4 w-4" />
          <span>{tr(lang, 'Delete all', 'حذف الكل')}</span>
        </ActionButton>
      </div>

      <p className="font-mono text-xs tabular-nums text-[var(--v-sub)]">
        {state.storyFonts.length === 0
          ? tr(lang, 'No fonts yet. Add .ttf or .otf files.', 'لا توجد خطوط بعد. أضف ملفات .ttf أو .otf.')
          : tr(lang, `${state.storyFonts.length} fonts`, `${state.storyFonts.length} خط`)}
      </p>

      {state.storyFonts.length > 0 && (
        <div className="grid gap-3 sm:grid-cols-2">
          {state.storyFonts.map((f, idx) => (
            <Card key={f.id} className="p-3.5">
              <div
                className="flex h-[68px] items-center justify-center rounded-xl bg-black/15 px-3 text-[24px] text-[var(--v-text)] dark:bg-white/[0.05]"
                style={{ fontFamily: `"${f.family}", sans-serif` }}
              >
                Instafion · انستافيون
              </div>
              <div className="mt-2.5 flex items-center justify-between gap-2">
                <div className="min-w-0">
                  <div className="truncate text-sm font-medium text-[var(--v-text)]">
                    {idx + 1}. {f.name.replace(/\.[^.]+$/, '')}
                  </div>
                  <div className="font-mono text-[11px] tabular-nums text-[var(--v-sub)]">
                    {formatBytes(f.size)}
                  </div>
                </div>
                <button
                  type="button"
                  onClick={() => onRemoveStoryFont(f.id)}
                  aria-label="Delete font"
                  className="flex h-9 w-9 shrink-0 items-center justify-center rounded-xl text-[#ED4956] transition-colors hover:bg-[#ED4956]/15"
                >
                  <Trash2 className="h-4 w-4" />
                </button>
              </div>
            </Card>
          ))}
        </div>
      )}
    </ScreenShell>
  );
}
