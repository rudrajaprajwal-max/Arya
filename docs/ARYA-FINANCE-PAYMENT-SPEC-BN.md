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
