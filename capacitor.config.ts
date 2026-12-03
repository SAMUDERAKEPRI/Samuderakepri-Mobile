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
};

export default config;
