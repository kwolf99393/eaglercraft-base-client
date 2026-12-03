#!/bin/bash
# Restores working GuiMainMenu from last good commit, then only changes the title logo area
set -e

echo "Restoring GuiMainMenu from last known good version..."
git show b8d2d842085c3297ee2d1b03d4a875856ead2472:src/game/java/net/minecraft/client/gui/GuiMainMenu.java > src/game/java/net/minecraft/client/gui/GuiMainMenu.java

python3 - <<'PY'
from pathlib import Path
path = Path("src/game/java/net/minecraft/client/gui/GuiMainMenu.java")
src = path.read_text()

marker_start = "\t\tthis.mc.getTextureManager().bindTexture(MINECRAFT_TITLE_TEXTURES);"
rest_marker = '\t\tString s = "Minecraft 1.12.2";'
idx_s = src.find(marker_start)
idx_r = src.find(rest_marker)
if idx_s < 0 or idx_r < 0:
    raise SystemExit(f"markers not found: {idx_s} {idx_r}")

custom = '''\t\t// ===== Custom cool title =====
\t\tGlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);

\t\tint bannerW = 300;
\t\tint bannerX = this.width / 2 - bannerW / 2;
\t\tint bannerY = 16;
\t\tthis.drawGradientRect(bannerX, bannerY, bannerX + bannerW, bannerY + 72, 0xE00A0A0A, 0xC0141414);
\t\tdrawRect(bannerX, bannerY, bannerX + bannerW, bannerY + 2, 0xFFFFAA00);
\t\tdrawRect(bannerX, bannerY + 70, bannerX + bannerW, bannerY + 72, 0xFFFFAA00);
\t\tdrawRect(bannerX, bannerY, bannerX + 2, bannerY + 72, 0xFFFFAA00);
\t\tdrawRect(bannerX + bannerW - 2, bannerY, bannerX + bannerW, bannerY + 72, 0xFFFFAA00);

\t\tString title = "EAGLERCRAFT";
\t\tint tw = this.fontRendererObj.getStringWidth(title);
\t\tthis.fontRendererObj.drawString(title, this.width / 2 - tw / 2 + 1, bannerY + 18, 0xFF000000);
\t\tthis.fontRendererObj.drawString(title, this.width / 2 - tw / 2, bannerY + 17, 0xFFFFAA00);

\t\tString sub = "CUSTOM 1.12 CLIENT";
\t\tint sw = this.fontRendererObj.getStringWidth(sub);
\t\tthis.fontRendererObj.drawString(sub, this.width / 2 - sw / 2, bannerY + 34, 0xFFBBBBBB);

\t\tGlStateManager.pushMatrix();
\t\tGlStateManager.translate((float) (this.width / 2), (float) (bannerY + 54), 0.0F);
\t\tfloat pulse = 1.0F + 0.05F * MathHelper.sin((float) (Minecraft.getSystemTime() % 2000L) / 2000.0F * ((float) Math.PI * 2F));
\t\tGlStateManager.scale(pulse, pulse, 1.0F);
\t\tthis.drawCenteredString(this.fontRendererObj, this.splashText, 0, 0, 0xFFFFCC44);
\t\tGlStateManager.popMatrix();
\t\t// ===== end custom title =====

'''

path.write_text(src[:idx_s] + custom + src[idx_r:])
print("Main menu title patched successfully")
PY
