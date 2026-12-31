import React, { useEffect, useRef, useState } from 'react';
import {
  Bug,
  CheckCircle2,
  Copy,
  Download,
  ExternalLink,
  FileDiff,
  FileSearch,
  Globe,
  RefreshCw,
  RotateCcw,
  Trash2,
  Upload,
} from 'lucide-react';
import { OTA_FREQUENCIES, tr } from '../../data/i18n';
import type {
  AppLanguage,
  CrashReport,
  InstafionState,
  RemoteConfigData,
  RemoteVersionInfo,
  ScreenId,
  ThemeMode,
} from '../../types';
import {
  countJsonEntries,
  downloadTextFile,
  formatTimestamp,
} from '../../utils/fontUtils';
import {
  ActionButton,
  Card,
  InstafionHeroHeader,
  Modal,
  ScreenShell,
  ToggleSwitch,
} from '../ui';

/* ───────────────────────── About ───────────────────────── */

function TelegramMark() {
  return (
    <svg viewBox="0 0 24 24" className="h-5 w-5" fill="currentColor" aria-hidden="true">
      <path d="M21.9 4.6c.2-.9-.6-1.6-1.4-1.3L2.8 10.2c-.9.3-.8 1.6.1 1.9l4.5 1.4 1.7 5.3c.3.8 1.3 1 1.9.4l2.5-2.4 4.7 3.4c.7.5 1.7.1 1.9-.7l1.8-14.9ZM8.6 13.1l9.2-5.8-7.4 7.2-.3 3.1-1.5-4.5Z" />
    </svg>
  );
}

function InstagramMark() {
  return (
    <svg viewBox="0 0 24 24" className="h-5 w-5" fill="none" stroke="currentColor" strokeWidth="2" aria-hidden="true">
      <rect x="3" y="3" width="18" height="18" rx="5" />
      <circle cx="12" cy="12" r="4" />
      <circle cx="17.5" cy="6.5" r="1" fill="currentColor" stroke="none" />
    </svg>
  );
}

export function AboutScreen({
  state,
  onBack,
}: {
  state: InstafionState;
  onBack: () => void;
}) {
  const lang = state.language;
  return (
    <ScreenShell
      lang={lang}
      title={tr(lang, 'About Instafion', 'حول انستافيون')}
      onBack={onBack}
    >
      <InstafionHeroHeader
        lang={lang}
        appIcon={state.appIcon}
        compact
        tagline={tr(lang, 'Clean, customized & integrated.', 'مرتّب ومخصّص بالكامل.')}
      />

      <Card title={tr(lang, 'OFFICIAL LINKS', 'الروابط الرسمية')}>
        <div className="divide-y divide-[var(--v-border)]">
          <a
            href="https://t.me/llllllz0"
            target="_blank"
            rel="noopener noreferrer"
            className="flex min-h-[64px] items-center gap-3.5 px-4 py-3.5 transition-colors hover:bg-[var(--v-card-hover)]"
          >
            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-[#0EA5E9]/15 text-[#0EA5E9]">
              <TelegramMark />
            </div>
            <div className="min-w-0 flex-1">
              <div className="text-[15px] font-bold text-[var(--v-text)]">
                {tr(lang, 'Telegram Channel', 'قناة تليجرام')}
              </div>
              <div className="font-mono text-xs text-[var(--v-sub)]" dir="ltr">
                t.me/llllllz0
              </div>
            </div>
            <ExternalLink className="h-4 w-4 text-[var(--v-sub)]" />
          </a>

          <a
            href="https://www.instagram.com/_eufx"
            target="_blank"
            rel="noopener noreferrer"
            className="flex min-h-[64px] items-center gap-3.5 px-4 py-3.5 transition-colors hover:bg-[var(--v-card-hover)]"
          >
            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-[#EC4899]/15 text-[#EC4899]">
              <InstagramMark />
            </div>
            <div className="min-w-0 flex-1">
              <div className="text-[15px] font-bold text-[var(--v-text)]">
                {tr(lang, 'Instagram Account', 'حساب الانستجرام')}
              </div>
              <div className="font-mono text-xs text-[var(--v-sub)]" dir="ltr">
                @_eufx
              </div>
            </div>
            <ExternalLink className="h-4 w-4 text-[var(--v-sub)]" />
          </a>
        </div>
      </Card>

      <Card>
        <div className="px-4 py-5 text-center">
          <p className="text-[14px] font-bold text-[var(--v-text)]">
            {tr(lang, 'Instafion (انستافيون)', 'انستافيون (Instafion)')}
          </p>
          <p className="mt-1 text-xs text-[var(--v-sub)]">
            {tr(lang, 'Web Companion · v2.0', 'الإصدار 2.0')}
          </p>
        </div>
      </Card>
    </ScreenShell>
  );
}

/* ───────────────────── Crash Reports ───────────────────── */

export function CrashReportsScreen({
  state,
  onAddCrashReport,
  onClearCrashReports,
  onBack,
  onToast,
}: {
  state: InstafionState;
  onAddCrashReport: (msg: string, trace?: string) => void;
  onClearCrashReports: () => void;
  onBack: () => void;
  onToast: (msg: string) => void;
}) {
  const lang = state.language;
  const [selected, setSelected] = useState<CrashReport | null>(null);

  return (
    <ScreenShell
      lang={lang}
      title={tr(lang, 'Crash Reports', 'تقارير الأعطال')}
      subtitle={tr(
        lang,
        'Inspect locally recorded crash logs or generate a test entry.',
        'استعرض تقارير الأعطال المحفوظة محلياً أو أنشئ تقريراً تجريبياً.'
      )}
      onBack={onBack}
    >
      <div className="flex flex-wrap gap-2">
        <ActionButton
          variant="violet"
          onClick={() => {
            onAddCrashReport(
              'Sample diagnostic test exception',
              'Error: Sample diagnostic test exception\n    at CrashReportsScreen (instafion-web)\n    at triggerTestReport'
            );
            onToast(tr(lang, 'Test crash report recorded.', 'تم تسجيل تقرير تجريبي.'));
          }}
        >
          <Bug className="h-4 w-4" />
          {tr(lang, 'Test crash report', 'تقرير تجريبي')}
        </ActionButton>
        {state.crashReports.length > 0 && (
          <ActionButton
            variant="danger"
            onClick={() => {
              onClearCrashReports();
              onToast(tr(lang, 'All crash reports deleted.', 'تم حذف جميع التقارير.'));
            }}
          >
            <Trash2 className="h-4 w-4" />
            {tr(lang, 'Delete reports', 'حذف التقارير')}
          </ActionButton>
        )}
      </div>

      {state.crashReports.length === 0 ? (
        <Card>
          <div className="px-4 py-10 text-center text-sm text-[var(--v-sub)]">
            {tr(lang, 'No crash reports recorded.', 'لا توجد تقارير أعطال مسجّلة.')}
          </div>
        </Card>
      ) : (
        <Card>
          <div className="divide-y divide-[var(--v-border)]">
            {state.crashReports.map((rep) => (
              <button
                key={rep.id}
                type="button"
                onClick={() => setSelected(rep)}
                className="flex w-full items-center gap-3 px-4 py-3.5 text-start transition-colors hover:bg-[var(--v-card-hover)]"
              >
                <div className="flex h-9 w-9 shrink-0 items-center justify-center rounded-xl bg-[#F43F5E]/15 text-[#F43F5E]">
                  <Bug className="h-4 w-4" />
                </div>
                <div className="min-w-0 flex-1">
                  <div className="truncate text-[14.5px] font-semibold text-[var(--v-text)]">
                    {rep.crashData.msg}
                  </div>
                  <div className="font-mono text-[11.5px] tabular-nums text-[var(--v-sub)]">
                    {rep.date} · {rep.crashData.className}
                  </div>
                </div>
              </button>
            ))}
          </div>
        </Card>
      )}

      <Modal
        open={selected !== null}
        title={tr(lang, 'Crash Details', 'تفاصيل العطل')}
        onClose={() => setSelected(null)}
      >
        {selected && (
          <div className="space-y-3 text-xs">
            <div className="space-y-1 rounded-xl border border-[var(--v-border)] bg-[var(--v-bg)] p-3">
              <div className="font-bold text-[var(--v-sub)]">APP DATA</div>
              <div className="font-mono text-[var(--v-text)]">
                Instafion: {selected.appData.ifl_ver} · IG: {selected.appData.ig_ver} ({selected.appData.ig_ver_code}) · {selected.appData.ig_itype}
              </div>
            </div>
            <div className="space-y-1 rounded-xl border border-[var(--v-border)] bg-[var(--v-bg)] p-3">
              <div className="font-bold text-[var(--v-sub)]">DEVICE DATA</div>
              <div className="font-mono text-[var(--v-text)]">
                {selected.deviceData.brand} · {selected.deviceData.model} · {selected.deviceData.aver}
              </div>
            </div>
            <div className="space-y-1 rounded-xl border border-[var(--v-border)] bg-[var(--v-bg)] p-3">
              <div className="font-bold text-[var(--v-sub)]">REASON</div>
              <div className="text-[var(--v-text)]">{selected.crashData.msg}</div>
            </div>
            <pre className="max-h-48 overflow-auto rounded-xl border border-[var(--v-border)] bg-[var(--v-bg)] p-3 font-mono text-[11px] leading-relaxed text-[var(--v-text)]">
              {selected.crashData.trace}
            </pre>
            <div className="flex justify-end gap-2 pt-1">
              <ActionButton
                variant="secondary"
                onClick={async () => {
                  await navigator.clipboard.writeText(JSON.stringify(selected, null, 2));
                  onToast(tr(lang, 'Report copied.', 'تم نسخ التقرير.'));
                }}
              >
                <Copy className="h-4 w-4" />
                {tr(lang, 'Copy', 'نسخ')}
              </ActionButton>
              <ActionButton variant="violet" onClick={() => setSelected(null)}>
                {tr(lang, 'Close', 'إغلاق')}
              </ActionButton>
            </div>
          </div>
        )}
      </Modal>
    </ScreenShell>
  );
}

/* ───────────────────── Developer Mode ───────────────────── */

function flattenObject(obj: unknown, prefix = ''): Record<string, string> {
  const out: Record<string, string> = {};
  if (obj === null || typeof obj !== 'object') return out;
  for (const [k, v] of Object.entries(obj as Record<string, unknown>)) {
    const key = prefix ? `${prefix}.${k}` : k;
    if (v !== null && typeof v === 'object' && !Array.isArray(v)) {
      Object.assign(out, flattenObject(v, key));
    } else {
      out[key] = JSON.stringify(v);
    }
  }
  return out;
}

export function DevModeScreen({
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
  const fullInputRef = useRef<HTMLInputElement>(null);
  const mergeInputRef = useRef<HTMLInputElement>(null);
  const mappingInputRef = useRef<HTMLInputElement>(null);
  const b1Ref = useRef<HTMLInputElement>(null);
  const b2Ref = useRef<HTMLInputElement>(null);

  const [analyzerResult, setAnalyzerResult] = useState<{
    matched: string[];
    mismatched: string[];
  } | null>(null);

  const [backup1, setBackup1] = useState<{ name: string; data: Record<string, string> } | null>(null);
  const [backup2, setBackup2] = useState<{ name: string; data: Record<string, string> } | null>(null);
  const [compareResult, setCompareResult] = useState<{
    changed: { key: string; a: string; b: string }[];
    onlyB1: string[];
    onlyB2: string[];
  } | null>(null);

  const handleImportOverrides = async (
    e: React.ChangeEvent<HTMLInputElement>,
    merge: boolean
  ) => {
    const file = e.target.files?.[0];
    e.target.value = '';
    if (!file) return;
    try {
      const incoming = JSON.parse(await file.text()) as Record<string, unknown>;
      if (typeof incoming !== 'object' || incoming === null || Array.isArray(incoming)) {
        throw new Error('Expected JSON object');
      }
      onUpdateState((prev) => {
        let nextObj: Record<string, unknown> = incoming;
        if (merge && prev.metaConfigRaw) {
          try {
            const existing = JSON.parse(prev.metaConfigRaw) as Record<string, unknown>;
            nextObj = { ...existing, ...incoming };
          } catch {
            nextObj = incoming;
          }
        }
        return {
          ...prev,
          metaConfigBackupRaw: prev.metaConfigRaw ?? prev.metaConfigBackupRaw,
          metaConfigBackupAt: prev.metaConfigRaw ? Date.now() : prev.metaConfigBackupAt,
          metaConfigRaw: JSON.stringify(nextObj),
          metaConfigUpdatedAt: Date.now(),
        };
      });
      onToast(
        tr(
          lang,
          merge ? 'Merged into overrides.' : 'Replaced overrides.',
          merge ? 'تم الدمج مع الإعدادات الحالية.' : 'تم استبدال الإعدادات.'
        )
      );
    } catch {
      onToast(tr(lang, 'Invalid JSON object.', 'ملف JSON غير صالح.'));
    }
  };

  const handleAnalyzeMapping = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    e.target.value = '';
    if (!file) return;
    if (!state.metaConfigRaw) {
      onToast(tr(lang, 'Import mc_overrides.json first.', 'استورد mc_overrides.json أولاً.'));
      return;
    }
    try {
      const overrides = flattenObject(JSON.parse(state.metaConfigRaw));
      const mapping = flattenObject(JSON.parse(await file.text()));
      const matched: string[] = [];
      const mismatched: string[] = [];
      for (const key of Object.keys(overrides)) {
        if (key in mapping) matched.push(key);
        else mismatched.push(key);
      }
      setAnalyzerResult({ matched, mismatched });
    } catch {
      onToast(tr(lang, 'Could not parse mapping JSON.', 'تعذّرت قراءة ملف الخريطة.'));
    }
  };

  const handleLoadBackup = async (
    e: React.ChangeEvent<HTMLInputElement>,
    slot: 1 | 2
  ) => {
    const file = e.target.files?.[0];
    e.target.value = '';
    if (!file) return;
    try {
      const data = flattenObject(JSON.parse(await file.text()));
      if (slot === 1) setBackup1({ name: file.name, data });
      else setBackup2({ name: file.name, data });
      setCompareResult(null);
    } catch {
      onToast(tr(lang, 'Invalid JSON backup.', 'ملف نسخة احتياطية غير صالح.'));
    }
  };

  const runCompare = () => {
    if (!backup1 || !backup2) return;
    const keys = new Set([...Object.keys(backup1.data), ...Object.keys(backup2.data)]);
    const changed: { key: string; a: string; b: string }[] = [];
    const onlyB1: string[] = [];
    const onlyB2: string[] = [];
    for (const key of keys) {
      const in1 = key in backup1.data;
      const in2 = key in backup2.data;
      if (in1 && !in2) onlyB1.push(key);
      else if (!in1 && in2) onlyB2.push(key);
      else if (backup1.data[key] !== backup2.data[key]) {
        changed.push({ key, a: backup1.data[key], b: backup2.data[key] });
      }
    }
    setCompareResult({ changed, onlyB1, onlyB2 });
  };

  const entryCount = (() => {
    if (!state.metaConfigRaw) return 0;
    try {
      return countJsonEntries(JSON.parse(state.metaConfigRaw));
    } catch {
      return 0;
    }
  })();

  return (
    <ScreenShell
      lang={lang}
      title={tr(lang, 'Backup Options', 'خيارات النسخ الاحتياطي')}
      subtitle={tr(
        lang,
        'Export/import backups, merge overrides, analyze flags, and compare JSON diffs.',
        'تصدير واستيراد النسخ الاحتياطية ودمج الإعدادات وتحليل ومقارنة ملفات JSON.'
      )}
      onBack={onBack}
    >
      <input ref={fullInputRef} type="file" accept=".json" className="hidden" onChange={(e) => handleImportOverrides(e, false)} />
      <input ref={mergeInputRef} type="file" accept=".json" className="hidden" onChange={(e) => handleImportOverrides(e, true)} />
      <input ref={mappingInputRef} type="file" accept=".json" className="hidden" onChange={handleAnalyzeMapping} />
      <input ref={b1Ref} type="file" accept=".json" className="hidden" onChange={(e) => handleLoadBackup(e, 1)} />
      <input ref={b2Ref} type="file" accept=".json" className="hidden" onChange={(e) => handleLoadBackup(e, 2)} />

      <Card title={tr(lang, 'OVERRIDES BACKUP', 'نسخ الإعدادات')}>
        <div className="space-y-3 p-4">
          <div className="font-mono text-xs tabular-nums text-[var(--v-sub)]">
            {tr(lang, 'Active entries', 'العناصر النشطة')}: {entryCount}
          </div>
          <div className="flex flex-wrap gap-2">
            <ActionButton
              variant="primary"
              disabled={!state.metaConfigRaw}
              onClick={() => {
                if (!state.metaConfigRaw) return;
                try {
                  const pretty = JSON.stringify(JSON.parse(state.metaConfigRaw), null, 2);
                  downloadTextFile('instafion_backup.json', pretty, 'application/json');
                } catch {
                  downloadTextFile('instafion_backup.json', state.metaConfigRaw, 'application/json');
                }
                onToast(tr(lang, 'Backup exported.', 'تم تصدير النسخة.'));
              }}
            >
              <Download className="h-4 w-4" />
              {tr(lang, 'Export backup', 'تصدير نسخة')}
            </ActionButton>
            <ActionButton variant="violet" onClick={() => fullInputRef.current?.click()}>
              <Upload className="h-4 w-4" />
              {tr(lang, 'Import full', 'استيراد كامل')}
            </ActionButton>
            <ActionButton variant="secondary" onClick={() => mergeInputRef.current?.click()}>
              <Upload className="h-4 w-4" />
              {tr(lang, 'Import with merge', 'استيراد مع دمج')}
            </ActionButton>
            <ActionButton
              variant="danger"
              disabled={!state.metaConfigRaw}
              onClick={() => {
                onUpdateState((prev) => ({
                  ...prev,
                  metaConfigRaw: null,
                  metaConfigUpdatedAt: null,
                }));
                onToast(tr(lang, 'Overrides deleted.', 'تم حذف الإعدادات.'));
              }}
            >
              <Trash2 className="h-4 w-4" />
              {tr(lang, 'Delete overrides', 'حذف الإعدادات')}
            </ActionButton>
          </div>
        </div>
      </Card>

      <Card title={tr(lang, 'FLAG ANALYZER', 'محلّل الأعلام')}>
        <div className="space-y-3 p-4">
          <p className="text-[13px] text-[var(--v-sub)]">
            {tr(
              lang,
              'Compare your current mc_overrides.json against a mapping JSON file.',
              'قارن ملف mc_overrides.json الحالي بملف خريطة JSON.'
            )}
          </p>
          <ActionButton variant="secondary" onClick={() => mappingInputRef.current?.click()}>
            <FileSearch className="h-4 w-4" />
            {tr(lang, 'Select mapping JSON', 'اختر ملف الخريطة')}
          </ActionButton>
          {analyzerResult && (
            <div className="grid grid-cols-2 gap-3 rounded-xl border border-[var(--v-border)] bg-[var(--v-bg)] p-3 text-xs">
              <div>
                <div className="font-bold text-[#10B981] tabular-nums">
                  {tr(lang, 'Matched', 'متطابق')}: {analyzerResult.matched.length}
                </div>
                <div className="mt-1 max-h-28 overflow-y-auto font-mono text-[11px] text-[var(--v-sub)]">
                  {analyzerResult.matched.slice(0, 40).join('\n') || '—'}
                </div>
              </div>
              <div>
                <div className="font-bold text-[#F43F5E] tabular-nums">
                  {tr(lang, 'Mismatched', 'غير متطابق')}: {analyzerResult.mismatched.length}
                </div>
                <div className="mt-1 max-h-28 overflow-y-auto font-mono text-[11px] text-[var(--v-sub)]">
                  {analyzerResult.mismatched.slice(0, 40).join('\n') || '—'}
                </div>
              </div>
            </div>
          )}
        </div>
      </Card>

      <Card title={tr(lang, 'BACKUP COMPARATOR', 'مقارن النسخ الاحتياطية')}>
        <div className="space-y-3 p-4">
          <div className="flex flex-wrap gap-2">
            <ActionButton variant="secondary" onClick={() => b1Ref.current?.click()}>
              <Upload className="h-4 w-4" />
              {backup1 ? backup1.name : tr(lang, 'Load Backup 1', 'تحميل النسخة 1')}
            </ActionButton>
            <ActionButton variant="secondary" onClick={() => b2Ref.current?.click()}>
              <Upload className="h-4 w-4" />
              {backup2 ? backup2.name : tr(lang, 'Load Backup 2', 'تحميل النسخة 2')}
            </ActionButton>
            <ActionButton
              variant="violet"
              disabled={!backup1 || !backup2}
              onClick={runCompare}
            >
              <FileDiff className="h-4 w-4" />
              {tr(lang, 'Compare', 'مقارنة')}
            </ActionButton>
          </div>
          {compareResult && (
            <div className="space-y-2 rounded-xl border border-[var(--v-border)] bg-[var(--v-bg)] p-3 font-mono text-[11.5px]">
              <div className="text-[var(--v-text)] tabular-nums">
                Changed: {compareResult.changed.length} · Only B1: {compareResult.onlyB1.length} · Only B2: {compareResult.onlyB2.length}
              </div>
              {compareResult.changed.length > 0 && (
                <div className="max-h-40 space-y-1 overflow-y-auto pt-1">
                  {compareResult.changed.slice(0, 50).map((d) => (
                    <div key={d.key} className="truncate text-[var(--v-sub)]">
                      <span className="text-[var(--v-text)]">{d.key}</span>: {d.a} → {d.b}
                    </div>
                  ))}
                </div>
              )}
            </div>
          )}
        </div>
      </Card>
    </ScreenShell>
  );
}

/* ───────────────────────── OTA ───────────────────────── */

export function OtaScreen({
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
  const [checking, setChecking] = useState(false);
  const [versionInfo, setVersionInfo] = useState<RemoteVersionInfo | null>(null);
  const [resultOpen, setResultOpen] = useState(false);

  const checkUpdates = async () => {
    setChecking(true);
    try {
      const res = await fetch('/data/version.json', { cache: 'no-store' });
      const data = (await res.json()) as RemoteVersionInfo;
      setVersionInfo(data);
      onUpdateState((prev) => ({ ...prev, otaLastCheck: Date.now() }));
      setResultOpen(true);
    } catch {
      onToast(tr(lang, 'Could not load version.json.', 'تعذّرت قراءة ملف الإصدار.'));
    } finally {
      setChecking(false);
    }
  };

  return (
    <ScreenShell
      lang={lang}
      title={tr(lang, 'Update Settings', 'إعدادات التحديث')}
      subtitle={tr(
        lang,
        'Check bundled release metadata and configure update checks.',
        'التحقق من بيانات الإصدار وضبط إعدادات فحص التحديثات.'
      )}
      onBack={onBack}
    >
      <Card>
        <div className="space-y-3 p-4">
          <div className="flex flex-wrap items-center justify-between gap-3">
            <div>
              <div className="text-[15px] font-bold text-[var(--v-text)]">
                {tr(lang, 'Instafion Web · v2.0', 'انستافيون · الإصدار 2.0')}
              </div>
              <div className="mt-0.5 font-mono text-xs tabular-nums text-[var(--v-sub)]">
                {tr(lang, 'Last check', 'آخر فحص')}:{' '}
                {state.otaLastCheck ? formatTimestamp(state.otaLastCheck) : tr(lang, 'Never', 'أبداً')}
              </div>
            </div>
            <ActionButton variant="violet" disabled={checking} onClick={checkUpdates}>
              <RefreshCw className={`h-4 w-4 ${checking ? 'animate-spin' : ''}`} />
              {tr(lang, 'Check for updates', 'فحص التحديثات')}
            </ActionButton>
          </div>
          <p className="text-xs text-[var(--v-sub)]">
            {tr(
              lang,
              'Note: Native APK installation (Shizuku/Root) is only available on Android.',
              'ملاحظة: تثبيت حزم APK متاح فقط في نسخة أندرويد.'
            )}
          </p>
        </div>
      </Card>

      <Card>
        <div className="divide-y divide-[var(--v-border)]">
          <div className="flex items-center justify-between gap-3 px-4 py-3.5">
            <div>
              <div className="text-[15px] font-medium text-[var(--v-text)]">
                {tr(lang, 'Enable updates', 'تفعيل التحديثات')}
              </div>
              <div className="text-xs text-[var(--v-sub)]">
                {tr(lang, 'Allow automatic version checks', 'السماح بالفحص التلقائي للإصدارات')}
              </div>
            </div>
            <ToggleSwitch
              checked={state.otaEnabled}
              onChange={(v) => onUpdateState((prev) => ({ ...prev, otaEnabled: v }))}
              label="Enable updates"
            />
          </div>
          <div className="flex items-center justify-between gap-3 px-4 py-3.5">
            <div>
              <div className="text-[15px] font-medium text-[var(--v-text)]">
                {tr(lang, 'Background download', 'التنزيل في الخلفية')}
              </div>
              <div className="text-xs text-[var(--v-sub)]">
                {tr(lang, 'Saved preference for Android companion', 'تفضيل محفوظ لنسخة أندرويد')}
              </div>
            </div>
            <ToggleSwitch
              checked={state.otaBackground}
              onChange={(v) => onUpdateState((prev) => ({ ...prev, otaBackground: v }))}
              label="Background download"
            />
          </div>
        </div>
      </Card>

      <Card title={tr(lang, 'CHECK FREQUENCY', 'تكرار الفحص')}>
        <div className="divide-y divide-[var(--v-border)]">
          {OTA_FREQUENCIES.map((freq) => {
            const active = state.otaFrequency === freq.value;
            return (
              <button
                key={freq.value}
                type="button"
                onClick={() => onUpdateState((prev) => ({ ...prev, otaFrequency: freq.value }))}
                className="flex w-full items-center justify-between px-4 py-3 text-sm transition-colors hover:bg-[var(--v-card-hover)]"
              >
                <span className={active ? 'font-bold text-[#8B5CF6]' : 'text-[var(--v-text)]'}>
                  {tr(lang, freq.en, freq.ar)}
                </span>
                {active && <CheckCircle2 className="h-4 w-4 text-[#8B5CF6]" />}
              </button>
            );
          })}
        </div>
      </Card>

      <Modal
        open={resultOpen}
        title={versionInfo?.title || tr(lang, 'Update Status', 'حالة التحديث')}
        onClose={() => setResultOpen(false)}
      >
        {versionInfo && (
          <div className="space-y-3 text-sm">
            <p className="text-[var(--v-sub)]">
              {versionInfo.message || tr(lang, 'You are on the latest bundled configuration.', 'أنت تستخدم أحدث إصدار.')}
            </p>
            <div className="rounded-xl border border-[var(--v-border)] bg-[var(--v-bg)] p-3 font-mono text-xs tabular-nums text-[var(--v-text)]">
              min_code: {versionInfo.min_code} · force: {String(versionInfo.force)}
            </div>
            <div className="flex justify-end gap-2">
              {versionInfo.link && (
                <a
                  href={versionInfo.link}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="inline-flex h-[40px] items-center gap-2 rounded-[12px] bg-[#0095F6] px-4 text-[13.5px] font-bold text-white hover:bg-[#0081D6]"
                >
                  <ExternalLink className="h-4 w-4" />
                  {tr(lang, 'Open Telegram', 'فتح القناة')}
                </a>
              )}
              <ActionButton variant="secondary" onClick={() => setResultOpen(false)}>
                {tr(lang, 'Close', 'إغلاق')}
              </ActionButton>
            </div>
          </div>
        )}
      </Modal>
    </ScreenShell>
  );
}

/* ───────────────────────── Library ───────────────────────── */

export function LibraryScreen({
  state,
  onNavigate,
  onBack,
}: {
  state: InstafionState;
  onNavigate: (screen: ScreenId) => void;
  onBack: () => void;
}) {
  const lang = state.language;
  const [remoteCfg, setRemoteCfg] = useState<RemoteConfigData | null>(null);

  useEffect(() => {
    fetch('/data/config.json')
      .then((r) => r.json())
      .then((d: RemoteConfigData) => setRemoteCfg(d))
      .catch(() => setRemoteCfg(null));
  }, []);

  return (
    <ScreenShell
      lang={lang}
      title={tr(lang, 'Library', 'المكتبة')}
      subtitle={tr(
        lang,
        'Community channel and bundled remote configuration.',
        'القناة الرسمية وملف الإعدادات المرفق.'
      )}
      onBack={onBack}
    >
      <Card>
        <div className="space-y-3 p-4">
          <div className="text-[15px] font-bold text-[var(--v-text)]">
            {tr(lang, 'Instafion Telegram Channel', 'قناة انستافيون على تليجرام')}
          </div>
          <p className="text-[13px] text-[var(--v-sub)]">
            {tr(
              lang,
              'Follow our channel for updates and backup configs, then import or compare them in Backup Options.',
              'تابع القناة للحصول على التحديثات وملفات النسخ الاحتياطي، ثم استوردها أو قارنها في خيارات النسخ الاحتياطي.'
            )}
          </p>
          <div className="flex flex-wrap gap-2">
            <a
              href="https://t.me/llllllz0"
              target="_blank"
              rel="noopener noreferrer"
              className="inline-flex h-[40px] items-center gap-2 rounded-[12px] bg-[#0095F6] px-4 text-[13.5px] font-bold text-white hover:bg-[#0081D6]"
            >
              <ExternalLink className="h-4 w-4" />
              t.me/llllllz0
            </a>
            <ActionButton variant="violet" onClick={() => onNavigate('devmode')}>
              {tr(lang, 'Backup Options', 'خيارات النسخ الاحتياطي')}
            </ActionButton>
            <ActionButton variant="secondary" onClick={() => onNavigate('app_icons')}>
              {tr(lang, 'App Icons', 'أيقونات التطبيق')}
            </ActionButton>
          </div>
        </div>
      </Card>

      <Card title={tr(lang, 'BUNDLED REMOTE CONFIG', 'ملف الإعدادات المرفق')}>
        {remoteCfg ? (
          <pre className="max-h-72 overflow-auto p-4 font-mono text-[11.5px] leading-relaxed text-[var(--v-text)]">
            {JSON.stringify(remoteCfg, null, 2)}
          </pre>
        ) : (
          <div className="p-4 text-xs text-[var(--v-sub)]">
            {tr(lang, 'Loading config.json…', 'جارٍ تحميل config.json…')}
          </div>
        )}
      </Card>
    </ScreenShell>
  );
}

/* ───────────────────────── Misc ───────────────────────── */

export function MiscScreen({
  state,
  onUpdateState,
  onResetAll,
  onBack,
  onToast,
}: {
  state: InstafionState;
  onUpdateState: (fn: (prev: InstafionState) => InstafionState) => void;
  onResetAll: () => void;
  onBack: () => void;
  onToast: (msg: string) => void;
}) {
  const lang = state.language;
  const [confirmOpen, setConfirmOpen] = useState(false);

  return (
    <ScreenShell
      lang={lang}
      title={tr(lang, 'Miscellaneous', 'أخرى')}
      subtitle={tr(lang, 'Extra interface options and reset controls.', 'خيارات إضافية وإعادة الضبط.')}
      onBack={onBack}
    >
      <Card>
        <div className="divide-y divide-[var(--v-border)]">
          <div className="flex items-center justify-between gap-3 px-4 py-3.5">
            <div>
              <div className="text-[15px] font-medium text-[var(--v-text)]">
                {tr(lang, 'AMOLED true-black theme', 'وضع AMOLED الأسود الكامل')}
              </div>
              <div className="text-xs text-[var(--v-sub)]">
                {tr(lang, 'Uses #000000 background when Dark mode is active', 'يستخدم خلفية سوداء بالكامل عند تفعيل الوضع الداكن')}
              </div>
            </div>
            <ToggleSwitch
              checked={state.amoled}
              onChange={(v) => onUpdateState((prev) => ({ ...prev, amoled: v }))}
              label="AMOLED theme"
            />
          </div>

          <div className="flex items-center justify-between gap-3 px-4 py-3.5">
            <div>
              <div className="text-[15px] font-medium text-[var(--v-text)]">
                {tr(lang, 'Remove ads', 'إزالة الإعلانات')}
              </div>
              <div className="text-xs text-[var(--v-sub)]">
                {tr(lang, 'Saved preference synced with Instafion profile', 'تفضيل محفوظ ضمن إعدادات انستافيون')}
              </div>
            </div>
            <ToggleSwitch
              checked={state.removeAds}
              onChange={(v) => onUpdateState((prev) => ({ ...prev, removeAds: v }))}
              label="Remove ads"
            />
          </div>

          <div className="flex items-center justify-between gap-3 px-4 py-3.5">
            <div>
              <div className="text-[15px] font-medium text-[var(--v-text)]">
                {tr(lang, 'Show Admin Dashboard tile', 'إظهار خيار لوحة الإدارة')}
              </div>
              <div className="text-xs text-[var(--v-sub)]">
                {tr(lang, 'Admin backend authentication is Android-only', 'تسجيل دخول الإدارة متاح فقط في نسخة أندرويد')}
              </div>
            </div>
            <ToggleSwitch
              checked={state.showAdminTile}
              onChange={(v) => onUpdateState((prev) => ({ ...prev, showAdminTile: v }))}
              label="Show admin tile"
            />
          </div>
        </div>
      </Card>

      <Card>
        <div className="flex flex-wrap items-center justify-between gap-3 p-4">
          <div>
            <div className="text-[15px] font-semibold text-[var(--v-text)]">
              {tr(lang, 'Reset all settings', 'إعادة ضبط جميع الإعدادات')}
            </div>
            <div className="text-xs text-[var(--v-sub)]">
              {tr(lang, 'Restores all switches, icons, PIN, and local logs to defaults.', 'يعيد جميع المفاتيح والأيقونة والقفل والسجلات للحالة الافتراضية.')}
            </div>
          </div>
          <ActionButton variant="danger" onClick={() => setConfirmOpen(true)}>
            <RotateCcw className="h-4 w-4" />
            {tr(lang, 'Reset', 'إعادة ضبط')}
          </ActionButton>
        </div>
      </Card>

      <Modal
        open={confirmOpen}
        title={tr(lang, 'Reset all settings?', 'إعادة ضبط جميع الإعدادات؟')}
        onClose={() => setConfirmOpen(false)}
      >
        <p className="mb-4 text-sm text-[var(--v-sub)]">
          {tr(
            lang,
            'This clears your saved preferences, imported MetaConfig, fonts, PIN, and local history in this browser.',
            'سيؤدي هذا إلى مسح الإعدادات المحفوظة والخطوط وملف MetaConfig والرمز السري والسجل المحلي في هذا المتصفح.'
          )}
        </p>
        <div className="flex justify-end gap-2">
          <ActionButton variant="secondary" onClick={() => setConfirmOpen(false)}>
            {tr(lang, 'Cancel', 'إلغاء')}
          </ActionButton>
          <ActionButton
            variant="danger"
            onClick={() => {
              onResetAll();
              setConfirmOpen(false);
              onToast(tr(lang, 'All settings reset.', 'تمت إعادة ضبط الإعدادات.'));
            }}
          >
            {tr(lang, 'Confirm reset', 'تأكيد المسح')}
          </ActionButton>
        </div>
      </Modal>
    </ScreenShell>
  );
}

/* ───────────────────────── Language ───────────────────────── */

export function LanguageScreen({
  state,
  onSetLanguage,
  onSetThemeMode,
  onBack,
  onToast,
}: {
  state: InstafionState;
  onSetLanguage: (lang: AppLanguage) => void;
  onSetThemeMode: (mode: ThemeMode) => void;
  onBack: () => void;
  onToast: (msg: string) => void;
}) {
  const lang = state.language;
  const languages: { id: AppLanguage; label: string; sub: string }[] = [
    { id: 'ar', label: 'العربية', sub: 'من اليمين إلى اليسار (RTL)' },
    { id: 'en', label: 'English', sub: 'Left-to-right (LTR)' },
  ];
  const themes: { id: ThemeMode; en: string; ar: string }[] = [
    { id: 'dark', en: 'Dark', ar: 'داكن' },
    { id: 'light', en: 'Light', ar: 'فاتح' },
    { id: 'system', en: 'System', ar: 'النظام' },
  ];

  return (
    <ScreenShell
      lang={lang}
      title={tr(lang, 'Language & Theme', 'اللغة والمظهر')}
      subtitle={tr(lang, 'Switch interface language and theme mode.', 'بدّل لغة الواجهة ونمط المظهر.')}
      onBack={onBack}
    >
      <Card title={tr(lang, 'APP LANGUAGE', 'لغة التطبيق')}>
        <div className="divide-y divide-[var(--v-border)]">
          {languages.map((opt) => {
            const active = state.language === opt.id;
            return (
              <button
                key={opt.id}
                type="button"
                onClick={() => {
                  onSetLanguage(opt.id);
                  onToast(opt.id === 'ar' ? 'تم التغيير إلى العربية' : 'Switched to English');
                }}
                className="flex min-h-[60px] w-full items-center gap-3.5 px-4 py-3 text-start transition-colors hover:bg-[var(--v-card-hover)]"
              >
                <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-[#8B5CF6]/15 text-[#8B5CF6]">
                  <Globe className="h-4 w-4" />
                </div>
                <div className="min-w-0 flex-1">
                  <div className={`text-[15px] font-semibold ${active ? 'text-[#8B5CF6]' : 'text-[var(--v-text)]'}`}>
                    {opt.label}
                  </div>
                  <div className="text-xs text-[var(--v-sub)]">{opt.sub}</div>
                </div>
                {active && <CheckCircle2 className="h-5 w-5 text-[#8B5CF6]" />}
              </button>
            );
          })}
        </div>
      </Card>

      <Card title={tr(lang, 'THEME', 'المظهر')}>
        <div className="grid grid-cols-3 gap-2 p-3">
          {themes.map((t) => {
            const active = state.themeMode === t.id;
            return (
              <button
                key={t.id}
                type="button"
                onClick={() => onSetThemeMode(t.id)}
                className={`h-10 rounded-xl border text-sm font-bold transition-colors ${
                  active
                    ? 'border-[#8B5CF6] bg-[#8B5CF6]/15 text-[#8B5CF6]'
                    : 'border-[var(--v-border)] text-[var(--v-text)] hover:bg-[var(--v-card-hover)]'
                }`}
              >
                {tr(lang, t.en, t.ar)}
              </button>
            );
          })}
        </div>
      </Card>
    </ScreenShell>
  );
}
