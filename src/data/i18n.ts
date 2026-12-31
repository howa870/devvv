import type { AppLanguage } from '../types';

export const TRANSLATOR_LANGUAGES = [
  { code: 'ar', name: 'العربية' },
  { code: 'en', name: 'English' },
  { code: 'fa', name: 'فارسی' },
  { code: 'tr', name: 'Türkçe' },
  { code: 'ku', name: 'Kurdî' },
  { code: 'ur', name: 'اردو' },
  { code: 'fr', name: 'Français' },
  { code: 'de', name: 'Deutsch' },
  { code: 'es', name: 'Español' },
  { code: 'ru', name: 'Русский' },
  { code: 'hi', name: 'हिन्दी' },
  { code: 'zh-CN', name: '中文' },
  { code: 'ja', name: '日本語' },
  { code: 'ko', name: '한국어' },
] as const;

export const BOTTOM_TABS = [
  { id: 'clips_tab', en: 'Reels', ar: 'ريلز' },
  { id: 'direct_tab', en: 'Messages', ar: 'الرسائل' },
  { id: 'search_tab', en: 'Search', ar: 'البحث' },
  { id: 'creation_tab', en: 'Create', ar: 'إنشاء' },
  { id: 'camera_tab', en: 'Camera', ar: 'الكاميرا' },
] as const;

export const OTA_FREQUENCIES = [
  { value: 0, en: 'Every Opening (default)', ar: 'عند كل فتح (الافتراضي)' },
  { value: 1, en: 'Never', ar: 'أبداً' },
  { value: 2, en: 'Every day', ar: 'كل يوم' },
  { value: 3, en: 'Once in three days', ar: 'مرة كل ثلاثة أيام' },
  { value: 4, en: 'Once in five days', ar: 'مرة كل خمسة أيام' },
  { value: 5, en: 'Once a week', ar: 'مرة في الأسبوع' },
] as const;

export function tr(lang: AppLanguage, en: string, ar: string): string {
  return lang === 'ar' ? ar : en;
}
