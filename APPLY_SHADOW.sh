#!/bin/bash
set -e
echo "[Shadow] Applying vanilla hooks..."
python3 << 'PY'
from pathlib import Path
import re
p = Path("src/game/java/net/minecraft/client/Minecraft.java")
t = p.read_text(); ch=False
if "net.shadow.core.ClientCore.getInstance().init();" not in t:
    n="ServerCookieDataStore.load();"
    if n in t:
        t=t.replace(n,n+"\n        // Shadow: client core init\n        net.shadow.core.ClientCore.getInstance().init();",1); ch=True; print("  + init")
if "Shadow: TickEvent" not in t:
    m=re.search(r'(public void runTick\(\)[^{]*\{)',t)
    if m:
        t=t[:m.start()]+m.group(1)+"\n        // Shadow: TickEvent\n        net.shadow.core.ClientCore.getInstance().getEventBus().post(net.shadow.event.events.TickEvent.INSTANCE);\n"+t[m.end():]; ch=True; print("  + TickEvent")
if "Shadow: KeyEvent" not in t:
    old="        while (Keyboard.next()) {\n            int i = Keyboard.getEventKey() == 0 ? Keyboard.getEventCharacter() + 256 : Keyboard.getEventKey();\n"
    if old in t:
        t=t.replace(old,old+"\n            // Shadow: KeyEvent\n            net.shadow.core.ClientCore.getInstance().getEventBus().post(new net.shadow.event.events.KeyEvent().set(i, Keyboard.getEventKeyState()));\n",1); ch=True; print("  + KeyEvent")
if "keyBindClickGui.isPressed()" not in t:
    old="        boolean flag2 = this.gameSettings.chatVisibility != EntityPlayer.EnumChatVisibility.HIDDEN;"
    if old in t:
        hook="        while (this.gameSettings.keyBindClickGui.isPressed()) {\n            this.displayGuiScreen(new net.shadow.gui.ClickGuiScreen());\n        }\n\n"
        t=t.replace(old,hook+old,1); ch=True; print("  + ClickGUI key")
if ch: p.write_text(t)
p=Path("src/game/java/net/minecraft/client/entity/EntityPlayerSP.java")
if p.exists():
    t=p.read_text(); ch=False
    if "Shadow: MotionPre" not in t:
        m=re.search(r'(public void onUpdateWalkingPlayer\(\)[^{]*\{)',t)
        if m:
            t=t[:m.start()]+m.group(1)+"\n        // Shadow: MotionPreEvent\n        net.shadow.core.ClientCore.getInstance().getEventBus().post(new net.shadow.event.events.MotionPreEvent());\n"+t[m.end():]; ch=True; print("  + MotionPre")
    if "Shadow: command" not in t:
        m=re.search(r'(public void sendChatMessage\(String[^{]*\{)',t)
        if m:
            ins=m.group(1)+'\n        // Shadow: command intercept\n        if (message != null && message.startsWith(".")) {\n            if (net.shadow.core.ClientCore.getInstance().getCommandManager().handle(message)) return;\n        }\n'
            t=t[:m.start()]+ins+t[m.end():]; ch=True; print("  + commands")
    if ch: p.write_text(t)
p=Path("src/game/java/net/minecraft/client/gui/GuiIngame.java")
if p.exists():
    t=p.read_text()
    if "Shadow: post Render2DEvent" not in t:
        m=re.search(r'(public void renderGameOverlay\(float partialTicks\)[^{]*\{)',t)
        if m:
            t=t[:m.start()]+m.group(1)+"\n\t\t// Shadow: post Render2DEvent for HUD modules\n\t\tnet.shadow.core.ClientCore.getInstance().getEventBus().post(new net.shadow.event.events.Render2DEvent().set(partialTicks));\n"+t[m.end():]
            p.write_text(t); print("  + Render2D")
print("[Shadow] Done.")
PY
