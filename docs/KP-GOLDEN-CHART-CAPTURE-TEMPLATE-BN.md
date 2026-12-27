# KP Golden Chart Capture Template (বাংলা)

এই template-টি TARA, Swiss Ephemeris এবং KP Workbench থেকে একই জন্মতথ্য/profile-এ সংগৃহীত চার্টের ফল তুলনার জন্য। কোনো ফাঁকা মান অনুমান করে পূরণ করবেন না।

## ১. Reference capture metadata

- Reference name: `TARA` / `Swiss Ephemeris` / `KP Workbench`
- Capture date/time:
- Birth date:
- Local birth time (seconds সহ):
- IANA timezone:
- Resolved UTC date-time:
- Latitude / longitude:
- Geocentric / topocentric:
- Ayanamsa label এবং exact value:
- Node mode (true/mean):
- House system:
- Swiss Ephemeris version, ephemeris files ও flags (যদি প্রকাশিত থাকে):
- Rounding/display precision:
- Source screenshot/export filename:

## ২. Planet table

প্রতিটি গ্রহের জন্য raw longitude এবং source-এ প্রদর্শিত lord fields দিন।

| Planet | Longitude (decimal degrees) | Star Lord | Sub Lord | Sub-Sub Lord | House |
|---|---:|---|---|---|---|
| Sun | | | | | |
| Moon | | | | | |
| Mars | | | | | |
| Mercury | | | | | |
| Jupiter | | | | | |
| Venus | | | | | |
| Saturn | | | | | |
| Rahu | | | | | |
| Ketu | | | | | |

## ৩. Twelve Placidus cusps

| Cusp | Longitude (decimal degrees) | Star Lord | Sub Lord | Sub-Sub Lord |
|---|---:|---|---|---|
| 1 | | | | |
| 2 | | | | |
| 3 | | | | |
| 4 | | | | |
| 5 | | | | |
| 6 | | | | |
| 7 | | | | |
| 8 | | | | |
| 9 | | | | |
| 10 | | | | |
| 11 | | | | |
| 12 | | | | |

## ৪. Source limitations and expected comparisons

- TARA public chart page: planetary positions, Placidus cusps and four levels of lords; it does not publish significator calculations on that page.
- KP Workbench: its public page describes house-based four levels (star of occupants, occupants, star of owner, owner) and KP New ayanamsa. Keep that profile label exact.
- Published planet-chain Four-Step Theory: Planet → Star Lord → Sub Lord → Star Lord of Sub Lord. Compare its output separately from KP Workbench's house-based four-level list.
- Swiss Ephemeris: record exact library version, files, flags and profile. A package version alone is not evidence of a matched calculation.

## ৫. Comparison acceptance

The repository comparator is `kp-reference-comparison.mjs`. It reports profile mismatch/incompleteness separately from numerical/lord mismatches. The comparator requires an explicit tolerance in arcseconds; it does not silently select a tolerance. The reviewer must approve the tolerance for each source and data field. TARA's published two-arcsecond cusp comparison note is not automatically applied to planetary longitudes or other references.

No Golden Chart is considered matched until the source screenshots/exports, normalized profile, raw data and discrepancy disposition are attached to the review record. Practitioner approval remains a separate final gate.


## ৪. House-based significators (KP Workbench comparison only)

KP Workbench-এর চারটি level আলাদা করে capture করুন:

| House | Level 1: star of occupants | Level 2: occupants | Level 3: star of owner | Level 4: owner |
|---|---|---|---|---|
| 1 | | | | |
| 2 | | | | |
| 3 | | | | |
| 4 | | | | |
| 5 | | | | |
| 6 | | | | |
| 7 | | | | |
| 8 | | | | |
| 9 | | | | |
| 10 | | | | |
| 11 | | | | |
| 12 | | | | |

TARA-র public chart page-এ significator table নেই; তাই TARA comparison-এ এই section `NOT_AVAILABLE_IN_REFERENCE` থাকবে, এটি mismatch হিসেবে গণ্য হবে না।
