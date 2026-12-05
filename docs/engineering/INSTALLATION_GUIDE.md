# Windows development installation

**Development builds are for synthetic data.** The operating system target is Windows x64. The Windows application image, installer and portable package include Java. The separate JAR distribution requires Java 21. A MySQL 8.4 instance is provided separately. See the [database setup](DATABASE.md), including schema and interactive account enrollment.

## Public beta

The [published beta](https://github.com/Ir786106/Hotel-Management-System/releases/tag/v0.1.2-beta.1) contains the application JAR, POM and SHA-256 checksums. To stage all required dependencies, build the tagged source with Maven verify. The unsigned EXE, MSI and portable ZIP are local engineering builds.

## Start the application

1. Verify the SHA-256 digest against the checksum file supplied with the artifact.
2. For a portable ZIP, extract the entire folder. Run HotelManagementSystem.exe from that folder with the database environment configured.
3. For the JAR ZIP, extract it, keep the lib directory alongside the JAR and run the JAR with Java 21.
4. Where the Windows installer has been approved for the test machine, use one installer package. The packaging is per user and requests installation-directory and shortcut options. The local development builds are unsigned.

## First launch on Windows

The current development build opens a branded splash, then the staff sign-in screen. Select **Connect or set up database** to connect a previously provisioned local MySQL instance or open the setup wizard. Enter credentials only in the application prompts. The runtime password minimum is 8 characters and new staff passphrases use 8–128 characters. Existing account passwords are retained.

If startup shows the old 20-character requirement, check the build shown on the sign-in screen. Open Hotel Management System from the upgraded Windows installation. The current wizard is included in the application and does not require a source checkout.

## Upgrade and uninstall

Back up the database and retain a verified copy of the old application and its configuration before upgrade. Run the documented migration on a disposable copy first. EXE and MSI are alternative installation formats for the same product. Do not install both for the same version. Test a replacement build from a clean environment before operational use.

Remove an installed build through Windows Settings under Installed apps. A portable build can be removed by deleting its extracted application directory after saving any files you created. The MySQL service, hotel data and deployment environment configuration are provisioned separately.

## Validation scope

The application includes a startup check for graphical Windows desktops. Launch the Windows application or JAR with the --startup-check argument to open the sign-in frame, verify initialization, and exit. An administrative MSI extraction and launcher smoke check do not exercise shortcuts, registration, upgrades or uninstall. See the [release status](https://github.com/Ir786106/Hotel-Management-System/blob/main/docs/engineering/RELEASE_STATUS.md) before deploying or distributing any package.
