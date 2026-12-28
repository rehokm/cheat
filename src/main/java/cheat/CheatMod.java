package cheat;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.ParticlesMode;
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
import net.minecraft.util.math.Vec3d;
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
    public static ParticlesMode origParticles = ParticlesMode.ALL;
    public static boolean origEntityShadows = true;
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
        origParticles = client.options.getParticles().getValue();
        origEntityShadows = client.options.getEntityShadows().getValue();
        origVsync = client.options.getEnableVsync().getValue();
        origMaxFps = client.options.getMaxFps().getValue();

        client.options.getViewDistance().setValue(2);
        client.options.getParticles().setValue(ParticlesMode.MINIMAL);
        client.options.getEntityShadows().setValue(false);
        client.options.getEnableVsync().setValue(false);
        client.options.getMaxFps().setValue(300);
        client.options.write();
    }

    public static void restoreFps(MinecraftClient client) {
        if (origRenderDistance < 0) return;
        client.options.getViewDistance().setValue(origRenderDistance);
        client.options.getParticles().setValue(origParticles);
        client.options.getEntityShadows().setValue(origEntityShadows);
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
            if (client.currentScreen == null) client.setScreen(new CheatMod.CelestialMenu());
            else if (client.currentScreen instanceof CheatMod.CelestialMenu) client.setScreen(null);
        }
        if (!rsDown) CheatMod.rsHeld = false;

        if (client.currentScreen != null) return;

        if (client.options.inventoryKey.isPressed()) CheatMod.killAura = !CheatMod.killAura;
        if (client.options.dropKey.isPressed()) CheatMod.triggerBot = !CheatMod.triggerBot;
        if (client.options.jumpKey.isPressed()) CheatMod.toggleFps(client);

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
        float yaw = (float)(Math.toDegrees(Math.atan2(dz, dx)) - 90.
