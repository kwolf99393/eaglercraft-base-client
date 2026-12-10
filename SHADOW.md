# Shadow Client — Eaglercraft 1.12.2

Modular utility client overlay for Eaglercraft 1.12.2.

## Build
```bash
chmod +x APPLY_SHADOW.sh gradlew
./APPLY_SHADOW.sh
sh MakeOfflineDownload.sh
```

## Keybinds
- RSHIFT: ClickGUI
- `.panic` / panic key: disable all modules

## Commands

- `.help`, `.modules`
- `.toggle <module>` or a direct command such as `.killaura` or `.speed`
- Direct module commands also accept `.speed on`, `.speed off`, or `.speed toggle`
- `.bind <module> <key|none>`
- `.set <module> <setting> <value>`
- `.config save|load|list [name]`
- `.friend add|remove|list [name]`
- `.panic`, `.unpanic`
