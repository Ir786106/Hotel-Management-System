# Contributing

Open an issue for substantial changes. Include the affected version, expected behavior and a reproducible scenario using fictional data. Use the private channel described in [SECURITY.md](SECURITY.md) for security reports.

Create a feature branch from `main`. Keep screens, authorization and database transactions consistent with the existing architecture. Prefer additive migrations and document any change to historical data. Keep source assets, credentials and generated Windows packages out of a pull request unless they are essential and approved.

Run `mvn --batch-mode clean verify`. Use the disposable MySQL fixture for database changes. In a pull request, describe which tests ran and any remaining limitations. Verify links and captions when changing documentation or screenshots.

The repository has no first-party license declaration. Confirm reuse and contribution terms with the maintainer before submitting third-party material.
