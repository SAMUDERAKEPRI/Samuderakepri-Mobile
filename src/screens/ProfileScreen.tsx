import React, { useState } from 'react';
import {
  Bell,
  BookOpen,
  ChevronRight,
  CloudDownload,
  FileText,
  Gavel,
  Globe,
  Mail,
  MessageCircle,
  Moon,
  ScrollText,
  Share2,
  ShieldCheck,
  Type,
  Verified,
  X,
} from 'lucide-react';
import { PWAInstallButton } from '../components/PWAInstallButton';
import { CleanLogoTopBar } from '../components/TopBar';
import { APP_BUILD_INFO, UserPreferences } from '../types/news';

interface ProfileScreenProps {
  preferences: UserPreferences;
  isOnline?: boolean;
  onToggleDarkTheme: (enabled: boolean) => void;
  onSelectFontScale: (scale: number) => void;
  onToggleAutoCache: (enabled: boolean) => void;
  onToggleNotifications: (enabled: boolean) => void;
  onOpenLiveWeb: () => void;
  onOpenEditorialContact: () => void;
  onOpenPrivacyPolicy: () => void;
  onOpenTermsOfService: () => void;
  onOpenCyberMediaGuidelines: () => void;
  onOpenWhatsApp: () => void;
  onShareApp: () => void;
}

export function ProfileScreen({
  preferences,
  isOnline = true,
  onToggleDarkTheme,
  onSelectFontScale,
  onToggleAutoCache,
  onToggleNotifications,
  onOpenLiveWeb,
  onOpenEditorialContact,
  onOpenPrivacyPolicy,
  onOpenTermsOfService,
  onOpenCyberMediaGuidelines,
  onOpenWhatsApp,
  onShareApp,
}: ProfileScreenProps) {
  const [showLegalModal, setShowLegalModal] = useState(false);
  const [showOpenSourceModal, setShowOpenSourceModal] = useState(false);

  const cardClass =
    'rounded-2xl border border-slate-200 dark:border-[#233B59] bg-white dark:bg-[#0F2138] text-slate-900 dark:text-slate-100';
  const dividerClass = 'border-t border-slate-200 dark:border-[#233B59]';

  const fontOptions = [
    { scale: 0.9, label: 'Kecil' },
    { scale: 1.0, label: 'Normal' },
    { scale: 1.2, label: 'Besar' },
  ];

  return (
    <div className="min-h-full pb-[calc(6rem+var(--admob-banner-offset,0px))]">
      <CleanLogoTopBar isOnline={isOnline} showHeaderBanner />

      <main className="px-4 pt-4 space-y-5">
        {/* Reader Profile Summary */}
        <section className={`${cardClass} p-4 space-y-3.5`}>
          <div className="flex items-start gap-3.5">
            <img
              src="/assets/aistudio/icon_fc973a05.png"
              alt="Logo PT Media Samudera Kepri"
              referrerPolicy="no-referrer"
              className="w-14 h-14 rounded-xl object-cover shrink-0 border border-slate-200 dark:border-[#233B59]"
            />
            <div className="flex-1 min-w-0">
              <div className="flex items-start justify-between gap-2">
                <h1 className="font-serif text-base font-bold leading-snug break-words text-slate-900 dark:text-white">
                  Pembaca Samudera Kepri
                </h1>
                {preferences.hasGelarFaktaAccess && (
                  <Verified className="w-5 h-5 text-[#00A896] shrink-0 mt-0.5" />
                )}
              </div>
              <p className="text-xs font-medium leading-relaxed break-words text-[#003366] dark:text-[#00C9A7] mt-1">
                {preferences.hasGelarFaktaAccess
                  ? 'Akses Eksklusif Bedah Gelar Fakta Aktif'
                  : 'Pembaca Reguler · Mode Offline Siap'}
              </p>
            </div>
          </div>

          <PWAInstallButton variant="full" />
        </section>

        {/* Official Banner */}
        <button
          type="button"
          onClick={onOpenLiveWeb}
          className="w-full rounded-2xl overflow-hidden border border-slate-200 dark:border-[#233B59] block cursor-pointer hover:opacity-95 transition-opacity"
        >
          <img
            src="/assets/banner_samudera_official.png"
            alt="Banner Resmi Aplikasi Samudera Kepri"
            referrerPolicy="no-referrer"
            className="w-full h-full object-cover aspect-[1024/500]"
          />
        </button>

        {/* Preferensi Membaca */}
        <div className="space-y-2.5">
          <h2 className="text-xs font-bold uppercase tracking-wider text-slate-500 dark:text-slate-400">
            Preferensi Membaca
          </h2>
          <section className={`${cardClass} overflow-hidden`}>
            <SwitchRow
              icon={<Moon className="w-5 h-5 text-[#00A896]" />}
              title="Mode Gelap (Dark Theme)"
              subtitle="Nyaman untuk membaca berita di malam hari"
              checked={preferences.isDarkTheme}
              onChange={onToggleDarkTheme}
            />
            <div className={dividerClass} />
            <SwitchRow
              icon={<CloudDownload className="w-5 h-5 text-[#00A896]" />}
              title="Simpan Cache Otomatis"
              subtitle="Unduh artikel terbaru otomatis untuk area blank spot"
              checked={preferences.autoCacheOffline}
              onChange={onToggleAutoCache}
            />
            <div className={dividerClass} />
            <SwitchRow
              icon={<Bell className="w-5 h-5 text-[#00A896]" />}
              title="Notifikasi Berita Utama"
              subtitle="Kabar penting & laporan investigasi Kepulauan Riau"
              checked={preferences.notificationsEnabled}
              onChange={onToggleNotifications}
            />
            <div className={dividerClass} />

            <div className="p-4">
              <div className="flex items-center gap-3 mb-3">
                <Type className="w-5 h-5 text-[#00A896]" />
                <span className="text-sm font-semibold">Ukuran Teks Artikel</span>
              </div>
              <div className="inline-flex p-1 rounded-xl bg-slate-100 dark:bg-[#162D4C] gap-1">
                {fontOptions.map((opt) => {
                  const selected = Math.abs(preferences.fontSizeScale - opt.scale) < 0.05;
                  return (
                    <button
                      key={opt.label}
                      type="button"
                      onClick={() => onSelectFontScale(opt.scale)}
                      className={`min-h-[40px] px-4 py-1.5 rounded-lg text-xs font-bold transition-colors whitespace-nowrap cursor-pointer ${
                        selected
                          ? 'bg-[#003366] text-white shadow-xs'
                          : 'text-slate-700 dark:text-slate-300 hover:text-slate-900 dark:hover:text-white'
                      }`}
                    >
                      {opt.label}
                    </button>
                  );
                })}
              </div>
            </div>
          </section>
        </div>

        {/* Layanan Redaksi & Portal */}
        <div className="space-y-2.5">
          <h2 className="text-xs font-bold uppercase tracking-wider text-slate-500 dark:text-slate-400">
            Layanan Redaksi &amp; Portal
          </h2>
          <section className={`${cardClass} overflow-hidden`}>
            <ActionRow
              icon={<Globe className="w-5 h-5 text-[#00A896]" />}
              title="Buka Portal Web Resmi"
              subtitle="Akses portal utama www.samuderakepri.co.id di dalam aplikasi"
              onClick={onOpenLiveWeb}
            />
            <div className={dividerClass} />
            <ActionRow
              icon={<Mail className="w-5 h-5 text-[#00A896]" />}
              title="Kontak Redaksi"
              subtitle="Alamat kantor, telepon redaksi, dan informasi resmi penerbit"
              onClick={onOpenEditorialContact}
            />
            <div className={dividerClass} />
            <ActionRow
              icon={<MessageCircle className="w-5 h-5 text-[#00AA5B]" />}
              title="Hubungi Redaksi via WhatsApp"
              subtitle="Kirim pengaduan, hak jawab, atau kerja sama dengan redaksi"
              onClick={onOpenWhatsApp}
            />
            <div className={dividerClass} />
            <ActionRow
              icon={<Share2 className="w-5 h-5 text-[#00A896]" />}
              title="Bagikan Aplikasi Samudera Kepri"
              subtitle="Ajak rekan & sesama pembaca di Kepulauan Riau"
              onClick={onShareApp}
            />
          </section>
        </div>

        {/* Legalitas, Privasi & Lisensi */}
        <div className="space-y-2.5">
          <h2 className="text-xs font-bold uppercase tracking-wider text-slate-500 dark:text-slate-400">
            Legalitas, Privasi &amp; Lisensi
          </h2>
          <section className={`${cardClass} overflow-hidden`}>
            <ActionRow
              icon={<ShieldCheck className="w-5 h-5 text-[#00A896]" />}
              title="Kebijakan Privasi"
              subtitle="Ketentuan privasi pembaca & pengelolaan data Samudera Kepri"
              onClick={onOpenPrivacyPolicy}
            />
            <div className={dividerClass} />
            <ActionRow
              icon={<ScrollText className="w-5 h-5 text-[#00A896]" />}
              title="Ketentuan Layanan"
              subtitle="Syarat dan ketentuan penggunaan portal & aplikasi Samudera Kepri"
              onClick={onOpenTermsOfService}
            />
            <div className={dividerClass} />
            <ActionRow
              icon={<BookOpen className="w-5 h-5 text-[#00A896]" />}
              title="Pedoman Media Siber"
              subtitle="Pedoman pemberitaan media siber Dewan Pers & redaksi"
              onClick={onOpenCyberMediaGuidelines}
            />
            <div className={dividerClass} />
            <ActionRow
              icon={<Gavel className="w-5 h-5 text-[#00A896]" />}
              title="Hak Cipta & Legalitas PSE"
              subtitle="Informasi hak cipta, status PSE Komdigi, dan legalitas resmi redaksi"
              onClick={() => setShowLegalModal(true)}
            />
            <div className={dividerClass} />
            <ActionRow
              icon={<FileText className="w-5 h-5 text-[#00A896]" />}
              title="Lisensi Open-Source"
              subtitle="Daftar lisensi pustaka & SDK Android yang digunakan aplikasi"
              onClick={() => setShowOpenSourceModal(true)}
            />
          </section>
        </div>

        <footer className="text-center py-4 space-y-1 border-t border-slate-200 dark:border-[#233B59] pt-5">
          <div className="text-xs font-extrabold tracking-wide text-[#003366] dark:text-[#00C9A7]">
            PT MEDIA SAMUDERA KEPRI
          </div>
          <div className="text-xs text-slate-500 dark:text-slate-400 tabular-nums leading-relaxed">
            Versi {APP_BUILD_INFO.versionName} (Build {APP_BUILD_INFO.versionCode})
          </div>
        </footer>
      </main>

      {showLegalModal && (
        <Modal
          title="Hak Cipta & Legalitas PSE"
          onClose={() => setShowLegalModal(false)}
        >
          <div className="space-y-2.5 text-xs leading-relaxed">
            <p className="font-bold">Penerbit: PT Media Samudera Kepri</p>
            <p className="tabular-nums break-words">
              Nomor Tanda Daftar PSE Komdigi: {APP_BUILD_INFO.pseNumber}
            </p>
            <p className="tabular-nums">
              Package Android: {APP_BUILD_INFO.packageName}
            </p>
            <p className="tabular-nums">
              Versi {APP_BUILD_INFO.versionName} (Build {APP_BUILD_INFO.versionCode})
            </p>
            <p className="break-words">
              Portal Penerbit: www.samuderakepri.co.id · Host Aplikasi: mobile.samuderakepri.co.id
            </p>
            <p className="break-words">
              Verifikasi App Links: samuderakepri.co.id, www.samuderakepri.co.id, mobile.samuderakepri.co.id
            </p>
            <p className="text-slate-600 dark:text-slate-300 pt-1">
              Hak Cipta © 2026 PT Media Samudera Kepri. Seluruh artikel, foto, dan laporan
              investigasi dilindungi undang-undang hak cipta dan Kode Etik Jurnalistik.
            </p>
          </div>
        </Modal>
      )}

      {showOpenSourceModal && (
        <Modal
          title="Lisensi Open-Source & SDK"
          onClose={() => setShowOpenSourceModal(false)}
        >
          <div className="space-y-3 text-xs max-h-[60vh] overflow-y-auto pr-1">
            <p className="text-slate-600 dark:text-slate-300 leading-relaxed">
              Aplikasi Samudera Kepri menggunakan pustaka sumber terbuka &amp; SDK terverifikasi berikut:
            </p>
            {APP_BUILD_INFO.sdks.map((sdk) => (
              <div
                key={sdk.name}
                className="pb-2 border-b border-slate-100 dark:border-[#1E334F] last:border-none"
              >
                <div className="font-bold leading-snug">{sdk.name}</div>
                <div className="text-xs text-slate-500 dark:text-slate-400 tabular-nums mt-0.5 leading-relaxed">
                  Versi {sdk.version} · <span className="text-[#00A896] font-medium">{sdk.license}</span>
                </div>
              </div>
            ))}
          </div>
        </Modal>
      )}
    </div>
  );
}

function SwitchRow({
  icon,
  title,
  subtitle,
  checked,
  onChange,
}: {
  icon: React.ReactNode;
  title: string;
  subtitle: string;
  checked: boolean;
  onChange: (next: boolean) => void;
}) {
  return (
    <button
      type="button"
      onClick={() => onChange(!checked)}
      className="w-full min-h-[60px] p-4 flex items-center gap-3.5 text-left hover:bg-slate-50 dark:hover:bg-[#162D4C]/60 transition-colors cursor-pointer"
    >
      <div className="shrink-0">{icon}</div>
      <div className="flex-1 min-w-0">
        <div className="text-sm font-semibold leading-snug">{title}</div>
        <div className="text-xs mt-1 leading-relaxed text-slate-500 dark:text-slate-400">
          {subtitle}
        </div>
      </div>
      <div
        className={`w-11 h-6 rounded-full p-0.5 transition-colors shrink-0 ${
          checked ? 'bg-[#00A896]' : 'bg-slate-300 dark:bg-[#233B59]'
        }`}
      >
        <div
          className={`w-5 h-5 rounded-full bg-white shadow transition-transform ${
            checked ? 'translate-x-5' : 'translate-x-0'
          }`}
        />
      </div>
    </button>
  );
}

function ActionRow({
  icon,
  title,
  subtitle,
  onClick,
}: {
  icon: React.ReactNode;
  title: string;
  subtitle: string;
  onClick: () => void;
}) {
  return (
    <button
      type="button"
      onClick={onClick}
      className="w-full min-h-[60px] p-4 flex items-center gap-3.5 text-left hover:bg-slate-50 dark:hover:bg-[#162D4C]/60 transition-colors cursor-pointer"
    >
      <div className="shrink-0">{icon}</div>
      <div className="flex-1 min-w-0">
        <div className="text-sm font-semibold leading-snug">{title}</div>
        <div className="text-xs mt-1 leading-relaxed break-words text-slate-500 dark:text-slate-400">
          {subtitle}
        </div>
      </div>
      <ChevronRight className="w-5 h-5 text-slate-400 shrink-0" />
    </button>
  );
}

function Modal({
  title,
  onClose,
  children,
}: {
  title: string;
  onClose: () => void;
  children: React.ReactNode;
}) {
  return (
    <div className="fixed inset-0 z-50 bg-black/60 flex items-center justify-center p-4">
      <div className="w-full max-w-[408px] rounded-2xl border border-slate-200 dark:border-[#233B59] bg-white dark:bg-[#0F2138] text-slate-900 dark:text-slate-100 p-5 shadow-xl">
        <div className="flex items-center justify-between gap-2 mb-4">
          <h2 className="text-base font-bold">{title}</h2>
          <button
            type="button"
            onClick={onClose}
            aria-label="Tutup"
            className="min-h-[40px] min-w-[40px] flex items-center justify-center rounded-full hover:bg-slate-100 dark:hover:bg-white/10 cursor-pointer"
          >
            <X className="w-5 h-5" />
          </button>
        </div>
        {children}
        <div className="mt-5 flex justify-end">
          <button
            type="button"
            onClick={onClose}
            className="min-h-[44px] px-5 py-2 rounded-xl bg-[#003366] text-white text-xs font-bold cursor-pointer"
          >
            Tutup
          </button>
        </div>
      </div>
    </div>
  );
}
