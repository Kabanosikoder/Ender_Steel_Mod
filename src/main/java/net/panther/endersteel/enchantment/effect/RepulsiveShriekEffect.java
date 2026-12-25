package net.panther.endersteel.enchantment.effect;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import net.panther.endersteel.config.ModConfig;

public record RepulsiveShriekEffect() implements EnchantmentEntityEffect {
    private static final double NORMAL_RADIUS = 5.0;
    private static final double LAST_CHARGE_RADIUS = 10.0;

    public static final MapCodec<RepulsiveShriekEffect> CODEC = MapCodec.unit(RepulsiveShriekEffect::new);

    public static void onPlayerDamaged(Player player, Entity attacker, float amount, boolean isLastCharge) {
        if (!(player.level() instanceof ServerLevel level)) return;

        double effectRadius = isLastCharge ? LAST_CHARGE_RADIUS : NORMAL_RADIUS;
        Vec3 playerPos = player.position();
        RandomSource random = player.getRandom();

        for (int i = 0; i < 360; i += isLastCharge ? 5 : 10) {
            double angle = Math.toRadians(i);
            double x = playerPos.x + Math.cos(angle) * effectRadius;
            double z = playerPos.z + Math.sin(angle) * effectRadius;

            level.sendParticles(ParticleTypes.SONIC_BOOM, x, playerPos.y + 1.0, z, 1, 0, 0, 0, 0);

            if (isLastCharge || random.nextFloat() < 0.3f) {
                level.sendParticles(ParticleTypes.SCULK_SOUL,
                        x, playerPos.y + random.nextFloat() * 2.0, z,
                        isLastCharge ? 2 : 1, 0, 0.2, 0, 0.05);
            }
        }

        // Apply knockback and damage to nearby entities
        float reflectedDamage = amount * ModConfig.REPULSIVE_SHRIEK_DAMAGE_REFLECTION.get().floatValue();
        double knockback = ModConfig.REPULSIVE_SHRIEK_KNOCKBACK.get() * (isLastCharge ? 1.5 : 1.0);

        for (Entity entity : level.getEntities(player, player.getBoundingBox().inflate(effectRadius))) {
            if (!(entity instanceof LivingEntity livingEntity)) continue;

            Vec3 entityPos = entity.position();
            Vec3 pushDirection = entityPos.subtract(playerPos).normalize();
            double distance = entityPos.distanceTo(playerPos);

            for (double d = 0.5; d < distance; d += 0.5) {
                Vec3 particlePos = playerPos.add(pushDirection.scale(d));
                level.sendParticles(ParticleTypes.SONIC_BOOM,
                        particlePos.x, particlePos.y + 1.0, particlePos.z, 1, 0, 0, 0, 0);
                if (random.nextFloat() < (isLastCharge ? 0.5 : 0.3)) {
                    level.sendParticles(ParticleTypes.PORTAL,
                            particlePos.x, particlePos.y + 1.0, particlePos.z, 2, 0, 0, 0, 0.5);
                }
            }

            entity.setDeltaMovement(pushDirection.x * knockback, 0.4, pushDirection.z * knockback);
            entity.hurtMarked = true;

            if (isLastCharge) {
                // On last charge, apply damage to all surrounding entities
                float damageMultiplier = 1.0f - (float) (distance / LAST_CHARGE_RADIUS);
                if (damageMultiplier > 0) {
                    livingEntity.hurt(player.damageSources().magic(), reflectedDamage * damageMultiplier);
                }
            } else if (entity == attacker) {
                // Apply damage reflection to attacker only during normal charges
                livingEntity.hurt(player.damageSources().magic(), reflectedDamage);
            }
        }

        level.playSound(null, playerPos.x, playerPos.y, playerPos.z,
                SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 1.0f, isLastCharge ? 0.8f : 1.5f);
    }

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity target, Vec3 pos) {
        if (item.owner() instanceof Player player && target instanceof LivingEntity) {
            onPlayerDamaged(player, target, enchantmentLevel * 2.0f, enchantmentLevel >= 3);
        }
    }

    @Override
    public MapCodec<? extends EnchantmentEntityEffect> codec() {
        return CODEC;
    }
}
