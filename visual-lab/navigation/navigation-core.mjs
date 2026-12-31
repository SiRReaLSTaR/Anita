// Independent candidate module; no networking or location collection at import.
import {flyStages,lerpView,fitView,tilesFor,project,formatCoord,panView,zoomAround} from './geo.js';
import {MODES,parseRoute,formatDistance,formatDuration} from './route.js';
export {lerpView,fitView,tilesFor,project,formatCoord,panView,zoomAround,formatDistance,formatDuration};
const point = p => p && typeof p.lat==='number' && typeof p.lon==='number' &&
  Number.isFinite(p.lat) && Number.isFinite(p.lon) &&
  Math.abs(p.lat)<=90 && Math.abs(p.lon)<=180;
export function normalizePosition(pos){
  if(!point(pos)||!Number.isFinite(pos.accuracy)||pos.accuracy<0||
     !Number.isFinite(pos.ageMs)||pos.ageMs<0||pos.ageMs>120000)return null;
  return {lat:pos.lat,lon:pos.lon,acc:pos.accuracy,approximate:pos.approximate===true};
}
export function flightFrames(place,w,h){
  if(!point(place)||!Number.isFinite(w)||!Number.isFinite(h)||w<40||h<40)return [];
  const safe={lat:place.lat,lon:place.lon,name:String(place.name||'Hedef konum').slice(0,120),
    city:String(place.city||'').slice(0,100),country:String(place.country||'').slice(0,100),
    country_code:String(place.country_code||'').toLowerCase()};
  if(Array.isArray(place.bbox)&&place.bbox.length===4&&place.bbox.every(Number.isFinite))safe.bbox=place.bbox;
  return flyStages(safe,w,h);
}
export function routeRequest(from,to,mode,authorized=false){
  if(authorized!==true||!point(from)||!point(to)||!Object.hasOwn(MODES,mode))return null;
  return 'https://routing.openstreetmap.de/'+MODES[mode].path+'/'+from.lon+','+from.lat+';'+to.lon+','+to.lat+
    '?overview=full&geometries=geojson&steps=true';
}
export function safeRoute(data){
  try{
    const r=parseRoute(data);
    if(!r||!Number.isFinite(r.distance)||r.distance<0||!Number.isFinite(r.duration)||r.duration<0||
      !Array.isArray(r.coords)||r.coords.length<2||r.coords.length>100000||
      !r.coords.every(p=>Array.isArray(p)&&p.length>=2&&point({lat:p[1],lon:p[0]})))return null;
    return {...r,steps:r.steps.filter(s=>typeof s.text==='string'&&Number.isFinite(s.distance)&&s.distance>=0)
      .slice(0,1000).map(s=>({...s,text:s.text.slice(0,300)}))};
  }catch{return null}
}
export function mapsDirections(to,mode){
  if(!point(to)||!Object.hasOwn(MODES,mode))return null;
  return 'https://www.google.com/maps/dir/?api=1&destination='+to.lat+','+to.lon+'&travelmode='+MODES[mode].travel;
}
