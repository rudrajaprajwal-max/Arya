# RUDRAJA AI Organisation — Governance and implementation status

## Owner and command structure

- Owner: the user; final authority for priorities, sensitive-data access, paid services, permission escalation, destructive changes and production release.
- Chief AI Coordinator: Arya (intended role). The ChatGPT coordinator is not currently connected to an in-app autonomous orchestration runtime.
- Hierarchy: 5 Executive Manager roles → 20 Department Head roles → 75 Team Lead roles → 400 Specialist roles.
- Total registered role profiles: 500. These are role definitions, not 500 provisioned AI model instances or independent running agents.

## Department allocation

| Department | Department Head | Specialist role allocation | Initial responsibility |
|---|---|---:|---|
| Software Architecture | HOD-01 | 20 | System boundaries, module contracts, architecture decisions |
| Android Development | HOD-02 | 20 | Kotlin, Compose, Android features and compatibility |
| Backend Development | HOD-03 | 20 | API, service contracts and backend reliability |
| Frontend Development | HOD-04 | 20 | App presentation and client-side integration |
| UI/UX Design | HOD-05 | 20 | Distinct page design, accessibility and navigation |
| Database Engineering | HOD-06 | 20 | Schema, migrations, integrity and data linking |
| AI & ML Research | HOD-07 | 20 | Model integration, agent runtime and evaluation |
| KP Astrology | HOD-08 | 20 | KP rules, significators, sub-lords and verification |
| Vedic Astrology | HOD-09 | 20 | Parashari, Jaimini, D1/D9/D10 and dasha validation |
| Numerology | HOD-10 | 20 | Pythagorean, Chaldean and other specified systems |
| Calculation Research | HOD-11 | 20 | Ephemeris, precision, reproducibility and golden cases |
| QA Automation | HOD-12 | 20 | Unit, integration and regression tests |
| Emulator Testing | HOD-13 | 20 | Android launch, navigation and visual smoke tests |
| Bug Investigation | HOD-14 | 20 | Failure triage, root cause and verified fixes |
| Cybersecurity | HOD-15 | 20 | Threat modelling, permissions, privacy and security review |
| DevOps & CI/CD | HOD-16 | 20 | Build pipelines, artifacts and release automation |
| GitHub Management | HOD-17 | 20 | Branches, commits, pull requests and traceability |
| Documentation | HOD-18 | 20 | Technical specifications, user guides and change logs |
| Performance Engineering | HOD-19 | 20 | Startup, memory, responsiveness and profiling |
| Product Management | HOD-20 | 20 | Backlog, priorities, acceptance criteria and dependencies |

The 5 Manager roles each supervise four Department Heads. Team Leads and Specialist profiles are distributed across the 20 departments. The registry currently generates deterministic profile IDs; this is an initial staffing blueprint, not evidence of real agent recruitment or execution.

## Owner-facing app implementation

- The AI Workforce page is linked in app navigation.
- It displays the hierarchy totals, searchable/filterable role directory, department, designation, responsibility, capabilities and reporting line.
- A local SQLite workforce store persists task records and manually entered report records.
- The task board supports task creation, role assignment, status changes (Queued, In Progress, Awaiting Review, Blocked, Completed), and report/evidence entry. A model response is held at `Awaiting Review`; it is not treated as verified completion until the Owner accepts it.
- Task creation is now connected to an Android WorkManager one-time worker. The worker reads the durable SQLite task and calls a configured real OpenAI-compatible chat-completions endpoint; success/failure is written back to task status and report records. A `task_events` table records queue, start, blocked, awaiting-review and Owner status-change events with timestamps.
- Provider settings are stored locally using Android Keystore AES-GCM. A provider connection test is available in the app. Credentials are not stored in source control. Provider-reported prompt/completion token counts are stored in a local `model_usage` table when the provider returns usage metadata; monetary cost is not calculated because pricing varies by model/provider and is not configured.
- The task worker now supports hierarchy-constrained model delegation: Manager → immediate Department Heads → their Team Leads → each Team Lead's registered Specialists. Model-proposed child assignments are validated against the existing reporting-line IDs before child tasks are persisted and queued. Parent tasks collect child outputs and return to `Awaiting Review`; they are not auto-marked verified. A public, read-only GitHub Actions status adapter can inspect recent workflow runs from the app. An encrypted, Owner-configured fine-grained GitHub token enables explicit button-approved dispatch of the allowlisted Build APK and Emulator Visual Smoke workflows on the development branch. It does not enable repository commits, private log/artifact downloads or arbitrary workflow dispatch. Those require separate narrowly scoped adapters and approvals.
- A task record is not an executed AI task until the worker runs successfully and a provider response is stored as evidence. Manually entered status/report records remain distinguishable from worker results.
- Current runtime state for all 500 roles: `not_provisioned`.

## Initial RUDRAJA delivery work allocation (planned backlog)

| Workstream | Responsible role | Initial work package | Acceptance evidence |
|---|---|---|---|
| Workflow reliability | HOD-13 / HOD-14 | Diagnose any stalled emulator workflow, inspect job state/logs and distinguish queue delay from test failure | Completed workflow with logs and captured emulator result |
| Android build | HOD-02 / HOD-16 | Build current branch and diagnose compile/build failures | Successful build run and APK artifact |
| Workforce foundation | HOD-01 / HOD-06 / HOD-07 | Define durable task schema, runtime boundary, task lifecycle and agent registry contract | Migration tests, API contract and architecture review |
| Owner transparency | HOD-18 / HOD-20 | Keep role, task, report, evidence and pending-runtime states clear | Documentation and UI acceptance review |
| Astrology verification | HOD-08 / HOD-09 / HOD-11 | Continue rule-based calculation verification only after build gate and workforce foundation | Golden chart cases, source/rule traceability and practitioner review |
| Client data integrity | HOD-06 / HOD-14 | Plan stable client-ID linkage across sessions, appointments and reports | Migration and referential-integrity tests |
| Security | HOD-15 | Review local database, task/report access, backup and approval boundaries | Security findings and tests; no unsupported encryption claims |

These are planned assignments in the governance backlog. They do not imply that a live AI worker has accepted or completed them.

## Current task/report capabilities and runtime gap

Implemented locally in the app:
- Agent role directory and profile view.
- Persistent task creation and role-ID assignment.
- Manual task status updates.
- Manual report/evidence entry.

Not implemented yet:
- Autonomous model/provider instances for specialist roles.
- Arya-to-agent orchestration and agent-to-agent delegation.
- Background workers that execute code, inspect CI and return reports independently.
- GitHub commit/write adapters, private log/artifact retrieval, interactive emulator control and broader workflow dispatch. Build and emulator workflow dispatch is available only through the allowlisted Owner-approved controls.
- Parent/child task lifecycle and bounded delegation are implemented for model-generated hierarchy plans; cross-task dependency graph scheduling beyond the parent-child relationship remains pending.
- Monetary cost accounting and immutable/tamper-evident audit history. Current task events and provider token counts are persisted locally but are not cryptographically immutable.
- Automated Android unit tests for bounded orchestration: profile lookup, tool permission denial, dependency gating and concurrency limit.
- Cross-project runtime and project-level permission isolation.

## Future orchestration contract

Before a role is presented as a running AI agent, it must have a real model/provider connection, scoped tools and permissions, a task execution adapter, durable status transitions, verifiable output/evidence, failure handling and audit events. Current Android WorkManager execution is a first text-only vertical slice; it does not yet satisfy the full organisation acceptance criteria. The bounded orchestrator contract now has JUnit tests for profile lookup, denied tool requests, dependency gating and a maximum parallel execution limit. The tests are wired into the Android CI job; passing results must be confirmed from the latest workflow run. Parallel code-editing still requires branch/worktree isolation and scoped tool adapters.

## Approval boundaries

Owner approval is required before production deployment, destructive data changes, permission escalation, external publication, paid services, or sensitive-data access. Every future task runner must persist task assignment, status transitions, agent outputs, error/recovery events, resource usage and approval/audit records. No specialist may conceal those records from the owner.

Never describe a planned profile as a running agent. Never report a task as completed without execution evidence.
