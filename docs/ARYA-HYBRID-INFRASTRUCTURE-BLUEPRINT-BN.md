# ARYA Infrastructure Blueprint — Hybrid Cloud + Owner-Governed AI Operations

**Document status:** DESIGN_ONLY  
**Architecture decision:** Hybrid hosting; AI-assisted infrastructure management with owner approval for important changes.  
**Repository:** `rudrajaprajwal-max/Arya`  
**Target branch:** `feature/arya-life-journey-nexus-v1`  
**Scope:** Android Operator and Client apps, responsive web, backend APIs, PostgreSQL, object storage, AI orchestration, research agents, finance, holistic healing, astrology, observability, backup and disaster recovery.

> This is a proposed architecture, not an implemented or deployed environment. No cloud account, server, database, DNS, payment gateway, secret, production data path or live infrastructure is being provisioned by this document.

## 1. Executive decision

Adopt a **cloud-authoritative hybrid architecture**:

1. A managed cloud environment is the production system of record for application APIs, identity, transactional PostgreSQL, object storage, queues, AI orchestration and operational monitoring.
2. An owner-controlled private/on-premises node is an optional secondary environment for encrypted backup copies, controlled development/test workloads, approved batch processing and disaster-recovery exercises.
3. The private node is **not** an independently writable production database and does not become an alternate authority during network partitions. This avoids split-brain and conflicting financial/client records.
4. Sensitive client data is not copied to the private node by default. Any replication requires a documented purpose, data classification, encryption, access policy, retention, tested restore path and owner approval.
5. AI agents may observe, diagnose, recommend and prepare reviewed change plans. They cannot silently create paid resources, alter production, grant permissions, change security policy, deploy code, move money or delete data.

### 1.1 Design goals

- Availability and recoverability without making a home/office server a single point of failure.
- Strong tenant isolation between ARYA Operator, staff, practitioners and Client Space.
- Safe handling of restricted medical, psychology, session, birth, financial and identity data.
- Scalable research and knowledge ingestion without mixing source material with client records.
- Predictable costs, capacity visibility and staged growth.
- Observable, auditable infrastructure actions with human approval and rollback.
- Bengali and English support across product and operational interfaces.

### 1.2 Non-goals

- No autonomous production administration.
- No active-active multi-region database in the first release.
- No public exposure of the on-premises node or database ports.
- No direct AI access to unrestricted SQL, shell, cloud credentials or payment secrets.
- No promise of zero downtime or a specific recovery objective until provider, region, topology and drills are selected and tested.

## 2. Logical architecture

```text
 Android Operator / Android Client / Web Operator / Web Client
                         |
                  DNS + CDN + WAF
                         |
               API Gateway / Load Balancer
                         |
          Identity + MFA + Session Authorization
                         |
       Backend API / Domain Services / Policy Engine
          |          |           |            |
      PostgreSQL   Object      Queue       Audit/Event
      (primary)    Storage     + Workers    Ledger
          |          |           |
          |          |      AI Orchestrator
          |          |       /    |     \
          |          |  Domain  Research  Infra
          |          |  Agents   Agents   Observer
          |          |       \    |     /
          |          |      Approval Gate
          |
  Encrypted backup / point-in-time recovery
                         |
          Private DR / Owner-controlled node
       (isolated, encrypted, normally not writable)
```

The diagram is logical. Deployable network boundaries, account layout and provider-specific services must be specified during implementation.

## 3. Hosting model and trust boundaries

### 3.1 Cloud production zone — authoritative

Hosts:
- Public entry points: DNS, CDN, DDoS protection, WAF and TLS termination.
- Private application network: API gateway, backend services and worker pools.
- Managed PostgreSQL primary with automated backups and point-in-time recovery where supported.
- Encrypted object storage for uploaded reports and generated artifacts.
- Managed queue/cache services where justified.
- KMS/HSM-backed key management and secret manager.
- Central logs, metrics, traces, security events and alerting.

Database, cache, queue, KMS and administrative endpoints must not be publicly reachable. Use private networking, security groups/firewall policy and workload identity.

### 3.2 Owner-controlled private zone — secondary

Possible roles:
- Encrypted backup target, preferably immutable/object-locked where supported.
- Isolated development and integration-test environment using synthetic data.
- Approved offline research processing on public/licensed material.
- Recovery environment used during scheduled restore and failover exercises.
- Optional read-only analytics replica only after security and data-governance review.

Controls:
- No inbound public database access.
- Outbound connections restricted to explicit destinations.
- Device/server hardening, disk encryption, patching, endpoint protection and physical access controls.
- Separate credentials and keys from cloud production.
- Backup copies encrypted before transfer; keys held separately.
- No production client data on developer laptops or personal removable drives.
- Remote access only through MFA-protected VPN/zero-trust access gateway; no exposed SSH/RDP.
- Owner approval before enabling any production-data replication or recovery promotion.

### 3.3 Network partition policy

Cloud remains the source of truth. During loss of connectivity to the private node, production continues without it. During cloud outage, the private node does not automatically accept writes. Recovery requires a controlled runbook, validation of the latest consistent backup, explicit promotion approval and post-recovery reconciliation.

## 4. Environment and account separation

Create separate cloud accounts/projects/subscriptions and isolated credentials for:
- `dev`: synthetic data only; developer experimentation.
- `test`: integration and security testing; synthetic or irreversibly anonymised data only.
- `staging`: production-like configuration; synthetic data; release validation.
- `production`: restricted access, approved release pipeline and real data only after gates pass.
- `backup-security`: separate backup administration and retention controls where provider architecture supports it.

The private node has separate identities and network boundaries. Never reuse production credentials across environments. Production secrets must not appear in APKs, web bundles, Git, logs, CI output or AI prompts.

## 5. Core service inventory

| Layer | Recommended first implementation | Responsibility |
|---|---|---|
| DNS/CDN/WAF | Provider-managed edge services | TLS, traffic filtering, rate limiting |
| API ingress | Managed load balancer/API gateway | Routing, quotas, request validation |
| Backend | Containerised stateless services | Domain APIs and authorization |
| Database | Managed PostgreSQL | Transactional system of record |
| Vector search | pgvector initially | Permission-filtered semantic retrieval |
| Object storage | S3-compatible private bucket | Reports, files, audio and media |
| Cache | Managed Redis-compatible service if needed | Cache, short-lived coordination |
| Queue | Managed durable queue | Async work and retry |
| Search | PostgreSQL first; OpenSearch later if needed | Full-text search at scale |
| Analytics | PostgreSQL read models first; ClickHouse later if justified | Aggregated analytics |
| AI runtime | Isolated worker/orchestrator services | Agent execution and model routing |
| Secrets | KMS/HSM + secret manager | Key and credential custody |
| Observability | Central metrics/logs/traces | Health, audit and incident response |
| Backup | PITR + encrypted immutable copy | Recovery and ransomware resilience |

Do not deploy every optional component on day one. Add Redis, OpenSearch, ClickHouse or a separate vector database only when measured workload and operational needs justify them.

## 6. Data architecture

### 6.1 PostgreSQL domains

Use one managed PostgreSQL cluster initially with clear schema/domain boundaries and least-privilege database roles. Consider separate clusters for restricted domains as threat modelling, scale or regulatory requirements demand.

Suggested logical schemas:
- `identity`: users, credentials references, sessions, MFA/passkey metadata.
- `tenancy`: organisations/workspaces, memberships, roles and policy bindings.
- `clients`: client profile and practitioner relationship references.
- `journey`: journeys, service requests, appointments, session lifecycle.
- `consent`: purpose-specific consent, version, grant, withdrawal and audit.
- `health_restricted`: medical and psychology records, only after security gate.
- `astrology`: birth data, calculation profiles, chart facts and report metadata.
- `healing`: service-specific session and practice records.
- `knowledge`: sources, editions, licences, extracted claims, review status.
- `finance`: invoices, ledger, payment references, reconciliation, refunds and approvals.
- `files`: object metadata, owner, classification, checksum, retention and access policy.
- `ai_ops`: agent registry, task state, model/prompt version, evaluation and approval references.
- `audit`: append-only security and business audit events.

These are logical boundaries, not a final SQL schema. Avoid placing all records in a single generic JSON table.

### 6.2 Data classification

| Class | Examples | Default handling |
|---|---|---|
| Public | Public knowledge sources, published pages | Public or internal after licence review |
| Internal | Product configuration, non-sensitive operational metrics | Authenticated staff access |
| Confidential | Business plans, staff records, non-public research | Restricted role and purpose |
| Restricted | Health/psychology, private notes, birth data, session transcripts, payment/security secrets | Strong encryption, explicit consent/purpose, strict access and audit |

Payment card PAN/CVV must not be stored by ARYA. Keep only gateway references and permitted transaction metadata.

### 6.3 Object storage

- Private buckets only; block public access.
- Store file metadata in PostgreSQL; bytes in object storage.
- Use random object identifiers, not client names or sensitive details in object paths.
- Validate MIME type and file signature; malware scan uploads; impose size and type limits.
- Generate short-lived signed download URLs only after server-side authorization.
- Encrypt at rest with managed keys; use TLS in transit.
- Maintain checksums, versioning, retention and legal-hold controls where required.
- Separate private practitioner notes from client-shareable reports at both object and authorization layers.

### 6.4 Vector and search

- Begin with pgvector for approved knowledge retrieval.
- Store source ID, passage ID, licence, classification, language, review status and provenance alongside embeddings.
- Apply tenant, role, purpose and consent filters **before** retrieval results enter an AI prompt.
- Never embed restricted client records into a shared/global knowledge index by default.
- Search indexes are derived data and must be rebuildable from authorised source records.
- Evaluate dedicated vector/search infrastructure only after benchmarks show PostgreSQL is insufficient.

### 6.5 Data lifecycle

Every domain defines:
- Data owner and purpose.
- Collection minimisation and lawful basis/consent where applicable.
- Classification and retention schedule.
- Read/write/export/delete permissions.
- Encryption and key scope.
- Backup and restore policy.
- AI-use eligibility.
- Audit requirements and deletion propagation to derived indexes/backups according to approved retention and legal policy.

## 7. Identity, access and privacy

- Use passkeys/WebAuthn where feasible; require MFA for privileged users.
- Six-digit PIN is a local convenience lock, never the only authentication factor.
- Apply server-side RBAC + ABAC on every request; deny by default.
- Enforce tenant/workspace isolation in APIs and database access patterns.
- Client Space uses explicit allow-listed response DTOs. Never return private practitioner notes or internal business data.
- Consent is purpose-specific, versioned, revocable and auditable. Withdrawal must stop future use and trigger defined handling of previously derived data.
- Use short-lived access tokens, rotating refresh tokens, device/session revocation and step-up authentication for sensitive actions.
- Separate human identities from service and AI-agent workload identities.
- Log access to restricted records without logging their sensitive contents.
- Encrypt in transit with TLS 1.2+ (prefer TLS 1.3) and at rest using envelope encryption backed by KMS/HSM. Separate keys by environment and sensitive domain.
- Define retention, data-subject request and breach-response processes with qualified privacy/legal review, including applicable Indian data-protection requirements.

## 8. AI and agent infrastructure

### 8.1 Runtime isolation

Run agents in isolated worker containers or equivalent sandboxes. Each agent receives:
- A scoped workload identity.
- A narrow task-specific tool allow-list.
- Permission-filtered context.
- Time, token, memory and cost budgets.
- Structured input/output schema.
- Traceable task ID, model version, prompt version and source references.

Agents must not receive general cloud administrator credentials, raw payment secrets, unrestricted database credentials or unrestricted shell/network access.

### 8.2 Agent classes

1. **Domain agents:** astrology, healing, crystal/mineral, journey, finance read-only intelligence.
2. **Research agents:** source discovery, extraction, contradiction, evidence and provenance.
3. **Infrastructure observer:** monitoring, capacity, configuration drift, health and cost analysis.
4. **Change planner:** prepares a proposed infrastructure change and impact/rollback plan.
5. **Independent reviewer:** evaluates security, reliability, cost and policy compliance.
6. **Approval coordinator:** presents exact change set to the owner and records approval.

### 8.3 Infrastructure action policy

| Action | AI may do without owner approval? |
|---|---|
| Read health metrics and approved logs | Yes, within scope |
| Produce incident/capacity/cost report | Yes |
| Run read-only diagnostics | Yes, allow-listed |
| Create a proposed change plan | Yes |
| Run a sandbox test | Yes, within budget |
| Restart a non-production worker under pre-approved policy | Only if explicitly allow-listed |
| Create paid cloud resources or increase quotas | No |
| Change production firewall/IAM/KMS/database settings | No |
| Deploy or roll back production release | No, except narrowly pre-authorised emergency containment |
| Export restricted client data | No |
| Delete production data or backups | No |
| Initiate refund, payout or payment | No |

### 8.4 Owner approval protocol

`PROPOSED → RISK_CLASSIFIED → SANDBOX_TESTED → INDEPENDENT_REVIEW → OWNER_APPROVED → SIGNED_CHANGESET → STAGED → POST_CHANGE_VALIDATION → ACTIVE`

Approval must be bound to the exact diff, environment, resource, expected cost, risk, expiry and rollback plan. Any material change invalidates prior approval. Record actor, timestamp, decision and outcome in an append-only audit trail.

## 9. Network and application security

- Public internet reaches only the edge and approved ingress.
- Backend, database, cache, queue and administration services use private subnets.
- Egress is denied by default and opened by service-specific allow-list.
- Apply WAF rules, DDoS protection, request-size limits, rate limits and abuse detection.
- Use workload identity/mTLS where appropriate for service-to-service communication.
- Validate all API inputs; protect against injection, SSRF, broken access control and mass assignment.
- Use signed, short-lived upload/download URLs and malware scanning.
- Protect CI/CD with branch protection, required review, dependency scanning, secret scanning, SAST, SBOM and signed release artifacts.
- Pin dependencies and review third-party actions/images.
- Maintain vulnerability and patch SLAs based on severity.
- Conduct independent penetration testing before restricted-data pilot and production.

## 10. Backup and disaster recovery

### 10.1 Backup design

- PostgreSQL: automated snapshots plus point-in-time recovery where available.
- Object storage: versioning and replication/copy to a separate security boundary.
- Configuration and infrastructure-as-code: version-controlled, reviewed and backed up.
- Secrets/keys: provider-supported recovery and escrow procedures; never export plaintext secrets into backups.
- Backup copies encrypted, access-isolated and protected against routine administrator deletion.
- Keep at least one immutable or offline recovery copy where technically and commercially feasible.
- Monitor backup success, age, integrity and capacity.

### 10.2 Initial recovery objectives — targets to validate

| Tier | Candidate RPO | Candidate RTO |
|---|---:|---:|
| Core identity and booking | 15 minutes | 4 hours |
| Finance ledger and payment references | 5–15 minutes | 4 hours |
| Restricted client records | 15 minutes | 8 hours |
| Public research/knowledge index | 24 hours | 24–48 hours |
| Analytics and derived caches | 24 hours | 48 hours |

These are planning targets, not achieved service guarantees. Provider capability, cost, transaction volume and restore drills must validate or revise them. Finance recovery must reconcile with gateway records before reopening payment operations.

### 10.3 Recovery runbook

1. Declare incident and assign incident commander.
2. Contain compromised credentials/workloads; preserve forensic evidence.
3. Determine last known-good backup and transaction recovery point.
4. Verify backup integrity in an isolated recovery environment.
5. Obtain required owner approval for promotion.
6. Restore database and object metadata/bytes consistently.
7. Validate schema, checksums, tenant boundaries, access controls and audit continuity.
8. Reconcile payment gateway events and financial ledger before enabling finance actions.
9. Run smoke, security and data-integrity tests.
10. Reopen traffic gradually; monitor and document lessons learned.

Conduct restore exercises at least quarterly during pilot and after material backup architecture changes.

## 11. Observability and operations

Collect:
- Metrics: CPU, memory, disk, IOPS, DB connections/latency, queue depth, API latency/error rate, storage growth, backup age, cost.
- Logs: structured, redacted, access-controlled, retention-limited.
- Traces: request and agent task correlation IDs, with sensitive payloads excluded.
- Security events: authentication anomalies, permission denials, export attempts, secret access, policy changes and privileged actions.

Alerts should distinguish warning, critical and security incidents. Every alert needs an owner, runbook and escalation route. Never put health records, private notes, access tokens or payment secrets in logs.

## 12. Capacity and scaling plan

Do not buy hardware or reserve large cloud capacity based on speculative totals. Measure actual usage.

### Stage A — controlled development
- Small cloud development environment.
- Managed PostgreSQL starter tier.
- Private object storage.
- Synthetic data only.
- Local/private node used for test and encrypted backup experiments.

### Stage B — secure pilot
- Separate staging and production accounts.
- Managed PostgreSQL with automated backups/PITR.
- Multi-zone app/API deployment if supported and justified.
- KMS/secret manager, WAF, monitoring and immutable backup copy.
- No restricted client data until all security and consent gates pass.

### Stage C — growth
- Scale stateless APIs horizontally.
- Add read replicas for read-heavy workloads.
- Separate worker pools by workload and sensitivity.
- Introduce dedicated search/vector/analytics services only after measured thresholds.
- Consider a separate database cluster for restricted health/psychology or finance domains if isolation or load requires it.

### Stage D — mature hybrid recovery
- Owner-controlled private recovery node with tested restore procedures.
- Cross-region cloud recovery only after cost, residency and legal review.
- Capacity planning based on measured growth, queue lag, p95 latency, database saturation and backup windows.

### Scaling triggers to evaluate

- Sustained CPU/memory pressure, not short spikes.
- Database p95 latency and connection saturation.
- Queue backlog and age of oldest task.
- Storage growth and restore duration.
- Search latency and index rebuild duration.
- Monthly cloud spend versus approved budget.
- Backup/replication lag and recovery-test results.

## 13. Cost governance

Every resource must have:
- Owner, environment, purpose and cost centre tags.
- Monthly budget and alert thresholds.
- Retention and deletion policy.
- Approved region and data classification.
- Utilisation review and scale-down plan.

AI agents may forecast spend and recommend rightsizing. They cannot provision paid resources, change instance sizes or exceed budget without owner approval. Produce monthly cost reports separating compute, database, storage, network egress, AI/model usage, backups and security services.

## 14. Technology choices — provisional

- Android: Kotlin + Jetpack Compose.
- Web: responsive TypeScript application; framework finalised after repository and deployment review.
- Backend: modular API services with container deployment; language/framework selected after a small benchmark and team capability review.
- Database: PostgreSQL; pgvector initially.
- Object storage: private S3-compatible service.
- Queue/cache: managed services where workload requires.
- Infrastructure as Code: Terraform/OpenTofu or provider-native equivalent after provider choice.
- Deployment: protected CI/CD with staged rollout and signed artifacts.
- Secrets: cloud secret manager and KMS/HSM; private node separate key custody.
- Monitoring: OpenTelemetry-compatible metrics, logs and traces.

Avoid premature microservices. Start with a modular monolith plus separate asynchronous workers unless measured scale or security boundaries require service extraction.

## 15. Implementation phases and gates

| Phase | Deliverables | Exit gate |
|---|---|---|
| 0. Discovery | Provider shortlist, data map, threat model, cost model, legal/residency review | Owner approves provider and budget |
| 1. Foundation | Accounts, network, IAM, secrets, IaC, CI/CD, observability | Security baseline reviewed |
| 2. Data layer | PostgreSQL, object storage, migrations, backup and restore | Restore drill passes |
| 3. Application | API, identity, tenancy, audit, client/operator access | Authorization tests pass |
| 4. AI layer | Sandboxed orchestration, agent registry, retrieval policy, approval queue | Prompt-injection and access tests pass |
| 5. Hybrid recovery | Private node, encrypted copy, runbooks, recovery drill | Recovery test and owner sign-off |
| 6. Restricted-data pilot | Consent, encryption, access, export/deletion, incident response | Independent security/privacy review |
| 7. Production readiness | Load, penetration, DR, operations, support and compliance evidence | Explicit owner production approval |

## 16. Mandatory acceptance tests

- Cross-tenant access attempts fail.
- Client cannot retrieve another client's records or private practitioner notes.
- Revoked consent blocks subsequent access and AI retrieval.
- Restricted content is absent from logs, traces, analytics and shared embeddings.
- Direct database and administration endpoints are not publicly reachable.
- Secrets are absent from source, APK, web bundle, build logs and agent context.
- File upload rejects disallowed types, oversized files and malware test fixtures.
- Backup restore reproduces a consistent database/object state.
- Private node cannot silently become a writable production primary.
- Agent tool calls outside allow-list are denied.
- Agent cannot provision resources or change production without exact owner approval.
- Approval expires and cannot be reused after the change diff changes.
- Finance reconciliation is completed before payment workflows resume after recovery.
- Load, latency, availability and cost targets are documented from actual tests.

## 17. Risks and mitigations

| Risk | Mitigation |
|---|---|
| Hybrid split-brain | Cloud authoritative; private node normally non-writable; controlled promotion |
| Sensitive data leakage | Classification, encryption, least privilege, filtered retrieval, audit |
| Prompt injection | Treat retrieved content as untrusted; sandbox tools and egress |
| Ransomware/deletion | Immutable/offline backups and separate backup identity |
| Cloud cost growth | Budgets, tags, alerts, approval gates and measured scaling |
| Provider lock-in | Portable containers, PostgreSQL, S3-compatible storage, documented exports |
| False sense of security | Independent tests, restore drills and explicit status labels |
| AI unauthorised change | Scoped identity, signed changeset, owner approval and audit |

## 18. Open decisions before provisioning

The following must be selected and documented; none should be guessed:
1. Cloud provider and primary region, considering India data residency, latency, service availability and legal requirements.
2. Private node location, hardware owner, power/network reliability and physical security.
3. Whether the private node stores only encrypted backups or may run approved non-production workloads.
4. Monthly infrastructure budget and maximum unapproved spend (default: zero).
5. Availability, RPO and RTO targets after cost and restore testing.
6. Expected user, staff, practitioner and file-volume estimates.
7. Data retention, deletion, consent and cross-border transfer policies after qualified legal review.
8. Who is authorised to approve production changes and who acts during an emergency.

## 19. Current implementation status

| Capability | Status |
|---|---|
| Hybrid architecture and trust boundaries | DESIGN_ONLY |
| Database and storage domain design | DESIGN_ONLY |
| Infrastructure-as-code | NOT IMPLEMENTED |
| Cloud accounts and networking | NOT PROVISIONED |
| PostgreSQL and object storage | NOT PROVISIONED |
| AI infrastructure observer/manager | NOT IMPLEMENTED |
| Owner approval workflow for infrastructure | DESIGN_ONLY |
| Backup/DR automation and restore tests | NOT IMPLEMENTED |
| Security and penetration testing | NOT RUN |
| Production deployment | NOT AUTHORISED |

**Safety rule:** A written blueprint is not evidence that infrastructure exists or is secure. Do not enter real restricted client information or enable live finance operations until the relevant implementation, independent validation and owner approval gates are complete.
