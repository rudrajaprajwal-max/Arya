import test from 'node:test';
import assert from 'node:assert/strict';
import { deriveKP, deriveVedic } from './astrology-engine.mjs';

test('KP zero degrees starts Ashwini/Ketu/Ketu', () => {
 const r=deriveKP({planets:{Sun:0},cusps:{1:0}});
 assert.equal(r.planets.Sun.nakshatra,'Ashwini');
 assert.equal(r.planets.Sun.starLord,'Ketu');
 assert.equal(r.planets.Sun.subLord,'Ketu');
});
test('KP sub-lord changes within Ashwini according to Vimshottari proportions', () => {
 const r=deriveKP({planets:{A:0,B:13.333333*7/120+0.0001},cusps:{1:0}});
 assert.equal(r.planets.A.subLord,'Ketu');
 assert.equal(r.planets.B.subLord,'Venus');
});
test('Vedic derives sign, nakshatra and D9/D10', () => {
 const r=deriveVedic({planets:{Sun:0,Moon:30}});
 assert.equal(r.planets.Sun.rashi,'Aries');
 assert.equal(r.planets.Sun.nakshatra.name,'Ashwini');
 assert.equal(r.planets.Sun.d9.sign,'Aries');
 assert.equal(r.planets.Sun.d10.sign,'Aries');
 assert.equal(r.planets.Moon.rashi,'Taurus');
});
test('longitude wraps at 360 degrees', () => {
 const r=deriveVedic({planets:{X:360}});
 assert.equal(r.planets.X.rashi,'Aries');
});

test('Navamsa D9 maps all 108 sign-pada segments by sign modality', () => {
 const signs=['Aries','Taurus','Gemini','Cancer','Leo','Virgo','Libra','Scorpio','Sagittarius','Capricorn','Aquarius','Pisces'];
 for(let sign=0;sign<12;sign++) {
  const start=sign%3===0?sign:sign%3===1?(sign+8)%12:(sign+4)%12;
  for(let part=0;part<9;part++) {
   const longitude=sign*30+(part+0.5)*(30/9);
   const result=deriveVedic({planets:{Test:longitude}}).planets.Test;
   assert.equal(result.d9.part,part+1,`D9 part for sign ${sign}, segment ${part+1}`);
   assert.equal(result.d9.sign,signs[(start+part)%12],`D9 sign for sign ${sign}, segment ${part+1}`);
  }
 }
});

test('Navamsa D9 handles exact 3-degree-20-minute boundaries and zodiac wrap', () => {
 const step=30/9;
 assert.equal(deriveVedic({planets:{A:0}}).planets.A.d9.part,1);
 assert.equal(deriveVedic({planets:{B:step}}).planets.B.d9.part,2);
 assert.equal(deriveVedic({planets:{C:360-step/2}}).planets.C.d9.part,9);
 assert.equal(deriveVedic({planets:{D:360}}).planets.D.d9.sign,'Aries');
});

test('Dashamsha D10 maps odd and even signs from their distinct starting signs', () => {
 const signs=['Aries','Taurus','Gemini','Cancer','Leo','Virgo','Libra','Scorpio','Sagittarius','Capricorn','Aquarius','Pisces'];
 for(let sign=0;sign<12;sign++) {
  const start=sign%2===0?sign:(sign+8)%12;
  for(let part=0;part<10;part++) {
   const longitude=sign*30+(part*3)+1.5;
   const result=deriveVedic({planets:{Test:longitude}}).planets.Test;
   assert.equal(result.d10.part,part+1);
   assert.equal(result.d10.sign,signs[(start+part)%12]);
  }
 }
});

test('longitude maps reject null, blank and boolean values instead of coercing them to degrees', () => {
 for (const invalid of [null, '', '   ', true, false, {}, []]) {
  assert.throws(() => deriveKP({planets:{Sun:invalid},cusps:{1:0}}), /invalid longitude/);
  assert.throws(() => deriveVedic({planets:{Sun:invalid}}), /invalid longitude/);
 }
});
test('longitude maps continue to accept finite numeric strings for API compatibility', () => {
 assert.equal(deriveVedic({planets:{Sun:'30'}}).planets.Sun.rashi,'Taurus');
});

import { deriveKPSignificators } from './astrology-engine.mjs';

test('four-step KP significators preserve the declared step order and de-duplicate summary',()=>{
 const planets={Ketu:0,Venus:13.4,X:0.5,Y:14};
 const planetHouse={Ketu:1,Venus:2,X:3,Y:4};
 const cuspOwnership={1:'Venus',2:'Ketu',3:'Venus',4:'Ketu',5:'Venus',6:'Ketu',7:'Venus',8:'Ketu',9:'Venus',10:'Ketu',11:'Venus',12:'Ketu'};
 const r=deriveKPSignificators({planets,planetHouse,cuspOwnership});
 const h1=r.houses[1];
 assert.equal(r.calculationStatus,'FOUR_STEP_DERIVED_FROM_SUPPLIED_CHART_DATA');
 assert.deepEqual(h1.steps.map(s=>s.step),[1,2,3,4]);
 assert.deepEqual(h1.steps[0].planets,['Ketu','X']);
 assert.deepEqual(h1.steps[1].planets,['Ketu']);
 assert.deepEqual(h1.steps[2].planets,['Venus','Y']);
 assert.deepEqual(h1.steps[3].planets,['Venus']);
 assert.deepEqual(h1.orderedPlanets,['Ketu','X','Venus','Y']);
 assert.equal(r.nodePolicy,'NOT_APPLIED_REQUIRES_PRACTITIONER_PROFILE');
});
test('four-step KP significator derivation rejects missing house mappings and owners',()=>{
 const planets={A:0};
 const ownership={1:'A',2:'A',3:'A',4:'A',5:'A',6:'A',7:'A',8:'A',9:'A',10:'A',11:'A',12:'A'};
 assert.throws(()=>deriveKPSignificators({planets,planetHouse:{},cuspOwnership:ownership}),/planetHouse/);
 assert.throws(()=>deriveKPSignificators({planets,planetHouse:{A:1},cuspOwnership:{...ownership,12:'Missing'}}),/cuspOwnership/);
});


import { deriveKPFourStepTheory } from './astrology-engine.mjs';

test('published KP Four-Step Theory returns the distinct planet-Star-Sub-Sub-Star chain', () => {
  const planets = { P: 16, Venus: 13.4, Sun: 35, Saturn: 0, Rahu: 0, Ketu: 0 };
  const planetHouse = { P: 1, Venus: 2, Sun: 3, Saturn: 3, Rahu: 3, Ketu: 3 };
  const cuspOwnership = {
    1: 'P', 2: 'Venus', 3: 'Sun', 4: 'P', 5: 'Venus', 6: 'Sun',
    7: 'P', 8: 'Venus', 9: 'Sun', 10: 'P', 11: 'Venus', 12: 'Sun'
  };
  const result = deriveKPFourStepTheory({ planets, planetHouse, cuspOwnership });
  const p = result.houses.P;
  assert.equal(result.method, 'PUBLISHED_PLANET_CHAIN_FOUR_STEP_THEORY');
  assert.deepEqual(p.chain, {
    planet: 'P', starLord: 'Venus', subLord: 'Sun', starLordOfSubLord: 'Sun'
  });
  assert.deepEqual(p.steps.map(step => step.role), [
    'PLANET', 'STAR_LORD', 'SUB_LORD', 'STAR_LORD_OF_SUB_LORD'
  ]);
  assert.deepEqual(p.steps.map(step => step.agent), ['P', 'Venus', 'Sun', 'Sun']);
  assert.deepEqual(p.steps[0].primaryHouses, [1, 4, 7, 10]);
  assert.deepEqual(p.steps[1].primaryHouses, [2, 5, 8, 11]);
  assert.deepEqual(p.steps[1].secondaryHouses, []);
  assert.equal(result.nodePolicy, 'none');
  assert.equal(result.conjunctionPolicy, 'none');
});

test('published KP Four-Step Theory keeps its planet chain separate from house-centric four-fold output', () => {
  const input = {
    planets: { P: 16, Venus: 13.4, Sun: 35, Saturn: 0, Rahu: 0, Ketu: 0 },
    planetHouse: { P: 1, Venus: 2, Sun: 3, Saturn: 3, Rahu: 3, Ketu: 3 },
    cuspOwnership: {
      1: 'P', 2: 'Venus', 3: 'Sun', 4: 'P', 5: 'Venus', 6: 'Sun',
      7: 'P', 8: 'Venus', 9: 'Sun', 10: 'P', 11: 'Venus', 12: 'Sun'
    }
  };
  const published = deriveKPFourStepTheory(input);
  const houseCentric = deriveKPSignificators(input);
  assert.equal(published.method, 'PUBLISHED_PLANET_CHAIN_FOUR_STEP_THEORY');
  assert.equal(houseCentric.houses[1].method.includes('planet in star of occupant'), true);
  assert.notDeepEqual(published.houses.P.steps.map(step => step.agent), houseCentric.houses[1].steps.map(step => step.planets));
});

test('published KP Four-Step Theory rejects incomplete house data and missing chain planets', () => {
  const ownership = Object.fromEntries(Array.from({ length: 12 }, (_, i) => [i + 1, 'P']));
  assert.throws(() => deriveKPFourStepTheory({
    planets: { P: 16 }, planetHouse: {}, cuspOwnership: ownership
  }), /planetHouse/);
  assert.throws(() => deriveKPFourStepTheory({
    planets: { P: 16 }, planetHouse: { P: 1 }, cuspOwnership: ownership
  }), /requires supplied longitudes/);
});


function fourStepPolicyFixture(planets) {
  const names = Object.keys(planets);
  const planetHouse = Object.fromEntries(names.map((name, index) => [name, (index % 12) + 1]));
  const cuspOwnership = Object.fromEntries(Array.from({ length: 12 }, (_, index) => [
    index + 1, names[index % names.length]
  ]));
  return { planets, planetHouse, cuspOwnership };
}

test('published Four-Step node policy adds the sign lord as a separate selectable agent', () => {
  const planets = {
    Ketu: 0, Venus: 13.4, Sun: 35, Moon: 45, Mars: 50,
    Rahu: 180, Jupiter: 210, Saturn: 240, Mercury: 270
  };
  const fixture = fourStepPolicyFixture(planets);
  const withoutPolicy = deriveKPFourStepTheory(fixture);
  const withPolicy = deriveKPFourStepTheory({ ...fixture, nodePolicy: 'sign_lord_agent' });
  assert.equal(withoutPolicy.nodePolicy, 'none');
  assert.deepEqual(withoutPolicy.houses.Ketu.steps[0].associatedAgents, []);
  assert.equal(withPolicy.nodePolicy, 'sign_lord_agent');
  assert.deepEqual(withPolicy.houses.Ketu.steps[0].associatedAgents, ['Mars']);
  assert.equal(withPolicy.practitionerApproval, 'PENDING');
});

test('published Four-Step conjunction policy applies the inclusive 3-degree-20-minute orb', () => {
  const planets = {
    Ketu: 250, Venus: 13.4, Sun: 16.7333333333333, Moon: 90,
    Mars: 120, Rahu: 200, Jupiter: 220, Saturn: 280, Mercury: 320
  };
  const fixture = fourStepPolicyFixture(planets);
  const disabled = deriveKPFourStepTheory(fixture);
  const enabled = deriveKPFourStepTheory({ ...fixture, conjunctionPolicy: 'within_3deg20' });
  const outside = deriveKPFourStepTheory({
    ...fixture,
    planets: { ...planets, Sun: 16.7333433333333 },
    conjunctionPolicy: 'within_3deg20'
  });
  assert.deepEqual(disabled.houses.Venus.steps[0].associatedAgents, []);
  assert.ok(enabled.houses.Venus.steps[0].associatedAgents.includes('Sun'));
  assert.ok(!outside.houses.Venus.steps[0].associatedAgents.includes('Sun'));
  assert.equal(enabled.conjunctionOrbDegrees, 3 + 20 / 60);
});

test('published Four-Step conjunction detection handles the 0/360 zodiac wrap', () => {
  const planets = {
    Ketu: 359, Venus: 45, Sun: 90, Moon: 135, Mars: 180,
    Rahu: 2.3333333333333, Jupiter: 225, Saturn: 270, Mercury: 315
  };
  const result = deriveKPFourStepTheory({
    ...fourStepPolicyFixture(planets),
    conjunctionPolicy: 'within_3deg20'
  });
  assert.ok(result.houses.Ketu.steps[0].associatedAgents.includes('Rahu'));
});

test('published Four-Step policy selectors reject unknown values', () => {
  const fixture = fourStepPolicyFixture({
    Ketu: 0, Venus: 13.4, Sun: 35, Moon: 45, Mars: 50,
    Rahu: 180, Jupiter: 210, Saturn: 240, Mercury: 270
  });
  assert.throws(() => deriveKPFourStepTheory({ ...fixture, nodePolicy: 'guess' }), /nodePolicy/);
  assert.throws(() => deriveKPFourStepTheory({ ...fixture, conjunctionPolicy: 'wide_orb' }), /conjunctionPolicy/);
});


test('selected node sign-lord policy rejects a chart missing the node sign lord', () => {
  const cuspOwnership = Object.fromEntries(Array.from({ length: 12 }, (_, index) => [index + 1, 'Ketu']));
  assert.throws(() => deriveKPFourStepTheory({
    planets: { Ketu: 0 },
    planetHouse: { Ketu: 1 },
    cuspOwnership,
    nodePolicy: 'sign_lord_agent'
  }), /requires supplied sign lord Mars/);
});
