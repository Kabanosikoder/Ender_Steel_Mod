package net.panther.endersteel.enchantment.effect;

import com.mojang.serialization.MapCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import net.panther.endersteel.util.TeleportUtil;

public record VoidStrikeEffect() implements EnchantmentEntityEffect {
    public static final MapCodec<VoidStrikeEffect> CODEC = MapCodec.unit(VoidStrikeEffect::new);

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity target, Vec3 pos) {
        if (target instanceof LivingEntity victim && item.owner() instanceof Player
                && level.getRandom().nextFloat() < 0.5f) {
            TeleportUtil.teleportRandomly(victim, 5.0);
        }
    }

    @Override
    public MapCodec<? extends EnchantmentEntityEffect> codec() {
        return CODEC;
    }
}
