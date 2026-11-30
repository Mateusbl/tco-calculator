# Config

Humans edit this file. The agent reads it at the start of every iteration.

```
merge_policy: manual      # manual | auto-squash. Move to auto-squash after one clean observed run.
max_iterations: 25        # per run; the agent counts them from the run log in STATE.md
max_hours: 4              # per run; the agent compares timestamps in the run log
max_gate_attempts: 3      # per task
max_diff_lines_auto: 400  # only used when merge_policy is auto-squash
```

Antigravity goal mode has no built-in iteration, time or token cap, so these limits are enforced by the agent itself (skill `tco-loop-iteration`, step 2) and by `run-loop.sh` if you use it.
