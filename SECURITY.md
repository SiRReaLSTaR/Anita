# Security policy / Güvenlik politikası

ANITA uses Android permissions and optional cloud AI. Security and privacy reports should be handled without publishing personal data or exploit details in public issues.

## Reporting

Please describe the affected version, the relevant feature, expected versus observed behavior, and a minimal synthetic reproduction. If private vulnerability reporting is enabled in the repository, use the GitHub Security tab; otherwise contact the maintainer through a private channel. Never include active API keys, tokens, signing credentials, personal calendar entries, or private screen captures.

## Security principles

- Store API keys locally using Android's protected storage; never commit them.
- Keep signing credentials outside source control and use the verified signing identity for test APKs.
- Require appropriate permissions and explicit user choices for microphone, screen and calendar features.
- Disclose cloud transfers: Live audio goes to Google while active; screen analysis and Kalem transmit images or selected crops.
- Keep memory local by default; do not send saved notes without enabling the separate sharing option.
- Do not uninstall an application merely to install an older APK without considering loss of local data.

## Status

ANITA is an active development project. Automated build and fixture success is not a security audit or guarantee of production readiness. Reports and fixes are reviewed by the maintainer.
