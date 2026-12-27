import { mkdir, readFile, rename, writeFile } from 'node:fs/promises';
import { dirname } from 'node:path';
import { randomUUID } from 'node:crypto';

export function createStore(filePath) {
  let state = { version: 1, tasks: [], audit: [] };
  let ready = false;
  let writes = Promise.resolve();
  async function persist() {
    await mkdir(dirname(filePath), { recursive: true });
    const temp = filePath + '.' + randomUUID() + '.tmp';
    await writeFile(temp, JSON.stringify(state, null, 2), { mode: 0o600 });
    await rename(temp, filePath);
  }
  async function initialize() {
    if (ready) return;
    await mkdir(dirname(filePath), { recursive: true });
    try {
      const parsed = JSON.parse(await readFile(filePath, 'utf8'));
      if (parsed?.version !== 1 || !Array.isArray(parsed.tasks) || !Array.isArray(parsed.audit)) throw new Error('Invalid ADO store format.');
      state = parsed;
    } catch (error) {
      if (error.code !== 'ENOENT') throw new Error('ADO store cannot be read safely; refusing to overwrite it.', { cause: error });
      await persist();
    }
    ready = true;
  }
  function serialize(fn) {
    const next = writes.then(fn);
    writes = next.catch(() => {});
    return next;
  }
  async function listTasks() { await initialize(); return structuredClone(state.tasks); }
  async function getTask(id) { await initialize(); const item = state.tasks.find(x => x.id === id); return item ? structuredClone(item) : null; }
  async function createTask(input) {
    await initialize();
    return serialize(async () => {
      const now = new Date().toISOString();
      const task = { id: randomUUID(), departmentId: input.departmentId, title: input.title, description: input.description, risk: input.risk, status: input.requiresApproval ? 'awaiting_approval' : 'queued', execution: 'not_started', approval: input.requiresApproval ? 'required' : 'not_required', createdAt: now, updatedAt: now };
      state.tasks.push(task);
      state.audit.push({ id: randomUUID(), taskId: task.id, event: 'task_created', actor: 'owner_api', at: now, details: { status: task.status, risk: task.risk } });
      await persist();
      return structuredClone(task);
    });
  }
  async function approveTask(id) {
    await initialize();
    return serialize(async () => {
      const task = state.tasks.find(x => x.id === id);
      if (!task) return null;
      if (task.status !== 'awaiting_approval') return { conflict: true, task: structuredClone(task) };
      const now = new Date().toISOString();
      task.status = 'queued'; task.approval = 'approved'; task.updatedAt = now;
      state.audit.push({ id: randomUUID(), taskId: task.id, event: 'owner_approved_task', actor: 'owner_api', at: now, details: { status: task.status } });
      await persist();
      return structuredClone(task);
    });
  }
  async function getAudit() { await initialize(); return structuredClone(state.audit); }
  return { initialize, listTasks, getTask, createTask, approveTask, getAudit };
}
