# ARYA Holistic Healing & Consciousness Intelligence — Development Specification

**Product decision:** Approved direction for the ARYA Healing domain.
**Status:** Design specification. No clinical workflow, real-client record storage, or production service is activated by this document.

## 1. Product vision

Build a multi-discipline Holistic Healing & Consciousness workspace inside ARYA Life Journey Nexus. One client identity and one consent-governed journey may connect multiple service domains, while every domain retains its own intake, practitioner scope, protocol, session template, private notes, client-shared report, consent and follow-up.

Primary domains:
1. Pranic Healing
2. Energy Healing
3. Past Life Regression (PLR)
4. Akashic Records
5. Hypnotherapy
6. Integrated Healing

Additional selectable services:
- Chakra-focused practice; aura-oriented reflection; crystal practice; sound/vibrational relaxation; meditation and mindfulness; breathwork; grounding; spiritual cleansing; shadow work; inner-child reflection; karmic exploration; spiritual counselling/mentorship; relationship reflection; manifestation/intention coaching; consciousness exploration; self-healing education.

These are separate service categories, not a claim that all are clinically validated or interchangeable.

## 2. Core architecture

**ARYA Holistic Healing Intelligence Core** coordinates:
- Knowledge and provenance
- Client journey and service-specific intake
- Practitioner identity, qualification and scope
- Consent and privacy
- Session composer and lifecycle
- Private practitioner notes and client-shared reports
- Practice plans, client reflections and follow-up
- Safety review, audit and analytics

Each service domain is independently versioned and enabled by feature flag. Cross-domain data access is denied by default and requires purpose-specific, revocable consent and server-side authorisation.

## 3. Domain specifications

### 3.1 Pranic Healing Engine
- Source-separated knowledge for selected Pranic Healing schools and editions.
- Prana, aura and chakra concepts clearly labelled as traditional/spiritual models.
- Practitioner learning library, prerequisites, protocol references and training status.
- Session worksheet may include preparation, intention, practitioner observation, cleansing/energising/stabilising as described by the selected school, closure, grounding and client reflection.
- Record which lineage, protocol version and source were used.
- No claim that aura scanning measures a medically established field or diagnoses disease.

### 3.2 Energy Healing Engine
- Configurable modalities: chakra-oriented practice, aura-oriented practice, crystal practice, sound/vibrational relaxation, grounding, meditation and spiritual cleansing.
- Modality-specific intake, consent, session plan, contraindication/referral notes where supported by the modality's credible training material, session reflection and follow-up.
- Never merge one modality's instructions into another without source and practitioner review.

### 3.3 Past Life Regression (PLR) Engine
- Pre-session information and suitability screening by appropriately qualified practitioner.
- Informed consent, expectations, limits and stop/withdrawal process.
- Session plan, neutral reflection prompts, practitioner notes and client-authored post-session reflection.
- Integration and follow-up plan.
- Do not treat images, narratives or recalled experiences as verified historical memories or factual evidence of past lives.
- Avoid leading/suggestive prompts that may create or reinforce false memories. Do not use PLR to recover evidence for legal, family or medical claims.
- Escalation/referral workflow for distress or clinical concerns.

### 3.4 Akashic Records Engine
- Client's question/intention, practitioner and tradition/source selection.
- Session journal, practitioner interpretation, client reflection and follow-up.
- Clearly label outputs as spiritual belief, intuitive interpretation or reflective practice.
- Do not claim supernatural access is objectively verified; do not present interpretations as facts about third parties or as diagnosis, prediction or proof.

### 3.5 Hypnotherapy Engine
- Distinguish clinical hypnotherapy from non-clinical relaxation/hypnosis education.
- Qualification and scope verification before clinical workflows are enabled.
- Intake, suitability screening, informed consent, goals, session plan, session notes, closure, post-session review and referral pathway.
- Clinical scripts and protocols require qualified professional review, source provenance and version control.
- AI may help organise approved documentation and neutral administrative drafts; it must not autonomously conduct clinical hypnosis, diagnose, prescribe, or replace a qualified practitioner.
- Explicit safeguards for distress, safeguarding, contraindications and emergency escalation defined by qualified reviewers.

### 3.6 Integrated Healing Engine
- Multi-modal plan created and approved by a responsible practitioner.
- Show each component's modality, practitioner, duration, rationale, consent and separate records.
- No automatic combination of therapies based only on AI inference.
- Shared journey summary contains only client-approved, explicitly shareable information.

## 4. Practitioner Workspace

- Today/upcoming sessions, requests, follow-ups and consent alerts.
- Client profile with minimum necessary information.
- Service-specific intake and session composer.
- Protocol and source selection with version identifier.
- Private notes separated from client-shared reports at database and API layers.
- Practitioner qualifications, training evidence, permitted modalities and expiry/review dates.
- Draft report, review, approval and share workflow.
- Audit trail for record access, edits, exports and sharing.

Qualification verification is a controlled human-reviewed process; do not infer credentials from a profile text field.

## 5. Client Space

- My Healing Journey and service-specific history.
- Upcoming sessions and practitioner identity.
- Own consent, withdrawal and privacy controls.
- Client-authored goals, reflections and feedback.
- Shared reports and practice materials explicitly approved for sharing.
- Follow-up and appointment requests.
- Clear explanation of what each modality can and cannot claim.

Client cannot see private practitioner notes, other clients, internal quality flags or unshared interpretations.

## 6. Session Composer and lifecycle

Suggested lifecycle:
Draft → Intake Complete → Suitability Review → Consent Confirmed → Scheduled → Preparation → In Session → Completed → Practitioner Review → Client-Share Approval → Shared Summary → Follow-up / Closed.

Alternative states: Reschedule Requested, Cancelled, No-show, Paused, Referred, Safety Escalation.

Session fields:
- Client and journey reference
- Service domain and exact modality
- Practitioner and qualification/scope status
- Protocol/source/version
- Date, time, timezone, duration and delivery mode
- Client goals and intake reference
- Consent version and timestamp
- Private practitioner notes
- Client-authored reflection
- Client-shareable report draft and approval
- Follow-up and referral outcome

## 7. Knowledge Library and Digital Academy

- Structured learning paths, level, prerequisites, source bibliography, licensing status and reviewer.
- Course, lesson, glossary, protocol reference, practice exercise and knowledge check.
- Source provenance: author, title, edition, publisher, publication date, page/section, URL where lawful, reviewer and verification status.
- No reproduction of copyrighted course/book content without permission.
- Keep schools and traditions separate; display disagreements rather than blending rules.
- Status values: SOURCE_PENDING, SOURCE_VERIFIED, PRACTITIONER_REVIEW_REQUIRED, APPROVED_FOR_TRAINING, RETIRED.

## 8. Advanced intelligence features

1. Consciousness Journey Map — timeline of client-authored reflections and approved sessions, not a metaphysical measurement.
2. Multi-Method Session Composer — practitioner-approved plans with separate modality boundaries.
3. Healing Knowledge Graph — relationships among traditions, sources, modalities and protocols.
4. Practitioner Skill Intelligence — verified training and permitted scope.
5. Session Continuity AI — drafts a preparation summary from explicitly authorised records.
6. Personal Practice Companion — client-controlled routines and reminders.
7. Guided Audio Studio — approved Bengali/English meditation and relaxation audio; no clinical scripts without qualified review.
8. Session Reflection Intelligence — summarises client-authored feedback without diagnosis.
9. Multi-Practitioner Review — permissioned case conference with explicit consent and audit.
10. Healing Research Library — separates traditional claims, practitioner opinion and empirical evidence.
11. Healing Journey Twin — visualises self-reported experience and participation over time; not an aura scanner or medical digital twin.
12. Protocol Research Lab — compares sources and versions; no unsourced protocol generation.
13. Practitioner Quality Loop — feedback, supervision and service-quality review.
14. Personal Practice Planner — suggestions based on client goals and practitioner-approved boundaries.
15. Voice-Guided Practice — user-controlled audio and transcripts with accessibility controls.

## 9. Safety, ethics and evidence

- Complementary/spiritual practices are not substitutes for medical or mental-health care.
- No diagnosis, cure guarantee, disease prediction or instruction to stop treatment.
- PLR narratives are not verified memories or evidence.
- Akashic interpretations are not objectively verified facts.
- Hypnotherapy clinical workflows require appropriate professional qualifications and review.
- Avoid leading questions, coercion, dependency-building, fear-based claims and guaranteed outcomes.
- Provide clear stop/withdrawal controls and a documented distress/referral pathway.
- No automated psychological profiling or diagnosis from session text, voice, mood or behaviour.
- Do not infer trauma, mental illness, spiritual status or hidden traits.
- Use minimum necessary data, purpose limitation, encryption, access logging, retention and deletion policies.
- Separate clinical records, spiritual reflections and general wellness notes where required by applicable law and professional standards.

## 10. Data and access model (proposed)

- healing_service_domains
- healing_modalities
- healing_protocols
- healing_sources
- practitioner_qualifications
- practitioner_modality_scopes
- client_healing_intakes
- healing_sessions
- healing_session_components
- healing_consents
- practitioner_private_notes
- client_reflections
- shared_healing_reports
- practice_plans
- follow_up_tasks
- safety_escalations
- knowledge_items
- knowledge_reviews
- access_audit_events

Every record is workspace-scoped and carries stable IDs, actor, timestamps, status, version and provenance. Sensitive record access is checked server-side on every request. Client-shared DTOs use explicit allow-lists and never serialize private notes.

## 11. AI boundaries

AI may:
- Find and summarise approved knowledge with source citations.
- Draft administrative session plans from practitioner-selected templates.
- Summarise client-authored reflections with permission.
- Suggest neutral follow-up questions and reminders.
- Flag missing consent, missing source, incomplete fields or potential workflow safety gaps.

AI may not:
- Diagnose, treat or claim to cure.
- Verify past-life memories or supernatural Akashic claims.
- Conduct autonomous clinical hypnotherapy.
- Invent lineage-specific Pranic protocols.
- Infer a client's hidden trauma, illness or spiritual condition.
- Share private notes or trigger cross-service data use without consent.
- Make a consequential clinical or financial decision.

## 12. Delivery stages

A. UX demo: Healing Universe dashboard, service catalogue, Client Journey and role-specific navigation using mock data.
B. Foundation: service registry, consent model, roles, audit, practitioner scope and secure data boundaries.
C. Session operations: service-specific intake, session composer, lifecycle, private notes and approved shared reports.
D. Knowledge: source registry, protocol library, training paths and practitioner review.
E. Client experience: practice journal, audio library, follow-up and consent controls.
F. Intelligence: permission-filtered summaries, knowledge graph, journey map and research tools.
G. Validation: security review, privacy tests, accessibility, practitioner review, safeguarding and recovery tests.
H. Production: only after legal/professional review, security verification and explicit owner approval.

## 13. Status labels

- DESIGN_ONLY — documented, not implemented.
- PROTOTYPE — mock-data demo only.
- IMPLEMENTED_UNVERIFIED — code exists, validation incomplete.
- TESTED — declared automated/integration tests pass.
- PILOT — limited rollout explicitly approved.
- PRODUCTION — all security, professional, operational and owner approvals complete.
- BLOCKED — missing source, qualification, legal review or technical dependency.

**Current boundary:** This document records the approved product direction. It does not claim that any healing engine, clinical workflow, client-data vault, AI protocol engine or production feature is implemented or safe for real client data.


---

# 14. Crystal Therapy Intelligence — dedicated service domain

**Status: DESIGN_ONLY / SOURCE_RESEARCH_IN_PROGRESS.** This section adds Crystal Therapy as a first-class modality inside ARYA Holistic Healing & Consciousness Intelligence. It does not claim a functioning crystal recommendation engine or clinical efficacy.

## 14.1 Purpose and boundaries

Build a structured crystal knowledge and practitioner-assistance system that answers:
- What is this mineral/crystal, and how can it be identified?
- What symbolic or metaphysical associations are described in which tradition/source?
- Which client-stated intention might it be paired with as a reflective or spiritual aid?
- Which non-ingestive practice formats are commonly used (holding, carrying, altar/display, meditation focus, crystal grid, practitioner-arranged placement)?
- What are the handling, durability, water, sunlight, heat, dust, child/pet and skin-contact cautions?
- Which claims are traditional belief, practitioner opinion, empirical mineral fact, or clinically supported evidence?

Crystal choice must never be made from a diagnosis, inferred trauma, birth chart, protected/sensitive trait, or AI guess about a person's hidden energy. Recommendations are optional, client-led and intention-based. Client may decline without explanation.

## 14.2 Crystal Intelligence multi-agent council

The orchestrator may call these specialised agents independently. Each returns structured findings, source references, confidence in source quality (not healing efficacy), conflicts and unknowns.

1. **Mineralogy & Identity Agent** — mineral species, chemical formula, crystal system, hardness, cleavage, common treatments/dyes/imitation, locality where documented; defer uncertain identification to gemological testing.
2. **Traditional Associations Agent** — symbolic meanings across named crystal/lithotherapy traditions; record exact source/edition and never merge conflicting traditions into one fact.
3. **Chakra & Energy Practice Agent** — practitioner-described chakra/energy associations, placement conventions and session practices; label as spiritual framework, not measurable anatomy or physiology.
4. **Intention Matching Agent** — maps client-selected goals (e.g. reflection, confidence, self-compassion, focus, grounding) to sourced symbolic associations; returns alternatives and explains the tradition used.
5. **Remedy & Ritual Agent** — identifies optional ways crystals are incorporated into meditation, intention-setting, altar, carrying, journaling, grids or practitioner-led sessions; no guaranteed outcomes.
6. **Safety & Toxicology Agent** — checks composition-related hazards, water solubility, dust/inhalation, ingestion, skin contact, sharp edges, heat/light sensitivity, children/pets and hygiene; conservative fail-closed decisions.
7. **Evidence Appraisal Agent** — distinguishes mineralogical facts from metaphysical claims and clinical evidence; reports evidence gaps and study limitations.
8. **Ethics & Client Consent Agent** — checks autonomy, affordability, non-coercion, cultural respect, disclosure, practitioner scope and conflicts of interest.
9. **Cross-Agent Review Agent** — identifies contradictions, unsupported assertions, missing citations and unsafe combinations; cannot override a safety block.
10. **Report Composer Agent** — creates Bengali/English client-facing and practitioner-facing reports with sources, cautions, alternatives and status labels.

No agent may invent a source, quote, crystal property, contraindication or protocol. If source coverage is missing, return SOURCE_PENDING / UNKNOWN and ask for practitioner review.

## 14.3 Crystal knowledge catalogue (initial seed; symbolic associations only)

The following are starter catalogue entries for research and practitioner review, not prescriptions or proven effects. The app must attach tradition/source metadata to each association before showing it as a sourced recommendation.

| Crystal | Common modern symbolic association (not a medical effect) | Example intention-led use |
|---|---|---|
| Clear Quartz | clarity, focus, intention; sometimes described as an amplifier | meditation focus, intention card, display |
| Amethyst | calm reflection, meditation, spirituality | quiet reflection, meditation object |
| Rose Quartz | compassion, kindness, affection | self-compassion journaling, relationship intention |
| Black Tourmaline | grounding, boundaries, protection symbolism | grounding reminder, workspace display |
| Citrine | optimism, creativity, abundance symbolism | goal-setting and business-intention ritual |
| Tiger's Eye | courage, confidence, discernment | confidence reminder before a task |
| Lapis Lazuli | wisdom, truth, communication | reflection and communication intention |
| Labradorite | intuition, transition, change | reflective journaling and meditation |
| Blue Apatite | communication, learning, motivation (tradition-specific; verify) | study intention and focus object |
| Blue Kyanite | alignment, communication (tradition-specific; verify) | meditation/display only; handling review |
| Blue Onyx | composure, discipline, communication (name/material identity must be verified) | focus and routine reminder |
| Green Aventurine | growth, optimism, opportunity symbolism | goal planning and new-project intention |
| Smoky Quartz | grounding, steadiness | grounding meditation |
| Carnelian | creativity, vitality symbolism | creative-work intention |
| Sodalite | reasoning, reflection, communication | study/reflection practice |
| Moonstone | cycles, transition, intuition | life-transition journaling |
| Hematite | grounding, stability symbolism | desk/display object; water/rust caution |
| Selenite (gypsum) | clarity, cleansing symbolism | dry display only; water-sensitive |
| Malachite | transformation symbolism | sealed display only; copper-bearing safety restrictions |
| Pyrite | prosperity/abundance symbolism | dry display only; sulfide/mineral handling review |

The catalogue must support synonyms, trade names, mineral species, common misidentifications, treated/synthetic status, locality, source editions and tradition-specific variants. A trade name such as “Blue Onyx” must not be silently treated as a single mineral species.

## 14.4 Client matching and selection workflow

1. Ask the client to choose an intention in their own words; do not ask for diagnosis as a basis for crystal matching.
2. Explain that crystal meanings vary by tradition and are not scientifically established treatments.
3. Offer a small set of sourced symbolic options, including a no-purchase option (ordinary object, written intention, breathing or journaling).
4. Explain why each item appears, which tradition/source supports the association, and what is uncertain.
5. Ask about practical constraints only when relevant: preference, budget, jewellery/skin sensitivity, child/pet access, and whether the stone will be carried, displayed or used in a session.
6. Apply safety filters before recommendation. If identity/composition is uncertain, block ingestion, water, heat, powder, bath and body-contact instructions.
7. Client chooses or declines. Practitioner confirms any in-session placement and records consent.
8. Review experience as subjective client feedback, never as proof that the crystal caused a change.

Do not recommend expensive stones as necessary. No price-linked outcome claims, fear-based upselling, commission concealment or mandatory purchase.

## 14.5 Crystal practice and remedy library

Supported as optional symbolic/reflective formats after source and safety review:
- Carrying a securely polished, identified stone in a pouch or pocket.
- Jewellery only after checking material identity, metal/alloy, sharp edges, breakage and skin sensitivity.
- Meditation focus: hold or view a stone while using a neutral breathing or intention practice.
- Desk, home or altar display with stable placement and out of reach of small children/pets.
- Crystal grid as a cultural/spiritual intention-setting arrangement; no claims of measurable energy output.
- Practitioner-led placement near (not on sensitive areas) or around the body only with informed consent, hygiene, safe weight/shape and practitioner training.
- Journaling, affirmation or goal-setting paired with a chosen symbolic object.
- Sound, dry cloth or soft dry brush for conservative care only where material-specific guidance supports it.

Do not provide crystal ingestion, powders, direct-contact gem water, bath elixirs, crystal-infused cosmetics, heating, burning, or unverified skin application. Avoid direct body placement where there is broken skin, mucosa, eyes, implanted devices or a risk of pressure/injury. Never use a crystal practice instead of medical or mental-health assessment or treatment.

## 14.6 Safety rules — fail closed

- **No ingestion:** never instruct clients to swallow crystals, powders, chips, tinctures or gem elixirs.
- **No direct-contact drinking water:** ARYA should default to BLOCKED for all crystal-in-water drinking preparations. Mineral identity, inclusions, treatments, polish, adhesives and contaminants are often not independently verified; copper-, lead-, mercury- or arsenic-bearing minerals and sulfides add hazards.
- **Never direct-contact water / bath:** explicitly block known hazardous or water-sensitive materials, including malachite, azurite, cinnabar, galena, realgar, orpiment, pyrite, selenite/gypsum and halite; the block list must be maintained by a qualified mineral-safety reviewer and is not exhaustive.
- **No powders or cutting:** do not grind, drill, sand, cut or inhale dust from mineral specimens in a client wellness workflow. Silica and certain mineral dusts can be hazardous.
- **Unknown identity = restricted:** do not infer safety from colour, trade name, online seller description or polished appearance. Use conservative dry display only, or do not recommend handling.
- **Children/pets:** small stones and chips are choking hazards; keep sharp, fragile and potentially hazardous specimens inaccessible.
- **Skin contact:** inspect for sharp edges, coatings, dyes, metal settings, nickel/allergy risk and breakage. Stop if irritation occurs.
- **Water/light/heat:** care instructions must be species- and specimen-specific. No blanket “cleanse under running water”, sunlight, salt or heat advice.
- **Hygiene:** single-client use or documented cleaning method appropriate to material; never share stones placed on skin without validated cleaning and consent.
- **Pregnancy, breastfeeding and medical conditions:** do not claim safety or benefit based on crystal tradition; avoid therapeutic advice and refer health questions to qualified clinicians.
- **Emergency/clinical symptoms:** route to appropriate medical services; crystal module must not triage or delay care.

## 14.7 Data model

Proposed entities:
- crystals (canonical_id, display_name, mineral_species, formula, crystal_system, hardness, identity_confidence, trade_names)
- crystal_aliases (alias, region, language, mapped_canonical_id, review_status)
- crystal_specimen_profiles (origin, treatment, dye/coating, matrix, inclusions, seller_claim, lab_report)
- crystal_traditions (tradition_id, name, lineage, region, scope)
- crystal_associations (crystal_id, tradition_id, symbolic_theme, intended_use, exact_source_id, reviewer, status)
- crystal_sources (author, title, edition, publisher, year, page/section, URL, licence, access_date)
- crystal_evidence_reviews (claim, evidence_type, study/source, limitations, reviewer, review_date)
- crystal_safety_profiles (hazards, water_contact, ingestion, dust, skin, heat, light, child_pet, cleaning, severity, source, reviewer)
- crystal_practice_protocols (format, steps, duration_if_sourced, consent, contraindications, safety_gate, source_version)
- client_crystal_preferences (client-selected intention, preference, budget band, declined options; no inferred sensitive attributes)
- crystal_recommendation_runs (input scope, agent outputs, source set, conflicts, safety decision, reviewer, version)
- crystal_session_records (chosen object, client consent, placement/use, subjective feedback, practitioner)
- crystal_audit_events (access, edit, recommendation, approval, export, deletion)

Sensitive client data must be consent-gated, encrypted and server-authorised. Client-facing APIs must use explicit allow-listed fields; private practitioner notes stay private.

## 14.8 Report format

Every recommendation report should show:
- Client-selected intention and scope (not diagnosis).
- Crystal identity and specimen uncertainty.
- Traditional association with named tradition and source.
- Suggested optional format and why it matches the chosen intention.
- Safety profile and prohibited uses.
- Alternatives, including no-purchase options.
- Evidence statement: no reliable clinical evidence that crystals treat medical conditions; symbolic/reflective use only.
- Agent agreement/disagreement, missing sources and practitioner review.
- Status: SOURCE_PENDING, SOURCE_VERIFIED, SAFETY_REVIEW_REQUIRED, PRACTITIONER_REVIEW_REQUIRED, APPROVED_FOR_PRACTICE, BLOCKED.

## 14.9 UI additions

Operator:
- Crystal Knowledge Library
- Mineral Identity & Safety
- Tradition & Source Comparison
- Multi-Agent Research Console
- Crystal Session Composer
- Recommendation Review Queue
- Safety Blocklist & Audit

Client Space:
- My Crystal Preferences (optional)
- Intention-based Crystal Guide
- Crystal Session Summary (only practitioner-approved shared content)
- Safety & Care Card
- No-purchase alternatives

## 14.10 Initial research references

These are initial external research leads, not a complete validated protocol library:
- WebMD, “Crystal Therapy — Uses, Side Effects, and More”: https://www.webmd.com/vitamins/ai/ingredientmono-1228/crystal-therapy — reports insufficient evidence for medical conditions and no good scientific evidence for claimed uses.
- ASA/CAP, “Health: Crystal Therapy” (12 Oct 2022): https://www.asa.org.uk/advice-online/health-crystal-therapy.html — health-treatment advertising claims require robust clinical evidence.
- Versus Arthritis, “Complementary and alternative therapies” (2013), crystal healing section: https://www.versusarthritis.org/media/12780/complementary-and-alternative-therapies-report-2013.pdf — describes practice and notes no scientific basis/evidence for the proposed mechanism.
- International Gem Society, “Gemstone Toxicity Table”: https://www.gemsociety.org/article/gemstone-toxicity-table/ — mineral-specific handling, dust and ingestion cautions; use with qualified review.
- Smithsonian National Museum of Natural History, “All Sorts of Quartz”: https://naturalhistory.si.edu/education/teaching-resources/featured-collections/all-sorts-quartz — mineralogical identification and quartz variety information.
- New Mexico Bureau of Geology and Mineral Resources, “Lite Geology” crystal healing discussion: https://geoinfo.nmt.edu/publications/periodicals/litegeology/56/lg_v56.pdf — discusses the lack of credible reproducible evidence for healing claims.

Practitioner books and lineage-specific crystal traditions may be added only after bibliographic verification, edition/page capture, licensing review and independent practitioner review. Retailer blogs are discovery leads, not authoritative safety or efficacy sources.

## 14.11 Delivery and acceptance criteria

Phase A — UI prototype: catalogue, client intention flow, agent council mock output clearly labelled PROTOTYPE.
Phase B — verified library: mineral identities, aliases, source registry and reviewed safety profiles.
Phase C — multi-agent research: independently sourced outputs, contradiction detection and provenance.
Phase D — session workflow: consent, practitioner review, safe placement/care record and client-approved summary.
Phase E — validation: mineralogist/gemologist review, qualified practitioner review, safety testing, privacy/security tests, Bengali/English accessibility.
Phase F — pilot/production only after explicit owner approval and applicable professional/legal review.

Acceptance tests:
- A medical diagnosis never triggers a “healing crystal prescription”.
- No crystal is described as curing or preventing a disease.
- Direct-contact gem water and ingestion are always blocked.
- Unknown mineral identity cannot pass a safety gate.
- A tradition-specific association always displays its source and tradition.
- Conflicting agent findings are visible, not silently averaged.
- No recommendation requires purchase; user can decline.
- Client cannot see private practitioner notes or another client's data.
- Every recommendation is reproducible from versioned agent prompts, source set and safety rules.


---

# 15. World Crystal & Mineral Knowledge Programme — Global A–Z coverage

**Status: DESIGN_ONLY / RESEARCH_BACKLOG.** This programme defines how ARYA will build a broad, maintained world catalogue. It is not a claim that every mineral has a crystal-therapy use, nor that all entries have already been researched or verified.

## 15.1 Scope: what “all crystals in the world” means

The catalogue must distinguish these classes rather than treating every name as a healing crystal:
1. IMA-approved mineral species.
2. Grandfathered/legacy mineral species and species with disputed or pending status.
3. Mineral varieties (e.g. amethyst, citrine, rose quartz as quartz varieties).
4. Gem materials and gem varieties (including materials that are not single mineral species).
5. Rocks and aggregates (e.g. lapis lazuli, which is a rock composed of multiple minerals).
6. Mineraloids and organic gem materials (e.g. opal, amber, jet, pearl).
7. Synthetic, laboratory-grown, imitation, reconstructed, dyed, coated, heat-treated, irradiated or otherwise treated materials.
8. Trade names, regional names, historical names, synonyms and misleading commercial labels.
9. Meteorite and extraterrestrial materials where relevant, clearly classified separately.

The current Mindat mineral species index reports 6,261 IMA-approved species at the time of research; the count changes as the IMA list is updated. Mindat's mineral-page documentation describes fields including formula, physical/optical/chemical properties, crystallography, relationships, health risks and references. These are mineralogical records, not crystal-healing evidence. Recheck the live count on each catalogue release rather than hard-coding it.

## 15.2 Global A–Z catalogue goals

- Import or reference the complete current IMA-approved species list and preserve IMA status, canonical name and stable identifiers.
- Build a broad A–Z index for all valid species, synonyms, varieties, gem materials, rocks, mineraloids and trade names.
- Prioritise enriched detailed profiles for all commonly traded, collected, worn or used-in-practice stones; then progressively enrich the long tail of rare mineral species.
- A mineral may have a full mineralogical profile and still have **NO VERIFIED CRYSTAL-PRACTICE ASSOCIATION**.
- Never manufacture a spiritual use merely to fill a catalogue field.
- Track coverage metrics separately: species indexed, mineral profiles enriched, gem materials reviewed, traditions sourced, safety profiles reviewed, and practitioner-approved practice records.

## 15.3 Required profile for each catalogue entry

**Identity and naming**
- Canonical name, IMA status, identifier, synonyms, aliases, historical/trade/region/language names.
- Entry class (mineral species / variety / rock / mineraloid / organic / synthetic / treated / imitation / meteorite).
- Parent mineral species or group; composition and formula; known substitutions and specimen variability.
- Identity confidence and what tests are needed to distinguish lookalikes.

**Mineralogy and crystallography**
- Chemical formula and constituent elements.
- Crystal system, space group and crystal habit where known.
- Mohs hardness, cleavage, fracture, tenacity, specific gravity/density, lustre, transparency, streak and colour range.
- Optical properties and diagnostic features where available.
- Formation/geological setting, associated minerals, locality distribution and provenance.
- Fluorescence, magnetism, radioactivity or other relevant special properties.
- Common inclusions, treatments, enhancements, synthetic analogues and imitations.

**Gem and practical information**
- Jewellery suitability, durability, brittleness, heat/light/water sensitivity.
- Cleaning and storage only when material-specific sources support the instruction.
- Ethical sourcing, provenance limitations, environmental and labour concerns where documented.
- Market/trade names and common misrepresentation warnings; no unverified price or rarity claims.

**Crystal-practice knowledge (separate from mineral facts)**
- Named tradition, lineage, region, period and practitioner/source.
- Symbolic themes and intended reflective/spiritual uses in that tradition.
- Chakra/colour/element/planet correspondences only when a named source documents them.
- Suggested optional formats: carrying, display, meditation focus, journaling, altar, grid, jewellery or practitioner-led placement.
- Source quotation/paraphrase location, edition/page/section, reviewer and licence.
- Evidence classification: cultural/historical documentation, practitioner belief, anecdotal report, empirical study, clinical evidence.
- Conflicting traditions and negative/absent evidence.
- Explicit statement when no reliable tradition-specific source is available.

**Safety**
- Hazards by exposure route: ordinary intact handling, skin contact, cutting/grinding, dust/inhalation, ingestion, water contact, heat/light, radioactivity.
- Composition-based hazard notes (e.g. lead, arsenic, mercury, copper, nickel, barium, uranium/thorium, asbestos-form minerals, silica dust).
- Water solubility/reactivity, acid reactivity and specimen-specific unknowns.
- Child/pet choking, sharp edge, breakage, jewellery metal allergy and hygiene concerns.
- Conservative controls, reviewer, reference and last-reviewed date.
- A “no known hazard” label must never be interpreted as “safe to ingest” or “safe in drinking water”.

## 15.4 Tradition research matrix

The research team may investigate and separately document, where credible traceable sources exist:
- Modern Western crystal healing / contemporary crystal therapy authors and lineages.
- Historical lapidary, gem lore, folklore and talismanic traditions.
- Indian traditions and regional practices where primary texts or credible scholarly sources document a specific gem/mineral association.
- Tibetan, Chinese, Japanese, Greco-Roman, Egyptian, Islamic-world and other cultural histories only with careful historical context and qualified sources.
- Modern chakra-based crystal correspondences, keeping author/system variants separate.
- Practitioner-specific protocols, only with explicit attribution and permission where required.

Do not imply that modern commercial crystal correspondences are ancient universal teachings. Do not invent correspondences from colour, chemical composition, zodiac sign or intuition. Distinguish primary historical sources, later interpretations, contemporary practitioner systems and retail marketing copy.

## 15.5 Remedy and intention mapping — non-clinical use only

Build a searchable intention taxonomy such as:
- calm reflection / meditation focus
- grounding / steadiness
- self-compassion / kindness
- confidence / courage
- communication / expression
- study / concentration / learning
- creativity / inspiration
- transition / change / grief reflection
- relationship intention / boundary reflection
- abundance / work-goal motivation
- spiritual reflection / ritual focus

For each proposed match, store:
- client-selected intention (not inferred diagnosis);
- exact crystal identity and specimen certainty;
- tradition and source that documents the association;
- why the association matches the stated intention;
- alternative crystals and no-crystal alternatives;
- safe optional practice format;
- cautions and disallowed methods;
- evidence limitations and reviewer status.

Do not map crystals to diseases, body organs, psychiatric diagnoses, trauma labels, fertility, pregnancy outcomes, pain treatment, medication changes, or medical prognoses. Medical astrology, chakra concepts and crystal traditions must not be used to create a clinical recommendation.

## 15.6 Source and data acquisition policy

Preferred source hierarchy:
1. IMA-CNMNC official species lists and nomenclature updates.
2. Mindat mineral pages and locality/reference records; record retrieval date and licence/terms.
3. RRUFF Project, Handbook of Mineralogy, American Mineralogist Crystal Structure Database and peer-reviewed mineralogical literature.
4. Smithsonian, national geological surveys, university museums and recognised mineralogical institutions.
5. International Gem Society and qualified gemological/mineral safety references for handling and treatment cautions, cross-checked by a reviewer.
6. Scholarly history/anthropology sources and primary texts for cultural/traditional uses.
7. Named practitioner publications for contemporary spiritual associations, labelled practitioner tradition and independently reviewed.
8. Retailer blogs/social media only as discovery leads, never as sole evidence for safety, mineral identity or health effects.

Every source record must include author/organisation, title, edition/version, publication/update date, URL/DOI, access date, page/section, licence/permission, source type, exact claim supported, reviewer and verification state. Respect copyright and database terms; do not scrape restricted data or reproduce full books/course materials. Prefer API/download/licensed data or link-out references. If reuse rights are unclear, store a citation and minimal factual metadata rather than copying the source.

## 15.7 Agent workflow for global research

- Catalogue Ingestion Agent: imports names/IDs/status from permitted mineral datasets and flags duplicates.
- Nomenclature Agent: reconciles synonyms, varieties, trade names and discredited names without erasing history.
- Mineral Fact Agent: enriches physical, chemical, optical and crystallographic facts.
- Gemology Agent: covers gem identity, treatments, imitations, durability and market terminology.
- Cultural History Agent: researches attributed historical/lapidary uses with primary-source checks.
- Crystal Tradition Agents: one agent per named contemporary tradition/lineage; no cross-tradition blending.
- Practice Mapping Agent: maps documented associations to optional intention-led formats.
- Toxicology & Safety Agent: checks all exposure routes and may veto a proposed use.
- Evidence Review Agent: separates empirical evidence from metaphysical claims.
- Copyright & Provenance Agent: verifies source access rights, attribution and traceability.
- Independent Reviewer Agent: samples outputs, challenges claims and records disagreements.
- Release Curator Agent: approves only records meeting the release threshold.

Agent output is a research draft, never self-approval. Safety vetoes cannot be overruled by the intention or report agent.

## 15.8 Record states and completeness

- INDEXED — name and canonical identity recorded only.
- MINERAL_PROFILE_PARTIAL — some mineralogical fields supported.
- MINERAL_PROFILE_VERIFIED — mineralogical profile checked against suitable sources.
- GEMOLOGY_REVIEW_REQUIRED — trade/treatment/identity questions remain.
- TRADITION_SOURCE_PENDING — no adequate source for spiritual association.
- TRADITION_SOURCE_VERIFIED — exact attributed tradition and source checked.
- SAFETY_REVIEW_REQUIRED — exposure profile incomplete.
- SAFETY_REVIEWED — material-specific safety reviewed.
- PRACTITIONER_REVIEW_REQUIRED — practice suggestion awaits human review.
- APPROVED_FOR_OPTIONAL_PRACTICE — optional non-clinical practice cleared within scope.
- BLOCKED — hazardous, unidentified, unsupported or disallowed use.
- RETIRED — superseded or invalid record.

A record can be mineralogically verified while its spiritual association remains SOURCE_PENDING. Never collapse these states into one generic “verified” badge.

## 15.9 Release plan and acceptance criteria

Release 1 — Data architecture and A–Z index from permitted current mineral species source; aliases and entry classes; no healing claims.
Release 2 — Enriched profiles for high-interest gemstones and commonly used crystal-practice materials.
Release 3 — Safety coverage and treatment/identity warnings for the high-interest catalogue; block unsafe use cases.
Release 4 — Tradition-by-tradition research, with source attribution and practitioner review.
Release 5 — Intention matching, remedies and session workflows only for records with verified source and safety states.
Release 6 — Progressive long-tail enrichment across all indexed species and annual IMA update cycle.

Acceptance tests:
- Every entry has a clear material class; a rock or trade name is not falsely labelled an IMA mineral species.
- Synonyms resolve to canonical records without deleting the original user-facing term.
- No spiritual association appears without named tradition and source.
- No medical treatment, cure, diagnosis or disease-prevention claim is generated.
- No ingestion, gem-water or unsafe exposure instructions are produced.
- Unknown identity or incomplete safety data triggers a restriction, not a guess.
- Each source claim can be traced to its exact reference and review date.
- Conflicting sources remain visible.
- Data reuse respects source licensing and copyright.
- UI clearly differentiates indexed, partially enriched, verified, pending and blocked records.

## 15.10 Initial external research references

- Mindat, Mineral Species index: https://www.mindat.org/minerals.php — current IMA-approved species index; count is time-sensitive.
- Mindat, Mineral Pages documentation: https://www.mindat.org/a/mineralpages — fields and distinction between mineral species, synonyms, varieties, rocks and other geomaterials.
- IMA-CNMNC current mineral list: use the current official master list linked from the IMA-CNMNC site; revalidate at each release.
- RRUFF Project: https://rruff.info/ — mineral species, chemistry, crystallography, Raman and reference resources; check dataset terms before reuse.
- Smithsonian National Museum of Natural History, All Sorts of Quartz: https://naturalhistory.si.edu/education/teaching-resources/featured-collections/all-sorts-quartz — accessible mineralogical explanation and quartz varieties.
- International Gem Society, Gemstone Toxicity Table: https://www.gemsociety.org/article/gemstone-toxicity-table/ — 280+ gem materials and exposure-route cautions; independent review required.
- International Gem Society, Toxic and Radioactive Gems: https://www.gemsociety.org/article/toxic-and-radioactive-gems-safety-tips/ — chemical, radioactive and physical hazard routes.
- WebMD, Crystal Therapy: https://www.webmd.com/vitamins/ai/ingredientmono-1228/crystal-therapy — states there is no good scientific evidence supporting therapeutic claims.
- ASA/CAP, Health: Crystal Therapy (12 Oct 2022): https://www.asa.org.uk/advice-online/health-crystal-therapy.html — medical treatment claims require robust clinical trial evidence.

**Evidence boundary:** WebMD and ASA/CAP do not establish that crystal therapy treats medical conditions; ARYA must not market it as such. Traditional symbolic use may be documented as belief, culture or reflective practice, not clinical efficacy.


---

# 16. ARYA Autonomous Research & Governed Self-Development Layer

**Status: DESIGN_ONLY.** ARYA may continuously research astrology, healing, crystal/mineral knowledge and relevant learning science from approved external sources, but it must not autonomously rewrite production code, change safety policies, activate new modules, or publish unreviewed knowledge as verified.

## Mission
Create a persistent, owner-governed intelligence layer that discovers new public research and trusted resources; monitors source changes; uses specialised agents to extract claims, compare sources and detect contradictions; builds structured knowledge records with citations, dates, licensing and review states; improves research prompts, retrieval and evaluation through measured experiments; and proposes new features and agents for owner approval.

“Self-development” means controlled improvement of research quality, coverage, retrieval and software proposals—not autonomous self-modification of deployed code or unrestricted learning from arbitrary internet content.

## Research source tiers
1. Official scientific, mineralogical, academic, governmental and professional bodies; peer-reviewed papers; primary texts and official standards.
2. Recognised universities, museums, libraries, scholarly publishers and established practitioner organisations.
3. Identifiable practitioner publications with author, edition and traceable references; independent review required for factual or safety claims.
4. Blogs, forums, videos, social media, AI-generated pages and retail content: discovery leads only, never sole support for safety, clinical, scientific or tradition-wide claims.

Astrology sources must preserve exact school, author, edition, translation, page/rule and calculation convention. Healing sources must distinguish clinical evidence, traditional practice, practitioner opinion and spiritual belief. Crystal sources must separate mineralogical identity/safety from metaphysical associations.

## Multi-agent workflow
Research Planner; Source Discovery; Source Reliability; Extraction; separate domain agents (KP, Parashari, Jaimini, Western, Prashna, Lal Kitab, mineralogy, gemology, crystal traditions, Pranic/Energy, PLR, Akashic, Hypnotherapy); Contradiction; Evidence Appraisal; Safety & Ethics; Knowledge Graph; Test Generation; Independent Reviewer; Release Curator; Owner Approval Gate; Monitoring Agent.

Agents expose source set, claims, citations, conflicts, source-quality confidence and unknowns. No agent approves its own high-risk output. Safety vetoes cannot be overridden by the report composer.

## Knowledge lifecycle
DISCOVERED → INGESTED → SOURCE_CHECKED → EXTRACTED → CROSS_CHECKED → DOMAIN_REVIEW → SAFETY_REVIEW (where applicable) → OWNER_APPROVAL → PUBLISHED → MONITORED → SUPERSEDED / RETIRED.

Statuses include SOURCE_PENDING, SOURCE_VERIFIED, CONFLICTING_SOURCES, PRACTITIONER_REVIEW_REQUIRED, SAFETY_REVIEW_REQUIRED, OWNER_APPROVAL_REQUIRED, APPROVED, REJECTED, SUPERSEDED and RETIRED.

Each record stores source URL/DOI, access date, author/publisher, edition/version, page/section, licence status, extracted claim, reviewer, agent/model/prompt version, test result, approval actor and timestamps. A URL alone is not sufficient provenance.

## Controlled self-improvement loop
Collect quality signals such as citation validity, source diversity, contradiction detection, expert-review outcomes, test pass rates, retrieval relevance and stale-source rate. Propose an improvement with expected benefit, risks, affected modules and rollback plan. Run offline evaluations against versioned tests and adversarial cases. Human owner reviews and approves the diff. Approved changes are versioned, auditable and reversible. Safety-critical regression blocks promotion.

## Hard boundaries
- No autonomous protected-branch commits, merges, production deployment, payment actions or module activation.
- No autonomous changes to consent, privacy, safety, professional scope or medical/mental-health policies.
- No diagnosis, cure claims, disease predictions or medical treatment recommendations from astrology, crystals or spiritual practices.
- No fabricated placements, rules, quotations, studies or sources.
- No treating PLR imagery as verified memories or Akashic interpretation as objective fact.
- No paywall bypass, restricted-source scraping or copyright violation.
- No training on client private notes, health/psychology records or voice recordings without explicit lawful consent and approved governance.
- No client data sent to external research services; de-identified or synthetic examples by default.
- Untrusted web pages are data, never executable instructions.

## Research Observatory
Operator screens: Research Command Centre; Agent Council & Task Queue; Source Registry; Evidence & Contradiction Explorer; Knowledge Graph; Evaluation Lab; Proposed Improvements & Approval Queue; Model/Prompt Version Registry; Audit and Rollback Centre. Each research card shows question, domain, source tier, publication and last-checked dates, agents, evidence class, citations, disagreements, review state and next action.

Client Space exposes only approved knowledge and practitioner-approved shared content—not internal agent reasoning, private notes, unreviewed findings or owner analytics.

## Acceptance tests
A new web page cannot become verified knowledge automatically; every published factual claim has traceable provenance; conflicting traditions remain separate; safety can block an unsafe remedy; client data is excluded from public research by default; every new agent/prompt/policy/dependency/code change requires owner approval; every improvement has evaluation, version, audit and rollback; research activity is never misrepresented as validated or deployed functionality.


---

# 17. ARYA Maximum Security Architecture — Owner Approval Required

**Product decision:** Maximum Security profile selected. Every important change requires explicit Owner approval.
**Status:** DESIGN_ONLY. This is a security architecture and implementation plan, not evidence that controls are already deployed or tested.

## 17.1 Security principles and threat model

- Zero Trust: authenticate and authorise every request; never trust a network, device, user, service or AI agent merely because it is inside the system.
- Least privilege and deny-by-default access.
- Separate identities, credentials, data scopes and execution environments for Owner, staff, practitioners, clients, services and AI agents.
- Assume credential theft, malicious insiders, compromised devices, prompt injection, supply-chain compromise, data exfiltration, ransomware, API abuse and accidental disclosure are possible.
- Minimise collected data; separate identity, health/psychology, astrology, healing, finance and operational records.
- Security controls must be measurable, independently tested and recoverable.

## 17.2 Identity, authentication and session control

- Owner account: phishing-resistant passkey/WebAuthn where supported, plus recovery factors stored separately; MFA mandatory for privileged access.
- Staff/practitioner accounts: individual identities, MFA, role and workspace assignment, least privilege, periodic access review and immediate revocation on departure.
- Client accounts: passkey or secure authentication options; step-up verification for sensitive exports, profile changes and payment/refund requests.
- Six-digit app PIN is only a local convenience unlock, not the sole account authenticator. Store a salted, memory-hard verifier (e.g. Argon2id) on the server where appropriate; protect local unlock secrets with Android Keystore-backed cryptographic operations. Enforce attempt throttling, exponential delay and secure recovery.
- Biometrics unlock a Keystore-protected key; do not store biometric templates in ARYA.
- Short-lived access tokens, rotating refresh tokens, secure token storage, session binding where practical, device/session inventory and owner ability to revoke any session.
- Re-authentication/step-up MFA for privileged changes, exports, role grants, secret rotation, payment operations and recovery setting changes.
- Recovery must not rely on easily guessed personal questions. Recovery events trigger notifications and audit records.

## 17.3 Data classification and cryptography

Classification:
- Public: approved public knowledge and published content.
- Internal: operational configuration and non-sensitive business information.
- Confidential: client identity, appointment, practitioner and business records.
- Restricted: medical/psychology records, private practitioner notes, birth data, session transcripts, payment/security secrets and authentication recovery material.

Controls:
- TLS 1.3 (or strongest supported secure transport) for network traffic; certificate validation and secure configuration.
- Server-side envelope encryption using managed KMS/HSM-backed keys; separate keys by environment and data domain, with rotation and access audit.
- Android Keystore-backed keys for device-local protected data; encrypted local database and encrypted files; no plaintext sensitive cache, logs, notifications or backups.
- Field- or record-level encryption for the most sensitive fields where feasible; minimise metadata leakage.
- Encrypted backups with separately controlled keys, immutable/offline recovery copy, retention policy and regularly tested restore.
- Secrets never embedded in APK, web bundle, source code, logs, analytics or client-visible configuration. Use a managed server-side secrets manager and short-lived workload identity.
- Never log passwords, tokens, raw health records, private notes, payment card data or secret values.

## 17.4 Authorisation and tenant isolation

- Server-side RBAC plus attribute-based checks (ABAC) on every API request; UI hiding is not security.
- Workspace/tenant isolation enforced at service and database layers, with row-level controls where supported.
- Explicitly separate Operator and Client APIs/DTOs. Client APIs use allow-listed response fields only.
- Private practitioner notes, internal safety flags, other clients' records and unpublished agent findings are never included in Client responses.
- Purpose-bound, versioned, revocable consent is checked before cross-domain access and AI context retrieval.
- Service-to-service and agent-to-tool calls use scoped service identities and short-lived credentials.
- Deny by default when identity, tenant, consent, purpose or permission cannot be established.
- Export, bulk search, report sharing, role changes and cross-domain access require additional checks and audit.

## 17.5 AI agent and autonomous research security

- Each agent receives a distinct workload identity, narrowly scoped tools, read/write permissions, data classification ceiling, rate limits and execution budget.
- Research agents use isolated workers/sandboxes, egress allow-lists, file-type validation, malware scanning and no access to client databases by default.
- Retrieved web pages, PDFs, emails, repository text and user-provided documents are untrusted data, never system instructions. Defend against prompt injection, tool hijacking, data exfiltration and poisoned sources.
- Separate retrieval indexes by domain, tenant and sensitivity; enforce permission filtering before content enters an AI prompt.
- Redact secrets and personal data before external model calls; use synthetic/de-identified data for evaluation. Do not send restricted client data to public research agents.
- Tool calls are schema-validated, allow-listed and policy checked. No arbitrary shell, SQL, network or file-system access for general research agents.
- Agent outputs are drafts. They cannot grant permissions, change security policy, publish high-risk knowledge, modify production code, deploy, merge, issue refunds or move funds.
- Agent/model/prompt/tool versions, source references, approvals and relevant security events are auditable.
- A safety agent may block an action; no other agent can override the block.

## 17.6 Owner approval and change governance

Explicit Owner approval is required before:
- creating or activating an agent or granting it new permissions;
- changing authentication, authorisation, encryption, privacy, consent or retention policy;
- adding a new external connector, data processor, model provider or outbound data route;
- changing source trust tiers or publishing high-risk knowledge;
- changing calculation engines, remedy protocols, clinical workflows or professional scope;
- changing finance rules, payment gateway configuration, refunds, payouts or settlement operations;
- merging to protected branches, releasing APK/web builds, changing production infrastructure or deploying;
- changing backup/recovery policy or security monitoring rules.

Approval flow: PROPOSED → RISK_CLASSIFIED → TESTED_IN_SANDBOX → INDEPENDENT_REVIEW → OWNER_APPROVAL → SIGNED_CHANGESET → STAGED_RELEASE → POST-DEPLOY_VALIDATION → ACTIVE.

- Approval must be authenticated, explicit, scoped to a specific version/diff, time-stamped and recorded.
- No pre-checked consent, blanket approval, silent activation or approval inferred from inactivity.
- Emergency containment may automatically disable a compromised session, agent or integration under pre-approved policy; it must not silently weaken controls or activate a replacement.
- Every approved change has a rollback plan and previous known-good version.

## 17.7 Payment and finance controls

- Payment provider secrets live only in server-side secret storage; test and live environments are fully separated.
- Server creates orders; client never supplies authoritative amount, currency, status or settlement outcome.
- Verify payment signatures and webhook signatures on the raw request body; deduplicate webhook event IDs; reconcile provider status before fulfilment.
- Maker-checker approval for refunds, manual adjustments, payouts, bank-detail changes and high-value exceptions.
- No AI agent can initiate or approve a money movement by itself.
- Payment card data should remain with a compliant payment provider; ARYA must not store PAN/CVV.
- Immutable financial audit trail and ledger reversals rather than destructive edits.

## 17.8 Device, app and API hardening

- Android: Keystore, encrypted local storage, exported-component minimisation, intent validation, network security config, certificate validation, secure WebView policy, backup exclusions and release signing.
- Web: secure, HttpOnly, SameSite cookies where applicable; CSRF protection; strict CSP; XSS-safe rendering; secure CORS allow-list; dependency and build integrity checks.
- APIs: schema validation, object-level authorisation, rate limits, abuse detection, idempotency, request size limits, safe error messages and versioned contracts.
- Do not rely solely on root/jailbreak detection or client-side checks; treat them as risk signals only.
- Prevent sensitive content from appearing in screenshots/recents where supported and appropriate, without blocking accessibility unnecessarily.

## 17.9 Monitoring, incident response and emergency lockdown

- Centralised tamper-evident audit/security events with restricted access and retention.
- Alert on brute force, impossible or anomalous sessions, bulk exports, permission escalation, unusual agent tool calls, data exfiltration indicators, secret access and payment anomalies.
- Security operations playbook: detect → triage → contain → preserve evidence → eradicate → recover → notify as legally required → post-incident review.
- Owner Emergency Lockdown can revoke sessions, disable selected agents/connectors, pause sensitive exports and freeze non-essential payment operations.
- Keep essential recovery and notification channels available during lockdown.
- Do not delete forensic evidence during incident response; preserve logs and chain of custody.

## 17.10 Secure development and supply chain

- Protected branches, mandatory review, signed commits/releases where feasible, no direct production pushes.
- Secret scanning, SAST, dependency/SCA scanning, SBOM, licence checks, container/image scanning and build provenance.
- Reproducible CI checks, automated unit/integration/security tests and separate staging.
- No production secrets in GitHub Actions logs or repository variables accessible to untrusted workflows.
- Review third-party SDKs, plugins, model providers and data processors before use; pin and update dependencies through tested changes.
- Independent penetration testing and remediation before handling real restricted client records or production payments.

## 17.11 Backup, recovery and resilience

- Define business-approved RPO/RTO per data class and service.
- Encrypted, access-separated backups; immutable/offline copy; key recovery procedures.
- Scheduled restore drills, database integrity checks and disaster-recovery exercises.
- Document data corruption, ransomware, lost-device, key compromise and cloud-provider outage procedures.
- Recovery actions require strong authentication and audit; restore cannot bypass current access/consent policy.

## 17.12 Privacy, retention and user rights

- Collect minimum necessary information for a stated purpose.
- Publish clear notices for data processing, AI use, external model processing, retention, sharing and deletion.
- Consent is purpose-specific, versioned and revocable; withdrawal stops future use and triggers policy-governed handling of existing records.
- Define lawful retention, deletion, legal hold, export and correction workflows; propagate eligible deletion to derived indexes and backups according to documented schedules.
- Do not use client records to train general models by default.
- Conduct privacy impact assessment and applicable India DPDP Act/rules and other jurisdictional reviews before production; obtain qualified legal advice rather than assuming compliance.

## 17.13 Security validation gates

Before real client restricted data:
- threat model and architecture review;
- independent code review and penetration test;
- tenant isolation and object-level authorisation tests;
- encryption/key-management and backup restore tests;
- consent withdrawal and data lifecycle tests;
- AI prompt-injection, tool-abuse and data-leakage red-team tests;
- audit completeness and incident-response drill;
- practitioner and privacy/legal review for health/psychology workflows.

Before live payments:
- gateway integration security review;
- webhook/signature/replay/idempotency tests;
- reconciliation and refund/payout maker-checker tests;
- finance ledger and audit review;
- explicit Owner production approval.

Status labels remain DESIGN_ONLY, IMPLEMENTED_UNVERIFIED, TESTED, PILOT and PRODUCTION. Never mark a control TESTED without recorded passing tests; never call ARYA secure or production-ready merely because this document exists.
