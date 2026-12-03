/**
 * Copyright 2018 Google Inc. All Rights Reserved.
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *     http://www.apache.org/licenses/LICENSE-2.0
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

// If the loader is already loaded, just stop.
if (!self.define) {
  let registry = {};

  // Used for `eval` and `importScripts` where we can't get script URL by other means.
  // In both cases, it's safe to use a global var because those functions are synchronous.
  let nextDefineUri;

  const singleRequire = (uri, parentUri) => {
    uri = new URL(uri + ".js", parentUri).href;
    return registry[uri] || (
      
        new Promise(resolve => {
          if ("document" in self) {
            const script = document.createElement("script");
            script.src = uri;
            script.onload = resolve;
            document.head.appendChild(script);
          } else {
            nextDefineUri = uri;
            importScripts(uri);
            resolve();
          }
        })
      
      .then(() => {
        let promise = registry[uri];
        if (!promise) {
          throw new Error(`Module ${uri} didn’t register its module`);
        }
        return promise;
      })
    );
  };

  self.define = (depsNames, factory) => {
    const uri = nextDefineUri || ("document" in self ? document.currentScript.src : "") || location.href;
    if (registry[uri]) {
      // Module is already loading or loaded.
      return;
    }
    let exports = {};
    const require = depUri => singleRequire(depUri, uri);
    const specialDeps = {
      module: { uri },
      exports,
      require
    };
    registry[uri] = Promise.all(depsNames.map(
      depName => specialDeps[depName] || require(depName)
    )).then(deps => {
      factory(...deps);
      return exports;
    });
  };
}
define(['./workbox-5d155c7a'], (function (workbox) { 'use strict';

  self.skipWaiting();
  workbox.clientsClaim();
  /**
   * The precacheAndRoute() method efficiently caches and responds to
   * requests for URLs in the manifest.
   * See https://goo.gl/S9QRab
   */
  workbox.precacheAndRoute([{
    "url": "pwa-maskable-512x512.png",
    "revision": "133dbab324cc51245cfa7cfbebb3b64a"
  }, {
    "url": "pwa-512x512.png",
    "revision": "133dbab324cc51245cfa7cfbebb3b64a"
  }, {
    "url": "pwa-192x192.png",
    "revision": "f46afe6b04d95c72686f7df51e79170d"
  }, {
    "url": "index.html",
    "revision": "65dd3e3f20d4286d0aec589a0450f59a"
  }, {
    "url": "apple-touch-icon.png",
    "revision": "52f5f5f12270e0459132fb119f6337e9"
  }, {
    "url": "src/assets/images/editorial_natuna_coast_1796130184651.jpg",
    "revision": "0aba9cbfba8e0b32bc8a403820979630"
  }, {
    "url": "src/assets/images/editorial_kepri_maritime_1796130182974.jpg",
    "revision": "54a0be2ef944130ab4d1f27d785e9c01"
  }, {
    "url": "src/assets/images/editorial_jakarta_summit_1796130184336.jpg",
    "revision": "86263c06f889da455d4bbc9e36831c74"
  }, {
    "url": "src/assets/images/editorial_court_justice_1796130183636.jpg",
    "revision": "07d356456591c38293f15ce70b5d16b0"
  }, {
    "url": "src/assets/images/editorial_coastal_education_1796130185343.jpg",
    "revision": "0172776d791e882cee5398437287c06e"
  }, {
    "url": "assets/workbox-window.prod.es5-Bd17z0YL.js",
    "revision": null
  }, {
    "url": "assets/vendor-react-BVR2H3Ge.js",
    "revision": null
  }, {
    "url": "assets/vendor-firebase-4mVCixVr.js",
    "revision": null
  }, {
    "url": "assets/vendor-capacitor-D96qrrlY.js",
    "revision": null
  }, {
    "url": "assets/rolldown-runtime-BLXQ4ufn.js",
    "revision": null
  }, {
    "url": "assets/logo_3d.png",
    "revision": null
  }, {
    "url": "assets/index-DDwkglrh.css",
    "revision": null
  }, {
    "url": "assets/index-CmYKyGxF.js",
    "revision": null
  }, {
    "url": "assets/ic_samudera_badge.png",
    "revision": null
  }, {
    "url": "assets/banner_samudera_official.png",
    "revision": null
  }, {
    "url": "apple-touch-icon.png",
    "revision": "52f5f5f12270e0459132fb119f6337e9"
  }, {
    "url": "pwa-192x192.png",
    "revision": "f46afe6b04d95c72686f7df51e79170d"
  }, {
    "url": "pwa-512x512.png",
    "revision": "133dbab324cc51245cfa7cfbebb3b64a"
  }, {
    "url": "pwa-maskable-512x512.png",
    "revision": "133dbab324cc51245cfa7cfbebb3b64a"
  }, {
    "url": ".well-known/assetlinks.json",
    "revision": "5b57f199959f914761e65e4f1f6c7e81"
  }, {
    "url": "assets/ic_samudera_badge.png",
    "revision": "133dbab324cc51245cfa7cfbebb3b64a"
  }, {
    "url": "assets/logo_3d.png",
    "revision": "133dbab324cc51245cfa7cfbebb3b64a"
  }, {
    "url": "assets/aistudio/icon_fc973a05.png",
    "revision": "133dbab324cc51245cfa7cfbebb3b64a"
  }, {
    "url": "manifest.webmanifest",
    "revision": "4a74c57bb440592410b7901a5bdafb50"
  }], {});
  workbox.cleanupOutdatedCaches();
  workbox.registerRoute(new workbox.NavigationRoute(workbox.createHandlerBoundToURL("index.html"), {
    denylist: [/^\/app-ads\.txt$/, /^\/\.well-known\//, /^\/api\//]
  }));
  workbox.registerRoute(/^https:\/\/fonts\.googleapis\.com\/.*/i, new workbox.CacheFirst({
    "cacheName": "google-fonts-cache",
    plugins: [new workbox.ExpirationPlugin({
      maxEntries: 10,
      maxAgeSeconds: 31536000
    }), new workbox.CacheableResponsePlugin({
      statuses: [0, 200]
    })]
  }), 'GET');
  workbox.registerRoute(/^https:\/\/fonts\.gstatic\.com\/.*/i, new workbox.CacheFirst({
    "cacheName": "gstatic-fonts-cache",
    plugins: [new workbox.ExpirationPlugin({
      maxEntries: 10,
      maxAgeSeconds: 31536000
    }), new workbox.CacheableResponsePlugin({
      statuses: [0, 200]
    })]
  }), 'GET');
  workbox.registerRoute(/\/api\/(news|weather)/i, new workbox.NetworkFirst({
    "cacheName": "samudera-api-cache",
    "networkTimeoutSeconds": 8,
    plugins: [new workbox.ExpirationPlugin({
      maxEntries: 30,
      maxAgeSeconds: 86400
    }), new workbox.CacheableResponsePlugin({
      statuses: [0, 200]
    })]
  }), 'GET');

}));
