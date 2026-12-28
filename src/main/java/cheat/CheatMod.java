package cheat;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.MinecraftClient;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;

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
}
