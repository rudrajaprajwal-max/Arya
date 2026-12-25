# ARYA Client CRM & Finance — Product Specification

## Client profile
- Full name and contact information
- Date of birth, birth time, birth place
- First contact / first visit date
- Notes and client history

## Appointment record
- Linked client ID (current MVP stores client name; relational linking is a next-step migration)
- Appointment date and time
- Session fee
- Remedies / recommendations / work performed
- Next appointment date and time
- Notes and follow-up status

## Finance records
- Income and expense ledger with date, category, amount and notes
- Loan register: lender, principal, agreed profit/interest, due date, paid-to-date, outstanding amount
- Future improvements: partial repayment ledger, receipt attachment, monthly reports, cashflow charts, export

## Safety and data handling
Client birth data and financial details are sensitive business records. Production release must include local encryption backed by Android Keystore, app lock, encrypted backup, access audit, export/delete controls, explicit cloud-sync consent and secure server authentication. Never expose an OpenAI API key in the APK. AI features must not access or transmit client/financial records without an explicit user-approved action.

## Self-development boundary
AI may draft code, create a module branch, run tests and propose an update. Installation requires a verified signed package and user approval. It must not disable security, alter permissions, or deploy its own changes silently.
