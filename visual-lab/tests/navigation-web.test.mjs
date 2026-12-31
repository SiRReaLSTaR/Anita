import test from 'node:test';
import assert from 'node:assert/strict';
import {flightFrames, routeRequest, safeRoute, mapsDirections, normalizePosition} from '../navigation/navigation-core.mjs';
const a={lat:36.80,lon:34.60,acc:55,approximate:false}, b={lat:36.78,lon:34.58,name:'Forum Mersin',city:'Mersin',country_code:'tr'};
test('flight visits world, Turkey, city, and exact target',()=>{
 const frames=flightFrames(b,900,600);
 assert.deepEqual(frames.map(x=>x.label),['Dünya','Türkiye','Mersin','Forum Mersin']);
 assert.equal(frames.at(-1).lat,b.lat);assert.equal(frames.at(-1).lon,b.lon);
});
test('international maps do not falsely fly over Turkey',()=>{
 const stages=flightFrames({lat:48.86,lon:2.35,name:'Paris',city:'Paris',country:'Fransa',country_code:'fr'},800,500);
 assert.equal(stages[1].label,'Fransa');assert.ok(!stages.some(x=>x.label==='Türkiye'));
});
test('actual location requires valid fresh coordinates, never guessed location',()=>{
 assert.equal(normalizePosition({lat:NaN,lon:34.6,accuracy:50,ageMs:15}),null);
 assert.equal(normalizePosition({lat:36.8,lon:34.6,accuracy:50,ageMs:120001}),null);
 assert.equal(normalizePosition({lat:36.8,lon:34.6,accuracy:50,ageMs:15,approximate:true}).approximate,true);
});
test('walk route uses OSRM pedestrian path only when route requested',()=>{
 assert.equal(routeRequest(a,b,'foot',false),null);
 assert.match(routeRequest(a,b,'foot',true),/^https:\/\/routing.openstreetmap.de\/routed-foot\/route\/v1\/foot\/34\.6,36\.8;34\.58,36\.78\?/);
 assert.match(routeRequest(a,b,'car',true),/routed-car\/route\/v1\/driving/);
 assert.equal(routeRequest({lat:92,lon:1},b,'car',true),null);
 assert.equal(routeRequest(a,b,'invalid',true),null);
});
test('valid route keeps Turkish turn, distance and duration',()=>{
 const r=safeRoute({code:'Ok',routes:[{distance:1800,duration:540,geometry:{coordinates:[[a.lon,a.lat],[b.lon,b.lat]]},legs:[{steps:[{maneuver:{type:'turn',modifier:'left'},name:'Atatürk Caddesi',distance:100}]}]}]});
 assert.equal(r.distance,1800);assert.equal(r.duration,540);assert.match(r.steps[0].text,/Sola dön/);
});
test('invalid routing responses never claim a valid road',()=>{
 assert.equal(safeRoute({code:'NoRoute',routes:[]}),null);
 assert.equal(safeRoute({code:'Ok',routes:[{distance:NaN,duration:2,geometry:{coordinates:[[34,36],[34,90.1]]}}]}),null);
 assert.equal(safeRoute({code:'Ok',routes:[{distance:5,duration:2,geometry:{coordinates:[[34,36]]}}]}),null);
});
test('external button includes selected destination and mode but no origin',()=>{
 const url=new URL(mapsDirections(b,'foot'));
 assert.equal(url.hostname,'www.google.com');assert.equal(url.searchParams.get('destination'),'36.78,34.58');
 assert.equal(url.searchParams.get('travelmode'),'walking');assert.equal(url.searchParams.has('origin'),false);
 assert.equal(mapsDirections({lat:999,lon:2},'foot'),null);
});
import {flyTo} from '../navigation/flight-controller.mjs';
test('reduced motion lands directly at target',()=>{
 let calls=[];flyTo(b,{width:800,height:600},(...v)=>calls.push(v),{reducedMotion:true});
 assert.equal(calls.length,1);assert.equal(calls[0][0].lat,b.lat);assert.equal(calls[0][2],1);
});
test('flight controller finishes all stages and can be cancelled',()=>{
 const callbacks=new Map();let next=0;const oldRequest=globalThis.requestAnimationFrame,oldCancel=globalThis.cancelAnimationFrame;
 globalThis.requestAnimationFrame=f=>{callbacks.set(++next,f);return next};
 globalThis.cancelAnimationFrame=i=>callbacks.delete(i);
 try{
  let frames=[];const stop=flyTo(b,{width:800,height:600},(...v)=>frames.push(v),{duration:700,hold:0});
  for(let t=0;t<=2500;t+=100){let queued=[...callbacks.values()];callbacks.clear();for(const f of queued)f(t);}
  assert.equal(frames.at(-1)[2],1);assert.equal(frames.at(-1)[0].lat,b.lat);
  assert.equal(callbacks.size,0);stop();
  const cancel=flyTo(b,{width:800,height:600},()=>{throw Error('cancelled frame fired')});cancel();assert.equal(callbacks.size,0);
 }finally{globalThis.requestAnimationFrame=oldRequest;globalThis.cancelAnimationFrame=oldCancel}
});
