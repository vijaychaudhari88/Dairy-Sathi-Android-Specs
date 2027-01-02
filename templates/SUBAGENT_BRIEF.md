# SUBAGENT_BRIEF

**Child-context rule:** When spawned with this brief, skip reloading full repo-orientation banners or unrelated docs; read only `inputs` and return `expected_inline_output` directly.

```yaml
task_id: "<T-ID or wave name>"
role: "<single owner or egm-* persona>"
wave_slot: "<1/2 | 2/2>" # hard cap: max 2 subagents in parallel per wave
read_only: true          # true for reviewers/QA-audit; false only for scoped writers
allowed_paths:
  - "<exact path or glob>"
inputs:
  - "<minimal spec, diff, or file list>"
expected_inline_output: "<verdict / findings / patch summary format>"
forbidden_actions:
  - "No edits outside allowed_paths"
  - "No test skipping, secret reads, web fetch, or nested subagent fan-out > 2"
  - "No commits/pushes/approvals unless explicitly authorized"
```

## Return Checklist

- [ ] Stayed strictly within `allowed_paths` and `read_only` mode.
- [ ] Cited exact `file:line` paths and command output for every claim.
- [ ] Returned findings inline (no unrequested report files written).
- [ ] Kept return concise and structured (paths, verdict, exact evidence; omit raw logs).
- [ ] Aborted and escalated after 2 identical failing tool calls on a cheap/fast model.
