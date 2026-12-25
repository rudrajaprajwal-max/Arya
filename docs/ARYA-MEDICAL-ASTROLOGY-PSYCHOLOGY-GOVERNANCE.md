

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
