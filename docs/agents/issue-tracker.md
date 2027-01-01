# Issue tracker: Local Markdown (`docs/tickets/`)

Issues, specs, and wayfinding maps for this repo live as markdown files under `docs/tickets/` (existing repo convention used by `slice-01`–`slice-03`, `design-system-v2`, and `field-first-app-shell-and-wireframes`).

## Conventions

- One feature/slice per directory: `docs/tickets/<feature-slug>/`
- Design specs live in `docs/designs/<feature-slug>.md` (or `docs/tickets/<feature-slug>/spec.md` when standalone)
- Implementation tickets are one file per ticket at `docs/tickets/<feature-slug>/T<NN>.md` (e.g., `T01.md`, `T02.md`), numbered from `01` (matching existing `slice-01`–`slice-03` layout)
- Triage state is recorded as a `Status:` line near the top of each ticket file (see `docs/agents/triage-labels.md` for canonical role strings)
- Comments and conversation history append to the bottom of the file under a `## Comments` heading

## When a skill says "publish to the issue tracker"

Create a new file under `docs/tickets/<feature-slug>/` (creating the directory if needed).

## When a skill says "fetch the relevant ticket"

Read the file at the referenced path (e.g., `docs/tickets/slice-03/T01.md`). The user will normally pass the path or ticket ID directly.

## Wayfinding operations

Used by `wayfinder`. The **map** is a file with one **child** file per ticket.

- **Map**: `docs/tickets/<effort>/map.md` (the Notes / Decisions-so-far / Fog body).
- **Child ticket**: `docs/tickets/<effort>/T<NN>.md`, numbered from `01`, with the question in the body. A `Type:` line records the ticket type (`research`/`prototype`/`grilling`/`task`); a `Status:` line records `claimed`/`resolved`.
- **Blocking**: a `Blocked by: T01, T02` line near the top. A ticket is unblocked when every file it lists is `resolved`.
- **Frontier**: scan `docs/tickets/<effort>/` for `T*.md` files that are open, unblocked, and unclaimed; lowest number wins.
- **Claim**: set `Status: claimed` and save before any work.
- **Resolve**: append the answer under an `## Answer` heading, set `Status: resolved`, then add a context pointer (gist + link) under the `## Decisions so far` heading in `map.md`.
