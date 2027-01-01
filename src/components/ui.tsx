import React from 'react';
import { ChevronLeft, ChevronRight, X } from 'lucide-react';
import type { AppLanguage } from '../types';
import { tr } from '../data/i18n';

export function VenistaHeroHeader({
  tagline,
  compact = false,
  onTitleClick,
}: {
  tagline?: string;
  compact?: boolean;
  onTitleClick?: () => void;
}) {
  return (
    <div
      className={`venista-gradient-header relative overflow-hidden rounded-[26px] text-center text-white shadow-sm ${
        compact ? 'px-5 py-6' : 'px-6 py-7'
      }`}
    >
      <div className="mx-auto flex flex-col items-center">
        <div
          className={`mb-2.5 overflow-hidden rounded-full bg-white/15 ring-1 ring-white/25 ${
            compact ? 'h-16 w-16' : 'h-[60px] w-[60px]'
          }`}
        >
          <img
            src="/assets/venista-icon.png"
            alt="Venista"
            className="h-full w-full object-cover"
            referrerPolicy="no-referrer"
          />
        </div>
        <button
          type="button"
          onClick={onTitleClick}
          className={`font-bold tracking-tight text-white transition-opacity hover:opacity-90 ${
            compact ? 'text-3xl' : 'text-[30px] leading-tight'
          }`}
        >
          Venista
        </button>
        {tagline ? (
          <p className="mt-1.5 text-sm text-white/90">{tagline}</p>
        ) : (
          <p
            dir="rtl"
            className="mt-2 text-[15px] font-medium text-white/95"
          >
            اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَآلِ مُحَمَّد
          </p>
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
      className="inline-flex min-h-[40px] items-center gap-1.5 rounded-xl px-2 py-2 text-[15px] font-bold text-[#8B5CF6] transition-colors hover:bg-[#8B5CF6]/10 whitespace-nowrap shrink-0"
    >
      <Icon className="h-5 w-5" />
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
      className={`overflow-hidden rounded-[20px] border border-[var(--v-border)] bg-[var(--v-card)] ${className}`}
    >
      {title && (
        <div className="px-4 pt-3.5 pb-1 text-xs font-bold tracking-wider text-[var(--v-sub)]">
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
      className={`relative inline-flex h-[26px] w-[46px] shrink-0 items-center rounded-full transition-colors duration-150 ${
        checked ? 'bg-[#8B5CF6]/55' : 'bg-[#6B7280]/45'
      }`}
    >
      <span
        className={`inline-block h-[20px] w-[20px] rounded-full shadow transition-transform duration-150 ${
          checked
            ? 'translate-x-[23px] rtl:-translate-x-[23px] bg-[#8B5CF6]'
            : 'translate-x-[3px] rtl:-translate-x-[3px] bg-[#C9CDD4]'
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
      className="fixed inset-0 z-50 flex items-center justify-center bg-black/65 p-4 backdrop-blur-xs"
      onClick={onClose}
    >
      <div
        className="max-h-[85vh] w-full max-w-md overflow-y-auto rounded-[22px] border border-[var(--v-border)] bg-[var(--v-card)] p-5 text-[var(--v-text)] shadow-2xl"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="mb-4 flex items-center justify-between gap-3">
          <h3 className="text-lg font-bold">{title}</h3>
          <button
            type="button"
            onClick={onClose}
            aria-label="Close"
            className="flex h-9 w-9 items-center justify-center rounded-xl text-[var(--v-sub)] transition-colors hover:bg-[var(--v-card-hover)] hover:text-[var(--v-text)]"
          >
            <X className="h-5 w-5" />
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
      <div className="flex items-center justify-between gap-3">
        <BackBar lang={lang} onBack={onBack} />
        {headerRight}
      </div>
      <div>
        <h1 className="text-[24px] font-bold tracking-tight text-[var(--v-text)]">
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
    primary: 'bg-[#0095F6] text-white hover:bg-[#0081D6]',
    violet: 'bg-[#8B5CF6] text-white hover:bg-[#7C3AED]',
    secondary:
      'bg-slate-200 text-slate-900 hover:bg-slate-300 dark:bg-[#2A3038] dark:text-white dark:hover:bg-[#343C46]',
    danger: 'bg-[#ED4956] text-white hover:bg-[#D73A46]',
    success: 'bg-[#2ECC71] text-white hover:bg-[#25B562]',
  };
  return (
    <button
      type={type}
      disabled={disabled}
      onClick={onClick}
      className={`inline-flex min-h-[42px] items-center justify-center gap-2 rounded-[12px] px-4 py-2.5 text-sm font-semibold transition-colors disabled:cursor-not-allowed disabled:opacity-50 ${styles[variant]} ${className}`}
    >
      {children}
    </button>
  );
}
