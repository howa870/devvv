import React, { useMemo, useRef, useState } from 'react';
import { Trash2, Upload } from 'lucide-react';
import type { DmHistoryEntry, InstafionState } from '../../types';
import { tr } from '../../data/i18n';
import { ActionButton, Card, Modal, ScreenShell } from '../ui';
import { formatTimestamp } from '../../utils/fontUtils';

export function DmHistoryScreen({
  state,
  onBack,
  onAddEntries,
  onClear,
  onToast,
}: {
  state: InstafionState;
  onBack: () => void;
  onAddEntries: (entries: DmHistoryEntry[]) => void;
  onClear: () => void;
  onToast: (msg: string) => void;
}) {
  const lang = state.language;
  const [filter, setFilter] = useState<'all' | 'deleted' | 'edited'>('all');
  const [selected, setSelected] = useState<DmHistoryEntry | null>(null);
  const inputRef = useRef<HTMLInputElement>(null);

  const items = useMemo(() => {
    if (filter === 'all') return state.dmHistory;
    return state.dmHistory.filter((e) => e.status === filter);
  }, [state.dmHistory, filter]);

  const handleImportJson = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    e.target.value = '';
    if (!file) return;
    try {
      const parsed = JSON.parse(await file.text()) as DmHistoryEntry[];
      if (!Array.isArray(parsed)) throw new Error('Expected JSON array');
      const normalized: DmHistoryEntry[] = parsed.map((raw, i) => ({
        id: raw.id || `dm_${Date.now()}_${i}`,
        thread: raw.thread || 'imported',
        sender: raw.sender || 'unknown',
        status: raw.status === 'edited' ? 'edited' : 'deleted',
        type: raw.type || 'text',
        text: raw.text ?? '',
        oldText: raw.oldText,
        sentAt: Number(raw.sentAt) || Date.now(),
        noticedAt: Number(raw.noticedAt) || Date.now(),
      }));
      onAddEntries(normalized);
      onToast(tr(lang, `Imported ${normalized.length} entries`, `تم استيراد ${normalized.length} عنصر`));
    } catch {
      onToast(tr(lang, 'Invalid JSON file', 'ملف JSON غير صالح'));
    }
  };

  return (
    <ScreenShell
      lang={lang}
      title={tr(lang, 'Deleted and edited messages', 'الرسائل المحذوفة والمعدلة')}
      onBack={onBack}
      headerRight={
        <div className="flex gap-2">
          <input
            ref={inputRef}
            type="file"
            accept=".json,application/json"
            className="hidden"
            onChange={handleImportJson}
          />
          <ActionButton variant="secondary" onClick={() => inputRef.current?.click()}>
            <Upload className="h-4 w-4" />
            <span>{tr(lang, 'Import', 'استيراد')}</span>
          </ActionButton>
          <ActionButton
            variant="danger"
            disabled={state.dmHistory.length === 0}
            onClick={() => {
              onClear();
              onToast(tr(lang, 'History cleared.', 'تم مسح السجل.'));
            }}
          >
            <Trash2 className="h-4 w-4" />
            <span>{tr(lang, 'Clear', 'مسح')}</span>
          </ActionButton>
        </div>
      }
    >
      <div className="flex flex-wrap gap-2">
        {(
          [
            { id: 'all', label: tr(lang, 'All', 'الكل') },
            { id: 'deleted', label: tr(lang, 'Deleted', 'المحذوفة') },
            { id: 'edited', label: tr(lang, 'Edited', 'المعدلة') },
          ] as const
        ).map((chip) => (
          <button
            key={chip.id}
            type="button"
            onClick={() => setFilter(chip.id)}
            className={`min-h-[38px] rounded-[18px] px-4 py-1.5 text-[13.5px] font-semibold transition-colors ${
              filter === chip.id
                ? 'bg-[#0095F6] text-white'
                : 'border border-[var(--v-border)] bg-[var(--v-card)] text-[var(--v-text)] hover:bg-[var(--v-card-hover)]'
            }`}
          >
            {chip.label}
          </button>
        ))}
      </div>

      {items.length === 0 ? (
        <Card className="p-6 text-sm leading-relaxed text-[var(--v-sub)]">
          {tr(
            lang,
            'Nothing yet. Messages are noticed while Instagram is running; open your chats once so they are stored, or import a JSON export.',
            'لا توجد رسائل بعد. يتم رصد الرسائل أثناء تشغيل انستجرام، أو يمكنك استيراد ملف JSON.'
          )}
        </Card>
      ) : (
        <div className="space-y-2.5">
          {items.map((entry) => (
            <Card key={entry.id} className="p-4 transition-colors hover:bg-[var(--v-card-hover)]">
              <button
                type="button"
                onClick={() => setSelected(entry)}
                className="w-full text-start"
              >
                <div className="flex items-center gap-2 text-xs font-bold tracking-wider">
                  <span
                    className={
                      entry.status === 'deleted' ? 'text-[#ED4956]' : 'text-[#F59E0B]'
                    }
                  >
                    {entry.status === 'deleted'
                      ? tr(lang, 'DELETED', 'محذوفة')
                      : tr(lang, 'EDITED', 'معدلة')}
                  </span>
                  <span aria-hidden="true" className="text-[var(--v-sub)]">·</span>
                  <span className="font-mono tabular-nums text-[var(--v-sub)]">
                    {formatTimestamp(entry.noticedAt)}
                  </span>
                </div>
                <div className="mt-1 text-xs text-[var(--v-sub)]">
                  {tr(lang, 'Sent', 'أُرسلت')} {formatTimestamp(entry.sentAt)} · {entry.sender} ·{' '}
                  {entry.thread.slice(0, 8)}
                </div>
                {entry.status === 'edited' ? (
                  <div className="mt-2 space-y-1 text-sm">
                    <div className="text-[var(--v-sub)]">
                      {tr(lang, 'Before', 'قبل')}: {entry.oldText ?? '-'}
                    </div>
                    <div className="font-medium text-[var(--v-text)]">
                      {tr(lang, 'After', 'بعد')}: {entry.text || '-'}
                    </div>
                  </div>
                ) : (
                  <div className="mt-2 text-sm text-[var(--v-text)]">
                    {entry.text || `[${entry.type}]`}
                  </div>
                )}
              </button>
            </Card>
          ))}
        </div>
      )}

      <Modal
        open={selected !== null}
        title={tr(lang, 'Saved chat', 'تفاصيل الرسالة')}
        onClose={() => setSelected(null)}
      >
        {selected && (
          <div className="space-y-2.5 text-sm">
            <div>
              <span className="text-[var(--v-sub)]">{tr(lang, 'Sender', 'المرسل')}: </span>
              <span>{selected.sender}</span>
            </div>
            <div>
              <span className="text-[var(--v-sub)]">{tr(lang, 'Sent', 'وقت الإرسال')}: </span>
              <span className="font-mono tabular-nums">{formatTimestamp(selected.sentAt)}</span>
            </div>
            <div>
              <span className="text-[var(--v-sub)]">{tr(lang, 'Type', 'النوع')}: </span>
              <span>{selected.type}</span>
            </div>
            {selected.oldText && (
              <div className="rounded-xl bg-black/15 p-3">
                <div className="mb-1 text-xs font-semibold text-[var(--v-sub)]">
                  {tr(lang, 'Before', 'النسخة السابقة')}
                </div>
                <div>{selected.oldText}</div>
              </div>
            )}
            <div className="rounded-xl bg-black/15 p-3">
              <div className="mb-1 text-xs font-semibold text-[var(--v-sub)]">
                {selected.status === 'edited'
                  ? tr(lang, 'After', 'النص الحالي')
                  : tr(lang, 'Message', 'الرسالة')}
              </div>
              <div>{selected.text || `[${selected.type}]`}</div>
            </div>
          </div>
        )}
      </Modal>
    </ScreenShell>
  );
}
