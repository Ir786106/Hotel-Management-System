# Windows development distribution

Use Java 21 to build the managed artifact, then run the package script. The resulting directory contains the Windows launcher, local runtime and application libraries.

```powershell
mvn --batch-mode verify
./scripts/package-managed.ps1
```

Run `HotelManagementSystem.exe` from the printed application-image directory. Keep the directory intact. Launch with the external database environment from the [database guide](DATABASE.md). Application files and MySQL data live separately.

For an MSI, use JDK 21 with compatible WiX 3 `candle.exe` and `light.exe` on PATH:

```powershell
./scripts/package-managed.ps1 -Installer
```

Compare the distribution files against `SHA256SUMS.txt` when packaging succeeds. The clean-install, upgrade, uninstall, signing and operator acceptance gates still apply. An unsigned local build is for synthetic development only.

Distribute the managed build after license and advisory review. The alternate PowerShell-only build packages the historic driver as a local fallback. A public release requires explicit owner confirmation. The CI workflow creates workflow artifacts for local verification and does not publish a release.

Before any approved deployment, validate MySQL provisioning, backups and restore on a separate host, check workstation access and review guest data policies. Database provisioning and upgrades are separate from uninstalling the application.
