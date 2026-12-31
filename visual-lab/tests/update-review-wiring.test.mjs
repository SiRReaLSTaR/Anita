import test from 'node:test';
import assert from 'node:assert/strict';
import {readFileSync} from 'node:fs';
const load = name => readFileSync(new URL('../android-test/'+name,import.meta.url),'utf8');
test('review reads only pinned public source and never writes GitHub or sends private chat history',()=>{
 const source=load('UpdateReview.java'), spec=load('UpdateReviewSpec.java'), build=load('build.sh');
 assert.match(source,/UpdateBuildSource\.SHA/);
 assert.match(source,/setRequestMethod\("GET"\)/);
 assert.match(source,/setInstanceFollowRedirects\(false\)/);
 assert.match(spec,/https:\/\/raw\.githubusercontent\.com\//);
 assert.match(spec,/\[a-f0-9\]\{40\}/);
 assert.match(source,/GeminiChat\.post\(model,apiKey,body\(payload\)\)/);
 assert.doesNotMatch(source,/setRequestMethod\("(POST|PUT|PATCH|DELETE)"\)|setRequestProperty\("Authorization"|notesForGemini|geminiHistory|personaForGemini|\.put\("tools"/);
 assert.match(build,/ANITA_SOURCE_SHA/);
 const workflow=readFileSync(new URL('../../.github/workflows/anita-release-065.yml',import.meta.url),'utf8');
 assert.match(workflow,/ANITA_SOURCE_SHA="\$GITHUB_SHA"/);
});
test('all paths route explicit mode to one read-only review, result displayed as a text card',()=>{
 const overlay=load('AnitaFloat.java'), lab=load('Lab.java'), live=load('GeminiLive.java');
 assert.match(overlay,/requestUpdateReview\(scope,null\)/);
 assert.match(overlay,/requestUpdateReview\(scope,live\)/);
 assert.match(overlay,/UpdateReview\.run\(scope,model,keys\.read\(\)\)/);
 assert.match(overlay,/PromptCard\.view\(overlayContext,"pen","Güncelleme Modu",result\.card/);
 assert.match(lab,/showTextCard\("pen","Güncelleme Modu",result\.card\)/);
 assert.match(live,/UpdateReviewSpec\.parse\(text\)!=null/);
 assert.match(readFileSync(new URL('../index.html',import.meta.url),'utf8'),/geminiBridge\.updateReview\(value,spoken\)/);
});
