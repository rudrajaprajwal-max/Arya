# ARYA AI — Self-Extending Architecture (v0.2 blueprint)

## লক্ষ্য
ARYA-কে একটি modular, tool-using personal AI assistant হিসেবে গড়া, যাতে নতুন capability পরে module হিসেবে যোগ করা যায়; প্রতিবার পুরো অ্যাপ নতুন করে বানাতে না হয়।

## গুরুত্বপূর্ণ সীমা
AI নিজে নিজের Android APK বা backend-এর code নীরবে বদলাবে না। AI feature প্রস্তাব, প্রয়োজনীয় code/config তৈরি, test চালানো এবং release candidate প্রস্তুত করতে সাহায্য করতে পারবে। Production-এ পরিবর্তন যাবে কেবল automated tests, security checks, signed release এবং Palash-এর অনুমোদনের পরে। Android-এর Play Protect/OS policy এড়িয়ে silent APK install করা হবে না।

## Architecture

1. **Android Shell (Kotlin + Jetpack Compose)**
   - Chat / voice interface
   - Module catalogue ও settings
   - Local encrypted data store
   - Notification scheduler
   - Permission and approval screens

2. **Cloud AI Orchestrator (private backend)**
   - OpenAI Responses API adapter
   - Conversation and user preference service
   - Tool router: allowlisted tools only
   - Policy/approval gate for external or consequential actions
   - Audit log without secrets or unnecessary personal content

3. **Capability Modules**
   প্রতিটি module-এর manifest থাকবে: `id`, `name`, `version`, `permissions`, `input_schema`, `output_schema`, `requires_approval`, `enabled`। উদাহরণ:
   - `tasks`: task CRUD ও status
   - `reminders`: Android notification schedule
   - `rudraja_content`: post/caption/content calendar draft
   - `business_dashboard`: user-entered leads, revenue, expenses summary
   - `calendar_connector`: calendar actions only after account connection
   - `email_connector`: draft/send only after account connection and confirmation

4. **Module Registry**
   - Backend-এ signed module metadata / compatible version list
   - Android app module enable/disable করতে পারবে
   - Module config remotely update করা যাবে; executable code arbitrary remote download করে run করা যাবে না
   - Native code change হলে signed app update (APK/AAB) লাগবে

5. **Self-Improvement Pipeline**
   - User command → AI converts request into feature proposal
   - AI produces requirements, UI flow, code change proposal and tests
   - CI runs unit, integration, dependency and security checks
   - Build signed release candidate
   - Palash reviews and approves
   - Install/update through standard Android-supported flow
   - Rollback to previous stable version if health checks fail

## Permission tiers

- **Tier 0 — Read-only:** summarize or answer from permitted data.
- **Tier 1 — Local reversible:** create/edit local tasks and drafts.
- **Tier 2 — External action:** send email, create calendar event, publish content; explicit confirmation required.
- **Tier 3 — Sensitive / financial / destructive:** payment, purchase, delete, account/security changes; never autonomous, require strong confirmation and provider authorization.

## API design proposal

- `POST /v1/chat` — assistant conversation
- `GET /v1/modules` — available module metadata
- `POST /v1/modules/{id}/enable` — enable a module after permission review
- `POST /v1/feature-proposals` — create a feature proposal from a user command
- `GET /v1/feature-proposals/{id}` — review status and generated artifacts
- `POST /v1/feature-proposals/{id}/approve` — user approval gate
- `GET /v1/releases/latest` — signed release metadata

All endpoints need authenticated device identity, TLS, rate limits, schema validation, access control and audit trails. Never expose OpenAI keys in the Android app.

## Suggested project layout

```text
app/
  core/                 # auth, networking, storage, permissions
  features/chat/
  features/voice/
  features/tasks/
  features/reminders/
  features/modules/
backend/
  src/routes/
  src/ai/
  src/tools/
  src/modules/
  src/policy/
  src/releases/
modules/
  tasks/manifest.json
  reminders/manifest.json
  rudraja-content/manifest.json
  business-dashboard/manifest.json
docs/
  security-model.md
  module-authoring.md
  release-process.md
```

## Development roadmap

### Phase A — Foundation
- Device login / secure session
- Backend authentication and database
- Encrypted local storage and cloud sync controls
- Tool router with allowlist and approval screen

### Phase B — Modular assistant
- Module registry and module catalogue UI
- Tasks and reminders as first-party modules
- Module configuration and enable/disable controls

### Phase C — Rudraja modules
- Content planner and draft generator
- Lead / enquiry tracker
- Business dashboard and weekly report

### Phase D — Safe self-development
- Feature request intake
- AI-generated technical specification and code proposals
- Automated test/build pipeline
- Signed release candidate and in-app update notice
- User-approved installation and rollback

## Definition of done for each module
- Manifest and permission list reviewed
- Unit/integration tests pass
- Data export/delete behavior documented
- Failure and rollback behavior tested
- No secrets in APK or repository
- User-facing approval before external actions
