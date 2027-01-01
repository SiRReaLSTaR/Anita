const $=q=>document.querySelector(q),on=(id,fn)=>$('#'+id).onclick=fn
const paths={mark:'M1 5l6 14L12 8l5 11 6-14M6 5l1.5 4L9 5M15 5l1.5 4L18 5',gallery:'M3 4h18v16H3zM3 16l6-6 5 5 3-3 4 4M16 8h.1',settings:'M4 7h3m4 0h9M7 7a2 2 0 1 0 4 0 2 2 0 1 0-4 0M4 17h9m4 0h3M13 17a2 2 0 1 0 4 0 2 2 0 1 0-4 0',float:'M3 4h18v16H3zM11 11h7v6h-7z',min:'M5 12h14',play:'M6 4l13 8-13 8z',mic:'M9 6a3 3 0 0 1 6 0v6a3 3 0 0 1-6 0zM5 11a7 7 0 0 0 14 0M12 18v4',audio:'M3 11v2m4-6v10m5-14v18m5-14v10m4-6v2',pen:'M4 16L17 3l4 4L8 20l-5 1zM14 6l4 4',clip:'M20 11l-9 9C5 26-3 18 4 11l8-8c5-4 10 2 6 6l-9 9c-2 2-5-1-3-3l8-8',send:'M12 20V4m-7 7 7-7 7 7',close:'M5 5l14 14M5 19L19 5',full:'M4 10V4h6m4 0h6v6m0 4v6h-6m-4 0H4v-6'}
const icon=k=>'<svg viewBox="0 0 24 24" aria-hidden="true"><path d="'+paths[k]+'"/></svg>'
document.querySelectorAll('[data-i]').forEach(el=>el.innerHTML=icon(el.dataset.i))
const names=['Hazırım','Dinliyorum','Düşünüyorum','Konuşuyorum','Araştırıyorum','Görevi yürütüyorum','Görev tamamlandı','Bağlantı kesildi','Çevrimdışı']
let n=0,s=0,a=0,low=matchMedia('(prefers-reduced-motion:reduce)').matches,mini=false,renderer='Işık tepkisi',timer,serial=0,ctx,stream,source,meter,mode='',tasks=[],memory=[]
const caption=$('#caption'),panel=$('#app'),bubble=$('#bubble'),dlg=$('dialog'),details=$('#details')
function state(i,txt='Simülasyon'){
 s=i;$('#state').textContent=names[i];caption.textContent=txt+' · '+renderer
 $('#portrait').style.visibility=renderer==='Tül 3B'?'hidden':'visible'
}
function stop(){
 serial++;clearTimeout(timer);mode='';meter=null
 stream?.getTracks().forEach(x=>x.stop());stream=null
 if(source){source.onended=null;try{source.stop()}catch{}source.disconnect();source=null}
 ctx?.close().catch(()=>{});ctx=null
 paintVoiceButton();$('#demo').innerHTML=icon('play')+'Akışı izle'
 state(navigator.onLine?0:8)
}
const audioSamples=new Float32Array(1024);function levels(t){
 if(meter){
 let data=audioSamples;meter.getFloatTimeDomainData(data)
 a=.4*a+.6*Math.min(1,Math.sqrt(data.reduce((v,x)=>v+x*x,0)/data.length)*6)
 }else a=s==3?.18+.82*Math.abs(Math.sin(t*.013)*Math.cos(t*.007)):s===1?.28+.22*Math.sin(t*.006):s==6?.77:s==5?.42:0
 try{paint(t)}catch{paint=()=>{}}
 requestAnimationFrame(levels)
}
requestAnimationFrame(levels)
let paint=()=>{}
try{paint=radiance()}catch{}
const emotion={val:0,start:0,until:0}
function reactTo(val){
 const now=performance.now()/1000
 emotion.val=val;emotion.start=now;emotion.until=now+4.6
}
on('happy',()=>reactTo(1))
on('sad',()=>reactTo(-1))
function sentiment(msg){
 const t=msg.toLocaleLowerCase('tr').normalize('NFD').replace(/[\u0300-\u036f]/g,'').replace(/ı/g,'i').replace(/[^a-z0-9 ]/g,' ').trim()
 const part=t.split(/ (?:ama|fakat|ancak) /).pop()
 if(/\b(?:begenmedim|begenmiyorum|begenemedim|olmadi|olmamis|berbat|begenmem|sevmedim|hosuma gitmedi|guzel (?:degil|olmamis)|hic iyi degil|iyi degil|kotu olmus|uzuldum|hayal kirikligi|yapamadin|begenmedik)\b/.test(part))return -1
 if(/\b(?:begendim|begendik|bayildim|guzel|harika|mukemmel|tesekkurler|sevindim|basardin|eline saglik|cok iyi|aferin|super|hosuma gitti|gulumse)\b/.test(part))return 1
 return 0
}
function approved(msg){
 const t=msg.toLocaleLowerCase('tr').normalize('NFD').replace(/[\u0300-\u036f]/g,'').replace(/ı/g,'i').replace(/[^a-z0-9 ]/g,' ').trim().replace(/ +/g,' ')
 return /^(?:anita )?(?:aynen|tamam|tamamdir|oldu|onayliyorum|onayladim|dogru|evet)(?: ortak| anita)?$/.test(t)
}
function applyAvatarPalette(palette,persist=false){
 if(!['white','red','human','ruby'].includes(palette))return
 document.body.dataset.avatarPalette=palette;
 const button=$('#ccAvatarPalette');if(button){button.textContent=({white:'Beyaz',red:'Kırmızı',human:'İnsan yüzlü',ruby:'Tam kırmızı'})[palette];button.setAttribute('aria-label','Avatar rengi: '+button.textContent+'. Değiştir')}
 if(persist&&window.AnitaNative&&typeof window.AnitaNative.setAvatarPalette==='function')window.AnitaNative.setAvatarPalette(palette)
}
function toggleAvatarPalette(){show('Avatar karakteri','Karakter seçenekleri bağımsızdır.');for(const [id,label] of [['white','Klasik beyaz'],['red','Klasik kırmızı'],['human','İnsan yüzlü ANITA'],['ruby','Tam kırmızı hologram']])option(label,()=>{applyAvatarPalette(id,true);dlg.close()})}
function readyTul(){
 try{startTul(true)}catch(err){console.warn(err);renderer='Sabit portre';state(s)}
}
if($('#portrait').complete)readyTul()
else $('#portrait').addEventListener('load',readyTul,{once:true})
on('talk',()=>run([3,3,6],1950))
on('expand',()=>{
 const focused=panel.classList.toggle('focus')
 $('#expand').innerHTML=icon(focused?'min':'full')
 $('#expand').ariaLabel=focused?'Sohbete dön':'Portreyi büyüt'
 if(mode)stop()
})
state(navigator.onLine?0:8)
function say(txt,user=false){
 let p=document.createElement('p');if(user)p.className='me';else p.innerHTML='<strong>ANITA</strong>'
 p.append(txt);$('#log').append(p);$('#log').scrollTop=$('#log').scrollHeight
}
function run(list,delay,end){
 stop();mode='demo';$('#demo').textContent='Akışı durdur'
 function next(){if(!list.length){stop();end?.();return}state(list.shift());timer=setTimeout(next,delay)}
 next()
}
on('demo',()=>mode==='demo'?stop():run([1,2,4,5,6,3,7,8,0],2350))
function show(title,txt){
 $('dialog h2').textContent=title;details.replaceChildren();let p=document.createElement('p');p.textContent=txt;details.append(p)
 if(!dlg.open)dlg.showModal()
}
function option(txt,cb){let el=document.createElement('button');el.textContent=txt;el.onclick=cb;details.append(el)}
on('close',()=>dlg.close())
on('settings',()=>{
 if(document.body.dataset.theme==='redwhite'){openControlCenter();return}
 show('Ayarlar','Gemini metin modu isteğe bağlıdır. Cihaz görevleri ve kalıcı notlar bağlı değil. Bakış için parmağını portrede gezdir. Gemini açıksa Konuş düğmesi Türkçe bas-konuş içindir. Kapalıysa Mikrofon dene yalnızca ses şiddetini ölçer. Ses dene yerel kaydın şiddetini ışığa ve çeneye aktarır. Bu iki denemede ses kaydedilmez ve gönderilmez. Gemini Live’ı başlatırsan mikrofon sesi Google’a gönderilir.')
 option('Red & White Glass · Yeni kontrol merkezi',()=>{dlg.close();selectControlTheme('redwhite');openControlCenter()})
 option('Avatar karakteri seç',toggleAvatarPalette)
 option('Görevler',()=>show('Geçici görevler',tasks.join(' • ')||'“Görev ekle markete git” yazabilirsin. Bildirim kurulmaz.'))
 option('Hafıza',()=>show('Geçici hafıza',memory.join(' • ')||'“Not al mavi klasör” yazabilirsin. Sekme kapandığında silinir.'))
 option(low?'Hareketi artır':'Hareketi azalt',()=>{low=!low;dlg.close()})
 option('Ses dosyası seç',()=>{dlg.close();$('#sound').click()})
 option('Ekran örnekleri',()=>{dlg.close();screens()});option('Tasarım panosu',()=>$('#gallery').click())
})
on('gallery',()=>{show('ANITA • Konseptler','Bu sürümde sadece sol üstteki Tül üzerinde çalışıyoruz.');let im=new Image();im.src='concept.png';im.alt='Dört holografik görünüm';details.append(im)})
on('speak',()=>{if(geminiOn&&geminiBridge){if(!geminiBusy){if(mode)stop();geminiBridge.voice()}return}if(mode&&mode!=='demo'){stop();return} stop()
 show('Mikrofon denemesi','Mikrofon ses şiddetini ışığa dönüştürür. Konuşmayı metne çevirmez. Durdur’a dokunduğunda veya sekmeyi gizlediğinde kapanır.')
 option('Dinlemeyi başlat',()=>{dlg.close();listen()})})
on('audio',()=>$('#sound').click())
$('#sound').onchange=e=>{let f=e.target.files[0];e.target.value='';if(f)listen(f)}
async function listen(file){
 stop();let ticket=serial
 try{
 mode=file?'file':'mic';$('#speak').textContent='Durdur'
 if(file&&file.size>12*1024*1024)throw Error('size')
 let c=ctx=new AudioContext();await c.resume();if(ticket!==serial)return
 let node=c.createAnalyser();node.fftSize=1024
 if(file){
 let buf=await c.decodeAudioData(await file.arrayBuffer());if(ticket!==serial)return
 source=c.createBufferSource();source.buffer=buf;source.connect(node);node.connect(c.destination);source.onended=stop;source.start();state(3,'Yerel ses · Genlik')
 }else{
 let st=await navigator.mediaDevices.getUserMedia({audio:{echoCancellation:true}})
 if(ticket!==serial){st.getTracks().forEach(x=>x.stop());return}
 stream=st;source=c.createMediaStreamSource(st);source.connect(node);st.getTracks()[0].onended=stop;state(1,'Canlı mikrofon')
 }
 meter=node
 }catch(e){if(ticket===serial){stop();show('Ses denemesi',file?'12 MB altında kısa, desteklenen bir ses kaydı seç.':'Mikrofona erişemedim. Tarayıcı iznini kontrol et veya Ses dene ile bir kayıt seç.')}}
}
on('attach',()=>$('#file').click())
$('#file').onchange=e=>{let f=e.target.files[0];if(f)show('Belge seçildi',f.name+' · Yalnızca dosya adı gösteriliyor. İçerik okunmadı veya yüklenmedi.');e.target.value=''}
on('write',()=>$('#entry').focus())
const geminiBridge=window.AnitaNative
let geminiOn=false,geminiBusy=false,geminiPending='',geminiFailed='',geminiModelLabel=''
let liveActive=false;
let voicePhase='idle',geminiPendingVoice=false,geminiFailedVoice=false
const geminiButton=$('#gemini'), geminiSend=$('#send'),geminiRetry=$('#geminiRetry'),geminiWait=$('#geminiWait')
function paintVoiceButton(){
 const label=voicePhase==='speaking'?'Sesi durdur':voicePhase==='preparing'?'Sesi durdur':
   voicePhase==='starting'||voicePhase==='listening'||voicePhase==='processing'?'Dinlemeyi durdur':
   geminiOn?'Konuş':'Mikrofon dene'
 const button=$('#speak')
 button.innerHTML=icon('mic')+label
 button.setAttribute('aria-label',label)
}
window.anitaLiveEvent=(active,phase,detail)=>{
 liveActive=active;
 $('#live').textContent=active?'Live · Bitir':'Gemini Live';
 $('#live').setAttribute('aria-pressed',String(active));
 $('#ccLive').textContent=active?'Bitir':'Başlat';
 $('#send').disabled=active;$('#speak').disabled=active;$('#audio').disabled=active;
 if(active){state(phase==='speaking'?3:phase==='listening'?1:2,detail)}
 else{state(navigator.onLine?0:8);say(detail)}
}
window.anitaVoiceEvent=(type,value)=>{
 if(type==='problem'){say(value);return}
 if(type==='transcript'){submitChat(value,true);return}
 if(type!=='state')return
 voicePhase=value
 paintVoiceButton()
 if(value==='starting'){$('#state').textContent='Mikrofon açılıyor…'}
 if(value==='listening'){$('#state').textContent='Dinliyorum…'}
 if(value==='processing'){$('#state').textContent='Konuşmayı yazıya çeviriyorum…'}
 if(value==='preparing'){$('#state').textContent='Ses hazırlanıyor…'}
 if(value==='speaking')state(3,'Sesli yanıt')
 if(value==='idle')state(navigator.onLine?0:8)
}
window.anitaGeminiStatus=(on,configured,label)=>{
 const changed=geminiModelLabel&&label&&geminiModelLabel!==label
 geminiModelLabel=label||geminiModelLabel
 geminiOn=Boolean(on)
 if(!geminiOn||changed){geminiFailed='';geminiRetry.hidden=true}
 geminiButton.textContent=geminiOn?(geminiModelLabel||'Gemini açık')+' · Ayarlar':configured?'Gemini kapalı · Ayarlar':'Gemini kapalı · Ayarla'
 geminiButton.setAttribute('aria-pressed',String(geminiOn));paintVoiceButton()
}
window.anitaGeminiResult=(ok,message,retryable)=>{
 const previous=geminiPending, previousVoice=geminiPendingVoice
 geminiBusy=false;geminiPending='';geminiSend.disabled=false;geminiButton.disabled=false;geminiWait.hidden=true
 geminiFailed=!ok&&retryable&&geminiOn?previous:''
 geminiFailedVoice=Boolean(geminiFailed)&&previousVoice
 geminiRetry.hidden=!(geminiFailed)
 if(ok){say(message);if(!previousVoice)run([3],700)}
 else say(message)
}
function askGemini(value,spoken=false){
 if(!geminiOn||!geminiBridge||geminiBusy||!value)return
 geminiBusy=true;geminiPending=value;geminiPendingVoice=spoken;geminiFailed='';geminiRetry.hidden=true
 geminiSend.disabled=true;geminiButton.disabled=true;geminiWait.hidden=false
 try{geminiBridge.send(value,spoken)}catch(ex){window.anitaGeminiResult(false,'Gemini isteği gönderilemedi.',true)}
}
geminiRetry.onclick=()=>askGemini(geminiFailed,geminiFailedVoice)
if(geminiBridge){
 geminiButton.hidden=false
 geminiButton.onclick=()=>geminiBridge.configure()
 if(typeof geminiBridge.live==='function'){$('#live').hidden=false;$('#live').onclick=()=>{if(mode)stop();geminiBridge.live()}}
 geminiBridge.status()
}
$('form').onsubmit=e=>{
 e.preventDefault()
 if(submitChat($('#entry').value,false))$('#entry').value=''
}
function submitChat(raw,spoken){
 const value=String(raw||'').trim()
 if(!value||liveActive||geminiBusy||voicePhase==='starting'||voicePhase==='listening'||voicePhase==='processing')return false
 if(!spoken&&voicePhase!=='idle')return false
 say(value,true)
 if(geminiBridge&&typeof geminiBridge.karargahCommand==='function'&&geminiBridge.karargahCommand(value))return true
 if(geminiBridge&&typeof geminiBridge.updateReview==='function'&&geminiBridge.updateReview(value,spoken))return true
 if(geminiBridge&&typeof geminiBridge.reminder==='function'&&geminiBridge.reminder(value,spoken))return true
 if(geminiBridge&&typeof geminiBridge.navigation==='function'&&geminiBridge.navigation(value))return true
 let m=value.match(/^(görev ekle|not al)[: ]+(.+)/iu)
 if(m){let list=/^g/i.test(m[1])?tasks:memory;list.push(m[2]);say('Bu sekmedeki '+(list===tasks?'görevlere':'notlara')+' ekledim.');run([5,6],950);return true}
 let feeling=sentiment(value)
 if(approved(value)){$('#wink').click();if(!geminiOn){say('Tamamdır.');return true}}
 if(feeling){
  stop();reactTo(feeling)
  if(!geminiOn){say(feeling>0?'Beğenmene sevindim.':'Anladım. En çok hangi kısmı değiştirmemi istersin?');return true}
 }
 if(geminiOn&&geminiBridge){
  askGemini(value,spoken)
  return true
 }
 let search=/araştır|internet/iu.test(value)
 run(search?[2,4,3]:[2,3],1350,()=>say(search?'Arama animasyonunu izledin. İnternete sorgu göndermedim.':'Bu bir hareket denemesi. “Not al” veya “Görev ekle” ile geçici kayıt oluşturabilirsin.'))
 return true
}
on('float',()=>{let f=panel.classList.toggle('float');requestAnimationFrame(()=>$('#log').scrollTop=$('#log').scrollHeight);$('#min').hidden=!f;$('#float').innerHTML=icon(f?'full':'float');$('#float').ariaLabel=f?'Büyüt':'Yüzen panel'})
on('min',()=>{stop();mini=true;panel.hidden=true;bubble.hidden=false})
let drag
bubble.onpointerdown=e=>{drag=[e.clientX,e.clientY];bubble.setPointerCapture(e.pointerId)}
bubble.onpointermove=e=>{if(!drag||Math.hypot(e.clientX-drag[0],e.clientY-drag[1])<6)return;drag[2]=true;bubble.style.left=Math.max(0,Math.min(vp.clientWidth-74,(e.clientX-vp.getBoundingClientRect().left)*vp.clientWidth/vp.getBoundingClientRect().width-36))+'px';bubble.style.top=Math.max(0,Math.min(vp.clientHeight-74,(e.clientY-vp.getBoundingClientRect().top)*vp.clientHeight/vp.getBoundingClientRect().height-36))+'px'}
bubble.onpointerup=e=>{if(!drag?.[2])restore();drag=null}
bubble.onpointercancel=()=>drag=null
bubble.onclick=e=>{if(!e.detail)restore()}
function restore(){mini=false;bubble.hidden=true;panel.hidden=false}
window.onresize=()=>{bubble.style.left=bubble.style.top=''}
document.onvisibilitychange=()=>{if(document.hidden)stop()}
window.onpagehide=stop;window.onoffline=()=>{stop();state(7,'Tarayıcı');timer=setTimeout(()=>state(8,'Tarayıcı'),1800)};window.ononline=stop
if(location.hash==='#panel')$('#float').click()
if(location.hash==='#mini'){$('#float').click();$('#min').click()}

const vp=$('#viewport')
function screens(){
 show('Ekran örnekleri','Görünüm seç. Kapatmak için önizlemenin üstündeki düğmeyi kullan.')
 function change(w,h,hash){
 dlg.close();stop();if(mini)restore();if(panel.classList.contains('float'))$('#float').click()
 const ratio=Math.min((innerWidth-14)/w,(innerHeight-65)/h)
 vp.style.cssText='inset:54px auto auto 50%;width:'+w+'px;height:'+h+'px;transform:translateX(-50%) scale('+ratio+');transform-origin:top center;border-radius:22px;box-shadow:0 0 0 2px #475979'
 if(hash)$('#float').click()
 if(hash==='mini')$('#min').click()
 $('#resetview').hidden=false
 }
 for(let item of [['Telefon',390,844],['Yatay tablet',1280,800],['Dikey tablet',800,1280],['Yüzen panel',520,740,'panel'],['Simge',390,700,'mini']])option(item[0],()=>change(...item.slice(1)))
}
on('resetview',()=>{vp.removeAttribute('style');if(mini)restore();if(panel.classList.contains('float'))$('#float').click();$('#resetview').hidden=true})

if(window.AnitaNative&&typeof window.AnitaNative.karargah==='function'){const hq=$('#karargah');hq.hidden=false;hq.onclick=()=>window.AnitaNative.karargah()}
if(window.AnitaNative&&typeof window.AnitaNative.floating==="function"){const floating=$("#nativeFloat");floating.hidden=false;floating.onclick=()=>window.AnitaNative.floating()}

if(window.AnitaNative&&typeof window.AnitaNative.apps==="function"){const apps=$("#apps");apps.hidden=false;apps.onclick=()=>window.AnitaNative.apps()}

if(window.AnitaNative&&typeof window.AnitaNative.screenSettings==="function"){const screen=$("#screenSettings");screen.hidden=false;screen.onclick=()=>window.AnitaNative.screenSettings()}

const ccRoot=$('#controlCenter');
function selectControlTheme(theme){
 if(theme!=='redwhite'&&theme!=='classic')return;
 document.body.dataset.theme=theme;
 if(geminiBridge&&typeof geminiBridge.setTheme==='function')geminiBridge.setTheme(theme);
}
window.anitaControlStatus=(data)=>{
 if(!data||typeof data!=='object')return;
 if(data.theme==='redwhite'||data.theme==='classic')document.body.dataset.theme=data.theme;
 if(['white','red','human','ruby'].includes(data.avatarPalette))applyAvatarPalette(data.avatarPalette);
 const val=(id,text)=>{const el=$(id);if(el)el.textContent=text};
 val('#ccFloatState',data.floating?'Yüzen ANITA açık (uygulamada gizli)':'Yüzen ANITA kapalı');
 val('#ccGeminiState',data.gemini?(data.model||'Gemini')+' · açık':'Gemini kapalı');
 val('#ccLiveVoice',data.liveVoice||'Varsayılan · mevcut ses');
 val('#ccKey',data.key?'Kayıtlı':'Eklenmedi');
 val('#ccSearchCard',data.searchCard?'Açık':'Kapalı');$('#ccSearchCard')?.setAttribute('aria-pressed',String(!!data.searchCard));
 val('#ccPen',data.pen?'Açık':'Kapalı');$('#ccPen')?.setAttribute('aria-pressed',String(!!data.pen));
 val('#ccPersona',data.persona?'Açık':'Kapalı');$('#ccPersona')?.setAttribute('aria-pressed',String(!!data.persona));
 val('#ccShareNotes',data.shareNotes?'Açık':'Kapalı');$('#ccShareNotes')?.setAttribute('aria-pressed',String(!!data.shareNotes));
 val('#ccScreenState',data.screen?'Erişilebilirlik izni açık':'İzin gerekli');
 val('#ccMic',data.mic?'İzin açık':'İzin gerekli');
 val('#ccBrightness',data.brightness?'Parlaklık izni açık':'Parlaklık izni gerekli');
 val('#ccDevice',data.device||'Android');
};
function refreshControlStatus(){if(geminiBridge&&typeof geminiBridge.controlStatus==='function')geminiBridge.controlStatus();}
function ccTab(key){
 ccRoot.dataset.view=key;
 ccRoot.querySelectorAll('[data-tab]').forEach(b=>b.classList.toggle('active',b.dataset.tab===key));
 ccRoot.querySelectorAll('[data-card]').forEach(c=>c.hidden=key!=='all'&&c.dataset.card!==key);
 $('#ccCommands').hidden=key!=='tablet';
}
function openControlCenter(){if(dlg.open)dlg.close();if(mode)stop();ccRoot.hidden=false;ccTab('all');refreshControlStatus();}
window.closeControlCenter=()=>{if(ccRoot.hidden)return false;ccRoot.hidden=true;return true;}
$('#ccClose').onclick=window.closeControlCenter;
ccRoot.querySelectorAll('[data-tab]').forEach(b=>b.onclick=()=>ccTab(b.dataset.tab));
ccRoot.querySelectorAll('.ccCardHead').forEach(h=>h.onclick=()=>ccTab(h.closest('[data-card]').dataset.card));
ccRoot.querySelectorAll('[data-action]').forEach(b=>b.onclick=()=>{
 const k=b.dataset.action;
 if(k==='classic'){selectControlTheme('classic');window.closeControlCenter();$('#settings').click();return;}
 if(k==='palette'){toggleAvatarPalette();return;}
 if(k==='commands'){ccTab('tablet');$('#ccCommands').scrollIntoView({block:'nearest'});return;}
 if(!geminiBridge)return;
 if(k==='pen'){if(typeof geminiBridge.setPen==='function')geminiBridge.setPen(b.getAttribute('aria-pressed')!=='true');return;}
 if(k==='persona'){if(typeof geminiBridge.setPersona==='function')geminiBridge.setPersona(b.getAttribute('aria-pressed')!=='true');return;}
 if(k==='sharenotes'){if(typeof geminiBridge.setShareNotes==='function')geminiBridge.setShareNotes(b.getAttribute('aria-pressed')!=='true');return;}
 if(k==='searchcard'){if(typeof geminiBridge.setSearchCard==='function')geminiBridge.setSearchCard(b.getAttribute('aria-pressed')!=='true');return;}
 if(k==='live'&&typeof geminiBridge.live==='function'){window.closeControlCenter();geminiBridge.live();}
 else if(k==='voice-studio'&&typeof geminiBridge.voiceStudio==='function')geminiBridge.voiceStudio();
 else if(k==='gemini')geminiBridge.configure();
 else if(k==='floating')geminiBridge.floating();
 else if(k==='screen')geminiBridge.screenSettings();
 else if(k==='apps')geminiBridge.apps();
});
document.addEventListener('visibilitychange',()=>{if(!document.hidden)refreshControlStatus();});
refreshControlStatus();
