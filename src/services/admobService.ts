import { Capacitor, PluginListenerHandle } from '@capacitor/core';
import {
  AdMob,
  type AdMobBannerSize,
  type AdMobError,
  AdmobConsentStatus,
  AppOpenAdPluginEvents,
  BannerAdPluginEvents,
  BannerAdPosition,
  BannerAdSize,
  InterstitialAdPluginEvents,
  NativeAdFeed,
  NativeAdPluginEvents,
  NativeAdTemplate,
  type NativeAdErrorEvent,
} from '@capacitor-community/admob';
import { ADMOB_CONFIG } from '../config/admobConfig';

const IS_TESTING = import.meta.env.VITE_ADMOB_TESTING === 'true';
const MAX_BANNER_RETRIES = 2;
const BANNER_RETRY_DELAY_MS = 4000;
const UMP_TIMEOUT_MS = 2500;

export interface BannerSyncOptions {
  adId: string;
  position?: BannerAdPosition;
  marginDp?: number;
  adSize?: BannerAdSize;
}

let initPromise: Promise<boolean> | null = null;
let listenersRegistered = false;
let currentBannerKey: string | null = null;
let bannerVisible = false;
let currentBannerOffsetPx = 0;
let bannerRetryCount = 0;
let bannerRetryTimer: number | null = null;
let lastBannerOptions: BannerSyncOptions | null = null;

const bannerListeners: PluginListenerHandle[] = [];

function clearBannerRetryTimer(): void {
  if (bannerRetryTimer !== null && typeof window !== 'undefined') {
    window.clearTimeout(bannerRetryTimer);
    bannerRetryTimer = null;
  }
}

function withTimeout<T>(promise: Promise<T>, timeoutMs: number, label: string): Promise<T> {
  return new Promise<T>((resolve, reject) => {
    const timer = globalThis.setTimeout(() => {
      reject(new Error(`${label} timeout after ${timeoutMs}ms`));
    }, timeoutMs);

    promise.then(
      (value) => {
        globalThis.clearTimeout(timer);
        resolve(value);
      },
      (err) => {
        globalThis.clearTimeout(timer);
        reject(err);
      },
    );
  });
}

function setBannerCssOffset(heightDp: number): void {
  const safeHeight = Number.isFinite(heightDp) && heightDp > 0 ? Math.round(heightDp) : 0;
  currentBannerOffsetPx = safeHeight;
  if (typeof document !== 'undefined') {
    document.documentElement.style.setProperty('--admob-banner-offset', `${safeHeight}px`);
  }
}

export function getCurrentBannerOffsetPx(): number {
  return currentBannerOffsetPx;
}

function scheduleBannerRetry(): void {
  if (typeof window === 'undefined' || !lastBannerOptions) {
    return;
  }
  if (typeof navigator !== 'undefined' && !navigator.onLine) {
    return;
  }
  if (bannerRetryCount >= MAX_BANNER_RETRIES) {
    return;
  }

  clearBannerRetryTimer();
  const optionsSnapshot = { ...lastBannerOptions };
  bannerRetryCount += 1;

  bannerRetryTimer = window.setTimeout(() => {
    bannerRetryTimer = null;
    if (
      lastBannerOptions &&
      lastBannerOptions.adId === optionsSnapshot.adId &&
      lastBannerOptions.marginDp === optionsSnapshot.marginDp
    ) {
      void syncNativeBanner(optionsSnapshot);
    }
  }, BANNER_RETRY_DELAY_MS);
}

async function registerGlobalAdMobListeners(): Promise<void> {
  if (listenersRegistered || !Capacitor.isNativePlatform()) {
    return;
  }
  listenersRegistered = true;

  try {
    bannerListeners.push(
      await AdMob.addListener(BannerAdPluginEvents.Loaded, () => {
        bannerVisible = true;
        bannerRetryCount = 0;
        clearBannerRetryTimer();
        console.info('[AdMob][Banner] onAdLoaded:', currentBannerKey);
      }),
      await AdMob.addListener(BannerAdPluginEvents.FailedToLoad, (error: AdMobError) => {
        console.error('[AdMob][Banner][onAdFailedToLoad]', {
          code: error?.code,
          message: error?.message,
          activeBanner: currentBannerKey,
          retryCount: bannerRetryCount,
        });
        bannerVisible = false;
        currentBannerKey = null;
        setBannerCssOffset(0);
        scheduleBannerRetry();
      }),
      await AdMob.addListener(BannerAdPluginEvents.SizeChanged, (info: AdMobBannerSize) => {
        setBannerCssOffset(info?.height ?? 0);
      }),
      await AdMob.addListener(InterstitialAdPluginEvents.FailedToLoad, (error: AdMobError) => {
        console.error('[AdMob][Interstitial][onAdFailedToLoad]', {
          code: error?.code,
          message: error?.message,
        });
      }),
      await AdMob.addListener(InterstitialAdPluginEvents.FailedToShow, (error: AdMobError) => {
        console.error('[AdMob][Interstitial][onAdFailedToShowFullScreenContent]', {
          code: error?.code,
          message: error?.message,
        });
      }),
      await AdMob.addListener(AppOpenAdPluginEvents.FailedToLoad, (error: AdMobError) => {
        console.error('[AdMob][AppOpen][onAdFailedToLoad]', {
          code: error?.code,
          message: error?.message,
        });
      }),
      await AdMob.addListener(AppOpenAdPluginEvents.FailedToShow, (error: AdMobError) => {
        console.error('[AdMob][AppOpen][onAdFailedToShowFullScreenContent]', {
          code: error?.code,
          message: error?.message,
        });
      }),
    );
  } catch (err) {
    console.warn('[AdMob] Gagal mendaftarkan listener diagnostik:', err);
  }
}

export async function initAdMob(): Promise<boolean> {
  if (!Capacitor.isNativePlatform()) {
    return false;
  }

  if (initPromise) {
    return initPromise;
  }

  initPromise = (async () => {
    try {
      await registerGlobalAdMobListeners();

      // Request UMP consent with a short timeout so AdMob.initialize() is never blocked
      try {
        let consentInfo = await withTimeout(
          AdMob.requestConsentInfo(),
          UMP_TIMEOUT_MS,
          'UMP requestConsentInfo',
        );
        if (
          consentInfo.isConsentFormAvailable &&
          consentInfo.status === AdmobConsentStatus.REQUIRED
        ) {
          consentInfo = await AdMob.showConsentForm();
        }
        if (consentInfo.canRequestAds === false) {
          console.warn('[AdMob] Consent status reports canRequestAds=false:', consentInfo.status);
        }
      } catch (consentErr) {
        console.warn('[AdMob] UMP requestConsentInfo skipped/failed:', consentErr);
      }

      await AdMob.initialize({
        initializeForTesting: IS_TESTING,
      });

      console.info('[AdMob] SDK initialized cleanly:', {
        appId: ADMOB_CONFIG.appId,
        platform: Capacitor.getPlatform(),
        isTesting: IS_TESTING,
      });
      return true;
    } catch (error) {
      console.error('[AdMob] Inisialisasi Google Mobile Ads SDK gagal:', error);
      initPromise = null;
      return false;
    }
  })();

  return initPromise;
}

export async function syncNativeBanner(options: BannerSyncOptions): Promise<void> {
  if (!Capacitor.isNativePlatform()) {
    return;
  }

  const position = options.position ?? BannerAdPosition.BOTTOM_CENTER;
  const margin = options.marginDp ?? 0;
  const adSize = options.adSize ?? BannerAdSize.ADAPTIVE_BANNER;
  const nextKey = `${options.adId}|${position}|${margin}|${adSize}`;

  if (lastBannerOptions?.adId !== options.adId || lastBannerOptions?.marginDp !== options.marginDp) {
    bannerRetryCount = 0;
  }
  lastBannerOptions = { ...options, position, marginDp: margin, adSize };
  clearBannerRetryTimer();

  const ready = await initAdMob();
  if (!ready) {
    return;
  }

  if (bannerVisible && currentBannerKey === nextKey) {
    return;
  }

  currentBannerKey = nextKey;

  try {
    await AdMob.showBanner({
      adId: options.adId,
      adSize,
      position,
      margin,
      isTesting: IS_TESTING,
    });
    bannerVisible = true;
  } catch (error) {
    bannerVisible = false;
    currentBannerKey = null;
    setBannerCssOffset(0);
    console.error('[AdMob][Banner][onAdFailedToLoad] showBanner exception:', {
      adId: options.adId,
      error,
    });
    scheduleBannerRetry();
  }
}

export async function hideNativeBanner(): Promise<void> {
  clearBannerRetryTimer();
  lastBannerOptions = null;
  bannerRetryCount = 0;

  if (!Capacitor.isNativePlatform() || !bannerVisible) {
    currentBannerKey = null;
    setBannerCssOffset(0);
    return;
  }

  try {
    await AdMob.hideBanner();
    bannerVisible = false;
    currentBannerKey = null;
    setBannerCssOffset(0);
  } catch {
    bannerVisible = false;
    currentBannerKey = null;
    setBannerCssOffset(0);
  }
}

export async function createSamuderaNativeFeed(isDark: boolean): Promise<NativeAdFeed | null> {
  if (!Capacitor.isNativePlatform()) {
    return null;
  }

  const ready = await initAdMob();
  if (!ready) {
    return null;
  }

  try {
    const feed = await NativeAdFeed.create({
      feedId: 'samudera-home-feed',
      adId: ADMOB_CONFIG.units.nativeFeedUtama.unitId,
      template: NativeAdTemplate.Medium,
      androidScrollSnapshot: true,
      isTesting: IS_TESTING,
      visibleArea: () => {
        if (typeof window === 'undefined') return undefined;
        const topReserved = 96;
        const bottomReserved = 68 + currentBannerOffsetPx;
        const height = Math.max(0, window.innerHeight - topReserved - bottomReserved);
        return {
          x: 0,
          y: topReserved,
          width: window.innerWidth,
          height,
        };
      },
      style: isDark
        ? {
            backgroundColor: '#0F2138',
            borderColor: '#233B59',
            borderWidth: 1,
            cornerRadius: 16,
            headlineColor: '#F1F5F9',
            headlineFontSize: 16,
            bodyColor: '#CBD5E1',
            bodyFontSize: 13,
            callToActionBackgroundColor: '#00A896',
            callToActionTextColor: '#FFFFFF',
            callToActionFontSize: 13,
          }
        : {
            backgroundColor: '#FFFFFF',
            borderColor: '#E2E8F0',
            borderWidth: 1,
            cornerRadius: 16,
            headlineColor: '#0F172A',
            headlineFontSize: 16,
            bodyColor: '#475569',
            bodyFontSize: 13,
            callToActionBackgroundColor: '#003366',
            callToActionTextColor: '#FFFFFF',
            callToActionFontSize: 13,
          },
    });

    await feed.addListener(NativeAdPluginEvents.FailedToLoad, (event: NativeAdErrorEvent) => {
      console.error('[AdMob][NativeFeed][onAdFailedToLoad]', {
        slotKey: event?.slotKey,
        adId: ADMOB_CONFIG.units.nativeFeedUtama.unitId,
        code: event?.code,
        message: event?.message,
      });
    });

    await feed.addListener(NativeAdPluginEvents.Loaded, (event) => {
      console.info('[AdMob][NativeFeed] onAdLoaded:', event?.slotKey);
    });

    return feed;
  } catch (error) {
    console.error('[AdMob][NativeFeed][onAdFailedToLoad] create() exception:', error);
    return null;
  }
}

export async function prepareAndShowInterstitial(adId?: string): Promise<boolean> {
  const unitId = adId ?? (import.meta.env.VITE_ADMOB_INTERSTITIAL_ID as string | undefined);
  if (!Capacitor.isNativePlatform() || !unitId) {
    return false;
  }
  const ready = await initAdMob();
  if (!ready) return false;
  try {
    await AdMob.prepareInterstitial({ adId: unitId, isTesting: IS_TESTING });
    await AdMob.showInterstitial({ adId: unitId });
    return true;
  } catch (error) {
    console.error('[AdMob][Interstitial][onAdFailedToLoad] exception:', { unitId, error });
    return false;
  }
}

export async function loadAndShowAppOpenAd(adId?: string): Promise<boolean> {
  const unitId = adId ?? (import.meta.env.VITE_ADMOB_APP_OPEN_ID as string | undefined);
  if (!Capacitor.isNativePlatform() || !unitId) {
    return false;
  }
  const ready = await initAdMob();
  if (!ready) return false;
  try {
    await AdMob.loadAppOpen({ adId: unitId });
    await AdMob.showAppOpen({ adId: unitId });
    return true;
  } catch (error) {
    console.error('[AdMob][AppOpen][onAdFailedToLoad] exception:', { unitId, error });
    return false;
  }
}
