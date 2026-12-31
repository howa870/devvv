import React, { useMemo, useState } from 'react';
import { Download } from 'lucide-react';
import type { InstafionState } from '../../types';
import { tr } from '../../data/i18n';
import { ActionButton, Card, Modal, ScreenShell } from '../ui';
import { downloadTextFile, formatBytes, formatTimestamp } from '../../utils/fontUtils';

type TabId = 'downloads' | 'messages' | 'people' | 'visits';

interface ArchiveRow {
  id: string;
  title: string;
  sub: string;
  details: string;
}

function escapeHtml(s: string): string {
  return s.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;');
}

export function ArchiveScreen({
  state,
  onBack,
  onToast,
}: {
  state: InstafionState;
  onBack: () => void;
  onToast: (msg: string) => void;
}) {
  const lang = state.language;
  const [tab, setTab] = useState<TabId>('downloads');
  const [selected, setSelected] = useState<ArchiveRow | null>(null);

  const items = useMemo<ArchiveRow[]>(() => {
    if (tab === 'downloads') {
      return state.archiveDownloads.map((d) => ({
        id: d.id,
        title: `${d.title} · ${d.result}`,
        sub: `${formatTimestamp(d.at)}${d.size > 0 ? ` · ${formatBytes(d.size)}` : ''}${d.saved ? `\n${d.saved}` : ''}`,
        details: `time: ${formatTimestamp(d.at)}\nresult: ${d.result}\nsaved: ${d.saved}\nsize: ${d.size} bytes\nsource: ${d.url}\n\n${d.details}`,
      }));
    }
    if (tab === 'messages') {
      return state.dmHistory.map((e) => ({
        id: e.id,
        title: `${e.status === 'deleted' ? 'Deleted' : 'Edited'} · ${e.text || `[${e.type}]`}`,
        sub: `${formatTimestamp(e.sentAt)}${e.oldText ? `\n${tr(lang, 'Before', 'قبل')}: ${e.oldText}` : ''}`,
        details: `type: ${e.type}\nsent: ${formatTimestamp(e.sentAt)}\nnoticed: ${formatTimestamp(e.noticedAt)}\nthread: ${e.thread}\nsender: ${e.sender}\nmessage id: ${e.id}\ntext: ${e.text}${e.oldText ? `\nbefore: ${e.oldText}` : ''}`,
      }));
    }
    if (tab === 'people') {
      return state.archivePeople.map((p) => ({
        id: p.id,
        title: `@${p.username}`,
        sub: `${tr(lang, 'Seen', 'شوهد')} ${formatTimestamp(p.first)} → ${formatTimestamp(p.last)}`,
        details: p.json,
      }));
    }
    return state.archiveVisits.map((v) => {
      const secs = Math.max(0, Math.round((v.left - v.at) / 1000));
      const stayed = secs >= 60 ? `${Math.floor(secs / 60)}m ${secs % 60}s` : `${secs}s`;
      return {
        id: v.id,
        title: v.kind === 'search' ? `Search: ${v.query ?? ''}` : `@${v.username ?? ''}`,
        sub: `${formatTimestamp(v.at)}${v.kind === 'visit' ? ` · ${stayed}` : ''}${v.source ? `\n${v.source}` : ''}`,
        details: JSON.stringify(
          {
            kind: v.kind === 'search' ? 'search' : 'profile visit',
            opened: formatTimestamp(v.at),
            ...(v.kind === 'visit' ? { closed: formatTimestamp(v.left), stayed_seconds: secs } : {}),
            ...(v.query ? { search: v.query } : {}),
            ...(v.source ? { opened_from: v.source } : {}),
          },
          null,
          2
        ),
      };
    });
  }, [tab, state, lang]);

  const tabLabels: Record<TabId, string> = {
    downloads: tr(lang, 'Downloads', 'التنزيلات'),
    messages: tr(lang, 'Deleted & edited', 'المحذوفة والمعدلة'),
    people: tr(lang, 'Accounts data', 'بيانات الحسابات'),
    visits: tr(lang, 'Visits & searches', 'الزيارات والبحث'),
  };

  /** Generate the styled HTML archive page exactly matching ifl_a_archive.java */
  const handleExport = () => {
    const html = [
      `<!DOCTYPE html><html dir="auto"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">`,
      `<title>Instafion ${tab}</title><style>`,
      `body{background:#0c1014;color:#f5f5f5;font-family:system-ui,-apple-system,'Segoe UI',Tahoma,sans-serif;margin:0;padding:24px}`,
      `h1{font-size:22px;margin:0 0 4px}.meta{color:#a8b0b8;font-size:13px;margin-bottom:18px}`,
      `.card{background:#1a1f24;border-radius:14px;padding:14px 16px;margin:10px 0}`,
      `.t{font-weight:700;font-size:15px;word-break:break-word}.s{color:#a8b0b8;font-size:12.5px;margin-top:4px;white-space:pre-wrap}`,
      `details{margin-top:8px}summary{color:#0095f6;cursor:pointer;font-size:13px}pre{white-space:pre-wrap;word-break:break-all;font-size:12px;color:#d7dde3}`,
      `</style></head><body><h1>Instafion · ${escapeHtml(tabLabels[tab])}</h1>`,
      `<div class="meta">${formatTimestamp(Date.now())} · ${items.length}</div>`,
      ...items.map(
        (i) =>
          `<div class="card"><div class="t">${escapeHtml(i.title)}</div><div class="s">${escapeHtml(
            i.sub
          )}</div><details><summary>Details</summary><pre>${escapeHtml(i.details)}</pre></details></div>`
      ),
      `</body></html>`,
    ].join('');

    const filename = `Instafion_${tab}_${Date.now()}.html`;
    downloadTextFile(filename, html, 'text/html');
    onToast(tr(lang, `Exported ${filename}`, `تم تصدير ${filename}`));
  };

  return (
    <ScreenShell
      lang={lang}
      title={tr(lang, 'Instafion archive', 'أرشيف انستافيون')}
      subtitle={tr(
        lang,
        'Downloads log, deleted and edited messages, accounts data; export as a styled HTML page.',
        'سجل التنزيلات، الرسائل المحذوفة والمعدلة، وبيانات الحسابات مع إمكانية التصدير كصفحة HTML.'
      )}
      onBack={onBack}
      headerRight={
        <ActionButton variant="primary" onClick={handleExport}>
          <Download className="h-4 w-4" />
          <span>{tr(lang, 'Export', 'تصدير')}</span>
        </ActionButton>
      }
    >
      <div className="flex flex-wrap gap-2">
        {(['downloads', 'messages', 'people', 'visits'] as TabId[]).map((id) => (
          <button
            key={id}
            type="button"
            onClick={() => setTab(id)}
            className={`min-h-[38px] rounded-[18px] px-4 py-1.5 text-[13.5px] font-semibold transition-colors whitespace-nowrap shrink-0 ${
              tab === id
                ? 'bg-[#0095F6] text-white'
                : 'border border-[var(--v-border)] bg-[var(--v-card)] text-[var(--v-text)] hover:bg-[var(--v-card-hover)]'
            }`}
          >
            {tabLabels[id]}
          </button>
        ))}
      </div>

      {items.length === 0 ? (
        <Card className="p-8 text-center text-sm text-[var(--v-sub)]">
          {tr(lang, 'Nothing here yet', 'لا توجد عناصر هنا بعد')}
        </Card>
      ) : (
        <div className="space-y-2.5">
          {items.map((item) => (
            <Card
              key={item.id}
              className="cursor-pointer p-4 transition-colors hover:bg-[var(--v-card-hover)]"
            >
              <button
                type="button"
                onClick={() => setSelected(item)}
                className="w-full text-start"
              >
                <div className="text-[15px] font-bold text-[var(--v-text)] break-words">
                  {item.title}
                </div>
                <div className="mt-1 whitespace-pre-wrap text-[12.5px] text-[var(--v-sub)]">
                  {item.sub}
                </div>
              </button>
            </Card>
          ))}
        </div>
      )}

      <Modal
        open={selected !== null}
        title={selected?.title ?? ''}
        onClose={() => setSelected(null)}
      >
        <pre className="max-h-[55vh] overflow-auto whitespace-pre-wrap break-all rounded-xl bg-black/20 p-3 font-mono text-xs text-[var(--v-text)]">
          {selected?.details}
        </pre>
      </Modal>
    </ScreenShell>
  );
}
