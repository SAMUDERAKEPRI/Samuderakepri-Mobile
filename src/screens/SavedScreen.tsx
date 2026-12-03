import { useState } from 'react';
import { Bookmark, CloudDownload, Trash2 } from 'lucide-react';
import { NewsArticleCard, OfflineStatusBanner } from '../components/NewsCards';
import { CleanLogoTopBar } from '../components/TopBar';
import { Article } from '../types/news';

interface SavedScreenProps {
  allArticles: Article[];
  bookmarkedArticles: Article[];
  isOnline: boolean;
  isRefreshing: boolean;
  onOpenArticle: (article: Article) => void;
  onToggleBookmark: (article: Article) => void;
  onSyncOffline: () => void;
  onClearNonBookmarkedCache: () => void;
}

export function SavedScreen({
  allArticles,
  bookmarkedArticles,
  isOnline,
  isRefreshing,
  onOpenArticle,
  onToggleBookmark,
  onSyncOffline,
  onClearNonBookmarkedCache,
}: SavedScreenProps) {
  const [selectedTab, setSelectedTab] = useState<'bookmarked' | 'cached'>('bookmarked');

  const displayList = selectedTab === 'bookmarked' ? bookmarkedArticles : allArticles;

  return (
    <div className="min-h-full pb-[calc(6rem+var(--admob-banner-offset,0px))]">
      <CleanLogoTopBar isOnline={isOnline} showHeaderBanner />

      {!isOnline && <OfflineStatusBanner cachedCount={allArticles.length} />}

      <main className="px-4 pt-4">
        <div className="rounded-2xl border border-slate-200/80 dark:border-[#233B59] bg-white dark:bg-[#0F2138] p-4 shadow-xs">
          <div>
            <h1 className="text-base font-bold text-slate-900 dark:text-white leading-snug">
              Tersimpan &amp; Cache Offline
            </h1>
            <p className="text-xs text-slate-500 dark:text-slate-400 mt-1 tabular-nums leading-relaxed">
              {allArticles.length} artikel siap dibaca tanpa sinyal • {bookmarkedArticles.length}{' '}
              ditandai penting
            </p>
          </div>

          <div className="grid grid-cols-2 gap-3 mt-4">
            <button
              type="button"
              onClick={onSyncOffline}
              disabled={isRefreshing}
              className="min-h-[48px] px-3 py-2 rounded-xl bg-[#003366] hover:bg-[#002850] disabled:opacity-60 text-white text-xs font-semibold flex items-center justify-center gap-2 transition-colors whitespace-nowrap cursor-pointer"
            >
              <CloudDownload className={`w-4 h-4 shrink-0 ${isRefreshing ? 'animate-pulse' : ''}`} />
              <span>{isRefreshing ? 'Menyinkronkan...' : 'Sinkronkan'}</span>
            </button>

            <button
              type="button"
              onClick={onClearNonBookmarkedCache}
              className="min-h-[48px] px-3 py-2 rounded-xl border border-slate-200 dark:border-[#233B59] bg-white dark:bg-[#162D4C] text-slate-800 dark:text-slate-100 hover:bg-slate-50 dark:hover:bg-[#1B355A] text-xs font-semibold flex items-center justify-center gap-2 transition-colors cursor-pointer"
            >
              <Trash2 className="w-4 h-4 shrink-0" />
              <span>Bersihkan Cache</span>
            </button>
          </div>
        </div>

        {/* Native 2-Tab Segmented Bar */}
        <div className="mt-5 grid grid-cols-2 border-b border-slate-200 dark:border-[#233B59] rounded-t-xl overflow-hidden">
          <button
            type="button"
            onClick={() => setSelectedTab('bookmarked')}
            className={`relative min-h-[48px] py-3 text-xs transition-colors cursor-pointer tabular-nums flex items-center justify-center ${
              selectedTab === 'bookmarked'
                ? 'bg-white dark:bg-[#0F2138] text-[#0F172A] dark:text-white font-bold'
                : 'bg-slate-100/80 dark:bg-[#0B172B] text-slate-500 dark:text-slate-400 font-semibold hover:text-slate-800 dark:hover:text-slate-200'
            }`}
          >
            <span>Ditandai ({bookmarkedArticles.length})</span>
            {selectedTab === 'bookmarked' && (
              <span className="absolute bottom-0 left-1/2 -translate-x-1/2 w-20 h-[3px] rounded-full bg-[#003366] dark:bg-[#00C9A7]" />
            )}
          </button>

          <button
            type="button"
            onClick={() => setSelectedTab('cached')}
            className={`relative min-h-[48px] py-3 text-xs transition-colors cursor-pointer tabular-nums flex items-center justify-center ${
              selectedTab === 'cached'
                ? 'bg-white dark:bg-[#0F2138] text-[#0F172A] dark:text-white font-bold'
                : 'bg-slate-100/80 dark:bg-[#0B172B] text-slate-500 dark:text-slate-400 font-semibold hover:text-slate-800 dark:hover:text-slate-200'
            }`}
          >
            <span>Semua Cache ({allArticles.length})</span>
            {selectedTab === 'cached' && (
              <span className="absolute bottom-0 left-1/2 -translate-x-1/2 w-20 h-[3px] rounded-full bg-[#003366] dark:bg-[#00C9A7]" />
            )}
          </button>
        </div>

        {displayList.length === 0 ? (
          <div className="flex flex-col items-center justify-center text-center px-6 py-20">
            <div className="relative mb-4">
              <Bookmark className="w-12 h-12 text-slate-500 dark:text-slate-400" />
            </div>
            <p className="text-sm text-slate-500 dark:text-slate-400 max-w-xs leading-relaxed">
              Belum ada artikel yang ditandai. Ketuk ikon Simpan pada berita mana saja untuk
              menyimpan permanen.
            </p>
          </div>
        ) : (
          <div className="mt-4 grid grid-cols-1 gap-4">
            {displayList.map((article) => (
              <NewsArticleCard
                key={article.id}
                article={article}
                onClick={() => onOpenArticle(article)}
                onToggleBookmark={() => onToggleBookmark(article)}
              />
            ))}
          </div>
        )}
      </main>
    </div>
  );
}
