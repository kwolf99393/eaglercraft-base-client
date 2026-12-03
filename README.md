# Eaglercraft 1.12 Ranked-Style Client

Custom 1.12.2 Eaglercraft client with a modern **Right Shift** ClickGUI.

**Included modules:** Fullbright, Auto Sprint, Coordinates, FPS, Ping, Armor HUD, Potion Status, No Fog, Low Fire

---

## Build in GitHub Codespaces (recommended)

The default Codespace Java is too new. Use the fix script:

```bash
chmod +x FIX_CODESPACE.sh
./FIX_CODESPACE.sh
```

This will:
1. Install Java 17
2. Compile everything correctly
3. Create the offline HTML in the `javascript/` folder

Then download `javascript/Eaglercraft_1.12_Offline_en_US.html` (or the International one).

---

## Manual build (if the script fails)

```bash
sudo apt-get update && sudo apt-get install -y openjdk-17-jdk
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64
export PATH=$JAVA_HOME/bin:$PATH

chmod +x CompileEPK.sh CompileJS.sh MakeOfflineDownload.sh gradlew
./CompileEPK.sh
./CompileJS.sh
./MakeOfflineDownload.sh
```

---

## Controls

- **Right Shift** → Open / close the mod menu
- Click any module button to toggle ON/OFF

If Right Shift still does nothing after a clean rebuild, open Controls in-game and look for "ClickGui" — bind it to Right Shift yourself.

---

## Adding modules

1. Create a class in `src/main/java/com/isacofff/clientbase/modules/features/`
2. Extend `Module`
3. Register it in `Manager.java` → `init()`

---

Enjoy!
