package com.griefkit.modules;

import meteordevelopment.meteorclient.events.entity.EntityRemovedEvent;
import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.renderer.ShapeMode;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.ColorSetting;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Categories;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.client.particle.FireworksSparkParticle;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class HachimiEffect extends Module {
    private static final long ATTACK_WINDOW_MS = 5_000L;
    private static final long DEATH_DEDUPE_MS = 5_000L;

    private final SettingGroup sgGeneral = settings.getDefaultGroup();
    private final SettingGroup sgRender = settings.createGroup("Render");

    private final Setting<Boolean> ignoreSelf = sgGeneral.add(new BoolSetting.Builder()
        .name("ignore-self")
        .description("Does not show effects when you die.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> onlyAttacked = sgGeneral.add(new BoolSetting.Builder()
        .name("only-attacked")
        .description("Only shows effects for targeted players or mobs damaged by you in the last five seconds.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> targetPlayers = sgGeneral.add(new BoolSetting.Builder()
        .name("target-players")
        .description("Show death effects for players.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> targetMobs = sgGeneral.add(new BoolSetting.Builder()
        .name("target-mobs")
        .description("Show death effects for mobs.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> firework = sgGeneral.add(new BoolSetting.Builder()
        .name("firework")
        .description("Creates a colored local firework particle burst at the player's death position.")
        .defaultValue(true)
        .build()
    );

    private final Setting<SettingColor> fireworkColor = sgGeneral.add(new ColorSetting.Builder()
        .name("firework-color")
        .description("Color of the firework burst.")
        .defaultValue(new SettingColor(181, 156, 255))
        .visible(firework::get)
        .build()
    );

    private final Setting<Boolean> lightning = sgGeneral.add(new BoolSetting.Builder()
        .name("lightning")
        .description("Creates local cosmetic lightning at the player's death position.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Integer> strikes = sgGeneral.add(new IntSetting.Builder()
        .name("strikes")
        .description("Number of cosmetic lightning strikes.")
        .defaultValue(1)
        .range(1, 5)
        .sliderRange(1, 5)
        .visible(lightning::get)
        .build()
    );

    private final Setting<Boolean> hive = sgRender.add(new BoolSetting.Builder()
        .name("hive")
        .description("Renders an expanding, rising box effect at the player's death position.")
        .defaultValue(true)
        .build()
    );

    private final Setting<SettingColor> hiveColor = sgRender.add(new ColorSetting.Builder()
        .name("hive-color")
        .description("Color of the fading death box.")
        .defaultValue(new SettingColor(255, 255, 255, 255))
        .visible(hive::get)
        .build()
    );

    private final Setting<Double> hiveDuration = sgRender.add(new DoubleSetting.Builder()
        .name("hive-duration")
        .description("Duration of the animated death box in seconds.")
        .defaultValue(0.7)
        .range(0.1, 1)
        .sliderRange(0.1, 1)
        .visible(hive::get)
        .build()
    );

    private final Setting<Double> hiveCloseSpeed = sgRender.add(new DoubleSetting.Builder()
        .name("hive-close-speed")
        .description("Multiplier for the Hive closing animation speed.")
        .defaultValue(1.0)
        .range(0.1, 5.0)
        .sliderRange(0.1, 5.0)
        .visible(hive::get)
        .build()
    );

    private final Setting<ShapeMode> shapeMode = sgRender.add(new EnumSetting.Builder<ShapeMode>()
        .name("shape-mode")
        .description("Which parts of the animated death box to render.")
        .defaultValue(ShapeMode.Sides)
        .visible(hive::get)
        .build()
    );

    private final Map<UUID, Long> damagedByUs = new HashMap<>();
    private final Map<UUID, Long> handledDeaths = new HashMap<>();
    private final List<DeathEffect> deathEffects = new ArrayList<>();
    private final Set<UUID> deadTargets = new HashSet<>();

    private record DeathEffect(Vec3d position, long createdAt, long durationMs, SettingColor color) {}

    public HachimiEffect() {
        super(Categories.Render, "HachimiEffect", "Adds local visual effects when a targeted player or mob dies.");
    }

    @Override
    public void onDeactivate() {
        clearState();
    }

    @EventHandler
    private void onPacketReceive(PacketEvent.Receive event) {
        if (mc.world == null) return;

        var world = mc.world;
        var packet = event.packet;
        mc.execute(() -> {
            if (!isActive() || mc.world != world || mc.player == null) return;

            if (packet instanceof EntityDamageS2CPacket damagePacket
                && damagePacket.sourceCauseId() == mc.player.getId()) {
                Entity damaged = world.getEntityById(damagePacket.entityId());
                if (damaged instanceof LivingEntity living && living != mc.player) {
                    damagedByUs.put(living.getUuid(), System.currentTimeMillis());
                }
            }

            if (packet instanceof EntityStatusS2CPacket statusPacket && statusPacket.getStatus() == 3) {
                Entity entity = statusPacket.getEntity(world);
                if (entity instanceof LivingEntity living) onEntityDeath(living);
            }
        });
    }

    @EventHandler
    private void onEntityRemoved(EntityRemovedEvent event) {
        if (!(event.entity instanceof LivingEntity living)) return;

        var world = mc.world;
        mc.execute(() -> {
            if (isActive() && mc.world == world && mc.player != null
                && (living.isDead() || living.getHealth() <= 0.0f)) {
                onEntityDeath(living);
            }
        });
    }

    @EventHandler
    private void onTick(TickEvent.Post event) {
        if (mc.player == null || mc.world == null) {
            clearState();
            return;
        }

        long now = System.currentTimeMillis();
        damagedByUs.entrySet().removeIf(entry -> now - entry.getValue() > ATTACK_WINDOW_MS);
        handledDeaths.entrySet().removeIf(entry -> now - entry.getValue() > DEATH_DEDUPE_MS);
        deathEffects.removeIf(effect -> now - effect.createdAt() >= effect.durationMs());

        for (Entity entity : mc.world.getEntities()) {
            if (!(entity instanceof LivingEntity living)) continue;

            UUID uuid = living.getUuid();
            if (!isTarget(living)) {
                deadTargets.remove(uuid);
                continue;
            }
            if (living.isDead()) {
                if (deadTargets.add(uuid)) onEntityDeath(living);
            } else {
                deadTargets.remove(uuid);
            }
        }
    }

    private boolean isTarget(LivingEntity entity) {
        if (entity instanceof PlayerEntity) return targetPlayers.get();
        return targetMobs.get() && entity instanceof MobEntity;
    }

    @EventHandler
    private void onRender3D(Render3DEvent event) {
        if (mc.world == null || !hive.get()) return;

        long now = System.currentTimeMillis();
        Iterator<DeathEffect> iterator = deathEffects.iterator();
        while (iterator.hasNext()) {
            DeathEffect effect = iterator.next();
            long elapsed = now - effect.createdAt();
            if (elapsed >= effect.durationMs()) {
                iterator.remove();
                continue;
            }

            double progress = (double) elapsed / effect.durationMs();
            double eased = 1.0 - Math.pow(1.0 - progress, 5.0);
            double radius = (1.0 - eased) * 1.2;
            SettingColor sideColor = new SettingColor(effect.color());
            sideColor.a = Math.round(sideColor.a * 0.5f);
            SettingColor transparent = new SettingColor(0, 0, 0, 0);
            event.renderer.box(new Box(
                effect.position().x - radius, effect.position().y, effect.position().z - radius,
                effect.position().x + radius, effect.position().y + eased * 8.0, effect.position().z + radius
            ), sideColor, effect.color(), shapeMode.get(), 0);
        }
    }

    private void onEntityDeath(LivingEntity entity) {
        if (mc.player == null || mc.world == null) return;
        if (!isTarget(entity)) return;
        if (ignoreSelf.get() && entity == mc.player) return;

        long now = System.currentTimeMillis();
        Long previousDeath = handledDeaths.get(entity.getUuid());
        if (previousDeath != null && now - previousDeath < DEATH_DEDUPE_MS) return;

        if (onlyAttacked.get()) {
            Long lastDamage = damagedByUs.get(entity.getUuid());
            if (lastDamage == null || now - lastDamage > ATTACK_WINDOW_MS) return;
        }

        handledDeaths.put(entity.getUuid(), now);
        Vec3d position = new Vec3d(entity.getX(), entity.getY(), entity.getZ());

        if (firework.get()) spawnFireworkBurst(position);
        if (lightning.get()) spawnCosmeticLightning(position);
        if (hive.get()) {
            long durationMs = Math.round(hiveDuration.get() * 1000 / hiveCloseSpeed.get());
            deathEffects.add(new DeathEffect(position, now, Math.max(1, durationMs), new SettingColor(hiveColor.get())));
        }
    }

    private void spawnFireworkBurst(Vec3d position) {
        if (mc.particleManager == null) return;

        ThreadLocalRandom random = ThreadLocalRandom.current();
        for (int y = -4; y <= 4; y++) {
            for (int x = -4; x <= 4; x++) {
                for (int z = -4; z <= 4; z++) {
                    double vx = x + (random.nextDouble() - random.nextDouble()) * 0.5;
                    double vy = y + (random.nextDouble() - random.nextDouble()) * 0.5;
                    double vz = z + (random.nextDouble() - random.nextDouble()) * 0.5;
                    double scale = Math.sqrt(vx * vx + vy * vy + vz * vz) / 0.5 + random.nextGaussian() * 0.05;
                    if (scale <= 1.0e-6) continue;

                    var particle = mc.particleManager.addParticle(ParticleTypes.FIREWORK,
                        position.x, position.y, position.z, vx / scale, vy / scale, vz / scale);
                    if (particle instanceof FireworksSparkParticle.Explosion explosion) {
                        explosion.setTrail(false);
                        explosion.setFlicker(false);
                        explosion.setColor(fireworkColor.get().getPacked() | 0xFF000000);
                    }

                    if (y != -4 && y != 4 && x != -4 && x != 4) z += 7;
                }
            }
        }
    }

    private void spawnCosmeticLightning(Vec3d position) {
        for (int i = 0; i < strikes.get(); i++) {
            LightningEntity bolt = new LightningEntity(EntityType.LIGHTNING_BOLT, mc.world);
            bolt.refreshPositionAfterTeleport(position.x, position.y, position.z);
            bolt.setCosmetic(true);
            mc.world.addEntity(bolt);
        }
    }

    private void clearState() {
        damagedByUs.clear();
        handledDeaths.clear();
        deathEffects.clear();
        deadTargets.clear();
    }
}
