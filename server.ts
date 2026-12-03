import express from 'express';
import http from 'http';
import path from 'path';
import { fileURLToPath } from 'url';
import { createServer as createViteServer } from 'vite';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

const PORT = 3000;
const WP_BASE = 'https://www.samuderakepri.co.id';
const BMKG_URL = 'https://api.bmkg.go.id/publik/prakiraan-cuaca?adm4=21.71.01.1001';

let wpCategoryIdCache: Record<string, number> = {};

function decodeHtmlEntities(input: string): string {
  return input
    .replace(/&#(\d+);/g, (_, dec) => String.fromCharCode(Number(dec)))
    .replace(/&#x([0-9a-fA-F]+);/g, (_, hex) => String.fromCharCode(parseInt(hex, 16)))
    .replace(/&nbsp;/gi, ' ')
    .replace(/&amp;/gi, '&')
    .replace(/&lt;/gi, '<')
    .replace(/&gt;/gi, '>')
    .replace(/&quot;/gi, '"')
    .replace(/&#039;|&apos;|&rsquo;|&lsquo;/gi, "'")
    .replace(/&rdquo;|&ldquo;/gi, '"')
    .replace(/&ndash;/gi, '–')
    .replace(/&mdash;/gi, '—')
    .replace(/&hellip;/gi, '...');
}

function cleanHtml(html: string): string {
  if (!html) return '';
  return decodeHtmlEntities(html.replace(/<[^>]*>/g, ' '))
    .replace(/\s+/g, ' ')
    .trim();
}

function cleanHtmlParagraphs(html: string): string {
  if (!html) return '';
  const spaced = html
    .replace(/<\/p>|<\/div>|<\/h[1-6]>|<br\s*\/?>/gi, '\n\n')
    .replace(/<[^>]*>/g, '');
  return decodeHtmlEntities(spaced)
    .replace(/[ \t]+\n/g, '\n')
    .replace(/\n{3,}/g, '\n\n')
    .trim();
}

function normalizeSiteImageUrl(rawUrl: string): string {
  const trimmed = rawUrl.trim();
  if (!trimmed) return '';
  if (trimmed.startsWith('//')) return `https:${trimmed}`;
  if (trimmed.startsWith('http://samuderakepri.co.id') || trimmed.startsWith('http://www.samuderakepri.co.id')) {
    return trimmed.replace(/^http:\/\//i, 'https://');
  }
  return trimmed;
}

function extractFirstImageUrl(html: string): string {
  const attrMatch =
    html.match(/<img[^>]+(?:data-src|data-lazy-src|src)=["']([^"']+)["']/i) ||
    html.match(/<img[^>]+srcset=["']([^"'\s,]+)/i);
  const candidate = attrMatch?.[1] || '';
  if (!candidate || candidate.startsWith('data:image/')) return '';
  return normalizeSiteImageUrl(candidate);
}

function normalizeCategory(raw: string): string {
  const lower = raw.toLowerCase();
  if (lower.includes('investigasi') || lower.includes('gelar fakta')) return 'Investigasi';
  if (
    lower.includes('politik') ||
    lower.includes('pemerintah') ||
    lower.includes('nasional') ||
    lower.includes('presiden') ||
    lower.includes('dprd')
  ) {
    return 'Politik & Pemerintahan';
  }
  if (lower.includes('ekonomi') || lower.includes('bisnis') || lower.includes('investasi')) {
    return 'Ekonomi & Bisnis';
  }
  if (
    lower.includes('hukum') ||
    lower.includes('kriminal') ||
    lower.includes('kasasi') ||
    lower.includes('kejari')
  ) {
    return 'Hukum & Kriminal';
  }
  if (lower.includes('pendidikan') || lower.includes('sekolah') || lower.includes('kampus') || lower.includes('pelajar') || lower.includes('mahasiswa') || lower.includes('guru') || lower.includes('beasiswa')) {
    return 'Pendidikan';
  }
  if (lower.includes('maritim') || lower.includes('kelautan') || lower.includes('nelayan') || lower.includes('pelaut') || lower.includes('kapal') || lower.includes('pelabuhan') || lower.includes('transportasi')) {
    return 'Maritim';
  }
  if (lower.includes('sosial') || lower.includes('masyarakat') || lower.includes('budaya')) {
    return 'Sosial & Masyarakat';
  }
  return 'Kabar Terkini';
}

function resolveBestCategory(rawCategories: string[], fallbackText: string): string {
  const combined = rawCategories.join(' ').toLowerCase();
  if (combined.includes('investigasi') || combined.includes('gelar fakta')) return 'Investigasi';
  if (combined.includes('politik') || combined.includes('pemerintah') || combined.includes('nasional')) {
    return 'Politik & Pemerintahan';
  }
  if (combined.includes('ekonomi') || combined.includes('bisnis') || combined.includes('umkm') || combined.includes('investasi') || combined.includes('saham')) {
    return 'Ekonomi & Bisnis';
  }
  if (
    combined.includes('hukum') ||
    combined.includes('kriminal') ||
    combined.includes('kejaksaan') ||
    combined.includes('polri')
  ) {
    return 'Hukum & Kriminal';
  }
  if (combined.includes('pendidikan') || combined.includes('kampus') || combined.includes('sekolah')) {
    return 'Pendidikan';
  }
  if (
    combined.includes('maritim') ||
    combined.includes('kelautan') ||
    combined.includes('nelayan') ||
    combined.includes('pelayaran') ||
    combined.includes('transportasi')
  ) {
    return 'Maritim';
  }
  if (combined.includes('sosial') || combined.includes('masyarakat') || combined.includes('desa') || combined.includes('sejarah') || combined.includes('budaya')) {
    return 'Sosial & Masyarakat';
  }
  return normalizeCategory(fallbackText);
}

function collectArticleCategories(
  wpCategories: string[],
  primaryCategory: string,
  forcedCategory?: string,
): string[] {
  const set = new Set<string>([primaryCategory]);
  if (forcedCategory) set.add(forcedCategory);
  for (const raw of wpCategories) {
    const lower = raw.toLowerCase();
    if (lower.includes('investigasi') || lower.includes('gelar fakta')) set.add('Investigasi');
    if (lower.includes('politik') || lower.includes('pemerintah') || lower.includes('nasional')) {
      set.add('Politik & Pemerintahan');
    }
    if (lower.includes('ekonomi') || lower.includes('bisnis') || lower.includes('investasi') || lower.includes('saham')) {
      set.add('Ekonomi & Bisnis');
    }
    if (lower.includes('hukum') || lower.includes('kriminal')) set.add('Hukum & Kriminal');
    if (lower.includes('pendidikan') || lower.includes('sekolah') || lower.includes('kampus')) {
      set.add('Pendidikan');
    }
    if (lower.includes('maritim') || lower.includes('kelautan') || lower.includes('transportasi')) {
      set.add('Maritim');
    }
    if (lower.includes('sosial') || lower.includes('masyarakat') || lower.includes('budaya') || lower.includes('lingkungan')) {
      set.add('Sosial & Masyarakat');
    }
  }
  return Array.from(set);
}

function matchRegionToken(lower: string): string | null {
  if (lower.includes('batam')) return 'Batam';
  if (lower.includes('bintan')) return 'Bintan';
  if (lower.includes('tanjungpinang')) return 'Tanjungpinang';
  if (lower.includes('karimun') || lower.includes('kundur') || lower.includes('gemuruh')) return 'Karimun';
  if (lower.includes('natuna')) return 'Natuna';
  if (lower.includes('anambas') || lower.includes('tarempa')) return 'Anambas';
  if (lower.includes('lingga')) return 'Lingga';
  if (lower.includes('nasional') || lower.includes('presiden') || lower.includes('jakarta')) return 'Nasional';
  return null;
}

function detectKepriRegion(title: string, bodyText: string, categories: string[] = []): string {
  return (
    matchRegionToken(`${title} ${categories.join(' ')}`.toLowerCase()) ??
    matchRegionToken(bodyText.slice(0, 260).toLowerCase()) ??
    'Kepri'
  );
}

function formatRelativeLabel(timestamp: number): string {
  const diffMinutes = Math.floor((Date.now() - timestamp) / 60_000);
  if (diffMinutes < 1) return 'Baru saja';
  if (diffMinutes < 60) return `${diffMinutes} Menit Lalu`;
  if (diffMinutes < 1440) return `${Math.floor(diffMinutes / 60)} Jam Lalu`;
  if (diffMinutes < 10080) return `${Math.floor(diffMinutes / 1440)} Hari Lalu`;
  return new Intl.DateTimeFormat('id-ID', {
    day: '2-digit',
    month: 'short',
    year: 'numeric',
  }).format(new Date(timestamp));
}

async function ensureWpCategoriesLoaded(): Promise<Record<string, number>> {
  if (Object.keys(wpCategoryIdCache).length > 0) return wpCategoryIdCache;
  try {
    const res = await fetch(`${WP_BASE}/wp-json/wp/v2/categories?per_page=50`, {
      headers: { 'User-Agent': 'SamuderaKepriWeb/2.0' },
      signal: AbortSignal.timeout(10000),
    });
    if (!res.ok) return {};
    const arr = (await res.json()) as Array<{ id?: number; slug?: string; name?: string }>;
    const map: Record<string, number> = {};
    for (const obj of arr) {
      const id = obj.id ?? -1;
      const slug = (obj.slug ?? '').toLowerCase();
      const name = cleanHtml(obj.name ?? '').toLowerCase();
      if (id > 0) {
        if (slug) map[slug] = id;
        if (name) map[name] = id;
      }
    }
    wpCategoryIdCache = map;
    return map;
  } catch {
    return {};
  }
}

function findMatchingWpCategoryIds(categoryName: string, map: Record<string, number>): number[] {
  const keywordsMap: Record<string, string[]> = {
    Investigasi: ['investigasi', 'gelar-fakta', 'gelar fakta'],
    'Politik & Pemerintahan': ['politik-pemerintahan', 'politik', 'pemerintahan', 'nasional'],
    'Ekonomi & Bisnis': ['ekonomi-maritim', 'investasi-saham', 'ekonomi-bisnis', 'ekonomi', 'bisnis'],
    'Hukum & Kriminal': ['hukum-kriminal', 'hukum', 'kriminal'],
    Pendidikan: ['pendidikan', 'kegiatan-sekolah', 'edukasi'],
    'Sosial & Masyarakat': ['lingkungan-dan-sosial', 'sejarah-budaya', 'sosial-masyarakat', 'sosial'],
    Maritim: ['ekonomi-maritim', 'transportasi', 'maritim', 'kelautan', 'perikanan'],
  };
  const keywords = keywordsMap[categoryName] ?? [];
  const ids = new Set<number>();
  for (const kw of keywords) {
    if (map[kw] !== undefined) ids.add(map[kw]);
    for (const [key, id] of Object.entries(map)) {
      if (key.includes(kw)) {
        ids.add(id);
      }
    }
  }
  return Array.from(ids);
}

async function fetchFromWordPressApi(perPage: number, categoryIds: number[] | null, forcedCategory?: string) {
  let url = `${WP_BASE}/wp-json/wp/v2/posts?_embed&per_page=${perPage}`;
  if (categoryIds && categoryIds.length > 0) {
    url += `&categories=${categoryIds.join(',')}`;
  }

  const res = await fetch(url, {
    headers: { 'User-Agent': 'SamuderaKepriWeb/2.0' },
    signal: AbortSignal.timeout(12000),
  });
  if (!res.ok) {
    throw new Error(`HTTP ${res.status}`);
  }

  const posts = (await res.json()) as Array<any>;
  const now = Date.now();

  return posts
    .map((obj, index) => {
      const id = `wp-${obj.id ?? index}`;
      const title = cleanHtml(obj.title?.rendered ?? '');
      const excerpt = cleanHtml(obj.excerpt?.rendered ?? '');
      const rawContent = obj.content?.rendered ?? '';
      const content = cleanHtmlParagraphs(rawContent) || excerpt;
      const link = obj.link || WP_BASE;
      const dateStr = obj.date_gmt || obj.date || '';
      const parsedDate = dateStr ? Date.parse(dateStr.endsWith('Z') ? dateStr : `${dateStr}Z`) : now;
      const timestamp = Number.isNaN(parsedDate) ? now : parsedDate;

      const embedded = obj._embedded;
      const authorName = embedded?.author?.[0]?.name?.trim() || 'Redaksi Samudera Kepri';
      const media = embedded?.['wp:featuredmedia']?.[0];
      const featuredUrl =
        media?.source_url ||
        media?.media_details?.sizes?.large?.source_url ||
        media?.media_details?.sizes?.medium_large?.source_url ||
        media?.media_details?.sizes?.full?.source_url ||
        '';
      const imageUrl = normalizeSiteImageUrl(featuredUrl) || extractFirstImageUrl(rawContent);

      const wpCategories: string[] = [];
      const terms = embedded?.['wp:term'] ?? [];
      for (const group of terms) {
        if (!Array.isArray(group)) continue;
        for (const term of group) {
          if (term?.taxonomy === 'category' || term?.taxonomy === 'post_tag') {
            const name = cleanHtml(term.name ?? '');
            if (name && name.toLowerCase() !== 'uncategorized') {
              wpCategories.push(name);
            }
          }
        }
      }

      const normalizedCategory = forcedCategory || resolveBestCategory(wpCategories, `${title} ${excerpt}`);
      const categories = collectArticleCategories(wpCategories, normalizedCategory, forcedCategory);
      const isInvestigative =
        wpCategories.some(
          (c) =>
            c.toLowerCase().includes('investigasi') ||
            c.toLowerCase().includes('gelar fakta') ||
            c.toLowerCase().includes('hukum'),
        ) ||
        normalizedCategory === 'Investigasi' ||
        normalizedCategory === 'Hukum & Kriminal' ||
        /investigasi|gelar fakta|bpk/i.test(title);

      const wordCount = content.split(/\s+/).filter(Boolean).length;
      const readTimeMinutes = Math.max(2, Math.floor(wordCount / 180) + 1);

      return {
        id,
        title,
        excerpt: excerpt || content.slice(0, 150),
        content,
        category: normalizedCategory,
        categories,
        region: detectKepriRegion(title, content, wpCategories),
        imageUrl,
        articleUrl: link,
        author: authorName,
        publishedLabel: formatRelativeLabel(timestamp),
        publishedTimestamp: timestamp,
        readTimeMinutes,
        isHero: (!categoryIds || categoryIds.length === 0) && index === 0,
        isInvestigative,
        isExclusive: false,
        isBookmarked: false,
        isCachedOffline: true,
        cachedAt: now,
      };
    })
    .filter((a) => Boolean(a.title));
}

async function fetchFromRssFeed() {
  const res = await fetch(`${WP_BASE}/feed/`, {
    headers: { 'User-Agent': 'SamuderaKepriWeb/2.0' },
    signal: AbortSignal.timeout(12000),
  });
  if (!res.ok) {
    throw new Error(`RSS HTTP ${res.status}`);
  }
  const xml = await res.text();
  const items = [...xml.matchAll(/<item>([\s\S]*?)<\/item>/gi)];
  const now = Date.now();

  const extractTag = (block: string, tag: string) => {
    const match = block.match(new RegExp(`<${tag}[^>]*>([\\s\\S]*?)<\\/${tag}>`, 'i'));
    if (!match) return '';
    return match[1].replace(/^<!\[CDATA\[|\]\]>$/g, '').trim();
  };

  return items
    .map((m, idx) => {
      const block = m[1];
      const title = cleanHtml(extractTag(block, 'title'));
      const link = extractTag(block, 'link') || WP_BASE;
      const description = extractTag(block, 'description');
      const contentEncoded = extractTag(block, 'content:encoded');
      const pubDate = extractTag(block, 'pubDate');
      const creator = cleanHtml(extractTag(block, 'dc:creator')) || 'Redaksi Samudera Kepri';

      const cats = [...block.matchAll(/<category[^>]*>([\s\S]*?)<\/category>/gi)].map((c) =>
        cleanHtml(c[1].replace(/^<!\[CDATA\[|\]\]>$/g, '')),
      );
      const mediaMatch = block.match(/<(?:media:content|enclosure)[^>]+url=["']([^"']+)["']/i);
      const rawHtml = contentEncoded || description;
      const imageUrl = normalizeSiteImageUrl(mediaMatch?.[1] || '') || extractFirstImageUrl(rawHtml);

      const fullBody = cleanHtmlParagraphs(rawHtml);
      const excerpt = cleanHtml(description) || fullBody.slice(0, 150);
      const parsedTime = pubDate ? Date.parse(pubDate) : now;
      const timestamp = Number.isNaN(parsedTime) ? now : parsedTime;
      const normCat = resolveBestCategory(cats, `${title} ${excerpt}`);
      const isInvestigative =
        normCat === 'Investigasi' ||
        normCat === 'Hukum & Kriminal' ||
        cats.some((c) => /investigasi|gelar fakta/i.test(c));

      return {
        id: `rss-${idx}-${encodeURIComponent(link).slice(-16)}`,
        title,
        excerpt,
        content: fullBody || excerpt,
        category: normCat,
        region: detectKepriRegion(title, fullBody, cats),
        imageUrl,
        articleUrl: link,
        author: creator,
        publishedLabel: formatRelativeLabel(timestamp),
        publishedTimestamp: timestamp,
        readTimeMinutes: Math.max(2, Math.floor(fullBody.split(/\s+/).length / 180) + 1),
        isHero: idx === 0,
        isInvestigative,
        isExclusive: false,
        isBookmarked: false,
        isCachedOffline: true,
        cachedAt: now,
      };
    })
    .filter((a) => Boolean(a.title));
}

async function startServer() {
  const app = express();
  const httpServer = http.createServer(app);

  app.get('/api/news', async (req, res) => {
    const category = typeof req.query.category === 'string' ? req.query.category : '';
    try {
      if (!category || category === 'Beranda' || category === 'Kabar Terkini') {
        try {
          const articles = await fetchFromWordPressApi(30, null);
          if (articles.length > 0) {
            return res.json({ source: 'wordpress', articles });
          }
        } catch {
          // fallback to RSS
        }
        const rssArticles = await fetchFromRssFeed();
        return res.json({ source: 'rss', articles: rssArticles });
      }

      const categoryMap = await ensureWpCategoriesLoaded();
      const matchedIds = findMatchingWpCategoryIds(category, categoryMap);
      const articles =
        matchedIds.length > 0
          ? await fetchFromWordPressApi(25, matchedIds, category)
          : await fetchFromWordPressApi(30, null);
      return res.json({ source: 'wordpress', articles });
    } catch (error) {
      return res.status(502).json({
        error: 'Portal samuderakepri.co.id belum merespons.',
        details: error instanceof Error ? error.message : 'Unknown error',
      });
    }
  });

  app.get('/api/weather', async (_req, res) => {
    try {
      const response = await fetch(BMKG_URL, {
        headers: { 'User-Agent': 'SamuderaKepriWeb/2.0' },
        signal: AbortSignal.timeout(8000),
      });
      if (response.ok) {
        const json = (await response.json()) as any;
        const current = json?.data?.[0]?.cuaca?.[0]?.[0];
        if (current) {
          const weatherDesc = current.weather_desc || 'Berawan';
          const temp = Math.round(Number(current.t ?? 29));
          const windSpeed = Math.round(Number(current.ws ?? 12));
          const windDir = current.wd || 'Barat Laut';
          return res.json({
            areaName: 'Perairan Batam, Bintan & Kepri',
            condition: weatherDesc,
            temperature: `${temp}°C`,
            windInfo: `Angin ${windSpeed} km/jam (${windDir}) • Cek peringatan gelombang BMKG`,
            sourceLabel: 'BMKG Terbuka (Live)',
            isLiveFromBmkg: true,
          });
        }
      }
    } catch {
      // fallback below
    }

    return res.json({
      areaName: 'Perairan Kepri (Natuna, Anambas, Bintan, Batam)',
      condition: 'Info Keselamatan Pelayaran',
      temperature: '28°–31°C',
      windInfo: 'Pantau tinggi gelombang & arah angin terkini di portal resmi Maritim BMKG.',
      sourceLabel: 'Panduan Maritim BMKG',
      isLiveFromBmkg: false,
    });
  });

  app.get('/api/media', async (req, res) => {
    const rawUrl = typeof req.query.url === 'string' ? req.query.url : '';
    try {
      const parsed = new URL(rawUrl);
      const allowedHost =
        parsed.hostname === 'www.samuderakepri.co.id' || parsed.hostname === 'samuderakepri.co.id';
      if (!allowedHost || parsed.protocol !== 'https:') {
        return res.status(400).end();
      }
      const upstream = await fetch(parsed.toString(), {
        headers: {
          'User-Agent': 'SamuderaKepriWeb/2.0',
          Referer: `${WP_BASE}/`,
        },
        signal: AbortSignal.timeout(10000),
      });
      if (!upstream.ok) {
        return res.status(upstream.status).end();
      }
      const contentType = upstream.headers.get('content-type') || 'image/webp';
      if (!contentType.startsWith('image/')) {
        return res.status(415).end();
      }
      const buffer = Buffer.from(await upstream.arrayBuffer());
      res.setHeader('Content-Type', contentType);
      res.setHeader('Cache-Control', 'public, max-age=86400');
      return res.send(buffer);
    } catch {
      return res.status(502).end();
    }
  });

  if (process.env.NODE_ENV !== 'production') {
    const isHmrDisabled = process.env.DISABLE_HMR === 'true';
    const vite = await createViteServer({
      server: {
        middlewareMode: true,
        allowedHosts: true,
        ws: { server: httpServer },
        hmr: isHmrDisabled ? false : { server: httpServer },
      },
      appType: 'spa',
    });
    app.use(vite.middlewares);
  } else {
    const distPath = path.resolve(__dirname, 'dist');
    app.use(express.static(distPath));
    app.get('*', (_req, res) => {
      res.sendFile(path.join(distPath, 'index.html'));
    });
  }

  httpServer.listen(PORT, '0.0.0.0', () => {
    console.log(`Samudera Kepri server running on http://0.0.0.0:${PORT}`);
  });
}

startServer();
