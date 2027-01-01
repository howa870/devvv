import React, { useRef } from 'react';
import type { ScreenId, ThemeMode, VenistaState } from '../../types';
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
    <div className="py-1.5">
      <div className="text-[12px] text-[var(--v-sub)]">{label}</div>
      <div className="mt-0.5 text-[14px] text-[var(--v-text)] break-words">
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
  state: VenistaState;
  onBack: () => void;
  onNavigate: (screen: ScreenId) => void;
  onSetThemeMode: (mode: ThemeMode) => void;
  onSetTextFont: (font: VenistaState['textFont']) => void;
  onSetEmojiFont: (font: VenistaState['emojiFont']) => void;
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
    system: tr(lang, 'As the phone', 'حسب النظام'),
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
    onToast(tr(lang, 'Applied. It shows on every screen.', 'تم التطبيق.'));
  };

  return (
    <ScreenShell
      lang={lang}
      title={tr(lang, 'Theme & fonts', 'المظهر والخطوط')}
      subtitle={tr(
        lang,
        'Theme, text font, emoji font and story fonts with all their details',
        'المظهر، خط النص، خط الإيموجي وخطوط الستوري مع كامل التفاصيل'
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
      <Card title={tr(lang, 'App theme', 'مظهر التطبيق')} className="p-4 pt-0">
        <div className="divide-y divide-[var(--v-border)]">
          <InfoRow
            label={tr(lang, 'Chosen for Instagram', 'المظهر المختار')}
            value={themeLabels[state.themeMode]}
          />
          <InfoRow
            label={tr(lang, 'In use now', 'المستخدم الآن')}
            value={isDarkNow ? themeLabels.dark : themeLabels.light}
          />
          <InfoRow
            label={tr(lang, 'AMOLED true black', 'وضع AMOLED الأسود الحقيقي')}
            value={state.amoled ? tr(lang, 'Enabled', 'مفعّل') : tr(lang, 'Disabled', 'معطّل')}
          />
        </div>
        <div className="mt-3 flex flex-wrap gap-2">
          {(['dark', 'light', 'system'] as ThemeMode[]).map((mode) => (
            <button
              key={mode}
              type="button"
              onClick={() => {
                onSetThemeMode(mode);
                onToast(`${tr(lang, 'App theme', 'مظهر التطبيق')}: ${themeLabels[mode]}`);
              }}
              className={`min-h-[38px] rounded-[18px] px-4 py-1.5 text-[13.5px] font-semibold transition-colors ${
                state.themeMode === mode
                  ? 'bg-[#0095F6] text-white'
                  : 'bg-[#2A3038] text-white hover:bg-[#343C46]'
              }`}
            >
              {themeLabels[mode]}
            </button>
          ))}
        </div>
      </Card>

      {/* Text Font Card */}
      <Card title={tr(lang, 'App font', 'خط التطبيق')} className="p-4 pt-0">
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
              className="mt-2 rounded-xl bg-black/10 p-3 text-lg dark:bg-white/[0.04]"
              style={{ fontFamily: `"${state.textFont.family}", sans-serif` }}
            >
              أبجد هوز حطي كلمن ١٢٣ — Venista 123
            </p>
          </>
        ) : (
          <InfoRow
            label={tr(lang, 'File', 'الملف')}
            value={tr(lang, "Not chosen (Instagram's font)", 'غير محدد (الخط الافتراضي)')}
          />
        )}
        <div className="mt-3 flex flex-wrap gap-2">
          <ActionButton variant="secondary" onClick={() => fontInputRef.current?.click()}>
            {tr(lang, 'Change', 'تغيير')}
          </ActionButton>
          <ActionButton variant="primary" onClick={() => onNavigate('fonts_repo')}>
            {tr(lang, 'Fonts & emoji store', 'متجر الخطوط')}
          </ActionButton>
        </div>
      </Card>

      {/* Emoji Font Card */}
      <Card title={tr(lang, 'App emoji', 'إيموجي التطبيق')} className="p-4 pt-0">
        {state.emojiFont ? (
          <>
            <InfoRow label={tr(lang, 'File', 'الملف')} value={state.emojiFont.name} />
            <InfoRow
              label={tr(lang, 'Size', 'الحجم')}
              value={formatBytes(state.emojiFont.size)}
            />
            <InfoRow
              label={tr(lang, 'Type', 'النوع')}
              value={fontKindLabel(state.emojiFont.kind)}
            />
            <p
              className="mt-2 rounded-xl bg-black/10 p-3 text-2xl dark:bg-white/[0.04]"
              style={{ fontFamily: `"${state.emojiFont.family}", sans-serif` }}
            >
              😀 😂 ❤️ 🔥 👍🏽 🥺 🫨
            </p>
          </>
        ) : (
          <InfoRow
            label={tr(lang, 'File', 'الملف')}
            value={tr(lang, "Not chosen (device emoji)", 'غير محدد (إيموجي النظام)')}
          />
        )}
        <InfoRow
          label={tr(lang, 'Emoji drawn by', 'رسم الإيموجي بواسطة')}
          value={
            state.emojiFont
              ? tr(lang, 'Your emoji font (everywhere)', 'خط الإيموجي المخصص')
              : tr(lang, "The phone's emoji", 'إيموجي الجهاز')
          }
        />
        <div className="mt-3">
          <ActionButton variant="secondary" onClick={() => emojiInputRef.current?.click()}>
            {tr(lang, 'Change', 'تغيير')}
          </ActionButton>
        </div>
      </Card>

      {/* Story Fonts Card */}
      <Card title={tr(lang, 'Story fonts', 'خطوط الستوري')} className="p-4 pt-0">
        <InfoRow
          label={tr(lang, 'Fonts added', 'الخطوط المضافة')}
          value={String(state.storyFonts.length)}
        />
        <InfoRow
          label={tr(lang, 'Text effects in stories', 'تأثيرات النص في الستوري')}
          value={tr(
            lang,
            'Shadow, outline, glow, neon, dark and light backgrounds, gradient, 3D',
            'ظل، إطار، توهج، نيون، خلفيات داكنة وفاتحة، تدرج، ثلاثي الأبعاد'
          )}
        />
        <div className="mt-3">
          <ActionButton variant="secondary" onClick={() => onNavigate('story_fonts')}>
            {tr(lang, 'Open', 'فتح')}
          </ActionButton>
        </div>
      </Card>

      {/* Reset Card */}
      <Card title={tr(lang, 'Reset', 'إعادة ضبط')} className="p-4 pt-0">
        <div className="mt-2">
          <ActionButton
            variant="danger"
            onClick={() => {
              onSetTextFont(null);
              onSetEmojiFont(null);
              onToast(tr(lang, 'Font and emoji reset.', 'تمت إعادة ضبط الخط والإيموجي.'));
            }}
          >
            {tr(lang, 'Reset font and emoji to Instagram defaults', 'إعادة ضبط الخط والإيموجي للافتراضي')}
          </ActionButton>
        </div>
      </Card>
    </ScreenShell>
  );
}
