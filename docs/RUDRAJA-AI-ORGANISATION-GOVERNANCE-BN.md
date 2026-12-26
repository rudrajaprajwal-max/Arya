# RUDRAJA AI Organisation — Governance and implementation status

## Owner and coordination model

- The user is the owner and final authority.
- Arya is the intended Chief AI Coordinator. The current app does not yet connect this ChatGPT coordinator to an in-app orchestration runtime; the registry therefore labels it `conceptual_not_connected`.
- Specialist departments are declared in the registry, but are `planned`, not recruited/running AI processes.

## Department registry

The first registry defines Software Development, Astrology Research, Numerology Research, UI/UX, Quality Assurance, Security & Privacy, Database & Data, Build & DevOps, Research & Validation, and Documentation.

Each planned specialist profile exposes the fields that the future owner dashboard must show: identity/designation, department, capability scope, provider/model, tools, permissions, execution status, task history, reports, errors/recovery, usage/cost, and approval/audit history. Fields unavailable before a real agent runtime is connected are explicitly null or `not_available`.

## API

- `GET /v1/agents/organisation`: returns the versioned organisation definition and truthful connection status.
- `POST /v1/agents/tasks/validate`: validates a bounded task request for a known department. It returns `202` with `execution: not_started`; it does **not** persist, assign, delegate, or execute a task.

## Approval boundaries

The app must require owner approval before production deployment, destructive data changes, permission escalation, external publication, paid services, or sensitive-data access. Every future task runner must persist task assignment, status transitions, agent outputs, error/recovery events, resource usage, and approval/audit records. No specialist may conceal those records from the owner.

## Not implemented yet

- Durable task queue and assignment workflow.
- Real model/provider connections per specialist.
- Tool adapters and scoped credentials.
- Arya-to-agent orchestration and agent-to-agent delegation.
- Persistent task/report/error/cost/audit history.
- Owner-facing full agent directory and detail screens.

Do not present a planned profile as a running agent. Do not report work as completed without execution evidence.
