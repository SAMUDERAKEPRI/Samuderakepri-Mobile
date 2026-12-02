export type AdMobSlotKey =
  | 'bannerAtasHeader'
  | 'bannerHalamanDepan'
  | 'nativeFeedUtama'
  | 'bannerBawahPostingan';

export interface AdMobUnitSpec {
  key: AdMobSlotKey;
  name: string;
  unitId: string;
  format: 'banner' | 'native';
}

export const ADMOB_CONFIG = {
  appId: 'ca-app-pub-9612998119666642~3855992597',
  units: {
    bannerAtasHeader: {
      key: 'bannerAtasHeader',
      name: 'Banner_Atas_Header',
      unitId: 'ca-app-pub-9612998119666642/1298915311',
      format: 'banner',
    },
    bannerHalamanDepan: {
      key: 'bannerHalamanDepan',
      name: 'Banner_Halaman_Depan',
      unitId: 'ca-app-pub-9612998119666642/5559008389',
      format: 'banner',
    },
    nativeFeedUtama: {
      key: 'nativeFeedUtama',
      name: 'Native_Feed_Utama',
      unitId: 'ca-app-pub-9612998119666642/3529283409',
      format: 'native',
    },
    bannerBawahPostingan: {
      key: 'bannerBawahPostingan',
      name: 'Banner_Bawah_Postingan_AdMob',
      unitId: 'ca-app-pub-9612998119666642/6913673842',
      format: 'banner',
    },
  },
} as const satisfies {
  appId: string;
  units: Record<AdMobSlotKey, AdMobUnitSpec>;
};
