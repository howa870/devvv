import React, { useEffect, useMemo, useState } from 'react';
import {
  Delete,
  Fingerprint,
  KeyRound,
  Lock,
  Plus,
  Search,
  ShieldCheck,
  Trash2,
} from 'lucide-react';
import type { InstafionState } from '../../types';
import { tr } from '../../data/i18n';
import { ActionButton, Card, Modal, ScreenShell, ToggleSwitch } from '../ui';

async function isPlatformBiometricAvailable(): Promise<boolean> {
  try {
    if (
      typeof window === 'undefined' ||
      !window.PublicKeyCredential ||
      !PublicKeyCredential.isUserVerifyingPlatformAuthenticatorAvailable
    ) {
      return false;
    }
    return await PublicKeyCredential.isUserVerifyingPlatformAuthenticatorAvailable();
  } catch {
    return false;
  }
}

function randomBytes(length: number): Uint8Array {
  const bytes = new Uint8Array(length);
  crypto.getRandomValues(bytes);
  return bytes;
}

function PinPad({
  value,
  onChange,
  onComplete,
}: {
  value: string;
  onChange: (next: string) => void;
  onComplete?: (pin: string) => void;
}) {
  const pushDigit = (d: string) => {
    if (value.length >= 4) return;
    const next = value + d;
    onChange(next);
    if (next.length === 4 && onComplete) onComplete(next);
  };

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-center gap-3 py-1" dir="ltr">
        {[0, 1, 2, 3].map((i) => (
          <div
            key={i}
            className={`flex h-12 w-12 items-center justify-center rounded-2xl border font-mono text-xl font-bold transition-colors ${
              value.length > i
                ? 'border-[#8B5CF6] bg-[#8B5CF6]/15 text-[var(--v-text)]'
                : 'border-[var(--v-border-strong)] bg-[var(--v-bg)] text-[var(--v-sub)]'
            }`}
          >
            {value.length > i ? '•' : ''}
          </div>
        ))}
      </div>

      <div className="mx-auto grid max-w-[260px] grid-cols-3 gap-2.5" dir="ltr">
        {['1', '2', '3', '4', '5', '6', '7', '8', '9'].map((d) => (
          <button
            key={d}
            type="button"
            onClick={() => pushDigit(d)}
            className="flex h-12 items-center justify-center rounded-2xl border border-[var(--v-border)] bg-[var(--v-card-elevated)] font-mono text-lg font-bold text-[var(--v-text)] transition-colors hover:bg-[var(--v-card-hover)] active:scale-95"
          >
            {d}
          </button>
        ))}
        <button
          type="button"
          onClick={() => onChange('')}
          className="flex h-12 items-center justify-center rounded-2xl border border-[var(--v-border)] bg-[var(--v-card-elevated)] text-xs font-bold text-[var(--v-sub)] transition-colors hover:bg-[var(--v-card-hover)]"
        >
          C
        </button>
        <button
          type="button"
          onClick={() => pushDigit('0')}
          className="flex h-12 items-center justify-center rounded-2xl border border-[var(--v-border)] bg-[var(--v-card-elevated)] font-mono text-lg font-bold text-[var(--v-text)] transition-colors hover:bg-[var(--v-card-hover)] active:scale-95"
        >
          0
        </button>
        <button
          type="button"
          onClick={() => onChange(value.slice(0, -1))}
          aria-label="Backspace"
          className="flex h-12 items-center justify-center rounded-2xl border border-[var(--v-border)] bg-[var(--v-card-elevated)] text-[var(--v-text)] transition-colors hover:bg-[var(--v-card-hover)] active:scale-95"
        >
          <Delete className="h-5 w-5" />
        </button>
      </div>
    </div>
  );
}

export function HiddenChatsScreen({
  state,
  onBack,
  onUpdateState,
  onAddChat,
  onToggleChatHidden,
  onUnhideAll,
  onToast,
}: {
  state: InstafionState;
  onBack: () => void;
  onUpdateState: (fn: (prev: InstafionState) => InstafionState) => void;
  onAddChat: (title: string, username: string) => void;
  onToggleChatHidden: (id: string) => void;
  onUnhideAll: () => void;
  onToast: (msg: string) => void;
}) {
  const lang = state.language;
  const hasLock = Boolean(state.hiddenChatsPin || state.hiddenChatsBiometric);

  const [unlocked, setUnlocked] = useState(!hasLock);
  const [unlockPin, setUnlockPin] = useState('');
  const [unlockError, setUnlockError] = useState('');

  const [bioAvailable, setBioAvailable] = useState(false);

  const [pinModalOpen, setPinModalOpen] = useState(false);
  const [pinStage, setPinStage] = useState<'enter' | 'confirm'>('enter');
  const [firstPin, setFirstPin] = useState('');
  const [draftPin, setDraftPin] = useState('');
  const [pinError, setPinError] = useState('');

  const [filter, setFilter] = useState('');
  const [addModal, setAddModal] = useState(false);
  const [newTitle, setNewTitle] = useState('');
  const [newUser, setNewUser] = useState('');

  useEffect(() => {
    isPlatformBiometricAvailable().then(setBioAvailable);
  }, []);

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

  const tryUnlockWithPin = (pin: string) => {
    if (state.hiddenChatsPin && pin === state.hiddenChatsPin) {
      setUnlocked(true);
      setUnlockPin('');
      setUnlockError('');
      onToast(tr(lang, 'Hidden chats unlocked', 'تم فتح المحادثات المخفية'));
    } else {
      setUnlockError(tr(lang, 'Incorrect 4-digit PIN', 'الرمز السري غير صحيح'));
      setUnlockPin('');
    }
  };

  const registerBiometric = async () => {
    if (!bioAvailable) {
      onToast(
        tr(
          lang,
          'Biometric hardware is not available in this browser.',
          'البصمة غير مدعومة أو غير متاحة في هذا المتصفح.'
        )
      );
      return;
    }
    try {
      const challenge = randomBytes(32);
      const userId = randomBytes(16);
      const cred = (await navigator.credentials.create({
        publicKey: {
          challenge: challenge as BufferSource,
          rp: { name: 'Instafion' },
          user: {
            id: userId as BufferSource,
            name: 'instafion-hidden-chats',
            displayName: 'Instafion Hidden Chats',
          },
          pubKeyCredParams: [{ alg: -7, type: 'public-key' }],
          authenticatorSelection: {
            authenticatorAttachment: 'platform',
            userVerification: 'required',
          },
          timeout: 60000,
        },
      })) as PublicKeyCredential | null;

      if (cred) {
        onUpdateState((prev) => ({
          ...prev,
          hiddenChatsBiometric: true,
          hiddenChatsBioCredentialId: cred.id,
        }));
        onToast(tr(lang, 'Fingerprint lock enabled', 'تم تفعيل قفل البصمة بنجاح'));
      }
    } catch {
      onToast(
        tr(
          lang,
          'Biometric setup was cancelled or unavailable.',
          'تم إلغاء إعداد البصمة أو تعذّر استخدامها.'
        )
      );
    }
  };

  const verifyBiometric = async () => {
    try {
      const challenge = randomBytes(32);
      const assertion = await navigator.credentials.get({
        publicKey: {
          challenge: challenge as BufferSource,
          userVerification: 'required',
          timeout: 60000,
        },
      });
      if (assertion) {
        setUnlocked(true);
        setUnlockError('');
        onToast(tr(lang, 'Unlocked with fingerprint', 'تم الفتح بالبصمة'));
      }
    } catch {
      setUnlockError(
        tr(lang, 'Fingerprint verification cancelled or failed.', 'تعذّر التحقق من البصمة.')
      );
    }
  };

  const openSetPinModal = () => {
    setPinStage('enter');
    setFirstPin('');
    setDraftPin('');
    setPinError('');
    setPinModalOpen(true);
  };

  const handlePinWizardComplete = (pin: string) => {
    if (pinStage === 'enter') {
      setFirstPin(pin);
      setDraftPin('');
      setPinStage('confirm');
      setPinError('');
      return;
    }
    if (pin !== firstPin) {
      setPinError(tr(lang, 'PINs do not match. Try again.', 'الرمزان غير متطابقين. حاول مجدداً.'));
      setDraftPin('');
      setFirstPin('');
      setPinStage('enter');
      return;
    }
    onUpdateState((prev) => ({ ...prev, hiddenChatsPin: pin }));
    setPinModalOpen(false);
    setUnlocked(true);
    onToast(tr(lang, '4-digit PIN saved', 'تم تعيين رمز القفل المكون من 4 أرقام'));
  };

  /* ── Lock Gate ── */
  if (!unlocked && hasLock) {
    return (
      <ScreenShell
        lang={lang}
        title={tr(lang, 'Hidden chats', 'المحادثات المخفية')}
        subtitle={tr(
          lang,
          'Locked with your personal PIN / fingerprint.',
          'المحادثات المخفية مقفلة برمزك الشخصي أو البصمة.'
        )}
        onBack={onBack}
      >
        <Card className="p-6 text-center">
          <div className="mx-auto mb-3 flex h-14 w-14 items-center justify-center rounded-2xl bg-[#8B5CF6]/15 text-[#8B5CF6]">
            <Lock className="h-7 w-7" />
          </div>
          <h2 className="text-[18px] font-bold text-[var(--v-text)]">
            {tr(lang, 'Enter your 4-digit PIN', 'أدخل رمزك المكوّن من 4 أرقام')}
          </h2>
          {unlockError && (
            <p className="mt-2 text-xs font-semibold text-[#F43F5E]">{unlockError}</p>
          )}

          {state.hiddenChatsPin && (
            <div className="mt-5">
              <PinPad
                value={unlockPin}
                onChange={setUnlockPin}
                onComplete={tryUnlockWithPin}
              />
            </div>
          )}

          {state.hiddenChatsBiometric && (
            <div className="mt-5 flex justify-center">
              <ActionButton variant="violet" onClick={verifyBiometric}>
                <Fingerprint className="h-4 w-4" />
                <span>{tr(lang, 'Unlock with fingerprint', 'فتح بالبصمة')}</span>
              </ActionButton>
            </div>
          )}
        </Card>
      </ScreenShell>
    );
  }

  return (
    <ScreenShell
      lang={lang}
      title={tr(lang, 'Hidden chats', 'المحادثات المخفية')}
      subtitle={tr(
        lang,
        'No default password is stored. Set your own 4-digit PIN or fingerprint lock.',
        'لا يوجد أي رمز افتراضي محفوظ. عيّن رمزك الخاص المكوّن من 4 أرقام أو استخدم البصمة.'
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
          <span>{tr(lang, 'Add chat', 'إضافة محادثة')}</span>
        </ActionButton>
      }
    >
      {/* Lock Settings Card */}
      <Card title={tr(lang, 'LOCK & SECURITY', 'القفل والأمان')}>
        <div className="divide-y divide-[var(--v-border)]">
          {/* 4-Digit PIN */}
          <div className="flex flex-wrap items-center justify-between gap-3 px-4 py-3.5">
            <div className="flex items-center gap-3">
              <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-[#8B5CF6]/15 text-[#8B5CF6]">
                <KeyRound className="h-5 w-5" />
              </div>
              <div>
                <div className="text-[14.5px] font-semibold text-[var(--v-text)]">
                  {tr(lang, '4-digit PIN code', 'رمز القفل (4 أرقام)')}
                </div>
                <div className="text-xs text-[var(--v-sub)]">
                  {state.hiddenChatsPin
                    ? tr(lang, 'Custom PIN is active', 'تم تعيين رمزك السري بنجاح')
                    : tr(lang, 'Not set yet (no default PIN)', 'لم يتم تعيين رمز بعد (بدون رمز افتراضي)')}
                </div>
              </div>
            </div>
            <div className="flex items-center gap-2">
              <ActionButton variant="violet" onClick={openSetPinModal}>
                {state.hiddenChatsPin
                  ? tr(lang, 'Change PIN', 'تغيير الرمز')
                  : tr(lang, 'Set PIN', 'تعيين رمز')}
              </ActionButton>
              {state.hiddenChatsPin && (
                <ActionButton
                  variant="danger"
                  onClick={() => {
                    onUpdateState((prev) => ({ ...prev, hiddenChatsPin: null }));
                    onToast(tr(lang, 'PIN removed', 'تم حذف الرمز السري'));
                  }}
                >
                  <Trash2 className="h-4 w-4" />
                  <span>{tr(lang, 'Remove', 'حذف')}</span>
                </ActionButton>
              )}
            </div>
          </div>

          {/* Fingerprint / Biometrics */}
          <div className="flex flex-wrap items-center justify-between gap-3 px-4 py-3.5">
            <div className="flex items-center gap-3">
              <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-[#10B981]/15 text-[#10B981]">
                <Fingerprint className="h-5 w-5" />
              </div>
              <div>
                <div className="text-[14.5px] font-semibold text-[var(--v-text)]">
                  {tr(lang, 'Fingerprint lock', 'قفل البصمة')}
                </div>
                <div className="text-xs text-[var(--v-sub)]">
                  {bioAvailable
                    ? tr(lang, 'Supported on this device', 'مدعوم على هذا الجهاز')
                    : tr(lang, 'Requires device biometric support', 'يحتاج جهاز/متصفح يدعم البصمة')}
                </div>
              </div>
            </div>
            {state.hiddenChatsBiometric ? (
              <ActionButton
                variant="secondary"
                onClick={() => {
                  onUpdateState((prev) => ({
                    ...prev,
                    hiddenChatsBiometric: false,
                    hiddenChatsBioCredentialId: null,
                  }));
                  onToast(tr(lang, 'Fingerprint lock disabled', 'تم إيقاف قفل البصمة'));
                }}
              >
                {tr(lang, 'Disable', 'إيقاف')}
              </ActionButton>
            ) : (
              <ActionButton variant="success" onClick={registerBiometric}>
                <Fingerprint className="h-4 w-4" />
                <span>{tr(lang, 'Enable', 'تفعيل')}</span>
              </ActionButton>
            )}
          </div>

          {/* Notifications Mute */}
          <div className="flex items-center justify-between gap-3 px-4 py-3.5">
            <div className="flex items-center gap-3">
              <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-[#0EA5E9]/15 text-[#0EA5E9]">
                <ShieldCheck className="h-5 w-5" />
              </div>
              <div>
                <div className="text-[14.5px] font-semibold text-[var(--v-text)]">
                  {tr(lang, 'Mute notifications completely', 'كتم الإشعارات بالكامل')}
                </div>
                <div className="text-xs text-[var(--v-sub)]">
                  {tr(lang, 'Hide sender name and message text', 'إخفاء اسم المرسل ونص الرسالة')}
                </div>
              </div>
            </div>
            <ToggleSwitch
              checked={state.hiddenChatsMute}
              onChange={(on) =>
                onUpdateState((prev) => ({ ...prev, hiddenChatsMute: on }))
              }
              label="Mute hidden chats"
            />
          </div>
        </div>
      </Card>

      {hasLock && (
        <div className="flex justify-end">
          <ActionButton
            variant="secondary"
            onClick={() => {
              setUnlocked(false);
              setUnlockPin('');
              setUnlockError('');
            }}
          >
            <Lock className="h-4 w-4" />
            <span>{tr(lang, 'Lock now', 'قفل الآن')}</span>
          </ActionButton>
        </div>
      )}

      {/* Search */}
      <div className="relative">
        <Search className="pointer-events-none absolute start-3.5 top-1/2 h-4 w-4 -translate-y-1/2 text-[var(--v-sub)]" />
        <input
          type="text"
          value={filter}
          onChange={(e) => setFilter(e.target.value)}
          placeholder={tr(lang, 'Search chats…', 'بحث في المحادثات…')}
          className="w-full rounded-[14px] border border-[var(--v-border)] bg-[var(--v-card)] py-2.5 ps-10 pe-4 text-sm text-[var(--v-text)] placeholder:text-[var(--v-sub)] focus:border-[#8B5CF6] focus:outline-none"
        />
      </div>

      {/* Hidden section */}
      <div className="space-y-2">
        <div className="flex items-center justify-between px-1">
          <span className="text-xs font-bold tracking-wider text-[var(--v-sub)]">
            {tr(lang, 'HIDDEN', 'المخفية')} ({hidden.length})
          </span>
          {hidden.length > 0 && (
            <button
              type="button"
              onClick={() => {
                onUnhideAll();
                onToast(tr(lang, 'All chats unhidden', 'تم إظهار جميع المحادثات'));
              }}
              className="text-xs font-bold text-[#0EA5E9] hover:underline"
            >
              {tr(lang, 'Unhide all', 'إظهار الكل')}
            </button>
          )}
        </div>
        {hidden.length === 0 ? (
          <Card className="p-6 text-center text-sm text-[var(--v-sub)]">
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
                  <div className="truncate text-[15px] font-semibold text-[var(--v-text)]">
                    {c.title}
                  </div>
                  {c.username && (
                    <div className="truncate text-xs text-[var(--v-sub)]">
                      @{c.username}
                    </div>
                  )}
                </div>
                <ActionButton
                  variant="secondary"
                  onClick={() => {
                    onToggleChatHidden(c.id);
                    onToast(tr(lang, `'${c.title}' is visible again`, `تم إظهار '${c.title}'`));
                  }}
                >
                  {tr(lang, 'Show', 'إظهار')}
                </ActionButton>
              </div>
            ))}
          </Card>
        )}
      </div>

      {/* Visible chats */}
      <div className="space-y-2">
        <div className="px-1 text-xs font-bold tracking-wider text-[var(--v-sub)]">
          {tr(lang, 'ALL CHATS', 'جميع المحادثات')} ({visible.length})
        </div>
        {visible.length === 0 ? (
          <Card className="p-6 text-center text-sm text-[var(--v-sub)]">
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
                  <div className="truncate text-[15px] font-semibold text-[var(--v-text)]">
                    {c.title}
                  </div>
                  {c.username && (
                    <div className="truncate text-xs text-[var(--v-sub)]">
                      @{c.username}
                    </div>
                  )}
                </div>
                <ActionButton
                  variant="danger"
                  onClick={() => {
                    onToggleChatHidden(c.id);
                    onToast(tr(lang, `'${c.title}' hidden`, `تم إخفاء '${c.title}'`));
                  }}
                >
                  {tr(lang, 'Hide', 'إخفاء')}
                </ActionButton>
              </div>
            ))}
          </Card>
        )}
      </div>

      {/* Set 4-digit PIN Modal */}
      <Modal
        open={pinModalOpen}
        title={
          pinStage === 'enter'
            ? tr(lang, 'Set 4-digit PIN', 'تعيين رمز من 4 أرقام')
            : tr(lang, 'Confirm your PIN', 'تأكيد الرمز السري')
        }
        onClose={() => setPinModalOpen(false)}
      >
        <p className="mb-3 text-center text-xs text-[var(--v-sub)]">
          {pinStage === 'enter'
            ? tr(lang, 'Choose a 4-digit code only you know.', 'اختر رمزاً من 4 أرقام خاص بك.')
            : tr(lang, 'Enter the same 4 digits again to confirm.', 'أعد إدخال الأرقام الأربعة للتأكيد.')}
        </p>
        {pinError && (
          <p className="mb-2 text-center text-xs font-semibold text-[#F43F5E]">
            {pinError}
          </p>
        )}
        <PinPad
          value={draftPin}
          onChange={setDraftPin}
          onComplete={handlePinWizardComplete}
        />
      </Modal>

      {/* Add Chat Modal */}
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
            className="w-full rounded-xl border border-[var(--v-border)] bg-[var(--v-bg)] px-4 py-2.5 text-sm text-[var(--v-text)] focus:border-[#8B5CF6] focus:outline-none"
          />
          <input
            type="text"
            value={newUser}
            onChange={(e) => setNewUser(e.target.value)}
            placeholder={tr(lang, 'Username (optional)', 'اسم المستخدم (اختياري)')}
            className="w-full rounded-xl border border-[var(--v-border)] bg-[var(--v-bg)] px-4 py-2.5 text-sm text-[var(--v-text)] focus:border-[#8B5CF6] focus:outline-none"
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
