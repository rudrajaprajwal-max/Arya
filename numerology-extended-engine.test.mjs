import test from 'node:test';
import assert from 'node:assert/strict';
import { calculateIndianAnkJyotish, calculateLoShu, calculateHebrewGematria } from './numerology-extended-engine.mjs';

test('Indian Ank Jyotish profile declares Mulank, Bhagyank and chosen name mapping', () => {
  const result = calculateIndianAnkJyotish({name:'Palash',dateOfBirth:'1982-06-22',nameMapping:'chaldean'});
  assert.equal(result.mulank,4);
  assert.equal(result.bhagyank,3);
  assert.equal(result.nameMapping,'chaldean');
  assert.equal(result.verificationStatus,'provisional-practitioner-review-required');
});
test('Lo Shu grid uses the traditional arrangement and counts date digits', () => {
  const result = calculateLoShu({dateOfBirth:'1982-06-22'});
  assert.deepEqual(result.grid.map(row=>row.map(cell=>cell.number)),[[4,9,2],[3,5,7],[8,1,6]]);
  assert.equal(result.counts['2'],2);
  assert.equal(result.counts['0'],undefined);
});
test('Hebrew standard gematria sums Hebrew letter values', () => {
  const result = calculateHebrewGematria({text:'אב'});
  assert.equal(result.total,3);
});
test('Gematria rejects transliteration and unimplemented variants', () => {
  assert.throws(()=>calculateHebrewGematria({text:'AB'}));
  assert.throws(()=>calculateHebrewGematria({text:'אב',method:'atbash'}));
});
