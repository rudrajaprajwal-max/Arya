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
  assert.ok(chart.dasha.birthMahadasha);\n  assert.equal(chart.dasha.activeAtBirth.length, 5);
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
