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
