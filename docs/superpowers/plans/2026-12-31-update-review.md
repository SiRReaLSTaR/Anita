# ANITA Güncelleme Modu 0.4.65 — read-only review

- Explicit command, optional focus (ses, tablet, hatırlatıcı, harita). No automatic review, no background action.
- Use the exact source commit embedded during CI. Only fixed public repository and allowlisted Java/manifest files. GET only, no GitHub token, no redirects, bounded bytes/time. Abort if inaccessible; no stale or guessed source.
- One request to existing selected Gemini text model with source code only (no memory, keys, history or private data in body). Code is untrusted data; no tool declarations, executable output, application writes, updates or GitHub writes. Output identifies evidence files/symbols and at most three recommendations plus tests, not unsupported findings.
- Copyable titled ANITA card shows the inspected file list and exact commit. Read a bounded report aloud, pause Live microphone during local TTS; never act on generated text. Keep current Live and local actions. Respect session/visibility on completion, no automatic repeated query.
- Run command and source bounds fixtures, native routing guards, old regression suite, signed build and digest/certificate verification; tablet and live Gemini review remain user acceptance tests.
