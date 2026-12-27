# RUDRAJA AI Workforce Training Curriculum

Version: 1.0.0
Status: role-based prompt curriculum implemented; CI verification pending.

## Scope

This curriculum provides a versioned role profile for every one of the 500 registered workforce roles across 20 departments. It is applied at task execution time by the Android WorkManager task worker.

It is **not** model fine-tuning, reinforcement learning, independent certification, or evidence that 500 separate model instances exist. All roles use the configured real model provider; each role receives its own bounded mission, department competencies, operating instructions, and required report structure.

## Workforce allocation

| Tier | Profiles |
|---|---:|
| Executive Managers | 5 |
| Department Heads | 20 |
| Team Leads | 75 |
| Specialists | 400 |
| **Total** | **500** |

There are 20 department competency tracks: Software Architecture, Android Development, Backend Development, Frontend Development, UI/UX Design, Database Engineering, AI & ML Research, KP Astrology, Vedic Astrology, Numerology, Calculation Research, QA Automation, Emulator Testing, Bug Investigation, Cybersecurity, DevOps & CI/CD, GitHub Management, Documentation, Performance Engineering, and Product Management.

## Training profile fields

Every profile defines:
- Stable agent ID and tier.
- Department and mission.
- Department-specific competency list.
- Operating instructions that prohibit unsupported tool/action claims.
- Required output: summary, work/analysis, evidence and verification status, blockers and next action.

The runtime rejects a task assigned to a workforce role without a registered training profile. The eight separately registered core roles continue to use their own approved role instructions.

## Delegation and execution

- Manager → its four immediate Department Heads.
- Department Head → its immediate Team Leads only.
- Team Lead → its registered Specialists only.
- Model-proposed child assignments are validated against the reporting hierarchy before persistence.
- The provider must be configured by the Owner; credentials remain encrypted using Android Keystore AES-GCM.
- The worker performs text-only model inference. Repository writes, builds, emulator controls, publishing, financial actions, and arbitrary external tools are not granted by this curriculum.
- Model outputs are saved as Awaiting Review. Only the Owner can accept them as completed/verified.
- Missing provider, profile, or other required runtime dependency blocks execution and is recorded.

## Verification gates

The automated test suite checks:
- Exactly 500 unique role profiles and 20 departments.
- Correct 5/20/75/400 role allocation.
- Complete mission, competencies, instructions, and required output schema.
- Exact lookup behavior and unknown-role rejection.
- Department-specific competency tracks.

CI and Android build/emulator tests must pass before this curriculum is marked build-verified. Provider connectivity must be tested on a configured Android device before any live agent execution is claimed. Practitioner review remains required for domain-specific specialist outputs.

## Remaining limitations

1. This is prompt-based role conditioning, not model fine-tuning.
2. Actual execution requires the Owner to configure a provider URL, model ID, and API credential in the app.
3. The current gateway exposes no executable tool adapters; agent roles cannot independently commit code, run GitHub actions, operate the emulator, or change external systems.
4. The curriculum does not certify competence. Outputs require evidence-based review and Owner acceptance.
5. No cloud/server purchasing or provisioning is required for this local-first stage.
