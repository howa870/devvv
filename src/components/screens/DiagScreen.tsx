import React, { useMemo, useState } from 'react';
import { Copy, RefreshCw } from 'lucide-react';
import { tr } from '../../data/i18n';
import type { InstafionState } from '../../types';
import { countJsonEntries, formatTimestamp } from '../../utils/fontUtils';
import { ActionButton, Card, ScreenShell } from '../ui';

export function DiagScreen({
  state,
  onBack,
  onToast,
}: {
  state: InstafionState;
  onBack: () => void;
  onToast: (msg: string) => void;
}) {
  const lang = state.language;
  const [refreshTick, setRefreshTick] = useState(0);

  const report = useMemo(() => {
    const enabledKeys = Object.entries(state.features)
      .filter(([, v]) => v)
      .map(([k]) => k)
      .sort();

    let mcEntries = 0;
    if (state.metaConfigRaw) {
      try {
        mcEntries = countJsonEntries(JSON.parse(state.metaConfigRaw));
      } catch {
        mcEntries = 0;
      }
    }

    const lines: string[] = [
      `Instafion Diagnostics Report`,
      `Generated: ${formatTimestamp(Date.now())}`,
      `Refresh: #${refreshTick + 1}`,
      ``,
      `[FONT]`,
      `text_font: ${state.textFont ? state.textFont.name : 'default'}`,
      `emoji_font: ${state.emojiFont ? state.emojiFont.name : 'default'}`,
      `story_fonts: ${state.storyFonts.length}`,
      `font.mapped: ${state.diagCounters['font.mapped'] ?? 0}`,
      `font.textview_changed: ${state.diagCounters['font.textview_changed'] ?? 0}`,
      ``,
      `[CALLS]`,
      `call_recording_enabled: ${state.callRecording}`,
      `call.mic_calls: ${state.diagCounters['call.mic_calls'] ?? 0}`,
      `call.peer_webrtc_calls: ${state.diagCounters['call.peer_webrtc_calls'] ?? 0}`,
      `call.peer_hybrid_calls: ${state.diagCounters['call.peer_hybrid_calls'] ?? 0}`,
      `call.other_calls: ${state.diagCounters['call.other_calls'] ?? 0}`,
      `call.other_used: ${state.diagCounters['call.other_used'] ?? 0}`,
      `call.frames_mic: ${state.diagCounters['call.frames_mic'] ?? 0}`,
      `call.frames_peer: ${state.diagCounters['call.frames_peer'] ?? 0}`,
      `call.sessions: ${state.diagCounters['call.sessions'] ?? 0}`,
      ``,
      `[MEDIA]`,
      `media.urls_seen: ${state.diagCounters['media.urls_seen'] ?? 0}`,
      `media.catalog_items: ${state.mediaItems.length}`,
      `archive.downloads: ${state.archiveDownloads.length}`,
      `archive.people: ${state.archivePeople.length}`,
      `archive.visits: ${state.archiveVisits.length}`,
      `dm_history.entries: ${state.dmHistory.length}`,
      `hidden_chats.total: ${state.chats.length}`,
      `hidden_chats.hidden: ${state.chats.filter((c) => c.hidden).length}`,
      ``,
      `[PERFORMANCE]`,
      `usage.opens: ${state.usageOpens}`,
      `metaconfig.entries: ${mcEntries}`,
      `crash_reports: ${state.crashReports.length}`,
      `theme: ${state.themeMode}${state.amoled ? ' (amoled)' : ''}`,
      `language: ${state.language}`,
      ``,
      `[SWITCHES] (${enabledKeys.length} active)`,
      `ghost_mode: ${state.ghostMode}`,
      `remove_ads: ${state.removeAds}`,
      `hidden_tabs: ${state.hiddenTabs.length > 0 ? state.hiddenTabs.join(', ') : 'none'}`,
      ...enabledKeys.map((k) => `  + ${k}`),
      ``,
      `[NOTES]`,
      ...Object.entries(state.diagNotes).map(([k, v]) => `${k}: ${v}`),
    ];

    return lines.join('\n');
  }, [state, refreshTick]);

  const handleCopy = async () => {
    try {
      await navigator.clipboard.writeText(report);
      onToast(tr(lang, 'Diagnostics copied to clipboard.', 'تم نسخ تقرير التشخيص.'));
    } catch {
      onToast(tr(lang, 'Could not access clipboard.', 'تعذّر الوصول للحافظة.'));
    }
  };

  return (
    <ScreenShell
      lang={lang}
      title={tr(lang, 'Diagnostics', 'التشخيص')}
      subtitle={tr(
        lang,
        'Live snapshot of switches, font state, counters, and notes.',
        'لقطة مباشرة لحالة المفاتيح والخطوط والعدادات والملاحظات.'
      )}
      onBack={onBack}
    >
      <div className="flex flex-wrap gap-2">
        <ActionButton
          variant="violet"
          onClick={() => {
            setRefreshTick((n) => n + 1);
            onToast(tr(lang, 'Report refreshed.', 'تم تحديث التقرير.'));
          }}
        >
          <RefreshCw className="h-4 w-4" />
          {tr(lang, 'Refresh', 'تحديث')}
        </ActionButton>
        <ActionButton variant="secondary" onClick={handleCopy}>
          <Copy className="h-4 w-4" />
          {tr(lang, 'Copy report', 'نسخ التقرير')}
        </ActionButton>
      </div>

      <Card>
        <pre className="overflow-x-auto p-4 font-mono text-[12px] leading-relaxed text-[var(--v-text)] tabular-nums">
          {report}
        </pre>
      </Card>
    </ScreenShell>
  );
}
