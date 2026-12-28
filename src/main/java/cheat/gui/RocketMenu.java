package cheat.gui;

import cheat.CheatMod;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class RocketMenu extends Screen {
    public RocketMenu() {
        super(Text.literal("ROCKET Menu"));
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int cy = this.height / 2;
        int w = 190, h = 18, gap = 22;

        addBtn(cx, cy - gap * 6, w, h, "KillAura", CheatMod.killAura, () -> CheatMod.killAura = !CheatMod.killAura);
        addBtn(cx, cy - gap * 5, w, h, "KillAura360", CheatMod.killAura360, () -> CheatMod.killAura360 = !CheatMod.killAura360);
        addBtn(cx, cy - gap * 4, w, h, "TriggerBot", CheatMod.triggerBot, () -> CheatMod.triggerBot = !CheatMod.triggerBot);
        addBtn(cx, cy - gap * 3, w, h, "Velocity", CheatMod.velocity, () -> CheatMod.velocity = !CheatMod.velocity);
        addBtn(cx, cy - gap * 2, w, h, "Fly", CheatMod.fly, () -> CheatMod.fly = !CheatMod.fly);
        addBtn(cx, cy - gap, w, h, "Speed", CheatMod.speed, () -> CheatMod.speed = !CheatMod.speed);
        addBtn(cx, cy, w, h, "Fullbright", CheatMod.fullbright, () -> CheatMod.fullbright = !CheatMod.fullbright);
        addBtn(cx, cy + gap, w, h, "FpsBoost", CheatMod.fpsBoost, () -> CheatMod.toggleFps(this.client));
        addBtn(cx, cy + gap * 2, w, h, "ChinaHat", CheatMod.chinaHat, () -> CheatMod.chinaHat = !CheatMod.chinaHat);
        addBtn(cx, cy + gap * 3, w, h, "HPIndicator", CheatMod.hpIndicator, () -> CheatMod.hpIndicator = !CheatMod.hpIndicator);

        addDrawableChild(ButtonWidget.builder(
                Text.literal("Save Config"), b -> CheatMod.saveConfig())
                .dimensions(cx - w / 2, cy + gap * 4, w / 2 - 2, h).build());
        addDrawableChild(ButtonWidget.builder(
                Text.literal("Close"), b -> this.close())
                .dimensions(cx + 2, cy + gap * 4, w / 2 - 2, h).build());
    }

    private void addBtn(int cx, int y, int w, int h, String name, boolean state, Runnable action) {
        addDrawableChild(ButtonWidget.builder(
                Text.literal(name + ": " + (state ? "ON" : "OFF")),
                b -> { action.run(); refresh(); })
                .dimensions(cx - w / 2, y, w, h).build());
    }

    private void refresh() {
        this.clearChildren();
        this.init();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 12, 0xFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("Right Shift — закрыть | ЛКМ — переключить"),
                this.width / 2, this.height - 24, 0xAAAAAA);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
