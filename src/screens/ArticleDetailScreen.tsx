import React, { useEffect, useState } from 'react';
import {
  ArrowLeft,
  Bookmark,
  Globe,
  Lock,
  MessageCircle,
  Share2,
  ShieldCheck,
  Wallet,
} from 'lucide-react';
import { AdMobSlot } from '../components/AdMobSlot';
import { EditorialImage } from '../components/NewsCards';
import { Article, buildWhatsAppUrl } from '../types/news';

interface ArticleDetailScreenProps {
  article: Article | null;
  isOnline: boolean;
  fontSizeScale: number;
  hasGelarFaktaAccess: boolean;
  onBack: () => void;
  onToggleBookmark: (article: Article) => void;
  onShare: (article: Article) => void;
  onOpenInWebView: (url: string) => void;
  onOpenWhatsApp: (url: string) => void;
  onUnlockExclusiveAccess: () => void;
}

export function ArticleDetailScreen({
  article,
  isOnline,
  fontSizeScale,
  hasGelarFaktaAccess,
  onBack,
  onToggleBookmark,
  onShare,
  onOpenInWebView,
  onOpenWhatsApp,
  onUnlockExclusiveAccess,
}: ArticleDetailScreenProps) {
  const [accessMethod, setAccessMethod] = useState<string | null>(null);
  const [scrollProgress, setScrollProgress] = useState(0);

  useEffect(() => {
    const onScroll = () => {
      const total = document.documentElement.scrollHeight - window.innerHeight;
      if (total <= 0) {
        setScrollProgress(0);
        return;
      }
      setScrollProgress(Math.min(100, Math.max(0, (window.scrollY / total) * 100)));
    };
    window.addEventListener('scroll', onScroll, { passive: true });
    return () => window.removeEventListener('scroll', onScroll);
  }, []);

  if (!article) {
    return (
      <div className="min-h-screen flex flex-col items-center justify-center p-6 text-center">
        <p className="text-sm font-medium mb-4">Artikel tidak ditemukan di cache lokal.</p>
        <button
          type="button"
          onClick={onBack}
          className="min-h-[44px] px-5 py-2 rounded-xl bg-[#003366] text-white text-xs font-bold cursor-pointer"
        >
          Kembali
        </button>
      </div>
    );
  }

  const isLocked = article.isExclusive && !hasGelarFaktaAccess;
  const paragraphs = article.content.split(/\n\n+/).filter((p) => p.trim().length > 0);
  const visibleParagraphs = isLocked && paragraphs.length > 2 ? paragraphs.slice(0, 2) : paragraphs;

  const waResponseUrl = buildWhatsAppUrl(
    `Halo Redaksi Samudera Kepri, saya menanggapi berita: ${article.title}`,
  );
  const waExclusiveUrl = buildWhatsAppUrl(
    `Halo Redaksi Samudera Kepri, saya ingin membuka akses laporan investigasi eksklusif senilai Rp 2.000.000 untuk berita: ${article.title}`,
  );

  return (
    <div className="min-h-screen pb-16">
      <header className="sticky top-0 z-30 border-b border-slate-200 dark:border-[#233B59] bg-white/95 dark:bg-[#0F2138]/95 backdrop-blur-md">
        <div className="px-3 h-14 flex items-center justify-between">
          <div className="flex items-center gap-2.5">
            <button
              type="button"
              onClick={onBack}
              aria-label="Kembali"
              className="min-h-[44px] min-w-[44px] flex items-center justify-center rounded-full hover:bg-slate-100 dark:hover:bg-[#162D4C] cursor-pointer"
            >
              <ArrowLeft className="w-5 h-5" />
            </button>
            <img
              src="/assets/aistudio/icon_fc973a05.png"
              alt="Logo Samudera Kepri"
              referrerPolicy="no-referrer"
              className="w-8 h-8 rounded-lg object-cover"
            />
            <span className="font-serif font-bold text-sm text-[#003366] dark:text-[#00C9A7]">
              SAMUDERA KEPRI
            </span>
          </div>

          <div className="flex items-center gap-1">
            <button
              type="button"
              onClick={() => onToggleBookmark(article)}
              aria-label={article.isBookmarked ? 'Hapus dari tersimpan' : 'Simpan artikel'}
              className="min-h-[44px] min-w-[44px] flex items-center justify-center rounded-full hover:bg-slate-100 dark:hover:bg-[#162D4C] cursor-pointer"
            >
              <Bookmark
                className={`w-5 h-5 ${
                  article.isBookmarked ? 'fill-[#00A896] text-[#00A896]' : ''
                }`}
              />
            </button>
            <button
              type="button"
              onClick={() => onShare(article)}
              aria-label="Bagikan Berita"
              className="min-h-[44px] min-w-[44px] flex items-center justify-center rounded-full hover:bg-slate-100 dark:hover:bg-[#162D4C] cursor-pointer"
            >
              <Share2 className="w-5 h-5" />
            </button>
          </div>
        </div>
        <div className="w-full h-0.5 bg-slate-200 dark:bg-[#233B59]">
          <div
            className="h-full bg-[#00A896] transition-transform duration-150 origin-left"
            style={{ transform: `scaleX(${scrollProgress / 100})` }}
          />
        </div>
      </header>

      <main className="px-4 pt-5">
        <div className="flex flex-wrap items-center gap-x-2 gap-y-1 text-xs font-semibold mb-3 tabular-nums">
          <span
            className={
              article.isInvestigative
                ? 'text-[#C81E1E] dark:text-[#FCA5A5] uppercase'
                : 'text-[#003366] dark:text-[#00C9A7] uppercase'
            }
          >
            {article.category}
          </span>
          <span aria-hidden="true" className="text-slate-400">
            ·
          </span>
          <span className="text-slate-600 dark:text-slate-400">{article.region}</span>
          {article.isExclusive && (
            <>
              <span aria-hidden="true" className="text-slate-400">
                ·
              </span>
              <span className="inline-flex items-center gap-1 text-[#C81E1E] dark:text-[#FCA5A5]">
                <Lock className="w-3 h-3" /> Eksklusif
              </span>
            </>
          )}
        </div>

        <h1 className="font-serif font-bold text-xl leading-snug text-slate-900 dark:text-white mb-4">
          {article.title}
        </h1>

        <div className="flex items-center justify-between text-xs pb-4 mb-6 border-b border-slate-200 dark:border-[#233B59] text-slate-600 dark:text-slate-400 tabular-nums">
          <div>
            <div className="font-bold text-sm text-[#003366] dark:text-[#00C9A7]">
              {article.author}
            </div>
            <div className="mt-0.5">
              {article.publishedLabel} · {article.readTimeMinutes} menit baca
            </div>
          </div>
        </div>

        <figure className="mb-6">
          <div className="rounded-2xl overflow-hidden aspect-[16/9] w-full bg-slate-100 dark:bg-[#162D4C]">
            <EditorialImage
              src={article.imageUrl}
              alt={article.title}
              className="w-full h-full object-cover"
              iconSize="w-12 h-12"
            />
          </div>
          <figcaption className="text-xs font-serif italic text-slate-500 dark:text-slate-400 mt-2">
            Ilustrasi liputan — {article.region}, {article.author}.
          </figcaption>
        </figure>

        <article className="space-y-5 font-serif text-slate-800 dark:text-slate-200">
          {visibleParagraphs.map((paragraph, idx) => {
            const faded = isLocked && idx === visibleParagraphs.length - 1;
            const isFirst = idx === 0;
            return (
              <p
                key={idx}
                style={{
                  fontSize: `${16 * fontSizeScale}px`,
                  lineHeight: `${28 * fontSizeScale}px`,
                }}
                className={`${faded ? 'opacity-45' : ''} ${
                  isFirst
                    ? 'first-letter:text-5xl first-letter:font-serif first-letter:font-bold first-letter:float-left first-letter:mr-3 first-letter:mt-1 first-letter:text-[#003366] dark:first-letter:text-[#00C9A7]'
                    : ''
                }`}
              >
                {paragraph}
              </p>
            );
          })}
        </article>

        {isLocked && (
          <div className="mt-7 rounded-2xl bg-[#0F172A] text-white p-6 shadow-lg border border-[#233B59]">
            <div className="text-[11px] font-bold uppercase tracking-wider text-[#FCA5A5] flex items-center gap-1.5">
              <Lock className="w-3.5 h-3.5" />
              <span>Konten Eksklusif Bedah Gelar Fakta</span>
            </div>

            <h2 className="font-serif text-xl font-bold mt-2">Buka Kunci Laporan Lengkap</h2>
            <p className="text-xs sm:text-sm text-slate-300 mt-1.5 leading-relaxed">
              Laporan investigasi, dokumen audit, dan lampiran data forensik ini disusun khusus oleh
              Tim Bedah Gelar Fakta Samudera Kepri.
            </p>

            <div className="mt-5 space-y-2.5">
              <button
                type="button"
                onClick={() => onOpenWhatsApp(waExclusiveUrl)}
                className="w-full min-h-[48px] py-3 px-4 rounded-xl bg-[#00AA5B] hover:bg-[#00944F] text-white text-sm font-bold flex items-center justify-center gap-2 transition-colors cursor-pointer"
              >
                <MessageCircle className="w-4 h-4 shrink-0" />
                <span>Buka Kunci via WhatsApp (Rp 2.000.000)</span>
              </button>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5">
                <button
                  type="button"
                  onClick={() => setAccessMethod('GoPay / Dukungan Redaksi')}
                  className="min-h-[44px] py-2.5 px-4 rounded-xl bg-[#162D4C] hover:bg-[#1E3B61] text-white text-xs font-bold flex items-center justify-center gap-2 transition-colors border border-[#233B59] cursor-pointer"
                >
                  <Wallet className="w-4 h-4 text-[#00C9A7] shrink-0" />
                  <span>Dukung via GoPay</span>
                </button>

                <button
                  type="button"
                  onClick={() => setAccessMethod('Verifikasi NFT Pass Samudera Kepri')}
                  className="min-h-[44px] py-2.5 px-4 rounded-xl bg-[#162D4C] hover:bg-[#1E3B61] text-white text-xs font-bold flex items-center justify-center gap-2 transition-colors border border-[#233B59] cursor-pointer"
                >
                  <ShieldCheck className="w-4 h-4 text-[#F6C90E] shrink-0" />
                  <span>Verifikasi NFT Pass</span>
                </button>
              </div>
            </div>
          </div>
        )}

        <div className="grid grid-cols-2 gap-3 mt-8 pt-6 border-t border-slate-200 dark:border-[#233B59]">
          <button
            type="button"
            onClick={() => onOpenInWebView(article.articleUrl)}
            className="min-h-[48px] px-4 py-3 rounded-xl border border-slate-200 dark:border-[#233B59] text-slate-900 dark:text-slate-100 hover:bg-slate-50 dark:hover:bg-[#162D4C] text-xs sm:text-sm font-bold flex items-center justify-center gap-2 transition-colors cursor-pointer"
          >
            <Globe className="w-4 h-4 shrink-0" />
            <span>Baca Web Asli</span>
          </button>

          <button
            type="button"
            onClick={() => onOpenWhatsApp(waResponseUrl)}
            className="min-h-[48px] px-4 py-3 rounded-xl bg-[#00AA5B] hover:bg-[#00944F] text-white text-xs sm:text-sm font-bold flex items-center justify-center gap-2 transition-colors cursor-pointer"
          >
            <MessageCircle className="w-4 h-4 shrink-0" />
            <span>Tanggapi (WhatsApp)</span>
          </button>
        </div>

        <AdMobSlot slotKey="bannerBawahPostingan" isOnline={isOnline} className="mt-6" />
      </main>

      {accessMethod && (
        <div className="fixed inset-0 z-50 bg-black/60 flex items-center justify-center p-4">
          <div className="w-full max-w-md rounded-2xl border border-slate-200 dark:border-[#233B59] bg-white dark:bg-[#0F2138] text-slate-900 dark:text-slate-100 p-5 shadow-xl">
            <h2 className="text-base font-bold mb-2">Akses Laporan Gelar Fakta</h2>
            <p className="text-xs sm:text-sm leading-relaxed mb-5 text-slate-600 dark:text-slate-300">
              Metode dipilih: <strong>{accessMethod}</strong>.
              <br />
              <br />
              Aktifkan Akses Penuh pada perangkat ini atau hubungi Redaksi Samudera Kepri via
              WhatsApp untuk aktivasi keanggotaan resmi.
            </p>
            <div className="flex items-center justify-end gap-2">
              <button
                type="button"
                onClick={() => {
                  const m = accessMethod;
                  setAccessMethod(null);
                  onOpenWhatsApp(
                    buildWhatsAppUrl(
                      `Halo Redaksi, saya ingin aktivasi akses Gelar Fakta via ${m}`,
                    ),
                  );
                }}
                className="min-h-[44px] px-4 py-2 rounded-xl text-xs font-bold text-[#00A896] hover:bg-slate-100 dark:hover:bg-[#162D4C] cursor-pointer"
              >
                Hubungi Redaksi
              </button>
              <button
                type="button"
                onClick={() => {
                  onUnlockExclusiveAccess();
                  setAccessMethod(null);
                }}
                className="min-h-[44px] px-4 py-2 rounded-xl bg-[#003366] text-white text-xs font-bold cursor-pointer"
              >
                Aktifkan Akses
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
