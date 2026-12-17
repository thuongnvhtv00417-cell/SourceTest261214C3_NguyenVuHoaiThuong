# Workspace Rules & Auto-Push to GitHub

## Project Guidelines
- Repository: `SourceTest261214C3_NguyenVuHoaiThuong` (SOF309 — Cinema Ticket Mini, Java 17 / Maven).
- Do **not** modify application source code under `src/main/` unless the user explicitly asks you to.
- Follow `.gitignore` rules; never stage or commit build artifacts (`target/`, `tomcat.*/`, `test-output/`) or sensitive/credential files.

## Automatic GitHub Push After Task Completion
Whenever you finish implementing, updating, or fixing a task requested by the user (and after running any applicable verification/tests):
1. Check `git status` to see all modified and untracked files.
2. If there are pending changes (and the user did not ask to skip pushing):
   - Stage changes with `git add -A` and commit with a clear, descriptive commit message, **or** run:
     ```powershell
     powershell -ExecutionPolicy Bypass -File tools/auto_push.ps1 -Message "<concise summary of completed work>"
     ```
   - Run the git staging/commit/push commands (or `tools/auto_push.ps1`) with `BypassSandbox: true` (on Windows in this workspace, `.git/` writes and `github.com` network access require running outside the sandbox).
3. If there are already local commits ahead of `origin`, push them with `git push`.
4. Report the commit hash, branch, and push status in your final response.
