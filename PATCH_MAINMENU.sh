#!/bin/bash
# Applies a cooler dark/modern main menu style
set -e

python3 - <<'PY'
from pathlib import Path
path = Path("src/game/java/net/minecraft/client/gui/GuiMainMenu.java")
src = path.read_text()

# --- Replace addSingleplayerMultiplayerButtons for cleaner spacing ---
old_btns = '''	private void addSingleplayerMultiplayerButtons(int p_73969_1_, int p_73969_2_) {
		this.buttonList.add(new GuiButton(1, this.width / 2 - 100, p_73969_1_, I18n.format("menu.singleplayer")));
		this.buttonList.add(
				new GuiButton(2, this.width / 2 - 100, p_73969_1_ + p_73969_2_ * 1, I18n.format("menu.multiplayer")));
		this.buttonList
				.add(new GuiButton(14, this.width / 2 - 100, p_73969_1_ + p_73969_2_ * 2, I18n.format("menu.credits")));
	}'''

new_btns = '''	private void addSingleplayerMultiplayerButtons(int p_73969_1_, int p_73969_2_) {
		int cx = this.width / 2 - 100;
		this.buttonList.add(new GuiButton(1, cx, p_73969_1_, I18n.format("menu.singleplayer")));
		this.buttonList.add(new GuiButton(2, cx, p_73969_1_ + p_73969_2_ * 1, I18n.format("menu.multiplayer")));
		this.buttonList.add(new GuiButton(14, cx, p_73969_1_ + p_73969_2_ * 2, I18n.format("menu.credits")));
	}'''

if old_btns in src:
    src = src.replace(old_btns, new_btns)
    print("Updated buttons")
else:
    print("Buttons already patched or pattern mismatch")

# --- Replace the title/logo drawing section in drawScreen with a custom dark panel style ---
# Find the block from MINECRAFT_TITLE_TEXTURES through the splash text popMatrix

marker_start = "\t\tthis.mc.getTextureManager().bindTexture(MINECRAFT_TITLE_TEXTURES);"
marker_end = "\t\tGlStateManager.popMatrix();\n\t\tString s = \"Minecraft 1.12.2\";"

idx_s = src.find(marker_start)
idx_e = src.find(marker_end)

if idx_s == -1 or idx_e == -1:
    print("Could not find title draw section", idx_s, idx_e)
else:
    custom = '''\t\t// ===== Custom cool title =====
\t\tGlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);

\t\t// Dark translucent banner behind title
\t\tint bannerW = 280;
\t\tint bannerX = this.width / 2 - bannerW / 2;
\t\tint bannerY = 18;
\t\tthis.drawGradientRect(bannerX, bannerY, bannerX + bannerW, bannerY + 70, 0xE0101010, 0xC0181818);
\t\t// Orange accent line
\t\tdrawRect(bannerX, bannerY, bannerX + bannerW, bannerY + 2, 0xFFFFAA00);
\t\tdrawRect(bannerX, bannerY + 68, bannerX + bannerW, bannerY + 70, 0xFFFFAA00);

\t\t// Big title text
\t\tString title = "EAGLERCRAFT";
\t\tint tw = this.fontRendererObj.getStringWidth(title);
\t\t// slight shadow
\t\tthis.fontRendererObj.drawString(title, this.width / 2 - tw / 2 + 1, bannerY + 16, 0xFF000000);
\t\tthis.fontRendererObj.drawString(title, this.width / 2 - tw / 2, bannerY + 15, 0xFFFFAA00);

\t\tString sub = "1.12  CLIENT";
\t\tint sw = this.fontRendererObj.getStringWidth(sub);
\t\tthis.fontRendererObj.drawString(sub, this.width / 2 - sw / 2, bannerY + 32, 0xFFCCCCCC);

\t\t// Splash under the banner
\t\tGlStateManager.pushMatrix();
\t\tGlStateManager.translate((float) (this.width / 2), (float) (bannerY + 55), 0.0F);
\t\tfloat pulse = 1.0F + 0.04F * MathHelper.sin((float) (Minecraft.getSystemTime() % 2000L) / 2000.0F * ((float) Math.PI * 2F));
\t\tGlStateManager.scale(pulse, pulse, 1.0F);
\t\tthis.drawCenteredString(this.fontRendererObj, this.splashText, 0, 0, 0xFFFFCC44);
\t\tGlStateManager.popMatrix();
\t\t// ===== end custom title =====

\t\tString s = "Minecraft 1.12.2";'''

    src = src[:idx_s] + custom + src[idx_e + len(marker_end) - len('String s = "Minecraft 1.12.2";'):]
    # fix - the slice above is messy. redo carefully:

print("Rewriting title section carefully...")
src = path.read_text()
idx_s = src.find(marker_start)
idx_e = src.find(marker_end)
if idx_s != -1 and idx_e != -1:
    # keep from marker_end's "String s..." onwards
    rest_start = src.find('String s = "Minecraft 1.12.2";', idx_e)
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
\t\t// ===== end custom title =====\n\n\t\t'''
    src = src[:idx_s] + custom + src[rest_start:]
    path.write_text(src)
    print("Title section replaced")
else:
    print("Title section not found")

path.write_text(src) if 'src' in dir() else None
print("Done")
PY

echo "Main menu patch applied."
