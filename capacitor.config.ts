import type { CapacitorConfig } from '@capacitor/cli';

const config: CapacitorConfig = {
  appId: 'com.samuderakepri',
  appName: 'Samudera Kepri',
  webDir: 'dist',
  server: {
    androidScheme: 'https',
    allowNavigation: ['*.samuderakepri.co.id', 'samuderakepri.co.id'],
  },
  android: {
    allowMixedContent: false,
    captureInput: true,
    webContentsDebuggingEnabled: false,
  },
  plugins: {
    SplashScreen: {
      launchShowDuration: 2200,
      launchAutoHide: false,
      launchFadeOutDuration: 350,
      backgroundColor: '#003366',
      androidSplashResourceName: 'splash',
      androidScaleType: 'CENTER_CROP',
      showSpinner: false,
      splashFullScreen: false,
      splashImmersive: false,
    },
  },
};

export default config;
