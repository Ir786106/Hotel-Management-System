# Branding, packaging and release report

4 December 2026 · Hotel Management System · [GitHub repository](https://github.com/Ir786106/Hotel-Management-System)

**Development build 0.1.0-SNAPSHOT. Deployment HOLD.** The previous public main was `b97ccc47ef435f7e95b123e8b010b7a12e03a957`. The branding implementation is `0a01543f684425897d3b6e048f84d12b27df509d`. The source publication also carries the preceding Phase 2 finance and guest improvements.

| Check | Status | Evidence |
|---|---|---|
| Official image | VERIFIED | Maintainer-supplied 42,486-byte ICO preserved byte-for-byte, including 16, 24, 32, 48, 64, 128 and 256 px PNG frames. See the [asset record](../../assets/branding/README.md) |
| Swing branding | VERIFIED | Original frames loaded as title-bar icon variants. Sign-in and Dashboard display the mark. Administration and Reception receive window icons. Dashboard has an About control with manifest version |
| Application executable icon | VERIFIED | Windows associated-icon extraction showed the official mark on the bundled launcher |
| Setup EXE shell icon | PARTIAL | Java 21 jpackage bootstrap retains the tool's generic shell icon. The delivered application and MSI product use the branded launcher |
| README | VERIFIED | Repository-hosted SVG hero and footer, a three-frame offline tour derived from real Swing captures, logo, local links, diagrams and live badge URLs |
| Graphical rendering | PARTIAL | Login and dashboard captures reviewed on the local graphical desktop. Taskbar, shortcut and GitHub animation playback were not manually exercised |
| Build and smoke tests | VERIFIED | Java 21 Maven clean verify and JAR startup passed. Swing tests loaded all seven exact icon dimensions. Phase 2 MySQL regression evidence is retained |
| App image and ZIPs | VERIFIED | Bundled runtime files, SHA-256 digests, portable extraction, JAR resources and both extracted launchers passed |
| MSI | VERIFIED for administrative extraction | Generated and WiX validated. Administrative extraction into the workspace and startup of its extracted launcher passed |
| EXE installer | VERIFIED for generation | jpackage generated a Windows setup bundle and validated its embedded MSI. The EXE installer wizard and normal installation were not exercised |
| Install lifecycle | NOT EXECUTED | No clean isolated Windows host was used for normal installation, shortcuts, upgrade, uninstall or reinstall. WiX emitted ICE61 and ICE69 warnings related to version and shortcut validation. Validate these behaviors on a clean machine |
| Git LFS and privacy | VERIFIED | Original LFS objects and pointers retained. Exact staged-tree Gitleaks scan and review of the supplied icon and offline captures completed |
| Public binary release | BLOCKED | No public download links. Runtime redistribution, historical artwork and dependency obligations remain open. Builds are unsigned. Owner approval is required before publication |
| Hosted build and source verification | Refer to live evidence | [Current GitHub main](https://github.com/Ir786106/Hotel-Management-System/tree/main) · [Windows workflow](https://github.com/Ir786106/Hotel-Management-System/actions/workflows/windows-build.yml) |

The Java package version is 0.1.0-SNAPSHOT. Windows product metadata uses 0.1.0 because the installer version is numeric. The package requests per-user installation, directory selection and shortcuts. It does not provision MySQL. Use the [installation and upgrade guide](INSTALLATION_GUIDE.md), [database setup](DATABASE.md) and [Phase 2 release gates](FINAL_MODERNIZATION_REPORT.md).

## Local artifacts

Generated under the ignored workspace directory `build/managed-ee7c7388077d4cbd8437df45427dcc1a/`. All four files were checked against its SHA256SUMS.txt.

| File | Bytes | SHA-256 |
|---|---:|---|
| HotelManagementSystem-0.1.0-SNAPSHOT-jar.zip | 6197940 | `e7cda4c8a2402bfaf9a3f620c4ee8e3b74413352c5b2d75fcfe99f46c6e3a1b5` |
| HotelManagementSystem-0.1.0-SNAPSHOT-windows-x64-portable.zip | 61615846 | `54801edba5b703d2b936d83f6df8223470014092907745fdd7c832a23c3b0779` |
| HotelManagementSystem-0.1.0-SNAPSHOT-windows-x64.msi | 62929206 | `b48bda8395dc051fcfc8d942b9481af59c4f98b52997167ef48419835daf11b2` |
| HotelManagementSystem-Setup-0.1.0-SNAPSHOT-windows-x64.exe | 63517184 | `e94b40fbef8c52fd4dcacfcf428b7e5f23ea0f4064df1dd8baa9c7a069aa2350` |

The development distribution includes the local Oracle Java 21.0.13.0.3 runtime. Oracle changed licensing for Oracle JDK 21 updates as of 21.0.13. Confirm the intended distribution terms or rebuild with an approved alternative before uploading runtime-bearing artifacts. The JAR ZIP still needs a separate bundled-dependency and artwork review. [Oracle licensing FAQ](https://www.oracle.com/java/technologies/javase/jdk-faqs.html) · [Dependency inventory](DEPENDENCIES.md)
