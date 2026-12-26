import test from 'node:test';
import assert from 'node:assert/strict';
import {calculateVimshottari,getActiveVimshottari,predictVimshottari} from './vimshottari-engine.mjs';
const dasha=calculateVimshottari({moonLongitude:12.5,birthDateTime:"1982-06-21T21:35:00.000Z"});
test("calculates birth Mahadasha balance from Moon nakshatra",()=>{
 assert.equal(dasha.calculationStatus,"CALCULATED_FROM_SUPPLIED_SIDEREAL_MOON_LONGITUDE");
 assert.ok(dasha.balanceAtBirthYears>0);
 assert.equal(dasha.levels.length,5);
 assert.equal(dasha.activeAtBirth.length,5);
});
test("returns active five-level periods at a selected date",()=>{
 const r=getActiveVimshottari(dasha,"1983-06-21T21:35:00.000Z");
 assert.equal(r.complete,true);
 assert.equal(r.active.length,5);
 assert.ok(new Date(r.active[0].endUtc)>new Date(r.active[0].startUtc));
});
test("evaluates Dasha activation separately from event promise",()=>{
 const r=predictVimshottari({dasha,significators:{Ketu:{houses:[2,7]},Venus:{houses:[2,7,11]},Sun:{houses:[6,10]},Moon:{houses:[5,11]},Mars:{houses:[8]},Rahu:{houses:[10]},Jupiter:{houses:[9]},Saturn:{houses:[6,8]},Mercury:{houses:[2,10]}},topic:{label:"Marriage",supportiveHouses:[2,7,11],cautionHouses:[1,6,10]},atDateTime:"1983-06-21T21:35:00.000Z"});
 assert.equal(r.calculationStatus,"INTERPRETATION_FROM_SUPPLIED_SIGNIFICATORS");
 assert.equal(r.layers.length,5);
});
test("rejects invalid Moon longitude",()=>{
 assert.throws(()=>calculateVimshottari({moonLongitude:361,birthDateTime:"1982-01-01T00:00:00Z"}),/moonLongitude/);
});

test("custom year length is used consistently for sub-period durationYears",()=>{
 const custom=calculateVimshottari({moonLongitude:12.5,birthDateTime:"1982-06-21T21:35:00.000Z",yearDays:360,levels:5});
 const active=getActiveVimshottari(custom,"1983-06-21T21:35:00.000Z");
 assert.equal(custom.yearConvention.days,360);
 for(const period of active.active.slice(1)) {
  assert.ok(Math.abs(period.durationYears-period.durationDays/360)<1e-7);
 }
});
