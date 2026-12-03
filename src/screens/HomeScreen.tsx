import React, { useEffect, useState } from 'react';
import { Newspaper } from 'lucide-react';
import { AdMobSlot } from '../components/AdMobSlot';
import {
  HeroHeadlineCard,
  NewsArticleCard,
  OfflineStatusBanner,
  RubricSectionHeader,
  ScrollToTopFab,
} from '../components/NewsCards';
import { MastheadTopBar } from '../components/TopBar';
import { Article } from '../types/news';

interface HomeScreenProps {
  categories: readonly string[];
  selectedCategory: string;
  searchQuery: string;
  isSearchActive: boolean;
  isRefreshing: boolean;
  isOnline: boolean;
  allArticlesCount: number;
  heroArticle: Article | null;
  filteredArticles: Article[];
  onToggleSearch: () => void;
  onSearchQueryChange: (q: string) => void;
  onSelectCategory: (cat: string) => void;
  onRefresh: () => void;
  onOpenArticle: (article: Article) => void;
  onToggleBookmark: (article: Article) => void;
}

export function HomeScreen({
  categories,
  selectedCategory,
  searchQuery,
  isSearchActive,
  isRefreshing,
  isOnline,
  allArticlesCount,
  heroArticle,
  filteredArticles,
  onToggleSearch,
  onSearchQueryChange,
  onSelectCategory,
  onOpenArticle,
  onToggleBookmark,
}: HomeScreenProps) {
  const [showScrollTop, setShowScrollTop] = useState(false);

  useEffect(() => {
    const onScroll = () => setShowScrollTop(window.scrollY > 360);
    window.addEventListener('scroll', onScroll, { passive: true });
    return () => window.removeEventListener('scroll', onScroll);
  }, []);

  const showFrontPageLayout =
    Boolean(heroArticle) && selectedCategory === 'Beranda' && !searchQuery.trim();

  const rubricHeaderLabel = searchQuery.trim()
    ? `HASIL PENCARIAN: "${searchQuery.trim().toUpperCase()}"`
    : selectedCategory === 'Beranda' || selectedCategory === 'Kabar Terkini'
      ? 'SEMUA ARTIKEL TERBARU'
      : selectedCategory.toUpperCase();

  const nativeFeedInsertIndex =
    filteredArticles.length > 2 ? 1 : filteredArticles.length - 1;

  return (
    <div className="min-h-full pb-[calc(6rem+var(--admob-banner-offset,0px))]">
      <MastheadTopBar
        categories={categories}
        selectedCategory={selectedCategory}
        isSearchActive={isSearchActive}
        searchQuery={searchQuery}
        isOnline={isOnline}
        onToggleSearch={onToggleSearch}
        onSelectCategory={(cat) => {
          onSelectCategory(cat);
          window.scrollTo({ top: 0, behavior: 'smooth' });
        }}
        onSearchQueryChange={onSearchQueryChange}
      />

      {!isOnline && <OfflineStatusBanner cachedCount={allArticlesCount} />}

      <main className="px-4 pt-4">
        {showFrontPageLayout && heroArticle && (
          <section aria-label="Berita Utama" className="mb-3.5">
            <HeroHeadlineCard
              article={heroArticle}
              onClick={() => onOpenArticle(heroArticle)}
            />
          </section>
        )}

        {/* Slot AdMob Banner_Halaman_Depan tepat di antara berita utama dan SEMUA ARTIKEL TERBARU */}
        <AdMobSlot slotKey="bannerHalamanDepan" isOnline={isOnline} className="my-3.5" />

        <RubricSectionHeader title={rubricHeaderLabel} />

        {filteredArticles.length === 0 && !showFrontPageLayout ? (
          <div className="flex flex-col items-center justify-center text-center px-6 py-16">
            <Newspaper
              className={`w-14 h-14 text-[#00A896] opacity-70 mb-3 ${
                isRefreshing ? 'animate-pulse' : ''
              }`}
            />
            <p className="text-sm font-medium text-slate-600 dark:text-slate-300 leading-relaxed">
              {isRefreshing
                ? `Memuat berita ${selectedCategory} dari Samudera Kepri...`
                : searchQuery.trim()
                  ? `Tidak ditemukan berita dengan kata kunci "${searchQuery}".`
                  : `Belum ada berita pada kategori ${selectedCategory}.`}
            </p>
          </div>
        ) : (
          <div className="grid grid-cols-1 gap-4">
            {filteredArticles.map((article, idx) => (
              <React.Fragment key={article.id}>
                <NewsArticleCard
                  article={article}
                  onClick={() => onOpenArticle(article)}
                  onToggleBookmark={() => onToggleBookmark(article)}
                />
                {idx === nativeFeedInsertIndex && (
                  <AdMobSlot slotKey="nativeFeedUtama" isOnline={isOnline} />
                )}
              </React.Fragment>
            ))}
          </div>
        )}

        <p className="text-center text-xs text-slate-500 dark:text-slate-400 py-6 tabular-nums leading-relaxed">
          Menampilkan {allArticlesCount} berita tersimpan di cache lokal untuk akses offline
        </p>
      </main>

      {showScrollTop && (
        <ScrollToTopFab onClick={() => window.scrollTo({ top: 0, behavior: 'smooth' })} />
      )}
    </div>
  );
}
