import { useState } from 'react';
import { ArrowLeft, ExternalLink, RefreshCw, Share2 } from 'lucide-react';
import { OfflineStatusBanner } from '../components/NewsCards';
import {
  CYBER_MEDIA_GUIDELINES_URL,
  EDITORIAL_CONTACT_URL,
  PRIVACY_POLICY_URL,
  TERMS_OF_SERVICE_URL,
} from '../types/news';

interface WebPortalScreenProps {
  initialUrl: string;
  isOnline: boolean;
  cachedArticlesCount: number;
  onClose: () => void;
  onShare: (url: string) => void;
}

export function WebPortalScreen({
  initialUrl,
  isOnline,
  cachedArticlesCount,
  onClose,
  onShare,
}: WebPortalScreenProps) {
  const [reloadKey, setReloadKey] = useState(0);

  return (
    <div className="min-h-screen flex flex-col">
      <header className="sticky top-0 z-30 border-b border-slate-200 dark:border-[#233B59] bg-white dark:bg-[#0F2138] text-slate-900 dark:text-slate-100 px-3 sm:px-6 h-14 flex items-center justify-between gap-2">
        <div className="flex items-center gap-2.5 min-w-0">
          <button
            type="button"
            onClick={onClose}
            aria-label="Kembali"
            className="min-h-[44px] min-w-[44px] flex items-center justify-center rounded-full hover:bg-slate-100 dark:hover:bg-[#162D4C] cursor-pointer shrink-0"
          >
            <ArrowLeft className="w-5 h-5" />
          </button>
          <img
            src="/assets/aistudio/icon_fc973a05.png"
            alt="Logo Samudera Kepri"
            referrerPolicy="no-referrer"
            className="w-8 h-8 rounded-lg object-cover shrink-0"
          />
          <div className="min-w-0">
            <div className="text-sm font-bold truncate">
              {initialUrl === PRIVACY_POLICY_URL
                ? 'Kebijakan Privasi'
                : initialUrl === TERMS_OF_SERVICE_URL
                  ? 'Ketentuan Layanan'
                  : initialUrl === CYBER_MEDIA_GUIDELINES_URL
                    ? 'Pedoman Media Siber'
                    : initialUrl === EDITORIAL_CONTACT_URL
                      ? 'Kontak Redaksi'
                      : 'Portal Web Samudera Kepri'}
            </div>
            <div className="text-[11px] text-slate-500 dark:text-slate-400 truncate">
              PT Media Samudera Kepri
            </div>
          </div>
        </div>

        <div className="flex items-center gap-1 shrink-0">
          <button
            type="button"
            onClick={() => setReloadKey((k) => k + 1)}
            aria-label="Muat ulang"
            className="min-h-[44px] min-w-[44px] flex items-center justify-center rounded-full hover:bg-slate-100 dark:hover:bg-[#162D4C] cursor-pointer"
          >
            <RefreshCw className="w-4 h-4" />
          </button>
          <button
            type="button"
            onClick={() => onShare(initialUrl)}
            aria-label="Bagikan halaman"
            className="min-h-[44px] min-w-[44px] flex items-center justify-center rounded-full hover:bg-slate-100 dark:hover:bg-[#162D4C] cursor-pointer"
          >
            <Share2 className="w-4 h-4" />
          </button>
          <a
            href={initialUrl}
            target="_blank"
            rel="noopener noreferrer"
            className="ml-1 min-h-[40px] px-3.5 py-2 rounded-lg bg-[#003366] text-white text-xs font-bold inline-flex items-center gap-1.5 hover:bg-[#002850] whitespace-nowrap"
          >
            <ExternalLink className="w-3.5 h-3.5" />
            <span className="hidden sm:inline">Buka Tab Baru</span>
          </a>
        </div>
      </header>

      {!isOnline && <OfflineStatusBanner cachedCount={cachedArticlesCount} />}

      <div className="flex-1 flex flex-col">
        <div className="px-4 py-2 text-xs border-b border-slate-200 dark:border-[#233B59] bg-slate-50 dark:bg-[#071426] text-slate-500 dark:text-slate-400">
          Jika portal web tidak tampil di dalam bingkai karena pembatasan browser, gunakan tombol
          &ldquo;Buka Tab Baru&rdquo;.
        </div>
        <iframe
          key={reloadKey}
          src={initialUrl}
          title="Samudera Kepri Portal Web"
          className="w-full flex-1 min-h-[calc(100vh-96px)] border-0 bg-white"
        />
      </div>
    </div>
  );
}
