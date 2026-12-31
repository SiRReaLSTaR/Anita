"""Build a throwaway QA page from the production HTML; fixture numbers never ship."""
from pathlib import Path
import shutil, sys
root=Path(__file__).resolve().parents[1]
out=Path(sys.argv[1]);out.mkdir(parents=True,exist_ok=True)
for asset in ('tul-overlay.webp','tul-human.webp','karargah-deck.webp'):
    shutil.copy(root/asset,out/asset)
html=(root/'karargah.html').read_text()
html=html.replace('<script>\n(()=>{','<script>window.__actions=[];window.KarargahNative={action:x=>window.__actions.push(x)};</script><script>\n(()=>{',1)
html=html.replace('</body>', '''<script>
(function(){
const d={actual:true,battery:84,charging:false,brightness:70,volume:50,storage:19.8,reminders:2,reminderRows:[{title:"Örnek: Su iç",time:"01 Oca 10:00"},{title:"Örnek: Proje testi",time:"01 Oca 14:00"}],alarmReady:true,calendar:3,calendarRows:[{title:"Örnek: Planlama",time:"10:00"},{title:"Örnek: Kod inceleme",time:"14:00"},{title:"Örnek: Dinlenme",time:"16:30"}],calendarAllowed:true,memory:8,memoryCapacity:50,geminiEnabled:true,voice:"Live oturumu açık",research:"Yüzen modda seçili",model:"3.5 Flash-Lite",version:"0.4.68",device:"Honor Pad 10 · örnek değerler",palette:"human",source:"örnek commit",screenPermission:true,brightnessPermission:true};
const read=id=>document.getElementById(id).textContent;
hqReceive({...d,battery:101,calendar:-1,calendarAllowed:false,storage:-1,reminderRows:[{title:"<img src=x onerror=alert(1)>",time:"10:00"}]});
const invalid=read("battery")==="—"&&read("calendar")==="—"&&read("storage")==="—"&&read("calendarInfo")==="Takvim izni kapalı"&&document.querySelector("#reminderRows .name").textContent==="<img src=x onerror=alert(1)>"&&!document.querySelector("#reminderRows img")&&!document.querySelector("#calendarRows .name");
hqReceive(JSON.stringify(d));
hqLive("listening");const listening=read("voice")==="ANITA dinliyor"&&read("hqLiveButton")==="LIVE · DURAKLAT"&&document.getElementById("hqLiveButton").getAttribute("aria-pressed")==="true";
document.getElementById("hqLiveButton").click();
hqLive("paused");const paused=read("hqLiveButton")==="LIVE · DEVAM ET"&&document.getElementById("hqLiveButton").getAttribute("aria-pressed")==="false";
hqLive("connecting");const connecting=read("hqLiveButton")==="BAĞLANTIYI İPTAL ET";
hqLive("speaking");const speaking=read("voice")==="ANITA konuşuyor";
hqReceive(JSON.stringify(d));const phaseStays=read("voice")==="ANITA konuşuyor";
hqLive("listening");document.querySelector('[data-action="review"]').click();
const bogus=document.createElement('button');bogus.dataset.action="removeAll";document.body.append(bogus);bogus.click();bogus.remove();
document.getElementById("connection").textContent="GÖRSEL QA · ÖRNEK VERİLER";
const ok=invalid&&listening&&paused&&connecting&&speaking&&phaseStays&&read("battery")==="84%"&&read("reminders")==="2"&&read("calendar")==="3"&&read("memory")==="8"&&read("memoryCapacity")===" / 50 not"&&document.querySelectorAll("#reminderRows .entry-row").length===2&&document.querySelectorAll("#calendarRows .entry-row").length===3&&document.getElementById("avatar").getAttribute("src")==="tul-human.webp"&&window.__actions.join(",")==="live,review"&&document.querySelectorAll(".panel").length===6;
const plate=new Image();plate.src="karargah-deck.webp";plate.hidden=true;document.body.append(plate);
window.addEventListener("load",()=>{const wide=innerWidth>=800&&innerWidth>innerHeight&&innerHeight>=480;const panels=[...document.querySelectorAll(".panel")];const layout=plate.naturalWidth>0&&(!wide||getComputedStyle(document.querySelector(".hq")).backgroundImage.includes("karargah-deck.webp"))&&(!wide||panels.every(p=>p.scrollHeight<=p.clientHeight+3))&&document.documentElement.scrollWidth<=innerWidth+1&&document.getElementById("avatar").naturalWidth>0&&document.getElementById("avatar").getBoundingClientRect().bottom<=document.querySelector(".core-title").getBoundingClientRect().top+1&&(!wide||document.documentElement.scrollHeight<=innerHeight+1);document.documentElement.dataset.qa=ok&&layout?"PASS":"FAIL";document.documentElement.dataset.viewport=innerWidth+"x"+innerHeight;document.documentElement.dataset.qaDetail=panels.map(p=>p.id+":"+p.clientHeight+"/"+p.scrollHeight).join(",")+";title="+Math.round(document.querySelector(".core-title").getBoundingClientRect().top)+";avatar="+Math.round(document.getElementById("avatar").getBoundingClientRect().bottom);});
})();
</script></body>''')
(out/'karargah.html').write_text(html)
