# ARYA Finance & Payment Centre — Development Specification

**Decision:** Full finance and payment scope. **Primary gateway:** Razorpay.
**Status:** Approved product specification; implementation and activation are pending. This document does not represent a live payment integration.

## 1. Product scope
Build one financial operating system with two strictly separated experiences:
- **ARYA Operator / Finance Centre:** owner and authorised finance staff manage revenue, expenses, cash flow, invoices, collections, refunds, membership billing, practitioner/vendor payouts, settlements, reconciliation, tax exports, forecasts and audit.
- **ARYA Client Space / Payments:** each client sees only their own payable invoices, checkout, receipts, payment history, membership, refunds and payment status.

All amounts are integer minor units (paise for INR) with ISO currency code; never use floating-point arithmetic for money. Store timestamps in UTC and preserve the business/client timezone used at transaction creation. Every financial record is workspace-scoped with immutable identifiers.

## 2. Razorpay integration boundary
Razorpay is the selected primary gateway. Integration is server-side through ARYA's backend; Android and web clients never receive the Key Secret or call privileged gateway APIs directly.

### One-time payment flow
1. Client selects an approved service, membership, invoice or package and sees final amount, currency, applicable taxes/fees, cancellation/refund policy and payee.
2. ARYA server validates the quote against its own catalogue/ledger and creates an internal payment attempt.
3. ARYA server creates a Razorpay Order using server-held credentials and stores the mapping between internal invoice/payment attempt and Razorpay order ID.
4. Checkout receives only the public Key ID, server-created order ID, amount and currency.
5. Checkout callback fields are untrusted until server-side HMAC-SHA256 signature verification using the order ID stored by ARYA and payment ID.
6. Signed Razorpay webhooks are independently verified using the raw request body and configured webhook secret. Persist event durably, deduplicate by event ID, acknowledge only after durable receipt, then process asynchronously.
7. For critical client status, supplement webhook processing with a server-side fetch of payment/order. Never mark an invoice paid based only on a client callback or screenshot.
8. Mark invoice paid and grant the purchased service only when payment is captured/confirmed under the configured policy. Keep authorisation, capture, settlement and refund as distinct states.

### Webhook handling
- Verify X-Razorpay-Signature against the exact raw payload and webhook secret.
- Deduplicate with x-razorpay-event-id; safely handle duplicate and out-of-order deliveries.
- Store event ID, type, payload hash, received time, signature result, processing state, retry count and error code. Minimise personal/payment data in logs.
- Use a durable inbox, asynchronous worker, dead-letter/manual-reconciliation queue.
- Configure separate Test and Live webhook endpoints/secrets.
- Monitor failed deliveries, event backlog and reconciliation drift.

### Secrets and environments
- Separate Test and Live credentials, webhook secrets and callback URLs.
- Keep secrets in backend secret management, never source code, Git, APK, web bundle, analytics, logs or client storage.
- Rotate credentials with a documented runbook; support revocation.
- Test mode only until security review, merchant onboarding, production configuration and explicit owner approval.

## 3. Finance Centre modules
1. **Financial Command Dashboard:** gross/net collections, refunds, gateway fees, taxes, expenses, operating profit, outstanding invoices, cash/bank snapshots and settlement-in-transit. Every KPI has definition, date range, currency and drill-down.
2. **Chart of Accounts & Ledger:** double-entry journal, accounts, journal lines, source references, period locks and reversals. Posted entries are immutable; corrections use reversal plus replacement.
3. **Revenue:** service/session revenue, memberships, packages, instalments, discounts and deferred revenue where appropriate.
4. **Expenses & Purchases:** categories, vendor, bill/receipt attachment, due date, payment method, approval and reimbursement.
5. **Invoices & Receipts:** sequential invoice numbering per legally configured series, customer details, line items, discounts, tax breakdown where applicable, credit notes, receipts and PDF export.
6. **Payment Operations:** attempts, authorised/captured/failed payments, partial payments if enabled, duplicate detection, chargebacks/disputes, refunds and payment links.
7. **Membership & Subscription:** Bronze/Silver/Gold/VIP plans, start/end dates, renewal, grace period, pause/cancel, failed renewal and entitlement history. Autopay requires separate consent and activation.
8. **Practitioner & Vendor Payouts:** payable balance, commission/fee split, approvals, payout batch, beneficiary verification, payout status, failed/reversed payout and reconciliation. No automatic payout until explicitly approved.
9. **Settlement & Reconciliation:** gateway settlement, bank statement import, gateway fee/tax deduction, unmatched transactions, settlement delays and manual resolution with audit trail.
10. **Tax & Compliance Exports:** configurable tax fields and reports based on business jurisdiction and registration. Do not hardcode tax advice; obtain qualified review before production tax invoices.
11. **Financial Forecasting:** scenario-based revenue, expense, cash-flow and capacity forecasts. Forecasts are labelled estimates and never posted to ledger.
12. **Financial AI Assistant:** read-only answers over authorised finance data; can draft invoices, refunds, payouts or journal proposals, but cannot execute without human approval.

## 4. Client payment experience
- View invoice, line items, due date, currency, refund/cancellation terms and amount due.
- Pay using payment methods offered by Razorpay Checkout for the merchant account.
- Show Pending / Processing / Paid / Failed / Refunded states with refresh/reconciliation path.
- Download receipt and invoice; view own payment history and membership status.
- Request cancellation/refund where policy allows; show request status.
- Never expose another client's transaction, practitioner-only notes or internal financial metrics.
- Never store card numbers, CVV, UPI PIN, banking passwords or raw payment credentials in ARYA.

## 5. Refunds, disputes and reversals
- Refund request records reason, original payment, refundable balance, policy check, initiator and approver.
- Support full and partial refunds only within gateway and business rules.
- Require maker-checker approval above owner-configured threshold; owner approval for payout/refund exceptions.
- Send refund request server-side; track gateway refund ID and webhook/API status. Do not label refunded until confirmed.
- Record chargebacks/disputes, evidence deadline, owner and resolution.
- Refunds and reversals create ledger entries; never delete original transaction.

## 6. Practitioner payouts and payment splitting
Initial release: internal payable/commission ledger with owner-approved manual payout recording and reconciliation. A later release may evaluate Razorpay Route / Linked Accounts for split settlements and transfers, subject to merchant eligibility, onboarding/KYC, product approval, commercial terms and legal/accounting review. Do not assume Route is automatically enabled. No money is transferred without explicit approval.

## 7. Core data model
- finance_accounts, finance_periods, journal_entries, journal_lines
- customers, service_prices, membership_plans, subscriptions, entitlements
- invoices, invoice_lines, credit_notes, receipts
- payment_attempts, gateway_orders, gateway_payments, gateway_events
- refund_requests, refunds, disputes
- expenses, vendors, practitioner_payables, payout_batches, payout_items
- settlements, bank_statement_imports, reconciliation_matches
- approval_requests, audit_events, tax_configurations

Required common fields: stable ID, workspace ID, currency, amount in minor units, created/updated timestamps, actor, source reference, status, version and audit metadata. Use foreign keys, unique constraints and transactional state transitions.

## 8. Proposed backend API surface
- POST /v1/finance/quotes
- POST /v1/finance/invoices
- GET /v1/finance/invoices/:id
- POST /v1/payments/razorpay/orders
- POST /v1/payments/razorpay/verify
- POST /v1/webhooks/razorpay
- GET /v1/payments/:id
- POST /v1/refunds/requests
- POST /v1/refunds/:id/approve
- POST /v1/refunds/:id/execute
- GET /v1/finance/dashboard
- POST /v1/finance/expenses
- POST /v1/finance/payouts/drafts
- POST /v1/finance/payouts/:id/approve
- POST /v1/finance/reconciliation/import
- POST /v1/finance/reconciliation/match
- GET /v1/finance/reports/*

All endpoints require authentication, workspace isolation, role/permission checks, input validation, rate limiting, audit events and idempotent business handling where appropriate. Never expose gateway secrets or privileged operations to clients.

## 9. Roles and approval matrix
- **Owner:** full visibility and configurable approval thresholds; sensitive operations require re-authentication.
- **Finance Admin:** invoices, ledger drafts, expense review and reconciliation; payouts/refunds only within delegated limits.
- **Practitioner:** own session revenue/payable summaries only; no global business finance.
- **Client:** own invoices, payments, receipts and refund requests only.
- **AI Assistant:** read-only analysis and draft proposals; no direct money movement or posting.

Separate maker and checker for refunds, payouts, write-offs, manual payment marking, journal posting and changes to bank/beneficiary details. Log actor, approver, reason, timestamp and before/after state.

## 10. Security, privacy and reliability
- TLS in transit; encryption at rest; managed secrets and key rotation.
- No card data storage; minimise payment personal data.
- Strong authentication, role-based access, workspace isolation and audit trail.
- Verify payment signatures server-side and webhook signatures on raw payload.
- Durable webhook inbox, duplicate suppression, out-of-order event handling and reconciliation.
- Use transaction boundaries and uniqueness constraints to prevent duplicate invoices, fulfilment, refunds or payouts.
- Backups, tested restore, monitoring, alerting and incident response.
- Payment data retention/deletion policy reviewed for applicable law and gateway terms.
- No production financial data until access control, encryption, backups and restore are independently tested.

## 11. Required test plan and Definition of Done
- Unit tests for money arithmetic, tax/discount rounding, ledger balancing and state transitions.
- Test mode: success, failure, cancellation, delayed callback, duplicate callback, invalid signature, wrong order mapping, webhook replay, duplicate/out-of-order events and gateway timeout.
- Refund: full/partial, duplicate request, rejected approval, delayed confirmation and reversal.
- Subscription: first authentication, renewal, failed charge, retry, pause, cancel, grace period and entitlement revocation.
- Payout: approval, beneficiary mismatch, failure, reversal and reconciliation.
- Security: secret leakage scan, unauthorised cross-client/workspace access, role bypass, webhook forgery, replay and rate-limit tests.
- Finance: ledger balances, invoice/receipt correctness, settlement/bank reconciliation and audit completeness.
- Accessibility and Bengali/English UI tests across Android tablet and web.
- Production readiness requires passing tests, reviewed legal/tax policy, Razorpay merchant approval, live webhook setup, owner sign-off and monitored rollout.

## 12. Delivery phases
1. Finance data model, chart of accounts, invoice/expense UI and ledger tests.
2. Razorpay Test Mode Orders + Checkout + server signature verification + webhook inbox.
3. Client payment history, receipts, refund request workflow and reconciliation.
4. Membership/subscriptions and entitlement lifecycle.
5. Practitioner payable ledger, approved payout workflow and Route eligibility evaluation.
6. Financial analytics, forecast and AI read-only assistant.
7. Security, tax/legal review, production certification and owner-approved Live Mode.

**No live payments, refunds, subscriptions, payouts, gateway credentials, production activation or deployment are enabled by this specification.**


---

# ARYA Finance Intelligence 2.0 — Advanced Expansion

**Product decision:** Include the complete 20-part advanced finance scope discussed with the owner. This section extends the original Finance & Payment Centre specification; it does not activate live financial operations.

## 13. Complete advanced capability catalogue

The following capabilities are in scope, delivered in phases and behind feature flags:

1. **AI Financial Command Centre:** real-time KPI definitions, gross/net collections, operating cash, bank snapshots, gateway settlement-in-transit, receivables, payables, refund exposure, tax liabilities, alerts and drill-down.
2. **Business Profitability Intelligence:** contribution margin and net profitability by service, practitioner, branch, membership, campaign and channel; include allocated costs and disclose allocation assumptions.
3. **Revenue Prediction Engine:** conservative, expected and growth scenarios for bookings, renewals, revenue, expense, capacity and cash; show data window, assumptions, confidence band and forecast error history.
4. **Smart Pricing Intelligence:** price/package/discount simulations, break-even and margin sensitivity; recommendations only, never automatic price changes.
5. **Client Financial Lifetime Intelligence:** authorised client-level invoice, purchase, membership, repeat-booking and refund history; restrict to own client record and legitimate operational purpose. Avoid opaque or discriminatory client scoring.
6. **Advanced Membership & Subscription Engine:** monthly/quarterly/annual plans, tier changes, pause, cancellation, grace periods, renewal consent, prepaid session entitlements, family/group plans, gift vouchers and non-transferable service credits. Stored-value wallets or transferable balances require separate legal/regulatory review.
7. **AI Expense Intelligence:** fixed/variable costs, category/vendor budgets, duplicate-document detection, unusual-spend alerts, reimbursements and evidence-linked expense drafts.
8. **Smart Collection & Recovery:** consent-aware reminders, payment links, instalments, partial payments, failed-payment workflows, ageing buckets, dispute handling and communication preferences.
9. **Global Finance & Multi-Currency:** ISO currency handling, FX rate provenance, realised/unrealised FX reporting where applicable, country/channel revenue and jurisdiction-specific invoice/tax configuration. International payments and settlement depend on merchant eligibility and applicable law.
10. **Financial Risk & Fraud Intelligence:** anomaly detection, duplicate attempts, unusual refund/payout patterns, chargeback signals, account-access alerts and explainable risk indicators. Alerts are not accusations or automatic account closures.
11. **Financial Digital Twin:** sandbox simulations for hiring, pricing, branch launches, marketing spend, service mix, capacity, demand and cash runway. Simulations never write to the live ledger or move money.
12. **Automated Reconciliation Intelligence:** match invoices, internal ledger, gateway payments, settlements and bank statements; confidence-scored suggestions, unmatched queue and human resolution.
13. **Accounting & Tax Intelligence:** double-entry books, P&L, balance sheet, cash-flow statement, configurable tax fields, GST/TDS-ready exports where applicable, credit/debit notes, accountant review and period close. Tax outputs are drafts until reviewed by a qualified professional.
14. **Financial Approval & Governance Centre:** configurable maker-checker rules, thresholds, re-authentication, delegation expiry, approval queue and immutable audit history.
15. **ARYA Financial Intelligence Assistant:** Bengali/English natural-language queries, source-linked calculations, explainable answers, forecast assumptions and draft-only invoice/refund/payout/journal proposals.
16. **Multi-Branch & Multi-Business Finance:** isolated workspaces, branch and business-unit ledgers, consolidated reporting, inter-branch allocation and explicit entity boundaries.
17. **Cash Reserve & Runway Monitor:** operating runway, reserve targets, committed liabilities, settlement delays, downside scenarios and cash-shortfall warnings.
18. **Budget & Target Planner:** annual/quarterly/monthly budgets, department and service targets, variance explanations and approved reforecast versions.
19. **Accountant & Auditor Workspace:** time-limited, read-only or narrowly scoped access, evidence packs, export logs, review comments and revocation.
20. **Financial Data Intelligence Vault:** encrypted invoice, receipt, statement, tax-document and report storage with metadata, retention policy, provenance and role-filtered search.

## 14. Additional frontier capabilities — “70-year-ahead” vision

The phrase “70-year-ahead” is a design ambition, not a claim that future technology exists today. Implement the following using current secure software, and label speculative capabilities clearly.

21. **Personal Finance Co-Pilot for the Owner:** a private owner-only cockpit that explains cash position, obligations, runway and trade-offs in plain Bengali/English. It may recommend actions but cannot initiate transfers or investments.
22. **Policy-as-Code Finance Guard:** owner-defined rules such as “no refund above ₹X without second approval”, “never pay an unverified beneficiary”, “do not allow a service booking to be fulfilled until captured payment or approved exception”. Rules are versioned, testable and fail closed.
23. **Event-Sourced Financial Memory:** append-only financial events, reproducible account balances, correction by reversal, and a clear timeline of who changed what and why. This is a source of truth, not an AI-generated memory.
24. **Explainable Money Graph:** connect invoice → order → payment → fee → settlement → bank entry → ledger journal → service entitlement. Every edge opens its source evidence and matching confidence.
25. **Continuous Close & Live Audit:** continuously detect missing evidence, unmatched transactions, unbalanced journals and period-close blockers; formal close still requires authorised review.
26. **Liquidity Early-Warning Radar:** estimate upcoming cash pressure from receivables, payroll, vendor commitments, refunds, subscriptions and settlement schedules; show leading indicators and uncertainty.
27. **Capacity-to-Cash Optimiser:** compare practitioner availability, service duration, booking conversion, cancellations and contribution margin to identify operational bottlenecks. It must not pressure practitioners or clients into unsafe workloads.
28. **Revenue Quality & Concentration Monitor:** reveal dependence on a small number of clients, services, channels or practitioners; show concentration risk without exposing records to unauthorised staff.
29. **Ethical Growth Simulator:** test campaigns and pricing using aggregate, consented data; prohibit sensitive-attribute targeting, manipulative urgency, hidden fees and exploitative recommendations.
30. **Contract & Obligation Calendar:** track rent, vendor contracts, renewals, tax deadlines, payroll and other commitments with source documents and reminders; dates must be verified, not invented by AI.
31. **Evidence-First Financial Answers:** every material answer links to ledger rows, invoices, gateway events or imported statements. If evidence is missing or stale, ARYA says so and refuses to fabricate a balance.
32. **Scenario Comparison Room:** compare saved simulations side by side, version assumptions, identify sensitivity drivers and export a decision memo. Scenarios remain separate from actuals.
33. **Resilience & Recovery Console:** backup health, restore drills, payment-webhook backlog, provider outage mode, reconciliation queue and recovery objectives. No system claims a backup is valid until restore tests pass.
34. **Privacy-Preserving Analytics:** aggregate reporting with strict workspace and role boundaries; optional de-identification and minimum cohort thresholds before showing small-group statistics.
35. **Adaptive Interface Layer:** context-aware dashboard layouts, accessible Bengali voice queries, keyboard/screen-reader support and user-controlled density. No biometric or emotion inference by default.
36. **Multi-Agent Finance Council:** specialised agents for accounting, reconciliation, forecasting, risk, compliance checklist and business analysis. Each agent has narrow permissions; agents cross-check each other and return a cited proposal, not an autonomous financial action.
37. **Financial Decision Journal:** record the owner's approved decision, rationale, data snapshot, alternatives and later outcome to improve future planning without rewriting historical facts.
38. **Counterfactual Review:** after a campaign or pricing change, compare actual outcome with the pre-recorded baseline and assumptions; distinguish correlation from causation.
39. **Vendor & Practitioner Settlement Portal:** each authorised payee sees only their own statements, approved payable items, dispute requests and payout status; beneficiary changes require strong verification and owner approval.
40. **Interoperability Gateway:** documented, permission-scoped APIs and export adapters for accounting systems, banks and approved providers. Every connector has a data map, consent/authority, rate limits, audit trail and revocation path.
41. **Resilient Offline Draft Mode:** allow authorised staff to prepare drafts offline, clearly mark them unsynced, prevent duplicate submission with idempotency keys, and require server confirmation before treating any payment as received.
42. **Quantum-Readiness Crypto Governance:** maintain an inventory of cryptographic dependencies and a migration plan for standards-based post-quantum algorithms when mature, supported and approved. Do not invent or deploy home-grown cryptography.
43. **Digital Financial Twin of the Business:** a continuously refreshed, read-only model of services, capacity, commitments, cash and unit economics. Clearly separate measured facts, estimated variables and simulated futures.
44. **Owner-Controlled Automation Studio:** create scheduled reports and conditional alerts (for example, alert when settlement is delayed beyond a configured threshold). Financial actions remain approval-gated; automation cannot bypass policy.
45. **Transparent AI Confidence & Disagreement View:** show when accounting, forecast and reconciliation agents disagree, identify missing data and require human resolution for material discrepancies.

## 15. Interface vision

- **Finance Universe:** a navigable visual map of cash, receivables, payables, services, branches and settlements. Visual connections must correspond to real source records.
- **Time-Flow View:** timeline of actual transactions, upcoming obligations and forecast scenarios, visually differentiated so estimates cannot be mistaken for actuals.
- **Command Conversation:** owner asks a finance question by text or voice in Bengali/English; ARYA responds with a concise answer, calculation, source trail and proposed next step.
- **Focus Modes:** Owner, Finance, Accountant, Practitioner and Client each receive a different permission-filtered interface.
- **Accessibility:** user-controlled motion, high contrast, scalable text, keyboard navigation, screen-reader labels and clear non-colour status cues.

## 16. New governance and safety invariants

- Actuals, forecasts, simulations and AI-generated suggestions must always be visibly distinct.
- Financial balances are calculated from authoritative ledger/payment records, never guessed by a language model.
- Use integer minor units, explicit currency, deterministic rounding rules and tested exchange-rate provenance.
- Posted journal entries are immutable; correct through linked reversal/replacement.
- Every consequential action uses server-side authorisation, idempotency, approval policy and audit event.
- No AI agent, automation, scheduled task or plugin may bypass approval, role permissions, merchant policy or owner-defined limits.
- No live transfer, payout, refund, write-off, bank-detail change or production gateway activation without explicit authorised approval.
- Client, practitioner, accountant, branch and business workspaces remain isolated. Least privilege and revocable access apply everywhere.
- Never store card number, CVV, UPI PIN, banking password or raw credentials.
- Sensitive financial documents are encrypted, access-logged and governed by retention/deletion policy.
- Forecasts and risk signals are decision support, not guarantees. Explain assumptions and data freshness.
- Use feature flags and staged releases. A feature marked DESIGN_ONLY or SIMULATION_ONLY must not appear as a live capability.

## 17. Delivery and status taxonomy

Each capability must carry one of these statuses in the product registry:
- **DESIGN_ONLY:** documented, not implemented.
- **PROTOTYPE:** demonstrable UI with mock/sample data only.
- **IMPLEMENTED_UNVERIFIED:** code exists but validation is incomplete.
- **TESTED:** automated and relevant integration tests pass in the declared environment.
- **PILOT:** explicitly approved limited real-world rollout.
- **PRODUCTION:** security, operational, legal/tax and owner approval complete.
- **BLOCKED:** dependency, policy, provider or verification gap prevents safe release.

Recommended delivery sequence:
A. Foundation: ledger, money types, account model, event log, roles, audit, policy engine and test harness.
B. Core commerce: invoice, expense, Razorpay Test Mode, webhook inbox, payment state machine and reconciliation.
C. Membership & payouts: consent, entitlements, refunds, practitioner payable and approval workflows.
D. Intelligence: profitability, budgets, cash runway, forecast, evidence graph and read-only assistant.
E. Frontier layer: digital twin, scenario room, multi-agent council, automation studio, adaptive interface and interoperability.
F. Production readiness: penetration/security review, restore drill, accounting/tax review, merchant approval, monitoring and explicit owner sign-off.

**Current implementation boundary:** this is an expanded development specification. It does not mean these features have been coded, tested, deployed or enabled. Razorpay remains Test Mode until merchant setup, secure backend integration, verification and explicit owner approval are complete.
