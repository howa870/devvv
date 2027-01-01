import React, { useState } from 'react';
import { MainMenu } from './components/MainMenu';
import { FontsRepoScreen } from './components/screens/FontsRepoScreen';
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
import { useVenistaStore } from './store/useVenistaStore';
import type { ScreenId, SectionId } from './types';

export function App() {
  const store = useVenistaStore();
  const { state, toast, showToast } = store;

  const [screen, setScreen] = useState<ScreenId>('menu');
  const [activeSection, setActiveSection] = useState<SectionId | null>(null);

  const goHome = () => setScreen('menu');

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
      case 'fonts_repo':
        return (
          <FontsRepoScreen
            state={state}
            onSetTextFont={store.setTextFont}
            onSetEmojiFont={store.setEmojiFont}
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
      <main className="mx-auto w-full max-w-[720px] px-4 py-5 sm:px-6 sm:py-7">
        {renderScreen()}
      </main>

      {toast && (
        <div className="pointer-events-none fixed inset-x-0 bottom-6 z-50 flex justify-center px-4">
          <div className="rounded-2xl border border-[var(--v-border)] bg-[var(--v-card)] px-4 py-2.5 text-sm font-medium text-[var(--v-text)] shadow-xl">
            {toast}
          </div>
        </div>
      )}
    </div>
  );
}

export default App;
