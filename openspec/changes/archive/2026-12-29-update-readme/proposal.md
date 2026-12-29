# Proposal

## Why

The current README is outdated and misleading: it still names SQLDelight instead
of Room and presents many features as in progress without distinguishing what
actually works. A concise, accurate README is needed so users understand the
project's current state and developers can get started quickly.

## What Changes

- Rewrite `README.md` in English as a brief, easy-to-read document.
- State the project status honestly: players, rules, onboarding and settings
  work; matches/results only have a data layer and their UI is not available.
- Add a screenshots section using the six existing images in
  `docs/screenshots/` (keeping their current `img*.png` names).
- Summarize implemented features and group the roadmap into live match
  officiating, matches/results, statistics and data portability, and
  distribution/platforms.
- List the main technologies and SDK targets without a full version table.
- Document minimal setup, build and unit-test commands, architecture summary,
  and links to `AGENTS.md` and `docs/agents/`.
- Add contributing and GPL-3.0 license sections, crediting Guillermo Mora.

## Capabilities

No spec-level behavior changes: this is a documentation-only update.

## Impact

- `README.md`
- No application code, dependencies, tests, or existing specs are affected.
