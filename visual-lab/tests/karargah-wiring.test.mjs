import test from 'node:test';
import assert from 'node:assert/strict';
import {readFileSync} from 'node:fs';
const load = name=>readFileSync(new URL('../android-test/'+name,import.meta.url),'utf8');
test('HQ is private, packaged and accessible through complete local and Live commands',()=>{
 assert.match(load('AndroidManifest.xml'),/android:name="\.KarargahActivity"[^>]*android:exported="false"/);
 assert.match(load('build.sh'),/karargah\.html/);
 assert.match(load('AnitaFloat.java'),/KarargahCommand\.open\(value\)/);
 assert.match(load('AnitaFloat.java'),/KarargahCommand\.open\(text\)/);
 assert.match(load('Lab.java'),/KarargahCommand\.open\(raw\)/);
 assert.match(load('GeminiLive.java'),/KarargahCommand\.open\(text\)/);
 assert.match(load('KarargahActivity.java'),/setBlockNetworkLoads\(true\)/);
});
test('real local data and explicit review stay separate from ordinary chat',()=>{
 const hq=load('KarargahActivity.java');
 assert.match(hq,/BATTERY_PROPERTY_CAPACITY/);
 assert.match(hq,/getStreamVolume/);
 assert.match(hq,/ReminderAccess\.pendingCount/);
 assert.match(hq,/CalendarAccess\.countToday/);
 assert.match(hq,/UpdateReview\.run/);
 assert.match(hq,/setPositiveButton\("İncele"/);
 assert.doesNotMatch(hq,/WebChromeClient|ACTION_CALL|ACTION_SEND|Runtime\.getRuntime/);
});
test('approved cockpit plate is local, no wireframe rings, native lists stay on device',()=>{
 const page=readFileSync(new URL('../karargah.html',import.meta.url),'utf8');
 const hq=load('KarargahActivity.java');
 assert.match(page,/karargah-deck\.webp/);
 assert.match(load('build.sh'),/karargah-deck\.webp/);
 assert.match(hq,/HOME\+"karargah-deck\.webp"/);
 assert.doesNotMatch(page,/class="orbit|class="projector"/);
 assert.match(hq,/ReminderAccess\.pendingPreview/);
 assert.match(hq,/CalendarAccess\.todayPreview/);
 assert.match(page,/id="reminderRows"/);
 assert.match(page,/id="calendarRows"/);
});
