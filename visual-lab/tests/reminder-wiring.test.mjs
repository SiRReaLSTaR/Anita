import test from 'node:test';
import assert from 'node:assert/strict';
import {readFileSync} from 'node:fs';
const load = name => readFileSync(new URL('../android-test/'+name,import.meta.url),'utf8');
test('reminders use the real alarm manager and private notification',()=>{
 const access=load('ReminderAccess.java'), manifest=load('AndroidManifest.xml'), receiver=load('ReminderReceiver.java');
 assert.match(access,/setExactAndAllowWhileIdle\(AlarmManager\.RTC_WAKEUP,r\.when,alarm\(c,r\.id\)\)/);
 assert.match(access,/getBroadcast\(c,id,i,PendingIntent\.FLAG_UPDATE_CURRENT\|PendingIntent\.FLAG_IMMUTABLE\)/);
 assert.match(access,/manager\.notify\(CHANNEL,found\.id,notice\)/);
 assert.match(access,/setVisibility\(Notification\.VISIBILITY_PRIVATE\)/);
 assert.match(access,/e\.commit\(\)/);
 assert.match(access,/!notifications\(c\)\|\|!exact\(c\)/);
 assert.match(manifest,/android:name="\.ReminderReceiver" android:exported="false"/);
 for(const p of ['POST_NOTIFICATIONS','SCHEDULE_EXACT_ALARM','RECEIVE_BOOT_COMPLETED'])assert.ok(manifest.includes(p));
 assert.match(receiver,/Intent\.ACTION_BOOT_COMPLETED/);
 assert.match(receiver,/Intent\.ACTION_MY_PACKAGE_REPLACED/);
 assert.match(receiver,/ReminderAccess\.restore\(c\)/);
 assert.doesNotMatch(access+receiver,/HttpURLConnection|GeminiLive|startForegroundService|RECORD_AUDIO/);
});
test('floating Live, local, and main UI all route explicit reminder commands',()=>{
 assert.match(load('AnitaFloat.java'),/ReminderAccess\.run\(this,command\)/);
 assert.match(load('AnitaFloat.java'),/handleReminder\(reminder,live\)/);
 assert.match(load('AnitaFloat.java'),/handleReminder\(reminder,null\)/);
 assert.match(load('GeminiLive.java'),/ReminderCommand\.parse\(text,java\.time\.LocalDateTime\.now\(\)\)/);
 assert.match(load('Lab.java'),/ReminderAccess\.run\(this,cmd\)/);
 assert.match(load('Lab.java'),/ReminderAccess\.restore\(this\)/);
 assert.match(readFileSync(new URL('../index.html',import.meta.url),'utf8'),/geminiBridge\.reminder\(value,spoken\)/);
 assert.match(load('build.sh'),/ReminderAccess\.java ReminderReceiver\.java/);
});
