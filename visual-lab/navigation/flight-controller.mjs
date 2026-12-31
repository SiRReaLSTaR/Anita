import {flightFrames,lerpView} from './navigation-core.mjs';

// Render callback receives an interpolated view, a label and progress.
// No tile prefetch or network access. The caller supplies compliant visible tiles.
export function flyTo(place,size,onFrame,{duration=700,hold=80,reducedMotion=false}={}){
  const stages=flightFrames(place,size.width,size.height);
  let id=0,stopped=false;
  if(!stages.length)return ()=>{};
  if(reducedMotion||stages.length===1){
    onFrame(stages.at(-1),stages.at(-1).label,1);return ()=>{};
  }
  let leg=0,start=null;
  const frame=now=>{
    if(stopped)return;
    if(start===null)start=now;
    const a=stages[leg],b=stages[leg+1],elapsed=now-start;
    const fraction=Math.min(1,elapsed/duration);
    onFrame(lerpView(a,b,fraction),fraction>=1?b.label:a.label,(leg+fraction)/(stages.length-1));
    if(elapsed>=duration+hold){leg++;start=now;if(leg>=stages.length-1){onFrame(b,b.label,1);return;}}
    id=requestAnimationFrame(frame);
  };
  id=requestAnimationFrame(frame);
  return ()=>{stopped=true;cancelAnimationFrame(id)};
}
