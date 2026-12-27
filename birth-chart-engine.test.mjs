import test from 'node:test';
import assert from 'node:assert/strict';
import { calculateBirthChart, wholeSignHouseNumber, placidusHouseNumber } from './birth-chart-engine.mjs';
import { deriveKP, deriveVedic } from './astrology-engine.mjs';

const birth = {
  date: '1982-06-22', time: '03:05:00', timezoneOffsetMinutes: 330,
  latitude: 22.5726, longitude: 88.3639, placeLabel: 'Kolkata, India'
};

test('KP birth chart calculates planets, Placidus cusps and KP lords', () => {
  const chart = calculateBirthChart({ ...birth, system: 'KP' });
  assert.equal(chart.calculationStatus, 'CALCULATED');
  assert.equal(chart.system, 'KP');
  assert.equal(chart.ayanamsha, 'krishnamurti');
  assert.equal(chart.houseSystem, 'placidus');
  assert.ok(chart.planets.Sun.longitude >= 0 && chart.planets.Sun.longitude < 360);
  assert.ok(chart.kp.planets.Sun.starLord);
  assert.ok(chart.kp.planets.Sun.subLord);
  assert.ok(chart.kp.cusps[1].subLord);
  assert.ok(chart.dasha.birthMahadasha);
  assert.equal(chart.dasha.activeAtBirth.length, 5);
});

test('Vedic birth chart calculates Lahiri positions and vargas', () => {
  const chart = calculateBirthChart({ ...birth, system: 'VEDIC', ayanamsha: 'lahiri', houseSystem: 'whole_sign' });
  assert.equal(chart.system, 'VEDIC');
  assert.equal(chart.ayanamsha, 'lahiri');
  assert.ok(chart.vedic.planets.Sun.d9.sign);
  assert.ok(chart.vedic.planets.Sun.d10.sign);
  assert.ok(chart.vedic.ascendantVarga.d9.sign);
});

test('rejects missing coordinates and invalid local date', () => {
  assert.throws(() => calculateBirthChart({ ...birth, latitude: undefined, system: 'KP' }), /latitude/);
  assert.throws(() => calculateBirthChart({ ...birth, date: '1982-02-30', system: 'KP' }), /Invalid calendar/);
});

test('KP mode refuses a non-Placidus house system (explicit profile validation)', () => {
  assert.throws(() => calculateBirthChart({ ...birth, system: 'KP', houseSystem: 'whole_sign' }), /requires Placidus/);
});

test('Vedic whole-sign house mapping agrees with ascendant-to-sign sequence for every planet', () => {
  const chart = calculateBirthChart({ ...birth, system: 'VEDIC', ayanamsha: 'lahiri', houseSystem: 'whole_sign' });
  const signs = ['Aries','Taurus','Gemini','Cancer','Leo','Virgo','Libra','Scorpio','Sagittarius','Capricorn','Aquarius','Pisces'];
  const ascIndex = signs.indexOf(chart.ascendant.sign);
  assert.notEqual(ascIndex, -1);
  for (const [name, planet] of Object.entries(chart.planets)) {
    const signIndex = signs.indexOf(planet.sign);
    assert.notEqual(signIndex, -1, name + ' must have a valid zodiac sign');
    const expectedHouse = ((signIndex - ascIndex + 12) % 12) + 1;
    assert.equal(chart.planetHouse[name], expectedHouse, name + ' whole-sign house must match its sign distance from the Ascendant');
  }
  assert.equal(chart.planetHouse.Rahu, ((chart.planetHouse.Ketu + 5) % 12) + 1);
});

test('KP Placidus house assignments resolve to a valid house for every calculated planet', () => {
  const chart = calculateBirthChart({ ...birth, system: 'KP' });
  for (const name of Object.keys(chart.planets)) {
    assert.ok(Number.isInteger(chart.planetHouse[name]), name + ' must resolve to an integer Placidus house');
    assert.ok(chart.planetHouse[name] >= 1 && chart.planetHouse[name] <= 12, name + ' house must be in 1..12');
  }
  assert.equal(chart.kp.cusps[1].subLord != null, true);
  assert.equal(chart.kp.cusps[12].subLord != null, true);
});

test('Vedic whole-sign mapping wraps correctly across Pisces and Aries', () => {
  const chart = calculateBirthChart({ ...birth, system: 'VEDIC', ayanamsha: 'lahiri', houseSystem: 'whole_sign' });
  const signs = ['Aries','Taurus','Gemini','Cancer','Leo','Virgo','Libra','Scorpio','Sagittarius','Capricorn','Aquarius','Pisces'];
  for (const [name, planet] of Object.entries(chart.planets)) {
    const distance = (signs.indexOf(planet.sign) - signs.indexOf(chart.ascendant.sign) + 12) % 12;
    assert.equal(chart.planetHouse[name], distance + 1, name + ' mapping must wrap over the zodiac boundary');
  }
});

test('whole-sign mapping covers every ascendant and planet sign combination', () => {
  for (let ascSign = 0; ascSign < 12; ascSign++) {
    for (let planetSign = 0; planetSign < 12; planetSign++) {
      const ascendantLongitude = ascSign * 30 + 12.5;
      const planetLongitude = planetSign * 30 + 29.999;
      const expected = ((planetSign - ascSign + 12) % 12) + 1;
      assert.equal(wholeSignHouseNumber(planetLongitude, ascendantLongitude), expected,
        `Asc sign ${ascSign}, planet sign ${planetSign}`);
    }
  }
});

test('whole-sign mapping handles exact sign boundaries and 360-degree wrap', () => {
  assert.equal(wholeSignHouseNumber(30, 0), 2);
  assert.equal(wholeSignHouseNumber(0, 30), 12);
  assert.equal(wholeSignHouseNumber(359.999, 0), 12);
  assert.equal(wholeSignHouseNumber(0, 359.999), 2);
  assert.equal(wholeSignHouseNumber(-0.001, 359.999), 1);
  assert.throws(() => wholeSignHouseNumber(Number.NaN, 0), /finite numbers/);
  assert.throws(() => wholeSignHouseNumber(0, Number.POSITIVE_INFINITY), /finite numbers/);
});

test('calculated KP Placidus cusps are normalized and ordered around the zodiac', () => {
  const chart = calculateBirthChart({ ...birth, system: 'KP' });
  for (let house = 1; house <= 12; house++) {
    const cusp = chart.houseCusps[house];
    assert.ok(Number.isFinite(cusp) && cusp >= 0 && cusp < 360, `cusp ${house} is normalized`);
    const next = chart.houseCusps[house === 12 ? 1 : house + 1];
    const span = (next - cusp + 360) % 360;
    assert.ok(span > 0, `cusp interval ${house} is positive`);
  }
});

test('Vedic D9 chart contains a valid Navamsa sign for Ascendant and every planet', () => {
 const chart=calculateBirthChart({...birth,system:'VEDIC',ayanamsha:'lahiri',houseSystem:'whole_sign'});
 const valid=new Set(['Aries','Taurus','Gemini','Cancer','Leo','Virgo','Libra','Scorpio','Sagittarius','Capricorn','Aquarius','Pisces']);
 assert.ok(valid.has(chart.vedic.ascendantVarga.d9.sign));
 for(const [name,planet] of Object.entries(chart.vedic.planets)) {
  assert.ok(valid.has(planet.d9.sign),name+' must have a valid D9 sign');
  assert.ok(Number.isInteger(planet.d9.part)&&planet.d9.part>=1&&planet.d9.part<=9,name+' D9 segment must be 1..9');
 }
});

test('Placidus cusp intervals include their starting cusp and exclude the next cusp', () => {
 const cusps={1:350,2:20,3:50,4:80,5:110,6:140,7:170,8:200,9:230,10:260,11:290,12:320};
 assert.equal(placidusHouseNumber(350,cusps),1);
 assert.equal(placidusHouseNumber(19.999999,cusps),1);
 assert.equal(placidusHouseNumber(20,cusps),2);
 assert.equal(placidusHouseNumber(320,cusps),12);
 assert.equal(placidusHouseNumber(349.999999,cusps),12);
 assert.equal(placidusHouseNumber(0,cusps),1);
});

test('Placidus cusp mapper rejects missing, non-finite and zero-width intervals', () => {
 assert.throws(()=>placidusHouseNumber(12,{}),/cusp 1/);
 assert.throws(()=>placidusHouseNumber(Number.NaN,{1:0}),/finite/);
 const duplicate={1:0,2:0,3:60,4:90,5:120,6:150,7:180,8:210,9:240,10:270,11:300,12:330};
 assert.throws(()=>placidusHouseNumber(10,duplicate),/positive intervals/);
});

test('KP sub-lord changes at the exact Ashwini Ketu-to-Venus boundary', () => {
 const firstSubEnd=(360/27)*7/120;
 const result=deriveKP({planets:{Before:firstSubEnd-1e-8,At:firstSubEnd,After:firstSubEnd+1e-8},cusps:{1:0}});
 assert.equal(result.planets.Before.subLord,'Ketu');
 assert.equal(result.planets.At.subLord,'Venus');
 assert.equal(result.planets.After.subLord,'Venus');
});

test('D1 and D9 whole-sign house mapping stay consistent with their own Ascendants', () => {
 const chart=calculateBirthChart({...birth,system:'VEDIC',ayanamsha:'lahiri',houseSystem:'whole_sign'});
 const signs=['Aries','Taurus','Gemini','Cancer','Leo','Virgo','Libra','Scorpio','Sagittarius','Capricorn','Aquarius','Pisces'];
 const d1Asc=signs.indexOf(chart.ascendant.sign);
 const d9Asc=signs.indexOf(chart.vedic.ascendantVarga.d9.sign);
 assert.notEqual(d1Asc,-1);
 assert.notEqual(d9Asc,-1);
 for(const [name,planet] of Object.entries(chart.planets)) {
  const d1Sign=signs.indexOf(planet.sign);
  const d9Sign=signs.indexOf(chart.vedic.planets[name].d9.sign);
  assert.equal(chart.planetHouse[name],((d1Sign-d1Asc+12)%12)+1,name+' D1 sign/house mapping');
  assert.ok(d9Sign>=0,name+' D9 sign must resolve');
  const d9House=((d9Sign-d9Asc+12)%12)+1;
  assert.ok(d9House>=1&&d9House<=12,name+' D9 house must resolve from D9 Ascendant');
 }
});

test('Dashamsha exact 3-degree boundaries advance to the next part', () => {
 const step=3;
 for(let sign=0;sign<12;sign++) for(let boundary=1;boundary<10;boundary++) {
  const longitude=sign*30+boundary*step;
  const result=deriveVedic({planets:{P:longitude}}).planets.P;
  assert.equal(result.d10.part,boundary+1,`D10 boundary ${boundary} in sign ${sign}`);
 }
});

test('KP birth chart exposes basic occupancy, ownership and star-lord linkage', () => {
 const chart=calculateBirthChart({...birth,system:'KP',ayanamsha:'krishnamurti',houseSystem:'placidus'});
 for(const [name,planet] of Object.entries(chart.planets)) {
  const item=chart.kp.significators[name];
  assert.ok(item, name+' significator summary exists');
  assert.deepEqual(item.occupies,[chart.planetHouse[name]]);
  assert.ok(Array.isArray(item.owns));
  assert.equal(item.starLord,chart.kp.planets[name].starLord);
  assert.ok(Array.isArray(item.starLordOccupies));
  assert.ok(Array.isArray(item.starLordOwns));
 }
 assert.match(chart.kp.significators.Sun.method,/not the complete/i);
});


test('rejects unknown astrology system instead of silently falling back to Vedic', () => {
  assert.throws(() => calculateBirthChart({ ...birth, system: 'KPP' }), /system must be KP or VEDIC/);
  assert.throws(() => calculateBirthChart({ ...birth, system: 'western' }), /system must be KP or VEDIC/);
});

test('normalizes supported system casing while preserving explicit KP selection', () => {
  const chart = calculateBirthChart({ ...birth, system: 'kp' });
  assert.equal(chart.system, 'KP');
  assert.equal(chart.ayanamsha, 'krishnamurti');
});

test('Vedic profile rejects house systems that are not used by its whole-sign planet-house mapper', () => {
  for (const houseSystem of ['placidus', 'sripati', 'equal']) {
    assert.throws(
      () => calculateBirthChart({ ...birth, system: 'VEDIC', houseSystem }),
      /Vedic chart profile currently supports whole_sign houses only/
    );
  }
});


test('KP defaults to true node for the TARA comparison profile', () => {
  const chart = calculateBirthChart({ ...birth, system: 'KP' });
  assert.equal(chart.nodeMode, 'true');
  assert.ok(Number.isFinite(chart.planets.Rahu.longitude));
  assert.ok(Number.isFinite(chart.planets.Ketu.longitude));
  assert.ok(Math.abs((((chart.planets.Ketu.longitude - chart.planets.Rahu.longitude) % 360 + 360) % 360) - 180) < 1e-6);
});

test('KP allows explicit mean-node override and Vedic keeps mean-node default', () => {
  const kpMean = calculateBirthChart({ ...birth, system: 'KP', nodeMode: 'mean' });
  const vedic = calculateBirthChart({ ...birth, system: 'VEDIC' });
  assert.equal(kpMean.nodeMode, 'mean');
  assert.equal(vedic.nodeMode, 'mean');
});


test('KP birth chart exposes both distinct four-step significator algorithms', () => {
  const chart = calculateBirthChart({ ...birth, system: 'KP' });
  assert.equal(chart.kp.fourStepSignificators.calculationStatus, 'FOUR_STEP_DERIVED_FROM_SUPPLIED_CHART_DATA');
  assert.equal(chart.kp.publishedFourStepTheory.method, 'PUBLISHED_PLANET_CHAIN_FOUR_STEP_THEORY');
  assert.equal(chart.kp.publishedFourStepTheory.calculationStatus, 'FOUR_STEP_THEORY_DERIVED_FROM_SUPPLIED_CHART_DATA');
  assert.deepEqual(
    chart.kp.publishedFourStepTheory.houses.Sun.steps.map(step => step.role),
    ['PLANET', 'STAR_LORD', 'SUB_LORD', 'STAR_LORD_OF_SUB_LORD']
  );
});


test('KP birth chart passes explicit Four-Step node and conjunction policy selections to the engine', () => {
  const chart = calculateBirthChart({
    ...birth,
    system: 'KP',
    kpNodePolicy: 'sign_lord_agent',
    kpConjunctionPolicy: 'within_3deg20'
  });
  assert.equal(chart.kp.publishedFourStepTheory.nodePolicy, 'sign_lord_agent');
  assert.equal(chart.kp.publishedFourStepTheory.conjunctionPolicy, 'within_3deg20');
  assert.equal(chart.kp.publishedFourStepTheory.conjunctionOrbDegrees, 3 + 20 / 60);
  assert.equal(chart.kp.publishedFourStepTheory.practitionerApproval, 'PENDING');
});
