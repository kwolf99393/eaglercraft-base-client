#!/bin/bash
# Wires Client manager tick + HUD render into Minecraft / GuiIngame
set -e

MC="src/game/java/net/minecraft/client/Minecraft.java"
INGAME="src/game/java/net/minecraft/client/gui/GuiIngame.java"

echo "=== Patching Minecraft.runTick for module updates ==="

# Insert manager.onTick() near the start of runTick if not already present
if ! grep -q "manager.onTick" "$MC"; then
  # Insert after the rightClickDelayTimer block at the start of runTick
  python3 - <<'PY'
import re
path = "src/game/java/net/minecraft/client/Minecraft.java"
with open(path) as f:
    src = f.read()

needle = """    public void runTick() throws IOException {
        if (this.rightClickDelayTimer > 0) {
            --this.rightClickDelayTimer;
        }
"""

insert = """    public void runTick() throws IOException {
        if (this.rightClickDelayTimer > 0) {
            --this.rightClickDelayTimer;
        }

        // ClientBase module tick
        if (com.isacofff.clientbase.Client.INSTANCE != null && com.isacofff.clientbase.Client.INSTANCE.manager != null) {
            com.isacofff.clientbase.Client.INSTANCE.manager.onTick();
        }
"""

if needle not in src:
    print("Could not find runTick insertion point")
    raise SystemExit(1)

src = src.replace(needle, insert, 1)
with open(path, "w") as f:
    f.write(src)
print("Minecraft.java patched")
PY
else
  echo "Minecraft already patched"
fi

echo "=== Patching GuiIngame.renderGameOverlay for HUD ==="

if ! grep -q "manager.renderHud" "$INGAME"; then
  python3 - <<'PY'
path = "src/game/java/net/minecraft/client/gui/GuiIngame.java"
with open(path) as f:
    src = f.read()

needle = """	public void renderGameOverlay(float partialTicks) {
		ScaledResolution scaledresolution = mc.scaledResolution;
		int i = scaledresolution.getScaledWidth();
		int j = scaledresolution.getScaledHeight();
		FontRenderer fontrenderer = this.getFontRenderer();
"""

insert = """	public void renderGameOverlay(float partialTicks) {
		ScaledResolution scaledresolution = mc.scaledResolution;
		int i = scaledresolution.getScaledWidth();
		int j = scaledresolution.getScaledHeight();
		FontRenderer fontrenderer = this.getFontRenderer();

		// ClientBase HUD modules
		if (com.isacofff.clientbase.Client.INSTANCE != null && com.isacofff.clientbase.Client.INSTANCE.manager != null
				&& this.mc.currentScreen == null) {
			com.isacofff.clientbase.Client.INSTANCE.manager.renderHud(fontrenderer);
		}
"""

if needle not in src:
    print("Could not find renderGameOverlay insertion point")
    raise SystemExit(1)

src = src.replace(needle, insert, 1)
with open(path, "w") as f:
    f.write(src)
print("GuiIngame.java patched")
PY
else
  echo "GuiIngame already patched"
fi

echo "=== Hooks applied ==="
