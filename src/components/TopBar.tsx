import React, { useMemo } from 'react';
import { Search, X } from 'lucide-react';
import { AdMobSlot } from './AdMobSlot';

interface CleanLogoTopBarProps {
  darkStyle?: boolean;
  isOnline?: boolean;
  showHeaderBanner?: boolean;
  actions?: React.ReactNode;
  bottomContent?: React.ReactNode;
}

export function CleanLogoTopBar({
  darkStyle = false,
  isOnline = true,
  showHeaderBanner = false,
  actions,
  bottomContent,
}: CleanLogoTopBarProps) {
  const todayDateLabel = useMemo(() => {
    return new Intl.DateTimeFormat('id-ID', {
      weekday: 'long',
      day: 'numeric',
      month: 'long',
      year: 'numeric',
    }).format(new Date());
  }, []);

  const dateStripClass = darkStyle
    ? 'bg-[#0B1324] text-slate-400 border-b border-white/5'
    : 'bg-[#F4F7FA] dark:bg-[#0B1324] text-slate-500 dark:text-slate-400 border-b border-slate-200/70 dark:border-[#233B59]';

  const headerClass = darkStyle
    ? 'bg-[#0B1324]/95 text-white border-b border-[#1A263D]'
    : 'bg-white/95 dark:bg-[#0F2138]/95 text-[#0F172A] dark:text-[#F1F5F9] border-b border-slate-200/80 dark:border-[#233B59]';

  return (
    <header className="w-full sticky top-0 z-30 backdrop-blur-md">
      {/* Native Top Date Strip */}
      <div className={`w-full ${dateStripClass}`}>
        <div className="px-4 py-1.5 flex items-center text-[11px] font-medium">
          <span className="capitalize tabular-nums">{todayDateLabel}</span>
        </div>
      </div>

      {/* Mobile Logo, Banner Atas Header & Action Bar */}
      <div className={headerClass}>
        <div className="px-3.5 min-h-[58px] py-1.5 flex items-center justify-between gap-2.5">
          <div className="flex items-center min-w-0 shrink-0">
            <img
              src="/assets/aistudio/icon_fc973a05.png"
              alt="Logo Samudera Kepri"
              referrerPolicy="no-referrer"
              className="w-9 h-9 rounded-xl object-cover shrink-0 shadow-xs"
            />
          </div>

          {showHeaderBanner && (
            <AdMobSlot
              slotKey="bannerAtasHeader"
              variant="header"
              darkStyle={darkStyle}
              isOnline={isOnline}
              className="flex-1 min-w-0"
            />
          )}

          {actions && <div className="flex items-center shrink-0">{actions}</div>}
        </div>

        {bottomContent}
      </div>
    </header>
  );
}

interface MastheadTopBarProps {
  categories: readonly string[];
  selectedCategory: string;
  isSearchActive: boolean;
  searchQuery: string;
  isOnline?: boolean;
  onToggleSearch: () => void;
  onSelectCategory: (category: string) => void;
  onSearchQueryChange: (query: string) => void;
}

export function MastheadTopBar({
  categories,
  selectedCategory,
  isSearchActive,
  searchQuery,
  isOnline = true,
  onToggleSearch,
  onSelectCategory,
  onSearchQueryChange,
}: MastheadTopBarProps) {
  const iconBtnClass =
    'min-h-[44px] min-w-[44px] flex items-center justify-center rounded-full hover:bg-slate-100 dark:hover:bg-[#162D4C] text-[#003366] dark:text-[#00C9A7] transition-colors cursor-pointer';

  return (
    <>
      <CleanLogoTopBar
        isOnline={isOnline}
        showHeaderBanner
        actions={
          <button
            type="button"
            onClick={onToggleSearch}
            title={isSearchActive ? 'Tutup Pencarian' : 'Cari Berita'}
            aria-label={isSearchActive ? 'Tutup Pencarian' : 'Cari Berita'}
            className={iconBtnClass}
          >
            {isSearchActive ? <X className="w-5 h-5" /> : <Search className="w-5 h-5" />}
          </button>
        }
        bottomContent={
          (isSearchActive || searchQuery.length > 0) && (
            <div className="px-4 pb-3 pt-1">
              <div className="flex items-center gap-2 px-3.5 py-2 rounded-xl border bg-slate-50 dark:bg-[#162D4C]/60 border-slate-200 dark:border-[#233B59] text-slate-900 dark:text-white">
                <Search className="w-4 h-4 text-[#00A896] shrink-0" />
                <input
                  type="text"
                  value={searchQuery}
                  onChange={(e) => onSearchQueryChange(e.target.value)}
                  placeholder="Cari berita Kepri, Gelar Fakta, hukum, maritim..."
                  autoFocus
                  className="w-full bg-transparent text-sm outline-none placeholder:text-slate-500"
                />
                {searchQuery.length > 0 && (
                  <button
                    type="button"
                    onClick={() => onSearchQueryChange('')}
                    aria-label="Hapus pencarian"
                    className="p-1.5 rounded-full hover:bg-black/10 dark:hover:bg-white/10 cursor-pointer"
                  >
                    <X className="w-4 h-4" />
                  </button>
                )}
              </div>
            </div>
          )
        }
      />

      {/* Native Dark Navy Category Bar */}
      <div className="w-full bg-[#0D192B] text-white border-b border-[#1B2B44]">
        <nav
          aria-label="Kategori Berita"
          className="px-3 py-2.5 flex items-center gap-2 overflow-x-auto scrollbar-hide"
        >
          {categories.map((category) => {
            const selected = category === selectedCategory;
            const isInvestigasi = category === 'Investigasi';
            return (
              <button
                key={category}
                type="button"
                onClick={() => onSelectCategory(category)}
                className={`shrink-0 min-h-[38px] px-3.5 py-1.5 rounded-lg text-xs font-bold uppercase tracking-wide transition-colors whitespace-nowrap flex items-center gap-1.5 cursor-pointer ${
                  selected
                    ? 'bg-[#25364B] text-[#00C9A7]'
                    : 'text-slate-100 hover:bg-white/10'
                }`}
              >
                <span>{category}</span>
                {isInvestigasi && (
                  <span className="bg-[#C81E1E] text-white text-[9px] font-extrabold px-1.5 py-0.5 rounded leading-none">
                    BARU
                  </span>
                )}
              </button>
            );
          })}
        </nav>
      </div>
    </>
  );
}
