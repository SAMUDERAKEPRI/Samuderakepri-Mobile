import React, { useEffect } from 'react';
import { ADMOB_CONFIG, AdMobSlotKey } from '../config/admobConfig';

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

export function AdMobSlot({
  slotKey,
  isOnline = true,
  variant = 'default',
  darkStyle = false,
  className = '',
}: AdMobSlotProps) {
  const unit = ADMOB_CONFIG.units[slotKey];
  const isHeader = variant === 'header';

  useEffect(() => {
    if (!isOnline) return;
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
      // Safe no-op in browser preview when native Android bridge is absent
    }
  }, [isHeader, isOnline, unit.format, unit.name, unit.unitId]);

  if (!isOnline) {
    return null;
  }

  const isNative = unit.format === 'native';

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
