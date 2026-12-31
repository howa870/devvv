import React, { useMemo, useRef, useState } from 'react';
import {
  Download,
  Eye,
  FileJson,
  FolderOpen,
  RotateCcw,
  Trash2,
  Upload,
} from 'lucide-react';
import { tr } from '../../data/i18n';
import type { InstafionState } from '../../types';
import {
  countJsonEntries,
  downloadTextFile,
  formatBytes,
  formatTimestamp,
} from '../../utils/fontUtils';
import { ActionButton, Card, Modal, ScreenShell } from '../ui';

export function MetaConfigScreen({
  state,
  onUpdateState,
  onBack,
  onToast,
}: {
  state: InstafionState;
  onUpdateState: (fn: (prev: InstafionState) => InstafionState) => void;
  onBack: () => void;
  onToast: (msg: string) => void;
}) {
  const lang = state.language;
  const fileInputRef = useRef<HTMLInputElement>(null);
  const [viewerOpen, setViewerOpen] = useState(false);

  const parsedInfo = useMemo(() => {
    if (!state.metaConfigRaw) return null;
    try {
      const parsed: unknown = JSON.parse(state.metaConfigRaw);
      const entries = countJsonEntries(parsed);
      const pretty = JSON.stringify(parsed, null, 2);
      const size = new Blob([state.metaConfigRaw]).size;
      return { parsed, entries, pretty, size, valid: true as const };
    } catch {
      return {
        parsed: null,
        entries: 0,
        pretty: state.metaConfigRaw,
        size: new Blob([state.metaConfigRaw]).size,
        valid: false as const,
      };
    }
  }, [state.metaConfigRaw]);

  const handleImport = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    e.target.value = '';
    if (!file) return;
    try {
      const text = await file.text();
      const parsed: unknown = JSON.parse(text);
      const normalized = JSON.stringify(parsed);
      const count = countJsonEntries(parsed);
      const now = Date.now();
      onUpdateState((prev) => ({
        ...prev,
        metaConfigBackupRaw: prev.metaConfigRaw ?? prev.metaConfigBackupRaw,
        metaConfigBackupAt: prev.metaConfigRaw ? now : prev.metaConfigBackupAt,
        metaConfigRaw: normalized,
        metaConfigUpdatedAt: now,
      }));
      onToast(
        tr(
          lang,
          `Imported mc_overrides.json (${count} entries).`,
          `تم استيراد الملف (${count} عنصر).`
        )
      );
    } catch {
      onToast(
        tr(
          lang,
          'Invalid JSON file. Import cancelled.',
          'ملف JSON غير صالح. تم إلغاء الاستيراد.'
        )
      );
    }
  };

  const handleRestore = () => {
    if (!state.metaConfigBackupRaw) return;
    onUpdateState((prev) => ({
      ...prev,
      metaConfigRaw: prev.metaConfigBackupRaw,
      metaConfigUpdatedAt: Date.now(),
      metaConfigBackupRaw: null,
      metaConfigBackupAt: null,
    }));
    onToast(tr(lang, 'Backup restored.', 'تمت استعادة النسخة الاحتياطية.'));
  };

  const handleRemove = () => {
    if (!state.metaConfigRaw) return;
    const now = Date.now();
    onUpdateState((prev) => ({
      ...prev,
      metaConfigBackupRaw: prev.metaConfigRaw,
      metaConfigBackupAt: now,
      metaConfigRaw: null,
      metaConfigUpdatedAt: null,
    }));
    onToast(tr(lang, 'Overrides file removed (backup saved).', 'تم حذف الملف وحفظ نسخة احتياطية.'));
  };

  return (
    <ScreenShell
      lang={lang}
      title={tr(lang, 'MetaConfig', 'MetaConfig')}
      subtitle={tr(
        lang,
        'Import, inspect, back up, and export mc_overrides.json.',
        'استيراد وفحص ونسخ احتياطي وتصدير ملف mc_overrides.json.'
      )}
      onBack={onBack}
    >
      <input
        ref={fileInputRef}
        type="file"
        accept=".json,application/json"
        className="hidden"
        onChange={handleImport}
      />

      {/* Current file summary */}
      <Card>
        <div className="p-4">
          <div className="flex items-start gap-3">
            <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-[#8B5CF6]/15 text-[#8B5CF6]">
              <FileJson className="h-5 w-5" />
            </div>
            <div className="min-w-0 flex-1">
              <div className="text-[15px] font-bold text-[var(--v-text)]">
                mc_overrides.json
              </div>
              {parsedInfo ? (
                <div className="mt-1 space-y-0.5 text-[12.5px] text-[var(--v-sub)]">
                  <div className="font-mono tabular-nums">
                    {tr(lang, 'Entries', 'العناصر')}: {parsedInfo.entries} ·{' '}
                    {formatBytes(parsedInfo.size)}
                  </div>
                  {state.metaConfigUpdatedAt && (
                    <div className="font-mono tabular-nums">
                      {tr(lang, 'Updated', 'آخر تحديث')}:{' '}
                      {formatTimestamp(state.metaConfigUpdatedAt)}
                    </div>
                  )}
                </div>
              ) : (
                <p className="mt-1 text-[13px] text-[var(--v-sub)]">
                  {tr(
                    lang,
                    'No mc_overrides.json file imported yet.',
                    'لم يتم استيراد ملف mc_overrides.json بعد.'
                  )}
                </p>
              )}
            </div>
          </div>

          <div className="mt-4 flex flex-wrap gap-2">
            <ActionButton
              variant="violet"
              onClick={() => fileInputRef.current?.click()}
            >
              <Upload className="h-4 w-4" />
              {tr(lang, 'Import JSON', 'استيراد JSON')}
            </ActionButton>
            {parsedInfo && (
              <>
                <ActionButton
                  variant="secondary"
                  onClick={() => setViewerOpen(true)}
                >
                  <Eye className="h-4 w-4" />
                  {tr(lang, 'View contents', 'عرض المحتوى')}
                </ActionButton>
                <ActionButton
                  variant="primary"
                  onClick={() => {
                    downloadTextFile(
                      'mc_overrides.json',
                      parsedInfo.pretty,
                      'application/json'
                    );
                    onToast(tr(lang, 'Exported mc_overrides.json', 'تم تصدير الملف'));
                  }}
                >
                  <Download className="h-4 w-4" />
                  {tr(lang, 'Export', 'تصدير')}
                </ActionButton>
                <ActionButton variant="danger" onClick={handleRemove}>
                  <Trash2 className="h-4 w-4" />
                  {tr(lang, 'Remove', 'حذف')}
                </ActionButton>
              </>
            )}
          </div>
        </div>
      </Card>

      {/* Auto backup card */}
      <Card title={tr(lang, 'AUTO BACKUP', 'النسخة الاحتياطية التلقائية')}>
        <div className="p-4 pt-2">
          {state.metaConfigBackupRaw ? (
            <div className="flex flex-wrap items-center justify-between gap-3">
              <div className="text-[13px] text-[var(--v-sub)]">
                <div>{tr(lang, 'Previous file saved', 'تم حفظ الملف السابق')}</div>
                {state.metaConfigBackupAt && (
                  <div className="font-mono text-xs tabular-nums">
                    {formatTimestamp(state.metaConfigBackupAt)}
                  </div>
                )}
              </div>
              <ActionButton variant="secondary" onClick={handleRestore}>
                <RotateCcw className="h-4 w-4" />
                {tr(lang, 'Restore backup', 'استعادة النسخة')}
              </ActionButton>
            </div>
          ) : (
            <p className="text-[13px] text-[var(--v-sub)]">
              {tr(
                lang,
                'A backup is created automatically whenever you replace or remove mc_overrides.json.',
                'يتم إنشاء نسخة احتياطية تلقائياً عند استبدال أو حذف الملف.'
              )}
            </p>
          )}
        </div>
      </Card>

      {/* Virtual folder summary */}
      <Card title={tr(lang, 'STORAGE LOCATION', 'مسار التخزين')}>
        <div className="flex items-start gap-3 p-4 pt-2">
          <FolderOpen className="mt-0.5 h-4 w-4 shrink-0 text-[var(--v-sub)]" />
          <div className="space-y-1 text-[12.5px] text-[var(--v-sub)]">
            <div className="font-mono text-[var(--v-text)]">
              localStorage / instafion_web_state_v1 / metaConfigRaw
            </div>
            <p>
              {tr(
                lang,
                'On Android, Instafion writes directly to the app mobileconfig/mc_overrides.json folder. In the web companion, overrides stay locally in your browser storage.',
                'في نسخة أندرويد يُكتب الملف مباشرة داخل مجلد mobileconfig. في نسخة الويب يُحفظ محلياً في المتصفح.'
              )}
            </p>
          </div>
        </div>
      </Card>

      <Modal
        open={viewerOpen}
        title="mc_overrides.json"
        onClose={() => setViewerOpen(false)}
      >
        <pre className="max-h-[55vh] overflow-auto rounded-xl border border-[var(--v-border)] bg-[var(--v-bg)] p-3 font-mono text-[11.5px] leading-relaxed text-[var(--v-text)]">
          {parsedInfo?.pretty ?? ''}
        </pre>
        <div className="mt-4 flex justify-end gap-2">
          <ActionButton
            variant="secondary"
            onClick={async () => {
              if (!parsedInfo) return;
              await navigator.clipboard.writeText(parsedInfo.pretty);
              onToast(tr(lang, 'Copied JSON', 'تم نسخ JSON'));
            }}
          >
            {tr(lang, 'Copy', 'نسخ')}
          </ActionButton>
          <ActionButton variant="violet" onClick={() => setViewerOpen(false)}>
            {tr(lang, 'Close', 'إغلاق')}
          </ActionButton>
        </div>
      </Modal>
    </ScreenShell>
  );
}
