import { useEffect, useRef, useState } from 'react';
import { Capacitor } from '@capacitor/core';
import { NativeAdPluginEvents, type NativeAdFeed } from '@capacitor-community/admob';
import { ADMOB_CONFIG, AdMobSlotKey } from '../config/admobConfig';
import {
  createSamuderaNativeFeed,
  destroySamuderaNativeFeed,
  initAdMob,
} from '../services/admobService';

declare global {
  interface Window {
    SamuderaAdMob?: {
      onSlotMounted?: (payload: string) => void;
    };
  }
}

interface AdMobSlotProps {
  slotKey: AdMobSlotKey;
  isOnline?: boolean;
  variant?: 'default' | 'header';
  darkStyle?: boolean;
  className?: string;
}

const MAX_NATIVE_RETRIES = 1;
const NATIVE_RETRY_DELAY_MS = 5000;

export function AdMobSlot({
  slotKey,
  isOnline = true,
  variant = 'default',
  darkStyle = false,
  className = '',
}: AdMobSlotProps) {
  const unit = ADMOB_CONFIG.units[slotKey];
  const isHeader = variant === 'header';
  const isNative = unit.format === 'native';
  const isNativePlatform = Capacitor.isNativePlatform();
  const nativeContainerRef = useRef<HTMLDivElement | null>(null);
  const feedRef = useRef<NativeAdFeed | null>(null);
  const [nativeFailed, setNativeFailed] = useState(false);

  useEffect(() => {
    if (!isOnline) return;

    if (isNativePlatform) {
      void initAdMob();
    }

    try {
      window.SamuderaAdMob?.onSlotMounted?.(
        JSON.stringify({
          appId: ADMOB_CONFIG.appId,
          slotName: unit.name,
          unitId: unit.unitId,
          format: unit.format,
          ...(isHeader ? { adSize: '320x50', placement: 'header' } : {}),
        }),
      );
    } catch {
      // Safe no-op in browser preview when custom native bridge is absent
    }
  }, [isHeader, isNativePlatform, isOnline, unit.format, unit.name, unit.unitId]);

  useEffect(() => {
    if (!isOnline || !isNative || !isNativePlatform) {
      return;
    }

    setNativeFailed(false);
    const containerEl = nativeContainerRef.current;
    if (!containerEl) {
      return;
    }

    let cancelled = false;
    let retryCount = 0;
    let retryTimer: number | null = null;
    const isDarkTheme = document.documentElement.classList.contains('dark') || darkStyle;

    void (async () => {
      const feed = await createSamuderaNativeFeed(isDarkTheme);
      if (cancelled) {
        await destroySamuderaNativeFeed(feed);
        return;
      }
      if (!feed) {
        setNativeFailed(true);
        return;
      }

      feedRef.current = feed;
      await feed.addListener(NativeAdPluginEvents.Loaded, (event) => {
        if (!cancelled && event.slotKey === unit.name) {
          retryCount = 0;
          setNativeFailed(false);
        }
      });
      await feed.addListener(NativeAdPluginEvents.FailedToLoad, (event) => {
        if (cancelled || event.slotKey !== unit.name) {
          return;
        }
        if (retryCount < MAX_NATIVE_RETRIES && typeof navigator !== 'undefined' && navigator.onLine) {
          retryCount += 1;
          retryTimer = window.setTimeout(() => {
            if (!cancelled && feedRef.current) {
              void feedRef.current.reload(unit.name).catch(() => {
                if (!cancelled) {
                  setNativeFailed(true);
                }
              });
            }
          }, NATIVE_RETRY_DELAY_MS);
          return;
        }
        setNativeFailed(true);
      });
      feed.attach(unit.name, containerEl);
    })();

    return () => {
      cancelled = true;
      if (retryTimer !== null) {
        window.clearTimeout(retryTimer);
      }
      const activeFeed = feedRef.current;
      feedRef.current = null;
      if (activeFeed) {
        try {
          activeFeed.detach(containerEl);
        } catch {
          // ignore detach errors on unmount
        }
        void destroySamuderaNativeFeed(activeFeed);
      }
    };
  }, [darkStyle, isNative, isNativePlatform, isOnline, unit.name]);

  if (!isOnline) {
    return null;
  }

  // In native Android APK, header/front/footer banners are rendered by the native AdMob SDK overlay.
  if (isNativePlatform && !isNative) {
    return null;
  }

  if (isHeader) {
    const headerBoxClass = darkStyle
      ? 'border-[#23324D] bg-[#162033] text-slate-400'
      : 'border-slate-200/90 dark:border-[#233B59] bg-slate-50/90 dark:bg-[#13263F] text-slate-400 dark:text-slate-400';

    return (
      <aside
        aria-label="Ruang Iklan Header Samudera Kepri"
        data-admob-app-id={ADMOB_CONFIG.appId}
        data-admob-slot-name={unit.name}
        data-admob-unit-id={unit.unitId}
        data-admob-format={unit.format}
        data-admob-size="320x50"
        className={`min-w-0 ${className}`}
      >
        <div
          className={`w-full h-[46px] rounded-xl border px-2.5 flex items-center justify-center text-center select-none ${headerBoxClass}`}
        >
          <span className="text-[10px] font-bold uppercase tracking-widest truncate">
            Iklan · Samudera Kepri
          </span>
        </div>
      </aside>
    );
  }

  if (isNative && isNativePlatform) {
    if (nativeFailed) {
      return null;
    }
    return (
      <aside
        aria-label="Ruang Iklan Native Samudera Kepri"
        data-admob-app-id={ADMOB_CONFIG.appId}
        data-admob-slot-name={unit.name}
        data-admob-unit-id={unit.unitId}
        data-admob-format={unit.format}
        className={`w-full h-[320px] min-h-[320px] rounded-2xl ${className}`}
      >
        <div
          ref={nativeContainerRef}
          className="w-full h-[320px] min-h-[320px] rounded-2xl bg-white dark:bg-[#0F2138]"
        />
      </aside>
    );
  }

  return (
    <aside
      aria-label="Ruang Iklan Samudera Kepri"
      data-admob-app-id={ADMOB_CONFIG.appId}
      data-admob-slot-name={unit.name}
      data-admob-unit-id={unit.unitId}
      data-admob-format={unit.format}
      className={`w-full ${className}`}
    >
      <div
        className={`w-full rounded-2xl border border-slate-200/90 dark:border-[#233B59] bg-white dark:bg-[#0F2138] px-3.5 py-2.5 flex flex-col items-center justify-center text-center shadow-xs ${
          isNative ? 'min-h-[112px]' : 'min-h-[64px]'
        }`}
      >
        <div className="text-[10px] font-bold uppercase tracking-widest text-slate-400 dark:text-slate-500">
          Iklan · Samudera Kepri
        </div>
      </div>
    </aside>
  );
}
