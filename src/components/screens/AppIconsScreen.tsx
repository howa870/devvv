import React from 'react';
import { Check } from 'lucide-react';
import { APP_ICONS, getIconDataUrl } from '../../data/appIcons';
import { tr } from '../../data/i18n';
import type { AppIconId, InstafionState } from '../../types';
import { Card, ScreenShell } from '../ui';

export function AppIconsScreen({
  state,
  onSetAppIcon,
  onBack,
  onToast,
}: {
  state: InstafionState;
  onSetAppIcon: (icon: AppIconId) => void;
  onBack: () => void;
  onToast: (msg: string) => void;
}) {
  const lang = state.language;
  const current = APP_ICONS.find((i) => i.id === state.appIcon) ?? APP_ICONS[0];

  return (
    <ScreenShell
      lang={lang}
      title={tr(lang, 'App Icon', 'أيقونة التطبيق')}
      subtitle={tr(
        lang,
        'Choose from 10 custom Instafion icons. The selected icon updates the header and browser tab immediately.',
        'اختر شكل أيقونة انستافيون الخارجية من بين 10 تصاميم مختلفة. يتم تحديث الأيقونة في التطبيق والتبويب فوراً.'
      )}
      onBack={onBack}
    >
      {/* Active Preview Card */}
      <Card>
        <div className="flex flex-wrap items-center gap-4 p-4 sm:p-5">
          <div className="h-[76px] w-[76px] shrink-0 overflow-hidden rounded-[20px] shadow-lg ring-1 ring-[var(--v-border-strong)]">
            <img
              src={getIconDataUrl(current.id)}
              alt={tr(lang, current.nameEn, current.nameAr)}
              className="h-full w-full object-cover"
            />
          </div>
          <div className="min-w-0 flex-1">
            <div className="text-[11.5px] font-bold tracking-wider text-[var(--v-sub)]">
              {tr(lang, 'ACTIVE ICON', 'الأيقونة الحالية')}
            </div>
            <div className="mt-0.5 text-[20px] font-extrabold text-[var(--v-text)]">
              {tr(lang, current.nameEn, current.nameAr)}
            </div>
            <div className="mt-0.5 text-[13px] text-[var(--v-sub)]">
              {tr(lang, current.descEn, current.descAr)}
            </div>
          </div>
          <div className="rounded-xl border border-[var(--v-border)] bg-[var(--v-card-elevated)] px-3.5 py-2 font-mono text-xs font-semibold tabular-nums text-[var(--v-sub)]">
            {APP_ICONS.length} {tr(lang, 'styles', 'أشكال')}
          </div>
        </div>
      </Card>

      {/* 10 Icon Grid */}
      <div className="grid grid-cols-2 gap-3 sm:grid-cols-3 md:grid-cols-5">
        {APP_ICONS.map((icon) => {
          const active = icon.id === state.appIcon;
          return (
            <button
              key={icon.id}
              type="button"
              onClick={() => {
                onSetAppIcon(icon.id);
                onToast(
                  tr(
                    lang,
                    `App icon changed to ${icon.nameEn}`,
                    `تم تغيير أيقونة التطبيق إلى ${icon.nameAr}`
                  )
                );
              }}
              className={`group relative flex flex-col items-center rounded-[20px] border p-3.5 text-center transition-all active:scale-[0.98] ${
                active
                  ? 'border-[#8B5CF6] bg-[#8B5CF6]/10 shadow-sm'
                  : 'border-[var(--v-border)] bg-[var(--v-card)] hover:border-[var(--v-border-strong)] hover:bg-[var(--v-card-hover)]'
              }`}
            >
              {active && (
                <span className="absolute end-2.5 top-2.5 flex h-5 w-5 items-center justify-center rounded-full bg-[#8B5CF6] text-white shadow">
                  <Check className="h-3 w-3" />
                </span>
              )}
              <div className="h-[64px] w-[64px] overflow-hidden rounded-[17px] shadow-md transition-transform duration-150 group-hover:scale-105">
                <img
                  src={getIconDataUrl(icon.id)}
                  alt={tr(lang, icon.nameEn, icon.nameAr)}
                  className="h-full w-full object-cover"
                />
              </div>
              <div className="mt-2.5 text-[13.5px] font-bold text-[var(--v-text)]">
                {tr(lang, icon.nameEn, icon.nameAr)}
              </div>
              <div className="mt-0.5 line-clamp-1 text-[11px] text-[var(--v-sub)]">
                {tr(lang, icon.descEn, icon.descAr)}
              </div>
            </button>
          );
        })}
      </div>

      <Card>
        <div className="p-4 text-[12.5px] leading-relaxed text-[var(--v-sub)]">
          {tr(
            lang,
            'Note: In this web companion, changing the icon updates the in-app header and browser tab icon immediately. Changing the Android home screen launcher icon requires the native Android APK build.',
            'ملاحظة: في نسخة الويب تتغيّر الأيقونة فوراً داخل التطبيق وأيقونة المتصفح (Favicon). أما تغيير أيقونة الشاشة الرئيسية على الهاتف فيحتاج تثبيت نسخة أندرويد الأصلية.'
          )}
        </div>
      </Card>
    </ScreenShell>
  );
}
