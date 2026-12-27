

## Lal Kitab Astrology — separate tradition profile

Lal Kitab must be available as its own selectable astrology profile in ARYA. It must not be silently merged with KP, Parashari, Jaimini, Nadi, Western, Hora (D2) or Horary/Prashna. The app must identify the exact Lal Kitab edition, year/version and interpretive convention used; where a rule cannot be tied to a traceable source, show it as unavailable rather than inventing a result.

### Intended coverage
- Lal Kitab horoscope construction and chart presentation according to the selected, documented convention.
- Planet-in-house interpretations and house-based analysis.
- Planetary relationships, relevant combinations and documented annual / Varshphal techniques where supported by the selected edition.
- Topic-based traditional readings: personality and life themes, family and relationships, education, career, business, finance, property, travel and spiritual interests.
- Traditional remedy catalogue (Upay) with the source/edition, stated purpose, conditions, cautions and practitioner review status attached to each item.
- Time-period analysis only where the selected Lal Kitab source explicitly defines a supported timing method. Do not borrow Vimshottari, KP sub-lord or other timing rules and label them Lal Kitab.

### Calculation and knowledge requirements
1. Preserve source-specific chart rules and house/planet placement conventions; never assume they are identical to another Vedic chart method.
2. Store rule provenance at rule level: edition, author/publisher, page or chapter, language/translation and reviewer.
3. Build deterministic test cases for chart construction, house placement, combinations and every supported timing rule.
4. Separate calculated chart facts from source-derived traditional interpretations and AI-generated explanatory prose.
5. Display source disagreements and edition differences rather than flattening them into one universal rule.
6. Mark unsupported features as ENGINE_PENDING / SOURCE_REVIEW_REQUIRED / PRACTITIONER_REVIEW_REQUIRED.
7. Keep Lal Kitab results as an independent panel in the multi-system comparison report; do not average unlike systems into a synthetic certainty score.

### Remedies and user protection
Remedies are presented as traditional cultural/spiritual practices, not scientifically established interventions or guaranteed solutions. No remedy may advise stopping or replacing medical care, medication or professional advice. Do not recommend dangerous acts, animal harm, coercion, unlawful activity, or costly purchases as necessary. Clearly disclose costs, risks and uncertainty; require practitioner review for sensitive or consequential recommendations. Users must be free to decline remedies without pressure.

### Report contract
A Lal Kitab report should show: selected edition/profile; input and birth-time quality; chart convention and calculated placements; each interpretation with its exact source reference; topic-wise findings; supported timing method and limitations; remedy suggestions with source and safety review; uncertainty and alternate readings; and practitioner approval status.

### Current implementation status
This profile is added to the development specification only. A production Lal Kitab calculation/interpretation engine, verified source library, test suite, remedy safety review and interactive app workflow are not yet implemented. It must be demonstrated as a clearly labelled prototype before being treated as complete.


## Lal Kitab Astrology — separate tradition profile

Lal Kitab must be available as its own selectable astrology profile in ARYA. It must not be silently merged with KP, Parashari, Jaimini, Nadi, Western, Hora (D2) or Horary/Prashna. The app must identify the exact Lal Kitab edition, year, language/translation and rule source used for every interpretation.

### Proposed scope
- Birth-chart based Lal Kitab analysis using the selected and documented edition/convention.
- Planet-wise and house-wise interpretation, including the tradition's own terminology and rule chains.
- Traditional remedies (upaya) as a separately labelled cultural/traditional section, with source attribution and practitioner review.
- Topic-specific reports for career, finance, relationships, family, education, property, travel, spiritual practice and other supported topics.
- Dasha/period or timing discussion only where the selected Lal Kitab source explicitly defines a method and the calculation is implemented and tested.
- Comparative view against other supported systems, showing agreement and disagreement without blending their rules.

### Research and implementation gates
- Do not present an invented or generic rule as Lal Kitab doctrine.
- Record edition, publication details, page/verse reference, translator where applicable, rule identifier and reviewer for each encoded rule.
- Confirm copyright/licensing before storing or reproducing source text; prefer concise factual rule metadata and references over copying protected text.
- Build a rule catalogue and independent test vectors before enabling prediction output.
- Mark unsupported or unverified rules as SOURCE_PENDING / ENGINE_PENDING / PRACTITIONER_REVIEW_REQUIRED.
- Do not claim full prediction coverage until the catalogue, calculations, tests and practitioner review are complete.

### Remedy safety
- Remedies must be optional and must not promise guaranteed outcomes.
- Do not recommend dangerous acts, ingestion of substances, stopping medical treatment, financial sacrifice, coercion, animal harm or actions that may violate law or personal safety.
- Explain costs and practical risks where relevant; never imply that a remedy is a substitute for professional medical, legal or financial help.

### Report contract
Every Lal Kitab report must show the question and scope, birth-data quality, selected edition/convention, calculated chart facts, each applied rule and its source, interpretation, optional remedy with safety note, timing method (if supported), uncertainty, conflicts with other systems, and practitioner review/approval state.

### Current status
Lal Kitab is a planned research and implementation profile. It is not yet an implemented calculation engine or verified prediction module in the current app. The profile must remain disabled until sources, licensing, rule catalogue, test vectors and practitioner review gates are complete.


---

# ARYA Universal Astrology Intelligence — AI Research & Prediction Engine

**Product requirement:** The owner wants one birth-data-driven AI engine that researches and analyses all supported astrology systems and produces a comprehensive, traceable answer to a user's question. This is a research-and-reasoning orchestration layer over deterministic calculation engines and a verified knowledge library; it is not a free-form chatbot that invents chart placements or astrological rules.

## 1. User experience and input contract

The user can:
- Select an existing verified birth profile or create a new one.
- Enter date of birth, exact/local birth time, birthplace, time-zone provenance and birth-time confidence (documented / family recollection / approximate / unknown).
- State a clear question and topic, or ask ARYA to classify the topic and confirm the classification.
- Choose a single tradition, a selected group, or all currently supported traditions.
- Select the requested forecast window and report language.
- Attach source material or prior reports for comparison, subject to copyright and privacy checks.

The engine must validate date, time, location, historical timezone/DST and coordinates before calculation. It must show missing or conflicting birth data and ask for correction where necessary. Never silently infer a precise birth time or location.

## 2. Multi-agent orchestration pipeline

1. **Question Scope Agent:** extracts the actual question, topic, requested period, decision context and exclusions; asks for clarification if materially ambiguous.
2. **Birth Data Quality Agent:** validates input, coordinates, timezone, time accuracy and source provenance; computes a data-quality label.
3. **Chart Calculation Coordinator:** calls only deterministic, versioned ephemeris/chart engines and records exact settings, ephemeris version, ayanamsha, zodiac, house system, node mode, timezone and calculation timestamp.
4. **Tradition Router:** selects applicable and available tradition profiles without forcing every system onto every question.
5. **KP Agent:** applies only implemented and tested KP rules, including cusp/sub-lord/significator chains where available.
6. **Parashari Agent:** applies only sourced and tested graha, bhava, yoga, divisional-chart and dasha rules supported by the selected configuration.
7. **Jaimini Agent:** applies only implemented, tested and sourced karaka, rashi drishti, arudha and dasha methods; unsupported methods remain pending.
8. **Prashna/Horary Agent:** requires question time/place and a supported Prashna method; does not substitute natal data.
9. **Hora D2 Agent:** uses the documented D2 construction convention and only supported wealth/finance interpretation rules.
10. **Lal Kitab Agent:** uses a selected, traceable edition and independent rules; no cross-system rule borrowing.
11. **Other Tradition Agents:** Western, Tajika, Nadi or other named schools run only when their exact methods, sources, calculations and test vectors are approved and enabled.
12. **Dasha & Transit Agent:** computes timing only from supported tradition-specific methods and validated ephemeris data.
13. **Research & Provenance Agent:** retrieves exact source references and rule identifiers from the approved knowledge library; AI-generated prose is never evidence.
14. **Cross-System Review Agent:** compares independent results, identifies genuine agreement, contradiction, missing coverage and incompatible assumptions.
15. **Uncertainty & Safety Agent:** evaluates birth-time sensitivity, missing data, rule coverage, evidence quality and high-impact topic boundaries.
16. **Report Composer:** produces the final structured report with calculations, rule chains, citations, assumptions, disagreement and status labels.
17. **Practitioner Review Gate:** routes configured sensitive, novel or low-confidence reports to a qualified reviewer before they can be marked approved.

Agents cannot invent a result to fill a missing engine. If an engine is unavailable, the report must state which system was not analysed and why.

## 3. Knowledge and evidence architecture

- Maintain a versioned, searchable Astrology Knowledge Graph and rule registry.
- Every rule needs tradition, source title, author/editor, edition/publication year, page/chapter/verse locator, language/translator, rule ID, interpretation scope, reviewer, copyright/licence status and validation state.
- Keep source facts, calculated chart facts, traditional interpretations and AI explanatory text as four distinct data types.
- Store source excerpts only when licensing permits; otherwise store concise rule metadata and references.
- Record competing interpretations and edition differences rather than forcing a single consensus.
- Retrieval is restricted to approved sources; unverified web text, model memory and user-uploaded claims cannot silently become authoritative rules.
- Each rule has lifecycle: DISCOVERED → SOURCE_VERIFIED → ENCODED → TESTED → PRACTITIONER_REVIEWED → ENABLED, with REJECTED / DEPRECATED states as needed.

## 4. Calculation and reproducibility requirements

- Use deterministic calculation libraries for planetary longitudes, ascendant, houses, divisional charts, nakshatra/pada, retrogression, aspects, dasha and transit calculations.
- Pin ephemeris and calculation-library versions; retain reproducible calculation settings and test vectors.
- Validate historical time-zone offsets, DST, coordinates and boundary conditions.
- Test cusp/house boundaries, sign transitions, nakshatra/pada boundaries, retrograde stations, ayanamsha differences, divisional chart mapping and dasha transitions.
- Do not blend tropical/sidereal zodiacs, ayanamshas, whole-sign/Placidus/equal/Sripati houses, mean/true nodes or dasha systems without explicitly labelled separate calculation profiles.
- Birth-time sensitivity analysis should show which conclusions change across a plausible time range; do not hide unstable results.
- A chart must be reproducible from its saved input and calculation profile.

## 5. Universal question coverage

The router may classify questions into:
- Career, profession, business and work changes.
- Finance, income, wealth, assets and speculation (traditional interpretation only; no guaranteed outcomes or investment instructions).
- Marriage, partnership, family and relationships.
- Education, skills, travel and foreign residence.
- Property, vehicles and major life changes.
- Spirituality, practice and personal development.
- General life themes and event timing.
- Health-related traditional symbolism, accident or surgery questions only under the strict safety boundary below.

The engine must not claim that astrology reliably diagnoses or predicts a disease, accident, death, amputation, surgery or medical outcome. For health-related questions, provide only clearly labelled traditional cultural symbolism, never a medical prediction, and direct medical concerns to qualified healthcare professionals. Do not generate frightening certainty or specific medical-event dates.

## 6. Final report contract

Every comprehensive answer includes:
1. User question, topic classification and forecast period.
2. Birth data and source/accuracy label.
3. Calculation profile and software/ephemeris versions.
4. Systems actually analysed, systems skipped and exact reasons.
5. Chart facts and calculation trace.
6. Tradition-by-tradition findings with rule IDs and source references.
7. Dasha/transit timing only where supported by that tradition.
8. Cross-system agreement/disagreement matrix.
9. Birth-time sensitivity and alternate scenarios.
10. Confidence/coverage explanation, missing evidence and limitations.
11. Practitioner notes and review status.
12. Clear conclusion with conditional language, not deterministic certainty.
13. Exportable detailed PDF with linked sections, tables and chart references.

Never reduce different traditions to a single numeric certainty score or average incompatible predictions. A summary may explain the weight of evidence and the reason for disagreement, but must preserve each system's independent reasoning.

## 7. Runtime and permission boundaries

- AI agents are read-only against birth profiles, calculation records and knowledge sources.
- Any change to birth data or calculation profile is versioned and user-confirmed.
- Reports distinguish draft, generated, practitioner-reviewed and shared states.
- Client-facing reports expose only information explicitly approved for that client.
- Sensitive personal and child birth data must remain protected by consent, least privilege, encryption and audit controls.
- No agent may silently access external sources, publish a report, message a client or activate a new tradition profile without the required permission and review.

## 8. Engine status registry

Each tradition and capability must expose a real status:
- DESIGN_ONLY
- SOURCE_PENDING
- ENGINE_PENDING
- IMPLEMENTED_UNVERIFIED
- TESTED
- PRACTITIONER_REVIEW_REQUIRED
- ENABLED
- DISABLED / DEPRECATED

The UI must not use a green “Ready” badge unless the engine is implemented, its required tests pass, sources are approved and the relevant practitioner review gate is satisfied. A prototype may show the workflow, but it must be visibly labelled DEMO and must not output invented astrological results.

## 9. Definition of done

The Universal Astrology Intelligence Engine is not complete until:
- Supported chart calculations are deterministic and independently tested.
- Each enabled tradition has a sourced, versioned rule catalogue and validated test vectors.
- Question routing and agent orchestration are tested, including unavailable-engine paths.
- Reports reproduce the same result from the same inputs and versions.
- Cross-system disagreement and birth-time sensitivity are represented correctly.
- Security, consent, data isolation and report-sharing controls pass tests.
- Bengali and English reports are reviewed for meaning and terminology.
- Qualified practitioner review is completed for tradition-specific interpretations.
- The owner has reviewed the real interactive demo and approved the release stage.

**Implementation status:** This section is an approved development requirement, not evidence that the universal engine is already implemented. Existing calculation and analysis code must be audited and tested before any capability is labelled TESTED or ENABLED.


---

# Career Question & Traditional Remedy Intelligence

## User scenario
A user supplies birth details and asks: **“Why am I not getting a job? When might I get one? What remedies are available?”** The engine must answer this as a structured career-focused research report, not a generic horoscope paragraph.

## A. Career analysis workflow
1. Confirm birth date, local birth time, birthplace, time-zone and birth-time accuracy. If the time is approximate, calculate sensitivity ranges and disclose which findings may change.
2. Ask for the relevant question horizon and optional context (job search start, preferred role/industry, location, experience, education, recent interview/application pattern). Keep practical career facts separate from astrological interpretation.
3. Calculate the supported natal and divisional charts using the selected calculation profile. Use career-relevant houses, lords, significators, yogas and divisional charts only where the selected tradition defines and the engine tests them.
4. Analyse each enabled tradition independently: KP, Parashari, Jaimini, supported Prashna if a separate horary question is asked, and other verified profiles. Never infer a Prashna chart from natal birth data.
5. Examine tradition-specific dasha and transit periods only where the relevant method is sourced and implemented. Identify candidate periods, not guaranteed appointment dates.
6. Compare system findings and show agreement, disagreement, missing data and birth-time sensitivity.
7. Provide a reasoned interpretation of possible traditional astrological factors associated with delay or change. Do not assert that planets are the proven cause of unemployment.
8. Provide a separate practical job-search action plan based on user-provided career facts (CV, applications, skills, interview conversion, networking and role fit). Do not present practical advice as an astrological prediction.

## B. Timing answer
The report may show:
- Supported favourable or comparatively supportive periods and their exact date ranges.
- The tradition, calculation, dasha/transit factors and source rules behind each period.
- Alternative periods and why different systems disagree.
- Birth-time sensitivity, data quality and uncertainty.
- A clear statement that no date guarantees an offer, interview or joining.

If timing rules are unsupported, the engine must say timing is unavailable for that tradition. It must not manufacture dates or convert vague interpretations into exact promises.

## C. Remedy Intelligence — broad, optional catalogue
The user may ask for traditional remedies. ARYA may present relevant, source-attributed options from the following categories, where a tradition's source actually supports them:

1. **Gemstones:** traditional planetary gemstone associations, selection rationale, source and tradition, suitability caveats, cost range if sourced, authenticity/quality cautions and explicit statement that outcomes are not guaranteed. Never pressure users to buy expensive stones.
2. **Mantra:** source/tradition, exact wording only when verified and permitted, pronunciation/transliteration, meaning, customary practice and optional routine. Avoid claims of guaranteed job placement.
3. **Crystals:** traditional/spiritual associations, optional reflective use and care/safety notes; no claim of proven medical or employment effects.
4. **Rituals and puja:** tradition-specific procedure, purpose as traditionally described, materials, duration, cost disclosure if known, safety and accessibility. No coercion or fear-based upselling.
5. **Prayer, vrata and devotional practices:** source, optional nature, practical requirements and health/accessibility cautions.
6. **Charity / daan / seva:** tradition-specific description, voluntary and affordable options, no financial sacrifice or pressure.
7. **Meditation, sankalpa and spiritual discipline:** optional reflective routines, clear distinction from clinical treatment.
8. **Yantra and sacred-symbol practices:** provenance, tradition, use instructions where verified, no guarantee.
9. **Lifestyle and ethical observances:** only when source-backed, non-harmful and practical; never impose discriminatory or coercive restrictions.
10. **Other documented remedies:** allow additional categories only after source verification, safety review and practitioner approval.

## D. Remedy recommendation logic
- Remedies are optional cultural/spiritual practices, not scientifically established job interventions and not guaranteed to change outcomes.
- Link every recommendation to a specific tradition, source/edition/page or rule ID, reviewer and validation state.
- Explain why a remedy was selected in that tradition; show alternatives and disagreements rather than mixing incompatible prescriptions.
- Distinguish low-cost / no-cost practices from optional purchases. Do not rank remedies by price or promise stronger outcomes for more expensive items.
- Never recommend dangerous acts, ingestion of unknown substances, animal harm, coercion, unlawful activity, financial sacrifice, stopping medication, or replacing professional advice.
- Gemstones, crystals, rituals, puja, mantra and charity must not be framed as mandatory or as a condition for receiving a favourable prediction.
- Disclose that the efficacy of astrological remedies for obtaining employment is not scientifically established.
- For gemstones and ritual services, disclose conflicts of interest and prohibit undisclosed commissions or practitioner pressure.
- A remedy may be shown as SOURCE_PENDING or PRACTITIONER_REVIEW_REQUIRED; it must not be presented as an approved recommendation until its review gates pass.

## E. Career report layout
1. Question and career context.
2. Birth-data validation and time accuracy.
3. Calculation settings and systems actually analysed.
4. Career chart factors and rule-by-rule interpretation.
5. Separate KP / Parashari / Jaimini / other tradition reports.
6. Dasha and transit timeline with supported candidate windows.
7. Cross-system agreement and disagreement matrix.
8. Possible traditional explanations for delay, explicitly non-causal.
9. Practical job-search factors and action checklist, separate from astrology.
10. Optional remedy catalogue with sources, cost/safety notes and alternatives.
11. Uncertainty, missing engines and practitioner review status.
12. Detailed Bengali/English PDF with linked chart and rule references.

## F. Safety and product boundary
No astrological or remedy output may guarantee employment, income, interview success or a specific joining date. The engine must not exploit a user's financial stress by promoting expensive gemstones, rituals or paid services. If a user indicates acute financial distress, keep remedies low-cost and voluntary and prioritise practical support. Do not provide investment or financial product recommendations through this remedy module.

**Implementation status:** Career-question routing and the remedy catalogue are specification requirements only until their rules, sources, safety checks, UI and tests are implemented and verified.


---

## ARYA Autonomous Astrology Research & Self-Development Governance

The ARYA research layer also applies to astrology. Research agents may discover and compare sources for KP, Parashari, Jaimini, Western, Horary/Prashna, Hora D2, Lal Kitab and additional schools only when their source base and calculation rules are identifiable.

- Keep each school, lineage, calculation profile, ayanamsha, house system, dasha convention and rule set separately versioned.
- Store author, title, edition, translator, page/section, rule ID, source type, licensing state, reviewer, validation state and access date for each rule.
- Distinguish calculated chart facts, traditional interpretations, practitioner opinion, empirical research and AI explanation.
- Never publish an AI-generated rule without source verification; never fabricate positions, cusps, dashas, sub-lords, transits, yogas, quotations or timing windows.
- Show agent disagreement; do not blend incompatible schools into synthetic certainty.
- Agents may propose engine improvements and tests, but cannot modify or activate calculation code without owner approval and reproducible test results.
- Medical astrology remains traditional symbolic reflection only; it cannot diagnose or predict disease, injury, death, amputation, surgery or clinical outcomes.
- New findings follow DISCOVERED → SOURCE_CHECKED → EXTRACTED → CROSS_CHECKED → PRACTITIONER_REVIEW → OWNER_APPROVAL → PUBLISHED.
- A source update triggers a review proposal, not automatic replacement of approved rules.
- Client birth data and private reports are excluded from public research-agent training and external research by default.
- Changes to agents, prompts, source registries, calculation rules, code and module activation require versioning, audit and explicit owner approval.
