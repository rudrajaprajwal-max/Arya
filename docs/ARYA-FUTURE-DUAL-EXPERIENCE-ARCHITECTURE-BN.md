# ARYA Future Ecosystem — Dual Experience UI Architecture

**Decision:** Brand = ARYA. Experiences = ARYA Operator and ARYA Client Space. Client access = Android + Web.  
**Design direction:** 2076-inspired cosmic intelligence interface, implemented with current dependable technology. This is a visual/product direction, not a claim of future hardware capability.

## 1. Product boundary

ARYA is one platform with two separately authenticated experiences:

- **Operator:** owner and authorised staff workspace for business operations, CRM, finance, sessions, analytics, AI recommendations and administration.
- **Client Space:** client-facing self-service portal for their own profile, appointment requests, practitioner-approved shared reports, messages, invoices/receipts, feedback and privacy controls.

The experiences share domain services and carefully scoped data contracts, but never share unrestricted screens, navigation, session tokens or database access. Client Space must not expose internal notes, internal financial analytics, staff-only records, other clients, AI-inferred private facts, or unpublished files.

## 2. Experience principles

1. **Cosmic intelligence, not visual noise:** deep-space navy surfaces, restrained champagne-gold emphasis, electric teal intelligence signals, soft silver typography, subtle depth and motion.
2. **Adaptive, not unpredictable:** contextual surfaces may reorder suggested actions, but primary navigation remains stable and discoverable.
3. **Human-controlled AI:** AI outputs are labelled as suggestions/drafts with evidence and confidence. No consequential action executes without the required approval.
4. **Accessible by default:** reduced-motion mode, scalable typography, screen-reader semantics, contrast, keyboard navigation on web and 48dp minimum touch targets.
5. **Bilingual:** Bengali and English content, date/number formatting and font fallback; no clipped Bengali glyphs.
6. **Offline-aware:** clearly distinguish local cached data from server-confirmed data; queue only safe, idempotent operations.

## 3. Visual tokens

| Token | Value | Usage |
|---|---|---|
| cosmic-950 | #080E19 | app canvas |
| cosmic-900 | #0B1220 | primary background |
| cosmic-800 | #121E30 | navigation/surfaces |
| cosmic-700 | #1A2A3D | elevated panels |
| gold-500 | #D8B66A | primary accent |
| teal-500 | #258B89 | intelligence/action accent |
| silver-100 | #E8EDF4 | primary text |
| slate-400 | #8795A8 | secondary text |
| success | #3CBF91 | success state |
| warning | #E8AD53 | warning state |
| danger | #E16B75 | destructive/error state |

Typography: Noto Sans Bengali for Bengali; Inter or platform sans-serif for Latin. Suggested scales: display 28–32sp, page title 24sp, section 18–20sp, body 14–16sp, caption 12sp. Respect user font scaling. Avoid tiny text and low-contrast glass surfaces.

Component guidance: 16dp card radius, 12dp button radius, 52dp input height, 24dp content padding on tablet, 16dp spacing, 48dp touch target. Use glass effects only as decoration behind non-critical content; never reduce text contrast.

## 4. Shared platform architecture

- **Experience shell:** role-specific navigation, design tokens, responsive layout, localisation and accessibility.
- **Identity & access:** authentication, workspace membership, role claims, client identity, session lifecycle and device trust.
- **Domain services:** client, lead, appointment, session, finance, document, messaging, consent and audit.
- **Intelligence services:** ARYA chat, retrieval, business memory, knowledge graph and recommendations. Each data retrieval must enforce caller permissions before returning context to AI.
- **Persistence:** existing Android local persistence integrated through versioned migrations; server persistence behind repositories and authenticated APIs.
- **Audit & consent:** purpose-bound consent, revocation, access logs, sharing events and approval records.

Recommended Android: Kotlin, Jetpack Compose, Material 3 custom theme, Navigation Compose, MVVM + Repository, Hilt, Room, WorkManager, Android Keystore, Retrofit/OkHttp.  
Recommended Web: responsive TypeScript web client with shared API contracts and design tokens; select framework after inspecting current repository/tooling. Do not duplicate business rules in UI clients.

## 5. Operator screen architecture

Navigation groups:
- Command: Command Centre, AI Command
- People: Client Intelligence, Leads, Relationship Graph
- Operations: Appointments, Session Studio
- Business: Finance Centre, Analytics, Simulation Lab
- Knowledge: Digital Vault, Knowledge Graph
- Automation: Workflow Studio, Approval Queue
- Administration: Team & Roles, Consent Vault, Security Centre, Settings

Screens:
1. **Operator Sign-in:** secure authentication, PIN/biometric where supported, recovery and session controls.
2. **Command Centre:** contextual greeting, AI command bar, client/lead/revenue/dues/appointment KPIs, revenue and client trends, priority queue, insight cards with evidence.
3. **Client Intelligence:** searchable Client 360 list; profile tabs Overview, Memory, Sessions, Astrology (optional module), Numerology (optional module), Finance, Files, Timeline. Separate practitioner-only fields from client-shareable fields.
4. **Lead Management:** pipeline, source attribution, owner, follow-up, conversion history and duplicate detection.
5. **Appointments:** day/week/month calendar, booking requests, capacity, reschedule/cancel with confirmation and audit.
6. **Session Studio:** client context, structured notes, feedback, action items, draft AI summary and review before save/share.
7. **Finance Centre:** immutable ledger, payment allocation, partial payments, refunds, invoices, receipts, dues and reconciliation. Never silently mutate financial records.
8. **Digital Vault:** private documents, version history, explicit sharing grants and expiry.
9. **AI Intelligence:** chat, permission-filtered search, explainable recommendations, draft reports and source references.
10. **Analytics:** retention, conversion, revenue and service metrics; actuals distinct from estimates.
11. **Simulation Lab:** scenario assumptions and projections visibly labelled as estimates.
12. **Automation Studio:** trigger, condition, proposed action, dry-run, approval mode, version and rollback.
13. **Approval Queue:** review/approve/reject proposed external or consequential actions.
14. **Security Centre:** members, roles, consent, devices, encryption status, backup/restore, audit and export/deletion.

## 6. Client Space screen architecture

Client navigation is intentionally simpler:
- Home
- Journey
- Appointments
- Reports & Files
- Messages
- Payments
- Profile & Privacy

Screens:
1. **Client Sign-in / Invitation Acceptance:** verified invitation, secure sign-in, account recovery, terms and consent.
2. **Client Home:** upcoming appointment, unread messages, recently shared report, practitioner-approved next steps.
3. **My Journey:** chronological list of client-visible appointments, shared milestones and published action plans.
4. **Book / Request Appointment:** service catalogue, available slots, request/confirm states, cancellation policy.
5. **My Appointments:** upcoming/past, reschedule/cancel request, calendar export if supported.
6. **My Reports:** only explicitly published practitioner-approved reports; download access logged and revocable where feasible.
7. **My Files:** client-owned uploads and files explicitly shared with them, with clear provenance.
8. **Secure Messages:** scoped conversation with assigned practitioner/team; attachment scanning and access checks.
9. **Payments & Receipts:** own invoices, payment status and receipts; payment provider integration only after explicit product/security approval.
10. **AI Companion:** general information and explanations of content the client is authorised to see; no practitioner-only notes, diagnosis or unsupported guarantees.
11. **Feedback:** session/service feedback with clear visibility policy.
12. **Privacy Centre:** consent by purpose, data access/export/deletion request, revoke sharing and account controls.
13. **Profile & Preferences:** contact details, language, notification and accessibility settings.

## 7. Responsive layout rules

- **Tablet landscape:** persistent 248dp Operator sidebar, top context bar, flexible multi-column content.
- **Tablet portrait / phone:** collapsible navigation drawer; Client Space uses bottom navigation for primary destinations.
- **Web desktop:** Operator sidebar + content canvas; Client Space compact top/side navigation.
- **Web mobile:** single-column layouts, bottom navigation where suitable.
- Charts and spatial/graph views must have an accessible table/list alternative.
- Motion is subtle, interruptible and disabled/reduced when requested.

## 8. Security and privacy invariants

- Server-side authorisation is authoritative; hiding a UI element is not access control.
- Every client-scoped API query must derive client identity from authenticated claims, not a client ID supplied by the browser alone.
- Enforce workspace and tenant boundaries on every read/write.
- Practitioner-only notes, internal forecasts and staff comments are never in client DTOs.
- Sharing requires explicit record-level grant, purpose, expiry where appropriate and audit event.
- Consent is purpose-specific, versioned and revocable; revocation blocks future processing/sharing.
- AI retrieval must apply access filters before prompt construction. Do not send sensitive client data to external AI providers without explicit approval and suitable consent.
- Encrypt sensitive data in transit and at rest; protect keys with platform/server key management.
- No real client data until encryption, access control, backup/restore and consent gates are implemented and tested.
- No automatic outbound messages, payment changes, data sharing, module activation or deployment.

## 9. API and data contract boundaries

Use separate response DTOs:
- Operator DTOs: internal fields allowed only for authorised roles.
- Client DTOs: allow-listed, explicitly published fields only.
- Shared DTOs must not become a shortcut around these boundaries.

Suggested API namespaces (design targets, not claims of existing endpoints):
- /v1/operator/*
- /v1/client/*
- /v1/auth/*
- /v1/consents/*
- /v1/approvals/*

All endpoints require authenticated identity, workspace scope, schema validation, audit for sensitive operations, pagination and consistent error envelopes. Avoid exposing database rows directly.

## 10. Definition of done

A screen is not complete when it merely renders. It must include loading/empty/error/success states, responsive behaviour, localisation, accessibility, permission enforcement, validation, repository integration, tests, audit/consent behaviour where relevant and documentation. Production readiness additionally requires device QA, threat modelling, encryption verification, backup/restore drills and independent security review.
