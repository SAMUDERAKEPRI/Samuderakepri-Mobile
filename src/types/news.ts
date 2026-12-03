import { ADMOB_CONFIG } from '../config/admobConfig';

export interface Article {
  id: string;
  title: string;
  excerpt: string;
  content: string;
  category: string;
  categories?: string[];
  region: string;
  imageUrl: string;
  articleUrl: string;
  author: string;
  publishedLabel: string;
  publishedTimestamp: number;
  readTimeMinutes: number;
  isHero: boolean;
  isInvestigative: boolean;
  isExclusive: boolean;
  isBookmarked: boolean;
  isCachedOffline: boolean;
  cachedAt: number;
}

export interface MaritimeWeatherInfo {
  areaName: string;
  condition: string;
  temperature: string;
  windInfo: string;
  sourceLabel: string;
  isLiveFromBmkg: boolean;
}

export interface UserPreferences {
  isDarkTheme: boolean;
  fontSizeScale: number;
  autoCacheOffline: boolean;
  notificationsEnabled: boolean;
  hasGelarFaktaAccess: boolean;
}

export type MainTab = 'beranda' | 'gelar_fakta' | 'tersimpan' | 'profil';

export const NEWS_CATEGORIES = [
  'Beranda',
  'Kabar Terkini',
  'Investigasi',
  'Politik & Pemerintahan',
  'Ekonomi & Bisnis',
  'Hukum & Kriminal',
  'Pendidikan',
  'Sosial & Masyarakat',
  'Maritim',
] as const;

export const APP_BUILD_INFO = {
  packageName: 'com.samuderakepri',
  versionName: '2.0.3.0.0',
  versionCode: 6,
  compileSdk: 36,
  androidCodename: '16',
  pseNumber: '014862.01/DJAI.PSE/07/2024',
  adMobAppId: ADMOB_CONFIG.appId,
  adMobUnits: ADMOB_CONFIG.units,
  sdks: [
    { name: 'Firebase Analytics & Measurement', version: '23.2.0', license: 'Apache License 2.0' },
    { name: 'Google Mobile Ads SDK (play-services-ads)', version: '25.5.0', license: 'Google APIs Terms' },
    { name: 'Google User Messaging Platform (UMP)', version: '4.0.0', license: 'Google APIs Terms' },
    { name: 'Google Play Services Base / Basement / Tasks', version: '18.5.0 / 18.9.0 / 18.4.0', license: 'Google APIs Terms' },
    { name: 'Google Play HSDP & AppSet', version: '2.0.1 / 16.0.1', license: 'Google APIs Terms' },
    { name: 'AndroidX Room, WorkManager & CustomTabs', version: 'Android SDK 36', license: 'Apache License 2.0' },
    { name: 'React, TypeScript & Vite PWA', version: 'Web Runtime', license: 'MIT License' },
  ],
} as const;

export const MOBILE_APP_URL = 'https://mobile.samuderakepri.co.id';
export const PORTAL_URL = 'https://www.samuderakepri.co.id';
export const PRIVACY_POLICY_URL = 'https://www.samuderakepri.co.id/privacy-policy/';
export const TERMS_OF_SERVICE_URL = 'https://www.samuderakepri.co.id/terms-conditions/';
export const CYBER_MEDIA_GUIDELINES_URL =
  'https://www.samuderakepri.co.id/pedoman-pemberitaan-media-siber/';
export const EDITORIAL_CONTACT_URL = 'https://www.samuderakepri.co.id/kontak/';
export const REDAKSI_WHATSAPP_NUMBER = '6281276520021';
export const REDAKSI_WHATSAPP_URL =
  `https://wa.me/${REDAKSI_WHATSAPP_NUMBER}?text=${encodeURIComponent(
    'Halo Redaksi Samudera Kepri, saya ingin berbagi informasi atau bertanya terkait pemberitaan.',
  )}`;

export function buildWhatsAppUrl(message: string): string {
  return `https://wa.me/${REDAKSI_WHATSAPP_NUMBER}?text=${encodeURIComponent(message)}`;
}
