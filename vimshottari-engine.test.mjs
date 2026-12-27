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

test('does not expose periods beyond the requested calculation horizon',()=>{
 const limited=calculateVimshottari({moonLongitude:12.5,birthDateTime:"1982-06-21T21:35:00.000Z",untilYears:1});
 const horizon=new Date(limited.coverageEndUtc);
 const justBefore=new Date(horizon.getTime()-1);
 const before=getActiveVimshottari(limited,justBefore);
 const at=getActiveVimshottari(limited,horizon);
 assert.equal(before.rangeStatus,'WITHIN_CALCULATED_HORIZON');
 assert.ok(before.active.length>0);
 assert.equal(at.rangeStatus,'OUTSIDE_CALCULATED_HORIZON');
 assert.deepEqual(at.active,[]);
 assert.equal(at.complete,false);
});
test('Mahadasha and nested periods use half-open boundaries',()=>{
 const first=dasha.mahadashas[0];
 const boundary=first.endUtc;
 const atBoundary=getActiveVimshottari(dasha,boundary);
 assert.notEqual(atBoundary.active[0]?.lord,first.lord);
 const before=getActiveVimshottari(dasha,new Date(new Date(boundary).getTime()-1).toISOString());
 assert.equal(before.active[0]?.lord,first.lord);
});

test('materializes all five nested Vimshottari levels in the exported timeline',()=>{
 const full=calculateVimshottari({moonLongitude:12.5,birthDateTime:"1982-06-21T21:35:00.000Z",levels:5});
 const first=full.mahadashas[0];
 assert.equal(first.level,1);
 assert.equal(first.children.length,9);
 assert.equal(first.children[0].level,2);
 assert.equal(first.children[0].children.length,9);
 assert.equal(first.children[0].children[0].level,3);
 assert.equal(first.children[0].children[0].children.length,9);
 assert.equal(first.children[0].children[0].children[0].level,4);
 assert.equal(first.children[0].children[0].children[0].children.length,9);
 assert.equal(first.children[0].children[0].children[0].children[0].level,5);
 assert.ok(full.periods.some(period=>period.level===5));
 assert.equal(Math.max(...full.periods.map(period=>period.level)),5);
});
