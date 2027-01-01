import React, { useMemo, useRef, useState } from 'react';
import {
  Activity,
  Archive,
  BadgeCheck,
  Bug,
  ChevronLeft,
  ChevronRight,
  Download,
  EyeOff,
  Film,
  FolderArchive,
  Info,
  Languages,
  Library,
  Lock,
  MessageSquare,
  Mic,
  Palette,
  RefreshCw,
  Search,
  Settings,
  Shield,
  Sliders,
  Sparkles,
  Trash2,
  Type,
  Wrench,
  BarChart3,
  FileJson,
  HardDrive,
  RotateCcw,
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
import type { ScreenId, SectionId, VenistaState } from '../types';
import {
  ActionButton,
  BackBar,
  Card,
  Modal,
  ToggleSwitch,
  VenistaHeroHeader,
} from './ui';
import {
  detectFontKind,
  loadFontFaceFromBuffer,
  sanitizeFontFamily,
} from '../utils/fontUtils';

function SectionIcon({ id, accent }: { id: SectionId; accent: string }) {
  const props = { className: 'h-5 w-5', style: { color: accent } };
  const map: Record<SectionId, React.ReactNode> = {
    privacy: <Shield {...props} />,
    messages: <MessageSquare {...props} />,
    media: <Download {...props} />,
    reels: <Film {...props} />,
    hiding: <EyeOff {...props} />,
    appearance: <Palette {...props} />,
    tools: <Wrench {...props} />,
    general: <Settings {...props} />,
  };
  return (
    <div
      className="flex h-[36px] w-[36px] shrink-0 items-center justify-center rounded-[11px]"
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
      node = <Download className={cls} style={{ color: accent }} />;
      break;
    case 'voice_picker':
      node = <Mic className={cls} style={{ color: accent }} />;
      break;
    case 'app_font':
    case 'story_fonts':
    case 'fonts_repo':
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
      className="flex h-[38px] w-[38px] shrink-0 items-center justify-center rounded-[12px]"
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
  state: VenistaState;
  activeSection: SectionId | null;
  onSelectSection: (id: SectionId | null) => void;
  onNavigate: (screen: ScreenId) => void;
  onSetFeature: (key: string, value: boolean) => void;
  onUpdateState: (fn: (prev: VenistaState) => VenistaState) => void;
  onSetTextFont: (font: VenistaState['textFont']) => void;
  onSetEmojiFont: (font: VenistaState['emojiFont']) => void;
  onToast: (msg: string) => void;
}) {
  const lang = state.language;
  const rtl = lang === 'ar';
  const Arrow = rtl ? ChevronLeft : ChevronRight;

  const [search, setSearch] = useState('');
  const [tabsModalOpen, setTabsModalOpen] = useState(false);
  const [langModalOpen, setLangModalOpen] = useState(false);
  const [traceModalOpen, setTraceModalOpen] = useState(false);
  const [traceInput, setTraceInput] = useState('');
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
      onToast(tr(lang, 'This font file is too large (limit 40 MB).', 'حجم الخط كبير جداً (الحد الأقصى 40 MB).'));
      return;
    }
    const buffer = await file.arrayBuffer();
    const kind = detectFontKind(buffer);
    if (kind === 'unknown' && !/\.(ttf|otf|ttc)$/i.test(file.name)) {
      onToast(
        tr(
          lang,
          'This file is not a usable font. Use a .ttf or .otf file.',
          'هذا الملف ليس خطاً صالحاً. استخدم ملف .ttf أو .otf.'
        )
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
    if (isEmoji) {
      onSetEmojiFont(info);
    } else {
      onSetTextFont(info);
    }
    onToast(
      ok
        ? tr(lang, 'Applied. It shows on every screen.', 'تم التطبيق بنجاح.')
        : tr(lang, 'Font saved, preview may require TTF/OTF support.', 'تم حفظ الخط.')
    );
  };

  const getToggleValue = (item: MenuItemDef): boolean => {
    if (item.specialToggle === 'ghostMode') return state.ghostMode;
    if (item.specialToggle === 'callRecording') return state.callRecording;
    if (item.specialToggle === 'trace') {
      return Boolean(state.features.trace && state.traceUnlocked);
    }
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
          ? tr(lang, 'Call recording: ON (both sides)', 'تسجيل المكالمات: مفعّل')
          : tr(lang, 'Call recording: OFF', 'تسجيل المكالمات: متوقف')
      );
      return;
    }
    if (item.specialToggle === 'trace') {
      if (!next) {
        onSetFeature('trace', false);
        return;
      }
      if (state.traceUnlocked) {
        onUpdateState((prev) => ({
          ...prev,
          features: {
            ...prev.features,
            trace: true,
            trace_taps: true,
            trace_deep: true,
          },
        }));
      } else {
        setTraceInput('');
        setTraceModalOpen(true);
      }
      return;
    }
    if (item.featureKey) {
      onSetFeature(item.featureKey, next);
    }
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
        if (!state.traceUnlocked) {
          setTraceInput('');
          setTraceModalOpen(true);
          return;
        }
        const report = [
          `Venista Trace Log — ${new Date().toISOString()}`,
          `Language: ${state.language}`,
          `Theme: ${state.themeMode}${state.amoled ? ' (AMOLED)' : ''}`,
          `Trace taps: ${state.features.trace_taps}`,
          `Deep trace: ${state.features.trace_deep}`,
          `Active features: ${Object.entries(state.features)
            .filter(([, v]) => v)
            .map(([k]) => k)
            .join(', ')}`,
        ].join('\n');
        const blob = new Blob([report], { type: 'text/plain;charset=utf-8' });
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = `venista_trace_${Date.now()}.txt`;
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
          tr(
            lang,
            'Done. Open Diagnostics and copy the report.',
            'تم الفحص. افتح التشخيص لنسخ التقرير.'
          )
        );
        break;
      default:
        break;
    }
  };

  const getDynamicTitle = (item: MenuItemDef): string => {
    if (item.id === 'app_font' && state.textFont) {
      return tr(lang, 'App font (custom)', 'خط التطبيق (مخصص)');
    }
    if (item.id === 'app_emoji' && state.emojiFont) {
      return tr(lang, 'App emoji (custom)', 'إيموجي التطبيق (مخصص)');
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
        className={`flex min-h-[64px] cursor-pointer items-center gap-3.5 px-3.5 py-3 transition-colors hover:bg-[var(--v-card-hover)] focus-visible:outline-2 focus-visible:outline-[#8B5CF6] ${
          idx < total - 1 ? 'border-b border-[var(--v-border)]' : ''
        }`}
      >
        <ItemIcon item={item} accent={sec.accent} />
        <div className="min-w-0 flex-1">
          <div className="text-[15px] font-medium text-[var(--v-text)]">
            {getDynamicTitle(item)}
          </div>
          {desc && (
            <div className="mt-0.5 text-[12px] leading-snug text-[var(--v-sub)]">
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
          <Arrow className="h-5 w-5 shrink-0 text-[var(--v-sub)]" />
        )}
      </div>
    );
  };

  return (
    <div className="space-y-3.5">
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

      <VenistaHeroHeader onTitleClick={() => onNavigate('about')} />

      {/* Search Box */}
      <div className="relative">
        <Search className="pointer-events-none absolute start-4 top-1/2 h-[18px] w-[18px] -translate-y-1/2 text-[var(--v-sub)]" />
        <input
          type="text"
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          placeholder={tr(lang, 'Search settings…', 'بحث في الإعدادات…')}
          className="w-full rounded-[18px] border border-[var(--v-border)] bg-[var(--v-card)] py-3.5 ps-11 pe-4 text-[15px] text-[var(--v-text)] placeholder:text-[var(--v-sub)] focus:border-[#8B5CF6] focus:outline-none"
        />
      </div>

      {/* Back row when inside a section or searching */}
      {(currentSection || q) && (
        <div className="pt-0.5">
          <BackBar
            lang={lang}
            onBack={() => {
              setSearch('');
              onSelectSection(null);
            }}
          />
        </div>
      )}

      {/* Search Results */}
      {q ? (
        filteredSections.length === 0 ? (
          <p className="py-10 text-center text-sm text-[var(--v-sub)]">
            {tr(lang, 'Nothing matches', 'لا توجد نتائج مطابقة')}
          </p>
        ) : (
          <div className="space-y-4">
            {filteredSections.map(({ section, items }) => (
              <div key={section.id} className="space-y-2">
                <div className="px-2.5 text-[12px] font-bold tracking-wider text-[var(--v-sub)]">
                  {sectionTitle(section, lang)}
                </div>
                <Card>
                  {items.map((it, idx) => renderRow(section, it, idx, items.length))}
                </Card>
              </div>
            ))}
          </div>
        )
      ) : currentSection ? (
        /* Active Category Items */
        <div className="space-y-2">
          <div className="flex items-center justify-between px-2.5">
            <span className="text-[12px] font-bold tracking-wider text-[var(--v-sub)]">
              {sectionTitle(currentSection, lang)}
            </span>
            <span className="font-mono text-xs tabular-nums text-[var(--v-sub)]">
              {currentSection.items.length}
            </span>
          </div>
          <Card>
            {currentSection.items.map((it, idx) =>
              renderRow(currentSection, it, idx, currentSection.items.length)
            )}
          </Card>
        </div>
      ) : (
        /* Paginated Category Landing Card */
        <Card className="mt-1">
          {MENU_SECTIONS.map((sec, idx) => (
            <button
              key={sec.id}
              type="button"
              onClick={() => onSelectSection(sec.id)}
              className={`flex min-h-[60px] w-full items-center gap-3.5 px-4 py-3.5 text-start transition-colors hover:bg-[var(--v-card-hover)] ${
                idx < MENU_SECTIONS.length - 1 ? 'border-b border-[var(--v-border)]' : ''
              }`}
            >
              <SectionIcon id={sec.id} accent={sec.accent} />
              <span className="flex-1 text-[16px] font-bold text-[var(--v-text)]">
                {sectionTitle(sec, lang)}
              </span>
              <span className="font-mono text-[13px] tabular-nums text-[var(--v-sub)]">
                {sec.items.length}
              </span>
              <Arrow className="h-5 w-5 shrink-0 text-[var(--v-sub)]" />
            </button>
          ))}
        </Card>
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
                className="flex cursor-pointer items-center justify-between px-4 py-3 text-sm"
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
              onToast(tr(lang, 'Done', 'تم'));
            }}
          >
            {tr(lang, 'Save', 'حفظ')}
          </ActionButton>
        </div>
      </Modal>

      {/* Translator Target Language Modal */}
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

      {/* Trace Log Lock Modal */}
      <Modal
        open={traceModalOpen}
        title={tr(lang, 'Unlock activity logging', 'فتح قفل سجل التتبع')}
        onClose={() => setTraceModalOpen(false)}
      >
        <p className="mb-3 text-sm text-[var(--v-sub)]">
          {tr(
            lang,
            'Enter the trace access code to enable activity logging. (Default: venista)',
            'أدخل رمز التتبع لتفعيل تسجيل النشاط. (الافتراضي: venista)'
          )}
        </p>
        <input
          type="password"
          value={traceInput}
          onChange={(e) => setTraceInput(e.target.value)}
          placeholder={tr(lang, 'Access code', 'رمز الوصول')}
          className="w-full rounded-xl border border-[var(--v-border)] bg-[var(--v-bg)] px-4 py-2.5 text-sm text-[var(--v-text)] focus:border-[#8B5CF6] focus:outline-none"
        />
        <div className="mt-4 flex justify-end gap-2">
          <ActionButton variant="secondary" onClick={() => setTraceModalOpen(false)}>
            {tr(lang, 'Cancel', 'إلغاء')}
          </ActionButton>
          <ActionButton
            variant="violet"
            onClick={() => {
              if (traceInput.trim().toLowerCase() === state.traceCode.toLowerCase()) {
                onUpdateState((prev) => ({
                  ...prev,
                  traceUnlocked: true,
                  features: {
                    ...prev.features,
                    trace: true,
                    trace_taps: true,
                    trace_deep: true,
                  },
                }));
                setTraceModalOpen(false);
                onToast(tr(lang, 'Activity logging unlocked', 'تم فتح سجل النشاط'));
              } else {
                onToast(tr(lang, 'Invalid code', 'رمز غير صحيح'));
              }
            }}
          >
            {tr(lang, 'Unlock', 'فتح')}
          </ActionButton>
        </div>
      </Modal>
    </div>
  );
}
