import test from 'node:test';
import assert from 'node:assert/strict';
import {NUMEROLOGY_PROFILES,getNumerologyProfiles} from './numerology-profiles.mjs';

test('all requested numerology systems have independent profile IDs',()=>{
 const ids=getNumerologyProfiles().map(x=>x.id);
 for(const id of ['pythagorean','chaldean','indian_vedic','lo_shu','kabbalah','other_traditional']) assert.ok(ids.includes(id));
 assert.equal(new Set(ids).size,ids.length);
});
test('unimplemented traditions are explicitly not represented as verified',()=>{
 for(const id of ['indian_vedic','lo_shu','kabbalah','other_traditional']) {
  const profile=NUMEROLOGY_PROFILES[id];
  assert.notEqual(profile.verificationStatus,'VERIFIED');
 }
});
test('Kabbalah profile distinguishes separate gematria methods',()=>{
 const p=NUMEROLOGY_PROFILES.kabbalah;
 assert.ok(p.conventions.some(x=>x.includes('separate selectable method')));
});

test('partially implemented profiles expose exact scope and pending interpretation',()=>{
 const ank=NUMEROLOGY_PROFILES.indian_vedic;
 assert.equal(ank.status,'partially-implemented');
 assert.ok(ank.calculation.includes('Mulank from birth day'));
 assert.ok(ank.pending.includes('lineage-specific planetary associations'));
 const lo=NUMEROLOGY_PROFILES.lo_shu;
 assert.equal(lo.status,'partially-implemented');
 assert.ok(lo.pending.includes('lineage-specific pattern interpretation'));
 const gem=NUMEROLOGY_PROFILES.kabbalah;
 assert.equal(gem.status,'partially-implemented');
 assert.ok(gem.calculation.includes('standard Hebrew letter-value sum'));
 assert.ok(gem.pending.includes('atbash'));
});
