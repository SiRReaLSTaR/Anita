import test from 'node:test';
import assert from 'node:assert/strict';
import fs from 'node:fs';
const read = p=>fs.readFileSync(new URL('../'+p,import.meta.url),'utf8');
test('voice studio is visible from the control center and reports selected voice',()=>{
 assert.match(read('ui'), /data-action="voice-studio"/);
 assert.match(read('app.js'), /geminiBridge\.voiceStudio\(/);
 assert.match(read('android-test/Lab.java'), /public void voiceStudio\(/);
 assert.match(read('android-test/Lab.java'), /state\.put\("liveVoice"/);
});
test('main and floating live share persisted selection, and changed voice invalidates resume',()=>{
 assert.match(read('android-test/Lab.java'), /live\.voice\(selectedLiveVoice\(this\)\)/);
 assert.match(read('android-test/AnitaFloat.java'), /live\.voice\(attemptVoice\)/);
 assert.match(read('android-test/AnitaFloat.java'), /!chosenVoice\.equals\(attemptVoice\)/);
 assert.match(read('android-test/GeminiLive.java'), /LiveVoices\.configure\(/);
});
test('preview is explicit, uses fixed text only and never starts a microphone or includes user context',()=>{
 const preview=read('android-test/VoicePreview.java');
 assert.match(preview,/LiveVoices\.previewSetup\(/);
 assert.match(preview,/LiveVoices\.SAMPLE/);
 assert.doesNotMatch(preview,/AudioRecord|startRecording|notesForGemini|personaForGemini|googleSearch/);
 assert.match(preview,/MAX_BYTES/);
 assert.match(preview,/TIMEOUT_MS/);
 const lab=read('android-test/Lab.java');
 assert.match(lab,/AnitaFloat\.active!=null/);
 assert.match(lab,/cancelVoicePreview\(\)/);
});
