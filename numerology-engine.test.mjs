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

test('rejects unsupported scripts instead of silently returning a zero name number', () => {
  assert.throws(() => calculateNumerology({ name: 'পলাশ', dateOfBirth: '1982-06-22' }), /unsupported letters/);
  assert.throws(() => calculateNumerology({ name: '123 !!!', dateOfBirth: '1982-06-22' }), /at least one supported Latin letter/);
});
test('accepts Latin diacritics through canonical normalization', () => {
  const plain = calculateNumerology({ name: 'Jose', dateOfBirth: '1982-06-22' });
  const accented = calculateNumerology({ name: 'José', dateOfBirth: '1982-06-22' });
  assert.equal(accented.rawNameTotal, plain.rawNameTotal);
  assert.equal(accented.expression, plain.expression);
});
