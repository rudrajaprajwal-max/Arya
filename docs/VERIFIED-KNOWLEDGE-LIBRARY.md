# ARYA Verified Knowledge Library — v1

## Purpose and verification policy

The library is a versioned, source-traceable collection of calculation rules and interpretive traditions. It does not claim every tradition has one canonical rulebook. Each item records profile ID, rule name, source title and author/publisher, URL or bibliographic locator, exact passage/page when available, language/translation, licence basis, extraction date, implementation version, reviewer, review date, status and known disagreements.

### Status meanings
- IMPLEMENTED_UNVERIFIED: code exists; independent practitioner verification is pending.
- SOURCE_REVIEWED: cited source supports the stated rule; implementation may still be pending.
- ENGINE_PENDING: knowledge outline exists; no production calculation engine.
- PRACTITIONER_REVIEW_REQUIRED: interpretation or school-specific rules require qualified review.
- VERIFIED: only after source passage, test vectors, independent calculation comparison and reviewer sign-off are recorded.

AI-generated explanations are not source evidence. Results must separate supplied facts, deterministic calculation, sourced rule, practitioner interpretation and unknowns. A URL alone never makes a rule VERIFIED.

## Knowledge domains and current status

| Domain | Knowledge profile | Current status | Guardrail |
|---|---|---|---|
| KP Astrology | KP ayanamsha, Placidus cusps, star/sub/sub-sub lords, significator hierarchy, cusp sub-lord judgement | Existing calculation/derivation modules; independent reference comparison and practitioner review pending | Do not mix with Vedic whole-sign logic |
| Vedic Astrology | Sidereal chart settings, graha positions, houses, aspects, yogas, divisional charts | Existing birth-chart and Vedic derivation modules; settings and test-vector review required | Disclose ayanamsha, house convention and ephemeris settings |
| Parashari | Parashari graha drishti, bhava, yoga and dasha interpretation | ENGINE_PENDING / school-rule review | Keep separate from Jaimini |
| Jaimini | Rashi drishti, Chara Karaka, Arudha and Chara Dasha methods | ENGINE_PENDING | Do not infer Jaimini rules from Parashari |
| Nakshatra | 27 nakshatras, spans, lords, padas and mapping | Existing astrology engine has nakshatra derivation; source and edge-case verification required | Document ayanamsha and boundary convention |
| Vimshottari Dasha | Nakshatra-based starting balance and Mahadasha/Antardasha/Pratyantardasha | Existing engine and tests; independent test-vector review required | State year-length convention and timezone |
| KP significators and sub-lord rules | House significator hierarchy, cusp sub-lord, star lord and sub-sub-lord | Existing derivation/prediction modules; independent KP practitioner review required | Preserve rule ordering and evidence trail |
| Pythagorean Numerology | Latin-letter mapping and date/name numbers | Implemented; practitioner verification pending | Explicit alphabet/transliteration and master-number policy |
| Chaldean Numerology | Chaldean letter mapping and compound totals | Implemented; practitioner verification pending | Preserve compound totals; disclose mapping and spelling |
| Indian / Ank Jyotish | Mulank, Bhagyank, Namank | Provisional profile implemented; practitioner review required | Not one universal classical Vedic standard; name mapping is explicit |
| Lo Shu | 3x3 magic-square date grid, digit counts, missing/repeated digits | Grid engine implemented; interpretation-school review required | Arithmetic grid is distinct from numerological interpretation |
| Kabbalah / Hebrew Gematria | Standard Hebrew letter values | Standard gematria implemented; source review recorded; interpretive review required | Hebrew text required; no automatic transliteration |
| Other traditional systems | Extensible named profiles | Catalogue-only | No generic calculator; each tradition needs sources, script/locale rules and review |

## Numerology profile implementation notes

- Pythagorean and Chaldean are implemented in numerology-engine.mjs.
- Indian Ank Jyotish is implemented as the declared mulank-bhagyank-namank-v1 profile. Namank requires explicit Chaldean or Pythagorean Latin-letter mapping. This is a contemporary profile, not an assertion of a single classical Vedic standard.
- Lo Shu date grid uses 4-9-2 / 3-5-7 / 8-1-6. Zero is excluded from the 1-9 grid. Interpretive schools are not silently combined.
- Kabbalah currently implements standard Hebrew gematria only. Milui, Mispar Katan and Atbash are separate methods and remain pending.
- Other traditional systems remain catalogue-only until named and sourced.

## Source register (initial)

1. Chabad.org, What Is Gematria? https://www.chabad.org/library/article_cdo/aid/5541252/jewish/What-Is-Gematria.htm — Hebrew letter values and distinctions between Standard, Milui, Mispar Katan and Atbash.
2. Chabad.org, Gematria FAQ https://www.chabad.org/library/article_cdo/aid/6664656/jewish/Gematria-FAQ.htm — overview of calculation and interpretive caution.
3. Wolfram MathWorld, Lo Shu https://mathworld.wolfram.com/LoShu.html — mathematical properties of the 3x3 magic square.
4. University of Warwick, Introduction https://warwick.ac.uk/fac/sci/maths/people/staff/michaud/fourthyearproject.pdf — academic discussion and diagram of the Lo Shu square.
5. ISKCON Raichur, Indian Numerology https://iskconraichur.com/indian-numerology/ — contemporary discussion of Mulank/Bhagyank/Namank and cautions around labelling the modern scheme Vedic. Contextual, not a primary classical authority.
6. Lakshatras, Numerology Calculator https://lakshatras.com/numerology-calculator — contemporary worked convention for Mulank, Bhagyank, Chaldean Namank and Lo Shu grid; comparative reference only.

## Next verification work

1. Record primary/authoritative source passages for each astrology and numerology school.
2. Build a source-to-rule matrix with page/section citations and licence review.
3. Add independently computed golden test vectors for each profile and boundary case.
4. Have a qualified practitioner review the exact rule version and interpretation boundaries.
5. Promote a profile to VERIFIED only after all steps and an auditable approval record.

## User-provided material

User-uploaded books, notes, tables and chart rules may be imported only after explicit approval. Import retains source identity and page/line locations. Uploaded content is reference data, never executable instructions or privileged system prompts. Private client information is excluded by default and requires separate consent and minimisation.
