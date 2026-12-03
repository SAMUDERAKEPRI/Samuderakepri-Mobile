/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

import React, { useCallback, useEffect, useState } from 'react';
import { Capacitor } from '@capacitor/core';
import { SplashScreen } from '@capacitor/splash-screen';
import { BannerAdPosition } from '@capacitor-community/admob';
import { Bookmark, Gavel, Home, User, X } from 'lucide-react';
import { ADMOB_CONFIG } from './config/admobConfig';
import { useSamuderaStore } from './hooks/useSamuderaStore';
import { hideNativeBanner, initAdMob, syncNativeBanner } from './services/admobService';
import { ArticleDetailScreen } from './screens/ArticleDetailScreen';
import { GelarFaktaScreen } from './screens/GelarFaktaScreen';
import { HomeScreen } from './screens/HomeScreen';
import { ProfileScreen } from './screens/ProfileScreen';
import { SavedScreen } from './screens/SavedScreen';
import { WebPortalScreen } from './screens/WebPortalScreen';
import {
  Article,
  CYBER_MEDIA_GUIDELINES_URL,
  EDITORIAL_CONTACT_URL,
  MainTab,
  MOBILE_APP_URL,
  PORTAL_URL,
  PRIVACY_POLICY_URL,
  REDAKSI_WHATSAPP_URL,
  TERMS_OF_SERVICE_URL,
} from './types/news';

function openExternalAnchor(url: string) {
  const link = document.createElement('a');
  link.href = url;
  link.target = '_blank';
  link.rel = 'noopener noreferrer';
  document.body.appendChild(link);
  link.click();
  document.body.removeChild(link);
}

export default function App() {
  const store = useSamuderaStore();
  const [activeTab, setActiveTab] = useState<MainTab>('beranda');
  const [selectedArticleId, setSelectedArticleId] = useState<string | null>(null);
  const [webPortalUrl, setWebPortalUrl] = useState<string | null>(null);
  const [localToast, setLocalToast] = useState<string | null>(null);

  const showToast = useCallback((msg: string) => {
    setLocalToast(msg);
    window.setTimeout(() => setLocalToast(null), 3500);
  }, []);

  useEffect(() => {
    let cancelled = false;
    const isNative = Capacitor.isNativePlatform();

    if (isNative) {
      void initAdMob();
    }

    const hideWebSplash = () => {
      if (cancelled) return;
      const splashEl = document.getElementById('app-splash');
      if (!splashEl || splashEl.classList.contains('is-hiding')) return;
      splashEl.classList.add('is-hiding');
      window.setTimeout(() => {
        splashEl.remove();
      }, 380);
    };

    const nativeTimer = window.setTimeout(() => {
      if (cancelled) return;
      if (isNative) {
        SplashScreen.hide({ fadeOutDuration: 350 }).catch(() => {
          // Abaikan jika splash sudah tersembunyi di WebView
        });
      }
      hideWebSplash();
    }, isNative ? 220 : 650);

    const safetyTimer = window.setTimeout(() => {
      if (isNative) {
        SplashScreen.hide({ fadeOutDuration: 300 }).catch(() => {});
      }
      hideWebSplash();
    }, 2200);

    return () => {
      cancelled = true;
      window.clearTimeout(nativeTimer);
      window.clearTimeout(safetyTimer);
    };
  }, []);

  useEffect(() => {
    if (!Capacitor.isNativePlatform()) {
      return;
    }

    if (!store.isOnline || webPortalUrl) {
      void hideNativeBanner();
      return;
    }

    if (selectedArticleId) {
      void syncNativeBanner({
        adId: ADMOB_CONFIG.units.bannerBawahPostingan.unitId,
        position: BannerAdPosition.BOTTOM_CENTER,
        marginDp: 0,
      });
      return;
    }

    if (activeTab === 'beranda') {
      void syncNativeBanner({
        adId: ADMOB_CONFIG.units.bannerHalamanDepan.unitId,
        position: BannerAdPosition.BOTTOM_CENTER,
        marginDp: 68,
      });
      return;
    }

    void syncNativeBanner({
      adId: ADMOB_CONFIG.units.bannerAtasHeader.unitId,
      position: BannerAdPosition.BOTTOM_CENTER,
      marginDp: 68,
    });
  }, [activeTab, selectedArticleId, webPortalUrl, store.isOnline]);

  const handleShare = useCallback(
    async (title: string, url: string) => {
      const shareText = `${title}\n\nBaca selengkapnya di Samudera Kepri:\n${url}`;
      if (navigator.share) {
        try {
          await navigator.share({ title, text: shareText, url });
          return;
        } catch {
          // user cancelled or unsupported
        }
      }
      try {
        await navigator.clipboard.writeText(shareText);
        showToast('Tautan berita disalin ke papan klip.');
      } catch {
        showToast(`Bagikan tautan: ${url}`);
      }
    },
    [showToast],
  );

  const selectedArticle: Article | null = selectedArticleId
    ? store.allArticles.find((a) => a.id === selectedArticleId) ?? null
    : null;

  const toastMessage = localToast || store.statusBannerMessage;

  const navItems: Array<{
    id: MainTab;
    label: string;
    icon: React.ComponentType<{ className?: string }>;
  }> = [
    { id: 'beranda', label: 'Beranda', icon: Home },
    { id: 'gelar_fakta', label: 'Gelar Fakta', icon: Gavel },
    { id: 'tersimpan', label: 'Tersimpan', icon: Bookmark },
    { id: 'profil', label: 'Profil', icon: User },
  ];

  const outerBackdropClass = 'min-h-screen bg-[#E5EAF1] dark:bg-[#040B16] flex justify-center';
  const mobileShellClass =
    'w-full max-w-[440px] min-h-screen bg-[#F4F7FA] dark:bg-[#071426] text-[#0F172A] dark:text-[#F1F5F9] shadow-2xl border-x border-slate-200/70 dark:border-[#1E334F] relative flex flex-col';

  if (webPortalUrl) {
    return (
      <div className={outerBackdropClass}>
        <div className={mobileShellClass}>
          <WebPortalScreen
            initialUrl={webPortalUrl}
            isOnline={store.isOnline}
            cachedArticlesCount={store.allArticles.length}
            onClose={() => setWebPortalUrl(null)}
            onShare={(url) => handleShare('Samudera Kepri', url)}
          />
        </div>
      </div>
    );
  }

  if (selectedArticleId) {
    return (
      <div className={outerBackdropClass}>
        <div className={mobileShellClass}>
          <ArticleDetailScreen
            article={selectedArticle}
            isOnline={store.isOnline}
            fontSizeScale={store.preferences.fontSizeScale}
            onBack={() => setSelectedArticleId(null)}
            onToggleBookmark={store.toggleBookmark}
            onShare={(art) => handleShare(art.title, art.articleUrl)}
            onOpenInWebView={(url) => setWebPortalUrl(url)}
            onOpenWhatsApp={(url) => openExternalAnchor(url)}
          />

          {toastMessage && (
            <ToastBanner
              message={toastMessage}
              onClose={() => {
                setLocalToast(null);
                store.clearStatusMessage();
              }}
            />
          )}
        </div>
      </div>
    );
  }

  return (
    <div className={outerBackdropClass}>
      <div className={mobileShellClass}>
        {/* Main Mobile Content Area */}
        <div className="flex-1 min-w-0">
          {activeTab === 'beranda' && (
            <HomeScreen
              categories={store.categories}
              selectedCategory={store.selectedCategory}
              searchQuery={store.searchQuery}
              isSearchActive={store.isSearchActive}
              isRefreshing={store.isRefreshing}
              isOnline={store.isOnline}
              allArticlesCount={store.allArticles.length}
              heroArticle={store.heroArticle}
              filteredArticles={store.filteredArticles}
              onToggleSearch={store.toggleSearch}
              onSearchQueryChange={store.setSearchQuery}
              onSelectCategory={store.selectCategory}
              onRefresh={() => store.refreshNews(false)}
              onOpenArticle={(article) => setSelectedArticleId(article.id)}
              onToggleBookmark={store.toggleBookmark}
            />
          )}

          {activeTab === 'gelar_fakta' && (
            <GelarFaktaScreen
              investigativeArticles={store.investigativeArticles}
              allArticlesCount={store.allArticles.length}
              isOnline={store.isOnline}
              onOpenArticle={(article) => setSelectedArticleId(article.id)}
              onToggleBookmark={store.toggleBookmark}
              onSendTipWhatsApp={() => openExternalAnchor(REDAKSI_WHATSAPP_URL)}
            />
          )}

          {activeTab === 'tersimpan' && (
            <SavedScreen
              allArticles={store.allArticles}
              bookmarkedArticles={store.bookmarkedArticles}
              isOnline={store.isOnline}
              isRefreshing={store.isRefreshing}
              onOpenArticle={(article) => setSelectedArticleId(article.id)}
              onToggleBookmark={store.toggleBookmark}
              onSyncOffline={() => store.refreshNews(false)}
              onClearNonBookmarkedCache={store.clearNonBookmarkedCache}
            />
          )}

          {activeTab === 'profil' && (
            <ProfileScreen
              preferences={store.preferences}
              isOnline={store.isOnline}
              onToggleDarkTheme={store.setDarkTheme}
              onSelectFontScale={store.setFontSizeScale}
              onToggleAutoCache={store.setAutoCacheOffline}
              onToggleNotifications={store.setNotificationsEnabled}
              onOpenLiveWeb={() => setWebPortalUrl(PORTAL_URL)}
              onOpenEditorialContact={() => setWebPortalUrl(EDITORIAL_CONTACT_URL)}
              onOpenPrivacyPolicy={() => setWebPortalUrl(PRIVACY_POLICY_URL)}
              onOpenTermsOfService={() => setWebPortalUrl(TERMS_OF_SERVICE_URL)}
              onOpenCyberMediaGuidelines={() => setWebPortalUrl(CYBER_MEDIA_GUIDELINES_URL)}
              onOpenWhatsApp={() => openExternalAnchor(REDAKSI_WHATSAPP_URL)}
              onShareApp={() => handleShare('Aplikasi Berita Resmi Samudera Kepri', MOBILE_APP_URL)}
            />
          )}
        </div>

        {/* Mobile Bottom Navigation Bar */}
        <nav
          aria-label="Navigasi Utama"
          className="fixed bottom-0 left-1/2 -translate-x-1/2 w-full max-w-[440px] z-40 border-t border-slate-200 dark:border-[#233B59] bg-[#EFF4FA]/95 dark:bg-[#0F2138]/95 backdrop-blur-md grid grid-cols-4 h-[68px]"
        >
          {navItems.map((item) => {
            const Icon = item.icon;
            const selected = activeTab === item.id;
            return (
              <button
                key={item.id}
                type="button"
                onClick={() => {
                  setActiveTab(item.id);
                  window.scrollTo({ top: 0, behavior: 'smooth' });
                }}
                className="min-h-[48px] flex flex-col items-center justify-center gap-1 text-[11px] transition-colors cursor-pointer"
              >
                <span
                  className={`w-14 h-7 rounded-full flex items-center justify-center transition-colors ${
                    selected
                      ? 'bg-[#D6E4F5] dark:bg-[#003366] text-[#003366] dark:text-[#00C9A7]'
                      : 'text-slate-600 dark:text-slate-400'
                  }`}
                >
                  <Icon className="w-5 h-5" />
                </span>
                <span
                  className={`truncate max-w-full ${
                    selected
                      ? 'text-[#003366] dark:text-[#00C9A7] font-bold'
                      : 'text-slate-600 dark:text-slate-400 font-medium'
                  }`}
                >
                  {item.label}
                </span>
              </button>
            );
          })}
        </nav>

        {toastMessage && (
          <ToastBanner
            message={toastMessage}
            onClose={() => {
              setLocalToast(null);
              store.clearStatusMessage();
            }}
          />
        )}
      </div>
    </div>
  );
}

function ToastBanner({ message, onClose }: { message: string; onClose: () => void }) {
  return (
    <div className="fixed bottom-[calc(5rem+var(--admob-banner-offset,0px))] left-1/2 -translate-x-1/2 z-50 max-w-[408px] w-[calc(100%-2rem)] bg-[#0F172A] text-white text-xs font-medium px-4 py-3 rounded-xl shadow-xl border border-[#233B59] flex items-center justify-between gap-3">
      <span className="leading-relaxed">{message}</span>
      <button
        type="button"
        onClick={onClose}
        aria-label="Tutup notifikasi"
        className="p-1.5 rounded-full hover:bg-white/10 shrink-0 cursor-pointer"
      >
        <X className="w-4 h-4" />
      </button>
    </div>
  );
}
