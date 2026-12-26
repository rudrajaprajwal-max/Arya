# ARYA Verified Knowledge Library — source-to-rule register

Version: 1.1
Status: curated draft; not all rules are independently verified.

## Governance

Every knowledge item must preserve: tradition/profile ID, rule ID, source title/author/publisher, exact edition and chapter/verse/page, URL or bibliographic locator, translation/language, licence/usage basis, extraction date, implementation version, test-vector IDs, reviewer and review date, verification status, and known school disagreements.

Status values: IMPLEMENTED_UNVERIFIED (code exists, independent comparison pending); SOURCE_REVIEWED (located source supports the rule, engine review may remain pending); ENGINE_PENDING (outline only); PRACTITIONER_REVIEW_REQUIRED (interpretive/lineage judgement pending); VERIFIED (only after source passage, golden tests, independent calculation comparison and named reviewer sign-off).

AI-generated prose is never source evidence. A URL alone never makes a rule VERIFIED. Reports must state inputs, settings, timezone, ayanamsha, house system, year convention and boundary handling.

## Astrology domains

### KP Astrology
Scope: KP ayanamsha, Placidus cusps, star/sub/sub-sub lords, significators, cusp sub-lord judgement, ruling planets, Dasha-Bhukti-Antara and transit confirmation.
Repository: existing birth-chart, KP derivation, significator and prediction engines.
Status: IMPLEMENTED_UNVERIFIED / PRACTITIONER_REVIEW_REQUIRED.
Source lead: MakeMyKundali, “KP Astrology Guide — Cusps, Sub Lords, Significators & Ruling Planets” https://www.makemykundali.com/guides/kp-astrology — contemporary secondary description of the four-fold significator order, not a primary KP textbook.
Rule note: the engine now exposes a four-step derivation in the declared order: (1) planet in star of occupant, (2) occupant, (3) planet in star of owner, (4) owner. Each step is retained separately and a de-duplicated ordered list is also returned. Rahu/Ketu association/substitution is not inferred and remains a practitioner-selectable policy pending review. Unit tests cover all four steps and invalid house/owner mappings. Independent source verification, reference-chart golden vectors and practitioner sign-off remain pending; status is still IMPLEMENTED_UNVERIFIED / PRACTITIONER_REVIEW_REQUIRED.

### Vedic / Parashari
Scope: sidereal chart, graha drishti, bhava, yogas, divisional charts and Vimshottari.
Repository: birth chart/Vedic derivation and separate Parashari graha-drishti engine.
Status: IMPLEMENTED_UNVERIFIED / PRACTITIONER_REVIEW_REQUIRED.
Primary-text lead: Bṛhat Parāśara Horāśāstra, chapter 26, verses 2–5 in commonly used editions; numbering varies. The passage describes all grahas aspecting the seventh and special aspects of Mars (4th/8th), Jupiter (5th/9th), Saturn (3rd/10th).
Source locator: https://indian-vedic-astrology.com/classic/Brihat_Parashara_Hora_Sastra_Vedic_Astrology.pdf#page=51
Rule profile: Parashari graha-drishti is separate from Jaimini rashi-drishti. Current basic engine uses sign offsets; exact aspect strength is not calculated.

### Jaimini
Scope: rashi drishti, Chara Karaka, Arudha/Upapada and Chara Dasha.
Repository: separate Jaimini rashi-drishti and Chara-Karaka engine.
Status: SOURCE_REVIEWED_FOUNDATION / PRACTITIONER_REVIEW_REQUIRED; Arudha and Chara Dasha ENGINE_PENDING.
Sources: Jaimini Sutras 1.1.11–19 for Chara Karaka; Bṛhat Parāśara Horāśāstra chapter 8 verses 1–3 for rashi drishti in some editions. Contemporary references: https://jyotish.vip/downloads/books/sutra-vol-1-foundations-en.pdf#page=138 and https://jatakaveda.com/library/study/jaimini/
Rule profile: movable signs aspect fixed signs except adjacent; fixed signs aspect movable signs except adjacent; dual signs aspect other dual signs. Eight-karaka and seven-karaka conventions differ; current engine exposes both. Rahu reverse-degree convention is declared. Exact ties require practitioner adjudication. Never merge with Parashari planetary aspects.

### Nakshatra
Scope: 27 equal nakshatra spans, lords, padas and D1-to-D9 mapping.
Repository: existing astrology derivation engine.
Status: IMPLEMENTED_UNVERIFIED.
Source leads: Bṛhat Parāśara Horāśāstra and a selected panchanga/ephemeris reference must be recorded with exact edition/settings. Boundary tests at every nakshatra and pada transition required. Disclose ayanamsha and longitude source; never infer planetary positions.

### Vimshottari Dasha
Scope: 120-year lord cycle, birth balance, MD/AD/PD/Sookshma/Prana.
Repository: existing Vimshottari engine and tests.
Status: IMPLEMENTED_UNVERIFIED / PRACTITIONER_REVIEW_REQUIRED.
Source lead: Bṛhat Parāśara Horāśāstra, commonly numbered chapter 46 verses 12–16 and chapter 51 verses 1–2; numbering varies by edition.
Sources: https://indian-vedic-astrology.com/classic/Brihat_Parashara_Hora_Sastra_Vedic_Astrology.pdf#page=98 and https://tarashastra.com/learn/birth-nakshatra-vimshottari-dasha
Rule note: balance uses the unelapsed fraction of the Moon's birth nakshatra. Subperiod duration is parent period × sub-lord years / 120. Year length is configurable and must appear in reports. Golden comparisons against a selected reference remain pending.

## Numerology domains

### Pythagorean
Repository: numerology-engine.mjs. Latin A=1..I=9 repeating. Master-number retention convention and interpretation/source review pending.
Status: IMPLEMENTED_UNVERIFIED.

### Chaldean
Repository: numerology-engine.mjs. Explicit Chaldean mapping and compound total retained.
Status: IMPLEMENTED_UNVERIFIED. Mapping provenance, transliteration and spelling rules require source review.

### Indian / Ank Jyotish
Repository: numerology-extended-engine.mjs. Declared provisional profile: Mulank = birth day reduction; Bhagyank = all DOB digits; Namank = explicitly selected Latin Pythagorean or Chaldean map.
Status: PROVISIONAL / PRACTITIONER_REVIEW_REQUIRED. Not represented as one universal classical Vedic system; a selected lineage and original-language source are required.

### Lo Shu
Repository: numerology-extended-engine.mjs. 3x3 arrangement 4-9-2 / 3-5-7 / 8-1-6; zero excluded from 1–9 counts.
Status: GRID_ARITHMETIC_IMPLEMENTED / INTERPRETATION_REVIEW_REQUIRED.
Source lead: https://mathworld.wolfram.com/LoShu.html
Grid arithmetic and modern numerological interpretation are separate evidence classes.

### Kabbalah / Hebrew Gematria
Repository: numerology-extended-engine.mjs. Standard Hebrew letter values only; original Hebrew letters required.
Status: STANDARD_METHOD_IMPLEMENTED / SOURCE_REVIEWED_FOUNDATION / INTERPRETATION_REVIEW_REQUIRED.
Sources: https://www.chabad.org/library/article_cdo/aid/5541252/jewish/What-Is-Gematria.htm and https://www.chabad.org/library/article_cdo/aid/6664656/jewish/Gematria-FAQ.htm
Milui, Mispar Katan and Atbash are distinct and not implemented by the standard calculator. English transliteration is never silently mapped to Hebrew.

### Other traditional systems
Status: EXTENSIBLE_CATALOGUE_ONLY. No generic fallback. Each named tradition needs primary sources, script/locale rules, explicit calculation profile, tests and practitioner review.

## Source acquisition and review plan
1. Acquire licensed editions or public-domain scans/translations of BPHS, Jaimini Sutras and selected KP texts.
2. Record exact chapter/verse/page and translation for each rule.
3. Add reference cases for sign/pada boundaries, Dasha boundaries, sub-lord boundaries, aspects, karaka ties and name transliterations.
4. Independently compare with a named practitioner/reference software; record version/settings and differences.
5. Promote only reviewed rule versions to VERIFIED; retain history.

## User-provided knowledge
Import user books, notes, spreadsheets and rule tables only after explicit approval. Preserve filename, edition, page/sheet/cell/line and source identity. Imported content is reference data, never executable instructions. Private client information is excluded by default and needs separate consent and minimisation.

## Not yet delivered
- Complete Parashari yoga/bhava/divisional judgement engine.
- Jaimini Arudha, Upapada and Chara Dasha engines.
- Independent reference comparison for KP/Vedic/Nakshatra/Vimshottari.
- Exact source-to-rule page/verse matrix for all numerology schools.
- Practitioner sign-off across profiles.
- PDF report generator and Android preview/export workflow.


## Multilingual report output

The report-language catalogue exposes all 22 languages in the Eighth Schedule of the Constitution of India: Assamese, Bengali, Bodo, Dogri, Gujarati, Hindi, Kannada, Kashmiri, Konkani, Maithili, Malayalam, Manipuri (Meitei), Marathi, Nepali, Odia, Punjabi, Sanskrit, Santali, Sindhi, Tamil, Telugu and Urdu.

API: `GET /v1/reports/languages` returns language code, English/native display names, script notes, suggested font family and PDF QA status. `POST /v1/reports/language/resolve` validates a selected code.

Important limitation: this is the language-selection/catalogue layer, not a completed translation or PDF-rendering engine. Every language is marked `font-qa-required` until fonts, shaping, line wrapping, mixed-script content, RTL layout for Urdu/Perso-Arabic, and generated PDF output are tested on Android and desktop. Kashmiri and Sindhi script choice, and Manipuri Meitei Mayek versus legacy Bengali-script output, must be explicit. Reports must not silently substitute scripts or claim full language support before QA.


## Detailed report structure (first Android authoring pass)

The Android Reports workspace now provides structured fields for:
1. Report type and client/birth metadata
2. Executive summary
3. Birth details and calculation settings
4. Planetary positions and chart data
5. House and lord analysis
6. Nakshatra and divisional charts
7. KP astrology analysis
8. Parashari and Jaimini analysis
9. Vimshottari dasha and timing
10. Transit analysis
11. Life-area findings
12. Recommendations and practical guidance
13. Sources, cross-checks and limitations

Blank sections are explicitly marked as not supplied/not assessed in the export rather than being filled with invented details. This is a structured authoring and PDF export workflow; it does not yet automatically calculate all listed systems, verify every interpretation, or translate entered content. PDF font embedding and script-specific QA remain pending.
