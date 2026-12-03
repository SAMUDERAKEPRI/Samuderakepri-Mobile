import { useEffect, useState } from 'react';
import { AlertTriangle, ArrowRight, Bookmark, Lock, MessageCircle } from 'lucide-react';
import { EditorialImage, OfflineStatusBanner, ScrollToTopFab } from '../components/NewsCards';
import { CleanLogoTopBar } from '../components/TopBar';
import { Article } from '../types/news';

interface GelarFaktaScreenProps {
  investigativeArticles: Article[];
  allArticlesCount: number;
  isOnline: boolean;
  onOpenArticle: (article: Article) => void;
  onToggleBookmark: (article: Article) => void;
  onSendTipWhatsApp: () => void;
}

export function GelarFaktaScreen({
  investigativeArticles,
  allArticlesCount,
  isOnline,
  onOpenArticle,
  onToggleBookmark,
  onSendTipWhatsApp,
}: GelarFaktaScreenProps) {
  const [showScrollTop, setShowScrollTop] = useState(false);

  useEffect(() => {
    const onScroll = () => setShowScrollTop(window.scrollY > 360);
    window.addEventListener('scroll', onScroll, { passive: true });
    return () => window.removeEventListener('scroll', onScroll);
  }, []);

  const spotlight = investigativeArticles[0] ?? null;
  const secondary = spotlight ? investigativeArticles.slice(1) : [];

  return (
    <div className="min-h-full bg-[#0B1324] text-white pb-[calc(6rem+var(--admob-banner-offset,0px))]">
      <CleanLogoTopBar darkStyle isOnline={isOnline} showHeaderBanner />

      {!isOnline && <OfflineStatusBanner cachedCount={allArticlesCount} />}

      <main className="px-4 pt-4">
        <div className="mb-4">
          <h1 className="font-serif text-lg font-bold uppercase tracking-wide text-white leading-snug">
            INVESTIGASI • GELAR FAKTA
          </h1>
          <p className="text-xs text-slate-300 mt-1.5 leading-relaxed">
            Telaah dokumen publik, liputan hukum, dan laporan investigasi mendalam Kepulauan Riau.
          </p>
        </div>

        {/* Spotlight Investigative Hero */}
        {spotlight && (
          <article
            onClick={() => onOpenArticle(spotlight)}
            className="relative rounded-2xl overflow-hidden min-h-[228px] w-full cursor-pointer group bg-[#162033] mb-6"
          >
            <EditorialImage
              src={spotlight.imageUrl}
              alt={spotlight.title}
              className="absolute inset-0 w-full h-full object-cover group-hover:scale-[1.03] transition-transform duration-500"
              iconSize="w-12 h-12"
            />
            <div className="absolute inset-0 bg-gradient-to-t from-[#0B1324] via-[#0B1324]/70 to-black/20" />

            <div className="relative z-10 min-h-[228px] flex flex-col justify-end p-4">
              <div className="flex flex-wrap items-center gap-2 text-[11px] font-extrabold uppercase tracking-wider text-[#FACC15] mb-1.5">
                <span>{spotlight.region.toUpperCase()}, SAMUDERAKEPRI</span>
                {spotlight.isExclusive && (
                  <span className="inline-flex items-center gap-1 text-[#FCA5A5]">
                    · <Lock className="w-3 h-3" /> EKSKLUSIF
                  </span>
                )}
              </div>

              <h2 className="font-serif font-bold text-white text-base leading-snug line-clamp-3">
                {spotlight.title}
              </h2>

              <div className="inline-flex items-center gap-1.5 text-xs font-semibold text-white mt-2.5">
                <span>Baca Selengkapnya</span>
                <ArrowRight className="w-4 h-4" />
              </div>
            </div>
          </article>
        )}

        {/* Section Header: GELAR FAKTA TERBARU */}
        <div className="flex items-center gap-2.5 pb-2.5 border-b-2 border-[#DC2626] mb-4">
          <AlertTriangle className="w-5 h-5 text-[#DC2626] shrink-0" />
          <h2 className="text-sm font-bold uppercase tracking-wider text-white">
            GELAR FAKTA TERBARU
          </h2>
        </div>

        {/* Compact Horizontal Dark List Cards */}
        <div className="grid grid-cols-1 gap-3">
          {secondary.map((article) => (
            <article
              key={article.id}
              onClick={() => onOpenArticle(article)}
              className="rounded-2xl bg-[#162033] border border-[#23324D] p-3 flex items-start gap-3 hover:bg-[#1B2840] transition-colors cursor-pointer group"
            >
              <div className="w-20 h-20 rounded-xl overflow-hidden bg-[#1F2D45] shrink-0">
                <EditorialImage
                  src={article.imageUrl}
                  alt={article.title}
                  className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-300"
                  iconSize="w-7 h-7"
                />
              </div>

              <div className="flex-1 min-w-0">
                <div className="flex items-center gap-1.5 mb-1.5">
                  <span className="bg-[#451A24] text-[#FCA5A5] text-[10px] font-extrabold uppercase tracking-wider px-2 py-0.5 rounded">
                    GELAR FAKTA
                  </span>
                  {article.isExclusive && (
                    <span className="inline-flex items-center gap-0.5 text-[10px] font-bold text-[#FACC15]">
                      <Lock className="w-3 h-3" />
                    </span>
                  )}
                </div>

                <h3 className="font-serif text-sm font-bold text-white leading-snug line-clamp-3">
                  {article.title}
                </h3>

                <div className="text-xs text-slate-300 mt-1.5 tabular-nums leading-snug">
                  {article.publishedLabel} • {article.region}
                </div>
              </div>

              <button
                type="button"
                onClick={(e) => {
                  e.stopPropagation();
                  onToggleBookmark(article);
                }}
                aria-label={article.isBookmarked ? 'Hapus dari tersimpan' : 'Simpan artikel'}
                className="min-h-[44px] min-w-[44px] flex items-center justify-center rounded-full hover:bg-white/10 transition-colors cursor-pointer shrink-0"
              >
                <Bookmark
                  className={`w-5 h-5 ${
                    article.isBookmarked
                      ? 'fill-[#FACC15] text-[#FACC15]'
                      : 'text-slate-300'
                  }`}
                />
              </button>
            </article>
          ))}
        </div>

        {/* Kanal Pengaduan Publik Redaksi */}
        <section className="mt-6 rounded-2xl bg-[#162033] border border-[#23324D] p-4 space-y-3.5">
          <div>
            <span className="text-[11px] font-bold uppercase tracking-wider text-[#00C9A7]">
              Kanal Pengaduan Publik
            </span>
            <h3 className="font-serif text-base font-bold text-white mt-1 leading-snug">
              Kirim Dokumen Publik atau Hak Jawab ke Meja Redaksi
            </h3>
            <p className="text-xs text-slate-300 mt-1.5 leading-relaxed">
              Sampaikan temuan layanan publik atau dokumen resmi di wilayah Kepulauan Riau
              langsung kepada tim redaksi Samudera Kepri.
            </p>
          </div>
          <button
            type="button"
            onClick={onSendTipWhatsApp}
            className="w-full min-h-[48px] px-4 py-3 rounded-xl bg-[#00AA5B] hover:bg-[#00944F] text-white text-xs font-bold flex items-center justify-center gap-2 transition-colors whitespace-nowrap cursor-pointer"
          >
            <MessageCircle className="w-4 h-4 shrink-0" />
            <span>Kirim via WhatsApp</span>
          </button>
        </section>
      </main>

      {showScrollTop && (
        <ScrollToTopFab onClick={() => window.scrollTo({ top: 0, behavior: 'smooth' })} />
      )}
    </div>
  );
}
