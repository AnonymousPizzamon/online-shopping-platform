## What this changes

<!-- One or two sentences. Link the user story / task if there is one. -->

## Area — tick yours, then add that person as a reviewer

> **Reviewers are NOT assigned automatically.** Code owners don't run on this
> plan, so nobody gets notified unless you add them in the Reviewers sidebar.

- [ ] R1 — User accounts + auth · `@emilymonge`
- [ ] R2 — Items / catalog + search · `@Maxsav7`
- [ ] R3 — Cart & checkout · `@zoeeeyyy`
- [ ] R4 — Admin backend · `@RFigueroa7410`
- [ ] R5 — Cloud / infra, shared entities, order persistence · `@AnonymousPizzamon`
- [ ] R6 — QA / integration, shared layout files · `@nicdoescomp`

Touched a file outside your area? Add its owner too — `.github/CODEOWNERS` maps
every path to a person.

## The four merge rules

1. **One file, one owner.** Need a change outside your area? Message the owner — don't edit it.
2. **Shared files are frozen after Week 2.** Layout, nav, global CSS and routing go through Nicc.
3. **Pull from `main` before every work session.**
4. **Merge daily, not weekly.** Small PRs conflict far less.

## Checklist

- [ ] Branched off the latest `main`
- [ ] `./mvnw verify` passes locally — **Docker must be running** (tests use a real Postgres)
- [ ] Nothing secret committed: no `.env`, `target/`, `*.tfstate`, credentials
- [ ] Money uses `BigDecimal` (no `double`/`float`)
- [ ] No REST/JSON endpoint and no frontend build step added
- [ ] Only files I own are touched, or the owner approved the change
- [ ] Reviewer requested above, and they approved
