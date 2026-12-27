import test from 'node:test';
import assert from 'node:assert/strict';
import { mkdtemp, rm } from 'node:fs/promises';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import { createAdoServer } from '../src/server.mjs';

const token = 'local-owner-test-token-that-is-longer-than-32-chars';

test('local API requires owner authorization and enforces approval gates', async t => {
  const dir = await mkdtemp(join(tmpdir(),'ado-api-'));
  const server = createAdoServer({ownerToken:token,storePath:join(dir,'db.json')});
  await new Promise(resolve => server.listen(0,'127.0.0.1',resolve));
  t.after(async () => { await new Promise(resolve => server.close(resolve)); await rm(dir,{recursive:true,force:true}); });
  const base = 'http://127.0.0.1:' + server.address().port;
  const health = await fetch(base + '/health');
  assert.equal(health.status,200);
  assert.equal((await health.json()).provider,'not_connected');
  const denied = await fetch(base + '/tasks',{method:'POST',headers:{'content-type':'application/json'},body:JSON.stringify({departmentId:'software-development',title:'Build',description:'Run tests'})});
  assert.equal(denied.status,401);
  const created = await fetch(base + '/tasks',{method:'POST',headers:{'content-type':'application/json',authorization:'Bearer '+token},body:JSON.stringify({departmentId:'security-privacy',title:'Escalate permissions',description:'Review access change.',risk:'permission_escalation'})});
  assert.equal(created.status,201);
  const task = (await created.json()).task;
  assert.equal(task.status,'awaiting_approval');
  const approved = await fetch(base + '/tasks/' + task.id + '/approve',{method:'POST',headers:{authorization:'Bearer '+token}});
  assert.equal(approved.status,200);
  assert.equal((await approved.json()).task.status,'queued');
  assert.equal((await (await fetch(base + '/tasks')).json()).tasks.length,1);
});

test('server rejects weak owner tokens', () => {
  assert.throws(() => createAdoServer({ownerToken:'weak'}),/at least 32 characters/);
});
