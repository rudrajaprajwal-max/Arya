import test from 'node:test';
import assert from 'node:assert/strict';
import {deriveKPSignificators,evaluateKPPrediction} from './prediction-engine.mjs';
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
