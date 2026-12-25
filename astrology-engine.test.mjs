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
