# ARYA Development Organization (ADO)

A separately bounded development-workforce project hosted in this repository for the bootstrap phase. This directory is **not** the RUDRAJA Android application and must not be packaged into its APK.

## Current status

- Project boundary: established under `development-organization/`.
- Migrated foundation: agent organization registry, task-request validation, assistant policy prompt and request validation.
- Runtime: **PENDING** — no persistent queue, database, provider adapter, live model inference, worker lifecycle or restart recovery is implemented here.
- GitHub integration: **PENDING** — no live repository write adapter is connected.
- Security: approval policy is specified; enforcement and independent security review remain **PENDING**.
- Branch protection: requested but not yet configured at repository level; see `docs/REPOSITORY-GOVERNANCE.md`.

## Local verification

Requires Node.js 20 or later.

```sh
npm test
```

No third-party runtime dependencies are required for the current foundation tests.

## Boundary rule

All ADO code, tests, documentation and workflows live under this directory (except the dedicated workflow definition under `.github/workflows/ado-ci.yml`). Do not import ADO modules into the Android app. Do not describe role profiles as live agents. A specialist becomes ACTIVE only after provider connectivity, real task execution, permissions and auditable evidence are verified.
