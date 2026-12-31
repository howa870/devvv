import React from 'react';
import type { InstafionState } from '../../types';
import { tr } from '../../data/i18n';
import { Card, ScreenShell } from '../ui';

const PART_COLORS: Record<string, string> = {
  reels: '#E1306C',
  stories: '#F77737',
  messages: '#0095F6',
  home: '#2ECC71',
  search: '#9B59B6',
  profiles: '#F1C40F',
  other: '#7F8C8D',
};

function formatDuration(seconds: number): string {
  const h = Math.floor(seconds / 3600);
  const m = Math.floor((seconds % 3600) / 60);
  const s = seconds % 60;
  return h > 0
    ? `${h}h ${String(m).padStart(2, '0')}m`
    : `${m}m ${String(s).padStart(2, '0')}s`;
}

export function UsageScreen({
  state,
  onBack,
}: {
  state: InstafionState;
  onBack: () => void;
}) {
  const lang = state.language;

  const parts = [
    { id: 'reels', label: tr(lang, 'Reels', 'الريلز') },
    { id: 'stories', label: tr(lang, 'Stories', 'الستوري') },
    { id: 'messages', label: tr(lang, 'Messages', 'الرسائل') },
    { id: 'home', label: tr(lang, 'Home', 'الرئيسية') },
    { id: 'search', label: tr(lang, 'Search & explore', 'البحث والاستكشاف') },
    { id: 'profiles', label: tr(lang, 'Profiles', 'الملفات الشخصية') },
    { id: 'other', label: tr(lang, 'Other', 'أخرى') },
  ];

  const todayTotal = parts.reduce(
    (sum, p) => sum + (state.usageToday[p.id] ?? 0),
    0
  );
  const todayMax = Math.max(
    1,
    ...parts.map((p) => state.usageToday[p.id] ?? 0)
  );

  const weekSum = state.usageWeek.reduce((s, d) => s + d.seconds, 0);
  const weekMax = Math.max(1, ...state.usageWeek.map((d) => d.seconds));

  return (
    <ScreenShell
      lang={lang}
      title={tr(lang, 'Usage statistics', 'إحصائيات الاستخدام')}
      subtitle={tr(
        lang,
        'Time spent per day and per section (recorded locally in this browser).',
        'الوقت المستغرق يومياً وحسب كل قسم (يُحفظ محلياً فقط).'
      )}
      onBack={onBack}
    >
      <Card title={tr(lang, 'Today', 'اليوم')} className="p-4 pt-0">
        <div className="mt-1 font-mono text-[32px] font-bold tabular-nums text-[var(--v-text)]">
          {formatDuration(todayTotal)}
        </div>
        <div className="font-mono text-[13px] tabular-nums text-[var(--v-sub)]">
          {tr(lang, `Opened ${state.usageOpens} times`, `فُتح ${state.usageOpens} مرة`)}
        </div>

        <div className="mt-4 space-y-3">
          {parts.map((p) => {
            const secs = state.usageToday[p.id] ?? 0;
            const pct = secs > 0 ? Math.max(2, (secs / todayMax) * 100) : 0;
            return (
              <div key={p.id}>
                <div className="mb-1 flex items-center justify-between text-[13px]">
                  <span className="text-[var(--v-text)]">{p.label}</span>
                  <span className="font-mono tabular-nums text-[var(--v-sub)]">
                    {formatDuration(secs)}
                  </span>
                </div>
                <div className="h-2 w-full overflow-hidden rounded-full bg-black/15 dark:bg-white/[0.06]">
                  <div
                    className="h-full rounded-full transition-all duration-300"
                    style={{
                      width: `${pct}%`,
                      backgroundColor: PART_COLORS[p.id],
                    }}
                  />
                </div>
              </div>
            );
          })}
        </div>
      </Card>

      <Card title={tr(lang, 'Last 7 days', 'آخر 7 أيام')} className="p-4 pt-0">
        <div className="mt-1 font-mono text-[13px] tabular-nums text-[var(--v-sub)]">
          {tr(
            lang,
            `Daily average ${formatDuration(Math.floor(weekSum / 7))}`,
            `المتوسط اليومي ${formatDuration(Math.floor(weekSum / 7))}`
          )}
        </div>

        <div className="mt-5 grid h-[180px] grid-cols-7 items-end gap-2">
          {state.usageWeek.map((day, idx) => {
            const isToday = idx === state.usageWeek.length - 1;
            const barH =
              day.seconds > 0 ? Math.max(8, (day.seconds / weekMax) * 124) : 4;
            const labelTop =
              day.seconds >= 3600
                ? `${Math.floor(day.seconds / 3600)}h${Math.floor(
                    (day.seconds % 3600) / 60
                  )}`
                : day.seconds > 0
                ? `${Math.floor(day.seconds / 60)}m`
                : '';

            return (
              <div
                key={`${day.label}_${idx}`}
                className="flex h-full flex-col items-center justify-end gap-1.5"
              >
                <span className="h-4 font-mono text-[11px] tabular-nums text-[var(--v-sub)]">
                  {labelTop}
                </span>
                <div
                  className="w-full max-w-[38px] rounded-[6px] transition-all duration-300"
                  style={{
                    height: `${barH}px`,
                    backgroundColor: isToday ? '#0095F6' : '#3A4450',
                  }}
                />
                <span className="text-[11px] text-[var(--v-sub)]">
                  {day.label}
                </span>
              </div>
            );
          })}
        </div>
      </Card>
    </ScreenShell>
  );
}
