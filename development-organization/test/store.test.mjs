import test from 'node:test';
import assert from 'node:assert/strict';
import { mkdtemp, readFile, rm, writeFile } from 'node:fs/promises';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import { createStore } from '../src/store.mjs';

test('tasks and audit events persist across store restarts', async t => {
  const dir = await mkdtemp(join(tmpdir(),'ado-store-'));
  t.after(() => rm(dir,{recursive:true,force:true}));
  const path = join(dir,'store.json');
  const first = createStore(path);
  const task = await first.createTask({departmentId:'software-development',title:'Review architecture',description:'Check service boundary.',risk:'routine',requiresApproval:false});
  assert.equal(task.status,'queued');
  const second = createStore(path);
  assert.equal((await second.getTask(task.id)).title,'Review architecture');
  assert.equal((await second.getAudit()).length,1);
  assert.equal(JSON.parse(await readFile(path,'utf8')).version,1);
});

test('sensitive tasks require owner approval before entering queue', async t => {
  const dir = await mkdtemp(join(tmpdir(),'ado-approval-'));
  t.after(() => rm(dir,{recursive:true,force:true}));
  const store = createStore(join(dir,'store.json'));
  const task = await store.createTask({departmentId:'security-privacy',title:'Change permissions',description:'Review access scope.',risk:'permission_escalation',requiresApproval:true});
  assert.equal(task.status,'awaiting_approval');
  const approved = await store.approveTask(task.id);
  assert.equal(approved.status,'queued');
  assert.equal(approved.approval,'approved');
  assert.equal((await store.getAudit()).at(-1).event,'owner_approved_task');
});

test('corrupt store fails closed without overwriting data', async t => {
  const dir = await mkdtemp(join(tmpdir(),'ado-corrupt-'));
  t.after(() => rm(dir,{recursive:true,force:true}));
  const path = join(dir,'store.json');
  await writeFile(path,'{broken');
  await assert.rejects(createStore(path).initialize(),/cannot be read safely/);
  assert.equal(await readFile(path,'utf8'),'{broken');
});
