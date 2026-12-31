export type ThemeMode = 'dark' | 'light' | 'system';
export type AppLanguage = 'en' | 'ar';

export type AppIconId =
  | 'aurora'
  | 'obsidian'
  | 'sunset'
  | 'emerald'
  | 'crimson'
  | 'cyber'
  | 'gold'
  | 'ice'
  | 'plum'
  | 'minimal';

export type ScreenId =
  | 'menu'
  | 'about'
  | 'app_icons'
  | 'ig_preview'
  | 'look'
  | 'story_fonts'
  | 'hidden_chats'
  | 'dm_history'
  | 'archive'
  | 'media_saver'
  | 'voice_picker'
  | 'usage'
  | 'metaconfig'
  | 'diag'
  | 'crash_reports'
  | 'devmode'
  | 'ota'
  | 'misc'
  | 'language'
  | 'library';

export type SectionId =
  | 'privacy'
  | 'messages'
  | 'media'
  | 'reels'
  | 'hiding'
  | 'appearance'
  | 'tools'
  | 'general';

export interface AppliedFontInfo {
  name: string;
  family: string;
  size: number;
  kind: 'ttf' | 'otf' | 'ttc' | 'unknown';
  sourceUrl?: string;
  appliedAt: number;
}

export interface StoryFontItem {
  id: string;
  name: string;
  size: number;
  family: string;
  dataUrl?: string;
  addedAt: number;
}

export interface HiddenChatEntry {
  id: string;
  title: string;
  username: string;
  hidden: boolean;
}

export interface DmHistoryEntry {
  id: string;
  thread: string;
  sender: string;
  status: 'deleted' | 'edited';
  type: 'text' | 'photo' | 'video' | 'voice';
  text: string;
  oldText?: string;
  sentAt: number;
  noticedAt: number;
}

export interface ArchiveDownload {
  id: string;
  title: string;
  result: string;
  saved: string;
  size: number;
  url: string;
  at: number;
  details: string;
}

export interface ArchivePerson {
  id: string;
  username: string;
  first: number;
  last: number;
  json: string;
}

export interface ArchiveVisit {
  id: string;
  kind: 'visit' | 'search';
  username?: string;
  query?: string;
  source?: string;
  at: number;
  left: number;
  json?: string;
}

export interface MediaCatalogEntry {
  id: string;
  kind: 'video' | 'image' | 'audio';
  ext: string;
  url: string;
  time: number;
  chunked: boolean;
  label: string;
}

export interface CrashReport {
  id: string;
  date: string;
  appData: {
    ifl_ver: string;
    ig_ver: string;
    ig_ver_code: string;
    ig_itype: string;
  };
  deviceData: {
    aver: string;
    sdk: string;
    model: string;
    brand: string;
    product: string;
  };
  crashData: {
    msg: string;
    trace: string;
    className: string;
  };
}

export interface RemoteVersionInfo {
  force: boolean;
  min_code: number;
  title: string;
  message: string;
  link: string;
}

export interface RemoteConfigData {
  v: number;
  panic: boolean;
  message: {
    show: boolean;
    title: string;
    body: string;
    link: string;
    id: string;
  };
  features: Record<string, boolean>;
  values: Record<string, number>;
  signatures: Record<string, Record<string, string>>;
  endpoints: Record<string, string>;
  min_ig_version: string;
}

export interface InstafionState {
  features: Record<string, boolean>;
  ghostMode: boolean;
  callRecording: boolean;
  hiddenTabs: string[];
  themeMode: ThemeMode;
  amoled: boolean;
  removeAds: boolean;
  showAdminTile: boolean;
  language: AppLanguage;
  translateTo: string;
  appIcon: AppIconId;
  traceEnabled: boolean;
  hiddenChatsPin: string | null;
  hiddenChatsBiometric: boolean;
  hiddenChatsBioCredentialId: string | null;
  hiddenChatsMute: boolean;
  chats: HiddenChatEntry[];
  dmHistory: DmHistoryEntry[];
  archiveDownloads: ArchiveDownload[];
  archivePeople: ArchivePerson[];
  archiveVisits: ArchiveVisit[];
  mediaItems: MediaCatalogEntry[];
  crashReports: CrashReport[];
  textFont: AppliedFontInfo | null;
  emojiFont: AppliedFontInfo | null;
  storyFonts: StoryFontItem[];
  metaConfigRaw: string | null;
  metaConfigUpdatedAt: number | null;
  metaConfigBackupRaw: string | null;
  metaConfigBackupAt: number | null;
  otaEnabled: boolean;
  otaBackground: boolean;
  otaFrequency: number;
  otaLastCheck: number | null;
  usageToday: Record<string, number>;
  usageOpens: number;
  usageWeek: { label: string; seconds: number }[];
  diagCounters: Record<string, number>;
  diagNotes: Record<string, string>;
}
