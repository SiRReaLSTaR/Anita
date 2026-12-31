"""Build a throwaway QA page from the production HTML; fixture numbers never ship."""
from pathlib import Path
import shutil, sys
root=Path(__file__).resolve().parents[1]
out=Path(sys.argv[1]);out.mkdir(parents=True,exist_ok=True)
for asset in ('tul-overlay.webp','tul-human.webp'):
    shutil.copy(root/asset,out/asset)
html=(root/'karargah.html').read_text()
html=html.replace('<script>\n(()=>{','<script>window.__actions=[];window.KarargahNative={action:x=>window.__actions.push(x)};</script><script>\n(()=>{',1)
html=html.replace('</body>', '''<script>
(function(){
const d={actual:true,battery:84,charging:false,brightness:70,volume:50,storage:19.8,reminders:2,alarmReady:true,calendar:3,calendarAllowed:true,memory:8,voice:"Live oturumu açık",research:"Yüzen modda seçili",model:"3.5 Flash-Lite",version:"0.4.66",device:"Honor Pad 10 · örnek değerler",palette:"white",source:"örnek commit",screenPermission:true,brightnessPermission:true};
const read=id=>document.getElementById(id).textContent;
hqReceive({...d,battery:101,calendar:-1,calendarAllowed:false,storage:-1});
const invalid=read("battery")==="—"&&read("calendar")==="—"&&read("storage")==="—"&&read("calendarInfo")==="Takvim izni kapalı";
hqReceive(JSON.stringify(d));document.querySelector('[data-action="review"]').click();
const bogus=document.createElement('button');bogus.dataset.action="removeAll";document.body.append(bogus);bogus.click();bogus.remove();
document.getElementById("connection").textContent="GÖRSEL QA · ÖRNEK VERİLER";
const ok=invalid&&read("battery")==="84%"&&read("reminders")==="2"&&read("calendar")==="3"&&read("memory")==="8"&&window.__actions.join(",")==="review"&&document.querySelectorAll(".panel").length===6;
window.addEventListener("load",()=>{const layout=document.documentElement.scrollWidth<=innerWidth+1&&document.getElementById("avatar").naturalWidth>0&&document.getElementById("avatar").getBoundingClientRect().bottom<=document.querySelector(".core-title").getBoundingClientRect().top+1&&(innerWidth<851||innerHeight<540||document.documentElement.scrollHeight<=innerHeight+1);document.documentElement.dataset.qa=ok&&layout?"PASS":"FAIL";document.documentElement.dataset.viewport=innerWidth+"x"+innerHeight;});
})();
</script></body>''')
(out/'karargah.html').write_text(html)
