# ARYA Astrology & Pranic Healing Knowledge Specification

## Purpose
Build ARYA as a professional practice copilot for a practitioner who works in **KP (Krishnamurti Paddhati) astrology, Vedic astrology, and Pranic Healing**. KP and Vedic are separate systems with separate calculation profiles and interpretive workflows. Never silently mix their rules.

This document is a product/engineering specification, not a claim that every feature is already implemented. Calculations must be produced by deterministic, tested code; the language model explains results and assists with reasoning.

## 1. Core architecture
- Separate modules: `KP_ENGINE`, `VEDIC_ENGINE`, `PRANIC_PRACTICE`, `CLIENT_CRM`.
- Shared birth-data model, but system-specific chart profiles.
- Every generated report stores: input data, timezone resolution, coordinates, calculation settings, engine version, source/rule references, computed outputs, interpretation, uncertainty, and practitioner edits.
- Every conclusion must be traceable to the chart factors used.
- If required data or a calculation is unavailable, return `NOT_CALCULATED`; never fabricate it.
- Practitioner can choose language: Bengali or English. Default to Bengali if the user writes Bengali.
- Provide a practitioner override / notes field; never overwrite it with generated text.

## 2. Birth data and calculation integrity
Required:
- Local birth date and local clock time.
- Birthplace resolved to latitude/longitude.
- Historical IANA time-zone offset and daylight-saving rules for that date.
- Time accuracy / source (birth certificate, family memory, rectified, approximate).
- Calculation timestamp and engine version.

Calculation settings must be explicit and saved:
- Zodiac: sidereal or tropical.
- Ayanamsha: selectable profile; do not assume Lahiri for KP.
- Node mode: mean or true Rahu/Ketu.
- House system: KP Placidus for KP profile; Vedic house/bhava method chosen explicitly (e.g. whole-sign/Rashi and a separately selected Bhava Chalit method).
- Geocentric/topocentric setting.
- Dasha year convention and ephemeris flags.

Use a vetted ephemeris such as Swiss Ephemeris for astronomical positions and house calculations. Swiss Ephemeris documentation explains sidereal positions as tropical longitude adjusted by the selected ayanamsha, and documents multiple ayanamsha modes. Store the chosen mode; never silently swap it. Verify licensing before bundling any ephemeris library/data in a distributed APK.

## 3. KP Astrology engine
### 3.1 Chart computation
- KP ayanamsha profile must be explicit and distinct from Lahiri.
- Calculate planetary longitudes and 12 Placidus cusps using correct birth coordinates, local time conversion, and the selected ephemeris profile.
- For every planet and cusp calculate: sign lord, star/nakshatra lord, sub-lord, and (when supported) sub-sub lord.
- Nakshatra span: 13°20'. Divide each nakshatra into nine unequal subs in Vimshottari-year proportions, starting with that nakshatra's star lord; preserve exact arc-second boundaries.
- Support KP 1–249 horary division only after the chosen KP numbering convention is documented and unit-tested.
- Display cusp longitude and all lord levels; show the calculation settings beside the chart.

### 3.2 Significators and house judgement
Implement configurable, documented rule sets rather than one hidden universal formula:
- Planetary occupation and ownership based on KP cusp-house definitions.
- Star-lord connection and the standard four-level significator hierarchy.
- Cusp sub-lord analysis for the house relevant to the question.
- Conjunction/aspect/orb and retrograde handling only according to the selected documented KP rule profile.
- Distinguish direct rule, derived rule, practitioner preference, and unresolved school variation.
- Do not mix generic Vedic aspects or whole-sign ownership logic into KP significators unless a separately labelled hybrid mode is selected.

### 3.3 KP question workflow
For each question:
1. Identify the event and relevant houses using a documented question-to-house map.
2. Show the relevant cusp(s), cusp sub-lord, star-lord, and significator chain.
3. Separate promise/denial/weak testimony from timing.
4. Evaluate applicable Dasha–Bhukti–Antara (and finer level only if configured).
5. Use transit as a separately explained confirmation layer, not as a replacement for promise.
6. State conflicting testimony and confidence; avoid guaranteed dates or outcomes.

### 3.4 KP Horary
- Capture horary number (1–249), question wording, question timestamp and location, and selected convention.
- Compute chart and ruling planets from the actual question moment.
- Show method, calculation profile, and rule references.
- Do not generate a horary result if required timestamp/location or validated engine output is absent.

## 4. Vedic astrology engine
Keep Vedic chart calculations independent from KP:
- Rashi/D1 chart with graha longitudes, lagna, houses, sign lords, nakshatra and pada.
- Explicit ayanamsha and node mode.
- Divisional charts with documented varga mapping and boundary handling: at minimum D9 Navamsha and D10 Dashamsha; add other vargas as separately tested modules.
- Bhava Chalit as a separate view, not silently substituted for Rashi chart.
- Vimshottari Dasha balance from Moon nakshatra with stated year convention; support Mahadasha, Antardasha, Pratyantardasha.
- Yogas, dignity, combustion, retrogression, aspects, and functional benefic/malefic rules must be traceable to the chosen tradition/profile.
- Transit reports must show transit date/time, reference chart, house/sign basis, and orb/conjunction rule.
- Optional Parashari and Jaimini interpretations must be separately labelled; do not blend their rules without explanation.

## 5. Report structure
Every astrology report should contain:
1. Birth data and data-quality warning.
2. Calculation settings and engine version.
3. Computed chart tables.
4. System-specific rule chain (KP or Vedic).
5. Interpretation by topic.
6. Timing analysis and assumptions.
7. Conflicting indicators / uncertainty.
8. Practical, non-coercive reflection and practitioner notes.
9. Sources/rule references and reproducibility metadata.

## 6. Pranic Healing practice module
This module supports the practitioner's workflow; it does not diagnose or treat disease.
- Client consent, stated goal, boundaries, and contraindication/escalation notes.
- Session log: date, duration, client-reported experience, practitioner observations, techniques the practitioner says they used, and aftercare advice.
- Chakra/aura observations must be labelled as practitioner-reported subjective observations, not objectively measured medical facts.
- Session plan builder: intention, preparation, consent check, practitioner-selected cleansing/energising sequence, grounding, closure, and follow-up.
- Progress tracking should use client-reported wellbeing and practical goals, not promises of cure.
- Never tell clients to stop medication, avoid doctors, or delay urgent medical care. For serious symptoms or crisis, direct them to qualified healthcare/emergency support.
- Do not assume the practitioner offers Reiki; this practice profile is Pranic Healing.

## 7. Evaluation and quality gates
Before enabling a calculation feature:
- Unit tests for zodiac wraparound, nakshatra boundaries, sub/sub-sub boundaries, cusp calculations, time-zone conversion, DST history, retrograde stations, and dasha balance.
- Golden test charts independently checked against at least two trusted astrology calculation references, with tolerances documented.
- KP test charts must validate Placidus cusps and KP ayanamsha separately from Vedic charts.
- Regression tests for known boundary cases (birth time close to cusp or nakshatra/sub boundary).
- Reports must expose engine version and settings so discrepancies can be reproduced.
- No feature may be labelled “verified” until tests pass.

## 8. Evidence and source policy
Maintain a source register with title, author/organization, edition/version, page/section, URL or bibliographic details, date accessed, rule supported, and confidence.
Prioritize primary texts/manuals and documented ephemeris references. Community calculators can be used for cross-checks, not as sole authority.
When schools disagree, preserve the alternatives and let the practitioner select a rule profile.

Initial technical reference:
- Swiss Ephemeris documentation: https://www.astro.com/swisseph/swisseph.pdf
- KP chart and sub-lord method overview (secondary reference for cross-checking): https://tarasaathi.com/en/kp-astrology
- KP sub-lord/significator technical overview (secondary reference): https://apiforastrology.com/astrology/docs/reference/kp

## 9. Current implementation status
This specification defines the target. It does not mean the Android app already computes KP cusps, sub-lords, divisional charts, dasha, or pranic assessments. Those require dedicated calculation code, validated datasets, tests, and UI integration. Until then, ARYA must identify calculations as unavailable rather than inventing results.
