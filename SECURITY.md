# Security Policy

## Scope
QuranTask is a 100% offline Kotlin Multiplatform application with no network permissions, authentication servers, or remote APIs. Security issues primarily relate to local SQLite query safety, safe input parsing (FTS5 search queries, Tajweed markup, footnote JSON), or build/dependency hygiene.

## Reporting a Vulnerability
If you discover a security or data-integrity issue:

1. **Do not disclose it publicly** in an issue before it has been reviewed.
2. Report it privately via GitHub Security Advisories (**Security → Advisories → New draft security advisory**) on https://github.com/soiadmahedi/QuranTask/security or contact the maintainer (`contactsoiadmahedi@gmail.com`).
3. Include steps to reproduce, affected platforms (Android / Desktop / iOS), and any suggested fix.

We will acknowledge receipt promptly and work on a verified patch.
