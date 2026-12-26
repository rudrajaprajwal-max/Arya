import test from 'node:test';
import assert from 'node:assert/strict';
import { calculateBirthChart, wholeSignHouseNumber } from './birth-chart-engine.mjs';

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
