package net.panther.endersteel.item.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.panther.endersteel.component.EnderSteelDataComponents;
import net.panther.endersteel.enchantment.ModEnchantments;
import net.panther.endersteel.util.TeleportUtil;

import java.util.List;

public class EnderSteelSwordItem extends SwordItem {
    private static final int MAX_STORED_PEARLS = 10;
    private static final float STREAK_BASE_CHANCE = 0.5f;

    public EnderSteelSwordItem(Tier tier, Properties properties) {
        super(tier, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.ender_steel.sword.pearls_stored", getStoredPearls(stack), MAX_STORED_PEARLS)
                .withStyle(ChatFormatting.DARK_PURPLE));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        ItemStack offhandStack = player.getOffhandItem();

        if (offhandStack.is(Items.ENDER_PEARL)) {
            int storedPearls = getStoredPearls(stack);

            if (storedPearls < MAX_STORED_PEARLS) {
                if (!player.isCreative()) {
                    offhandStack.shrink(1);
                }
                setStoredPearls(stack, storedPearls + 1);

                if (!level.isClientSide) {
                    player.displayClientMessage(Component.translatable("item.endersteel.ender_steel_sword.pearls_stored",
                            storedPearls + 1, MAX_STORED_PEARLS).withStyle(ChatFormatting.DARK_PURPLE), true);
                }
                return InteractionResultHolder.success(stack);
            }
        }
        return InteractionResultHolder.pass(stack);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        // I know this looks bad but it works
        if (attacker.level() instanceof ServerLevel level && target.isAlive() && getStoredPearls(stack) > 0) {
            int streakLevel = ModEnchantments.getLevel(level.registryAccess(), ModEnchantments.ENDER_STREAK, stack);

            if (ModEnchantments.getLevel(level.registryAccess(), ModEnchantments.VOID_STRIKE, stack) > 0) {
                if (attacker instanceof Player && level.getRandom().nextFloat() < 0.25f) {  // 25% chance
                    TeleportUtil.teleportRandomly(target, 5.0);
                    setStoredPearls(stack, getStoredPearls(stack) - 1);
                }
            } else if (streakLevel > 0) {
                applyStreak(level, stack, streakLevel, target, attacker);
            }
        }
        return super.hurtEnemy(stack, target, attacker);
    }

    private static void applyStreak(ServerLevel level, ItemStack stack, int streakLevel, LivingEntity target, LivingEntity attacker) {
        RandomSource random = level.getRandom();
        int currentStreak = getStreak(stack);

        // Calculate chance: 50% base + 5% per streak
        if (random.nextFloat() >= STREAK_BASE_CHANCE + currentStreak * 0.05f) {
            return;
        }

        setStoredPearls(stack, getStoredPearls(stack) - 1);

        if (currentStreak >= 10) {
            setStreak(stack, 0); // Reset streak at 10
            level.playSound(null, attacker.getX(), attacker.getY(), attacker.getZ(),
                    SoundEvents.ENDER_EYE_DEATH, SoundSource.PLAYERS, 1.0F, 0.5F);
        } else {
            setStreak(stack, currentStreak + 1);
            if (attacker instanceof Player) {
                for (int i = 0; i < 15; i++) {
                    level.sendParticles(ParticleTypes.PORTAL,
                            attacker.getX() + (random.nextDouble() - 0.5) * 2.0,
                            attacker.getY() + random.nextDouble() * 2.0,
                            attacker.getZ() + (random.nextDouble() - 0.5) * 2.0,
                            1, 0, 0, 0, 0);
                }
            }
        }

        float bonusDamage = currentStreak * 0.5f * streakLevel;
        if (bonusDamage > 0) {
            target.hurt(target.damageSources().magic(), bonusDamage);
            level.playSound(null, attacker.getX(), attacker.getY(), attacker.getZ(),
                    SoundEvents.ENDERMAN_HURT, SoundSource.PLAYERS, 1.0F, 1.0F);
        }
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
        if (level instanceof ServerLevel serverLevel && miner instanceof Player player) {
            float sweepDamage = 2.0f + (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.75f;
            double range = 1.5;
            Vec3 center = player.position();

            for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class,
                    new AABB(center, center).inflate(range))) {
                if (target != player && !player.isAlliedTo(target) && player.distanceToSqr(target) < range * range) {
                    target.knockback(0.4f,
                            Mth.sin(player.getYRot() * Mth.DEG_TO_RAD),
                            -Mth.cos(player.getYRot() * Mth.DEG_TO_RAD));
                    target.hurt(level.damageSources().playerAttack(player), sweepDamage);

                    serverLevel.sendParticles(ParticleTypes.SWEEP_ATTACK,
                            target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(),
                            5, 0.1, 0.1, 0.1, 0.0);
                }
            }

            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0F, 1.0F);
        }
        return super.mineBlock(stack, level, state, pos, miner);
    }

    private static int getStoredPearls(ItemStack stack) {
        return stack.getOrDefault(EnderSteelDataComponents.STORED_PEARLS, 0);
    }

    private static void setStoredPearls(ItemStack stack, int pearls) {
        stack.set(EnderSteelDataComponents.STORED_PEARLS, Math.min(pearls, MAX_STORED_PEARLS));
    }

    private static int getStreak(ItemStack stack) {
        return stack.getOrDefault(EnderSteelDataComponents.TELEPORT_STREAK, 0);
    }

    private static void setStreak(ItemStack stack, int streak) {
        stack.set(EnderSteelDataComponents.TELEPORT_STREAK, streak);
    }
}
