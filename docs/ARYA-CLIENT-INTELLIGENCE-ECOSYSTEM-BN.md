# ARYA AI Client Intelligence Ecosystem — Product & Architecture Specification (BN)

## Product intent
Build a privacy-first, multi-workspace practice-management and client-intelligence platform for Rudraja. This specification includes the requested CRM, advanced intelligence, workflow, finance, document, analytics and client-portal capabilities. It is a target architecture and phased delivery contract; a feature is not considered implemented until code, migrations, tests and UI are merged and verified.

## 1. Core product areas

### A. Client 360 / Living Client Memory
- Stable client ID; identity/contact details; communication preferences; lead source; lifecycle status.
- Unified timeline of enquiries, appointments, sessions, payments, reports, feedback, consent changes and staff actions.
- Memory facts are structured, attributed to a source record, timestamped, editable and removable. Store confidence and review status; never let AI silently turn an inference into a fact.
- Client preference and practitioner observation are separate fields.
- Birth data and other sensitive fields are optional, purpose-tagged and access-controlled.

### B. Digital Twin / Client Context Graph
- A digital twin is a derived, read-only view over source records, not a second uncontrolled copy of truth.
- Link client, family/relationship, referral, session, service, report, invoice and consent nodes.
- Show provenance and last-updated time for every derived fact.
- Corrections create version history and trigger recalculation of affected derived views. Never overwrite source records without an audit event.

### C. Lead & Relationship Intelligence
- Lead pipeline: New, Contacted, Interested, Consultation Booked, Converted, Not Converted, Archived.
- Track source/campaign/referrer and conversion outcomes.
- Family and relationship links use explicit relationship labels and client consent; each person retains an independent client ID and privacy boundary.
- Referral graph and revenue attribution are aggregate analytics, not a basis for exposing one client's private details to another.

### D. Session Intelligence Studio
- Appointment scheduling, reminders, attendance and cancellation status.
- Session record with practitioner notes, client-reported feedback, observations, action items, attachments and next-session preparation.
- AI may draft a summary from selected notes only after an explicit action. Preserve original notes and show generated content as a draft requiring review.
- Never provide medical diagnosis, guaranteed healing claims or treatment replacement advice.

### E. Finance & Revenue Intelligence
- Double-entry is not required for MVP, but immutable transaction ledger entries, payment allocations, refunds, discounts, invoices and receipts are required.
- Track income, expenses, service revenue, dues, advance payments and cash-flow summaries.
- Client Lifetime Value is a descriptive historical metric, not a prediction or credit score.
- Scenario Lab models assumptions separately from actuals and labels every forecast as an estimate.

### F. AI Intelligence Layer
- Next Best Action recommendations include reason, supporting records, confidence, expiry and dismiss/accept controls.
- Client journey analytics identify historical patterns and estimated transitions; no deterministic claims about future client behaviour.
- Intelligent Search supports natural-language filters with previewed query scope. Sensitive searches require owner/staff permission.
- Smart Recall surfaces overdue tasks and relevant history, never silently contacts clients.
- Business Command Centre answers questions using permission-filtered data and cites internal record IDs/timestamps.
- AI context is minimized; no client/financial data is transmitted to an AI provider unless the owner explicitly approves that specific workflow and applicable client consent exists.

### G. Business Simulation Lab
- Scenario inputs: enquiry volume, conversion rate, session price, repeat rate, service mix, marketing spend and capacity.
- Compare baseline, optimistic and conservative scenarios.
- Keep actuals, assumptions and projections visually distinct; include formulas and date range.
- No automatic price changes, marketing spend or client outreach.

### H. Documents & Client Portal
- Secure per-client file cabinet for reports, invoices, consent documents and practitioner-uploaded files.
- Portal access is opt-in, revocable, time-limited and scoped to selected client-owned records.
- Client can view only explicitly shared appointments, invoices, reports and profile fields.
- No public links by default; downloads and shares are audited.

### I. Trust, Security & Governance
- Workspace isolation; owner/staff roles and least-privilege permissions.
- Android Keystore-backed encryption for local secrets; encrypted database/files and encrypted backups before real sensitive data is used.
- Server authentication, TLS, token rotation, rate limits, audit trail and backup restore tests before cloud sync.
- Consent register by purpose: data storage, AI processing, report generation/sharing, marketing, portal and cloud sync. Consent can be withdrawn.
- Data export, correction, retention and deletion workflows; legal retention exceptions must be explicit.
- No real client data in test fixtures, logs, analytics or Git.
- AI suggestions and generated documents require human approval before consequential actions.
- No silent self-update, deployment, permission changes or external messages.

## 2. Workspace and navigation
1. Command Centre
2. Clients (360 profile, timeline, memory, graph)
3. Leads & Referrals
4. Appointments
5. Session Studio
6. Finance, invoices and receipts
7. Documents
8. Intelligence (Next Best Action, Smart Recall, Search)
9. Business Analytics & Simulation Lab
10. Client Portal administration
11. Workflow Composer
12. Trust & Security Centre

## 3. Workflow Composer
- User-defined trigger, condition, proposed action, approval mode and audit outcome.
- Example: session completed -> draft follow-up reminder -> owner approves -> reminder is scheduled.
- Example: payment due date passed -> add task to follow-up queue; never message automatically unless separately enabled and approved.
- Version workflows; dry-run against sample data; disable/rollback; prevent loops and duplicate actions.

## 4. Data architecture principles
- Relational source of truth with stable IDs and workspace_id on every tenant-owned record.
- Event/timeline table for chronological activity; domain tables remain authoritative.
- Relationship graph is derived from explicit relational edges.
- Memory and AI recommendations are derived, attributable and disposable.
- Attachments store metadata and encrypted object references, not public URLs.
- Use UTC timestamps plus explicit timezone identifier for scheduling.
- Monetary values use integer minor units and ISO currency code.
- Soft-delete where recovery/retention requires it; cryptographic erasure for eligible sensitive data when feasible.

## 5. Delivery phases and acceptance gates

### Phase 0 — Foundation
- Workspace, role/permission model, local encrypted storage plan, schema migrations, audit and consent model.
- Acceptance: migration tests, workspace-isolation tests, access-control tests, backup/restore test plan.

### Phase 1 — CRM Core
- Client 360, leads, relationships, appointments, session records, files metadata and timeline.
- Acceptance: CRUD, duplicate detection, search, timeline consistency, offline behaviour and data export tests.

### Phase 2 — Finance
- Ledger, payment allocation, invoice/receipt, dues and reporting.
- Acceptance: reconciliation tests, refund/partial-payment tests, no floating-point currency arithmetic.

### Phase 3 — Intelligence
- Living Memory, Digital Twin view, Next Best Action, Smart Recall, Intelligent Search and Command Centre.
- Acceptance: provenance, consent gating, permission filtering, hallucination-safe empty states, human approval.

### Phase 4 — Business Intelligence
- Client journey, referral/revenue graph, lifetime value and Simulation Lab.
- Acceptance: reproducible formulas, labelled assumptions, no leakage of client-level information in aggregate views.

### Phase 5 — Automation & Portal
- Workflow Composer, reminders, client portal and scoped sharing.
- Acceptance: dry-run, approval gates, revoke access, audit and abuse tests.

### Phase 6 — Production hardening
- Web dashboard, secure sync, multilingual UI/PDF, encryption, release signing, monitoring and restore drills.
- Acceptance: independent security review, device QA, accessibility, performance and recovery tests.

## 6. Non-goals and explicit boundaries
- No automated astrology/health diagnosis or guaranteed outcome.
- No AI-driven client scoring that discriminates or makes eligibility decisions.
- No automatic outbound communication, payment mutation, report sharing or data deletion without approval.
- No production deployment or activation of optional modules as a side effect of merging code.

## 7. Definition of Done
A capability is "implemented" only when its UI, persistence, authorization, validation, tests, migration, documentation and failure states exist. A spec, mockup or API stub alone is not implementation. Production-ready additionally requires device QA, encryption, backup/restore, independent security review and consent verification.
