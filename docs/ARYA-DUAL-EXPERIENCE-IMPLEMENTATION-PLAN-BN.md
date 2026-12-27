# ARYA Dual Experience — Screen-by-Screen Android & Web Implementation Plan

**Brand:** ARYA  
**Experiences:** ARYA Operator + ARYA Client Space  
**Access target:** Android and Web for both experiences  
**Branching:** This plan is delivered on a feature branch stacked on the open Client Intelligence architecture PR. No merge or deployment is implied.

## Phase 0 — Repository and contract audit

- Inspect existing Android Gradle configuration, package structure, MainActivity, navigation, persistence, API server and tests.
- Map existing code to proposed feature modules; do not replace working functionality blindly.
- Confirm build commands and CI status.
- Review PR #5 schema as a design draft; reconcile it with existing Room/SQLite models before migration.
- Produce route map, DTO matrix, role/permission matrix and migration plan.
- Exit: baseline build and tests reproducible; known gaps documented.

## Phase 1 — Cosmic design foundation

**Android**
- Create design tokens: colour, typography, spacing, shape, elevation, motion.
- Build reusable CosmicScaffold, OperatorSidebar, ClientNavigation, TopBar, AICommandBar, KPI card, insight card, status chip, form field, confirmation dialog and skeleton/empty/error states.
- Add Bengali/English resource strategy and font support.
- Add adaptive layout breakpoints: expanded tablet, medium portrait, compact phone.
- Add accessibility semantics, font scaling and reduced-motion support.

**Web**
- Implement matching tokens and reusable components from the same design specification.
- Build responsive shells and keyboard-accessible navigation.
- Ensure charts/graph views have tabular alternatives.

**Acceptance**
- Visual tokens consistent across Android and Web.
- Navigation works with keyboard, touch and screen reader.
- Both languages render without clipping.
- No real business/client data in design previews.

## Phase 2 — Authentication and experience routing

- Implement sign-in, sign-out, session expiry, recovery and role-aware route guards.
- Route authenticated owner/staff to Operator; route client identities to Client Space.
- Support invitation acceptance for client accounts.
- Never rely on client-side route hiding as security.
- Add tests proving client users cannot open Operator routes or call Operator APIs.

## Phase 3 — Operator shell and Command Centre

Screen order:
1. Operator sign-in
2. Operator adaptive shell and sidebar
3. Command Centre with empty/demo state
4. AI command bar UI (no unrestricted tool execution)
5. Notification and approval queue shell

Integrate existing business APIs only after confirming their contracts. Mark demo/placeholder metrics clearly; do not invent live values.

## Phase 4 — Client identity and secure Client Space shell

Screen order:
1. Client invitation / sign-in
2. Client home
3. Profile and preferences
4. Journey timeline (published records only)
5. Privacy Centre

Backend work:
- Client identity mapping to authenticated subject.
- Explicit share grants and allow-listed client DTOs.
- Workspace isolation and record-level authorisation.
- Consent versioning and revocation.
- Audit for views/downloads and consent changes.

Acceptance: cross-client access tests, client-to-operator isolation tests, revoked-grant tests and unauthorised-field omission tests pass.

## Phase 5 — CRM and operations

Operator screens:
- Client list and Client 360
- Leads and pipeline
- Relationship links (consent required)
- Appointment calendar and requests
- Session Studio

Client screens:
- Booking request
- My Appointments
- My Journey
- Secure Messages

AI session summaries remain drafts until practitioner review. Client-shared summaries require a separate publish action.

## Phase 6 — Finance and document sharing

Operator:
- Immutable ledger and allocations
- Invoices, receipts, refunds and reconciliation
- Secure Vault with versioning and share grants

Client:
- Own invoices and receipts
- Published reports and files
- Download and access history

Payment provider integration is a separate approval-gated scope; never store raw card data.

## Phase 7 — Intelligence and knowledge

- AI Intelligence workspace and permission-filtered search.
- Business memory with provenance, confidence and review status.
- Knowledge graph and explainable recommendations.
- Client AI Companion limited to client-visible records and general knowledge.
- AI provider processing requires explicit configuration, consent and data-minimisation review.
- No AI-generated diagnosis, guaranteed predictions or unreviewed client-facing report publication.

## Phase 8 — Analytics, simulation and automation

- Operator analytics with actual vs estimated values.
- Simulation Lab with editable assumptions and clearly labelled projections.
- Workflow Studio with dry-run, versioning, approval queue and rollback.
- Client-facing reminders only after consent and approval of message content/channel.

## Phase 9 — Production hardening

- Encryption at rest/in transit and key lifecycle verification.
- Secure backup/restore tests.
- Threat model and access-control review.
- Audit integrity, retention and deletion workflows.
- Android tablet/phone QA and cross-browser Web QA.
- Accessibility, localisation, performance and offline-state tests.
- Release signing and staged release checklist.

## Screen-level state checklist

Every screen must support:
- Loading / skeleton
- Empty / first-use guidance
- Error / retry
- Success / confirmation
- Offline / stale-data indication where applicable
- Permission denied / access revoked
- Bengali and English
- Large font and screen-reader support

## Critical test matrix

| Test | Expected result |
|---|---|
| Client requests another client's record | Denied server-side |
| Client opens Operator route/API | Denied |
| Client requests unpublished practitioner note | Field absent / denied |
| Share grant revoked | Further access denied |
| AI retrieval for client | Only authorised client-visible context |
| Staff role lacks finance permission | Finance access denied |
| Workflow dry-run | No external action |
| AI proposes payment or message action | Approval required |
| Offline cached view | Clearly marked stale; no unsafe write |
| Backup restore | Integrity and access boundaries preserved |

## Delivery gates

- **Gate A:** design foundation + shells + route guard tests.
- **Gate B:** secure client identity + consent + data isolation.
- **Gate C:** CRM, operations and client self-service.
- **Gate D:** finance, vault and controlled sharing.
- **Gate E:** AI, analytics and automation.
- **Gate F:** security review and production readiness.

A phase may be marked complete only after code, tests, documentation and evidence are present. A design document or mock screen alone does not mean the feature is implemented.
