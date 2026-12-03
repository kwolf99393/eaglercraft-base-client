# Eaglercraft 1.12 Ranked-Style Client Base

Custom 1.12.2 Eaglercraft client with a modern **Right Shift** ClickGUI (sidebar + big ON/OFF toggles) inspired by Eaglercraft Ranked / Lunar Client.

**Already included:**
- Fullbright
- Auto Sprint
- Coordinates, FPS, Ping, Armor HUD, Potion Status (HUD category)
- No Fog, Low Fire
- Clean modern ClickGUI

---

## How to build in GitHub Codespaces (easiest)

1. Open this repository on GitHub.
2. Click the green **Code** button → **Codespaces** → **Create codespace on main**.
3. Wait for the Codespace to start (Java is usually available).
4. In the terminal run these commands one by one:

```bash
# Make scripts executable
chmod +x CompileEPK.sh CompileJS.sh MakeOfflineDownload.sh

# 1. Compile assets
./CompileEPK.sh

# 2. Compile JavaScript (this is the long step)
./CompileJS.sh
# OR if the script fails:
./gradlew generateJavaScript

# 3. Make the offline HTML
./MakeOfflineDownload.sh
```

5. When finished, look in the `javascript` folder.
   You will find an offline `.html` file (and usually a `.zip`).
6. Download it from the Codespace file explorer and open it in your browser.

### Alternative: Desktop runtime (for testing)
```bash
./gradlew runclient
```

---

## Controls

- **Right Shift** → Open / close the mod menu
- Click any module button to toggle it ON/OFF
- Categories are on the left side of the menu

---

## Adding more modules

1. Create a new class in `src/main/java/com/isacofff/clientbase/modules/features/`
2. Extend `Module`
3. Register it inside `Manager.java` → `init()`

Example:

```java
public class MyMod extends Module {
    public MyMod() {
        super("My Mod", Category.Render);
        this.description = "Does something cool";
    }

    @Override
    public void onEnable() { /* ... */ }

    @Override
    public void onDisable() { /* ... */ }
}
```

Then add `modules.add(new MyMod());` in `Manager.init()`.

---

## Credits

- Original Eaglercraft by lax1dude
- Base client structure by isacofff / lenabena67
- Enhanced with Ranked-style GUI and extra modules

Enjoy!
