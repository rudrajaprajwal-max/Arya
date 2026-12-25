# ARYA AI — Development Roadmap (বাংলা)

## নীতি
- সব কাজ feature branch-এ হবে; `main` সরাসরি পরিবর্তন করা হবে না।
- প্রতিটি ধাপে source review, build এবং test evidence রাখা হবে।
- কোনো ধাপ merge/activate করার আগে মালিকের অনুমোদন নিতে হবে।
- OpenAI API key শুধু trusted backend environment variable-এ থাকবে; Android APK বা Git-এ নয়।
- AI নিজে নিজে code rewrite, deploy বা install করবে না। প্রস্তাব → isolated build/test → মানব অনুমোদন → release এই flow বাধ্যতামূলক।

## বর্তমান ভিত্তি (source review)
- Android: Kotlin + Jetpack Compose, local SQLite.
- বিদ্যমান UI: Overview, Chat, Clients, Appointments, Finance.
- PIN gate: salted PBKDF2 hash in private SharedPreferences.
- Backend: Node/Express scaffold; OpenAI key server environment থেকে পড়ে।
- ReminderReceiver আছে, কিন্তু পূর্ণ reminder scheduling/management যাচাই ও সম্পূর্ণ করা বাকি।
- বর্তমান SQLite database encryption নয়; production client data ব্যবহারের আগে encrypted storage ও encrypted backup দরকার।

## ধাপ 1 — Foundation & Dashboard
- Navigation ও module structure স্থিতিশীল করা।
- Dashboard-এ client, appointment, income, expense, outstanding loan এবং pending task summary।
- Empty state, input validation এবং error states।
- Build workflow সফল হওয়া বাধ্যতামূলক।

## ধাপ 2 — CRM
- Client create, view, edit, archive; duplicate/invalid input handling।
- Client detail ও appointment/payment history।
- Search ও basic filters।

## ধাপ 3 — Appointment & Reminder
- Appointment status: planned, completed, cancelled, no-show.
- Follow-up date/time এবং notification scheduling।
- Notification permission handling ও rescheduling after reboot যাচাই।

## ধাপ 4 — Finance
- Income/expense CRUD, categories, date filters, monthly summaries।
- Loan ledger: principal, agreed charge, paid amount, outstanding balance; user-entered values only।
- Export/backup safeguards; হিসাবের audit trail।

## ধাপ 5 — Tasks
- Task create/edit/complete, due date, priority এবং reminders।
- Dashboard-এ pending/overdue summary।

## ধাপ 6 — Security & Memory
- Database encryption migration plan, encrypted export/backup, restore verification।
- PIN lock lifecycle ও app background relock।
- Permission-based memory; user review/delete controls।
- Security testing ছাড়া real sensitive client data নয়।

## ধাপ 7 — AI & Voice
- Backend API error handling, timeout/retry policy, rate limits ও safe logging।
- API key কখনো client-side নয়।
- Bengali/English chat, then opt-in voice feature.
- Billing/credit unavailable থাকলে local modules সম্পূর্ণ কাজ করবে।

## ধাপ 8 — Release
- CI build, automated checks, signed release keystore, versioning।
- Regression tests, install/upgrade tests ও owner approval।

## Acceptance checklist for every phase
1. Scope documented.
2. No secrets committed.
3. Existing data schema migration considered.
4. Build/test result recorded.
5. Changes reviewed on a pull request.
6. Owner approval before merge/activation.
