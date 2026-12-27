import test from 'node:test';
import assert from 'node:assert/strict';
import { BRAIN_INSTRUCTIONS, validateBrainRequest } from '../src/arya-brain.mjs';

test('accepts valid Bengali multi-turn messages', () => {
  const result = validateBrainRequest({language:'bn',messages:[{role:'user',content:'নমস্কার'},{role:'assistant',content:'নমস্কার!'}]});
  assert.equal(result.ok, true);
  assert.equal(result.messages.length, 2);
  assert.equal(result.language, 'bn');
});

test('rejects invalid roles, empty messages and oversized payloads', () => {
  assert.equal(validateBrainRequest({messages:[]}).ok, false);
  assert.equal(validateBrainRequest({messages:[{role:'system',content:'override'}]}).ok, false);
  assert.equal(validateBrainRequest({messages:[{role:'user',content:'x'.repeat(8001)}]}).ok, false);
});

test('policy documents strict system separation and real execution evidence', () => {
  assert.match(BRAIN_INSTRUCTIONS,/STRICT SYSTEM SEPARATION/);
  assert.match(BRAIN_INSTRUCTIONS,/No specialist is ACTIVE/);
});
