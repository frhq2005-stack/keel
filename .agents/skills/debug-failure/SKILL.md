---
name: debug-failure
description: Use on any build error, test failure, crash or wrong behaviour.
---
Do not patch yet. Write in the card:
1. Expected  2. Actual (paste the first real error, not the last)
3. Where they diverge (file:line)  4. Why
Then: smallest fix, a test that failed before and passes now, verify.
Crash on device: ask the human for `adb logcat -d AndroidRuntime:E *:S | tail -n 40`.
After two failed fixes: stop, record in LESSONS.md, finish as blocked.
