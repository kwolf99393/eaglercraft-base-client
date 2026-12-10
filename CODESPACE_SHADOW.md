# Shadow Client — Codespace setup

Repo: **kwolf99393/eaglercraft-base-client** (full Eagler 1.12.2 base + Shadow overlay)

## Quick start
```bash
chmod +x APPLY_SHADOW.sh gradlew CompileJS.sh CompileEPK.sh
./APPLY_SHADOW.sh
./CompileEPK.sh
sh MakeOfflineDownload.sh
```

`MakeOfflineDownload.sh` rebuilds `javascript/classes.js` before packaging the offline HTML files.

Desktop:
```bash
./gradlew runclient
```

## In-game
- **RSHIFT** — ClickGUI
- Commands: `.help`, `.toggle <module>`, and direct toggles such as `.killaura` or `.speed`
- Also: `.bind <module> <key|none>`, `.set <module> <setting> <value>`, `.config`

See SHADOW.md for modules and commands.
