import React, { useState } from 'react';
import { Globe, Home, Layers, Moon, Smartphone, Sun } from 'lucide-react';
import { MainMenu } from './components/MainMenu';
import { AppIconsScreen } from './components/screens/AppIconsScreen';
import { InstagramPreviewScreen } from './components/screens/InstagramPreviewScreen';
import { LookScreen } from './components/screens/LookScreen';
import { StoryFontsScreen } from './components/screens/StoryFontsScreen';
import { ArchiveScreen } from './components/screens/ArchiveScreen';
import { HiddenChatsScreen } from './components/screens/HiddenChatsScreen';
import { DmHistoryScreen } from './components/screens/DmHistoryScreen';
import {
  MediaSaverScreen,
  VoicePickerScreen,
} from './components/screens/MediaSaverScreen';
import { UsageScreen } from './components/screens/UsageScreen';
import { MetaConfigScreen } from './components/screens/MetaConfigScreen';
import { DiagScreen } from './components/screens/DiagScreen';
import {
  AboutScreen,
  CrashReportsScreen,
  DevModeScreen,
  LanguageScreen,
  LibraryScreen,
  MiscScreen,
  OtaScreen,
} from './components/screens/GeneralScreens';
import { getIconDataUrl } from './data/appIcons';
import { tr } from './data/i18n';
import { useInstafionStore } from './store/useInstafionStore';
import type { ScreenId, SectionId } from './types';

export function App() {
  const store = useInstafionStore();
  const { state, toast, showToast } = store;
  const lang = state.language;

  const [screen, setScreen] = useState<ScreenId>('menu');
  const [activeSection, setActiveSection] = useState<SectionId | null>(null);

  const goHome = () => setScreen('menu');

  const isDarkNow =
    state.themeMode === 'dark' ||
    (state.themeMode === 'system' &&
      typeof window !== 'undefined' &&
      window.matchMedia('(prefers-color-scheme: dark)').matches);

  const renderScreen = () => {
    switch (screen) {
      case 'menu':
        return (
          <MainMenu
            state={state}
            activeSection={activeSection}
            onSelectSection={setActiveSection}
            onNavigate={setScreen}
            onSetFeature={store.setFeature}
            onUpdateState={store.updateState}
            onSetTextFont={store.setTextFont}
            onSetEmojiFont={store.setEmojiFont}
            onToast={showToast}
          />
        );
      case 'app_icons':
        return (
          <AppIconsScreen
            state={state}
            onSetAppIcon={store.setAppIcon}
            onBack={goHome}
            onToast={showToast}
          />
        );
      case 'ig_preview':
        return (
          <InstagramPreviewScreen
            state={state}
            onSetFeature={store.setFeature}
            onAddArchiveDownload={store.addArchiveDownload}
            onBack={goHome}
            onToast={showToast}
          />
        );
      case 'look':
        return (
          <LookScreen
            state={state}
            onSetThemeMode={store.setThemeMode}
            onSetTextFont={store.setTextFont}
            onSetEmojiFont={store.setEmojiFont}
            onNavigate={setScreen}
            onBack={goHome}
            onToast={showToast}
          />
        );
      case 'story_fonts':
        return (
          <StoryFontsScreen
            state={state}
            onAddStoryFonts={store.addStoryFonts}
            onRemoveStoryFont={store.removeStoryFont}
            onClearStoryFonts={store.clearStoryFonts}
            onBack={goHome}
            onToast={showToast}
          />
        );
      case 'archive':
        return (
          <ArchiveScreen
            state={state}
            onBack={goHome}
            onToast={showToast}
          />
        );
      case 'hidden_chats':
        return (
          <HiddenChatsScreen
            state={state}
            onUpdateState={store.updateState}
            onAddChat={store.addChat}
            onToggleChatHidden={store.toggleChatHidden}
            onUnhideAll={store.unhideAllChats}
            onBack={goHome}
            onToast={showToast}
          />
        );
      case 'dm_history':
        return (
          <DmHistoryScreen
            state={state}
            onAddEntries={store.addDmHistoryEntries}
            onClear={store.clearDmHistory}
            onBack={goHome}
            onToast={showToast}
          />
        );
      case 'media_saver':
        return (
          <MediaSaverScreen
            state={state}
            onAddArchiveDownload={store.addArchiveDownload}
            onBack={goHome}
            onToast={showToast}
          />
        );
      case 'voice_picker':
        return (
          <VoicePickerScreen
            state={state}
            onBack={goHome}
            onToast={showToast}
          />
        );
      case 'usage':
        return <UsageScreen state={state} onBack={goHome} />;
      case 'metaconfig':
        return (
          <MetaConfigScreen
            state={state}
            onUpdateState={store.updateState}
            onBack={goHome}
            onToast={showToast}
          />
        );
      case 'diag':
        return <DiagScreen state={state} onBack={goHome} onToast={showToast} />;
      case 'about':
        return <AboutScreen state={state} onBack={goHome} />;
      case 'crash_reports':
        return (
          <CrashReportsScreen
            state={state}
            onAddCrashReport={store.addCrashReport}
            onClearCrashReports={store.clearCrashReports}
            onBack={goHome}
            onToast={showToast}
          />
        );
      case 'devmode':
        return (
          <DevModeScreen
            state={state}
            onUpdateState={store.updateState}
            onBack={goHome}
            onToast={showToast}
          />
        );
      case 'ota':
        return (
          <OtaScreen
            state={state}
            onUpdateState={store.updateState}
            onBack={goHome}
            onToast={showToast}
          />
        );
      case 'library':
        return (
          <LibraryScreen
            state={state}
            onNavigate={setScreen}
            onBack={goHome}
          />
        );
      case 'misc':
        return (
          <MiscScreen
            state={state}
            onUpdateState={store.updateState}
            onResetAll={store.resetAllSettings}
            onBack={goHome}
            onToast={showToast}
          />
        );
      case 'language':
        return (
          <LanguageScreen
            state={state}
            onSetLanguage={store.setLanguage}
            onSetThemeMode={store.setThemeMode}
            onBack={goHome}
            onToast={showToast}
          />
        );
      default:
        return null;
    }
  };

  return (
    <div className="min-h-screen bg-[var(--v-bg)] text-[var(--v-text)] transition-colors duration-150">
      {/* Sleek Sticky Top Bar */}
      <header className="sticky top-0 z-30 border-b border-[var(--v-border)] bg-[var(--v-card)]/90 backdrop-blur-md">
        <div className="mx-auto flex h-14 max-w-[920px] items-center justify-between gap-2 px-4 sm:px-6">
          <button
            type="button"
            onClick={() => {
              setScreen('menu');
              setActiveSection(null);
            }}
            className="flex min-w-0 items-center gap-2.5 text-start"
          >
            <img
              src={getIconDataUrl(state.appIcon)}
              alt="Instafion"
              className="h-8 w-8 shrink-0 rounded-[9px] shadow-xs"
            />
            <span className="truncate text-[16px] font-extrabold tracking-tight text-[var(--v-text)]">
              {tr(lang, 'Instafion', 'انستافيون')}
            </span>
          </button>

          <nav className="flex items-center gap-1.5">
            <button
              type="button"
              onClick={() => {
                setScreen('menu');
                setActiveSection(null);
              }}
              aria-label="Home"
              className={`inline-flex h-9 items-center gap-1.5 rounded-xl px-2.5 text-xs font-bold transition-colors ${
                screen === 'menu'
                  ? 'bg-[#7C3AED] text-white'
                  : 'text-[var(--v-sub)] hover:bg-[var(--v-card-hover)] hover:text-[var(--v-text)]'
              }`}
            >
              <Home className="h-4 w-4" />
              <span className="hidden sm:inline">{tr(lang, 'Home', 'الرئيسية')}</span>
            </button>

            <button
              type="button"
              onClick={() => setScreen('ig_preview')}
              aria-label="Preview"
              className={`inline-flex h-9 items-center gap-1.5 rounded-xl px-2.5 text-xs font-bold transition-colors ${
                screen === 'ig_preview'
                  ? 'bg-[#7C3AED] text-white'
                  : 'text-[var(--v-sub)] hover:bg-[var(--v-card-hover)] hover:text-[var(--v-text)]'
              }`}
            >
              <Smartphone className="h-4 w-4" />
              <span className="hidden sm:inline">{tr(lang, 'Preview', 'معاينة')}</span>
            </button>

            <button
              type="button"
              onClick={() => setScreen('app_icons')}
              aria-label="Icons"
              className={`inline-flex h-9 items-center gap-1.5 rounded-xl px-2.5 text-xs font-bold transition-colors ${
                screen === 'app_icons'
                  ? 'bg-[#7C3AED] text-white'
                  : 'text-[var(--v-sub)] hover:bg-[var(--v-card-hover)] hover:text-[var(--v-text)]'
              }`}
            >
              <Layers className="h-4 w-4" />
              <span className="hidden sm:inline">{tr(lang, 'Icons', 'الأيقونات')}</span>
            </button>

            <button
              type="button"
              onClick={() => store.setLanguage(lang === 'ar' ? 'en' : 'ar')}
              aria-label="Switch language"
              className="inline-flex h-9 items-center justify-center rounded-xl border border-[var(--v-border)] px-2.5 text-xs font-bold text-[var(--v-text)] transition-colors hover:bg-[var(--v-card-hover)]"
            >
              <Globe className="me-1 h-3.5 w-3.5 text-[#8B5CF6]" />
              {lang === 'ar' ? 'EN' : 'ع'}
            </button>

            <button
              type="button"
              onClick={() => store.setThemeMode(isDarkNow ? 'light' : 'dark')}
              aria-label="Toggle theme"
              className="inline-flex h-9 w-9 items-center justify-center rounded-xl border border-[var(--v-border)] text-[var(--v-text)] transition-colors hover:bg-[var(--v-card-hover)]"
            >
              {isDarkNow ? <Sun className="h-4 w-4 text-amber-400" /> : <Moon className="h-4 w-4 text-[#7C3AED]" />}
            </button>
          </nav>
        </div>
      </header>

      <main className="mx-auto w-full max-w-[920px] px-4 py-5 sm:px-6 sm:py-7">
        {renderScreen()}
      </main>

      {toast && (
        <div className="pointer-events-none fixed inset-x-0 bottom-6 z-50 flex justify-center px-4">
          <div className="rounded-2xl border border-[var(--v-border-strong)] bg-[var(--v-card)] px-4 py-2.5 text-sm font-bold text-[var(--v-text)] shadow-2xl">
            {toast}
          </div>
        </div>
      )}
    </div>
  );
}

export default App;
