import React, { useRef } from 'react';
import type { InstafionState, ScreenId, ThemeMode } from '../../types';
import { tr } from '../../data/i18n';
import { ActionButton, Card, ScreenShell } from '../ui';
import {
  detectFontKind,
  fontKindLabel,
  formatBytes,
  loadFontFaceFromBuffer,
  sanitizeFontFamily,
} from '../../utils/fontUtils';

function InfoRow({ label, value }: { label: string; value: string }) {
  return (
    <div className="py-2">
      <div className="text-[12px] text-[var(--v-sub)]">{label}</div>
      <div className="mt-0.5 break-words text-[14px] font-semibold text-[var(--v-text)]">
        {value}
      </div>
    </div>
  );
}

export function LookScreen({
  state,
  onBack,
  onNavigate,
  onSetThemeMode,
  onSetTextFont,
  onSetEmojiFont,
  onToast,
}: {
  state: InstafionState;
  onBack: () => void;
  onNavigate: (screen: ScreenId) => void;
  onSetThemeMode: (mode: ThemeMode) => void;
  onSetTextFont: (font: InstafionState['textFont']) => void;
  onSetEmojiFont: (font: InstafionState['emojiFont']) => void;
  onToast: (msg: string) => void;
}) {
  const lang = state.language;
  const fontInputRef = useRef<HTMLInputElement>(null);
  const emojiInputRef = useRef<HTMLInputElement>(null);

  const isDarkNow =
    state.themeMode === 'dark' ||
    (state.themeMode === 'system' &&
      window.matchMedia('(prefers-color-scheme: dark)').matches);

  const themeLabels: Record<ThemeMode, string> = {
    dark: tr(lang, 'Dark', 'داكن'),
    light: tr(lang, 'Light', 'فاتح'),
    system: tr(lang, 'System', 'حسب النظام'),
  };

  const handlePick = async (
    e: React.ChangeEvent<HTMLInputElement>,
    emoji: boolean
  ) => {
    const file = e.target.files?.[0];
    e.target.value = '';
    if (!file) return;
    const buffer = await file.arrayBuffer();
    const kind = detectFontKind(buffer);
    const family = sanitizeFontFamily(file.name.replace(/\.[^.]+$/, ''));
    await loadFontFaceFromBuffer(family, buffer);
    const info = {
      name: file.name,
      family,
      size: file.size,
      kind,
      appliedAt: Date.now(),
    };
    if (emoji) onSetEmojiFont(info);
    else onSetTextFont(info);
    onToast(tr(lang, 'Applied.', 'تم التطبيق بنجاح.'));
  };

  return (
    <ScreenShell
      lang={lang}
      title={tr(lang, 'Theme & local fonts', 'المظهر والخطوط المحلية')}
      subtitle={tr(
        lang,
        'Switch theme, app icon, or pick local .ttf/.otf fonts from your device.',
        'غيّر المظهر وأيقونة التطبيق أو اختر خطوط .ttf/.otf محلية من جهازك.'
      )}
      onBack={onBack}
    >
      <input
        ref={fontInputRef}
        type="file"
        accept=".ttf,.otf,.ttc"
        className="hidden"
        onChange={(e) => handlePick(e, false)}
      />
      <input
        ref={emojiInputRef}
        type="file"
        accept=".ttf,.otf,.ttc"
        className="hidden"
        onChange={(e) => handlePick(e, true)}
      />

      {/* Theme Card */}
      <Card title={tr(lang, 'APP THEME', 'مظهر التطبيق')}>
        <div className="p-4">
          <div className="divide-y divide-[var(--v-border)]">
            <InfoRow
              label={tr(lang, 'Selected mode', 'المظهر المختار')}
              value={themeLabels[state.themeMode]}
            />
            <InfoRow
              label={tr(lang, 'Active now', 'المستخدم الآن')}
              value={isDarkNow ? themeLabels.dark : themeLabels.light}
            />
            <InfoRow
              label={tr(lang, 'AMOLED true black', 'وضع AMOLED الأسود الكامل')}
              value={state.amoled ? tr(lang, 'Enabled', 'مفعّل') : tr(lang, 'Disabled', 'معطّل')}
            />
          </div>
          <div className="mt-3 grid grid-cols-3 gap-2">
            {(['dark', 'light', 'system'] as ThemeMode[]).map((mode) => (
              <button
                key={mode}
                type="button"
                onClick={() => {
                  onSetThemeMode(mode);
                  onToast(`${tr(lang, 'Theme', 'المظهر')}: ${themeLabels[mode]}`);
                }}
                className={`h-10 rounded-xl border text-[13.5px] font-bold transition-colors ${
                  state.themeMode === mode
                    ? 'border-[#8B5CF6] bg-[#8B5CF6] text-white'
                    : 'border-[var(--v-border-strong)] bg-[var(--v-card-elevated)] text-[var(--v-text)] hover:bg-[var(--v-card-hover)]'
                }`}
              >
                {themeLabels[mode]}
              </button>
            ))}
          </div>
        </div>
      </Card>

      {/* Text Font Card */}
      <Card title={tr(lang, 'LOCAL APP FONT', 'خط التطبيق المحلي')}>
        <div className="p-4">
          {state.textFont ? (
            <>
              <InfoRow label={tr(lang, 'File', 'الملف')} value={state.textFont.name} />
              <InfoRow
                label={tr(lang, 'Size', 'الحجم')}
                value={formatBytes(state.textFont.size)}
              />
              <InfoRow
                label={tr(lang, 'Type', 'النوع')}
                value={fontKindLabel(state.textFont.kind)}
              />
              <p
                className="mt-2 rounded-xl border border-[var(--v-border)] bg-[var(--v-bg)] p-3 text-lg"
                style={{ fontFamily: `"${state.textFont.family}", sans-serif` }}
              >
                أبجد هوز حطي كلمن ١٢٣ — Instafion 123
              </p>
            </>
          ) : (
            <InfoRow
              label={tr(lang, 'File', 'الملف')}
              value={tr(lang, 'Default system font', 'الخط الافتراضي للنظام')}
            />
          )}
          <div className="mt-3 flex flex-wrap gap-2">
            <ActionButton variant="secondary" onClick={() => fontInputRef.current?.click()}>
              {tr(lang, 'Choose .ttf / .otf', 'اختيار خط محلي')}
            </ActionButton>
            <ActionButton variant="violet" onClick={() => onNavigate('app_icons')}>
              {tr(lang, 'App Icons (10)', 'أيقونات التطبيق (10)')}
            </ActionButton>
          </div>
        </div>
      </Card>

      {/* Emoji Font Card */}
      <Card title={tr(lang, 'LOCAL EMOJI FONT', 'إيموجي التطبيق المحلي')}>
        <div className="p-4">
          {state.emojiFont ? (
            <>
              <InfoRow label={tr(lang, 'File', 'الملف')} value={state.emojiFont.name} />
              <InfoRow
                label={tr(lang, 'Size', 'الحجم')}
                value={formatBytes(state.emojiFont.size)}
              />
              <p
                className="mt-2 rounded-xl border border-[var(--v-border)] bg-[var(--v-bg)] p-3 text-2xl"
                style={{ fontFamily: `"${state.emojiFont.family}", sans-serif` }}
              >
                😀 😂 ❤️ 🔥 👍🏽 🥺
              </p>
            </>
          ) : (
            <InfoRow
              label={tr(lang, 'File', 'الملف')}
              value={tr(lang, 'Default device emoji', 'إيموجي الجهاز الافتراضي')}
            />
          )}
          <div className="mt-3">
            <ActionButton variant="secondary" onClick={() => emojiInputRef.current?.click()}>
              {tr(lang, 'Choose emoji font', 'اختيار ملف إيموجي')}
            </ActionButton>
          </div>
        </div>
      </Card>

      {/* Story Fonts Card */}
      <Card title={tr(lang, 'STORY FONTS', 'خطوط الستوري')}>
        <div className="p-4">
          <InfoRow
            label={tr(lang, 'Fonts added', 'الخطوط المضافة')}
            value={String(state.storyFonts.length)}
          />
          <div className="mt-3">
            <ActionButton variant="secondary" onClick={() => onNavigate('story_fonts')}>
              {tr(lang, 'Manage story fonts', 'إدارة خطوط الستوري')}
            </ActionButton>
          </div>
        </div>
      </Card>

      {/* Reset Card */}
      <Card title={tr(lang, 'RESET', 'إعادة ضبط')}>
        <div className="p-4">
          <ActionButton
            variant="danger"
            onClick={() => {
              onSetTextFont(null);
              onSetEmojiFont(null);
              onToast(tr(lang, 'Font and emoji reset.', 'تمت إعادة ضبط الخط والإيموجي.'));
            }}
          >
            {tr(lang, 'Reset font & emoji to defaults', 'إعادة ضبط الخط والإيموجي للافتراضي')}
          </ActionButton>
        </div>
      </Card>
    </ScreenShell>
  );
}
