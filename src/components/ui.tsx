import React from 'react';
import { ChevronLeft, ChevronRight, X } from 'lucide-react';
import type { AppIconId, AppLanguage } from '../types';
import { getIconDataUrl } from '../data/appIcons';
import { tr } from '../data/i18n';

export function InstafionHeroHeader({
  lang,
  appIcon = 'aurora',
  tagline,
  compact = false,
  onTitleClick,
  actions,
}: {
  lang: AppLanguage;
  appIcon?: AppIconId;
  tagline?: string;
  compact?: boolean;
  onTitleClick?: () => void;
  actions?: React.ReactNode;
}) {
  const iconSrc = getIconDataUrl(appIcon);

  return (
    <div
      className={`instafion-hero-surface relative overflow-hidden rounded-[24px] border border-white/10 text-white shadow-lg ${
        compact ? 'px-5 py-6' : 'px-5 py-6 sm:px-7 sm:py-7'
      }`}
    >
      <div
        className={`flex flex-col items-center gap-4 text-center ${
          compact ? '' : 'sm:flex-row sm:items-center sm:justify-between sm:text-start'
        }`}
      >
        <div
          className={`flex flex-col items-center gap-3.5 ${
            compact ? '' : 'sm:flex-row sm:items-center'
          }`}
        >
          <div
            className={`shrink-0 overflow-hidden rounded-[20px] shadow-xl ring-1 ring-white/20 ${
              compact ? 'h-16 w-16' : 'h-[68px] w-[68px]'
            }`}
          >
            <img
              src={iconSrc}
              alt="Instafion"
              className="h-full w-full object-cover"
            />
          </div>
          <div className="min-w-0">
            <button
              type="button"
              onClick={onTitleClick}
              className="text-[26px] font-extrabold leading-tight tracking-tight text-white transition-opacity hover:opacity-90 sm:text-[28px]"
            >
              {tr(lang, 'Instafion', 'انستافيون')}
            </button>
            <p className="mt-0.5 text-[13.5px] font-medium text-white/80">
              {tagline ??
                tr(
                  lang,
                  'Integrated Instagram controls & customizer',
                  'إعدادات متكاملة للتحكم في انستجرام والمظهر'
                )}
            </p>
          </div>
        </div>

        {actions && (
          <div className="flex w-full flex-wrap items-center justify-center gap-2 sm:w-auto sm:justify-end">
            {actions}
          </div>
        )}
      </div>
    </div>
  );
}

export function BackBar({
  lang,
  label,
  onBack,
}: {
  lang: AppLanguage;
  label?: string;
  onBack: () => void;
}) {
  const rtl = lang === 'ar';
  const Icon = rtl ? ChevronRight : ChevronLeft;
  return (
    <button
      type="button"
      onClick={onBack}
      className="inline-flex h-10 shrink-0 items-center gap-1.5 rounded-xl border border-[var(--v-border)] bg-[var(--v-card)] px-3 text-[13.5px] font-bold text-[var(--v-text)] transition-colors hover:border-[var(--v-border-strong)] hover:bg-[var(--v-card-hover)] whitespace-nowrap"
    >
      <Icon className="h-4 w-4 text-[var(--v-accent)]" />
      <span>{label ?? tr(lang, 'Back', 'رجوع')}</span>
    </button>
  );
}

export function Card({
  title,
  children,
  className = '',
}: {
  title?: string;
  children: React.ReactNode;
  className?: string;
}) {
  return (
    <div
      className={`overflow-hidden rounded-[20px] border border-[var(--v-border)] bg-[var(--v-card)] shadow-[0_1px_2px_rgba(0,0,0,0.04)] ${className}`}
    >
      {title && (
        <div className="border-b border-[var(--v-border)] bg-[var(--v-card-elevated)] px-4 py-2.5 text-[11.5px] font-bold tracking-wider text-[var(--v-sub)]">
          {title}
        </div>
      )}
      {children}
    </div>
  );
}

export function ToggleSwitch({
  checked,
  onChange,
  label,
}: {
  checked: boolean;
  onChange: (next: boolean) => void;
  label?: string;
}) {
  return (
    <button
      type="button"
      role="switch"
      aria-checked={checked}
      aria-label={label}
      onClick={(e) => {
        e.stopPropagation();
        onChange(!checked);
      }}
      className={`relative inline-flex h-[28px] w-[50px] shrink-0 items-center rounded-full border transition-colors duration-200 ${
        checked
          ? 'border-[#8B5CF6] bg-[#8B5CF6]'
          : 'border-[var(--v-border-strong)] bg-slate-300/70 dark:bg-white/10'
      }`}
    >
      <span
        className={`inline-block h-[22px] w-[22px] rounded-full bg-white shadow-sm transition-transform duration-200 ${
          checked
            ? 'translate-x-[24px] rtl:-translate-x-[24px]'
            : 'translate-x-[2px] rtl:-translate-x-[2px]'
        }`}
      />
    </button>
  );
}

export function Modal({
  open,
  title,
  onClose,
  children,
}: {
  open: boolean;
  title: string;
  onClose: () => void;
  children: React.ReactNode;
}) {
  if (!open) return null;
  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-black/70 p-4 backdrop-blur-xs"
      onClick={onClose}
    >
      <div
        className="max-h-[85vh] w-full max-w-md overflow-y-auto rounded-[22px] border border-[var(--v-border-strong)] bg-[var(--v-card)] p-5 text-[var(--v-text)] shadow-2xl"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="mb-4 flex items-center justify-between gap-3 border-b border-[var(--v-border)] pb-3">
          <h3 className="text-[17px] font-bold">{title}</h3>
          <button
            type="button"
            onClick={onClose}
            aria-label="Close"
            className="flex h-9 w-9 shrink-0 items-center justify-center rounded-xl border border-[var(--v-border)] text-[var(--v-sub)] transition-colors hover:bg-[var(--v-card-hover)] hover:text-[var(--v-text)]"
          >
            <X className="h-4 w-4" />
          </button>
        </div>
        {children}
      </div>
    </div>
  );
}

export function ScreenShell({
  lang,
  title,
  subtitle,
  onBack,
  headerRight,
  children,
}: {
  lang: AppLanguage;
  title: string;
  subtitle?: string;
  onBack: () => void;
  headerRight?: React.ReactNode;
  children: React.ReactNode;
}) {
  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-center justify-between gap-2.5">
        <BackBar lang={lang} onBack={onBack} />
        {headerRight && (
          <div className="flex flex-wrap items-center gap-2">{headerRight}</div>
        )}
      </div>
      <div className="px-0.5">
        <h1 className="text-[22px] font-extrabold tracking-tight text-[var(--v-text)] sm:text-[24px]">
          {title}
        </h1>
        {subtitle && (
          <p className="mt-1 text-[13.5px] leading-relaxed text-[var(--v-sub)]">
            {subtitle}
          </p>
        )}
      </div>
      {children}
    </div>
  );
}

export function ActionButton({
  children,
  variant = 'primary',
  onClick,
  disabled = false,
  className = '',
  type = 'button',
}: {
  children: React.ReactNode;
  variant?: 'primary' | 'secondary' | 'danger' | 'success' | 'violet';
  onClick?: () => void;
  disabled?: boolean;
  className?: string;
  type?: 'button' | 'submit';
}) {
  const styles: Record<string, string> = {
    primary: 'bg-[#0095F6] text-white hover:bg-[#0081D6] shadow-xs',
    violet: 'bg-[#7C3AED] text-white hover:bg-[#6D28D9] shadow-xs',
    secondary:
      'border border-[var(--v-border-strong)] bg-[var(--v-card-elevated)] text-[var(--v-text)] hover:bg-[var(--v-card-hover)]',
    danger: 'bg-[#E11D48] text-white hover:bg-[#BE123C] shadow-xs',
    success: 'bg-[#10B981] text-white hover:bg-[#059669] shadow-xs',
  };
  return (
    <button
      type={type}
      disabled={disabled}
      onClick={onClick}
      className={`inline-flex h-[40px] shrink-0 items-center justify-center gap-2 rounded-[12px] px-4 text-[13.5px] font-bold transition-all active:scale-[0.98] disabled:cursor-not-allowed disabled:opacity-45 whitespace-nowrap ${styles[variant]} ${className}`}
    >
      {children}
    </button>
  );
}
