import React, { useState } from 'react';
import {
  AtSign,
  Download,
  Eye,
  Film,
  Heart,
  Info,
  MessageCircle,
  MoreVertical,
  PlusSquare,
  Send,
  Share2,
  User,
} from 'lucide-react';
import { tr } from '../../data/i18n';
import type { InstafionState } from '../../types';
import { ActionButton, Card, Modal, ScreenShell, ToggleSwitch } from '../ui';

type PreviewTab = 'story' | 'reel' | 'chat';

export function InstagramPreviewScreen({
  state,
  onSetFeature,
  onAddArchiveDownload,
  onBack,
  onToast,
}: {
  state: InstafionState;
  onSetFeature: (key: string, value: boolean) => void;
  onAddArchiveDownload: (entry: InstafionState['archiveDownloads'][number]) => void;
  onBack: () => void;
  onToast: (msg: string) => void;
}) {
  const lang = state.language;
  const [tab, setTab] = useState<PreviewTab>('story');
  const [storyMenuOpen, setStoryMenuOpen] = useState(false);
  const [mentionsModalOpen, setMentionsModalOpen] = useState(false);
  const [shareSheetOpen, setShareSheetOpen] = useState(false);
  const [chatOpened, setChatOpened] = useState(true);

  const storyMentionsEnabled = Boolean(state.features.story_mentions);
  const storyDownloadEnabled = Boolean(state.features.story_download);
  const reelDownloadEnabled = Boolean(state.features.reel_download);
  const shareDownloadEnabled = Boolean(state.features.share_download_btn);
  const dmDownloadEnabled = Boolean(state.features.dm_download_media);
  const keepViewOnce = Boolean(state.features.keep_view_once);
  const hideChatButtons = Boolean(state.features.hide_chat_action_buttons);

  const recordSampleDownload = (label: string, ext: string) => {
    onAddArchiveDownload({
      id: `dl_${Date.now()}`,
      title: label,
      result: tr(lang, 'Logged in preview', 'تم تسجيله من المعاينة'),
      saved: `Downloads/Instafion/${Date.now()}.${ext}`,
      size: 0,
      url: 'local://preview',
      at: Date.now(),
      details: `Instafion interactive preview action (${label})`,
    });
    onToast(tr(lang, `Saved "${label}" to archive log`, `تم تسجيل "${label}" في الأرشيف`));
  };

  return (
    <ScreenShell
      lang={lang}
      title={tr(lang, 'Integrated Instagram Preview', 'معاينة انستجرام المدمجة')}
      subtitle={tr(
        lang,
        'Test how your Instafion toggles behave across Story (⋮), Reels Share sheet, and Direct Chats.',
        'جرّب تأثير إعدادات انستافيون مباشرة على الستوري (قائمة ⋮) وقائمة المشاركة في الريلز والمحادثات.'
      )}
      onBack={onBack}
    >
      {/* Honest platform note */}
      <Card>
        <div className="flex items-start gap-3 p-3.5 text-[12.5px] leading-relaxed text-[var(--v-sub)]">
          <Info className="mt-0.5 h-4 w-4 shrink-0 text-[#8B5CF6]" />
          <span>
            {tr(
              lang,
              'A browser web app cannot patch or inject directly into the official Instagram mobile app. This interactive preview reflects your live settings inside Instafion.',
              'لا يمكن لتطبيق ويب في المتصفح التعديل المباشر داخل تطبيق انستجرام الرسمي على الهاتف؛ تعرض هذه الشاشة معاينة تفاعلية فورية لجميع إعدادات انستافيون.'
            )}
          </span>
        </div>
      </Card>

      {/* Segmented Tabs */}
      <div className="grid grid-cols-3 gap-2 rounded-2xl border border-[var(--v-border)] bg-[var(--v-card)] p-1.5">
        {(
          [
            { id: 'story', icon: Eye, label: tr(lang, 'Story (⋮)', 'الستوري (⋮)') },
            { id: 'reel', icon: Film, label: tr(lang, 'Share Sheet', 'المشاركة والريلز') },
            { id: 'chat', icon: MessageCircle, label: tr(lang, 'Direct Chat', 'المحادثة') },
          ] as const
        ).map((item) => {
          const active = tab === item.id;
          const Icon = item.icon;
          return (
            <button
              key={item.id}
              type="button"
              onClick={() => {
                setTab(item.id);
                setStoryMenuOpen(false);
                setShareSheetOpen(false);
              }}
              className={`flex h-10 items-center justify-center gap-1.5 rounded-xl px-2 text-[13px] font-bold transition-colors ${
                active
                  ? 'bg-[#7C3AED] text-white shadow-sm'
                  : 'text-[var(--v-sub)] hover:bg-[var(--v-card-hover)] hover:text-[var(--v-text)]'
              }`}
            >
              <Icon className="h-4 w-4 shrink-0" />
              <span className="truncate">{item.label}</span>
            </button>
          );
        })}
      </div>

      {/* Main Split: Live Phone Frame + Quick Toggles */}
      <div className="grid gap-4 md:grid-cols-[minmax(0,340px)_1fr]">
        {/* Interactive Phone Preview */}
        <div className="mx-auto w-full max-w-[340px] overflow-hidden rounded-[28px] border border-[var(--v-border-strong)] bg-[#090B0F] text-white shadow-2xl">
          {tab === 'story' && (
            <div className="relative flex h-[470px] flex-col justify-between bg-gradient-to-br from-[#2E1065] via-[#4C1D95] to-[#0F172A] p-4">
              {/* Top progress bar + header */}
              <div>
                <div className="mb-3 grid grid-cols-3 gap-1">
                  <div className="h-0.5 rounded-full bg-white" />
                  <div className="h-0.5 rounded-full bg-white/40" />
                  <div className="h-0.5 rounded-full bg-white/40" />
                </div>
                <div className="flex items-center justify-between gap-2">
                  <div className="flex items-center gap-2.5">
                    <div className="h-9 w-9 rounded-full bg-gradient-to-tr from-[#F59E0B] via-[#EC4899] to-[#8B5CF6] p-[2px]">
                      <div className="flex h-full w-full items-center justify-center rounded-full bg-[#11131A] text-xs font-bold">
                        IN
                      </div>
                    </div>
                    <div>
                      <div className="flex items-center gap-1.5 text-[13px] font-bold">
                        <span>instafion_demo</span>
                        {storyMentionsEnabled && (
                          <button
                            type="button"
                            onClick={() => setMentionsModalOpen(true)}
                            className="inline-flex items-center gap-0.5 rounded-md bg-white/20 px-1.5 py-0.5 text-[10px] font-bold text-white"
                          >
                            <AtSign className="h-3 w-3" />2
                          </button>
                        )}
                      </div>
                      <div className="text-[11px] text-white/70">2h</div>
                    </div>
                  </div>

                  {/* 3-dots menu button */}
                  <button
                    type="button"
                    onClick={() => setStoryMenuOpen((v) => !v)}
                    aria-label="Story menu"
                    className="flex h-9 w-9 items-center justify-center rounded-full bg-black/30 text-white hover:bg-black/50"
                  >
                    <MoreVertical className="h-5 w-5" />
                  </button>
                </div>

                {/* 3-dots dropdown */}
                {storyMenuOpen && (
                  <div className="absolute end-4 top-16 z-20 w-56 overflow-hidden rounded-2xl border border-white/15 bg-[#151822]/95 p-1.5 shadow-2xl backdrop-blur-md">
                    {storyMentionsEnabled && (
                      <button
                        type="button"
                        onClick={() => {
                          setStoryMenuOpen(false);
                          setMentionsModalOpen(true);
                        }}
                        className="flex w-full items-center gap-2.5 rounded-xl px-3 py-2.5 text-start text-[13px] font-semibold text-white hover:bg-white/10"
                      >
                        <AtSign className="h-4 w-4 text-[#F59E0B]" />
                        <span>{tr(lang, 'Hidden mentions', 'التاك المخفي')}</span>
                      </button>
                    )}
                    {storyDownloadEnabled && (
                      <button
                        type="button"
                        onClick={() => {
                          setStoryMenuOpen(false);
                          recordSampleDownload('Story photo', 'jpg');
                        }}
                        className="flex w-full items-center gap-2.5 rounded-xl px-3 py-2.5 text-start text-[13px] font-semibold text-white hover:bg-white/10"
                      >
                        <Download className="h-4 w-4 text-[#0EA5E9]" />
                        <span>{tr(lang, 'Download story', 'تحميل الستوري')}</span>
                      </button>
                    )}
                    <div className="my-1 border-t border-white/10" />
                    <button
                      type="button"
                      onClick={() => setStoryMenuOpen(false)}
                      className="flex w-full items-center gap-2.5 rounded-xl px-3 py-2 text-start text-[13px] text-white/75 hover:bg-white/10"
                    >
                      <span>{tr(lang, 'Copy link', 'نسخ الرابط')}</span>
                    </button>
                  </div>
                )}
              </div>

              <div className="my-auto text-center">
                <div className="mx-auto mb-2 inline-flex h-12 w-12 items-center justify-center rounded-2xl bg-white/10">
                  <MoreVertical className="h-6 w-6 text-white/90" />
                </div>
                <p className="text-[14px] font-bold">
                  {tr(lang, 'Tap the 3-dots menu above', 'اضغط على زر 3 نقاط (⋮) بالأعلى')}
                </p>
                <p className="mt-1 text-[12px] text-white/75">
                  {storyMentionsEnabled
                    ? tr(
                        lang,
                        'Hidden Mentions is enabled inside ⋮',
                        'خيار التاك المخفي مفعّل داخل القائمة'
                      )
                    : tr(
                        lang,
                        'Hidden Mentions is currently off',
                        'خيار التاك المخفي متوقف حالياً'
                      )}
                </p>
              </div>

              {/* Bottom bar */}
              <div className="flex items-center gap-2">
                {!state.features.hide_story_reply && (
                  <div className="flex-1 rounded-full border border-white/30 bg-black/25 px-4 py-2 text-[12px] text-white/80">
                    {tr(lang, 'Send message…', 'إرسال رسالة…')}
                  </div>
                )}
                {storyDownloadEnabled && shareDownloadEnabled && (
                  <button
                    type="button"
                    onClick={() => recordSampleDownload('Story video', 'mp4')}
                    className="flex h-9 w-9 shrink-0 items-center justify-center rounded-full bg-white/15 text-white hover:bg-white/25"
                    aria-label="Download story"
                  >
                    <Download className="h-4 w-4" />
                  </button>
                )}
                <button
                  type="button"
                  onClick={() => setShareSheetOpen(true)}
                  className="flex h-9 w-9 shrink-0 items-center justify-center rounded-full bg-white/15 text-white hover:bg-white/25"
                  aria-label="Share"
                >
                  <Share2 className="h-4 w-4" />
                </button>
              </div>
            </div>
          )}

          {tab === 'reel' && (
            <div className="relative flex h-[470px] flex-col justify-between bg-gradient-to-b from-[#111827] via-[#1E1B4B] to-[#090B0F] p-4">
              <div className="flex items-center justify-between text-[13px] font-bold">
                <span>{tr(lang, 'Reels', 'ريلز')}</span>
                <span className="rounded-lg bg-white/10 px-2 py-0.5 text-[11px] font-medium text-white/80">
                  {state.features.max_video_quality ? 'HD' : 'Auto'}
                </span>
              </div>

              <div className="flex items-end justify-between gap-3">
                <div className="space-y-1.5 pb-1">
                  <div className="text-[13.5px] font-bold">@_eufx</div>
                  <p className="text-[12px] text-white/80">
                    {tr(
                      lang,
                      'Tap the Share button to see Download next to Add to Story.',
                      'اضغط زر المشاركة لترى زر التحميل بجانب إضافة إلى القصة.'
                    )}
                  </p>
                </div>

                {/* Right action rail */}
                <div className="flex flex-col items-center gap-4 pb-1">
                  {!state.features.hide_reel_like && (
                    <div className="flex flex-col items-center gap-1 text-[11px]">
                      <Heart className="h-6 w-6" />
                      <span>12.4K</span>
                    </div>
                  )}
                  <div className="flex flex-col items-center gap-1 text-[11px]">
                    <MessageCircle className="h-6 w-6" />
                    <span>480</span>
                  </div>
                  <button
                    type="button"
                    onClick={() => setShareSheetOpen(true)}
                    className="flex flex-col items-center gap-1 rounded-xl bg-white/15 p-2 text-[11px] font-bold hover:bg-white/25"
                  >
                    <Send className="h-5 w-5" />
                    <span>{tr(lang, 'Share', 'مشاركة')}</span>
                  </button>
                </div>
              </div>

              {/* In-frame Share Sheet */}
              {shareSheetOpen && (
                <div className="absolute inset-x-0 bottom-0 z-20 rounded-t-[24px] border-t border-white/15 bg-[#151822] p-4 shadow-2xl">
                  <div className="mx-auto mb-3 h-1 w-10 rounded-full bg-white/25" />
                  <div className="mb-3 flex items-center justify-between">
                    <span className="text-[13.5px] font-bold">
                      {tr(lang, 'Share', 'مشاركة')}
                    </span>
                    <button
                      type="button"
                      onClick={() => setShareSheetOpen(false)}
                      className="text-xs font-semibold text-white/70 hover:text-white"
                    >
                      {tr(lang, 'Close', 'إغلاق')}
                    </button>
                  </div>

                  {/* Add to Story + Download side by side! */}
                  <div className="flex items-start gap-3">
                    <button
                      type="button"
                      onClick={() => {
                        setShareSheetOpen(false);
                        onToast(tr(lang, 'Added to Story (preview)', 'تمت الإضافة للقصة (معاينة)'));
                      }}
                      className="flex w-[88px] flex-col items-center gap-1.5 rounded-2xl p-2 hover:bg-white/5"
                    >
                      <div className="flex h-12 w-12 items-center justify-center rounded-full bg-white/10">
                        <PlusSquare className="h-5 w-5 text-white" />
                      </div>
                      <span className="text-center text-[11.5px] font-semibold leading-tight text-white">
                        {tr(lang, 'Add to story', 'إضافة إلى القصة')}
                      </span>
                    </button>

                    {shareDownloadEnabled && reelDownloadEnabled && (
                      <button
                        type="button"
                        onClick={() => {
                          setShareSheetOpen(false);
                          recordSampleDownload('Reel video', 'mp4');
                        }}
                        className="flex w-[88px] flex-col items-center gap-1.5 rounded-2xl p-2 hover:bg-white/5"
                      >
                        <div className="flex h-12 w-12 items-center justify-center rounded-full bg-[#7C3AED] shadow-md">
                          <Download className="h-5 w-5 text-white" />
                        </div>
                        <span className="text-center text-[11.5px] font-semibold leading-tight text-white">
                          {tr(lang, 'Download', 'تحميل')}
                        </span>
                      </button>
                    )}

                    <button
                      type="button"
                      onClick={() => {
                        setShareSheetOpen(false);
                        onToast(tr(lang, 'Link copied (preview)', 'تم نسخ الرابط (معاينة)'));
                      }}
                      className="flex w-[88px] flex-col items-center gap-1.5 rounded-2xl p-2 hover:bg-white/5"
                    >
                      <div className="flex h-12 w-12 items-center justify-center rounded-full bg-white/10">
                        <Share2 className="h-5 w-5 text-white" />
                      </div>
                      <span className="text-center text-[11.5px] font-semibold leading-tight text-white">
                        {tr(lang, 'Copy link', 'نسخ الرابط')}
                      </span>
                    </button>
                  </div>
                </div>
              )}
            </div>
          )}

          {tab === 'chat' && (
            <div className="flex h-[470px] flex-col bg-[#0D1017]">
              {/* Chat Header */}
              <div className="flex items-center justify-between border-b border-white/10 px-3.5 py-3">
                <button
                  type="button"
                  onClick={() => setChatOpened((v) => !v)}
                  className="flex items-center gap-2.5 text-start"
                >
                  <div className="flex h-9 w-9 items-center justify-center rounded-full bg-[#1E293B]">
                    <User className="h-4 w-4 text-white/80" />
                  </div>
                  <div>
                    <div className="text-[13.5px] font-bold">Ali · Demo</div>
                    <div className="text-[11px] text-white/60">
                      {chatOpened
                        ? tr(lang, 'Conversation open', 'المحادثة مفتوحة')
                        : tr(lang, 'Tap to open chat', 'اضغط لفتح المحادثة')}
                    </div>
                  </div>
                </button>

                {/* Download & Account info buttons hidden when hide_chat_action_buttons is ON! */}
                {!hideChatButtons && (
                  <div className="flex items-center gap-1.5">
                    <button
                      type="button"
                      onClick={() => recordSampleDownload('Chat media', 'jpg')}
                      className="flex h-8 w-8 items-center justify-center rounded-full bg-white/10 text-white"
                      aria-label="Download"
                    >
                      <Download className="h-4 w-4" />
                    </button>
                    <button
                      type="button"
                      onClick={() => onToast(tr(lang, 'Account info shown', 'تم عرض معلومات الحساب'))}
                      className="flex h-8 w-8 items-center justify-center rounded-full bg-white/10 text-white"
                      aria-label="Account info"
                    >
                      <Info className="h-4 w-4" />
                    </button>
                  </div>
                )}
              </div>

              {/* Messages */}
              <div className="flex-1 space-y-3 overflow-y-auto p-3.5">
                <div className="max-w-[82%] rounded-2xl bg-white/10 px-3.5 py-2 text-[12.5px]">
                  {hideChatButtons
                    ? tr(
                        lang,
                        'Header download and account info buttons are hidden cleanly.',
                        'تم إخفاء أزرار التحميل ومعلومات الحساب من أعلى المحادثة بنجاح.'
                      )
                    : tr(
                        lang,
                        'Header download and account info buttons are visible.',
                        'أزرار التحميل ومعلومات الحساب ظاهرة الآن بالأعلى.'
                      )}
                </div>

                {/* View-once photo bubble */}
                <div className="max-w-[85%] rounded-2xl border border-white/10 bg-[#1A1F2E] p-3">
                  <div className="flex items-center justify-between gap-2">
                    <div className="flex items-center gap-2 text-[12.5px] font-bold">
                      <span className="flex h-6 w-6 items-center justify-center rounded-full bg-[#7C3AED] text-[11px]">
                        1
                      </span>
                      <span>{tr(lang, 'View-once photo', 'صورة فورية (لمرة واحدة)')}</span>
                    </div>
                    {dmDownloadEnabled && keepViewOnce && (
                      <button
                        type="button"
                        onClick={() => recordSampleDownload('View-once photo', 'jpg')}
                        className="inline-flex h-8 items-center gap-1 rounded-lg bg-[#0EA5E9] px-2.5 text-[11.5px] font-bold text-white"
                      >
                        <Download className="h-3.5 w-3.5" />
                        <span>{tr(lang, 'Save', 'حفظ')}</span>
                      </button>
                    )}
                  </div>
                </div>

                {/* Regular photo bubble */}
                <div className="max-w-[85%] rounded-2xl border border-white/10 bg-[#1A1F2E] p-3">
                  <div className="flex items-center justify-between gap-2">
                    <span className="text-[12.5px] font-semibold">
                      {tr(lang, 'Shared photo', 'صورة في المحادثة')}
                    </span>
                    {dmDownloadEnabled && (
                      <button
                        type="button"
                        onClick={() => recordSampleDownload('Chat photo', 'jpg')}
                        className="inline-flex h-8 items-center gap-1 rounded-lg bg-white/15 px-2.5 text-[11.5px] font-bold text-white hover:bg-white/25"
                      >
                        <Download className="h-3.5 w-3.5" />
                        <span>{tr(lang, 'Save', 'حفظ')}</span>
                      </button>
                    )}
                  </div>
                </div>
              </div>
            </div>
          )}
        </div>

        {/* Live Toggle Controls */}
        <Card title={tr(lang, 'LIVE CONTROLS', 'تحكم فوري بالمعاينة')}>
          <div className="divide-y divide-[var(--v-border)]">
            <div className="flex items-center justify-between gap-3 px-4 py-3.5">
              <div>
                <div className="text-[14px] font-semibold text-[var(--v-text)]">
                  {tr(lang, 'Hidden mentions in Story (⋮)', 'التاك المخفي في الستوري (⋮)')}
                </div>
                <div className="text-[12px] text-[var(--v-sub)]">
                  {tr(lang, 'Adds option inside Story 3-dots menu', 'يظهر عند فتح الستوري والضغط على 3 نقاط')}
                </div>
              </div>
              <ToggleSwitch
                checked={storyMentionsEnabled}
                onChange={(v) => onSetFeature('story_mentions', v)}
                label="Hidden mentions"
              />
            </div>

            <div className="flex items-center justify-between gap-3 px-4 py-3.5">
              <div>
                <div className="text-[14px] font-semibold text-[var(--v-text)]">
                  {tr(lang, 'Download stories', 'تحميل الستوري')}
                </div>
                <div className="text-[12px] text-[var(--v-sub)]">
                  {tr(lang, 'Enable saving stories from menu', 'إظهار زر حفظ الستوري')}
                </div>
              </div>
              <ToggleSwitch
                checked={storyDownloadEnabled}
                onChange={(v) => onSetFeature('story_download', v)}
                label="Download stories"
              />
            </div>

            <div className="flex items-center justify-between gap-3 px-4 py-3.5">
              <div>
                <div className="text-[14px] font-semibold text-[var(--v-text)]">
                  {tr(lang, 'Download reels', 'تحميل الريلز')}
                </div>
                <div className="text-[12px] text-[var(--v-sub)]">
                  {tr(lang, 'Enable saving Reels videos', 'تفعيل تنزيل الريلز')}
                </div>
              </div>
              <ToggleSwitch
                checked={reelDownloadEnabled}
                onChange={(v) => onSetFeature('reel_download', v)}
                label="Download reels"
              />
            </div>

            <div className="flex items-center justify-between gap-3 px-4 py-3.5">
              <div>
                <div className="text-[14px] font-semibold text-[var(--v-text)]">
                  {tr(lang, 'Download in Share sheet', 'زر التحميل في قائمة المشاركة')}
                </div>
                <div className="text-[12px] text-[var(--v-sub)]">
                  {tr(lang, 'Shown right next to Add to Story', 'يظهر بجانب زر إضافة إلى القصة')}
                </div>
              </div>
              <ToggleSwitch
                checked={shareDownloadEnabled}
                onChange={(v) => onSetFeature('share_download_btn', v)}
                label="Download in Share sheet"
              />
            </div>

            <div className="flex items-center justify-between gap-3 px-4 py-3.5">
              <div>
                <div className="text-[14px] font-semibold text-[var(--v-text)]">
                  {tr(lang, 'Download chat & view-once photos', 'تحميل صور المحادثة والفورية')}
                </div>
                <div className="text-[12px] text-[var(--v-sub)]">
                  {tr(lang, 'Includes view-once photos when kept', 'يشمل الصور الفورية التي تُشاهد لمرة واحدة')}
                </div>
              </div>
              <ToggleSwitch
                checked={dmDownloadEnabled}
                onChange={(v) => onSetFeature('dm_download_media', v)}
                label="Download chat media"
              />
            </div>

            <div className="flex items-center justify-between gap-3 px-4 py-3.5">
              <div>
                <div className="text-[14px] font-semibold text-[var(--v-text)]">
                  {tr(lang, 'Hide download & profile buttons in chat', 'إخفاء أزرار التحميل ومعلومات الحساب بالمحادثة')}
                </div>
                <div className="text-[12px] text-[var(--v-sub)]">
                  {tr(lang, 'Cleaner header when tapping any chat', 'عدم ظهور الأزرار عند فتح محادثة أي شخص')}
                </div>
              </div>
              <ToggleSwitch
                checked={hideChatButtons}
                onChange={(v) => onSetFeature('hide_chat_action_buttons', v)}
                label="Hide chat action buttons"
              />
            </div>
          </div>
        </Card>
      </div>

      {/* Mentions Modal */}
      <Modal
        open={mentionsModalOpen}
        title={tr(lang, 'Hidden Mentions (Preview)', 'التاك المخفي في الستوري (معاينة)')}
        onClose={() => setMentionsModalOpen(false)}
      >
        <p className="mb-3 text-[13px] text-[var(--v-sub)]">
          {tr(
            lang,
            'When enabled in the native companion, hidden and visible story tags appear here from the 3-dots menu:',
            'تظهر الحسابات التي تم عمل منشن/تاك مخفي لها في الستوري داخل هذه القائمة عند الضغط على 3 نقاط:'
          )}
        </p>
        <div className="divide-y divide-[var(--v-border)] rounded-xl border border-[var(--v-border)]">
          <div className="flex items-center justify-between px-3.5 py-2.5 text-sm">
            <span className="font-semibold text-[var(--v-text)]">@_eufx</span>
            <span className="text-xs text-[var(--v-sub)]">
              {tr(lang, 'Sample mention', 'مثال معاينة')}
            </span>
          </div>
          <div className="flex items-center justify-between px-3.5 py-2.5 text-sm">
            <span className="font-semibold text-[var(--v-text)]">@instafion_demo</span>
            <span className="text-xs text-[var(--v-sub)]">
              {tr(lang, 'Sample hidden tag', 'تاك مخفي تجريبي')}
            </span>
          </div>
        </div>
        <div className="mt-4 flex justify-end">
          <ActionButton variant="violet" onClick={() => setMentionsModalOpen(false)}>
            {tr(lang, 'Close', 'إغلاق')}
          </ActionButton>
        </div>
      </Modal>
    </ScreenShell>
  );
}
