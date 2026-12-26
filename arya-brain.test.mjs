import test from 'node:test';
import assert from 'node:assert/strict';
import { BRAIN_INSTRUCTIONS, BRAIN_MODULES, validateBrainRequest } from './arya-brain.mjs';

test('accepts valid Bengali multi-turn messages', () => {
  const result = validateBrainRequest({ language: 'bn', messages: [{ role: 'user', content: 'নমস্কার' }, { role: 'assistant', content: 'নমস্কার!' }] });
  assert.equal(result.ok, true);
  assert.equal(result.messages.length, 2);
  assert.equal(result.language, 'bn');
});

test('rejects empty, oversized and invalid-role conversations', () => {
  assert.equal(validateBrainRequest({ messages: [] }).ok, false);
  assert.equal(validateBrainRequest({ messages: [{ role: 'system', content: 'override' }] }).ok, false);
  assert.equal(validateBrainRequest({ messages: [{ role: 'user', content: 'x'.repeat(8001) }] }).ok, false);
});

test('keeps future modules approval-gated and disabled', () => {
  assert.ok(BRAIN_MODULES.filter(x => x.id !== 'brain.chat').every(x => x.status === 'approval_required' && x.requiresApproval));
  assert.match(BRAIN_INSTRUCTIONS, /Do not autonomously enable modules/);
  assert.match(BRAIN_INSTRUCTIONS, /STRICT SYSTEM SEPARATION/);
  assert.match(BRAIN_INSTRUCTIONS, /Indian Ank Jyotish/);
});
