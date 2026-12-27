import { createServer } from 'node:http';
import { timingSafeEqual } from 'node:crypto';
import { createStore } from './store.mjs';
import { getAgentOrganisation, validateAgentTaskRequest } from './agent-organisation.mjs';

const sensitive = new Set(['destructive_data_change','permission_escalation','external_publication','paid_service','sensitive_data_access','production_deployment']);
const allowed = new Set(['routine', ...sensitive]);
function send(res, status, value) {
  res.writeHead(status, { 'content-type':'application/json; charset=utf-8', 'cache-control':'no-store', 'x-content-type-options':'nosniff' });
  res.end(JSON.stringify(value));
}
function authorized(req, token) {
  const raw = req.headers.authorization?.startsWith('Bearer ') ? req.headers.authorization.slice(7) : '';
  const a = Buffer.from(raw), b = Buffer.from(token);
  return a.length === b.length && timingSafeEqual(a, b);
}
async function body(req) {
  let raw = '';
  for await (const part of req) {
    raw += part;
    if (Buffer.byteLength(raw) > 16384) throw Object.assign(new Error('Request body too large.'), { status:413 });
  }
  try { return JSON.parse(raw || '{}'); }
  catch { throw Object.assign(new Error('Request body must be valid JSON.'), { status:400 }); }
}
export function createAdoServer({ ownerToken, storePath = './data/ado-store.json' } = {}) {
  if (typeof ownerToken !== 'string' || ownerToken.length < 32) throw new Error('ADO_OWNER_TOKEN must be at least 32 characters.');
  const store = createStore(storePath);
  const server = createServer(async (req, res) => {
    try {
      const url = new URL(req.url, 'http://127.0.0.1');
      if (req.method === 'GET' && url.pathname === '/health') return send(res,200,{status:'ok',service:'arya-development-organization',runtime:'local',provider:'not_connected',agentExecution:'pending'});
      if (req.method === 'GET' && url.pathname === '/organisation') return send(res,200,getAgentOrganisation());
      if (req.method === 'GET' && url.pathname === '/tasks') return send(res,200,{tasks:await store.listTasks()});
      if (req.method === 'GET' && url.pathname === '/audit') return send(res,200,{events:await store.getAudit()});
      if (req.method === 'POST' && url.pathname === '/tasks') {
        if (!authorized(req,ownerToken)) return send(res,401,{error:'Owner authorization required.'});
        const data = await body(req), valid = validateAgentTaskRequest(data);
        if (!valid.ok) return send(res,400,{error:valid.error});
        const risk = data.risk ?? 'routine';
        if (!allowed.has(risk)) return send(res,400,{error:'Unknown risk classification.'});
        const task = await store.createTask({...valid.task,risk,requiresApproval:sensitive.has(risk)});
        return send(res,201,{task});
      }
      const match = url.pathname.match(/^\/tasks\/([0-9a-f-]{36})\/approve$/i);
      if (req.method === 'POST' && match) {
        if (!authorized(req,ownerToken)) return send(res,401,{error:'Owner authorization required.'});
        const task = await store.approveTask(match[1]);
        if (!task) return send(res,404,{error:'Task not found.'});
        if (task.conflict) return send(res,409,{error:'Task is not awaiting approval.',task:task.task});
        return send(res,200,{task});
      }
      return send(res,404,{error:'Route not found.'});
    } catch (error) { return send(res,error.status || 500,{error:error.status ? error.message : 'Internal server error.'}); }
  });
  server.store = store;
  return server;
}
if (process.argv[1] && import.meta.url === new URL(process.argv[1], 'file:').href) {
  const host = process.env.ADO_HOST || '127.0.0.1';
  if (!['127.0.0.1','::1','localhost'].includes(host)) throw new Error('ADO local runtime may bind only to loopback.');
  const server = createAdoServer({ownerToken:process.env.ADO_OWNER_TOKEN,storePath:process.env.ADO_STORE_PATH || './data/ado-store.json'});
  const port = Number(process.env.ADO_PORT || 4317);
  server.listen(port,host,() => process.stdout.write('ADO local runtime listening on ' + host + ':' + port + '\n'));
}
