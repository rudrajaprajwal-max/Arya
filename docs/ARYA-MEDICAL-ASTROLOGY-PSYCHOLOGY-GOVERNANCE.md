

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
