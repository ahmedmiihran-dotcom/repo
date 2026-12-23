package com.rexcess1ve;

import com.rexcess1ve.Config.Module;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class MenuScreen extends Screen {
    public MenuScreen() {
        super(Text.literal("Rexcess1ve Client"));
    }

    @Override
    protected void init() {
        Module[] modules = Module.values();
        for (int i = 0; i < modules.length; i++) {
            Module module = modules[i];
            int x = width / 2 - 154 + (i % 2) * 158;
            int y = 40 + (i / 2) * 24;
            addDrawableChild(ButtonWidget.builder(label(module), button -> {
                module.enabled = !module.enabled;
                button.setMessage(label(module));
                Config.save();
            }).dimensions(x, y, 150, 20).build());
        }
    }

    private static Text label(Module module) {
        return Text.literal(module.label + ": " + (module.enabled ? "ON" : "OFF"));
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, 18, 0xFFFF4466);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
