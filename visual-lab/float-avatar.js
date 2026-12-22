const $=q=>document.querySelector(q)
const field=$('#field'),portrait=$('#portrait')
const emotion={val:0,start:0,until:0}
let s=0,a=0,low=matchMedia('(prefers-reduced-motion:reduce)').matches,mini=true,renderer='Sabit portre',mode=''
let tick=0,winkTimer
function state(i){
 s=i
 field.classList.toggle('fallback',renderer!=='Tül 3B')
 $('#fallbackFace').hidden=renderer==='Tül 3B'
 portrait.style.visibility=renderer==='Tül 3B'?'hidden':'visible'
}
function reactTo(val){
 const now=performance.now()/1000
 emotion.val=val;emotion.start=now;emotion.until=now+4.6
}
function activateSpeech(){
 if(tick)cancelAnimationFrame(tick)
 const draw=t=>{
  tick=0
  if(s!==3||mini)return
  a=.18+.72*Math.abs(Math.sin(t*.014)*Math.cos(t*.009))
  tick=requestAnimationFrame(draw)
 }
 if(s===3&&!mini)tick=requestAnimationFrame(draw)
}
function wink(){
 if(renderer==='Tül 3B')$('#wink').click()
 else{
  clearTimeout(winkTimer)
  field.classList.remove('wink')
  void field.offsetWidth
  field.classList.add('wink')
  winkTimer=setTimeout(()=>field.classList.remove('wink'),520)
 }
}
window.anitaAvatarEvent=(kind,value)=>{
 if(kind==='palette'){document.body.dataset.avatarPalette=['white','red','human','ruby'].includes(value)?value:'white';return}
 if(kind==='visible'){
  mini=value!=='true'
  field.classList.toggle('paused',mini)
  if(mini){emotion.val=0;emotion.until=0}
  activateSpeech();return
 }
 if(kind==='voice'){
  field.dataset.state=value
  state(({listening:1,processing:2,starting:2,preparing:2,speaking:3,idle:0})[value]??0)
  if(s!==3)a=0
  activateSpeech();return
 }
 if(kind==='heard'){
  const t=value.toLocaleLowerCase('tr').normalize('NFD').replace(/[\u0300-\u036f]/g,'').replace(/ı/g,'i')
  if(approved(value)||/\bgoz(?:unu)? kirp\b/.test(t)){wink();return}
  const mood=sentiment(value);if(mood)reactTo(mood)
 }
}
function initTul(){
 try{startTul(true)}catch{renderer='Sabit portre';state(s)}
}
if(portrait.complete&&portrait.naturalWidth)initTul()
else portrait.addEventListener('load',initTul,{once:true})
