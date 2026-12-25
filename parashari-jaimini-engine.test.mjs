import test from 'node:test';
import assert from 'node:assert/strict';
import {deriveParashariGrahaDrishti,deriveJaiminiRashiDrishti,deriveJaiminiCharaKarakas} from './parashari-jaimini-engine.mjs';

test('Parashari aspects keep special graha drishti separate',()=>{
 const r=deriveParashariGrahaDrishti({planets:{Mars:0,Jupiter:30,Saturn:60,Sun:90}});
 assert.deepEqual(r.aspects.filter(x=>x.planet==='Mars').map(x=>x.houseOffset),[4,7,8]);
 assert.deepEqual(r.aspects.filter(x=>x.planet==='Jupiter').map(x=>x.houseOffset),[5,7,9]);
 assert.deepEqual(r.aspects.filter(x=>x.planet==='Saturn').map(x=>x.houseOffset),[3,7,10]);
 assert.equal(r.aspects.filter(x=>x.planet==='Sun').length,1);
});
test('Jaimini movable sign aspects fixed signs except adjacent sign',()=>{
 const r=deriveJaiminiRashiDrishti({planets:{Sun:0}});
 const aries=r.signAspects.filter(x=>x.fromSign==='Aries').map(x=>x.targetSign);
 assert.deepEqual(aries,['Leo','Scorpio','Aquarius']);
});
test('Jaimini dual sign aspects other dual signs',()=>{
 const r=deriveJaiminiRashiDrishti({planets:{Sun:60}});
 const gemini=r.signAspects.filter(x=>x.fromSign==='Gemini').map(x=>x.targetSign);
 assert.deepEqual(gemini,['Virgo','Sagittarius','Pisces']);
});
test('Jaimini Chara Karaka exposes selected seven/eight scheme',()=>{
 const planets={Sun:10,Moon:20,Mars:5,Mercury:15,Jupiter:25,Venus:12,Saturn:2,Rahu:8};
 const eight=deriveJaiminiCharaKarakas({planets});
 const seven=deriveJaiminiCharaKarakas({planets,scheme:'seven-karaka'});
 assert.equal(eight.karakas.length,8);
 assert.equal(seven.karakas.length,7);
 assert.equal(eight.karakas[0].karaka,'Atmakaraka');
});
test('rejects missing or invalid longitudes',()=>{
 assert.throws(()=>deriveJaiminiRashiDrishti({planets:{Sun:360}}));
 assert.throws(()=>deriveJaiminiCharaKarakas({planets:{Sun:1}}));
});
