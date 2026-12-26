# ARYA / RUDRAJA প্রকল্পের বর্তমান অবস্থা

শেষ পর্যালোচনা: ২৬ ডিসেম্বর ২০২৬
মূল কাজের branch: `feature/arya-life-journey-nexus-v1`
Repository: https://github.com/rudrajaprajwal-max/Arya

এই নথি নতুন ChatGPT conversation শুরু হলেও প্রকল্পের অগ্রগতি, সিদ্ধান্ত ও বাকি কাজ দ্রুত পুনরুদ্ধারের জন্য রাখা হয়েছে। GitHub source ও CI result-ই চূড়ান্ত প্রমাণ; কোনো কাজকে tested/production-ready বলা যাবে না যতক্ষণ না তার build, test ও device validation সফল হয়।

## ১. Merge হওয়া কাজ

### PR #3 — KP, Vedic ও Pranic Healing knowledge foundation
- KP ও Vedic পদ্ধতির আলাদা specification ও assistant guardrails।
- Swiss Ephemeris-ভিত্তিক birth-chart engine এবং KP/Vedic derivation, Vimshottari ও prediction foundation।
- সতর্কতা: এটি সম্পূর্ণ expert-verified astrology system নয়; independent golden vectors ও practitioner review বাকি।

### PR #4 — Advanced AI Brain v1
- Bengali/English multi-turn backend API: `POST /v1/brain/chat`।
- Approval-gated module registry।
- Numerology profiles: Pythagorean, Chaldean, Indian Ank Jyotish, Lo Shu, Hebrew Gematria।
- Parashari/Jaimini foundation, Indian 22-language report catalogue এবং local PDF report authoring/export।
- সতর্কতা: ভাষা selector মানেই automatic translation নয়। PDF font embedding, complex-script shaping, Urdu RTL ও device QA বাকি। Astrology/numerology rules independent verification বাকি।

## ২. Android app-এ ইতিমধ্যে থাকা foundation

- Local SQLite client, appointments, finance/loans ও journey-session data foundations।
- ৬-সংখ্যার PIN setup/verification; salted PBKDF2 hash।
- Privacy acknowledgement এবং Security Backup Centre-এ AES-GCM encrypted backup/restore implementation।
- Backup/restore ও security flows-এর independent security review এবং device testing বাকি।
- Health & Wellness, Journey Nexus, Healing Matrix, Knowledge Nexus, Future Simulator এবং Command Centre-এর কিছু UI/workflow foundation আছে; সব production service নয়।
- Database এখনও live অবস্থায় SQLCipher-এ encrypted নয়। তাই real sensitive client, medical, psychology বা payment data ব্যবহার করা যাবে না।

## ৩. এই কাজের session-এ নতুন commit

- `c85b22bc5c777c66501b9a0691d9c613f4a349f9`: app foreground ছাড়লে PIN lock।
- `8e1dcd6d0fde1ec94a738177ce32f9f5cfa74f7c`: PIN retry count ও ৩০-সেকেন্ড lockout restart-এর পরও বজায় রাখা।
- `14cc910bf291cb15d8512c04e63ffc372754925a`: Android chat-কে `/v1/brain/chat`-এ যুক্ত; Auto/Bengali/English নির্বাচন; সর্বোচ্চ ২০টি conversation message পাঠানো।
- `fe78460bcc83b5b63a9485368c6feeba0b8009ca`: AI Brain-এ KP/Vedic system separation ও numerology guardrails বাড়ানো।
- `a510278298b0aba3aa3210de26423c392ebd2bdc`: astrology/numerology guardrails-এর test assertion।
- `b92efff82391e7a09c67836a22add95dd195147f`: current feature branch-এ backend + Android CI trigger অন্তর্ভুক্ত।
- `d9fe3de58b4f81e18f4cc5b8442bef1386a4f3b4`: এই project status/continuity handoff নথি তৈরি।
- `d327873e955298af2442805c44abe238f1ab1d74`: README-তে বর্তমান AI connection ও security সীমাবদ্ধতার সঠিক বিবরণ।
- `847b42192dd4ae66e212e03002909d6ddd1913f0`: সর্বশেষ status update-এর আগের feature branch head; CI run-গুলো এই commit-এ সফল হয়েছে।

Chat UI-এর history বর্তমানে screen memory-তে থাকে; app restart হলে history restore হয় না। Persistent chat history করার আগে database encryption ও retention/consent policy দরকার।

## ৪. CI / APK যাচাই — ২৬ ডিসেম্বর ২০২৬

সর্বশেষ feature commit `847b42192dd4ae66e212e03002909d6ddd1913f0`-এর জন্য GitHub Actions থেকে:
- ARYA CI run #22: **success**। Backend unit tests এবং Android debug APK build—দুই job-ই successful।
- Astrology engine tests run #100: **success**।
- Build RUDRAJA Android APK run #109: **success**; `gradle --no-daemon :app:assembleDebug` এবং artifact upload ধাপ সফল।
- APK artifact: `RUDRAJA-debug-apk`, ZIP 16,560,021 bytes; artifact ID `17892216251`; expiry ২৬ মার্চ ২০২৭। ZIP থেকে `app-debug.apk` (17,041,505 bytes) extract করা হয়েছে এবং ফাইলটি Android APK হিসেবে শনাক্ত হয়েছে। SHA-256: `4f3571eb3ac9fbb6b5903b657c5ed4961062faeb4d69f5ca778dc8fa2ba1aba5`।
- Run links:
  - https://github.com/rudrajaprajwal-max/Arya/actions/runs/51897121661
  - https://github.com/rudrajaprajwal-max/Arya/actions/runs/51897126362
  - https://github.com/rudrajaprajwal-max/Arya/actions/runs/51897126389

এই CI ফলাফল source tests ও debug build সফল হওয়া প্রমাণ করে; APK বাস্তব tablet-এ install/run, Bengali UI, live backend connectivity, security penetration বা production readiness প্রমাণ করে না।

## ৫. Open draft PR

- PR #8 — Local-first multi-service Android app foundation।
- PR #7 — Cosmic Command Centre UI।
- PR #6 — ARYA Operator + Client Space architecture/plan।
- PR #5 — Client Intelligence/CRM architecture ও SQLite schema draft।
- PR #2 — Dashboard/APK workflow।
- PR #1 — Phased roadmap।

PR #5–#8 draft অবস্থায়। Review, dependency order, tests ও explicit approval ছাড়া merge করা যাবে না।

## ৬. পরবর্তী কাজ — অগ্রাধিকারের ক্রম

1. Extracted debug APK বাস্তব Android tablet-এ install/launch পরীক্ষা; portrait/landscape ও Bengali/English UI smoke test।
2. Android chat-এর live endpoint availability, Bengali/English response, multi-turn context, ২০-message trimming ও error handling পরীক্ষা।
3. Astrology engine-এর Swiss Ephemeris golden vectors, timezone/DST, ayanamsha, Placidus cusps, D1/D9/D10 এবং KP/Vedic পৃথকভাবে independent reference comparison।
4. Numerology profile-গুলোর edge cases, name/script conventions ও independent practitioner review।
5. PDF export-এ Bengali/English এবং বাকি ভারতীয় script-গুলোর glyph shaping, font fallback/embedding, pagination ও RTL পরীক্ষা; automatic translation আলাদা feature।
6. Live SQLite database encryption, secure key management, PIN/biometric lifecycle, backup/restore atomicity, consent, access control ও audit log security review।
7. CRM Client 360, lead pipeline, appointment/session workflows, finance ledger/invoices এবং reports-কে বাস্তব local data model-এ সম্পূর্ণ করা।
8. Tablet portrait/landscape, বিভিন্ন resolution/aspect ratio, Bengali/English typography ও Android versions-এ emulator এবং real-device QA।
9. Voice assistant (deep male Bengali/English), reminders, client portal/web experience ও integrations — security gate ও user approval-এর পরে।
10. সব QA pass হলে signed release APK তৈরি ও installation guide দেওয়া।

## ৭. স্থায়ী product rules

- Tablet-first responsive Android; phone compatibility যতটা সম্ভব বজায় রাখতে হবে।
- Bengali ও English প্রধান ভাষা।
- KP, Vedic, Jaimini, Numerology এবং Pranic Healing workflow-এ পদ্ধতি ও সীমাবদ্ধতা স্পষ্ট রাখতে হবে।
- নতুন module, account connection, cloud deployment, payment, outbound message বা consequential action-এর আগে user approval নিতে হবে।
- এই পর্যায়ের app local-first; cloud/server provisioning বা external integration নীরবে activate করা যাবে না।
- API key কখনো Android APK বা Git repository-তে রাখা যাবে না।
- Build/test/device QA ছাড়া production-ready, complete বা verified বলা যাবে না।


## ৮. Cosmic Luxury Design Surface — নতুন UI increment

২৬ ডিসেম্বর ২০২৬-এ একই design language বজায় রেখে নতুন screen increment যোগ করা হয়েছে:
- Shared design tokens/components: Navy `#0B1220`, Champagne Gold, Teal, glass-effect panels, consistent typography and spacing.
- Adaptive navigation: tablet landscape-এ persistent left sidebar; compact/portrait layout-এ hamburger-triggered navigation drawer।
- App navigation-এ Command Centre, AI, Practice Desk, Client Intelligence, Leads, Astrology, Journey Nexus, Appointments, Session Studio, Finance, Simulation, Analytics, Automation Centre, Vault এবং Security Centre entry point।
- Leads workspace: local SQLite `leads` table (database version 7 migration), lead create/list এবং source/status fields।
- Analytics workspace: local client/lead/appointment counts, transaction income/expense, estimated loan balance; external analytics connected নয়।
- Automation Centre: approval-request UI only; কোনো schedule, outbound message বা external action execute করে না।
- Splash/PIN gate আগের security flow-তে রয়েছে; Vault/Security entry point বিদ্যমান backup/security workspace-এ যায়।

সতর্কতা: এই increment source-level implementation; GitHub Actions-এর নতুন build/test ফলাফল এবং বাস্তব tablet/phone portrait/landscape QA সম্পন্ন না হওয়া পর্যন্ত design surface-কে fully verified বলা যাবে না। Existing screen content-গুলোর কিছু workflow এখনও prototype/foundation স্তরে; Client Space Web UI-ও এখনও তৈরি হয়নি।


### নতুন ডিজাইন বিল্ড ভেরিফিকেশন — ২৬ ডিসেম্বর ২০২৬
- Commit: `2a94d5320ab82a6f2ee67700b1ca3cc286255b28`
- ARYA CI: backend unit tests এবং Android debug APK build — সফল।
- Standalone Android APK workflow: সফল।
- Artifact: `RUDRAJA-debug-apk`, 16,600,892 bytes (ZIP); APK extracted size 17,074,273 bytes।
- APK SHA-256: `566332a14104fdb99801b9d477bb81d8f51cf12db9c510c0243b28d3d5f3d495`
- এটি debug build; বাস্তব Android tablet/phone install, portrait/landscape, Bengali/English এবং navigation smoke test এখনও করা হয়নি।


## ৯. KP পাঁচ-উৎস Verification Framework — ২৬ ডিসেম্বর ২০২৬
- ব্যবহারকারীর নির্দেশে পাঁচটি উৎস একসঙ্গে নির্ধারিত: TARA (primary KP chart comparison), Swiss Ephemeris (independent mathematical engine), published KP Four-Step Theory (rule reference), KP Workbench (secondary comparison), Practitioner Review (final acceptance gate)।
- বিস্তারিত protocol: `docs/KP-REFERENCE-VERIFICATION-FRAMEWORK-BN.md`।
- গুরুত্বপূর্ণ পার্থক্য: বর্তমান `deriveKPSignificators` house-based four-level method; published Four-Step Theory planet → star lord → sub lord → star lord of sub lord chain। এগুলো পৃথক method/profile হিসেবে রাখতে হবে।
- TARA-র public page significator calculation করে না; তাই TARA-কে planetary longitude, 12 Placidus cusps এবং star/sub lord comparison-এ ব্যবহার করতে হবে। KP Workbench-এ তার advertised KP New ayanamsa আলাদাভাবে record করতে হবে।
- পাঁচ-উৎস framework নথিভুক্ত হয়েছে; কোনো live reference chart comparison বা practitioner sign-off এখনও সম্পন্ন হয়নি। Final VERIFIED status PENDING।


## ১০. Swiss Ephemeris / KP node profile audit — ২৬ ডিসেম্বর ২০২৬
- `birth-chart-engine.mjs`-এ Swiss Ephemeris calculation path এবং KP Placidus cusp path source-audit করা হয়েছে।
- TARA-এর ঘোষিত true-node chart profile-এর সঙ্গে তুলনার জন্য KP default node mode `true` করা হয়েছে; Vedic default `mean` অপরিবর্তিত এবং explicit `nodeMode` override সমর্থিত।
- `birth-chart-engine.test.mjs`-এ KP true-node default, explicit mean-node override এবং Vedic mean-node default-এর test যোগ করা হয়েছে।
- `.github/workflows/astrology-engine.yml`-এ active branch `feature/arya-life-journey-nexus-v1`-এ push trigger যোগ করা হয়েছে।
- CI run #131–#133 queued; ফলাফল আসা পর্যন্ত এই পরিবর্তনগুলোকে CI-passed বলা যাবে না।
- এই পরিবর্তন TARA-এর সঙ্গে পূর্ণ Golden Chart comparison নয়। Swiss Ephemeris version, ayanamsa, node mode, timezone/UTC, coordinates ও Placidus cusps-এর independent reference evidence এখনও সংগ্রহ ও তুলনা করতে হবে।


## ১১. Published KP Planet-chain Four-Step Theory — ২৬ ডিসেম্বর ২০২৬
- `deriveKPFourStepTheory` নামে পৃথক engine function যোগ করা হয়েছে। এটি আগের house-centric `deriveKPSignificators` থেকে আলাদা।
- চার ধাপের chain: Planet → Star Lord → Sub Lord → Star Lord of Sub Lord।
- Published rule অনুযায়ী Step 1/3-এ own-star ও star-tenancy rule; Step 2/4-এ Star Lord-এর residence এবং empty owned houses-এর principal significance প্রয়োগ করা হয়েছে। একই house একাধিক পথে principal হলে principal classification অগ্রাধিকার পায়।
- KP birth-chart response-এ এখন `kp.publishedFourStepTheory` নামে এই পৃথক ফলাফল প্রকাশ করার integration যোগ করা হয়েছে।
- `astrology-engine.test.mjs`-এ chain, step order, principal/secondary classification, পৃথক method এবং invalid/missing input-এর test যোগ করা হয়েছে। `birth-chart-engine.test.mjs`-এ KP birth-chart integration test যোগ হয়েছে।
- Rahu/Ketu representation, conjunction agent এবং aspect rules এখনও সক্রিয় নয়; output-এ policy `NOT_APPLIED` হিসেবে স্পষ্ট রাখা হয়েছে। Practitioner-selected policy ও review ছাড়া এগুলো অনুমান করে চালু হবে না।
- Latest implementation commit: `be2d73a00ad91c7c152c9a2be94056c774cb0260`। Astrology engine tests run #143 সফল: 76/76 tests passed, 0 failed। ARYA CI run #148-এ backend tests সফল; Android debug APK build তখনও চলমান ছিল। Earlier failures থেকে syntax, chain-closure fixture এবং empty-house key normalization issue শনাক্ত করে সংশোধন করা হয়েছে।
- এই implementation published theory-এর house-strength rules-এর software translation; এটি এখনও TARA/KP Workbench reference chart comparison বা practitioner-approved production prediction নয়।


## ১২. KP Four-Step Node ও Conjunction Policy — ২৬ ডিসেম্বর ২০২৬
- Published source audit: AstroSage/Sunil Gondhalekar Four-Step page অনুযায়ী Rahu/Ketu-র ক্ষেত্রেও একই চার-ধাপের নিয়ম প্রযোজ্য; পাশাপাশি তারা অবস্থানরত রাশির অধিপতির প্রতিনিধি হিসেবে কাজ করে। একই পৃষ্ঠায় conjunction agent-এর জন্য 3.33° উল্লেখ আছে, যা 3°20′-এর সমান।
- `deriveKPFourStepTheory`-তে আলাদা selectable policy যোগ হয়েছে:
  - Node: `none` (default/off), `sign_lord_agent` (node-এর নিজস্ব chain-এর পাশাপাশি sign lord agent)।
  - Conjunction: `none` (default/off), `within_3deg20` (inclusive 3°20′ angular separation; 0°/360° wrap সমর্থিত)।
- প্রতিটি step-এ মূল chain agent এবং `associatedAgents` আলাদা output হয়; primary/secondary house strengths merge ও deduplicate হয়। অজানা policy ID reject করা হয়।
- KP birth-chart API-তে `kpNodePolicy` এবং `kpConjunctionPolicy` input দিয়ে policy নির্বাচন করা যায়। Default দুটিই off; output-এ `practitionerApproval: PENDING` থাকে।
- Automated tests: node sign-lord agent on/off, 3°20′ exact boundary, orb-এর বাইরে, 0°/360° wrap, invalid policy এবং birth-chart integration।
- Reference: https://kpastrology.astrosage.com/kp-learning-home/related-systems/four-step-theory (Four Step Theory, lines 46, 63)। TARA significator engine দেয় না; KP Workbench house-based four-level output দেয়, তাই এই দুই উৎসকে published planet-chain policy-এর সরাসরি authority হিসেবে ব্যবহার করা হবে না।
- Commit `19942f3f4e6d6ea6b1923d592ffc17b1c090864b`-এর test run queued ছিল; CI pass না হওয়া পর্যন্ত এই policy-কে tested বলা হবে না। Node/conjunction policy এখনও practitioner-approved নয়।


## ১৩. Golden Chart comparison harness ও policy CI — ২৬ ডিসেম্বর ২০২৬
- `kp-reference-comparison.mjs` তৈরি: একই schema-তে local chart বনাম TARA / Swiss Ephemeris / KP Workbench snapshot তুলনা করে। Planetary longitude, 12 cusp longitude, Star/Sub/Sub-Sub Lords, missing fields এবং profile mismatch আলাদা দেখায়।
- Longitude delta shortest angular path ধরে arcseconds-এ গণনা হয়; 0°/360° wrap সমর্থিত। Tolerance caller-কে explicit দিতে হয়; comparator নিজে কোনো source-specific tolerance অনুমান করে না।
- Golden Chart capture guide: `docs/KP-GOLDEN-CHART-CAPTURE-TEMPLATE-BN.md`। কোনো external source snapshot এখনও repository-তে নেই; তাই বাস্তব TARA/KP Workbench comparison এখনও PENDING।
- Policy code-সহ Astrology engine tests run #147 সফল। ARYA CI run #155-এ Backend Unit Tests এবং Android Debug APK Build উভয়ই সফল।
- Golden comparator-এর test suite যোগ হয়েছে; পরবর্তী run #157–#159 তখনও in progress/queued ছিল। নতুন comparator suite সফল না হওয়া পর্যন্ত তার test pass দাবি করা হবে না।
- Practitioner Review, লিখিত node/conjunction policy selection এবং final acceptance এখনও PENDING।

## ১৪. KP Reference Comparator সম্প্রসারণ ও review gate — ২৬ ডিসেম্বর ২০২৬
- `kp-reference-comparison.mjs` এখন planet/cusp longitude, Star/Sub/Sub-Sub Lords এবং profile metadata তুলনা করে। একই shortest-angle difference arcseconds-এ দেয় এবং profile mismatch-কে data mismatch থেকে আলাদা রাখে।
- KP Workbench-এর house-based significator চারটি level (প্রতি house) তুলনার optional support যোগ হয়েছে। TARA-র ক্ষেত্রে source significators না দিলে `NOT_AVAILABLE` দেখায়; এটিকে data mismatch হিসেবে গণ্য করে না।
- Comparator explicit tolerance বাধ্যতামূলক করে; কোনো universal tolerance স্বয়ংক্রিয়ভাবে প্রয়োগ করে না। Missing lord fields, including both snapshots-এ অনুপস্থিত field, আলাদা mismatch হিসেবে ধরা হয়।
- Capture guide: `docs/KP-GOLDEN-CHART-CAPTURE-TEMPLATE-BN.md`; practitioner acceptance record: `docs/KP-FOUR-STEP-PRACTITIONER-REVIEW-BN.md`।
- Node/sign-lord policy এবং 3°20′ conjunction policy-এর astrology test run #149 সফল: 89/89 passed, 0 failed।
- Golden comparator-এর প্রথম পূর্ণ backend CI run #164 সফল: 88/88 tests passed; Android debug APK build-ও সফল। এরপর additional missing-lord-level এবং significator-level tests যোগ হয়েছে; latest full CI run #173 তখন in progress ছিল।
- বাস্তব TARA/KP Workbench Golden Chart snapshot এখনো সংগ্রহ করা হয়নি; তাই external reference comparison এবং Practitioner Review PENDING।

## ১৫. Golden Chart comparator-এর তুলনা ক্ষেত্র সম্প্রসারণ — ২৬ ডিসেম্বর ২০২৬
- Planetary longitude-এর পাশাপাশি planet house placement তুলনা যোগ হয়েছে; 12 cusp longitude ও প্রতিটি গ্রহ/কাস্পের Star/Sub/Sub-Sub Lord আলাদা যাচাই হয়।
- KP Workbench comparison-এর জন্য চারটি house-significator level-এর per-house set comparison যোগ হয়েছে। TARA significator না দিলে সেটি `NOT_AVAILABLE` হিসেবে থাকবে, false mismatch নয়।
- Comparator tests-এর আগের complete backend run #173-এ 92/92 passed, 0 failed; এরপর missing-lord completeness এবং house-placement comparison tests যোগ হয়েছে। Latest comparator update commit `b86dc9d8152f39bad0707d9319e2dbdeca39e7a8`-এর CI run #177 queued ছিল।
- Run #173-এর Android Debug APK compile তখনও চলছিল; তাই ঐ run-এর সম্পূর্ণ ARYA CI success এখনও নিশ্চিত নয়।

## ১৬. Latest Golden Chart comparator CI — ২৬ ডিসেম্বর ২০২৬
- Commit `b86dc9d8152f39bad0707d9319e2dbdeca39e7a8`-এ planet house-placement comparison এবং তার test যোগ হয়েছে।
- ARYA CI run #178-এর Backend Unit Tests: 93/93 passed, 0 failed। এই run-এ comparator-এর profile, longitude, lords, missing metadata, house-based significator এবং planet house-placement test অন্তর্ভুক্ত।
- একই run-এর Android Debug APK Build তখনও `Compile Android app` ধাপে চলমান ছিল; APK build final status pending।
- External Golden Chart comparison-এর জন্য TARA ও KP Workbench থেকে একই test chart-এর captured raw values এখনও প্রয়োজন। Repository comparator নিজে কোনো external website-এ input দেয় না বা source values বানায় না।