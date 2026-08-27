# Security Policy

## Supported version

Security fixes are applied to the latest version on the `main` branch.

## Reporting a vulnerability

Please use GitHub's private security-advisory form for this repository. Do not include credentials, database dumps, or sensitive logs in a public issue.

Include:

- the affected version or commit;
- clear reproduction steps;
- the expected impact;
- any proposed mitigation, if known.

You should receive an acknowledgment after the report is reviewed. Public disclosure should wait until a fix or mitigation is available.

## Credential handling

Agent Arena reads optional database credentials from environment variables or Java system properties. Never commit real values to `.env`, documentation, tests, or source files. If a credential is exposed, rotate it immediately and remove it from Git history.
