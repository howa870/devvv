import React, { useMemo, useState } from 'react';
import { Lock, Plus, Search } from 'lucide-react';
import type { VenistaState } from '../../types';
import { tr } from '../../data/i18n';
import { ActionButton, Card, Modal, ScreenShell, ToggleSwitch } from '../ui';

export function HiddenChatsScreen({
  state,
  onBack,
  onUpdateState,
  onAddChat,
  onToggleChatHidden,
  onUnhideAll,
  onToast,
}: {
  state: VenistaState;
  onBack: () => void;
  onUpdateState: (fn: (prev: VenistaState) => VenistaState) => void;
  onAddChat: (title: string, username: string) => void;
  onToggleChatHidden: (id: string) => void;
  onUnhideAll: () => void;
  onToast: (msg: string) => void;
}) {
  const lang = state.language;
  const [filter, setFilter] = useState('');
  const [codeModal, setCodeModal] = useState(false);
  const [codeInput, setCodeInput] = useState(state.hiddenChatsCode);
  const [addModal, setAddModal] = useState(false);
  const [newTitle, setNewTitle] = useState('');
  const [newUser, setNewUser] = useState('');

  const { hidden, visible } = useMemo(() => {
    const q = filter.trim().toLowerCase();
    const matched = state.chats.filter(
      (c) =>
        !q ||
        c.title.toLowerCase().includes(q) ||
        c.username.toLowerCase().includes(q)
    );
    return {
      hidden: matched.filter((c) => c.hidden),
      visible: matched.filter((c) => !c.hidden),
    };
  }, [state.chats, filter]);

  return (
    <ScreenShell
      lang={lang}
      title={tr(lang, 'Hidden chats', 'المحادثات المخفية')}
      subtitle={tr(
        lang,
        'Secret code, notification masking, and chat visibility list.',
        'الرمز السري، كتم الإشعارات، وإدارة قائمة المحادثات المخفية.'
      )}
      onBack={onBack}
      headerRight={
        <ActionButton
          variant="primary"
          onClick={() => {
            setNewTitle('');
            setNewUser('');
            setAddModal(true);
          }}
        >
          <Plus className="h-4 w-4" />
          <span>{tr(lang, 'Add chat', 'إضافة')}</span>
        </ActionButton>
      }
    >
      <Card className="divide-y divide-[var(--v-border)]">
        <button
          type="button"
          onClick={() => {
            setCodeInput(state.hiddenChatsCode);
            setCodeModal(true);
          }}
          className="flex w-full items-center justify-between gap-3 px-4 py-3.5 text-start transition-colors hover:bg-[var(--v-card-hover)]"
        >
          <div className="flex items-center gap-3">
            <Lock className="h-4 w-4 text-[#0095F6]" />
            <div>
              <div className="text-[14.5px] font-medium text-[var(--v-text)]">
                {tr(lang, 'Secret code', 'الرمز السري')}
              </div>
              <div className="font-mono text-xs text-[#0095F6]">
                {state.hiddenChatsCode}
              </div>
            </div>
          </div>
          <span className="text-xs font-semibold text-[#0095F6]">
            {tr(lang, 'Change', 'تغيير')}
          </span>
        </button>

        <div className="flex items-center justify-between gap-3 px-4 py-3.5">
          <div>
            <div className="text-[14.5px] font-medium text-[var(--v-text)]">
              {tr(lang, 'Notifications: fully muted', 'الإشعارات: مكتومة بالكامل')}
            </div>
            <div className="text-xs text-[var(--v-sub)]">
              {tr(lang, 'Hide sender name and text when muted is off', 'إخفاء الاسم والنص عند إيقاف الكتم')}
            </div>
          </div>
          <ToggleSwitch
            checked={state.hiddenChatsMute}
            onChange={(on) => onUpdateState((prev) => ({ ...prev, hiddenChatsMute: on }))}
          />
        </div>
      </Card>

      <div className="relative">
        <Search className="pointer-events-none absolute start-3.5 top-1/2 h-4 w-4 -translate-y-1/2 text-[var(--v-sub)]" />
        <input
          type="text"
          value={filter}
          onChange={(e) => setFilter(e.target.value)}
          placeholder={tr(lang, 'Search chats', 'بحث في المحادثات')}
          className="w-full rounded-[14px] border border-[var(--v-border)] bg-[var(--v-card)] py-2.5 ps-10 pe-4 text-sm text-[var(--v-text)] placeholder:text-[var(--v-sub)] focus:border-[#0095F6] focus:outline-none"
        />
      </div>

      {/* Hidden section */}
      <div className="space-y-2">
        <div className="flex items-center justify-between px-1">
          <span className="text-xs font-bold tracking-wider text-[var(--v-sub)]">
            {tr(lang, 'HIDDEN', 'المخفية')}
          </span>
          {hidden.length > 0 && (
            <button
              type="button"
              onClick={() => {
                onUnhideAll();
                onToast(tr(lang, 'All chats unhidden', 'تم إظهار جميع المحادثات'));
              }}
              className="text-xs font-semibold text-[#0095F6] hover:underline"
            >
              {tr(lang, `Unhide all (${hidden.length})`, `إظهار الكل (${hidden.length})`)}
            </button>
          )}
        </div>
        {hidden.length === 0 ? (
          <Card className="p-5 text-center text-sm text-[var(--v-sub)]">
            {tr(lang, 'No hidden chats', 'لا توجد محادثات مخفية')}
          </Card>
        ) : (
          <Card className="divide-y divide-[var(--v-border)]">
            {hidden.map((c) => (
              <div
                key={c.id}
                className="flex items-center justify-between gap-3 px-4 py-3"
              >
                <div className="min-w-0">
                  <div className="truncate text-[15px] font-medium text-[var(--v-text)]">
                    {c.title}
                  </div>
                  {c.username && (
                    <div className="truncate text-xs text-[var(--v-sub)]">
                      @{c.username}
                    </div>
                  )}
                </div>
                <button
                  type="button"
                  onClick={() => {
                    onToggleChatHidden(c.id);
                    onToast(tr(lang, `'${c.title}' is visible again`, `أصبحت '${c.title}' مرئية`));
                  }}
                  className="text-sm font-bold text-[#0095F6] hover:underline whitespace-nowrap shrink-0"
                >
                  {tr(lang, 'Show', 'إظهار')}
                </button>
              </div>
            ))}
          </Card>
        )}
      </div>

      {/* All Chats section */}
      <div className="space-y-2">
        <div className="px-1 text-xs font-bold tracking-wider text-[var(--v-sub)]">
          {tr(lang, 'ALL CHATS (tap to hide)', 'جميع المحادثات (اضغط للإخفاء)')}
        </div>
        {visible.length === 0 ? (
          <Card className="p-5 text-center text-sm text-[var(--v-sub)]">
            {tr(lang, 'No chats added yet.', 'لا توجد محادثات مضافة بعد.')}
          </Card>
        ) : (
          <Card className="divide-y divide-[var(--v-border)]">
            {visible.map((c) => (
              <div
                key={c.id}
                className="flex items-center justify-between gap-3 px-4 py-3"
              >
                <div className="min-w-0">
                  <div className="truncate text-[15px] font-medium text-[var(--v-text)]">
                    {c.title}
                  </div>
                  {c.username && (
                    <div className="truncate text-xs text-[var(--v-sub)]">
                      @{c.username}
                    </div>
                  )}
                </div>
                <button
                  type="button"
                  onClick={() => {
                    onToggleChatHidden(c.id);
                    onToast(
                      tr(
                        lang,
                        `'${c.title}' is hidden. Type ${state.hiddenChatsCode} in inbox search to see it.`,
                        `تم إخفاء '${c.title}'.`
                      )
                    );
                  }}
                  className="text-sm font-bold text-[#ED4956] hover:underline whitespace-nowrap shrink-0"
                >
                  {tr(lang, 'Hide', 'إخفاء')}
                </button>
              </div>
            ))}
          </Card>
        )}
      </div>

      <Modal
        open={codeModal}
        title={tr(lang, 'New secret code', 'رمز سري جديد')}
        onClose={() => setCodeModal(false)}
      >
        <input
          type="text"
          value={codeInput}
          onChange={(e) => setCodeInput(e.target.value)}
          placeholder={tr(lang, 'At least 3 characters', '3 أحرف على الأقل')}
          className="w-full rounded-xl border border-[var(--v-border)] bg-[var(--v-bg)] px-4 py-2.5 font-mono text-sm text-[var(--v-text)] focus:border-[#0095F6] focus:outline-none"
        />
        <div className="mt-4 flex justify-end gap-2">
          <ActionButton variant="secondary" onClick={() => setCodeModal(false)}>
            {tr(lang, 'Cancel', 'إلغاء')}
          </ActionButton>
          <ActionButton
            variant="primary"
            onClick={() => {
              if (codeInput.trim().length < 3) {
                onToast(tr(lang, 'At least 3 characters', '3 أحرف على الأقل'));
                return;
              }
              onUpdateState((prev) => ({
                ...prev,
                hiddenChatsCode: codeInput.trim(),
              }));
              setCodeModal(false);
              onToast(tr(lang, 'Secret code updated', 'تم تحديث الرمز السري'));
            }}
          >
            {tr(lang, 'Save', 'حفظ')}
          </ActionButton>
        </div>
      </Modal>

      <Modal
        open={addModal}
        title={tr(lang, 'Add chat', 'إضافة محادثة')}
        onClose={() => setAddModal(false)}
      >
        <div className="space-y-3">
          <input
            type="text"
            value={newTitle}
            onChange={(e) => setNewTitle(e.target.value)}
            placeholder={tr(lang, 'Chat name', 'اسم المحادثة')}
            className="w-full rounded-xl border border-[var(--v-border)] bg-[var(--v-bg)] px-4 py-2.5 text-sm text-[var(--v-text)] focus:border-[#0095F6] focus:outline-none"
          />
          <input
            type="text"
            value={newUser}
            onChange={(e) => setNewUser(e.target.value)}
            placeholder={tr(lang, 'Username (optional)', 'اسم المستخدم (اختياري)')}
            className="w-full rounded-xl border border-[var(--v-border)] bg-[var(--v-bg)] px-4 py-2.5 text-sm text-[var(--v-text)] focus:border-[#0095F6] focus:outline-none"
          />
        </div>
        <div className="mt-4 flex justify-end gap-2">
          <ActionButton variant="secondary" onClick={() => setAddModal(false)}>
            {tr(lang, 'Cancel', 'إلغاء')}
          </ActionButton>
          <ActionButton
            variant="primary"
            onClick={() => {
              if (!newTitle.trim()) return;
              onAddChat(newTitle, newUser);
              setAddModal(false);
            }}
          >
            {tr(lang, 'Add', 'إضافة')}
          </ActionButton>
        </div>
      </Modal>
    </ScreenShell>
  );
}
