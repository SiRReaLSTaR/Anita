import {fitView,tilesFor,project,formatDistance,formatDuration,mapsDirections,safeRoute,normalizePosition,panView,zoomAround} from './navigation-core.mjs';
import {flyTo} from './flight-controller.mjs';
const el=id=>document.getElementById(id), status=text=>{el('status').textContent=text};
const svg='http://www.w3.org/2000/svg';
let place,origin,route,view,unresolved=false,mode='car',cancelFlight=()=>{},active=false,visibleTiles=new Map(),routeTicket=0,tileView=null,lastTileAt=-Infinity;
// This page is a trusted packaged asset. Native integration must implement this bridge.
// No automatic data requests; location and route are supplied by native on explicit requests.
const emit=(name,data)=>{
 const native=window.AnitaGeo;
 if(native){
  if(name==='route')native.route(data.ticket,data.mode);
  else if(name==='open-maps')native.openMaps(data.mode);
  else if(name==='close')native.close();
  else if(name==='fix-map')native.fixMap();
 }
 window.dispatchEvent(new CustomEvent('anita-navigation:'+name,{detail:data}));
};
const size=()=>({width:el('visual').clientWidth,height:el('visual').clientHeight});
function draw(viewNow,loadVisible=false){
 view=viewNow;
 const {width:w,height:h}=size();const overlay=el('overlay');overlay.replaceChildren();
 overlay.setAttribute('viewBox','0 0 '+w+' '+h);
 if(loadVisible){
   tileView={...view};lastTileAt=performance.now();el('tiles').style.transform='none';
   // Only request the tiles currently visible; never prefetch intermediate stages.
   const desired=tilesFor(view.lat,view.lon,view.z,w,h),keys=new Set(desired.map(t=>t.key));
   for(const [k,img] of visibleTiles)if(!keys.has(k)){img.remove();visibleTiles.delete(k)}
   for(const t of desired){
    let img=visibleTiles.get(t.key);
    if(!img){img=document.createElement('img');img.alt='';img.dataset.tile=t.key;el('tiles').append(img);visibleTiles.set(t.key,img);
        img.src='https://tile.openstreetmap.org/'+t.z+'/'+t.x+'/'+t.y+'.png';}
    Object.assign(img.style,{left:t.left+'px',top:t.top+'px',width:t.size+'px',height:t.size+'px'});
   }
 }else if(tileView){
   const center=project(view,w,h,tileView.lat,tileView.lon),scale=2**(view.z-tileView.z);
   el('tiles').style.transformOrigin='50% 50%';
   el('tiles').style.transform='translate('+(center.x-w/2)+'px,'+(center.y-h/2)+'px) scale('+scale+')';
 }
 if(route){
   const line=document.createElementNS(svg,'polyline');
   line.setAttribute('points',route.coords.map(([lon,lat])=>{const p=project(view,w,h,lat,lon);return p.x+','+p.y}).join(' '));
   line.setAttribute('fill','none');line.setAttribute('stroke','#58ccff');line.setAttribute('stroke-width','5');line.setAttribute('stroke-linejoin','round');line.setAttribute('stroke-linecap','round');overlay.append(line);
 }
 for(const [p,color,r] of [[origin,'#60a5fa',7],[place,'#f4f9ff',5]]){
   if(!p)continue;let pt=project(view,w,h,p.lat,p.lon),dot=document.createElementNS(svg,'circle');
   dot.setAttribute('cx',pt.x);dot.setAttribute('cy',pt.y);dot.setAttribute('r',r);dot.setAttribute('fill',color);dot.setAttribute('stroke','#102741');dot.setAttribute('stroke-width','2');overlay.append(dot);
 }
 if(loadVisible)for(const img of visibleTiles.values())img.style.visibility='visible';
}
function clearRoute(){route=null;el('distance').textContent='—';el('duration').textContent='—';el('steps').replaceChildren()}
function updateMode(){for(const b of document.querySelectorAll('[data-mode]'))b.setAttribute('aria-pressed',String(b.dataset.mode===mode))}
function setPlace(p){
 if(!p||!Number.isFinite(p.lat)||!Number.isFinite(p.lon)||Math.abs(p.lat)>90||Math.abs(p.lon)>180){status('Hedef bulunamadı.');return;}
 ++routeTicket;active=true;unresolved=false;place={...p};origin=null;mode=p.mode==='foot'?'foot':'car';updateMode();clearRoute();el('name').textContent=p.name||'Konum';el('address').textContent=p.full||p.city||'';el('maps').disabled=!!p.mine;for(const btn of document.querySelectorAll('[data-mode]'))btn.disabled=!!p.mine;status('');lastTileAt=-Infinity;
 cancelFlight();let stage='',done=false;cancelFlight=flyTo(place,size(),(v,label,progress)=>{
    el('trail').textContent=label;const changed=stage!==label;stage=label;draw(v,progress===1||changed);
    if(progress===1&&!done){done=true;if(p.autoRoute&&!p.mine)selectMode(mode);}
   },{reducedMotion:matchMedia('(prefers-reduced-motion: reduce)').matches});
}
function selectMode(next){if(!place||!active||place.mine)return;mode=next;updateMode();clearRoute();status('Rota hazırlanıyor…');emit('route',{ticket:++routeTicket,mode,destination:{lat:place.lat,lon:place.lon}})}
function setRoute(ticket,data,requestedMode,position){
 if(!active||!place||ticket!==routeTicket||requestedMode!==mode)return;
 const r=safeRoute(data);origin=normalizePosition(position);
 if(!r||!origin){clearRoute();status('Doğrulanmış rota alınamadı. Google Haritalar’da açabilirsin.');return;}
 route=r;status('');el('distance').textContent=formatDistance(r.distance);el('duration').textContent=formatDuration(r.duration);
 for(const s of r.steps){const li=document.createElement('li');li.textContent=s.text+' · '+formatDistance(s.distance);el('steps').append(li);}
 cancelFlight();let {width,height}=size();draw(fitView(r.coords,width,height),true);
}
function setTile(key,uri){const img=visibleTiles.get(key);if(!img||typeof uri!=='string'||!uri.startsWith('data:image/png;base64,'))return;img.src=uri}
for(const b of document.querySelectorAll('[data-mode]'))b.onclick=()=>selectMode(b.dataset.mode);
el('maps').onclick=()=>{if(active&&(unresolved||place&&!place.mine))emit('open-maps',{mode})};
el('fix-map').onclick=()=>emit('fix-map',{});
el('close').onclick=()=>{active=false;++routeTicket;cancelFlight();place=null;origin=null;route=null;el('maps').disabled=true;visibleTiles.clear();el('tiles').replaceChildren();el('overlay').replaceChildren();clearRoute();emit('close',{})};
const recenter=()=>{if(!active||!place||!view)return;cancelFlight();const {width,height}=size();draw(route?fitView(route.coords,width,height):{lat:place.lat,lon:place.lon,z:16},true)};
const zoom=(delta,x,y)=>{if(!active||!view)return;cancelFlight();const {width,height}=size();draw(zoomAround(view,width,height,x??width/2,y??height/2,delta),true)};
el('zoom-in').onclick=()=>zoom(1);el('zoom-out').onclick=()=>zoom(-1);el('recenter').onclick=recenter;
const pointers=new Map();let gesture=null;
const visual=el('visual');
function resetGesture(){
 const points=[...pointers.values()];
 gesture=points.length===1?{x:points[0].x,y:points[0].y}:points.length>=2?{x:(points[0].x+points[1].x)/2,y:(points[0].y+points[1].y)/2,d:Math.hypot(points[0].x-points[1].x,points[0].y-points[1].y)}:null;
}
visual.addEventListener('pointerdown',e=>{if(e.target.closest('button')||!view||!active)return;cancelFlight();visual.setPointerCapture(e.pointerId);pointers.set(e.pointerId,{x:e.clientX,y:e.clientY});resetGesture();});
visual.addEventListener('pointermove',e=>{
 if(!pointers.has(e.pointerId)||!gesture||!view)return;
 const before=gesture;pointers.set(e.pointerId,{x:e.clientX,y:e.clientY});resetGesture();if(!gesture)return;
 let updated=panView(view,gesture.x-before.x,gesture.y-before.y);
 if(before.d>0&&gesture.d>0){const box=visual.getBoundingClientRect(),{width,height}=size();updated=zoomAround(updated,width,height,gesture.x-box.left,gesture.y-box.top,Math.log2(gesture.d/before.d));}
 draw(updated,performance.now()-lastTileAt>180);
});
function endPointer(e){if(!pointers.delete(e.pointerId))return;resetGesture();if(active&&view)draw(view,true);}
visual.addEventListener('pointerup',endPointer);visual.addEventListener('pointercancel',endPointer);
visual.addEventListener('wheel',e=>{if(!view||!active)return;e.preventDefault();const rect=visual.getBoundingClientRect();zoom(e.deltaY>0?-0.5:0.5,e.clientX-rect.left,e.clientY-rect.top)},{passive:false});
window.addEventListener('resize',()=>{if(active&&view)draw(view,true)});
window.AnitaNavigationCard=Object.freeze({setPlace,setRoute,setTile,fallback(name,message,requestedMode){
 active=true;unresolved=true;place=null;clearRoute();mode=requestedMode==='foot'?'foot':'car';updateMode();for(const btn of document.querySelectorAll('[data-mode]'))btn.disabled=true;
 el('name').textContent=name;el('address').textContent='Harita servisi sonucu bulunamadı.';el('maps').disabled=false;status(message);
},current(position){const p=normalizePosition(position);if(!p){status('Cihaz konumu alınamadı.');return;}setPlace({...position,...p,name:'Konumun',mine:true,full:position.full||(p.approximate?'Yaklaşık cihaz konumu':'Cihaz konumu')});},error(message){status(String(message||'Harita bilgisi alınamadı.').slice(0,240))}});
updateMode();
