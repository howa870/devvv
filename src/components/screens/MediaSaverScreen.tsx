import React, { useMemo, useRef, useState } from 'react';
import { Download, Play, RefreshCw, Square, Upload } from 'lucide-react';
import type { InstafionState, MediaCatalogEntry } from '../../types';
import { tr } from '../../data/i18n';
import { ActionButton, Card, ScreenShell } from '../ui';
import { formatBytes } from '../../utils/fontUtils';

function ageLabel(ms: number): string {
  const s = Math.max(0, Math.floor((Date.now() - ms) / 1000));
  if (s < 60) return `${s} s`;
  if (s < 3600) return `${Math.floor(s / 60)} min`;
  return `${Math.floor(s / 3600)} h`;
}

export function MediaSaverScreen({
  state,
  onBack,
  onAddArchiveDownload,
  onToast,
}: {
  state: InstafionState;
  onBack: () => void;
  onAddArchiveDownload: (entry: InstafionState['archiveDownloads'][number]) => void;
  onToast: (msg: string) => void;
}) {
  const lang = state.language;
  const [filter, setFilter] = useState<'all' | 'video' | 'image' | 'audio'>('all');

  const items = useMemo(() => {
    if (filter === 'all') return state.mediaItems;
    return state.mediaItems.filter((i) => i.kind === filter);
  }, [state.mediaItems, filter]);

  const handleSave = (entry: MediaCatalogEntry) => {
    onAddArchiveDownload({
      id: `dl_${Date.now()}`,
      title: entry.label || `${entry.kind.toUpperCase()} · ${entry.ext.toUpperCase()}`,
      result: 'Saved',
      saved: `Downloads/Instafion/${entry.id}.${entry.ext}`,
      size: 0,
      url: entry.url,
      at: Date.now(),
      details: `kind=${entry.kind} chunked=${entry.chunked}`,
    });
    onToast(tr(lang, 'Downloading…', 'جارٍ التحميل…'));
  };

  return (
    <ScreenShell
      lang={lang}
      title={tr(lang, 'Media saver', 'حافظ الوسائط')}
      subtitle={tr(
        lang,
        'Browse in Instagram first (reels, photos, chats, profiles), then come back and tap an item to download it.',
        'تصفح الوسائط أولاً ثم عد واضغط على العنصر لحفظه.'
      )}
      onBack={onBack}
      headerRight={
        <ActionButton
          variant="secondary"
          onClick={() => onToast(tr(lang, 'List refreshed', 'تم التحديث'))}
        >
          <RefreshCw className="h-4 w-4" />
          <span>{tr(lang, 'Refresh', 'تحديث')}</span>
        </ActionButton>
      }
    >
      <div className="flex flex-wrap gap-2">
        {(
          [
            { id: 'all', label: tr(lang, 'All', 'الكل') },
            { id: 'video', label: tr(lang, 'Video', 'فيديو') },
            { id: 'image', label: tr(lang, 'Photo', 'صورة') },
            { id: 'audio', label: tr(lang, 'Audio', 'صوت') },
          ] as const
        ).map((tab) => (
          <button
            key={tab.id}
            type="button"
            onClick={() => setFilter(tab.id)}
            className={`min-h-[38px] rounded-[18px] px-4 py-1.5 text-[13.5px] font-semibold transition-colors ${
              filter === tab.id
                ? 'bg-[#0095F6] text-white'
                : 'border border-[var(--v-border)] bg-[var(--v-card)] text-[var(--v-text)] hover:bg-[var(--v-card-hover)]'
            }`}
          >
            {tab.label}
          </button>
        ))}
      </div>

      <p className="font-mono text-xs tabular-nums text-[var(--v-sub)]">
        {items.length === 0
          ? tr(
              lang,
              'Nothing captured yet. Open some media in Instagram, then refresh.',
              'لم يتم التقاط أي وسائط بعد.'
            )
          : tr(lang, `${items.length} items, newest first`, `${items.length} عنصر`)}
      </p>

      {items.length > 0 && (
        <div className="space-y-2.5">
          {items.map((e) => (
            <Card key={e.id} className="flex items-center justify-between gap-3 p-3.5">
              <div>
                <div className="text-[15px] font-bold text-[var(--v-text)]">
                  {e.kind.toUpperCase()} · {e.ext.toUpperCase()}
                </div>
                <div className="font-mono text-xs tabular-nums text-[var(--v-sub)]">
                  {ageLabel(e.time)}
                  {e.chunked ? ' · stream' : ''}
                </div>
              </div>
              <ActionButton variant="primary" onClick={() => handleSave(e)}>
                <Download className="h-4 w-4" />
                <span>{tr(lang, 'Save', 'حفظ')}</span>
              </ActionButton>
            </Card>
          ))}
        </div>
      )}
    </ScreenShell>
  );
}

export function VoicePickerScreen({
  state,
  onBack,
  onToast,
}: {
  state: InstafionState;
  onBack: () => void;
  onToast: (msg: string) => void;
}) {
  const lang = state.language;
  const inputRef = useRef<HTMLInputElement>(null);
  const audioRef = useRef<HTMLAudioElement>(null);
  const [fileInfo, setFileInfo] = useState<{
    name: string;
    size: number;
    duration: number;
    url: string;
  } | null>(null);
  const [playing, setPlaying] = useState(false);

  const handleFile = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    e.target.value = '';
    if (!file) return;
    if (fileInfo?.url) URL.revokeObjectURL(fileInfo.url);
    const url = URL.createObjectURL(file);
    const probe = new Audio(url);
    probe.addEventListener('loadedmetadata', () => {
      if (probe.duration < 1) {
        onToast(
          tr(
            lang,
            'Audio is too short (minimum 1 second).',
            'الملف الصوتي قصير جداً (الحد الأدنى ثانية واحدة).'
          )
        );
      }
      setFileInfo({
        name: file.name,
        size: file.size,
        duration: probe.duration,
        url,
      });
    });
    probe.addEventListener('error', () => {
      onToast(
        tr(lang, 'Could not read this audio file.', 'تعذر قراءة هذا الملف الصوتي.')
      );
      URL.revokeObjectURL(url);
    });
  };

  const togglePlay = () => {
    const el = audioRef.current;
    if (!el) return;
    if (playing) {
      el.pause();
      el.currentTime = 0;
      setPlaying(false);
    } else {
      el.play().then(() => setPlaying(true)).catch(() => setPlaying(false));
    }
  };

  return (
    <ScreenShell
      lang={lang}
      title={tr(lang, 'Send audio file as voice message', 'إرسال ملف صوتي كرسالة صوتية')}
      subtitle={tr(
        lang,
        'Choose an audio file to preview its waveform duration before converting to voice message format.',
        'اختر ملفاً صوتياً لمعاينته والتحقق من مدته قبل التحويل.'
      )}
      onBack={onBack}
    >
      <input
        ref={inputRef}
        type="file"
        accept="audio/*"
        className="hidden"
        onChange={handleFile}
      />

      <Card className="p-5">
        {fileInfo ? (
          <div className="space-y-4">
            <audio
              ref={audioRef}
              src={fileInfo.url}
              onEnded={() => setPlaying(false)}
              className="hidden"
            />
            <div>
              <div className="text-[16px] font-bold text-[var(--v-text)] break-all">
                {fileInfo.name}
              </div>
              <div className="mt-1 font-mono text-xs tabular-nums text-[var(--v-sub)]">
                {formatBytes(fileInfo.size)} · {fileInfo.duration.toFixed(1)}s
              </div>
            </div>
            <div className="flex flex-wrap gap-2">
              <ActionButton variant="secondary" onClick={togglePlay}>
                {playing ? <Square className="h-4 w-4" /> : <Play className="h-4 w-4" />}
                <span>{playing ? tr(lang, 'Stop', 'إيقاف') : tr(lang, 'Play', 'تشغيل')}</span>
              </ActionButton>
              <ActionButton
                variant="primary"
                disabled={fileInfo.duration < 1}
                onClick={() =>
                  onToast(
                    tr(
                      lang,
                      'Open a chat in Instagram to send the converted voice note.',
                      'افتح محادثة في انستجرام لإرسال الرسالة الصوتية.'
                    )
                  )
                }
              >
                {tr(lang, 'Send', 'إرسال')}
              </ActionButton>
              <ActionButton variant="secondary" onClick={() => inputRef.current?.click()}>
                {tr(lang, 'Another file', 'ملف آخر')}
              </ActionButton>
            </div>
          </div>
        ) : (
          <div className="flex flex-col items-center py-6 text-center">
            <ActionButton variant="violet" onClick={() => inputRef.current?.click()}>
              <Upload className="h-4 w-4" />
              <span>{tr(lang, 'Choose audio file', 'اختر ملفاً صوتياً')}</span>
            </ActionButton>
          </div>
        )}
      </Card>
    </ScreenShell>
  );
}
