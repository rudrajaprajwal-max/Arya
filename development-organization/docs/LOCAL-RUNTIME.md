# ADO local runtime v0.2

## Scope
A loopback-only task-control API with durable JSON storage, audit events and owner-token authorization. This is a functional local control plane, not a live multi-agent execution runtime.

## Start
Requires Node.js 20+.

    export ADO_OWNER_TOKEN="replace-with-a-random-secret-of-at-least-32-characters"
    export ADO_STORE_PATH="./data/ado-store.json"
    npm start

The service binds only to 127.0.0.1 by default on port 4317 and refuses non-loopback bind addresses. Keep the owner token private; never commit it. The store uses restrictive file permissions and atomic replacement. Back up the store before manual edits.

## API
- GET /health — runtime status; provider and agent execution remain explicitly pending.
- GET /organisation — department and role profiles.
- GET /tasks — task queue.
- GET /audit — audit history.
- POST /tasks — create a task; requires Authorization: Bearer ADO_OWNER_TOKEN.
- POST /tasks/:id/approve — approve a gated task; requires owner authorization.

Task JSON fields: departmentId, title, description, optional risk. Sensitive risks (production_deployment, destructive_data_change, permission_escalation, external_publication, paid_service, sensitive_data_access) enter awaiting_approval. Explicit owner approval moves them to queued. Nothing is automatically executed; execution remains not_started until a real provider-backed worker exists and passes tests.

## Remaining production work
- Live provider adapters and secure secret injection.
- Worker lifecycle, leases, retries, cancellation and concurrency limits.
- SQLite/PostgreSQL transactions and multi-process backup/restore validation.
- User identity and role management beyond the local owner token.
- Live GitHub integration, monitoring, deployment and independent security review.
