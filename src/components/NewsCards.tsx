import { useEffect, useState } from 'react';
import { Capacitor } from '@capacitor/core';
import { ArrowUp, Bookmark, Clock, Lock, Waves, WifiOff } from 'lucide-react';
import { Article } from '../types/news';

export function EditorialImage({
  src,
  alt,
  className = '',
  iconSize = 'w-8 h-8',
}: {
  src: string;
  alt: string;
  className?: string;
  iconSize?: string;
}) {
  const [stage, setStage] = useState<0 | 1 | 2>(0);

  useEffect(() => {
    setStage(0);
  }, [src]);

  const canProxy =
    !Capacitor.isNativePlatform() &&
    (src.startsWith('https://www.samuderakepri.co.id/') ||
      src.startsWith('https://samuderakepri.co.id/'));

  const effectiveSrc =
    stage === 0 ? src : stage === 1 && canProxy ? `/api/media?url=${encodeURIComponent(src)}` : '';

  if (!effectiveSrc || stage >= 2) {
    return (
      <div
        className={`w-full h-full bg-gradient-to-br from-[#003366] via-[#0B3B6E] to-[#0F172A] flex flex-col items-center justify-center p-3 text-center ${className}`}
      >
        <Waves className={`${iconSize} text-[#00C9A7] opacity-90`} />
      </div>
    );
  }

  return (
    <img
      src={effectiveSrc}
      alt={alt}
      referrerPolicy="no-referrer"
      onError={() => setStage((prev) => (prev === 0 && canProxy ? 1 : 2))}
      className={className}
      loading="lazy"
    />
  );
}

export function OfflineStatusBanner({ cachedCount }: { cachedCount: number }) {
  return (
    <div className="w-full bg-[#1E293B] text-slate-100 px-4 py-2 text-xs flex items-center justify-center gap-2 border-b border-slate-700">
      <WifiOff className="w-4 h-4 text-[#F6C90E] shrink-0" />
      <span className="tabular-nums leading-snug">
        Mode Offline — Menampilkan {cachedCount} berita dari cache lokal.
      </span>
    </div>
  );
}

export function HeroHeadlineCard({
  article,
  onClick,
}: {
  article: Article;
  onClick: () => void;
}) {
  return (
    <article
      onClick={onClick}
      className="relative rounded-2xl overflow-hidden min-h-[248px] w-full cursor-pointer group bg-[#0F172A] shadow-sm"
    >
      <EditorialImage
        src={article.imageUrl}
        alt={article.title}
        className="absolute inset-0 w-full h-full object-cover group-hover:scale-[1.03] transition-transform duration-500"
        iconSize="w-12 h-12"
      />

      <div className="absolute inset-0 bg-gradient-to-t from-black/92 via-black/50 to-black/15" />

      <div className="relative z-10 min-h-[248px] flex flex-col justify-end p-4">
        <div className="flex flex-wrap items-center gap-2 mb-2.5">
          <span
            className={`px-2.5 py-1 rounded-md text-[10px] font-extrabold uppercase tracking-wide ${
              article.isInvestigative
                ? 'bg-[#C81E1E] text-white'
                : 'bg-[#0B3B6E]/95 text-white'
            }`}
          >
            {article.category}
          </span>
          <span className="px-2.5 py-1 rounded-md bg-black/55 backdrop-blur-xs text-white text-[10px] font-semibold">
            {article.region}
          </span>
          {article.isExclusive && (
            <span className="inline-flex items-center gap-1 px-2.5 py-1 rounded-md bg-[#C81E1E]/95 text-white text-[10px] font-bold">
              <Lock className="w-3 h-3" /> Eksklusif
            </span>
          )}
        </div>

        <h1 className="font-serif font-bold text-white text-lg leading-snug line-clamp-3 group-hover:text-blue-100 transition-colors">
          {article.title}
        </h1>

        <div className="flex flex-wrap items-center gap-x-2 gap-y-1 text-xs text-slate-200 mt-2.5 tabular-nums">
          <Clock className="w-3.5 h-3.5 text-slate-300 shrink-0" />
          <span>{article.publishedLabel}</span>
          <span aria-hidden="true">•</span>
          <span>{article.readTimeMinutes} Menit Baca</span>
        </div>
      </div>
    </article>
  );
}

export function RubricSectionHeader({ title }: { title: string }) {
  return (
    <div className="flex items-center gap-3 my-4">
      <div className="h-px flex-1 bg-slate-200 dark:bg-[#233B59]" />
      <h2 className="px-5 py-2 rounded-full bg-[#C81E1E] text-white text-[11px] font-extrabold uppercase tracking-wider shadow-xs whitespace-nowrap">
        {title}
      </h2>
      <div className="h-px flex-1 bg-slate-200 dark:bg-[#233B59]" />
    </div>
  );
}

export function NewsArticleCard({
  article,
  onClick,
  onToggleBookmark,
}: {
  article: Article;
  onClick: () => void;
  onToggleBookmark: () => void;
}) {
  return (
    <article
      onClick={onClick}
      className="rounded-2xl border border-slate-200/80 dark:border-[#233B59] bg-white dark:bg-[#0F2138] p-3.5 shadow-xs hover:shadow-md flex flex-col justify-between transition-shadow cursor-pointer group"
    >
      <div>
        <div className="aspect-[16/10] w-full rounded-xl overflow-hidden bg-slate-100 dark:bg-[#162D4C]">
          <EditorialImage
            src={article.imageUrl}
            alt={article.title}
            className="w-full h-full object-cover group-hover:scale-[1.03] transition-transform duration-300"
          />
        </div>

        <div className="pt-3 flex items-start justify-between gap-2">
          <div className="flex flex-wrap items-center gap-x-2 gap-y-1 min-w-0 flex-1 pt-0.5">
            <span
              className={`px-2.5 py-1 rounded-md text-[10px] font-extrabold uppercase tracking-wide ${
                article.isInvestigative
                  ? 'bg-[#FEE2E2] dark:bg-[#451A24] text-[#C81E1E] dark:text-[#FCA5A5]'
                  : 'bg-[#EBF2FA] dark:bg-[#162D4C] text-[#003366] dark:text-[#00C9A7]'
              }`}
            >
              {article.category}
            </span>
            <span className="text-xs text-slate-600 dark:text-slate-300 tabular-nums leading-snug">
              {article.region} • {article.publishedLabel}
            </span>
          </div>

          <button
            type="button"
            onClick={(e) => {
              e.stopPropagation();
              onToggleBookmark();
            }}
            aria-label={article.isBookmarked ? 'Hapus dari tersimpan' : 'Simpan artikel'}
            className="min-h-[40px] min-w-[40px] -mr-1.5 -mt-0.5 flex items-center justify-center rounded-full hover:bg-slate-100 dark:hover:bg-[#162D4C] transition-colors cursor-pointer shrink-0"
          >
            <Bookmark
              className={`w-4 h-4 ${
                article.isBookmarked
                  ? 'fill-[#003366] text-[#003366] dark:fill-[#00C9A7] dark:text-[#00C9A7]'
                  : 'text-slate-600 dark:text-slate-300'
              }`}
            />
          </button>
        </div>

        <h3 className="font-serif font-bold text-[15px] leading-snug text-slate-900 dark:text-slate-100 line-clamp-3 mt-2 group-hover:text-[#003366] dark:group-hover:text-[#00C9A7] transition-colors">
          {article.title}
        </h3>

        <p className="text-xs text-slate-600 dark:text-slate-300 line-clamp-3 mt-1.5 leading-relaxed">
          {article.excerpt}
        </p>
      </div>
    </article>
  );
}

export function ScrollToTopFab({ onClick }: { onClick: () => void }) {
  return (
    <button
      type="button"
      onClick={onClick}
      aria-label="Kembali ke atas"
      className="fixed bottom-[calc(5rem+var(--admob-banner-offset,0px))] right-4 min-[460px]:right-[calc(50%-204px)] z-40 w-12 h-12 rounded-full bg-[#C81E1E] text-white shadow-lg flex items-center justify-center hover:bg-[#991B1B] transition-transform active:scale-95 cursor-pointer"
    >
      <ArrowUp className="w-5 h-5" />
    </button>
  );
}
