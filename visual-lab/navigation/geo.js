// Konum haritası için karo (tile) hesapları: Web Mercator, 256 px karolar.
export const TILE = 256;

// Enlem/boylamın verilen yakınlaştırmadaki kesirli karo koordinatı.
export function tileXY(lat, lon, z) {
  const n = 2 ** z, r = (Math.max(-85.0511, Math.min(85.0511, lat)) * Math.PI) / 180;
  return { x: ((lon + 180) / 360) * n, y: ((1 - Math.log(Math.tan(r) + 1 / Math.cos(r)) / Math.PI) / 2) * n };
}

// Kesirli yakınlaştırmada kutuyu kaplayan karolar: karo seviyesi floor(z), ölçek 2^(z-floor z).
// Dönen her karonun ekrandaki sol/üst konumu ve boyutu (px) vardır; merkez nokta kutunun ortasına düşer.
export function tilesFor(lat, lon, z, w, h) {
  const zi = Math.max(0, Math.floor(z)), scale = 2 ** (z - zi), n = 2 ** zi, size = TILE * scale;
  const { x, y } = tileXY(lat, lon, zi), cx = x * TILE, cy = y * TILE;
  const i0 = Math.floor((cx - w / 2 / scale) / TILE), i1 = Math.floor((cx + w / 2 / scale) / TILE);
  const j0 = Math.floor((cy - h / 2 / scale) / TILE), j1 = Math.floor((cy + h / 2 / scale) / TILE);
  const tiles = [];
  for (let j = j0; j <= j1; j++) for (let i = i0; i <= i1; i++) {
    if (j < 0 || j >= n || i1 - i0 > 40) continue;
    const tx = ((i % n) + n) % n;
    tiles.push({ key: `${zi}/${i}/${j}`, z: zi, x: tx, y: j, left: w / 2 + (i * TILE - cx) * scale, top: h / 2 + (j * TILE - cy) * scale, size });
  }
  return tiles;
}

// Geriye uyum: tam sayı yakınlaştırmada aynı yerleşim.
export const tileGrid = (lat, lon, z, w, h) => tilesFor(lat, lon, z, w, h);

// Web Mercator'da normalize (0..1) konum ve tersi: uçuş animasyonunda merkez buradan ara değerlenir.
export function toUnit(lat, lon) { const { x, y } = tileXY(lat, lon, 0); return { x, y }; }
export function fromUnit(x, y) {
  const lon = x * 360 - 180, lat = (Math.atan(Math.sinh(Math.PI * (1 - 2 * y))) * 180) / Math.PI;
  return { lat, lon };
}

// Genişliği `span` derece olan bölgeyi `w` piksele sığdıran yakınlaştırma.
export const zoomForSpan = (span, w) => Math.log2((w * 360) / (Math.max(span, 1e-6) * TILE));

// Dünya → ülke → şehir → yer: uçuş durakları. place: { lat, lon, country_code, bbox? }
export function flyStages(place, w, h) {
  const zWorld = Math.max(0.6, Math.log2(Math.min(w, h * 1.6) / TILE));
  const stages = [{ lat: 28, lon: 25, z: zWorld, label: 'Dünya' }];
  if (place.country_code === 'tr') stages.push({ lat: 39.0, lon: 35.3, z: zoomForSpan(21, w * 0.9), label: 'Türkiye' });
  else stages.push({ lat: place.lat, lon: place.lon, z: 4.5, label: place.country || 'Ülke' });
  if (place.city) stages.push({ lat: place.lat, lon: place.lon, z: 11, label: place.city });
  let zEnd = 16;
  if (place.bbox) {
    const [s, n, wv, e] = place.bbox, span = Math.max(Math.abs(e - wv), Math.abs(n - s) * 1.4);
    zEnd = Math.min(17, Math.max(place.city ? 12 : 6, zoomForSpan(span, w * 0.6)));
  }
  stages.push({ lat: place.lat, lon: place.lon, z: zEnd, label: place.name });
  return stages;
}

const ease = t => (t < 0.5 ? 4 * t * t * t : 1 - (-2 * t + 2) ** 3 / 2);
// İki durak arasında t (0..1) anındaki görünüm.
export function lerpView(a, b, t) {
  const k = ease(Math.min(1, Math.max(0, t))), ua = toUnit(a.lat, a.lon), ub = toUnit(b.lat, b.lon);
  const { lat, lon } = fromUnit(ua.x + (ub.x - ua.x) * k, ua.y + (ub.y - ua.y) * k);
  return { lat, lon, z: a.z + (b.z - a.z) * k };
}

// Bir pikselin yerdeki karşılığı (metre); doğruluk halkasının yarıçapı için.
export const metersPerPixel = (lat, z) => (156543.03392 * Math.cos((lat * Math.PI) / 180)) / 2 ** z;

export function formatCoord(lat, lon) {
  const f = (v, p, m) => `${Math.abs(v).toFixed(4)}° ${v >= 0 ? p : m}`;
  return `${f(lat, 'K', 'G')} · ${f(lon, 'D', 'B')}`;
}

// Nominatim yanıtından kısa yer adı: "Kadıköy, İstanbul".
// Nominatim arama sonucu → harita yeri.
export function toPlace(r) {
  if (!r) return null;
  const a = r.address || {};
  return {
    name: r.name || String(r.display_name || '').split(',')[0], full: r.display_name || '',
    lat: Number(r.lat), lon: Number(r.lon), country_code: a.country_code || '', country: a.country || '',
    city: a.city || a.province || a.state || a.town || '', bbox: Array.isArray(r.boundingbox) ? r.boundingbox.map(Number) : null,
  };
}

export function placeName(data) {
  const a = data?.address || {};
  const local = a.suburb || a.neighbourhood || a.quarter || a.town || a.village || a.city_district || a.district;
  const city = a.city || a.province || a.state || a.town;
  return [local, city].filter((v, i, all) => v && all.indexOf(v) === i).join(', ') || data?.name || '';
}

// ── Etkileşim: ekran ↔ harita dönüşümleri (sürükleme, iki parmakla yakınlaştırma, rota çizimi) ──
const worldPx = z => TILE * 2 ** z;
const clampZ = z => Math.min(18, Math.max(1, z));
const clampY = y => Math.min(0.999, Math.max(0.001, y));

// Coğrafi noktanın kutu içindeki piksel konumu.
export function project(view, w, h, lat, lon) {
  const c = toUnit(view.lat, view.lon), p = toUnit(lat, lon), s = worldPx(view.z);
  let dx = p.x - c.x;
  if (dx > 0.5) dx -= 1; else if (dx < -0.5) dx += 1;
  return { x: w / 2 + dx * s, y: h / 2 + (p.y - c.y) * s };
}

// Haritayı parmakla (dx, dy) piksel kaydırır.
export function panView(view, dx, dy) {
  const c = toUnit(view.lat, view.lon), s = worldPx(view.z);
  return { ...view, ...fromUnit((((c.x - dx / s) % 1) + 1) % 1, clampY(c.y - dy / s)) };
}

// (px, py) noktası parmağın altında sabit kalacak şekilde yakınlaştırır.
export function zoomAround(view, w, h, px, py, dz) {
  const z = clampZ(view.z + dz);
  if (z === view.z) return view;
  const c = toUnit(view.lat, view.lon), s0 = worldPx(view.z), s1 = worldPx(z);
  const ux = c.x + (px - w / 2) / s0, uy = c.y + (py - h / 2) / s0;
  return { ...fromUnit(ux - (px - w / 2) / s1, clampY(uy - (py - h / 2) / s1)), z };
}

// Noktaların hepsini kutuya sığdıran görünüm. points: [[lon, lat], ...]
export function fitView(points, w, h, pad = 48) {
  const us = points.map(([lon, lat]) => toUnit(lat, lon));
  const xs = us.map(u => u.x), ys = us.map(u => u.y);
  const x0 = Math.min(...xs), x1 = Math.max(...xs), y0 = Math.min(...ys), y1 = Math.max(...ys);
  const span = Math.max((x1 - x0) / Math.max(w - pad * 2, 40), (y1 - y0) / Math.max(h - pad * 2, 40), 1e-9);
  const z = clampZ(Math.min(17, Math.log2(1 / (span * TILE))));
  return { ...fromUnit((x0 + x1) / 2, (y0 + y1) / 2), z };
}
