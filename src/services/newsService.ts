import { Article, MaritimeWeatherInfo } from '../types/news';

const WP_BASE = 'https://www.samuderakepri.co.id';
const BMKG_URL = 'https://api.bmkg.go.id/publik/prakiraan-cuaca?adm4=21.71.01.1001';

let wpCategoryCache: Record<string, number> = {};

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

function resolveBestCategory(rawCategories: string[], fallbackText: string): string {
  const combined = `${rawCategories.join(' ')} ${fallbackText}`.toLowerCase();
  if (combined.includes('investigasi') || combined.includes('gelar fakta')) return 'Investigasi';
  if (combined.includes('politik') || combined.includes('pemerintah') || combined.includes('nasional') || combined.includes('presiden') || combined.includes('dprd')) {
    return 'Politik & Pemerintahan';
  }
  if (combined.includes('ekonomi') || combined.includes('bisnis') || combined.includes('umkm') || combined.includes('investasi') || combined.includes('saham')) {
    return 'Ekonomi & Bisnis';
  }
  if (combined.includes('hukum') || combined.includes('kriminal') || combined.includes('kejaksaan') || combined.includes('kejari') || combined.includes('polri') || combined.includes('kasasi')) {
    return 'Hukum & Kriminal';
  }
  if (combined.includes('pendidikan') || combined.includes('kampus') || combined.includes('sekolah') || combined.includes('beasiswa') || combined.includes('pelajar') || combined.includes('mahasiswa') || combined.includes('guru')) {
    return 'Pendidikan';
  }
  if (combined.includes('maritim') || combined.includes('kelautan') || combined.includes('nelayan') || combined.includes('pelayaran') || combined.includes('pelaut') || combined.includes('transportasi') || combined.includes('pelabuhan')) {
    return 'Maritim';
  }
  if (combined.includes('sosial') || combined.includes('masyarakat') || combined.includes('desa') || combined.includes('sejarah') || combined.includes('budaya') || combined.includes('lingkungan')) {
    return 'Sosial & Masyarakat';
  }
  return 'Kabar Terkini';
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

async function ensureWpCategories(): Promise<Record<string, number>> {
  if (Object.keys(wpCategoryCache).length > 0) return wpCategoryCache;
  try {
    const res = await fetch(`${WP_BASE}/wp-json/wp/v2/categories?per_page=50`, {
      signal: AbortSignal.timeout(8000),
    });
    if (!res.ok) return {};
    const list = (await res.json()) as Array<{ id?: number; slug?: string; name?: string }>;
    const map: Record<string, number> = {};
    for (const item of list) {
      const id = item.id ?? -1;
      if (id <= 0) continue;
      const slug = (item.slug ?? '').toLowerCase();
      const name = cleanHtml(item.name ?? '').toLowerCase();
      if (slug) map[slug] = id;
      if (name) map[name] = id;
    }
    wpCategoryCache = map;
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

interface WpPostRaw {
  id?: number;
  title?: { rendered?: string };
  excerpt?: { rendered?: string };
  content?: { rendered?: string };
  link?: string;
  date_gmt?: string;
  date?: string;
  _embedded?: {
    author?: Array<{ name?: string }>;
    'wp:featuredmedia'?: Array<{
      source_url?: string;
      media_details?: {
        sizes?: {
          large?: { source_url?: string };
          medium_large?: { source_url?: string };
          full?: { source_url?: string };
        };
      };
    }>;
    'wp:term'?: Array<Array<{ taxonomy?: string; name?: string }>>;
  };
}

export async function fetchDirectWordPressArticles(category: string): Promise<Article[]> {
  const isAll = !category || category === 'Beranda' || category === 'Kabar Terkini';
  let categoryIds: number[] = [];
  if (!isAll) {
    const map = await ensureWpCategories();
    categoryIds = findMatchingWpCategoryIds(category, map);
  }

  const perPage = categoryIds.length > 0 ? 25 : 30;
  let url = `${WP_BASE}/wp-json/wp/v2/posts?_embed&per_page=${perPage}`;
  if (categoryIds.length > 0) {
    url += `&categories=${categoryIds.join(',')}`;
  }

  const res = await fetch(url, { signal: AbortSignal.timeout(12000) });
  if (!res.ok) {
    throw new Error(`WP HTTP ${res.status}`);
  }

  const posts = (await res.json()) as WpPostRaw[];
  const now = Date.now();
  const forcedCategory = !isAll && categoryIds.length > 0 ? category : undefined;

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
        isHero: categoryIds.length === 0 && index === 0,
        isInvestigative,
        isExclusive: false,
        isBookmarked: false,
        isCachedOffline: true,
        cachedAt: now,
      };
    })
    .filter((a) => Boolean(a.title));
}

export async function fetchDirectMaritimeWeather(): Promise<MaritimeWeatherInfo> {
  try {
    const response = await fetch(BMKG_URL, { signal: AbortSignal.timeout(8000) });
    if (response.ok) {
      const json = (await response.json()) as {
        data?: Array<{
          cuaca?: Array<Array<{ weather_desc?: string; t?: number; ws?: number; wd?: string }>>;
        }>;
      };
      const current = json?.data?.[0]?.cuaca?.[0]?.[0];
      if (current) {
        const weatherDesc = current.weather_desc || 'Berawan';
        const temp = Math.round(Number(current.t ?? 29));
        const windSpeed = Math.round(Number(current.ws ?? 12));
        const windDir = current.wd || 'Barat Laut';
        return {
          areaName: 'Perairan Batam, Bintan & Kepri',
          condition: weatherDesc,
          temperature: `${temp}°C`,
          windInfo: `Angin ${windSpeed} km/jam (${windDir}) • Cek peringatan gelombang BMKG`,
          sourceLabel: 'BMKG Terbuka (Live)',
          isLiveFromBmkg: true,
        };
      }
    }
  } catch {
    // fallback below
  }

  return {
    areaName: 'Perairan Kepri (Natuna, Anambas, Bintan, Batam)',
    condition: 'Info Keselamatan Pelayaran',
    temperature: '28°–31°C',
    windInfo: 'Pantau tinggi gelombang & arah angin terkini di portal resmi Maritim BMKG.',
    sourceLabel: 'Panduan Maritim BMKG',
    isLiveFromBmkg: false,
  };
}
