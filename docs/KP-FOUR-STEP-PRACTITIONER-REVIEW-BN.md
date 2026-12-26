# RUDRAJA KP Four-Step Practitioner Review Record

**Purpose:** Written review and acceptance gate for the published planet-chain Four-Step Theory implementation. This is a review record template, not evidence of approval.

## 1. Reviewer and scope

- Practitioner / reviewer:
- KP tradition / school followed:
- Review date:
- Reviewed software commit:
- Reviewed chart fixture IDs:
- Natal / horary scope (select explicitly):

## 2. Policy decisions

### Rahu / Ketu representation

- [ ] `none` — node sign-lord representation disabled.
- [ ] `sign_lord_agent` — retain node's own Four-Step chain and add the lord of the sign occupied by Rahu/Ketu as an agent.
- [ ] Reject / revise this implementation.

Reviewer notes, including whether Rahu and Ketu require different treatment:

### Conjunction / association

- [ ] `none` — conjunction agent disabled.
- [ ] `within_3deg20` — conjoined planet acts as an agent at an inclusive 3°20′ angular separation.
- [ ] Reject / revise this implementation.

Reviewer notes: confirm whether the orb is measured by absolute geocentric ecliptic longitude, whether the boundary is inclusive, and whether the same rule applies to all planets and both nodes.

## 3. Rule-by-rule validation

| Rule | Expected behaviour | Reviewer result | Notes / fixture evidence |
|---|---|---|---|
| Step 1 — planet | Residence and owned houses; star-tenancy and empty-house conditions affect primary/secondary status | PENDING | |
| Step 2 — Star Lord | Residence primary; owned empty houses primary | PENDING | |
| Step 3 — Sub Lord | Same strength rule as Step 1 | PENDING | |
| Step 4 — Star Lord of Sub Lord | Same strength rule as Step 2 | PENDING | |
| Rahu/Ketu | Same four-step rules plus selected sign-lord representation policy | PENDING | |
| Conjunction | Agent relationship within selected orb | PENDING | |
| Duplicate houses | Principal status takes precedence over secondary in merged output | PENDING | |

## 4. Golden Chart evidence

For each reference source, attach the raw chart capture/export and the normalized profile:

- TARA: planetary positions, Placidus cusps, Star/Sub/Sub-Sub Lords, Krishnamurti ayanamsa, true node.
- Swiss Ephemeris: version, ephemeris files, flags, raw positions and Placidus cusps.
- KP Workbench: exact KP New ayanamsa profile, node setting if exposed, four-level house significators.

Record profile mismatches before interpreting numeric deltas. TARA does not publish significator calculations on its public chart page; KP Workbench's four-level house list is not the same method as the published planet-chain Four-Step Theory.

## 5. Acceptance decision

- [ ] Approved for research use only.
- [ ] Approved for practitioner-supervised use under the selected policy.
- [ ] Rejected; changes required.
- [ ] Not reviewed / insufficient evidence.

**Production prediction acceptance:** NOT APPROVED until all reference discrepancies are resolved and this record is signed.

Reviewer name/signature:
Date:
Outstanding issues:

