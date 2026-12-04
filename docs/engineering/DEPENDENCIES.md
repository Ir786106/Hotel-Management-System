# Build and dependency inventory

| Component | Version in this milestone | Role and distribution status |
|---|---|---|
| Oracle JDK and jpackage | 21.0.13.0.3 on the verification workstation | Java compiler, Swing and Windows runtime image. CI uses a Java 21 Temurin distribution |
| Apache Maven | 3.9.11 used for verification | Managed build and dependency copy. Apache License 2.0 |
| FlatLaf | 3.6.2 | Light and dark Swing component styling. Apache License 2.0. The managed distribution retains the unmodified upstream JAR and its embedded license. [FormDev documentation](https://www.formdev.com/flatlaf/) |
| Connector/J | 26.10.0 on the Maven path | JDBC driver. Oracle publishes license terms including GPLv2 and the Universal FOSS Exception. Review the actual distribution terms before public binary packaging |
| Protobuf Java | 4.36.1 resolved transitively in the verified Maven build | Connector dependency. Retain notices and review the complete resolved list at release time |
| Connector/J local fallback | 9.1.0, tracked binary | Offline PowerShell build only. Superseded version with an Oracle advisory match, so the managed build is the packaging candidate |
| MySQL Community Server | 8.4.13 in the disposable fixture | Development infrastructure only. The app image does not provision it |
| WiX Toolset | 3.14.1.8722 in the local installer attempt | Build-only MSI tool. Neither WiX nor MySQL server ships with the app |
| rs2xml | Removed | Application now uses a scoped read-only Swing model. Original binary remains retrievable from repository history |

To reproduce the managed dependency graph, run `mvn dependency:tree`. The versions above list the artifacts observed in the successful build, not a vulnerability attestation. Review current vendor advisories and the applicable JDK, Connector/J and artwork redistribution terms before release.

Primary sources: [Connector/J reference](https://dev.mysql.com/doc/connector-j/en/) · [Oracle security advisories](https://www.oracle.com/security-alerts/) · [JDK 21 packaging](https://docs.oracle.com/en/java/javase/21/jpackage/packaging-overview.html).
