package cheat;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class CheatMod implements ClientModInitializer {

    public static boolean killAura = true;
    public static boolean killAura360 = false;
    public static boolean triggerBot = false;
    public static boolean velocity = false;
    public static boolean fly = false;
    public static boolean speed = false;
    public static boolean fullbright = false;
    public static boolean fpsBoost = true;
    public static boolean chinaHat = true;
    public static boolean hpIndicator = true;
    public static boolean targetHud = true;

    public static final double KA_RANGE = 3.0;
    public static final double KA360_RANGE = 4.5;
    public static final int MAX_TARGETS_360 = 3;

    public static int kaCooldown = 0;
    public static int tbCooldown = 0;
    public static int tbTargetTicks = 0;
    public static boolean rsHeld = false;
    public static boolean firstTick = true;

    public static int origRenderDistance = -1;
    public static boolean origEntityShadows = true;
    public static boolean origVsync = false;
    public static int origMaxFps = 120;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File CONFIG = new File("config/rocket.json");

    public static class Config {
        public boolean killAura, killAura360, triggerBot, velocity, fly, speed;
        public boolean fullbright, fpsBoost, chinaHat, hpIndicator, targetHud;
    }

    public static void loadConfig() {
        try {
            if (!CONFIG.exists()) return;
            Config c = GSON.fromJson(new FileReader(CONFIG), Config.class);
            if (c == null) return;
            killAura = c.killAura; killAura360 = c.killAura360;
            triggerBot = c.triggerBot; velocity = c.velocity;
            fly = c.fly; speed = c.speed;
            fullbright = c.fullbright; fpsBoost = c.fpsBoost;
            chinaHat = c.chinaHat; hpIndicator = c.hpIndicator;
            targetHud = c.targetHud;
        } catch (Exception e) {
            System.out.println("[ROCKET] Config load failed: " + e.getMessage());
        }
    }

    public static void saveConfig() {
        try {
            CONFIG.getParentFile().mkdirs();
            Config c = new Config();
            c.killAura = killAura; c.killAura360 = killAura360;
            c.triggerBot = triggerBot; c.velocity = velocity;
            c.fly = fly; c.speed = speed;
            c.fullbright = fullbright; c.fpsBoost = fpsBoost;
            c.chinaHat = chinaHat; c.hpIndicator = hpIndicator;
            c.targetHud = targetHud;
            FileWriter w = new FileWriter(CONFIG);
            GSON.toJson(c, w);
            w.close();
        } catch (Exception e) {
            System.out.println("[ROCKET] Config save failed: " + e.getMessage());
        }
    }
public static void toggleFps(MinecraftClient client) {
        fpsBoost = !fpsBoost;
        if (fpsBoost) applyFps(client);
        else restoreFps(client);
    }

    public static void applyFps(MinecraftClient client) {
        origRenderDistance = client.options.getViewDistance().getValue();
        origEntityShadows = client.options.getEntityShadows().getValue();
        origVsync = client.options.getEnableVsync().getValue();
        origMaxFps = client.options.getMaxFps().getValue();

        client.options.getViewDistance().setValue(2);
        client.options.getEntityShadows().setValue(false);
        client.options.getEnableVsync().setValue(false);
        client.options.getMaxFps().setValue(300);
        client.options.write();
    }

    public static void restoreFps(MinecraftClient client) {
        if (origRenderDistance < 0) return;
        client.options.getViewDistance().setValue(origRenderDistance);
        client.options.getEntityShadows().setValue(origEntityShadows);
        client.options.getEnableVsync().setValue(origVsync);
        client.options.getMaxFps().setValue(origMaxFps);
        client.options.write();
    }

    @Override
    public void onInitializeClient() {
        System.out.println("[ROCKET] Celestial 1.16.5 Style — 1.21.11 (MENU)");
        loadConfig();
    }

    public static class RocketMenu extends Screen {
        public RocketMenu() {
            super(Text.literal("ROCKET Menu"));
        }

        @Override
        protected void init() {
            int cx = this.width / 2;
            int cy = this.height / 2;
            int w = 190, h = 18, gap = 22;

            addBtn(cx, cy - gap * 6, w, h, "KillAura", killAura, () -> killAura = !killAura);
            addBtn(cx, cy - gap * 5, w, h, "KillAura360", killAura360, () -> killAura360 = !killAura360);
            addBtn(cx, cy - gap * 4, w, h, "TriggerBot", triggerBot, () -> triggerBot = !triggerBot);
            addBtn(cx, cy - gap * 3, w, h, "Velocity", velocity, () -> velocity = !velocity);
            addBtn(cx, cy - gap * 2, w, h, "Fly", fly, () -> fly = !fly);
            addBtn(cx, cy - gap, w, h, "Speed", speed, () -> speed = !speed);
            addBtn(cx, cy, w, h, "Fullbright", fullbright, () -> fullbright = !fullbright);
            addBtn(cx, cy + gap, w, h, "FpsBoost", fpsBoost, () -> toggleFps(this.client));
            addBtn(cx, cy + gap * 2, w, h, "ChinaHat", chinaHat, () -> chinaHat = !chinaHat);
            addBtn(cx, cy + gap * 3, w, h, "HPIndicator", hpIndicator, () -> hpIndicator = !hpIndicator);

            addDrawableChild(ButtonWidget.builder(
                    Text.literal("Save Config"), b -> saveConfig())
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
}
@Mixin(MinecraftClient.class)
class MinecraftClientMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void onTick(CallbackInfo ci) {
        MinecraftClient client = (MinecraftClient)(Object)this;
        if (client.player == null || client.world == null) return;

        if (CheatMod.firstTick) {
            CheatMod.firstTick = false;
            if (CheatMod.fpsBoost) CheatMod.applyFps(client);
        }

        boolean rsDown = InputUtil.isKeyPressed(client.getWindow(), GLFW.GLFW_KEY_RIGHT_SHIFT);
        if (rsDown && !CheatMod.rsHeld) {
            CheatMod.rsHeld = true;
            if (client.currentScreen == null) client.setScreen(new CheatMod.RocketMenu());
            else if (client.currentScreen instanceof CheatMod.RocketMenu) client.setScreen(null);
        }
        if (!rsDown) CheatMod.rsHeld = false;

        if (client.currentScreen != null) return;

        if (CheatMod.killAura360) tickKillAura360(client);
        else if (CheatMod.killAura) tickKillAura(client);

        if (CheatMod.triggerBot) {
            PlayerEntity tbTarget = pickBestTarget(client);
            if (tbTarget == null || client.player.distanceTo(tbTarget) > CheatMod.KA_RANGE) {
                CheatMod.tbTargetTicks = 0;
            } else {
                tickTriggerBot(client);
            }
        }

        if (CheatMod.velocity) tickVelocity(client);
        if (CheatMod.fly) tickFly(client);
        if (CheatMod.speed) tickSpeed(client);
    }

    private void tickKillAura(MinecraftClient client) {
        if (CheatMod.kaCooldown > 0) { CheatMod.kaCooldown--; return; }

        PlayerEntity target = pickBestTarget(client);
        if (target == null) return;

        double px = target.getX() + target.getVelocity().x * 2.0;
        double py = target.getY() + target.getVelocity().y * 2.0;
        double pz = target.getZ() + target.getVelocity().z * 2.0;

        float[] rot = calcRotationTo(client, px, py + target.getEyeHeight(target.getPose()), pz);
        smoothRotateAdaptive(client, rot[0], rot[1]);

        if (!isVisible(client, target)) return;

        client.interactionManager.attackEntity(client.player, target);
        client.player.swingHand(Hand.MAIN_HAND);
        CheatMod.kaCooldown = 5 + (int)(Math.random() * 6);
    }

    private void tickTriggerBot(MinecraftClient client) {
        if (CheatMod.tbCooldown > 0) { CheatMod.tbCooldown--; return; }

        PlayerEntity target = pickBestTarget(client);
        if (target == null) return;

        double px = target.getX() + target.getVelocity().x * 2.0;
        double py = target.getY() + target.getVelocity().y * 2.0;
        double pz = target.getZ() + target.getVelocity().z * 2.0;

        float[] rot = calcRotationTo(client, px, py + target.getEyeHeight(target.getPose()), pz);
        smoothRotateAdaptive(client, rot[0], rot[1]);

        if (!isVisible(client, target)) return;

        if (CheatMod.tbTargetTicks < 3) {
            CheatMod.tbTargetTicks++;
            return;
        }

        double dx = target.getX() - client.player.getX();
        double dz = target.getZ() - client.player.getZ();
        double targetYaw = Math.toDegrees(Math.atan2(dz, dx)) - 90.0;
        double deltaYaw = Math.abs(MathHelper.wrapDegrees((float)(targetYaw - client.player.getYaw())));
        if (deltaYaw > 90.0) return;

        if (client.player.getVelocity().length() > 1.0) return;

        client.interactionManager.attackEntity(client.player, target);
        client.player.swingHand(Hand.MAIN_HAND);
        CheatMod.tbCooldown = 5 + (int)(Math.random() * 6);
    }

    private PlayerEntity pickBestTarget(MinecraftClient client) {
        PlayerEntity best = null;
        double bestScore = Double.MAX_VALUE;

        for (PlayerEntity p : client.world.getPlayers()) {
            if (p == client.player || !p.isAlive()) continue;
            if (p.isSpectator() || p.isCreative()) continue;

            double dist = client.player.distanceTo(p);
            if (dist > CheatMod.KA_RANGE) continue;
            if (!isVisible(client, p)) continue;
double dx = p.getX() - client.player.getX();
            double dz = p.getZ() - client.player.getZ();
            double targetYaw = Math.toDegrees(Math.atan2(dz, dx)) - 90.0;
            double deltaYaw = Math.abs(MathHelper.wrapDegrees((float)(targetYaw - client.player.getYaw())));

            double score = dist + deltaYaw * 0.02 + p.getHealth() * 0.1;
            if (score < bestScore) { bestScore = score; best = p; }
        }
        return best;
    }

    private boolean isVisible(MinecraftClient client, Entity target) {
        Vec3d eye = client.player.getEyePos();
        Vec3d to = new Vec3d(target.getX(), target.getY() + target.getHeight() / 2.0, target.getZ());
        var bhr = client.world.raycast(new RaycastContext(
                eye, to, RaycastContext.ShapeType.COLLIDER,
                RaycastContext.FluidHandling.NONE, client.player));
        return bhr.getType() == HitResult.Type.MISS;
    }

    private float[] calcRotationTo(MinecraftClient client, double tx, double ty, double tz) {
        double dx = tx - client.player.getX();
        double dy = ty - (client.player.getY() + client.player.getEyeHeight(client.player.getPose()));
        double dz = tz - client.player.getZ();
        double dist = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float)(Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
        float pitch = (float)(-Math.toDegrees(Math.atan2(dy, dist)));
        return new float[]{yaw, pitch};
    }

    private void smoothRotateAdaptive(MinecraftClient client, float targetYaw, float targetPitch) {
        float jitter = (float)((Math.random() - 0.5) * 1.2);
        targetYaw += jitter;
        targetPitch += jitter;

        float curYaw = client.player.getYaw();
        float deltaYaw = MathHelper.wrapDegrees(targetYaw - curYaw);
        float step = MathHelper.clamp(Math.abs(deltaYaw) * 0.35f, 4f, 18f);
        client.player.setYaw(curYaw + MathHelper.clamp(deltaYaw, -step, step));

        float curPitch = client.player.getPitch();
        float deltaPitch = targetPitch - curPitch;
        float pStep = MathHelper.clamp(Math.abs(deltaPitch) * 0.35f, 4f, 18f);
        client.player.setPitch(curPitch + MathHelper.clamp(deltaPitch, -pStep, pStep));
    }

    private void tickKillAura360(MinecraftClient client) {
        if (CheatMod.kaCooldown > 0) { CheatMod.kaCooldown--; return; }

        List<PlayerEntity> targets = new ArrayList<>();
        for (PlayerEntity p : client.world.getPlayers()) {
            if (p == client.player || !p.isAlive()) continue;
            if (p.isSpectator() || p.isCreative()) continue;
            if (client.player.distanceTo(p) <= CheatMod.KA360_RANGE && isVisible(client, p)) {
                targets.add(p);
            }
        }
        if (targets.isEmpty()) return;

        targets.sort(Comparator.comparingDouble(client.player::distanceTo));
        int hits = Math.min(CheatMod.MAX_TARGETS_360, targets.size());
        float[] rot = calcRotationTo(client, targets.get(0).getX(),
                targets.get(0).getY() + 1.0, targets.get(0).getZ());
        smoothRotateAdaptive(client, rot[0], rot[1]);

        for (int i = 0; i < hits; i++) {
            client.interactionManager.attackEntity(client.player, targets.get(i));
        }
        client.player.swingHand(Hand.MAIN_HAND);
        CheatMod.kaCooldown = 3 + (int)(Math.random() * 4);
    }

    private void tickVelocity(MinecraftClient client) {
        if (client.player.hurtTime > 0) {
            var v = client.player.getVelocity();
            client.player.setVelocity(v.x * 0.5, v.y, v.z * 0.5);
        }
    }

    private void tickFly(MinecraftClient client) {
        if (client.options.jumpKey.isPressed()) {
            client.player.setVelocity(client.player.getVelocity().x, 0.42, client.player.getVelocity().z);
} else if (client.options.sneakKey.isPressed()) {
            client.player.setVelocity(client.player.getVelocity().x, -0.42, client.player.getVelocity().z);
        } else {
            client.player.setVelocity(client.player.getVelocity().x, 0.0, client.player.getVelocity().z);
        }
        client.player.fallDistance = 0;
    }

    private void tickSpeed(MinecraftClient client) {
        if (client.player.isOnGround() && client.player.isSprinting()) {
            var v = client.player.getVelocity();
            client.player.setVelocity(v.x * 1.35, v.y, v.z * 1.35);
        }
    }
}

@Mixin(InGameHud.class)
class InGameHudMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void onRenderHud(DrawContext context, float tickDelta, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;

        int sw = client.getWindow().getScaledWidth();
        int sh = client.getWindow().getScaledHeight();

        for (PlayerEntity p : client.world.getPlayers()) {
            if (p == client.player || !p.isAlive()) continue;
            if (client.player.distanceTo(p) > 64) continue;

            Vec3d pos = new Vec3d(p.getX(), p.getY() + p.getHeight() + 0.2, p.getZ());
            Vec3d cam = client.gameRenderer.getCamera().getCameraPos();

            double dx = pos.x - cam.x;
            double dy = pos.y - cam.y;
            double dz = pos.z - cam.z;

            float yaw = client.gameRenderer.getCamera().getYaw();
            double rad = Math.toRadians(yaw);
            double rx = dx * Math.cos(-rad) - dz * Math.sin(-rad);
            double rz = dx * Math.sin(-rad) + dz * Math.cos(-rad);
            if (rz <= 0.1) continue;

            double fov = client.options.getFov().getValue();
            double scale = (sh / 2.0) / Math.tan(Math.toRadians(fov / 2.0));
            double sx = sw / 2.0 + rx / rz * scale;
            double sy = sh / 2.0 - dy / rz * scale;
          if (sx < -100||  sx > sw + 100||  sy < -100 || sy > sh + 100) continue;

            if (CheatMod.chinaHat) {
                int w = 40;
                context.fill((int)sx - w / 2, (int)sy - 20, (int)sx + w / 2, (int)sy - 16, 0xFFFFD700);
                context.fill((int)sx - w / 4, (int)sy - 24, (int)sx + w / 4, (int)sy - 20, 0xFFFFD700);
                context.fill((int)sx - 4, (int)sy - 28, (int)sx + 4, (int)sy - 24, 0xFFFFD700);
            }
            if (CheatMod.hpIndicator) {
                String hp = String.format("%.0f/%.0f HP", p.getHealth(), p.getMaxHealth());
                int tw = client.textRenderer.getWidth(hp);
                context.drawTextWithShadow(client.textRenderer, Text.literal(hp),
                        (int)sx - tw / 2, (int)sy - 40, 0xFFFF5555);
            }
        }

        int y = 10;
        context.drawTextWithShadow(client.textRenderer, Text.literal("Active potions"), 6, y, 0xFFFF55);
        y += 12;
        for (StatusEffectInstance e : client.player.getStatusEffects()) {
            String name = e.getEffectType().value().getName().getString();
            int sec = e.getDuration() / 20;
            context.drawTextWithShadow(client.textRenderer,
                    Text.literal(name + " " + sec + "s"), 6, y, 0xFFFFFF);
            y += 12;
        }

        y += 6;
        context.drawTextWithShadow(client.textRenderer, Text.literal("Cooldowns"), 6, y, 0xFFFF55);
        y += 12;
        ItemStack main = client.player.getMainHandStack();
        if (!main.isEmpty()) {
            float cd = client.player.getItemCooldownManager().getCooldownProgress(main, tickDelta);
            context.drawTextWithShadow(client.textRenderer,
                    Text.literal(main.getName().getString() + (cd > 0 ? " CD" : " Ready")),
                    6, y, 0xFFFFFF);
        }

        if (CheatMod.targetHud) {
            PlayerEntity target = null;
            double best = CheatMod.KA_RANGE + 2;
            for (PlayerEntity p : client.world.getPlayers()) {
                if (p == client.player || !p.isAlive()) continue;
                double d = client.player.distanceTo(p);
                if (d < best) { best = d; target = p; }
            }
            if (target != null) {
                int cx = sw / 2;
                int cy = sh / 2 - 60;
                context.fill(cx - 90, cy - 6, cx + 90, cy + 44, 0x80000000);
                context.drawCenteredTextWithShadow(client.textRenderer,
                        Text.literal(target.getName().getString()), cx, cy, 0xFFFFFF);
                context.drawCenteredTextWithShadow(client.textRenderer,
                        Text.literal(String.format("%.1f HP | %.1f m", target.getHealth(), best)),
                        cx, cy + 14, 0xFF5555);
                context.drawCenteredTextWithShadow(client.textRenderer,
                        Text.literal("Target"), cx, cy + 28, 0xAAAAAA);
            }
        }

        int rx = sw - 130;
        int ry = 10;
        context.fill(rx - 4, ry - 4, sw - 4, ry + 52, 0x80000000);
        context.drawTextWithShadow(client.textRenderer,
                Text.literal("Server: " + (client.getCurrentServerEntry() != null
                        ? client.getCurrentServerEntry().address : "Singleplayer")),
                rx, ry, 0xFFFF55);
        context.drawTextWithShadow(client.textRenderer,
                Text.literal("TPS: ~20.0"), rx, ry + 14, 0xFFFFFF);
        context.drawTextWithShadow(client.textRenderer,
                Text.literal("Online: " + client.world.getPlayers().size()), rx, ry + 28, 0xFFFFFF);
        context.drawTextWithShadow(client.textRenderer,
                Text.literal("Ping: 0ms"), rx, ry + 42, 0xFFFFFF);

        List<String> mods = new ArrayList<>();
        if (CheatMod.killAura) mods.add("KillAura");
        if (CheatMod.killAura360) mods.add("KillAura360");
        if (CheatMod.triggerBot) mods.add("TriggerBot");
        if (CheatMod.velocity) mods.add("Velocity");
        if (CheatMod.fly) mods.add("Fly");
        if (CheatMod.speed) mods.add("Speed");
        if (CheatMod.fullbright) mods.add("Fullbright");
        if (CheatMod.fpsBoost) mods.add("FpsBoost");
        if (CheatMod.chinaHat) mods.add("ChinaHat");
        if (CheatMod.hpIndicator) mods.add("HPIndicator");

        int my = sh - 10 - mods.size() * 12;
        for (String m : mods) {
            context.drawTextWithShadow(client.textRenderer, Text.literal(m), sw - 80, my, 0x00FF88);
            my += 12;
        }
    }
}
