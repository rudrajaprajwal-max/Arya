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
  assert.equal(result.counts['2'],3);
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

test('Lo Shu excludes zero and validates leap-day calendar input', () => {
  const result = calculateLoShu({dateOfBirth:'2000-02-29'});
  assert.equal(result.counts['2'],3);
  assert.equal(result.counts['9'],1);
  assert.equal(result.missingNumbers.includes(2),false);
  assert.throws(()=>calculateLoShu({dateOfBirth:'1900-02-29'}),/valid calendar date/);
});

test('Indian Ank Jyotish rejects invalid dates and unknown name mappings', () => {
  assert.throws(()=>calculateIndianAnkJyotish({dateOfBirth:'2025-02-29'}),/valid calendar date/);
  assert.throws(()=>calculateIndianAnkJyotish({dateOfBirth:'2024-02-29',name:'A',nameMapping:'unknown'}),/nameMapping/);
});

test('Hebrew final-letter forms use their standard values and reject non-Hebrew symbols', () => {
  const result = calculateHebrewGematria({text:'אבךםןףץ'});
  assert.equal(result.total,283);
  assert.deepEqual(result.breakdown.map(x=>x.value),[1,2,20,40,50,80,90]);
  assert.throws(()=>calculateHebrewGematria({text:'אב🙂'}),/Hebrew letters only/);
});

test('Hebrew standard gematria ignores vowel and cantillation combining marks', () => {
  const pointed = calculateHebrewGematria({text:'אָב'});
  assert.equal(pointed.total,3);
  assert.deepEqual(pointed.breakdown.map(item=>item.letter),['א','ב']);
  assert.equal(pointed.originalText,'אָב');
});
