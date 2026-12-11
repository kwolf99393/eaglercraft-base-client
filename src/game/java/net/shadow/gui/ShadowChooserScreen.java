package net.shadow.gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
public class ShadowChooserScreen extends GuiScreen {
    @Override public void initGui() {
        buttonList.add(new GuiButton(0, width / 2 - 110, height / 2 - 10, 105, 20, "Unhacked"));
        buttonList.add(new GuiButton(1, width / 2 + 5, height / 2 - 10, 105, 20, "Hacked"));
    }
    @Override protected void actionPerformed(GuiButton b) {
        mc.displayGuiScreen(b.id == 0 ? new UnhackedGuiScreen() : new ClickGuiScreen());
    }
    @Override public void drawScreen(int mx, int my, float pt) {
        drawRect(0, 0, width, height, 0xAA000000);
        drawCenteredString(fontRendererObj, "Shadow Client", width / 2, height / 2 - 30, 0x55AAFF);
        super.drawScreen(mx, my, pt);
    }
}
