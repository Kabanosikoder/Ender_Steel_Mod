package net.panther.endersteel.enchantment.effect;

import com.mojang.serialization.MapCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import net.panther.endersteel.effect.ModEffects;
import net.panther.endersteel.item.custom.EnderSteelScytheItem;

public record GazingVoidEffect() implements EnchantmentEntityEffect {
    public static final MapCodec<GazingVoidEffect> CODEC = MapCodec.unit(GazingVoidEffect::new);

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity target, Vec3 pos) {
        if (target instanceof LivingEntity victim
                && item.owner() instanceof Player
                && item.itemStack().getItem() instanceof EnderSteelScytheItem
                && EnderSteelScytheItem.isVoidGazeActive(item.itemStack())) {

            int duration = 60 + (enchantmentLevel * 20); // Base 3 seconds + 1 second per level
            victim.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, duration, 0));
            victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, duration, 1));
            victim.addEffect(new MobEffectInstance(ModEffects.GAZING_VOID, duration, 0));

            EnderSteelScytheItem.setVoidGazeActive(item.itemStack(), false);

            level.playSound(null, target.getX(), target.getY(), target.getZ(),
                    SoundEvents.ENDERMAN_SCREAM, SoundSource.PLAYERS, 1.0F, 0.5F);
        }
    }

    @Override
    public MapCodec<? extends EnchantmentEntityEffect> codec() {
        return CODEC;
    }
}
