# RUDRAJA Visual QA

## Latest verified run

- Workflow: RUDRAJA Emulator Visual Smoke
- Run ID: 52241294346
- Run conclusion: success
- Tested commit: b26c7797d95761353f5ccb5ed1fab1a9066985b2
- Diagnostic artifact ID: 18027744201
- Artifact SHA-256: 721777337e82b8cbd2510140b6191e9b444c44214710401ed5830e4aa88b6274

The artifact contains first-launch, PIN-gate, dashboard, and after-unlock PNGs plus UI hierarchy XML.

## Inspection findings

- First-launch privacy notice and consent controls are visible. The screen explicitly states that the live SQLite database is not encrypted and warns against storing sensitive client information.
- The PIN gate displays the existing-PIN prompt: "Enter your 6-digit PIN to continue."
- Dashboard navigation and summary cards render in the emulator capture.
- The dashboard and after-unlock PNGs have identical SHA-256 values; treat them as duplicate captures, not independent visual states.
- No new confirmed clipping or navigation defect was observed in these captures.
- The dashboard still packages the legacy `rudraja_logo.jpg`; the exact saved original artwork has not yet been integrated.

## Branding release gate

The saved `RUDRAJA ORIGINAL LOGO` asset was recovered from the user's Library and independently hashed:

- Format: WebP
- Dimensions: 1085 x 1536
- Size: 281,332 bytes
- SHA-256: `d0e3f70fbaf13fd3199b61b5cd4135b2db018ac8bf2ee6bf4173e719f9731ca8`

The APK inspected in this run still contains the legacy `rudraja_logo.jpg` resource. Android and PDF-cover replacement remain pending until the exact binary can be committed unchanged.

## PDF release gate

The Bengali PDF pagination regression tests cover line-boundary pagination and invalid geometry. Robolectric tests do not establish device font coverage or visual conjunct shaping. A Bengali sample PDF must still be generated on Android and inspected page by page before client delivery.

## Safety status

Live database encryption, practitioner verification of astrology calculations, and final PDF typography acceptance remain pending. Use test data only until the documented privacy and encryption gates are met.
