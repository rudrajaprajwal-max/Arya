# ARYA Medical Astrology & Psychology Workspace — Governance Note

## Product boundary
The Health & Wellness area contains three separate workspaces: Medical Records, Psychology & Mental Wellbeing, and Medical Astrology. They must not be blended into one interpretation stream.

## Medical record fields
- Upload: PDF or image, source/provider, report date, report type.
- Manual: blood pressure with unit, blood glucose with unit, pulse in bpm, weight with unit, optional notes.
- Future additions should include test name, result, reference range, unit, specimen/collection date, lab/provider, clinician, report file, and patient-visible provenance. Never interpret a lab value as diagnosis without qualified clinical review.

## Psychology & mental wellbeing report fields
- Report/session date and source professional.
- Client-described mood and concerns, self-rated stress (0–10), sleep pattern/hours, energy, concentration and daily functioning.
- Optional coping strategies, support system, goals, practitioner-authored report attachment and client notes.
- Avoid diagnostic labels in client self-report. Clinical assessment, diagnosis and treatment plans are restricted to appropriately qualified professionals. ARYA is not a therapist or crisis service. Provide a clear escalation path for immediate danger and local emergency support.

## Comprehensive Medical Astrology research workspace
The requested product is a **multi-system traditional astrology research and consultation workspace**, not a single KP-only calculator. It should examine every supported method, preserve each method's independent result, then provide a clearly labelled comparative synthesis. It may address user-selected questions such as traditional health/body-part correspondences, periods traditionally interpreted as sensitive, injury/accident symbolism, surgery/hospitalisation symbolism, recovery themes and timing techniques. These are cultural/astrological interpretations only: they are not clinically validated predictions.

### Systems to support as separate profiles
1. KP / Krishnamurti Paddhati: Placidus cusps, cusp sub-lords, star-lords, significators, ruling planets and Dasha-Bhukti-Antara, only where the engine and rules are implemented and tested.
2. Parashari / classical Vedic: D1, selected bhava method, graha dignity/aspects, relevant yogas, D9 and D30 only after calculation and interpretation rules are independently reviewed, Vimshottari periods and transits.
3. Jaimini: Chara Karakas, Rashi Drishti, Arudha/Upapada and Chara Dasha only when each method is implemented with a documented convention and validated vectors.
4. Nadi traditions: only a specifically named, sourced and practitioner-reviewed lineage/profile; no generic invented Nadi rules.
5. Western astrology: tropical chart and explicitly selected house/aspect conventions, as a separately labelled comparative tradition.
6. Other named schools (e.g. Tajika or other regional traditions) may be added only as separately sourced profiles with explicit rules, licences, tests and practitioner review.

Never silently blend ayanamshas, house systems, zodiac types, dasha conventions or interpretive schools. Unsupported methods must show ENGINE_PENDING rather than fabricate a result.

### Comprehensive question and topic coverage
The user may ask about any topic. The engine should first classify the question, then select relevant houses/factors according to the chosen tradition's documented rules. Possible research categories include:
- general health symbolism and traditional body-part correspondences;
- illness / chronicity symbolism and traditional recovery themes;
- injury, accident and hospitalisation symbolism;
- surgery / procedures symbolism;
- timing using Dasha, Bhukti, Antara, Chara Dasha or transits where the selected system supports them;
- family, relationship, education, career, finance, travel, property, legal matters, business, spiritual practice and other non-medical topics using their own topic-specific rule profiles.
The system must not force every question into a medical interpretation. For medical-related questions, it must not convert symbolic correspondences into a disease label, body-part loss, accident certainty, operation certainty, or a date on which a medical event will happen. It can explain what a named tradition says and show why astrologers may regard a period as symbolically significant, with uncertainty and disagreements made explicit. It must never claim that a horoscope can reliably determine whether a person will develop a disease, have an accident, lose an organ/limb, need surgery, or when such an event will occur.

### Required multi-system analysis pipeline
1. **Question Scope Agent** — identifies the topic and the user's exact question; requests only necessary birth data and consent.
2. **Data Quality Agent** — validates birth date/time/place, timezone, coordinates, time accuracy and missing inputs; flags birth-time sensitivity.
3. **Chart Calculation Agent** — calls deterministic engines only; records ephemeris, engine version, ayanamsha, zodiac, house system, node mode and settings.
4. **KP Analysis Agent** — runs only documented KP rules.
5. **Parashari Analysis Agent** — runs only documented Parashari rules.
6. **Jaimini Analysis Agent** — runs only documented Jaimini rules.
7. **Additional Tradition Agents** — invoke only named, sourced, implemented profiles such as Nadi or Western.
8. **Dasha & Transit Timing Agent** — calculates periods and transits from deterministic inputs; never invents event dates.
9. **Tradition Research Agent** — retrieves approved source passages and exact bibliographic references.
10. **Source & Provenance Agent** — checks each rule and labels source status; AI prose is never source evidence.
11. **Cross-System Comparison Agent** — compares agreements, disagreements and missing testimony without averaging unlike systems into a false score.
12. **Uncertainty & Safety Agent** — distinguishes chart calculation, traditional interpretation, assumptions, unknowns and non-astrological facts; blocks medical diagnosis and deterministic harmful claims.
13. **Practitioner Review Agent** — provides an editable draft for authorised human review; never publishes or shares automatically.

### Report output contract
Every report should include: question and scope; data-quality and birth-time sensitivity; systems actually analysed; calculation settings and engine versions; chart facts; method-specific rule chains; source references and verification status; agreement/disagreement matrix; period/transit windows as traditional symbolism only; uncertainty and alternative interpretations; practitioner notes; review/approval state. Never invent a calculation or cite an AI-generated statement as a source.

## Safety boundary
Medical Astrology is not a clinical tool and has no demonstrated ability to diagnose or reliably predict disease, accidents, amputation, surgery or their timing. It must not:
- diagnose, predict, rule out or assess disease;
- infer a person's medical condition from a horoscope;
- recommend, change or stop medication, tests or treatment;
- delay referral to a licensed clinician;
- claim planetary placements are validated medical evidence;
- create fear-inducing certainty or present a date as a guaranteed medical event.

For a health concern, the app should clearly direct the client to an appropriately qualified medical professional. The app may show a separate traditional-astrology interpretation for cultural/reflective interest, visibly marked **NOT A MEDICAL PREDICTION**.

## Proposed agent council
The agents above are orchestration roles, not currently active autonomous agents. Each agent must return structured output with method ID, input provenance, source IDs, calculation status, uncertainty and review state. The orchestrator must not let an agent access records outside the current user's identity, role, consent and purpose. No external action, booking, message, payment, report sharing or activation occurs without the required human approval.

The repository's ARYA Brain instructions already require separation of calculations, traditional interpretations, assumptions and unknowns, and say wellness support must not diagnose or claim cures. Existing astrology code calculates chart positions and KP/Vedic derivations; it does not establish medical validity. The verified knowledge library is a curated draft and explicitly says AI prose is not source evidence. All new rule profiles require primary/credible sources, licensing review, independent test vectors and practitioner review.

## Consent and privacy
- Birth details are sensitive personal data; collect only what is needed and only with purpose-specific consent.
- Keep psychology notes, medical records and astrology reports in separate access classes.
- Do not send medical/psychological records to an AI model unless the client has given explicit, purpose-specific consent and server-side permission filtering is implemented.
- Client can see only their own records and practitioner-approved shared reports.
- No real sensitive information until encrypted storage, key management, role-based access, audit events, encrypted backup and restore have been implemented and tested.

## Current prototype status
The Android screen provides UI-only temporary entry fields and file selection. It does not persist health or psychology entries, upload files, call medical-astrology agents, or generate a multi-system medical astrology interpretation. Agent orchestration and secure storage are future phases requiring source review, testing and explicit approval.
