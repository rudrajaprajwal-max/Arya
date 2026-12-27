import test from 'node:test';
import assert from 'node:assert/strict';
import {deriveKPSignificators,evaluateKPPrediction,evaluateKPLifePromise} from './prediction-engine.mjs';
const planets={
  Moon:{house:2,ownedHouses:[1],starLord:"Venus"},
  Venus:{house:7,ownedHouses:[2,9],starLord:"Moon"},
  Saturn:{house:8,ownedHouses:[10,11],starLord:"Venus"}
};
test("derives auditable four-fold KP significators",()=>{
 const r=deriveKPSignificators({planets});
 assert.equal(r.calculationStatus,"DERIVED_FROM_SUPPLIED_PLANET_HOUSE_DATA");
 assert.ok(r.planets.Moon.houses.includes(7));
 assert.ok(r.planets.Moon.evidence.some(x=>x.rule==="planet-in-star-of-occupant"));
});
test("evaluates event promise indicators and returns non-guaranteed remedies",()=>{
 const sig={Venus:{houses:[2,7,11]},Moon:{houses:[2,7]},Saturn:{houses:[8,10]}};
 const r=evaluateKPPrediction({topic:"marriage",cuspNumber:7,cusp:{subLord:"Venus"},significators:sig,dashaPlanets:["Moon","Saturn"]});
 assert.equal(r.verdict,"SUPPORTIVE_INDICATION");
 assert.ok(r.remedies.items.length);
 assert.match(r.interpretation,/not a guaranteed/);
});
test("requires chart-derived sublord significations and valid topic",()=>{
 assert.throws(()=>evaluateKPPrediction({topic:"unknown",cusp:{subLord:"Venus"},significators:{}}),/Unsupported topic/);
 assert.throws(()=>evaluateKPPrediction({topic:"career",cusp:{subLord:"Venus"},significators:{}}),/missing/);
});

test("evaluates KP life promise through cusp star and sub lord evidence",()=>{
 const r=evaluateKPLifePromise({topic:"career",cuspNumber:10,cusp:{starLord:"Moon",subLord:"Venus",subSubLord:"Saturn"},significators:{Moon:{houses:[2,6,10]},Venus:{houses:[2,10,11]},Saturn:{houses:[8,10]}}});
 assert.equal(r.promise,"SUPPORTIVE_PROMISE_INDICATION");
 assert.equal(r.evidence.cuspChain.length,3);
 assert.equal(r.timing.status,"NOT_ASSESSED");
});
test("does not force a yes/no life promise when testimony is mixed",()=>{
 const r=evaluateKPLifePromise({topic:"marriage",cusp:{starLord:"Moon",subLord:"Saturn"},significators:{Moon:{houses:[2,7]},Saturn:{houses:[6,10]}}});
 assert.equal(r.promise,"CHALLENGING_OR_DENIAL_INDICATION");
});

test("rejects out-of-range houses in supplied significator evidence",()=>{
 assert.throws(()=>evaluateKPPrediction({topic:"career",cusp:{subLord:"Venus"},significators:{Venus:{houses:[2,13]}}}),/1-12/);
 assert.throws(()=>evaluateKPLifePromise({topic:"career",cusp:{starLord:"Moon",subLord:"Venus"},significators:{Moon:{houses:[0]},Venus:{houses:[10]}}}),/1-12/);
});
test("rejects malformed or unresolved Dasha planet references",()=>{
 const sig={Venus:{houses:[2,6,10,11]}};
 assert.throws(()=>evaluateKPPrediction({topic:"career",cusp:{subLord:"Venus"},significators:sig,dashaPlanets:[""]}),/non-empty planet names/);
 assert.throws(()=>evaluateKPPrediction({topic:"career",cusp:{subLord:"Venus"},significators:sig,dashaPlanets:["Rahu"]}),/Dasha planet is missing/);
});

test("rejects fractional, duplicate-range and malformed owned-house chart inputs",()=>{
 assert.throws(()=>deriveKPSignificators({planets:{Moon:{house:2,ownedHouses:[1,13],starLord:"Venus"},Venus:{house:7,ownedHouses:[],starLord:"Moon"}}}),/ownedHouses/);
 assert.throws(()=>deriveKPSignificators({planets:{Moon:{house:2.5,ownedHouses:[],starLord:"Venus"}}}),/house/);
});
test("life-promise evaluation rejects unresolved cusp star and sub-sub lords",()=>{
 const significators={Venus:{houses:[2,6,10,11]}};
 assert.throws(()=>evaluateKPLifePromise({topic:"career",cusp:{starLord:"Moon",subLord:"Venus"},significators}),/Missing significator houses for Moon/);
 assert.throws(()=>evaluateKPLifePromise({topic:"career",cusp:{starLord:"Venus",subLord:"Venus",subSubLord:"Rahu"},significators}),/Missing significator houses for Rahu/);
});
test("deduplicates valid significator house links without changing their evidence",()=>{
 const r=deriveKPSignificators({planets:{
  Moon:{house:2,ownedHouses:[2,1],starLord:"Venus"},
  Venus:{house:7,ownedHouses:[2,9],starLord:"Moon"}
 }});
 assert.equal(new Set(r.planets.Moon.houses).size,r.planets.Moon.houses.length);
 assert.ok(r.planets.Moon.evidence.some(e=>e.rule==="planet-owns-house"&&e.house===2));
});
