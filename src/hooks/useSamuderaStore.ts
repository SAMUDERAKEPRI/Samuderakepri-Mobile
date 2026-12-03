import { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import {
  collection,
  deleteDoc,
  doc,
  getDoc,
  onSnapshot,
  query,
  serverTimestamp,
  setDoc,
  updateDoc,
  where,
} from 'firebase/firestore';
import { useFirebase } from '../contexts/FirebaseContext';
import { getInitialSeedArticles } from '../data/seedArticles';
import {
  clampNumber,
  clampString,
  db,
  FIRESTORE_LIMITS,
  handleFirestoreError,
  OperationType,
  sanitizeFirestoreId,
} from '../firebase';
import {
  fetchDirectMaritimeWeather,
  fetchDirectWordPressArticles,
} from '../services/newsService';
import {
  Article,
  MaritimeWeatherInfo,
  NEWS_CATEGORIES,
  UserPreferences,
} from '../types/news';

const ARTICLES_STORAGE_KEY = 'samudera_kepri_articles_v4';
const PREFS_STORAGE_KEY = 'samudera_kepri_prefs_v3';

const DEFAULT_PREFS: UserPreferences = {
  isDarkTheme: false,
  fontSizeScale: 1.0,
  autoCacheOffline: true,
  notificationsEnabled: true,
  hasGelarFaktaAccess: false,
};

const DEFAULT_WEATHER: MaritimeWeatherInfo = {
  areaName: 'Perairan Kepri (Natuna, Anambas, Bintan, Batam)',
  condition: 'Memuat info cuaca maritim...',
  temperature: '29°C',
  windInfo: 'Menghubungkan ke data maritim BMKG...',
  sourceLabel: 'BMKG Maritim Kepri',
  isLiveFromBmkg: false,
};

function loadStoredArticles(): Article[] {
  try {
    const raw = localStorage.getItem(ARTICLES_STORAGE_KEY);
    if (raw) {
      const parsed = JSON.parse(raw) as Article[];
      if (Array.isArray(parsed) && parsed.length > 0) {
        return parsed;
      }
    }
  } catch {
    // ignore storage errors
  }
  return getInitialSeedArticles();
}

function loadStoredPrefs(): UserPreferences {
  try {
    const raw = localStorage.getItem(PREFS_STORAGE_KEY);
    if (raw) {
      return { ...DEFAULT_PREFS, ...JSON.parse(raw) };
    }
  } catch {
    // ignore storage errors
  }
  return DEFAULT_PREFS;
}

export function useSamuderaStore() {
  const { user, authReady } = useFirebase();
  const [articles, setArticles] = useState<Article[]>(loadStoredArticles);
  const [preferences, setPreferences] = useState<UserPreferences>(loadStoredPrefs);
  const [maritimeWeather, setMaritimeWeather] = useState<MaritimeWeatherInfo>(DEFAULT_WEATHER);
  const [selectedCategory, setSelectedCategory] = useState<string>('Beranda');
  const [searchQuery, setSearchQuery] = useState<string>('');
  const [isSearchActive, setIsSearchActive] = useState<boolean>(false);
  const [isRefreshing, setIsRefreshing] = useState<boolean>(false);
  const [isOnline, setIsOnline] = useState<boolean>(
    typeof navigator !== 'undefined' ? navigator.onLine : true,
  );
  const [statusBannerMessage, setStatusBannerMessage] = useState<string | null>(null);
  const [firestoreFatalError, setFirestoreFatalError] = useState<Error | null>(null);

  const prefsRef = useRef(preferences);
  prefsRef.current = preferences;
  const userProfileReadyRef = useRef<string | null>(null);

  if (firestoreFatalError) {
    throw firestoreFatalError;
  }

  const reportFirestoreFailure = useCallback(
    (err: unknown, operationType: OperationType, path: string | null) => {
      const code =
        typeof err === 'object' && err !== null && 'code' in err
          ? String((err as { code?: unknown }).code)
          : '';
      if (code === 'unavailable') {
        return;
      }
      try {
        handleFirestoreError(err, operationType, path);
      } catch (structuredErr) {
        setFirestoreFatalError(
          structuredErr instanceof Error ? structuredErr : new Error(String(structuredErr)),
        );
      }
    },
    [],
  );

  useEffect(() => {
    try {
      localStorage.setItem(ARTICLES_STORAGE_KEY, JSON.stringify(articles));
    } catch {
      // ignore quota errors
    }
  }, [articles]);

  useEffect(() => {
    document.documentElement.classList.toggle('dark', preferences.isDarkTheme);
    try {
      localStorage.setItem(PREFS_STORAGE_KEY, JSON.stringify(preferences));
    } catch {
      // ignore quota errors
    }
  }, [preferences]);

  useEffect(() => {
    const onOnline = () => setIsOnline(true);
    const onOffline = () => setIsOnline(false);
    window.addEventListener('online', onOnline);
    window.addEventListener('offline', onOffline);
    return () => {
      window.removeEventListener('online', onOnline);
      window.removeEventListener('offline', onOffline);
    };
  }, []);

  useEffect(() => {
    if (!statusBannerMessage) return;
    const timer = window.setTimeout(() => setStatusBannerMessage(null), 4000);
    return () => window.clearTimeout(timer);
  }, [statusBannerMessage]);

  const ensureUserProfile = useCallback(
    async (uid: string, displayName: string | null, email: string | null, prefs: UserPreferences) => {
      if (userProfileReadyRef.current === uid) return true;
      const safeUid = sanitizeFirestoreId(uid);
      if (safeUid !== uid) return false;
      const userPath = `users/${safeUid}`;
      const userRef = doc(db, 'users', safeUid);

      try {
        const snap = await getDoc(userRef);
        if (!snap.exists()) {
          await setDoc(userRef, {
            uid: safeUid,
            displayName: clampString(
              displayName,
              FIRESTORE_LIMITS.maxDisplayNameLength,
              'Pembaca Samudera Kepri',
            ),
            ...(email ? { email: clampString(email, FIRESTORE_LIMITS.maxEmailLength) } : {}),
            isDarkTheme: Boolean(prefs.isDarkTheme),
            fontSizeScale: clampNumber(
              prefs.fontSizeScale,
              FIRESTORE_LIMITS.minFontScale,
              FIRESTORE_LIMITS.maxFontScale,
              1.0,
            ),
            autoCacheOffline: Boolean(prefs.autoCacheOffline),
            notificationsEnabled: Boolean(prefs.notificationsEnabled),
            hasGelarFaktaAccess: Boolean(prefs.hasGelarFaktaAccess),
            createdAt: serverTimestamp(),
            updatedAt: serverTimestamp(),
          });
        }
        userProfileReadyRef.current = safeUid;
        return true;
      } catch (error) {
        reportFirestoreFailure(error, OperationType.WRITE, userPath);
        return false;
      }
    },
    [reportFirestoreFailure],
  );

  useEffect(() => {
    if (!authReady || !user || !user.emailVerified) {
      userProfileReadyRef.current = null;
      return;
    }

    const uid = user.uid;
    let active = true;
    let unsubProfile: (() => void) | undefined;
    let unsubBookmarks: (() => void) | undefined;

    void (async () => {
      const ready = await ensureUserProfile(uid, user.displayName, user.email, prefsRef.current);
      if (!active || !ready) return;

      const userPath = `users/${uid}`;
      unsubProfile = onSnapshot(
        doc(db, 'users', uid),
        (snapshot) => {
          if (!snapshot.exists()) return;
          const data = snapshot.data();
          setPreferences((prev) => ({
            ...prev,
            isDarkTheme:
              typeof data.isDarkTheme === 'boolean' ? data.isDarkTheme : prev.isDarkTheme,
            fontSizeScale:
              typeof data.fontSizeScale === 'number'
                ? clampNumber(
                    data.fontSizeScale,
                    FIRESTORE_LIMITS.minFontScale,
                    FIRESTORE_LIMITS.maxFontScale,
                    prev.fontSizeScale,
                  )
                : prev.fontSizeScale,
            autoCacheOffline:
              typeof data.autoCacheOffline === 'boolean'
                ? data.autoCacheOffline
                : prev.autoCacheOffline,
            notificationsEnabled:
              typeof data.notificationsEnabled === 'boolean'
                ? data.notificationsEnabled
                : prev.notificationsEnabled,
            hasGelarFaktaAccess:
              typeof data.hasGelarFaktaAccess === 'boolean'
                ? data.hasGelarFaktaAccess || prev.hasGelarFaktaAccess
                : prev.hasGelarFaktaAccess,
          }));
        },
        (error) => {
          reportFirestoreFailure(error, OperationType.GET, userPath);
        },
      );

      const bookmarksPath = `users/${uid}/bookmarks`;
      const bookmarksQuery = query(
        collection(db, 'users', uid, 'bookmarks'),
        where('userId', '==', uid),
      );

      unsubBookmarks = onSnapshot(
        bookmarksQuery,
        (snapshot) => {
          const cloudMap = new Map<string, Article>();
          snapshot.forEach((docSnap) => {
            const d = docSnap.data();
            const safeId = typeof d.articleId === 'string' ? d.articleId : docSnap.id;
            cloudMap.set(safeId, {
              id: safeId,
              title: typeof d.title === 'string' ? d.title : 'Berita Samudera Kepri',
              excerpt: typeof d.excerpt === 'string' ? d.excerpt : '',
              content: typeof d.excerpt === 'string' ? d.excerpt : '',
              category: typeof d.category === 'string' ? d.category : 'Kabar Terkini',
              region: typeof d.region === 'string' ? d.region : 'Kepri',
              imageUrl: typeof d.imageUrl === 'string' ? d.imageUrl : '',
              articleUrl:
                typeof d.articleUrl === 'string'
                  ? d.articleUrl
                  : 'https://www.samuderakepri.co.id',
              author: typeof d.author === 'string' ? d.author : 'Redaksi Samudera Kepri',
              publishedLabel: typeof d.publishedLabel === 'string' ? d.publishedLabel : '',
              publishedTimestamp:
                typeof d.publishedTimestamp === 'number' ? d.publishedTimestamp : Date.now(),
              readTimeMinutes: typeof d.readTimeMinutes === 'number' ? d.readTimeMinutes : 3,
              isHero: false,
              isInvestigative: Boolean(d.isInvestigative),
              isExclusive: Boolean(d.isExclusive),
              isBookmarked: true,
              isCachedOffline: true,
              cachedAt: Date.now(),
            });
          });

          setArticles((prev) => {
            const seenSafeIds = new Set<string>();
            const updated = prev.map((item) => {
              const safeId = sanitizeFirestoreId(item.id);
              seenSafeIds.add(safeId);
              if (cloudMap.has(safeId)) {
                return { ...item, isBookmarked: true };
              }
              return { ...item, isBookmarked: false };
            });

            for (const [safeId, cloudArticle] of cloudMap.entries()) {
              if (!seenSafeIds.has(safeId)) {
                updated.push(cloudArticle);
              }
            }

            return updated.sort((a, b) => b.publishedTimestamp - a.publishedTimestamp);
          });
        },
        (error) => {
          reportFirestoreFailure(error, OperationType.LIST, bookmarksPath);
        },
      );
    })();

    return () => {
      active = false;
      unsubProfile?.();
      unsubBookmarks?.();
    };
  }, [authReady, ensureUserProfile, reportFirestoreFailure, user]);

  const syncPreferencesToCloud = useCallback(
    async (patch: Partial<Pick<UserPreferences, 'isDarkTheme' | 'fontSizeScale' | 'autoCacheOffline' | 'notificationsEnabled'>>) => {
      if (!user || !user.emailVerified) return;
      const uid = user.uid;
      const ready = await ensureUserProfile(uid, user.displayName, user.email, prefsRef.current);
      if (!ready) return;

      const userPath = `users/${uid}`;
      const payload: Record<string, unknown> = {
        updatedAt: serverTimestamp(),
      };
      if (typeof patch.isDarkTheme === 'boolean') payload.isDarkTheme = patch.isDarkTheme;
      if (typeof patch.fontSizeScale === 'number') {
        payload.fontSizeScale = clampNumber(
          patch.fontSizeScale,
          FIRESTORE_LIMITS.minFontScale,
          FIRESTORE_LIMITS.maxFontScale,
          1.0,
        );
      }
      if (typeof patch.autoCacheOffline === 'boolean') {
        payload.autoCacheOffline = patch.autoCacheOffline;
      }
      if (typeof patch.notificationsEnabled === 'boolean') {
        payload.notificationsEnabled = patch.notificationsEnabled;
      }

      try {
        await updateDoc(doc(db, 'users', uid), payload);
      } catch (error) {
        reportFirestoreFailure(error, OperationType.UPDATE, userPath);
      }
    },
    [ensureUserProfile, reportFirestoreFailure, user],
  );

  const fetchMaritimeWeather = useCallback(async () => {
    try {
      const res = await fetch('/api/weather');
      const ct = res.headers.get('content-type') || '';
      if (res.ok && ct.includes('application/json')) {
        const data = (await res.json()) as MaritimeWeatherInfo;
        setMaritimeWeather(data);
        return;
      }
    } catch {
      // fallback to direct BMKG client fetch below
    }
    const directWeather = await fetchDirectMaritimeWeather();
    setMaritimeWeather(directWeather);
  }, []);

  const mergeSyncedArticles = useCallback((remoteArticles: Article[], resetNonBookmarked = false) => {
    if (!remoteArticles.length) return;
    setArticles((prev) => {
      const bookmarkedIds = new Set(prev.filter((a) => a.isBookmarked).map((a) => a.id));
      const existingMap = new Map<string, Article>();

      for (const item of prev) {
        const isLegacySeed = item.id.startsWith('seed-') || item.imageUrl.startsWith('/src/assets/');
        if (isLegacySeed && !item.isBookmarked) continue;
        if (resetNonBookmarked && !item.isBookmarked) continue;
        existingMap.set(item.id, {
          ...item,
          isHero: false,
        });
      }

      for (const remote of remoteArticles) {
        const prevItem = existingMap.get(remote.id);
        const mergedCategories = Array.from(
          new Set([
            ...(prevItem?.categories ?? (prevItem ? [prevItem.category] : [])),
            ...(remote.categories ?? [remote.category]),
          ]),
        );
        existingMap.set(remote.id, {
          ...remote,
          isHero: remote.isHero || Boolean(prevItem?.isHero),
          categories: mergedCategories,
          isBookmarked: bookmarkedIds.has(remote.id) || bookmarkedIds.has(sanitizeFirestoreId(remote.id)),
        });
      }

      return Array.from(existingMap.values()).sort(
        (a, b) => b.publishedTimestamp - a.publishedTimestamp,
      );
    });
  }, []);

  const fetchCategoryNewsArticles = useCallback(async (category: string): Promise<Article[]> => {
    let fetched: Article[] = [];
    try {
      const params =
        category && category !== 'Beranda' && category !== 'Kabar Terkini'
          ? `?category=${encodeURIComponent(category)}`
          : '';
      const res = await fetch(`/api/news${params}`);
      const ct = res.headers.get('content-type') || '';
      if (res.ok && ct.includes('application/json')) {
        const data = (await res.json()) as { articles?: Article[] };
        fetched = data.articles ?? [];
      }
    } catch {
      // fallback to direct WordPress REST API below
    }

    if (fetched.length === 0) {
      fetched = await fetchDirectWordPressArticles(category);
    }
    return fetched;
  }, []);

  const refreshNews = useCallback(
    async (silent = false, categoryOverride?: string) => {
      const targetCategory = categoryOverride ?? selectedCategory;
      if (!navigator.onLine) {
        setIsOnline(false);
        if (!silent) {
          setStatusBannerMessage(
            `Perangkat offline. Menampilkan ${articles.length} berita tersimpan di cache lokal.`,
          );
        }
        return;
      }

      setIsRefreshing(true);
      try {
        const fetched = await fetchCategoryNewsArticles(targetCategory);

        const isFullFeed =
          !targetCategory || targetCategory === 'Beranda' || targetCategory === 'Kabar Terkini';
        mergeSyncedArticles(fetched, isFullFeed);

        if (isFullFeed) {
          const backgroundCategories = [
            'Maritim',
            'Pendidikan',
            'Sosial & Masyarakat',
            'Ekonomi & Bisnis',
            'Investigasi',
          ];
          void Promise.allSettled(
            backgroundCategories.map((cat) => fetchCategoryNewsArticles(cat)),
          ).then((results) => {
            const combined: Article[] = [];
            for (const result of results) {
              if (result.status === 'fulfilled' && result.value.length > 0) {
                combined.push(...result.value);
              }
            }
            if (combined.length > 0) {
              mergeSyncedArticles(combined, false);
            }
          });
        }

        await fetchMaritimeWeather();
        if (!silent) {
          setStatusBannerMessage(
            `Berhasil menyinkronkan ${fetched.length} berita terbaru untuk mode offline.`,
          );
        }
      } catch {
        if (!silent) {
          setStatusBannerMessage(
            'Menampilkan berita cache lokal. Portal samuderakepri.co.id belum merespons.',
          );
        }
      } finally {
        setIsRefreshing(false);
      }
    },
    [articles.length, fetchCategoryNewsArticles, fetchMaritimeWeather, mergeSyncedArticles, selectedCategory],
  );

  useEffect(() => {
    refreshNews(true, 'Beranda');
    fetchMaritimeWeather();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const selectCategory = useCallback(
    (category: string) => {
      setSelectedCategory(category);
      if (navigator.onLine && category !== 'Beranda') {
        refreshNews(true, category);
      }
    },
    [refreshNews],
  );

  const toggleSearch = useCallback(() => {
    setIsSearchActive((prev) => {
      const next = !prev;
      if (!next) setSearchQuery('');
      return next;
    });
  }, []);

  const toggleBookmark = useCallback(
    (article: Article) => {
      const nextBookmarked = !article.isBookmarked;
      setArticles((prev) =>
        prev.map((item) =>
          item.id === article.id ? { ...item, isBookmarked: nextBookmarked } : item,
        ),
      );
      setStatusBannerMessage(
        nextBookmarked
          ? 'Artikel disimpan ke daftar bacaan offline.'
          : 'Artikel dihapus dari daftar tersimpan.',
      );

      if (user && user.emailVerified) {
        const uid = user.uid;
        const safeArticleId = sanitizeFirestoreId(article.id);
        const bookmarkPath = `users/${uid}/bookmarks/${safeArticleId}`;
        void (async () => {
          const ready = await ensureUserProfile(uid, user.displayName, user.email, prefsRef.current);
          if (!ready) return;

          const bookmarkRef = doc(db, 'users', uid, 'bookmarks', safeArticleId);
          if (nextBookmarked) {
            try {
              await setDoc(bookmarkRef, {
                articleId: safeArticleId,
                userId: uid,
                title: clampString(
                  article.title,
                  FIRESTORE_LIMITS.maxTitleLength,
                  'Berita Samudera Kepri',
                ),
                excerpt: clampString(article.excerpt, FIRESTORE_LIMITS.maxExcerptLength, ''),
                category: clampString(
                  article.category,
                  FIRESTORE_LIMITS.maxCategoryLength,
                  'Kabar Terkini',
                ),
                region: clampString(article.region, FIRESTORE_LIMITS.maxRegionLength, 'Kepri'),
                imageUrl: clampString(article.imageUrl, FIRESTORE_LIMITS.maxUrlLength, ''),
                articleUrl: clampString(
                  article.articleUrl,
                  FIRESTORE_LIMITS.maxUrlLength,
                  'https://www.samuderakepri.co.id',
                ),
                author: clampString(
                  article.author,
                  FIRESTORE_LIMITS.maxAuthorLength,
                  'Redaksi Samudera Kepri',
                ),
                publishedLabel: clampString(
                  article.publishedLabel,
                  FIRESTORE_LIMITS.maxPublishedLabelLength,
                  '',
                ),
                publishedTimestamp: clampNumber(
                  article.publishedTimestamp,
                  0,
                  Number.MAX_SAFE_INTEGER,
                  Date.now(),
                ),
                readTimeMinutes: clampNumber(
                  article.readTimeMinutes,
                  FIRESTORE_LIMITS.minReadTime,
                  FIRESTORE_LIMITS.maxReadTime,
                  3,
                ),
                isInvestigative: Boolean(article.isInvestigative),
                isExclusive: Boolean(article.isExclusive),
                savedAt: serverTimestamp(),
              });
            } catch (error) {
              reportFirestoreFailure(error, OperationType.CREATE, bookmarkPath);
            }
          } else {
            try {
              await deleteDoc(bookmarkRef);
            } catch (error) {
              reportFirestoreFailure(error, OperationType.DELETE, bookmarkPath);
            }
          }
        })();
      }
    },
    [ensureUserProfile, reportFirestoreFailure, user],
  );

  const clearNonBookmarkedCache = useCallback(() => {
    setArticles((prev) => {
      const kept = prev.filter((a) => a.isBookmarked);
      return kept.length > 0 ? kept : getInitialSeedArticles();
    });
    setStatusBannerMessage('Cache sementara dibersihkan. Artikel tersimpan tetap aman.');
  }, []);

  const setDarkTheme = useCallback(
    (isDarkTheme: boolean) => {
      setPreferences((p) => ({ ...p, isDarkTheme }));
      void syncPreferencesToCloud({ isDarkTheme });
    },
    [syncPreferencesToCloud],
  );

  const setFontSizeScale = useCallback(
    (fontSizeScale: number) => {
      const clamped = clampNumber(
        fontSizeScale,
        FIRESTORE_LIMITS.minFontScale,
        FIRESTORE_LIMITS.maxFontScale,
        1.0,
      );
      setPreferences((p) => ({ ...p, fontSizeScale: clamped }));
      void syncPreferencesToCloud({ fontSizeScale: clamped });
    },
    [syncPreferencesToCloud],
  );

  const setAutoCacheOffline = useCallback(
    (autoCacheOffline: boolean) => {
      setPreferences((p) => ({ ...p, autoCacheOffline }));
      void syncPreferencesToCloud({ autoCacheOffline });
    },
    [syncPreferencesToCloud],
  );

  const setNotificationsEnabled = useCallback(
    (notificationsEnabled: boolean) => {
      setPreferences((p) => ({ ...p, notificationsEnabled }));
      void syncPreferencesToCloud({ notificationsEnabled });
    },
    [syncPreferencesToCloud],
  );

  const grantGelarFaktaAccess = useCallback(() => {
    setPreferences((p) => ({ ...p, hasGelarFaktaAccess: true }));
    setStatusBannerMessage('Akses Penuh Laporan Gelar Fakta aktif!');

    if (user && user.emailVerified) {
      const uid = user.uid;
      const userPath = `users/${uid}`;
      void (async () => {
        const ready = await ensureUserProfile(uid, user.displayName, user.email, {
          ...prefsRef.current,
          hasGelarFaktaAccess: true,
        });
        if (!ready) return;
        try {
          await updateDoc(doc(db, 'users', uid), {
            hasGelarFaktaAccess: true,
            updatedAt: serverTimestamp(),
          });
        } catch (error) {
          reportFirestoreFailure(error, OperationType.UPDATE, userPath);
        }
      })();
    }
  }, [ensureUserProfile, reportFirestoreFailure, user]);

  const { heroArticle, filteredArticles, investigativeArticles, bookmarkedArticles } =
    useMemo(() => {
      const queryTrim = searchQuery.trim().toLowerCase();
      const isAllFeed = selectedCategory === 'Beranda' || selectedCategory === 'Kabar Terkini';

      const matching = articles.filter((article) => {
        const selectedLower = selectedCategory.toLowerCase();
        const matchesCategory =
          isAllFeed ||
          article.category.toLowerCase() === selectedLower ||
          Boolean(article.categories?.some((c) => c.toLowerCase() === selectedLower)) ||
          (selectedCategory === 'Investigasi' && article.isInvestigative);

        const matchesSearch =
          !queryTrim ||
          article.title.toLowerCase().includes(queryTrim) ||
          article.excerpt.toLowerCase().includes(queryTrim) ||
          article.region.toLowerCase().includes(queryTrim) ||
          article.category.toLowerCase().includes(queryTrim);

        return matchesCategory && matchesSearch;
      });

      const hero =
        selectedCategory === 'Beranda' && !queryTrim
          ? matching.find((a) => a.isHero) ?? matching[0] ?? null
          : null;

      const feed = hero ? matching.filter((a) => a.id !== hero.id) : matching;
      const investigative = articles.filter(
        (a) => a.isInvestigative || a.category === 'Investigasi',
      );
      const bookmarked = articles.filter((a) => a.isBookmarked);

      return {
        heroArticle: hero,
        filteredArticles: feed,
        investigativeArticles: investigative,
        bookmarkedArticles: bookmarked,
      };
    }, [articles, searchQuery, selectedCategory]);

  return {
    categories: NEWS_CATEGORIES,
    allArticles: articles,
    filteredArticles,
    heroArticle,
    investigativeArticles,
    bookmarkedArticles,
    selectedCategory,
    searchQuery,
    isSearchActive,
    isRefreshing,
    isOnline,
    statusBannerMessage,
    maritimeWeather,
    preferences,
    selectCategory,
    toggleSearch,
    setSearchQuery,
    refreshNews,
    clearStatusMessage: () => setStatusBannerMessage(null),
    toggleBookmark,
    clearNonBookmarkedCache,
    setDarkTheme,
    setFontSizeScale,
    setAutoCacheOffline,
    setNotificationsEnabled,
    grantGelarFaktaAccess,
  };
}
