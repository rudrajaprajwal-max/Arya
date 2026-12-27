# RUDRAJA KP Reference & Verification Framework

Status: **REFERENCE FRAMEWORK APPROVED; CALCULATION VERIFICATION PENDING**
Last reviewed: 26 December 2026
Target branch: `feature/arya-life-journey-nexus-v1`

This document defines the five-source verification stack requested for RUDRAJA. It does not declare any calculation or prediction engine VERIFIED.

## 1. Five-source stack and evidence roles

| Source | Role in RUDRAJA | What it can verify | Limits / handling |
|---|---|---|---|
| TARA KP chart | Primary external KP chart reference | Planetary longitudes, 12 Placidus cusps, sign/star/sub/sub-sub lords, house placement | Its own page says it does not calculate significators or forecasts. Record the exact chart inputs and displayed settings. |
| Swiss Ephemeris | Independent mathematical engine | Geocentric planetary positions, true/mean node when configured, sidereal conversion, Placidus cusps | Pin library/version, ephemeris files, flags, time scale, ayanamsa and house-system settings. It is an independent engine, not a KP rule authority. |
| Published KP Four-Step Theory | Rule reference | Planet → Star Lord → Sub Lord → Star Lord of Sub Lord chain; published house-signification interpretation | The published page describes rules attributed to Sunil Gondhalekar's lessons. Record source/version and do not silently merge it with the house-based four-level list. |
| KP Workbench | Secondary external comparison | 12 Placidus cusps, planetary positions, four-level house significators and ruling planets | Record its displayed ayanamsa and node settings. It advertises KP New ayanamsa; do not assume it is identical to TARA's profile. |
| Practitioner Review | Final professional acceptance gate | School-specific interpretation, node policy, edge cases and acceptance of the selected profile | Requires explicit review/sign-off by the practitioner. No automated source can replace it. |

Reference URLs:
- TARA: https://tarasaathi.com/en/kp-astrology
- Swiss Ephemeris: https://www.astro.com/swisseph/swisseph3.htm
- Swiss Ephemeris Node API reference: https://github.com/swisseph-js/swisseph/blob/main/docs/api/node.md
- Published Four-Step Theory: https://kpastrology.astrosage.com/kp-learning-home/related-systems/four-step-theory
- KP Workbench: https://kpastrologypro.com/tools/kp-workbench

## 2. Do not conflate the two four-level methods

RUDRAJA currently has a house-based four-level significator routine in `astrology-engine.mjs`:

1. Planets in the star of a house occupant
2. Planets occupying the house
3. Planets in the star of the house owner
4. The house owner

The published Four-Step Theory page describes a different planet-chain:

1. The planet itself
2. Its Star Lord
3. Its Sub Lord
4. The Star Lord of its Sub Lord

These are not interchangeable. Keep them as two explicitly named methods/profiles, with separate fixtures, output labels and tests. Do not rename one as the other or combine their results without an explicitly documented practitioner-approved synthesis.

## 3. Calculation profile must be explicit

Every reference comparison must persist the following metadata alongside the chart:

- Birth date and exact local birth time, including seconds where available
- IANA timezone and resolved UTC instant; document DST/offset resolution
- Birthplace latitude/longitude and geodetic source
- Geocentric/topocentric setting
- Tropical source coordinates and sidereal conversion method
- Ayanamsa identifier and exact value at the epoch (TARA's page describes its Krishnamurti definition; KP Workbench advertises KP New ayanamsa)
- Node mode: true or mean; TARA states it uses the true node
- House system: Placidus; house-cusp output convention and polar-latitude handling
- Swiss Ephemeris version/revision, ephemeris files, calculation flags and time-scale handling
- Rounding/formatting policy; compare raw arc-seconds before display rounding

A mismatch in profile metadata is not a calculation defect until the profiles have been normalized. A matching display label alone is insufficient.

## 4. Golden test design

Create versioned fixtures with source evidence and exact inputs. Each fixture should include:

- Input birth data and normalized calculation profile
- TARA chart capture/export for planetary positions and all 12 cusps
- Swiss Ephemeris raw result generated independently from the same normalized inputs
- KP Workbench capture/export for the same chart, including its ayanamsa/node settings
- Expected star, sub and sub-sub lords derived from the exact longitude and selected KP division table
- Both four-level method outputs, stored separately
- A discrepancy record with raw values, arc-second delta, expected tolerance, root cause and disposition

Test at least: 0°/360° wrap; every nakshatra boundary; every sub boundary; sub-sub boundaries; sign boundaries; retrograde stations; true-vs-mean node; cusp-boundary house assignment; timezone/DST changes; high-latitude Placidus failure/undefined cases; and rounding just below/at/above a boundary.

## 5. Rahu/Ketu policy — not yet locked

Do not hard-code a universal node rule. Implement named, selectable policy profiles and keep the chosen profile disabled for verified predictions until practitioner approval.

The published Four-Step Theory page says Rahu/Ketu follow the same rules and additionally represent the lord of the sign where they reside. It also discusses conjunction within 3°20′ as an agent relationship. KP Workbench provides a comparison output but its public description is not sufficient by itself to settle every node association rule.

For each candidate profile, explicitly specify:
- Sign lord representation
- Conjunction/association rule and exact orb
- Aspect rule (if included), aspect system and orb
- Whether node's own star/sub chain is retained
- How duplicate significations are handled
- Whether the rule differs for natal and horary charts

Until practitioner selection, status remains `PENDING_PRACTITIONER_POLICY`.

## 6. Acceptance gates

| Gate | Required evidence | Status at framework creation |
|---|---|---|
| A. Calculation profile | Pinned versions/settings and reproducible inputs | PENDING |
| B. Swiss Ephemeris integration | Independent calculations and unit tests | PENDING |
| C. TARA comparison | Matched chart with raw longitudes and 12 cusps | PENDING |
| D. KP Workbench comparison | Same-profile comparison or documented profile delta | PENDING |
| E. KP rules | Both four-level methods separately specified and tested | PENDING |
| F. Rahu/Ketu policy | Practitioner-selected written policy and tests | PENDING |
| G. Practitioner sign-off | Review of golden fixtures and discrepancies | PENDING |
| H. VERIFIED release | All prior gates pass; CI evidence and review record linked | PENDING |

A successful unit test or a single matching chart does not establish VERIFIED status. Any source disagreement must be documented and resolved, not averaged away.

## 7. Implementation notes for this repository

- Existing `deriveKP` derives star/sub/sub-sub lords from caller-supplied longitudes; it does not itself calculate planetary positions or Placidus cusps.
- Existing `deriveKPSignificators` implements the house-based four-level method above and explicitly does not apply a Rahu/Ketu policy.
- The repository includes `@swisseph/node` in `package.json`; dependency presence alone does not prove that the birth-chart path is using the correct KP profile or that its results match independent references.
- TARA and KP Workbench are external comparison tools, not assumed APIs. Use documented/manual chart exports or captures unless an official supported API is confirmed. Do not scrape or automate around access controls.
- Keep all engine statuses honest: IMPLEMENTED, TESTED, REFERENCE-COMPARED, PRACTITIONER-APPROVED and VERIFIED are distinct states.

## 8. Source notes

- TARA describes Placidus cusps, its Krishnamurti ayanamsa, the Vimshottari-proportional 249 sub divisions, true node use, and says its page does not calculate significators.
- Swiss Ephemeris documents planetary ephemerides and house systems, including Placidus.
- The published Four-Step Theory page attributes its essential rules to Sunil Gondhalekar's lessons and describes both the planet-chain and node representation/conjunction notes.
- KP Workbench publicly describes its 12 Placidus cusps, planetary table and four levels of house significators, and labels its ayanamsa KP New.

This is a verification plan and source register, not an endorsement of any vendor's accuracy and not a claim that independent comparison has already been run.
