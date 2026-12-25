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
