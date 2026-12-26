import test from 'node:test';
import assert from 'node:assert/strict';
import { getAgentOrganisation, validateAgentTaskRequest } from './agent-organisation.mjs';

test('organisation exposes all ten specialist departments without claiming agents are active', () => {
  const result = getAgentOrganisation();
  assert.equal(result.departments.length, 10);
  assert.equal(result.governance.owner, 'user');
  assert.equal(result.governance.coordinator.status, 'conceptual_not_connected');
  assert.ok(result.departments.every(d => d.status === 'planned' && d.agents[0].execution === 'pending'));
});

test('organisation directory discloses the transparency fields requested by owner', () => {
  const fields = getAgentOrganisation().governance.transparency;
  for (const field of ['profile','model-and-provider','tool-permissions','task-history','reports','errors-and-recovery','usage-and-cost','approval-and-audit-history']) {
    assert.ok(fields.includes(field));
  }
});

test('task request accepts only a known department and bounded non-empty text', () => {
  const valid = validateAgentTaskRequest({departmentId:'software-development',title:'Review build',description:'Inspect the current Android build and report evidence.'});
  assert.equal(valid.ok, true);
  assert.equal(valid.task.status, 'awaiting_coordinator_assignment');
  assert.equal(valid.task.execution, 'not_started');
  assert.equal(validateAgentTaskRequest({departmentId:'unknown',title:'x',description:'y'}).ok, false);
  assert.equal(validateAgentTaskRequest({departmentId:'software-development',title:' ',description:'y'}).ok, false);
  assert.equal(validateAgentTaskRequest({departmentId:'software-development',title:'x',description:' '.repeat(2)}).ok, false);
});
