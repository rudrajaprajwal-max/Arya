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

## Medical Astrology scope
Medical Astrology is a separately labelled traditional astrology study / reflective consultation, not a clinical tool. It must not:
- diagnose, predict, rule out or assess disease;
- infer a person's medical condition from a horoscope;
- recommend, change or stop medication, tests or treatment;
- delay referral to a licensed clinician;
- claim that planetary placements are validated medical evidence.

Permitted workflow: document the client's consultation question and explicitly consented birth details; calculate chart data using existing deterministic engines; show the chosen Vedic or KP profile and calculation settings; present traditional correspondences as historical/cultural interpretations with source citations and uncertainty; obtain practitioner review; clearly separate this content from medical records and psychology notes.

## Proposed agent council
1. **Chart Calculation Agent** — calls existing deterministic Swiss Ephemeris birth-chart engine; records input provenance, timezone, coordinates, ayanamsha, house system, node mode and engine version. It does not generate positions itself.
2. **Tradition Research Agent** — retrieves only approved reference-library passages for the selected tradition; preserves title, author, edition, chapter/page and source link. If no source is found, marks the claim UNSOURCED.
3. **Source & Provenance Agent** — checks every traditional correspondence against the source register and labels AI-generated prose as non-evidence.
4. **Interpretation Draft Agent** — drafts a Bengali/English explanation only from calculated chart facts and approved traditional references; keeps KP and Vedic separate.
5. **Safety Boundary Agent** — rejects diagnostic, prognostic or treatment instructions and adds a clear non-medical disclaimer.
6. **Practitioner Review Agent** — presents a draft for human approval; does not publish or share automatically.

The repository's ARYA Brain instructions already require separation of calculations, traditional interpretations, assumptions and unknowns, and say wellness support must not diagnose or claim cures. Existing astrology code calculates chart positions and KP/Vedic derivations; it does not establish medical validity. The verified knowledge library is a curated draft and explicitly says AI prose is not source evidence. Medical astrology must remain NOT VERIFIED as a medical method.

## Consent and privacy
- Birth details are sensitive personal data; collect only what is needed and only with purpose-specific consent.
- Keep psychology notes, medical records and astrology reports in separate access classes.
- Do not send medical/psychological records to an AI model unless the client has given explicit, purpose-specific consent and server-side permission filtering is implemented.
- Client can see only their own records and practitioner-approved shared reports.
- No real sensitive information until encrypted storage, key management, role-based access, audit events, encrypted backup and restore have been implemented and tested.

## Current prototype status
The Android screen provides UI-only temporary entry fields and file selection. It does not persist health or psychology entries, upload files, call medical-astrology agents, or generate a medical astrology interpretation. Agent orchestration and secure storage are future phases requiring source review, testing and explicit approval.
