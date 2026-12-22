# Sources and licences

Before copying ANY file: open the repo's LICENSE. Record source, licence, commit in
`THIRD_PARTY.md`. No licence file = all rights reserved = do not copy.

## Copy and adapt allowed (confirm the LICENSE still says so)
- github.com/android/skills (Apache 2.0): agent skills. `android skills list --long`,
  then `android skills add --skill=<name> --project=.` Add only what the task needs.
- github.com/android/nowinandroid, android/compose-samples, android/nav3-recipes:
  architecture, theming, animation, navigation
- Material Symbols icons; Google Fonts families with OFL

## Ideas and behaviour ONLY. Never copy code, assets or text (GPL-3.0 or closed)
- InlitX/streak (GPL-3.0, Flutter): habit types, heatmap, import, widgets
- curbox-app/curbox-android and DigiPaws forks (GPL-3.0): blocker behaviour
- Habits First (reysu), AppBlock, BrainPal, Vowbind: product ideas
To reuse GPL code the owner must decide to release this whole app under GPL. Ask; do not
assume.

## Block lists
StevenBlack/hosts porn extension is a candidate; check licence and update cadence.
Ship a compact hashed or trie form; update via WorkManager.

## Docs first
`android docs` (CLI, install from developer.android.com/tools/agents), developer.android.com,
kotlinlang.org, supabase.com/docs.
