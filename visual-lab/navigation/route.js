// Yol tarifi: OpenStreetMap tabanlı OSRM (routing.openstreetmap.de). Araç ve yaya.
// Adımlar Türkçe cümlelere çevrilir.
export const MODES = {
  car: { label: 'Araç', path: 'routed-car/route/v1/driving', travel: 'driving' },
  foot: { label: 'Yaya', path: 'routed-foot/route/v1/foot', travel: 'walking' },
};

const SIDE = { left: 'sola', right: 'sağa', 'slight left': 'hafif sola', 'slight right': 'hafif sağa', 'sharp left': 'keskin sola', 'sharp right': 'keskin sağa', straight: 'düz', uturn: 'geri' };
const TURN = { left: 'Sola dön', right: 'Sağa dön', 'slight left': 'Hafif sola dön', 'slight right': 'Hafif sağa dön', 'sharp left': 'Keskin sola dön', 'sharp right': 'Keskin sağa dön', straight: 'Düz devam et', uturn: 'U dönüşü yap' };

export function formatDistance(m) {
  if (!Number.isFinite(m)) return '';
  return m >= 1000 ? `${(m / 1000).toFixed(m >= 10000 ? 0 : 1).replace('.', ',')} km` : `${Math.max(0, Math.round(m / 10) * 10)} m`;
}

export function formatDuration(s) {
  if (!Number.isFinite(s)) return '';
  const min = Math.max(1, Math.round(s / 60));
  return min >= 60 ? `${Math.floor(min / 60)} sa${min % 60 ? ` ${min % 60} dk` : ''}` : `${min} dk`;
}

export function stepText(step) {
  const m = step?.maneuver || {}, mod = m.modifier, road = step?.name ? ` (${step.name})` : '';
  switch (m.type) {
    case 'depart': return `Yola çık${road}`;
    case 'arrive': return 'Varış noktasına ulaştın';
    case 'roundabout': case 'rotary': case 'roundabout turn':
      return `Dönel kavşaktan ${m.exit ? `${m.exit}. çıkışa` : 'çık'}${road}`;
    case 'exit roundabout': case 'exit rotary': return `Kavşaktan çık${road}`;
    case 'merge': return `Yola katıl${road}`;
    case 'on ramp': return `Bağlantı yoluna gir${road}`;
    case 'off ramp': return `Bağlantı yolundan çık${road}`;
    case 'fork': return `Çatalda ${SIDE[mod] || 'devam ederek'} ilerle${road}`;
    case 'end of road': return `Yolun sonunda ${SIDE[mod] ? `${SIDE[mod]} ` : ''}dön${road}`;
    case 'continue': case 'new name': case 'notification':
      return mod && mod !== 'straight' ? `${TURN[mod] || 'Devam et'}${road}` : `Düz devam et${road}`;
    default: return `${TURN[mod] || 'Devam et'}${road}`;
  }
}

// OSRM yanıtı → çizilecek rota.
export function parseRoute(data) {
  const r = data?.routes?.[0];
  if (data?.code !== 'Ok' || !r) return null;
  const steps = (r.legs || []).flatMap(l => l.steps || []).map(s => ({ text: stepText(s), distance: s.distance, at: s.maneuver?.location }));
  return { coords: r.geometry?.coordinates || [], distance: r.distance, duration: r.duration, steps };
}

export async function fetchRoute(from, to, mode = 'car', { signal, fetchImpl = globalThis.fetch } = {}) {
  const path = (MODES[mode] || MODES.car).path;
  const url = `https://routing.openstreetmap.de/${path}/${from.lon},${from.lat};${to.lon},${to.lat}?overview=full&geometries=geojson&steps=true`;
  const res = await fetchImpl(url, { signal });
  if (!res.ok) throw new Error('Yol tarifi alınamadı.');
  const route = parseRoute(await res.json());
  if (!route) throw new Error('Bu iki nokta arasında yol bulunamadı.');
  return route;
}

// Gerçek sesli navigasyon için Haritalar uygulaması (Android'de uygulama, yoksa site).
export function navigationLink(to, mode, platform) {
  const travel = (MODES[mode] || MODES.car).travel;
  const web = `https://www.google.com/maps/dir/?api=1&destination=${to.lat},${to.lon}&travelmode=${travel}&dir_action=navigate`;
  if (platform === 'android') {
    return `intent://${web.replace(/^https:\/\//, '')}#Intent;scheme=https;package=com.google.android.apps.maps;S.browser_fallback_url=${encodeURIComponent(web)};end`;
  }
  return web;
}
