import test from 'node:test';
import assert from 'node:assert/strict';
import {readFileSync} from 'node:fs';
const load = name => readFileSync(new URL('../android-test/'+name, import.meta.url),'utf8');
test('all app paths send navigation directly through the device app launcher',()=>{
 const overlay=load('AnitaFloat.java'), lab=load('Lab.java'), actions=load('TabletActions.java');
 assert.doesNotMatch(overlay+lab,/NavigationActivity\.open\(/);
 assert.match(overlay,/TabletActions\.openNavigation\(this,text\)/);
 assert.equal((lab.match(/TabletActions\.openNavigation\(/g)||[]).length,3);
 assert.match(actions,/new Intent\(Intent\.ACTION_VIEW,Uri\.parse\(command\.mapsUrl\(\)\)\)\.setPackage\(MAPS\)/);
 assert.match(actions,/MAPS="com\.google\.android\.apps\.maps"/);
});
test('the installed candidate has no internal map activity, location permission or map asset bundle',()=>{
 assert.doesNotMatch(load('AndroidManifest.xml'),/NavigationActivity|ACCESS_(?:FINE|COARSE)_LOCATION/);
 assert.match(load('AndroidManifest.xml'),/com\.google\.android\.apps\.maps/);
 assert.doesNotMatch(load('build.sh'),/cp -r \.\.\/navigation|NavigationActivity\.java|NavigationLocation\.java/);
 assert.doesNotMatch(load('AnitaFloat.java'),/navigationOpen|navigationSession|navigationTimeout|navigationToken/);
});
