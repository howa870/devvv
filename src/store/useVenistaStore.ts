import { useCallback, useEffect, useState } from 'react';
import { DEFAULT_FEATURES } from '../data/settingsSchema';
import type {
  AppLanguage,
  AppliedFontInfo,
  ArchiveDownload,
  CrashReport,
  DmHistoryEntry,
  HiddenChatEntry,
  StoryFontItem,
  ThemeMode,
  VenistaState,
} from '../types';
import { formatTimestamp, loadFontFaceFromUrl } from '../utils/fontUtils';

const STORAGE_KEY = 'venista_web_state_v1';

function buildWeekLabels(): { label: string; seconds: number }[] {
  const now = Date.now();
  const out: { label: string; seconds: number }[] = [];
  for (let d = 6; d >= 0; d--) {
    const dt = new Date(now - d * 86_400_000);
    const label = dt.toLocaleDateString('en-US', { weekday: 'short' });
    out.push({ label, seconds: 0 });
  }
  return out;
}

export function createInitialState(): VenistaState {
  return {
    features: { ...DEFAULT_FEATURES },
    ghostMode: false,
    callRecording: false,
    hiddenTabs: [],
    themeMode: 'dark',
    amoled: false,
    removeAds: true,
    showAdminTile: false,
    language: 'en',
    translateTo: 'ar',
    traceUnlocked: false,
    traceCode: 'venista',
    hiddenChatsCode: '0000',
    hiddenChatsMute: false,
    chats: [],
    dmHistory: [],
    archiveDownloads: [],
    archivePeople: [],
    archiveVisits: [],
    mediaItems: [],
    crashReports: [],
    textFont: null,
    emojiFont: null,
    storyFonts: [],
    metaConfigRaw: null,
    metaConfigUpdatedAt: null,
    metaConfigBackupRaw: null,
    metaConfigBackupAt: null,
    otaEnabled: true,
    otaBackground: false,
    otaFrequency: 0,
    otaLastCheck: null,
    usageToday: {
      reels: 0,
      stories: 0,
      messages: 0,
      home: 0,
      search: 0,
      profiles: 0,
      other: 0,
    },
    usageOpens: 1,
    usageWeek: buildWeekLabels(),
    diagCounters: {
      'font.mapped': 0,
      'font.textview_changed': 0,
      'call.mic_calls': 0,
      'call.peer_webrtc_calls': 0,
      'call.peer_hybrid_calls': 0,
      'call.other_calls': 0,
      'call.other_used': 0,
      'call.frames_mic': 0,
      'call.frames_peer': 0,
      'call.sessions': 0,
      'media.urls_seen': 0,
    },
    diagNotes: {
      runtime: 'Web companion (React)',
    },
  };
}

function loadState(): VenistaState {
  const base = createInitialState();
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) return base;
    const parsed = JSON.parse(raw) as Partial<VenistaState>;
    return {
      ...base,
      ...parsed,
      features: { ...DEFAULT_FEATURES, ...(parsed.features ?? {}) },
      usageToday: { ...base.usageToday, ...(parsed.usageToday ?? {}) },
      usageWeek:
        Array.isArray(parsed.usageWeek) && parsed.usageWeek.length === 7
          ? parsed.usageWeek
          : base.usageWeek,
      diagCounters: { ...base.diagCounters, ...(parsed.diagCounters ?? {}) },
      diagNotes: { ...base.diagNotes, ...(parsed.diagNotes ?? {}) },
      usageOpens: (parsed.usageOpens ?? 0) + 1,
    };
  } catch {
    return base;
  }
}

export function useVenistaStore() {
  const [state, setState] = useState<VenistaState>(loadState);
  const [toast, setToast] = useState<string | null>(null);

  const showToast = useCallback((message: string) => {
    setToast(message);
    window.setTimeout(() => {
      setToast((prev) => (prev === message ? null : prev));
    }, 2800);
  }, []);

  // Persist to localStorage
  useEffect(() => {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
    } catch {
      // Ignore quota errors (e.g. large story fonts)
    }
  }, [state]);

  // Apply theme, AMOLED, language direction, and custom app font
  useEffect(() => {
    const root = document.documentElement;
    const media = window.matchMedia('(prefers-color-scheme: dark)');

    const applyTheme = () => {
      const dark =
        state.themeMode === 'dark' ||
        (state.themeMode === 'system' && media.matches);
      root.classList.toggle('dark', dark);
      root.classList.toggle('amoled', dark && state.amoled);
    };

    applyTheme();
    media.addEventListener('change', applyTheme);
    return () => media.removeEventListener('change', applyTheme);
  }, [state.themeMode, state.amoled]);

  useEffect(() => {
    document.documentElement.lang = state.language;
    document.documentElement.dir = state.language === 'ar' ? 'rtl' : 'ltr';
  }, [state.language]);

  useEffect(() => {
    if (state.textFont?.family) {
      if (state.textFont.sourceUrl) {
        loadFontFaceFromUrl(state.textFont.family, state.textFont.sourceUrl);
      }
      document.documentElement.style.setProperty(
        '--v-app-font',
        `"${state.textFont.family}", "Plus Jakarta Sans", -apple-system, sans-serif`
      );
    } else {
      document.documentElement.style.removeProperty('--v-app-font');
    }
  }, [state.textFont]);

  // Track session time locally for Usage Statistics
  useEffect(() => {
    const timer = window.setInterval(() => {
      if (document.visibilityState !== 'visible') return;
      setState((prev) => {
        const nextWeek = [...prev.usageWeek];
        if (nextWeek.length > 0) {
          const last = nextWeek[nextWeek.length - 1];
          nextWeek[nextWeek.length - 1] = { ...last, seconds: last.seconds + 15 };
        }
        return {
          ...prev,
          usageToday: {
            ...prev.usageToday,
            other: (prev.usageToday.other ?? 0) + 15,
          },
          usageWeek: nextWeek,
        };
      });
    }, 15_000);
    return () => window.clearInterval(timer);
  }, []);

  const setFeature = useCallback((key: string, value: boolean) => {
    setState((prev) => ({
      ...prev,
      features: { ...prev.features, [key]: value },
    }));
  }, []);

  const updateState = useCallback(
    (updater: (prev: VenistaState) => VenistaState) => {
      setState(updater);
    },
    []
  );

  const setThemeMode = useCallback((mode: ThemeMode) => {
    setState((prev) => ({ ...prev, themeMode: mode }));
  }, []);

  const setLanguage = useCallback((language: AppLanguage) => {
    setState((prev) => ({ ...prev, language }));
  }, []);

  const setTextFont = useCallback((font: AppliedFontInfo | null) => {
    setState((prev) => ({
      ...prev,
      textFont: font,
      diagCounters: {
        ...prev.diagCounters,
        'font.mapped': (prev.diagCounters['font.mapped'] ?? 0) + (font ? 1 : 0),
      },
      diagNotes: {
        ...prev.diagNotes,
        'font.text_pick': font ? 'OK' : 'RESET',
      },
    }));
  }, []);

  const setEmojiFont = useCallback((font: AppliedFontInfo | null) => {
    setState((prev) => ({
      ...prev,
      emojiFont: font,
      diagNotes: {
        ...prev.diagNotes,
        'font.emoji_pick': font ? 'OK' : 'RESET',
      },
    }));
  }, []);

  const addStoryFonts = useCallback((items: StoryFontItem[]) => {
    setState((prev) => ({
      ...prev,
      storyFonts: [...prev.storyFonts, ...items],
    }));
  }, []);

  const removeStoryFont = useCallback((id: string) => {
    setState((prev) => ({
      ...prev,
      storyFonts: prev.storyFonts.filter((f) => f.id !== id),
    }));
  }, []);

  const clearStoryFonts = useCallback(() => {
    setState((prev) => ({ ...prev, storyFonts: [] }));
  }, []);

  const addArchiveDownload = useCallback((entry: ArchiveDownload) => {
    setState((prev) => ({
      ...prev,
      archiveDownloads: [entry, ...prev.archiveDownloads],
    }));
  }, []);

  const addCrashReport = useCallback((msg: string, trace?: string) => {
    const report: CrashReport = {
      id: `cr_${Date.now()}`,
      date: formatTimestamp(Date.now()),
      appData: {
        ifl_ver: 'web-1.0',
        ig_ver: '459.1.0.56.68',
        ig_ver_code: '459010056',
        ig_itype: 'Clone',
      },
      deviceData: {
        aver: 'Web',
        sdk: navigator.userAgent.slice(0, 64),
        model: navigator.platform || 'Browser',
        brand: 'Venista Web',
        product: 'venista-web',
      },
      crashData: {
        msg,
        trace: trace ?? new Error(msg).stack ?? 'No stack trace captured.',
        className: 'venista.web.App',
      },
    };
    setState((prev) => ({
      ...prev,
      crashReports: [report, ...prev.crashReports],
    }));
  }, []);

  const clearCrashReports = useCallback(() => {
    setState((prev) => ({ ...prev, crashReports: [] }));
  }, []);

  const addChat = useCallback((title: string, username: string) => {
    const entry: HiddenChatEntry = {
      id: `chat_${Date.now()}`,
      title: title.trim(),
      username: username.trim().replace(/^@/, ''),
      hidden: false,
    };
    setState((prev) => ({ ...prev, chats: [entry, ...prev.chats] }));
  }, []);

  const toggleChatHidden = useCallback((id: string) => {
    setState((prev) => ({
      ...prev,
      chats: prev.chats.map((c) =>
        c.id === id ? { ...c, hidden: !c.hidden } : c
      ),
    }));
  }, []);

  const unhideAllChats = useCallback(() => {
    setState((prev) => ({
      ...prev,
      chats: prev.chats.map((c) => ({ ...c, hidden: false })),
    }));
  }, []);

  const addDmHistoryEntries = useCallback((entries: DmHistoryEntry[]) => {
    setState((prev) => ({
      ...prev,
      dmHistory: [...entries, ...prev.dmHistory],
    }));
  }, []);

  const clearDmHistory = useCallback(() => {
    setState((prev) => ({ ...prev, dmHistory: [] }));
  }, []);

  const resetAllSettings = useCallback(() => {
    setState(createInitialState());
  }, []);

  return {
    state,
    toast,
    showToast,
    setFeature,
    updateState,
    setThemeMode,
    setLanguage,
    setTextFont,
    setEmojiFont,
    addStoryFonts,
    removeStoryFont,
    clearStoryFonts,
    addArchiveDownload,
    addCrashReport,
    clearCrashReports,
    addChat,
    toggleChatHidden,
    unhideAllChats,
    addDmHistoryEntries,
    clearDmHistory,
    resetAllSettings,
  };
}
