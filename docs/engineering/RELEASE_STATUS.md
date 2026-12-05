# Release status

**HOLD for live hotel deployment.** The public beta is intended for technical evaluation and synthetic data.

| Area | Status |
|---|---|
| Public prerelease | [v0.1.2-beta.1](https://github.com/Ir786106/Hotel-Management-System/releases/tag/v0.1.2-beta.1) includes the thin Java application JAR, POM and checksum file. Java 21 and the Maven runtime dependencies are required. |
| Maven package | `io.github.ir786106:hotel-management:0.1.2-beta.1` was uploaded by the [package workflow](https://github.com/Ir786106/Hotel-Management-System/actions/runs/47388509802). |
| Windows binaries | Local app image, JAR ZIP, portable ZIP, EXE and MSI were generated and checksummed. The beta JAR and portable launchers passed extracted startup checks. Public installer redistribution clearance, signing and a clean-machine acceptance matrix remain open. |
| Verification | [Hosted beta checks](https://github.com/Ir786106/Hotel-Management-System/actions/runs/47388198807) passed Windows packaging verification, disposable MySQL and secret scanning. |
| Operations | Synthetic fixtures cover reservation conflicts, stay changes, folio settlement, refunds and logical restore. Live-data reconciliation and a recovery drill remain open. |
| Access | Local accounts use role checks and salted password verifiers. Production multi-workstation access requires an authoritative authorization boundary. |
| User experience | Theme switching, screen launch and unavailable-data states have smoke coverage. A complete live operator walkthrough and accessibility review remain open. |

See [QA and traceability](QA_AND_TRACEABILITY.md), [module status](MODULE_STATUS.md), and [Windows packaging](DEPLOYMENT.md).
