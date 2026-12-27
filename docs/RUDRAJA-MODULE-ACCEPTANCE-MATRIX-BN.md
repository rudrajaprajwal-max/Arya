# RUDRAJA — সাতটি মূল মডিউলের বাস্তবায়ন ও যাচাই ম্যাট্রিক্স

**Branch:** `feature/arya-life-journey-nexus-v1`  
**Baseline reviewed:** `63381157097c11afeece51f86ed762b4b945872c`  
**নীতি:** source code, automated tests, independent reference comparison এবং বাস্তব device QA—চারটি আলাদা প্রমাণ। একটি সফল unit-test suite-কে পূর্ণাঙ্গ বা practitioner-verified engine বলা যাবে না।

## 1. Astrology — KP, Vedic, Parashari ও Jaimini

| উপবিভাগ | বর্তমান প্রমাণ | অবস্থা | পরবর্তী acceptance gate |
|---|---|---|---|
| Birth chart / ephemeris | Swiss Ephemeris-ভিত্তিক chart engine-এর source ও tests আছে | IN PROGRESS | Independent golden vectors; timezone/DST; coordinates; ayanamsha; node mode |
| KP | supplied longitude থেকে star/sub/sub-sub lord এবং supplied cusp থেকে KP derivation আছে | IN PROGRESS | Placidus cusp golden vectors; ruling planets; significator chain; KP practitioner review |
| Vedic | sign, Nakshatra, D9 ও D10 derivation এবং whole-sign workflow আছে | IN PROGRESS | Lahiri/অন্যান্য ayanamsha reference checks; varga edge cases; divisional-chart review |
| Parashari | graha drishti foundation ও tests আছে | IN PROGRESS | Yoga, bala, house/lord rules ও authoritative test vectors |
| Jaimini | rashi drishti ও 7/8 chara-karaka scheme foundation ও tests আছে | IN PROGRESS | Karaka tie rules, arudha/upapada ও reference validation |

**সীমা:** longitude-ভিত্তিক derivation endpoint নিজে planetary ephemeris বা Placidus cusp গণনা করে না। Birth-chart engine-এ সেই input calculation আলাদাভাবে প্রমাণ করতে হবে।

## 2. Calculation — জন্মছক, Vimshottari, Nakshatra, prediction

- জন্মছক: source/test foundation আছে; independent reference match বাকি।
- Vimshottari: supplied sidereal Moon longitude থেকে birth balance ও multi-level periods হিসাবের tests আছে; year convention, boundary এবং external reference verification বাকি।
- Nakshatra: 27 Nakshatra ও Pada derivation আছে; boundary/longitude test coverage আছে; independent cross-check বাকি।
- Prediction: supplied significators ও topic house rules থেকে interpretation layer আছে; prediction-কে deterministic fact বা guaranteed event হিসেবে দেখানো যাবে না। Rules, source provenance এবং practitioner review দরকার।

## 3. Numerology — Pythagorean, Chaldean ও অন্যান্য

| পদ্ধতি | বর্তমান প্রমাণ | অবস্থা |
|---|---|---|
| Pythagorean | Latin letter mapping ও DOB calculation | IN PROGRESS |
| Chaldean | Latin letter mapping ও compound total transparency | IN PROGRESS |
| Indian Ank Jyotish | Mulank/Bhagyank/name mapping foundation | IN PROGRESS |
| Lo Shu | traditional grid/date digit count | IN PROGRESS |
| Hebrew Gematria | standard Hebrew letter values | IN PROGRESS |

বাংলা নামকে স্বয়ংক্রিয়ভাবে transliterate করা হবে না। Transliteration convention ও ব্যবহারকারীর নিশ্চিত করা spelling ছাড়া name-number result তৈরি করা যাবে না। অন্যান্য পদ্ধতির প্রতিটি rule-set আলাদা version ও provenance-সহ যোগ হবে।

## 4. Pranic Healing — workflow ও client management

Healing specification-এ Pranic Healing session worksheet, preparation, intention, observation, cleansing/energising/stabilising, closure, grounding, client reflection এবং protocol/source version সংরক্ষণের scope আছে। এটি specification; পূর্ণাঙ্গ production workflow প্রমাণ নয়।

**Acceptance gate:** consent, practitioner scope, client profile, session lifecycle, private notes/client-shared report separation, audit trail, data minimisation এবং safety/referral language। Reiki workflow স্বয়ংক্রিয়ভাবে যোগ করা যাবে না।

## 5. Finance — income, expense, payment ও business tracking

Finance specification-এ operator/client space separation, integer minor units (INR paise), invoices, collections, refunds, reconciliation এবং Razorpay server-side boundary নির্ধারিত। এটি live payment integration-এর প্রমাণ নয়।

**Acceptance gate:** local ledger consistency, immutable transaction identifiers, invoice/receipt tests, refund and reconciliation tests, approval flow। Razorpay test/live credentials backend-only; production payment activation-এর আগে explicit approval ও server security review আবশ্যক।

## 6. Reports — বাংলা ও ইংরেজি যাচাইকৃত PDF

Android PDF export source-এ report sections ও language catalogue আছে। Language selector বা editable report text নিজে automatic translation কিংবা verified calculation প্রমাণ করে না।

**Acceptance gate:** Bengali/English glyph shaping, embedded fonts, pagination, table layout, copy/search, correct chart-data provenance, source/method/limitations, export/reopen tests। PDF-এর cover-এ user-supplied original RUDRAJA logo artwork অপরিবর্তিত থাকবে।

## 7. Security — PIN, local data protection ও backup

বর্তমান source/status অনুযায়ী six-digit PIN, salted PBKDF2, retry lockout এবং AES-GCM backup/restore foundation আছে। Live SQLite database SQLCipher-এ encrypted নয়—তাই production-sensitive client data ব্যবহার নিষিদ্ধ থাকবে যতক্ষণ না encryption ও key lifecycle সম্পূর্ণ হয়।

**Acceptance gate:** database-at-rest encryption, Android Keystore key lifecycle, PIN reset/recovery, backup authentication/integrity, atomic restore, rollback/tamper tests, access control, audit logging এবং independent security review।

## Shared delivery gates

1. Unit tests ও negative/edge-case tests।
2. Independent golden vectors / practitioner review যেখানে প্রযোজ্য।
3. Backend + Android CI build।
4. Emulator smoke এবং screenshot inspection।
5. বাস্তব tablet QA: portrait/landscape, Bengali/English, supported Android versions।
6. Security/privacy review।
7. তারপরই DONE; অন্যথায় IN PROGRESS বা PENDING।

**Local-first:** cloud/server provisioning, live payment, external integrations এবং নতুন consequential capability—প্রতিটির আগে explicit approval লাগবে।
