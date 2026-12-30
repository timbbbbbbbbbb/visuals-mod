package visuals;

import com.google.gson.Gson;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;
import java.nio.file.Files;
import java.nio.file.Path;

public class Visuals implements ClientModInitializer {
    public static class Config {
        public int anim = 1, particle, amount = 1, sky, time, trail, color = 1;
        public boolean kill = true, wings, halo, hat;
    }
    public static Config cfg = new Config();
    static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("visuals.json");

    static final String[] ANIMS = {"Aus", "Explosion", "Ring", "Spirale", "Säule", "Kugel", "Regen"};
    static final String[] NAMES = {"Herzen", "Flammen", "Seelenfeuer", "Blitze", "Krits", "Magie", "Totem", "Sterne", "Schnee", "Kirschblüten", "Noten"};
    static final ParticleEffect[] PARTICLES = {ParticleTypes.HEART, ParticleTypes.FLAME, ParticleTypes.SOUL_FIRE_FLAME,
            ParticleTypes.ELECTRIC_SPARK, ParticleTypes.CRIT, ParticleTypes.ENCHANTED_HIT, ParticleTypes.TOTEM_OF_UNDYING,
            ParticleTypes.END_ROD, ParticleTypes.SNOWFLAKE, ParticleTypes.CHERRY_LEAVES, ParticleTypes.NOTE};
    static final String[] COLORS = {"Normal", "Lila", "Pink", "Rot", "Orange", "Grün", "Türkis", "Schwarz", "Regenbogen"};
    static final int[] RGB = {0xFFFFFF, 0x6A2CB8, 0xFF6EC7, 0xB81E1E, 0xFF8C1A, 0x2FBF4A, 0x1FD6C8, 0x05050A};
    static final String[] TIMES = {"Normal", "Tag", "Sonnenuntergang", "Nacht"};
    static final long[] TICKS = {0, 6000, 12800, 18000};

    private LivingEntity target;
    private int targetTicks, angelTicks, age;
    private double ax, ay, az;
    private float ayaw;

    public static int color(int i) {
        if (i == 8) return 0xFF000000 | MathHelper.hsvToRgb((System.currentTimeMillis() % 10000) / 10000f, 0.7f, 0.9f);
        return 0xFF000000 | RGB[i];
    }

    static void save() {
        try { Files.writeString(FILE, new Gson().toJson(cfg)); } catch (Exception e) { e.printStackTrace(); }
    }

    @Override
    public void onInitializeClient() {
        try {
            if (Files.exists(FILE)) cfg = new Gson().fromJson(Files.readString(FILE), Config.class);
        } catch (Exception e) { e.printStackTrace(); }

        KeyBinding key = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("Visuals Menü", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_L, "Visuals"));

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (world.isClient && player == mc.player && !player.isSpectator() && entity instanceof LivingEntity living) {
                hitEffect(mc.world, living);
                target = living;
                targetTicks = 100;
            }
            return ActionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (key.wasPressed()) mc.setScreen(new Menu());
            if (mc.world == null || mc.player == null || mc.isPaused()) return;
            ClientWorld w = mc.world;
            age++;
            if (cfg.time != 0) w.setTime(w.getTime(), TICKS[cfg.time], false);

            if (target != null) {
                if (target.isDead()) {
                    if (cfg.kill) {
                        ax = target.getX(); ay = target.getY(); az = target.getZ();
                        ayaw = target.bodyYaw;
                        angelTicks = 50;
                    }
                    target = null;
                } else if (--targetTicks <= 0) target = null;
            }
            // Kill-Effekt: Engel aus Partikeln steigt auf
            if (angelTicks > 0) {
                angelTicks--;
                ay += 0.25;
                if (angelTicks % 2 == 0) {
                    for (double h = 0; h < 1.8; h += 0.3) w.addParticle(ParticleTypes.END_ROD, ax, ay + h, az, 0, 0, 0);
                    wings(w, ax, ay, az, ayaw, Math.sin(angelTicks * 0.5) * 0.5, ParticleTypes.END_ROD);
                }
            }

            var p = mc.player;
            if (p.isInvisible() || age % 2 != 0) return;
            ParticleEffect dust = new DustParticleEffect(color(cfg.color), 0.6f);
            double x = p.getX(), y = p.getY(), z = p.getZ();
            if (cfg.wings) wings(w, x, y, z, p.bodyYaw, Math.sin(age * 0.2) * 0.3, dust);
            for (int i = 0; i < 16; i++) {
                double a = i * Math.PI / 8, c = Math.cos(a), s = Math.sin(a);
                if (cfg.halo) w.addParticle(dust, x + c * 0.35, y + p.getHeight() + 0.45, z + s * 0.35, 0, 0, 0);
                if (cfg.hat) {
                    for (int r = 1; r <= 3; r++)
                        w.addParticle(dust, x + c * r * 0.2, y + p.getHeight() + 0.35 - r * 0.08, z + s * r * 0.2, 0, 0, 0);
                }
            }
            if (cfg.trail != 0 && p.getVelocity().horizontalLengthSquared() > 0.003)
                w.addParticle(PARTICLES[cfg.trail - 1], x, y + 0.15, z, 0, 0.02, 0);
        });
    }

    static void wings(ClientWorld w, double x, double y, double z, float yaw, double flap, ParticleEffect effect) {
        double rad = Math.toRadians(yaw), sin = Math.sin(rad), cos = Math.cos(rad);
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 1; i <= 6; i++) {
                double out = i * 0.16, back = 0.3 + flap * out;
                double px = x + cos * out * side + sin * back;
                double pz = z + sin * out * side - cos * back;
                double top = y + 1.3 + Math.sin(i * 0.5) * 0.45;
                w.addParticle(effect, px, top, pz, 0, 0, 0);
                w.addParticle(effect, px, top - 0.2 - i * 0.08, pz, 0, 0, 0);
            }
        }
    }

    static void hitEffect(ClientWorld w, LivingEntity e) {
        if (cfg.anim == 0) return;
        ParticleEffect p = PARTICLES[cfg.particle];
        int n = 20 * cfg.amount;
        double x = e.getX(), y = e.getY(), z = e.getZ(), h = e.getHeight();
        for (int i = 0; i < n; i++) {
            double t = (double) i / n, a = t * Math.PI * 2, c = Math.cos(a), s = Math.sin(a);
            switch (cfg.anim) {
                case 1 -> w.addParticle(p, x, y + h / 2, z, rnd(), rnd(), rnd());
                case 2 -> w.addParticle(p, x + c, y + h / 2, z + s, c * 0.15, 0, s * 0.15);
                case 3 -> w.addParticle(p, x + Math.cos(a * 3) * 0.8, y + t * h, z + Math.sin(a * 3) * 0.8, 0, 0.03, 0);
                case 4 -> w.addParticle(p, x + rnd(), y + t * h * 2, z + rnd(), 0, 0.15, 0);
                case 5 -> {
                    double v = 1 - 2 * t, r = Math.sqrt(1 - v * v), g = i * 2.4;
                    w.addParticle(p, x + Math.cos(g) * r, y + h / 2 + v, z + Math.sin(g) * r, 0, 0, 0);
                }
                case 6 -> w.addParticle(p, x + rnd() * 3, y + h + 1, z + rnd() * 3, 0, -0.2, 0);
                default -> { }
            }
        }
    }

    static double rnd() { return Math.random() - 0.5; }
}
