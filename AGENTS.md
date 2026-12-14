# AGENTS.md

## Project-specific development

Prioritize a functional native Kotlin/Compose dialer before advanced customization. Preserve Android's emergency calling and system fallback. No automatic calls, access to third-party caller data, unrelated notification dismissal, or claims of carrier features without supported APIs and physical-device evidence. Request permissions only as needed, keep phone numbers and media local, and check Android build/lint/tests via the repository's CI. Never claim daily-driver reliability without device verification.

## Issue-first execution

- Work only in this assigned repository. Inspect relevant code, open issues and PRs, and actual CI; do not scan other repositories or change the scheduled rotation.
- Prioritize failing checks, unfinished eligible PRs and the highest-priority unblocked issue (P0 before P1, P2, P3). Verify the issue against current code and select a narrow, testable vertical slice. Avoid overlapping changes and duplicate issues.
- Scheduled development must produce substantive implementation, bug fixes or regression tests, not merely plans, documentation or status reports. If a PR can safely merge, verify required checks, conflicts and reviews first; after merging, implement the next independent slice in the same repository. If checks are pending, advance another non-overlapping slice when feasible; do not bypass checks or wait idly.
- Preserve existing project identity, features, privacy and saved data. No paid dependencies, destructive operations, secrets or unsupported device/release claims. Run applicable tests and create or update a branch and PR. Verify actual commit and PR links and distinguish local checks from CI or real-device testing.
- Include issue references and acceptance criteria in PRs. Report verified changes, check/merge status and concrete blockers only when execution genuinely cannot advance. Never claim unverified work.

## Starting backlog

- [P1: Deliver the first working Compose keypad and debug APK](https://github.com/aksharghatole/DialCanvas/issues/2)
- [P2: Implement saved local dialer appearance presets](https://github.com/aksharghatole/DialCanvas/issues/3)

Use the current issue tracker as the source of truth; these are starting points, not a fixed queue. Add focused follow-ups only when useful.
