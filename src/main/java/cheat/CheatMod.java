package cheat;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.world.RaycastContext;
import org.joml.Matrix4f;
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

    public static boolean killAura = false;
    public static boolean killAura360 = false;
    public static boolean triggerBot = false;
    public static boolean velocity = false;
    public static boolean fly = false;
    public static boolean speed = false;
    public static boolean fullbright = false;
    public static boolean fpsBoost = false;
    public static boolean esp = false;
    public static boolean chinaHat = false;
    public static boolean hpIndicator = false;
    public static boolean hitboxes = false;
    public static boolean targetHud = true;

    public static final double KA_RANGE = 3.0;
    public static final double KA360_RANGE = 4.5;
    public static final int MAX_TARGETS_360 = 3;

    public static int kaCooldown = 0;
    public static int tbCooldown = 0;
    public static boolean rsHeld = false;
    public static boolean firstTick = true;

    public static int origRenderDistance = -1;
    public static boolean origClouds = true;
    public static boolean origEntityShadows = true;
    public static int origParticles = 0;
    public static boolean origVsync = false;
    public static int origMaxFps = 120;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File CONFIG = new File("config/rocket.json");

    public static class Config {
        public boolean killAura, killAura360, triggerBot, velocity, fly, speed;
        public boolean fullbright, fpsBoost, esp, chinaHat, hpIndicator, hitboxes, targetHud;
    }

    public static void loadConfig() {
        try {
            if (!CONFIG.exists()) return;
            Config c = GSON.fromJson(new FileReader(CONFIG), Config.class);
            if (c == null) return;
            killAura = c.killAura; killAura360 = c.killAura360;
            triggerBot = c.triggerBot; velocity = c.velocity;
            fly = c.fly; speed = c.speed;
            fullbright = c.fullbright; fpsBoost = c.fpsBoost; esp = c.esp;
            chinaHat = c.chinaHat; hpIndicator = c.hpIndicator;
            hitboxes = c.hitboxes; targetHud = c.targetHud;
            System.out.println("[ROCKET] Config loaded");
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
            c.fullbright = fullbright; c.fpsBoost = fpsBoost; c.esp = esp;
            c.chinaHat = chinaHat; c.hpIndicator = hpIndicator;
            c.hitboxes = hitboxes; c.targetHud = targetHud;
            FileWriter w = new FileWriter(CONFIG);
            GSON.toJson(c, w);
            w.close();
            System.out.println("[ROCKET] Config saved");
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
        origClouds = client.options.getClouds().getValue();
        origEntityShadows = client.options.getEntityShadows().getValue();
        origParticles = client.options.getParticles().getValue();
        origVsync = client.options.getEnableVsync().getValue();
        origMaxFps = client.options.getMaxFps().getValue();

        client.options.getViewDistance().setValue(2);
        client.options.getClouds().setValue(false);
        client.options.getEntityShadows().setValue(false);
        client.options.getParticles().setValue(2);
        client.options.getEnableVsync().setValue(false);
        client.options.getMaxFps().setValue(300);
        client.options.write();
    }

    public static void restoreFps(MinecraftClient client) {
        if (origRenderDistance < 0) return;
        client.options.getViewDistance().setValue(origRenderDistance);
        client.options.getClouds().setValue(origClouds);
        client.options.getEntityShadows().setValue(origEntityShadows);
        client.options.getParticles().setValue(origParticles);
        client.options.getEnableVsync().setValue(origVsync);
        client.options.getMaxFps().setValue(origMaxFps);
        client.options.write();
    }

    @Override
    public void onInitializeClient() {
        System.out.println("[ROCKET] Celestial-style 1.21.11 — ALL IN ONE");
        loadConfig();
    }

    public static class CelestialMenu extends Screen {
        public CelestialMenu() {
            super(Text.literal("Celestial 1.16.5 Style — 1.21.11"));
        }

        @Override
        protected void init() {
            int cx = this.width / 2;
            int cy = this.height / 2;
            int w = 190, h = 18, gap = 20;

            addBtn(cx, cy - gap * 6, w, h, "KillAura", killAura, () -> killAura = !killAura);
            addBtn(cx, cy - gap * 5, w, h, "KillAura360", killAura360, () -> killAura360 = !killAura360);
            addBtn(cx, cy - gap * 4, w, h, "TriggerBot", triggerBot, () -> triggerBot = !triggerBot);
            addBtn(cx, cy - gap * 3, w, h, "Velocity", velocity, () -> velocity = !velocity);
            addBtn(cx, cy - gap * 2, w, h, "Fly", fly, () -> fly = !fly);
            addBtn(cx, cy - gap, w, h, "Speed", speed, () -> speed = !speed);
            addBtn(cx, cy, w, h, "Fullbright", fullbright, () -> fullbright = !fullbright);
            addBtn(cx, cy + gap, w, h, "ESP", esp, () -> esp = !esp);
            addBtn(cx, cy + gap * 2, w, h, "ChinaHat", chinaHat, () -> chinaHat = !chinaHat);
            addBtn(cx, cy + gap * 3, w, h, "HPIndicator", hpIndicator, () -> hpIndicator = !hpIndicator);
            addBtn(cx, cy + gap * 4, w, h, "Hitboxes", hitboxes, () -> hitboxes = !hitboxes);
            addBtn(cx, cy + gap * 5, w, h, "FpsBoost", fpsBoost, () -> toggleFps(this.client));

            addDrawableChild(ButtonWidget.builder(
                    Text.literal("Save Config"), b -> saveConfig())
                    .dimensions(cx - w / 2, cy + gap * 6, w / 2 - 2, h).build());
            addDrawableChild(ButtonWidget.builder(
                    Text.literal("Close"), b -> this.close())
                    .dimensions(cx + 2, cy + gap * 6, w / 2 - 2, h).build());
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
                    Text.literal("Combat | Movement | Visuals"),
                    this.width / 2, 28, 0x8888FF);
            context.drawCenteredTextWithShadow(this.textRenderer,
                    Text.literal("ЛКМ — toggle | Right Shift — close"),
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

        boolean rsDown = InputUtil.isKeyPressed(client.getWindow().getHandle(), GLFW.GLFW_KEY_RIGHT_SHIFT);
        if (rsDown && !CheatMod.rsHeld) {
            CheatMod.rsHeld = true;
            if (client.currentScreen == null) client.setScreen(new CheatMod.CelestialMenu());
            else if (client.currentScreen instanceof CheatMod.CelestialMenu) client.setScreen(null);
        }
        if (!rsDown) CheatMod.rsHeld = false;

        if (client.currentScreen != null) return;

        if (client.options.keyInventory.isPressed()) CheatMod.killAura = !CheatMod.killAura;
        if (client.options.keyDrop.isPressed()) CheatMod.triggerBot = !CheatMod.triggerBot;
        if (client.options.keyJump.isPressed()) CheatMod.toggleFps(client);

        if (CheatMod.killAura360) tickKillAura360(client);
        else if (CheatMod.killAura) tickKillAura(client);
        if (CheatMod.triggerBot) tickTriggerBot(client);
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
        CheatMod.kaCooldown = 4 + (int)(Math.random() * 5);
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
        var eye = client.player.getEyePos();
        var to = target.getPos().add(0, target.getHeight() / 2, 0);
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

    private void tickTriggerBot(MinecraftClient client) {
        if (CheatMod.tbCooldown > 0) { CheatMod.tbCooldown--; return; }

        Entity hit = client.crosshairTarget instanceof EntityHitResult ehr ? ehr.getEntity() : null;
        if (hit instanceof PlayerEntity p && p != client.player && p.isAlive()
                && client.player.distanceTo(p) <= CheatMod.KA_RANGE) {
            client.interactionManager.attackEntity(client.player, p);
            client.player.swingHand(Hand.MAIN_HAND);
            CheatMod.tbCooldown = 2 + (int)(Math.random() * 3);
        }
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
@Mixin(WorldRenderer.class)
class WorldRendererMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void onRender(MatrixStack matrices, float tickDelta, long limitTime,
                          boolean renderBlockOutline, Camera camera, GameRenderer gameRenderer,
                          LightmapTextureManager lightmapTextureManager, Matrix4f projectionMatrix,
                          CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;
        if (!CheatMod.chinaHat && !CheatMod.hitboxes) return;

        VertexConsumerProvider.Immediate immediate = client.getBufferBuilders().getEntityVertexConsumers();

        for (PlayerEntity p : client.world.getPlayers()) {
            if (p == client.player || !p.isAlive()) continue;
            if (client.player.distanceTo(p) > 64) continue;

            double x = p.getX() - camera.getPos().x;
            double y = p.getY() - camera.getPos().y;
            double z = p.getZ() - camera.getPos().z;

            if (CheatMod.chinaHat) {
                matrices.push();
                matrices.translate(x, y + p.getHeight() + 0.2, z);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-p.getYaw()));
                VertexConsumer vc = immediate.getBuffer(RenderLayer.getLines());
                float r = 0.45f, h = 0.35f;
                int seg = 8;
                for (int i = 0; i < seg; i++) {
                    float a1 = (float)(2 * Math.PI * i / seg);
                    float a2 = (float)(2 * Math.PI * (i + 1) / seg);
                    float x1 = MathHelper.cos(a1) * r, z1 = MathHelper.sin(a1) * r;
                    float x2 = MathHelper.cos(a2) * r, z2 = MathHelper.sin(a2) * r;
                    vc.vertex(matrices.peek().getPositionMatrix(), x1, 0, z1).color(255, 215, 0, 255).normal(0, 1, 0);
                    vc.vertex(matrices.peek().getPositionMatrix(), x2, 0, z2).color(255, 215, 0, 255).normal(0, 1, 0);
                    vc.vertex(matrices.peek().getPositionMatrix(), x1, 0, z1).color(255, 215, 0, 255).normal(0, 1, 0);
                    vc.vertex(matrices.peek().getPositionMatrix(), 0, h, 0).color(255, 215, 0, 255).normal(0, 1, 0);
                }
                matrices.pop();
            }

            if (CheatMod.hitboxes) {
                Box box = p.getBoundingBox().offset(-camera.getPos().x, -camera.getPos().y, -camera.getPos().z);
                VertexConsumer vc = immediate.getBuffer(RenderLayer.getLines());
                drawBox(matrices, vc, box, 255, 0, 0, 255);
            }
        }
        immediate.draw();
    }

    private void drawBox(MatrixStack matrices, VertexConsumer vc, Box box, int r, int g, int b, int a) {
        var m = matrices.peek().getPositionMatrix();
        float x1 = (float)box.minX, y1 = (float)box.minY, z1 = (float)box.minZ;
        float x2 = (float)box.maxX, y2 = (float)box.maxY, z2 = (float)box.maxZ;
        vc.vertex(m, x1, y1, z1).color(r, g, b, a).normal(0, 1, 0);
        vc.vertex(m, x2, y1, z1).color(r, g, b, a).normal(0, 1, 0);
        vc.vertex(m, x2, y1, z2).color(r, g, b, a).normal(0, 1, 0);
        vc.vertex(m, x1, y1, z2).color(r, g, b, a).normal(0, 1, 0);
        vc.vertex(m, x1, y1, z1).color(r, g, b, a).normal(0, 1, 0);

        vc.vertex(m, x1, y2, z1).color(r, g, b, a).normal(0, 1, 0);
        vc.vertex(m, x2, y2, z1).color(r, g, b, a).normal(0, 1, 0);
        vc.vertex(m, x2, y2, z2).color(r, g, b, a).normal(0, 1, 0);
        vc.vertex(m, x1, y2, z2).color(r, g, b, a).normal(0, 1, 0);
        vc.vertex(m, x1, y2, z1).color(r, g, b, a).normal(0, 1, 0);

        vc.vertex(m, x1, y1, z1).color(r, g, b, a).normal(0, 1, 0);
        vc.vertex(m, x1, y2, z1).color(r, g, b, a).normal(0, 1, 0);
vc.vertex(m, x2, y1, z1).color(r, g, b, a).normal(0, 1, 0);
        vc.vertex(m, x2, y2, z1).color(r, g, b, a).normal(0, 1, 0);
        vc.vertex(m, x2, y1, z2).color(r, g, b, a).normal(0, 1, 0);
        vc.vertex(m, x2, y2, z2).color(r, g, b, a).normal(0, 1, 0);
        vc.vertex(m, x1, y1, z2).color(r, g, b, a).normal(0, 1, 0);
        vc.vertex(m, x1, y2, z2).color(r, g, b, a).normal(0, 1, 0);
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
        if (CheatMod.esp) mods.add("ESP");
        if (CheatMod.chinaHat) mods.add("ChinaHat");
        if (CheatMod.hpIndicator) mods.add("HPIndicator");
        if (CheatMod.hitboxes) mods.add("Hitboxes");

        int my = sh - 10 - mods.size() * 12;
        for (String m : mods) {
            context.drawTextWithShadow(client.textRenderer, Text.literal(m), sw - 80, my, 0x00FF88);
            my += 12;
        }
    }
}
