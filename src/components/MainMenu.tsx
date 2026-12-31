import React, { useMemo, useRef, useState } from 'react';
import {
  Activity,
  Archive,
  AtSign,
  BadgeCheck,
  BarChart3,
  Bug,
  ChevronLeft,
  ChevronRight,
  Download,
  ExternalLink,
  EyeOff,
  FileJson,
  Film,
  FolderArchive,
  HardDrive,
  Info,
  Languages,
  Layers,
  Library,
  Lock,
  MessageSquare,
  Mic,
  Palette,
  RefreshCw,
  RotateCcw,
  Search,
  Settings,
  Shield,
  Sliders,
  Smartphone,
  Sparkles,
  Trash2,
  Type,
  Wrench,
} from 'lucide-react';
import {
  MENU_SECTIONS,
  itemDesc,
  itemTitle,
  sectionTitle,
  type MenuItemDef,
  type MenuSectionDef,
} from '../data/settingsSchema';
import { BOTTOM_TABS, TRANSLATOR_LANGUAGES, tr } from '../data/i18n';
import type { InstafionState, ScreenId, SectionId } from '../types';
import {
  ActionButton,
  BackBar,
  Card,
  InstafionHeroHeader,
  Modal,
  ToggleSwitch,
} from './ui';
import {
  detectFontKind,
  loadFontFaceFromBuffer,
  sanitizeFontFamily,
} from '../utils/fontUtils';

function TelegramMark() {
  return (
    <svg viewBox="0 0 24 24" className="h-4 w-4 shrink-0" fill="currentColor" aria-hidden="true">
      <path d="M21.9 4.6c.2-.9-.6-1.6-1.4-1.3L2.8 10.2c-.9.3-.8 1.6.1 1.9l4.5 1.4 1.7 5.3c.3.8 1.3 1 1.9.4l2.5-2.4 4.7 3.4c.7.5 1.7.1 1.9-.7l1.8-14.9ZM8.6 13.1l9.2-5.8-7.4 7.2-.3 3.1-1.5-4.5Z" />
    </svg>
  );
}

function InstagramMark() {
  return (
    <svg viewBox="0 0 24 24" className="h-4 w-4 shrink-0" fill="none" stroke="currentColor" strokeWidth="2" aria-hidden="true">
      <rect x="3" y="3" width="18" height="18" rx="5" />
      <circle cx="12" cy="12" r="4" />
      <circle cx="17.5" cy="6.5" r="1" fill="currentColor" stroke="none" />
    </svg>
  );
}

function SectionIcon({ id, accent }: { id: SectionId; accent: string }) {
  const props = { className: 'h-5 w-5', style: { color: accent } };
  const map: Record<SectionId, React.ReactNode> = {
    privacy: <Shield {...props} />,
    messages: <MessageSquare {...props} />,
    reels: <Film {...props} />,
    media: <Download {...props} />,
    appearance: <Palette {...props} />,
    hiding: <EyeOff {...props} />,
    tools: <Wrench {...props} />,
    general: <Settings {...props} />,
  };
  return (
    <div
      className="flex h-10 w-10 shrink-0 items-center justify-center rounded-[12px]"
      style={{ backgroundColor: `${accent}1F` }}
    >
      {map[id]}
    </div>
  );
}

function ItemIcon({ item, accent }: { item: MenuItemDef; accent: string }) {
  const cls = 'h-[18px] w-[18px]';
  let node: React.ReactNode = <Settings className={cls} style={{ color: accent }} />;
  switch (item.id) {
    case 'ghost':
    case 'hide_seen':
    case 'hide_typing':
    case 'hide_chat_action_buttons':
      node = <EyeOff className={cls} style={{ color: accent }} />;
      break;
    case 'screenshot_shield':
      node = <Shield className={cls} style={{ color: accent }} />;
      break;
    case 'local_badge':
      node = <BadgeCheck className={cls} style={{ color: accent }} />;
      break;
    case 'hidden_chats':
    case 'trace':
      node = <Lock className={cls} style={{ color: accent }} />;
      break;
    case 'archive':
      node = <Archive className={cls} style={{ color: accent }} />;
      break;
    case 'dm_history':
      node = <Trash2 className={cls} style={{ color: accent }} />;
      break;
    case 'media_saver':
    case 'post_buttons':
    case 'story_download':
    case 'reel_download':
    case 'share_download_btn':
    case 'dm_download_media':
      node = <Download className={cls} style={{ color: accent }} />;
      break;
    case 'story_mentions':
      node = <AtSign className={cls} style={{ color: accent }} />;
      break;
    case 'ig_preview':
      node = <Smartphone className={cls} style={{ color: accent }} />;
      break;
    case 'app_icons':
      node = <Layers className={cls} style={{ color: accent }} />;
      break;
    case 'voice_picker':
      node = <Mic className={cls} style={{ color: accent }} />;
      break;
    case 'app_font':
    case 'story_fonts':
      node = <Type className={cls} style={{ color: accent }} />;
      break;
    case 'app_emoji':
    case 'look':
      node = <Sparkles className={cls} style={{ color: accent }} />;
      break;
    case 'font_reset':
      node = <RotateCcw className={cls} style={{ color: accent }} />;
      break;
    case 'translate_to':
    case 'language':
      node = <Languages className={cls} style={{ color: accent }} />;
      break;
    case 'diag':
      node = <Activity className={cls} style={{ color: accent }} />;
      break;
    case 'usage':
      node = <BarChart3 className={cls} style={{ color: accent }} />;
      break;
    case 'metaconfig':
      node = <FileJson className={cls} style={{ color: accent }} />;
      break;
    case 'dm_scan':
      node = <HardDrive className={cls} style={{ color: accent }} />;
      break;
    case 'about':
      node = <Info className={cls} style={{ color: accent }} />;
      break;
    case 'devmode':
      node = <FolderArchive className={cls} style={{ color: accent }} />;
      break;
    case 'ota':
      node = <RefreshCw className={cls} style={{ color: accent }} />;
      break;
    case 'library':
      node = <Library className={cls} style={{ color: accent }} />;
      break;
    case 'crash_reports':
      node = <Bug className={cls} style={{ color: accent }} />;
      break;
    case 'misc':
    case 'tabs':
      node = <Sliders className={cls} style={{ color: accent }} />;
      break;
    default:
      break;
  }
  return (
    <div
      className="flex h-10 w-10 shrink-0 items-center justify-center rounded-[12px]"
      style={{ backgroundColor: `${accent}1A` }}
    >
      {node}
    </div>
  );
}

export function MainMenu({
  state,
  activeSection,
  onSelectSection,
  onNavigate,
  onSetFeature,
  onUpdateState,
  onSetTextFont,
  onSetEmojiFont,
  onToast,
}: {
  state: InstafionState;
  activeSection: SectionId | null;
  onSelectSection: (id: SectionId | null) => void;
  onNavigate: (screen: ScreenId) => void;
  onSetFeature: (key: string, value: boolean) => void;
  onUpdateState: (fn: (prev: InstafionState) => InstafionState) => void;
  onSetTextFont: (font: InstafionState['textFont']) => void;
  onSetEmojiFont: (font: InstafionState['emojiFont']) => void;
  onToast: (msg: string) => void;
}) {
  const lang = state.language;
  const rtl = lang === 'ar';
  const Arrow = rtl ? ChevronLeft : ChevronRight;

  const [search, setSearch] = useState('');
  const [tabsModalOpen, setTabsModalOpen] = useState(false);
  const [langModalOpen, setLangModalOpen] = useState(false);
  const [draftHiddenTabs, setDraftHiddenTabs] = useState<string[]>([]);

  const fontInputRef = useRef<HTMLInputElement>(null);
  const emojiInputRef = useRef<HTMLInputElement>(null);

  const q = search.trim().toLowerCase();

  const filteredSections = useMemo(() => {
    if (!q) return [];
    const results: { section: MenuSectionDef; items: MenuItemDef[] }[] = [];
    for (const sec of MENU_SECTIONS) {
      const matched = sec.items.filter((it) => {
        const hay = `${it.titleEn} ${it.titleAr} ${it.descEn ?? ''} ${it.descAr ?? ''}`.toLowerCase();
        return hay.includes(q);
      });
      if (matched.length > 0) results.push({ section: sec, items: matched });
    }
    return results;
  }, [q]);

  const currentSection = useMemo(
    () => MENU_SECTIONS.find((s) => s.id === activeSection) ?? null,
    [activeSection]
  );

  const handlePickFont = async (
    e: React.ChangeEvent<HTMLInputElement>,
    isEmoji: boolean
  ) => {
    const file = e.target.files?.[0];
    e.target.value = '';
    if (!file) return;
    if (file.size > 40 * 1024 * 1024) {
      onToast(
        tr(lang, 'Font file is too large (max 40 MB).', 'حجم الخط كبير جداً (الحد الأقصى 40 MB).')
      );
      return;
    }
    const buffer = await file.arrayBuffer();
    const kind = detectFontKind(buffer);
    if (kind === 'unknown' && !/\.(ttf|otf|ttc)$/i.test(file.name)) {
      onToast(
        tr(lang, 'Use a valid .ttf or .otf file.', 'استخدم ملف خط صالح بصيغة .ttf أو .otf.')
      );
      return;
    }
    const family = sanitizeFontFamily(file.name.replace(/\.[^.]+$/, ''));
    const ok = await loadFontFaceFromBuffer(family, buffer);
    const info = {
      name: file.name,
      family,
      size: file.size,
      kind,
      appliedAt: Date.now(),
    };
    if (isEmoji) onSetEmojiFont(info);
    else onSetTextFont(info);
    onToast(
      ok
        ? tr(lang, 'Font applied across Instafion.', 'تم تطبيق الخط بنجاح.')
        : tr(lang, 'Font saved locally.', 'تم حفظ الخط محلياً.')
    );
  };

  const getToggleValue = (item: MenuItemDef): boolean => {
    if (item.specialToggle === 'ghostMode') return state.ghostMode;
    if (item.specialToggle === 'callRecording') return state.callRecording;
    if (item.specialToggle === 'trace') return state.traceEnabled;
    if (item.featureKey) return Boolean(state.features[item.featureKey]);
    return false;
  };

  const handleToggle = (item: MenuItemDef, next: boolean) => {
    if (item.specialToggle === 'ghostMode') {
      onUpdateState((prev) => ({ ...prev, ghostMode: next }));
      return;
    }
    if (item.specialToggle === 'callRecording') {
      onUpdateState((prev) => ({ ...prev, callRecording: next }));
      onToast(
        next
          ? tr(lang, 'Call recording preference: ON', 'تسجيل المكالمات: مفعّل')
          : tr(lang, 'Call recording preference: OFF', 'تسجيل المكالمات: متوقف')
      );
      return;
    }
    if (item.specialToggle === 'trace') {
      onUpdateState((prev) => ({
        ...prev,
        traceEnabled: next,
        features: {
          ...prev.features,
          trace_taps: next ? prev.features.trace_taps : false,
          trace_deep: next ? prev.features.trace_deep : false,
        },
      }));
      onToast(
        next
          ? tr(lang, 'Trace logging enabled', 'تم تفعيل سجل التتبع')
          : tr(lang, 'Trace logging disabled', 'تم إيقاف سجل التتبع')
      );
      return;
    }
    if (item.featureKey) onSetFeature(item.featureKey, next);
  };

  const handleAction = (item: MenuItemDef) => {
    if (item.kind === 'screen' && item.screen) {
      onNavigate(item.screen);
      return;
    }
    switch (item.actionId) {
      case 'tabs':
        setDraftHiddenTabs([...state.hiddenTabs]);
        setTabsModalOpen(true);
        break;
      case 'pick_font':
        fontInputRef.current?.click();
        break;
      case 'pick_emoji':
        emojiInputRef.current?.click();
        break;
      case 'reset_font':
        onSetTextFont(null);
        onSetEmojiFont(null);
        onToast(tr(lang, 'Font and emoji reset.', 'تمت إعادة ضبط الخط والإيموجي.'));
        break;
      case 'translate_lang':
        setLangModalOpen(true);
        break;
      case 'save_trace': {
        const report = [
          `Instafion Trace Log — ${new Date().toISOString()}`,
          `Language: ${state.language}`,
          `Theme: ${state.themeMode}${state.amoled ? ' (AMOLED)' : ''}`,
          `App icon: ${state.appIcon}`,
          `Trace enabled: ${state.traceEnabled}`,
          `Active features: ${Object.entries(state.features)
            .filter(([, v]) => v)
            .map(([k]) => k)
            .join(', ')}`,
        ].join('\n');
        const blob = new Blob([report], { type: 'text/plain;charset=utf-8' });
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = `instafion_trace_${Date.now()}.txt`;
        a.click();
        URL.revokeObjectURL(url);
        onToast(tr(lang, 'Trace log downloaded.', 'تم حفظ سجل التتبع.'));
        break;
      }
      case 'scan_messages':
        onUpdateState((prev) => ({
          ...prev,
          diagNotes: {
            ...prev.diagNotes,
            'dm.probe': `scanned at ${new Date().toLocaleTimeString()}`,
          },
        }));
        onToast(
          tr(lang, 'Scan finished. Open Diagnostics.', 'تم الفحص. افتح التشخيص.')
        );
        break;
      default:
        break;
    }
  };

  const getDynamicTitle = (item: MenuItemDef): string => {
    if (item.id === 'app_font' && state.textFont) {
      return tr(lang, 'Local app font (custom)', 'خط التطبيق (مخصص)');
    }
    if (item.id === 'app_emoji' && state.emojiFont) {
      return tr(lang, 'Local emoji font (custom)', 'إيموجي التطبيق (مخصص)');
    }
    return itemTitle(item, lang);
  };

  const getDynamicDesc = (item: MenuItemDef): string => {
    if (item.id === 'translate_to') {
      const found = TRANSLATOR_LANGUAGES.find((l) => l.code === state.translateTo);
      return found ? found.name : state.translateTo;
    }
    if (item.id === 'app_font' && state.textFont) return state.textFont.name;
    if (item.id === 'app_emoji' && state.emojiFont) return state.emojiFont.name;
    return itemDesc(item, lang);
  };

  const renderRow = (sec: MenuSectionDef, item: MenuItemDef, idx: number, total: number) => {
    const desc = getDynamicDesc(item);
    const isToggle = item.kind === 'toggle';
    const checked = isToggle ? getToggleValue(item) : false;

    return (
      <div
        key={item.id}
        role="button"
        tabIndex={0}
        onClick={() => (isToggle ? handleToggle(item, !checked) : handleAction(item))}
        onKeyDown={(e) => {
          if (e.key === 'Enter' || e.key === ' ') {
            e.preventDefault();
            if (isToggle) handleToggle(item, !checked);
            else handleAction(item);
          }
        }}
        className={`flex min-h-[68px] cursor-pointer items-center gap-3.5 px-4 py-3.5 transition-colors hover:bg-[var(--v-card-hover)] focus-visible:outline-2 focus-visible:outline-[#8B5CF6] ${
          idx < total - 1 ? 'border-b border-[var(--v-border)]' : ''
        }`}
      >
        <ItemIcon item={item} accent={sec.accent} />
        <div className="min-w-0 flex-1">
          <div className="text-[14.5px] font-bold leading-snug text-[var(--v-text)]">
            {getDynamicTitle(item)}
          </div>
          {desc && (
            <div className="mt-0.5 text-[12px] leading-relaxed text-[var(--v-sub)]">
              {desc}
            </div>
          )}
        </div>
        {isToggle ? (
          <ToggleSwitch
            checked={checked}
            onChange={(next) => handleToggle(item, next)}
            label={getDynamicTitle(item)}
          />
        ) : (
          <div className="flex h-8 w-8 shrink-0 items-center justify-center rounded-lg bg-[var(--v-card-elevated)] text-[var(--v-sub)]">
            <Arrow className="h-4 w-4" />
          </div>
        )}
      </div>
    );
  };

  return (
    <div className="space-y-4">
      <input
        ref={fontInputRef}
        type="file"
        accept=".ttf,.otf,.ttc,font/ttf,font/otf,application/octet-stream"
        className="hidden"
        onChange={(e) => handlePickFont(e, false)}
      />
      <input
        ref={emojiInputRef}
        type="file"
        accept=".ttf,.otf,.ttc,font/ttf,font/otf,application/octet-stream"
        className="hidden"
        onChange={(e) => handlePickFont(e, true)}
      />

      {/* Sleek Hero with App Icon + Uniform Quick Actions */}
      <InstafionHeroHeader
        lang={lang}
        appIcon={state.appIcon}
        onTitleClick={() => onNavigate('about')}
        actions={
          <>
            <button
              type="button"
              onClick={() => onNavigate('ig_preview')}
              className="inline-flex h-10 items-center justify-center gap-2 rounded-xl bg-white px-4 text-[13px] font-bold text-[#18181B] shadow-sm transition-transform hover:bg-white/90 active:scale-[0.98] whitespace-nowrap"
            >
              <Smartphone className="h-4 w-4" />
              <span>{tr(lang, 'Live Preview', 'معاينة مدمجة')}</span>
            </button>
            <button
              type="button"
              onClick={() => onNavigate('app_icons')}
              className="inline-flex h-10 items-center justify-center gap-2 rounded-xl border border-white/25 bg-white/10 px-4 text-[13px] font-bold text-white backdrop-blur-xs transition-colors hover:bg-white/20 active:scale-[0.98] whitespace-nowrap"
            >
              <Layers className="h-4 w-4" />
              <span>{tr(lang, 'App Icons', 'أيقونات التطبيق')}</span>
            </button>
          </>
        }
      />

      {/* Clean Official Social Bar */}
      <div className="grid grid-cols-2 gap-2.5">
        <a
          href="https://t.me/llllllz0"
          target="_blank"
          rel="noopener noreferrer"
          className="flex h-11 items-center justify-between gap-2 rounded-[14px] border border-[var(--v-border)] bg-[var(--v-card)] px-3.5 text-[13px] font-bold text-[var(--v-text)] transition-colors hover:border-[#0EA5E9]/45 hover:bg-[var(--v-card-hover)]"
        >
          <span className="flex min-w-0 items-center gap-2">
            <span className="text-[#0EA5E9]">
              <TelegramMark />
            </span>
            <span className="truncate">{tr(lang, 'Telegram Channel', 'قناة تليجرام')}</span>
          </span>
          <ExternalLink className="h-3.5 w-3.5 shrink-0 text-[var(--v-sub)]" />
        </a>

        <a
          href="https://www.instagram.com/_eufx"
          target="_blank"
          rel="noopener noreferrer"
          className="flex h-11 items-center justify-between gap-2 rounded-[14px] border border-[var(--v-border)] bg-[var(--v-card)] px-3.5 text-[13px] font-bold text-[var(--v-text)] transition-colors hover:border-[#EC4899]/45 hover:bg-[var(--v-card-hover)]"
        >
          <span className="flex min-w-0 items-center gap-2">
            <span className="text-[#EC4899]">
              <InstagramMark />
            </span>
            <span className="truncate" dir="ltr">@_eufx</span>
          </span>
          <ExternalLink className="h-3.5 w-3.5 shrink-0 text-[var(--v-sub)]" />
        </a>
      </div>

      {/* Search Bar */}
      <div className="relative">
        <Search className="pointer-events-none absolute start-4 top-1/2 h-[18px] w-[18px] -translate-y-1/2 text-[var(--v-sub)]" />
        <input
          type="text"
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          placeholder={tr(lang, 'Search Instafion settings…', 'ابحث في إعدادات انستافيون…')}
          className="h-12 w-full rounded-[16px] border border-[var(--v-border)] bg-[var(--v-card)] ps-11 pe-4 text-[14.5px] text-[var(--v-text)] placeholder:text-[var(--v-sub)] focus:border-[#8B5CF6] focus:outline-none"
        />
      </div>

      {/* Back Button when searching or inside a category */}
      {(currentSection || q) && (
        <div className="flex items-center justify-between">
          <BackBar
            lang={lang}
            onBack={() => {
              setSearch('');
              onSelectSection(null);
            }}
          />
          {currentSection && !q && (
            <span className="font-mono text-xs font-semibold tabular-nums text-[var(--v-sub)]">
              {currentSection.items.length} {tr(lang, 'items', 'خيار')}
            </span>
          )}
        </div>
      )}

      {/* Search Results */}
      {q ? (
        filteredSections.length === 0 ? (
          <Card className="p-10 text-center text-sm text-[var(--v-sub)]">
            {tr(lang, 'No matching settings found.', 'لا توجد نتائج مطابقة للبحث.')}
          </Card>
        ) : (
          <div className="space-y-4">
            {filteredSections.map(({ section, items }) => (
              <Card key={section.id} title={sectionTitle(section, lang)}>
                {items.map((it, idx) => renderRow(section, it, idx, items.length))}
              </Card>
            ))}
          </div>
        )
      ) : currentSection ? (
        /* Active Section View */
        <Card title={sectionTitle(currentSection, lang)}>
          {currentSection.items.map((it, idx) =>
            renderRow(currentSection, it, idx, currentSection.items.length)
          )}
        </Card>
      ) : (
        /* Organized Uniform 2x4 / 4x2 Category Grid */
        <div className="grid grid-cols-2 gap-3 sm:grid-cols-4">
          {MENU_SECTIONS.map((sec) => (
            <button
              key={sec.id}
              type="button"
              onClick={() => onSelectSection(sec.id)}
              className="group flex min-h-[118px] flex-col items-start justify-between rounded-[20px] border border-[var(--v-border)] bg-[var(--v-card)] p-4 text-start transition-all hover:border-[var(--v-border-strong)] hover:bg-[var(--v-card-hover)] active:scale-[0.98]"
            >
              <div className="flex w-full items-center justify-between gap-2">
                <SectionIcon id={sec.id} accent={sec.accent} />
                <span className="font-mono text-xs font-bold tabular-nums text-[var(--v-sub)]">
                  {sec.items.length}
                </span>
              </div>
              <div className="mt-3 w-full">
                <div className="text-[14.5px] font-extrabold text-[var(--v-text)]">
                  {sectionTitle(sec, lang)}
                </div>
                <div className="mt-0.5 flex items-center justify-between text-[11.5px] text-[var(--v-sub)]">
                  <span>{tr(lang, 'Open', 'فتح')}</span>
                  <Arrow className="h-3.5 w-3.5 transition-transform group-hover:translate-x-0.5 rtl:group-hover:-translate-x-0.5" />
                </div>
              </div>
            </button>
          ))}
        </div>
      )}

      {/* Bottom Tabs Modal */}
      <Modal
        open={tabsModalOpen}
        title={tr(lang, 'Bottom tabs', 'التبويبات السفلية')}
        onClose={() => setTabsModalOpen(false)}
      >
        <p className="mb-3 text-xs text-[var(--v-sub)]">
          {tr(
            lang,
            'Choose which tabs to hide (Home and Profile always stay).',
            'اختر التبويبات التي تريد إخفاءها (الرئيسية والملف الشخصي يبقيان دائماً).'
          )}
        </p>
        <div className="divide-y divide-[var(--v-border)] rounded-xl border border-[var(--v-border)]">
          {BOTTOM_TABS.map((tab) => {
            const hidden = draftHiddenTabs.includes(tab.id);
            return (
              <label
                key={tab.id}
                className="flex cursor-pointer items-center justify-between px-4 py-3 text-sm font-medium"
              >
                <span>{tr(lang, tab.en, tab.ar)}</span>
                <input
                  type="checkbox"
                  checked={hidden}
                  onChange={() => {
                    setDraftHiddenTabs((prev) =>
                      prev.includes(tab.id)
                        ? prev.filter((x) => x !== tab.id)
                        : [...prev, tab.id]
                    );
                  }}
                  className="h-4 w-4 accent-[#8B5CF6]"
                />
              </label>
            );
          })}
        </div>
        <div className="mt-4 flex justify-end gap-2">
          <ActionButton variant="secondary" onClick={() => setTabsModalOpen(false)}>
            {tr(lang, 'Cancel', 'إلغاء')}
          </ActionButton>
          <ActionButton
            variant="violet"
            onClick={() => {
              onUpdateState((prev) => ({ ...prev, hiddenTabs: draftHiddenTabs }));
              setTabsModalOpen(false);
              onToast(tr(lang, 'Saved', 'تم الحفظ'));
            }}
          >
            {tr(lang, 'Save', 'حفظ')}
          </ActionButton>
        </div>
      </Modal>

      {/* Translator Language Modal */}
      <Modal
        open={langModalOpen}
        title={tr(lang, 'Translate to', 'الترجمة إلى')}
        onClose={() => setLangModalOpen(false)}
      >
        <div className="max-h-[55vh] divide-y divide-[var(--v-border)] overflow-y-auto rounded-xl border border-[var(--v-border)]">
          {TRANSLATOR_LANGUAGES.map((opt) => {
            const selected = opt.code === state.translateTo;
            return (
              <button
                key={opt.code}
                type="button"
                onClick={() => {
                  onUpdateState((prev) => ({ ...prev, translateTo: opt.code }));
                  setLangModalOpen(false);
                  onToast(`${tr(lang, 'Translate to', 'الترجمة إلى')}: ${opt.name}`);
                }}
                className={`flex w-full items-center justify-between px-4 py-3 text-sm transition-colors hover:bg-[var(--v-card-hover)] ${
                  selected ? 'font-bold text-[#8B5CF6]' : 'text-[var(--v-text)]'
                }`}
              >
                <span>{opt.name}</span>
                <span className="font-mono text-xs text-[var(--v-sub)]">
                  {opt.code}
                </span>
              </button>
            );
          })}
        </div>
      </Modal>
    </div>
  );
}
