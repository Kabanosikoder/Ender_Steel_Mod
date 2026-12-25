package net.panther.endersteel.enchantment.effect;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import net.panther.endersteel.item.custom.EnderSteelArmorItem;

/** Adds an evasion charge on kill with the full armor set. The scythe handles the heal without it. */
public record PhantomHarvestEffect() implements EnchantmentEntityEffect {
    public static final MapCodec<PhantomHarvestEffect> CODEC = MapCodec.unit(PhantomHarvestEffect::new);

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity target, Vec3 pos) {
        if (target instanceof LivingEntity victim && !victim.isAlive()
                && item.owner() instanceof Player player && EnderSteelArmorItem.isWearingFullSet(player)) {

            ItemStack chestplate = player.getItemBySlot(EquipmentSlot.CHEST);
            EnderSteelArmorItem.setCharges(chestplate, EnderSteelArmorItem.getCharges(chestplate) + 1);

            level.playSound(null, pos.x(), pos.y(), pos.z(),
                    SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0f, 1.0f);
            level.sendParticles(ParticleTypes.PORTAL,
                    victim.getX(), victim.getY() + 1, victim.getZ(),
                    20, 0.5, 0.5, 0.5, 0.1);
        }
    }

    @Override
    public MapCodec<? extends EnchantmentEntityEffect> codec() {
        return CODEC;
    }
}
