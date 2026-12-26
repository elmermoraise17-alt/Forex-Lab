<!-- pi-ralph-loop: %7B%22generator%22%3A%22pi-ralph-loop%22%2C%22version%22%3A2%2C%22source%22%3A%22fallback%22%2C%22task%22%3A%22Forex%20Lab%22%2C%22mode%22%3A%22general%22%7D -->
---
commands:
  - name: git-log
    run: 'git log --oneline -10'
    timeout: 20
max_iterations: 25
inter_iteration_delay: 0
timeout: 300
guardrails:
  block_commands:
    - 'git\s+push'
  protected_files:
    - 'policy:secret-bearing-paths'
---

Task: Forex Lab

Recent git history:
{{ commands.git-log }}

Make the smallest safe change that moves the task forward.
Prefer concrete, verifiable progress. Explain why your change works.
Iteration {{ ralph.iteration }} of {{ ralph.name }}.