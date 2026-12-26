import test from 'node:test';
import assert from 'node:assert/strict';
import { calculateBirthChart } from './birth-chart-engine.mjs';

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
  assert.equal(chart.planetHouse.Rahu, chart.planetHouse.Ketu === 1 ? 7 : ((chart.planetHouse.Ketu + 5) % 12) + 1);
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
