# Setup (you, the human)

Needs: git, JDK 17+, Android SDK and Android CLI, an Android phone, bash (Git Bash on Windows).

1. Unzip into a folder, then:
       git init -b main && git add -A
       git update-index --chmod=+x scripts/*.sh
       git commit -m "agent kit"
2. Create an empty PRIVATE GitHub repo, `git remote add origin <url>`, `git push -u origin main`.
3. Open your agent in that folder and paste KICKOFF_PROMPT.md.
4. Second machine: clone the same repo, paste the prompt with a different id (desktop-b).
5. Test a build: `adb install -r dist/keel-*.apk`, or download "debug-apk" from GitHub Actions.

How the two agents coordinate: they never talk. Each claims a task by creating a branch
`claim/T-xxx` on GitHub; only one push can win. Tasks that touch shared files also claim a
lock. Finished work is rebased, re-verified and pushed to main. If an agent dies mid-task,
the same id resumes it. To hand it to the other one: `./scripts/release.sh T-xxx`.
Do not protect `main` with required PRs, or finish.sh cannot push.

Your jobs: test on a real phone after each task (report failures to the agent as
"expected / happened"), and judge the look. A weak model cannot do either for you.
