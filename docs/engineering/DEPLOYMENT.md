# Windows development distribution

Use Java 21 to build the managed artifact, then run the package script. The resulting directory contains the Windows launcher, bundled runtime, portable ZIP, managed JAR ZIP and checksum file. Package filenames use the version from pom.xml. Windows installer metadata uses the numeric portion of that version.

```powershell
mvn --batch-mode clean verify
./scripts/package-managed.ps1
```

Run `HotelManagementSystem.exe` from the printed application-image directory. Keep the directory intact. Launch with the external database environment from the [database guide](DATABASE.md). Application files and MySQL data live separately.

For both an MSI and an EXE setup, use JDK 21 with compatible WiX 3 `candle.exe` and `light.exe` on PATH:

```powershell
./scripts/package-managed.ps1 -Installer
```

Use `./scripts/test-windows-distribution.ps1 -Distribution <directory>` to check SHA-256 digests and startup from both ZIPs.

The local MSI required a Windows session where the Windows Installer service could run WiX validation. The default sandbox denied service access. Compare the distribution files against `SHA256SUMS.txt` when packaging succeeds. The clean-install, upgrade, uninstall, signing and operator acceptance gates still apply. An unsigned local build is for synthetic development only.

Distribute the managed build after license and advisory review. The alternate PowerShell-only build packages the historic driver as a local fallback. A public release requires explicit owner confirmation. The CI workflow creates workflow artifacts for local verification and does not publish a release.

Before any approved deployment, validate MySQL provisioning, backups and restore on a separate host, check workstation access and review guest data policies. Database provisioning and upgrades are separate from uninstalling the application.

## Startup diagnostics

On a graphical Windows desktop, run either launcher with the startup-check switch. It opens the sign-in frame and exits with code zero after verifying the frame initialized.

    java -jar target/hotel-management-0.1.0-SNAPSHOT.jar --startup-check
    HotelManagementSystem.exe --startup-check

If an existing build output is locked by a process, configure an isolated Maven output using the hms.build.directory property and pass that same directory with package-managed.ps1 -MavenOutput. Keep project output under the workspace build directory.
