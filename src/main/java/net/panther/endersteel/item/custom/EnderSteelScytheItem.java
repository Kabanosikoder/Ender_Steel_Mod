package net.panther.endersteel.item.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.panther.endersteel.component.EnderSteelDataComponents;
import net.panther.endersteel.config.ModConfig;
import net.panther.endersteel.enchantment.ModEnchantments;

import java.util.List;

public class EnderSteelScytheItem extends SwordItem {
    private static final int ABILITY_COOLDOWN = 300;
    private Entity lastKilledEntity = null;

    public EnderSteelScytheItem(Tier tier, Properties properties) {
        super(tier, properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (ModEnchantments.getLevel(level.registryAccess(), ModEnchantments.GAZING_VOID, stack) <= 0) {
            return InteractionResultHolder.pass(stack);
        }

        if (player.getCooldowns().isOnCooldown(this)) {
            player.displayClientMessage(Component.literal("Ability is on cooldown!").withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.pass(stack);
        }

        setVoidGazeActive(stack, true);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ENDER_EYE_DEATH, SoundSource.PLAYERS, 1.0F, 0.5F);
        player.displayClientMessage(Component.literal("Void Gaze activated!").withStyle(ChatFormatting.DARK_PURPLE), true);
        player.getCooldowns().addCooldown(this, ABILITY_COOLDOWN);
        return InteractionResultHolder.success(stack);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker instanceof Player player && player.level() instanceof ServerLevel level
                && !target.isAlive() && target != lastKilledEntity
                && ModEnchantments.getLevel(level.registryAccess(), ModEnchantments.PHANTOM_HARVEST, stack) > 0) {
            lastKilledEntity = target;
            onPhantomHarvestKill(level, player);
        }

        return super.hurtEnemy(stack, target, attacker);
    }

    private static void onPhantomHarvestKill(ServerLevel level, Player player) {
        if (!EnderSteelArmorItem.isWearingFullSet(player)) {
            player.heal(ModConfig.PHANTOM_HARVEST_HEAL_AMOUNT.get());
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.HONEY_DRINK, SoundSource.PLAYERS, 0.5f, 1.0f);
            return;
        }

        // PhantomHarvestEffect adds the charge itself right after this, so only play the feedback here.
        if (EnderSteelArmorItem.getCharges(player.getItemBySlot(EquipmentSlot.CHEST)) < ModConfig.MAX_EVASION_CHARGES.get()) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.PLAYERS, 0.5f, 1.2f);

            RandomSource random = level.getRandom();
            for (int i = 0; i < 15; i++) {
                level.sendParticles(ParticleTypes.PORTAL,
                        player.getX() + (random.nextDouble() - 0.5) * 2.0,
                        player.getY() + random.nextDouble() * 2.0,
                        player.getZ() + (random.nextDouble() - 0.5) * 2.0,
                        1, 0, 0, 0, 0);
            }
        }
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (ModEnchantments.getLevel(context.registries(), ModEnchantments.GAZING_VOID, stack) > 0) {
            tooltip.add(Component.translatable("tooltip.ender_steel.void_gaze_activate").withStyle(ChatFormatting.DARK_PURPLE));
            tooltip.add(Component.translatable("tooltip.ender_steel.void_gaze_effect").withStyle(ChatFormatting.GRAY));
        }
    }

    public static boolean isVoidGazeActive(ItemStack stack) {
        return stack.getOrDefault(EnderSteelDataComponents.VOID_GAZE_ACTIVE, false);
    }

    public static void setVoidGazeActive(ItemStack stack, boolean active) {
        stack.set(EnderSteelDataComponents.VOID_GAZE_ACTIVE, active);
    }
}
