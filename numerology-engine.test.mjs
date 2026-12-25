import test from 'node:test';
import assert from 'node:assert/strict';
import { calculateNumerology } from './numerology-engine.mjs';

test('calculates date numbers with master-number preservation', () => {
  const result = calculateNumerology({ dateOfBirth: '1982-06-22', system: 'pythagorean' });
  assert.equal(result.lifePath, 3);
  assert.equal(result.birthday, 22);
});
test('supports selectable name mappings', () => {
  const p = calculateNumerology({ name: 'Palash Chakraborty', dateOfBirth: '1982-06-22', system: 'pythagorean' });
  const c = calculateNumerology({ name: 'Palash Chakraborty', dateOfBirth: '1982-06-22', system: 'chaldean' });
  assert.notEqual(p.expression, c.expression);
});
test('rejects invalid dates and unknown systems', () => {
  assert.throws(() => calculateNumerology({ dateOfBirth: '1982-02-30' }));
  assert.throws(() => calculateNumerology({ dateOfBirth: '1982-06-22', system: 'other' }));
});
