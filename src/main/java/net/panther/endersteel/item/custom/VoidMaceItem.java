package net.panther.endersteel.item.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.panther.endersteel.component.EnderSteelDataComponents;
import net.panther.endersteel.effect.ModEffects;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class VoidMaceItem extends MaceItem {
    private static final int DASH_COOLDOWN = 140;
    private static final float DASH_SPEED = 0.5f;
    private static final float DASH_RANGE = 3.75f;
    private static final float EFFECT_RADIUS = 6.0f;

    private static final int PULL_COOLDOWN = 60; // 3 second cooldown
    private static final float PULL_RANGE = 20.0f;
    private static final float PULL_STRENGTH = 1.25f;
    private static final double PULL_CONE_ANGLE = Math.toRadians(30); // 30 degree cone
    private static final int GROUND_DURATION = 60;

    private static final int MAX_SOCKETS = 4;
    private static final String EYE_TYPE = "eye";
    private static final String PEARL_TYPE = "pearl";
    private final Tier tier;

    public VoidMaceItem(Tier tier, Properties properties) {
        super(properties.attributes(MaceItem.createAttributes()));
        this.tier = tier;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);

        int filledSockets = getFilledSockets(stack);
        String socketType = getSocketType(stack);

        tooltip.add(Component.translatable("tooltip.void_mace.sockets", filledSockets, MAX_SOCKETS)
                .withStyle(ChatFormatting.GRAY));

        if (socketType.isEmpty()) {
            tooltip.add(Component.translatable("tooltip.void_mace.unsocketed").withStyle(ChatFormatting.DARK_GRAY));
        } else {
            tooltip.add(Component.translatable("tooltip.void_mace.socket_type." + socketType, filledSockets)
                    .withStyle(ChatFormatting.DARK_PURPLE));
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player user, InteractionHand hand) {
        ItemStack stack = user.getItemInHand(hand);

        if (user.isShiftKeyDown() && hand == InteractionHand.MAIN_HAND) {
            // Only activate if the mace has ender pearl sockets
            if (PEARL_TYPE.equals(getSocketType(stack)) && getFilledSockets(stack) > 0) {
                if (!level.isClientSide) {
                    pullAndGroundEntities(user, stack);
                }
                user.getCooldowns().addCooldown(this, PULL_COOLDOWN);
                return InteractionResultHolder.success(stack);
            }
            return InteractionResultHolder.pass(stack);
        }

        if (hand == InteractionHand.MAIN_HAND) {
            ItemStack offhandStack = user.getOffhandItem();
            if (offhandStack.is(Items.ENDER_EYE) || offhandStack.is(Items.ENDER_PEARL)) {
                String type = offhandStack.is(Items.ENDER_EYE) ? EYE_TYPE : PEARL_TYPE;
                // The server does the socketing, but the client has to stop here too or it would predict a dash
                if (!level.isClientSide && addSocket(stack, type, user)) {
                    offhandStack.shrink(1);
                    user.displayClientMessage(Component.translatable("message.void_mace.socket_added",
                            type.equals(EYE_TYPE) ? "Eye of Ender" : "Ender Pearl"), true);
                    level.playSound(null, user.getX(), user.getY(), user.getZ(),
                            SoundEvents.LODESTONE_COMPASS_LOCK, SoundSource.PLAYERS, 1.0f, 1.0f);
                }
                return InteractionResultHolder.success(stack);
            }
        }

        int sockets = getFilledSockets(stack);
        if (EYE_TYPE.equals(getSocketType(stack)) && sockets > 0) {
            performDash(user);
            stack.set(EnderSteelDataComponents.VOID_MACE_SOCKETS, sockets - 1);
            level.playSound(null, user.getX(), user.getY(), user.getZ(),
                    SoundEvents.ENDER_EYE_DEATH, SoundSource.PLAYERS, 1.25f, 0.25f);
            return InteractionResultHolder.success(stack);
        }

        return super.use(level, user, hand);
    }

    private void performDash(Player player) {
        if (player.getCooldowns().isOnCooldown(this)) return;

        Vec3 look = player.getLookAngle().normalize();
        player.setDeltaMovement(look.scale(DASH_SPEED * DASH_RANGE));
        player.hurtMarked = true;

        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ENDER_DRAGON_GROWL, SoundSource.PLAYERS, 0.75f, 0.25f);

        player.getCooldowns().addCooldown(this, DASH_COOLDOWN);

        if (player.level() instanceof ServerLevel level) {
            spawnDashParticles(level, player.position(), look);
            affectEntitiesInPath(level, player, player.position(), look);
        }
    }

    private static void spawnDashParticles(ServerLevel level, Vec3 startPos, Vec3 direction) {
        for (int i = 0; i < 10; i++) {
            Vec3 pos = startPos.add(direction.scale(i / 10.0 * DASH_RANGE));
            level.sendParticles(ParticleTypes.DRAGON_BREATH, pos.x, pos.y + 1.0, pos.z, 5, 0.2, 0.2, 0.2, 0.02);
            level.sendParticles(ParticleTypes.FLAME, pos.x, pos.y + 1.0, pos.z, 3, 0.1, 0.1, 0.1, 0.05);
        }
    }

    private static void affectEntitiesInPath(Level level, LivingEntity source, Vec3 startPos, Vec3 direction) {
        AABB box = new AABB(
                startPos.x - EFFECT_RADIUS,
                startPos.y - 1.0,
                startPos.z - EFFECT_RADIUS,
                startPos.x + EFFECT_RADIUS,
                startPos.y + 2.0,
                startPos.z + EFFECT_RADIUS
        ).expandTowards(direction.scale(DASH_RANGE));

        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, box, e -> e != source && e.isAlive())) {
            entity.igniteForSeconds(6);
            entity.addEffect(new MobEffectInstance(ModEffects.GAZING_VOID, 60, 0));

            Vec3 away = entity.position().subtract(startPos).normalize().scale(0.5);
            entity.push(away.x, 0.2, away.z);
        }
    }

    private static void pullAndGroundEntities(Player user, ItemStack stack) {
        if (!(user.level() instanceof ServerLevel level)) return;

        int sockets = getFilledSockets(stack);
        if (sockets <= 0) return;
        stack.set(EnderSteelDataComponents.VOID_MACE_SOCKETS, sockets - 1);

        Vec3 startPos = user.getEyePosition();
        Vec3 lookVec = user.getViewVector(1.0f);

        List<LivingEntity> entities = level.getEntitiesOfClass(
                LivingEntity.class,
                user.getBoundingBox().expandTowards(lookVec.scale(PULL_RANGE)).inflate(1.0, 2.0, 1.0),
                entity -> {
                    if (entity == user || !entity.isAlive()) return false;

                    // Is entity within the cone?
                    Vec3 toEntity = entity.position().subtract(startPos).normalize();
                    double angle = Math.acos(toEntity.dot(lookVec));
                    return angle < PULL_CONE_ANGLE && entity.distanceTo(user) < PULL_RANGE;
                }
        );

        if (entities.isEmpty()) return;

        level.playSound(null, user.getX(), user.getY(), user.getZ(),
                SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0f, 0.01f);

        int groundDuration = GROUND_DURATION + (sockets * 30); // 1.5s per socket
        for (LivingEntity entity : entities) {
            entity.setDeltaMovement(user.position().subtract(entity.position()).normalize()
                    .scale(PULL_STRENGTH * (1 + sockets * 0.2))); // Scales with socket count
            entity.hurtMarked = true;

            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, groundDuration, 3, false, true, true));
            entity.addEffect(new MobEffectInstance(ModEffects.GAZING_VOID, groundDuration, 0, false, true, true));

            level.sendParticles(ParticleTypes.REVERSE_PORTAL,
                    entity.getX(), entity.getY() + entity.getBbHeight() / 2, entity.getZ(),
                    10, 0.5, 0.5, 0.5, 0.1);
        }
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repairCandidate) {
        return this.tier.getRepairIngredient().test(repairCandidate) || super.isValidRepairItem(stack, repairCandidate);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 1000;
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return true;
    }

    @Override
    public int getEnchantmentValue() {
        return this.tier.getEnchantmentValue();
    }

    public static int getFilledSockets(ItemStack stack) {
        return stack.getOrDefault(EnderSteelDataComponents.VOID_MACE_SOCKETS, 0);
    }

    public static String getSocketType(ItemStack stack) {
        return stack.getOrDefault(EnderSteelDataComponents.SOCKET_TYPE, "");
    }

    public static boolean canAddSocket(ItemStack stack, String type) {
        int currentSockets = getFilledSockets(stack);
        String currentType = getSocketType(stack);
        return currentSockets < MAX_SOCKETS && (currentSockets == 0 || currentType.isEmpty() || currentType.equals(type));
    }

    public static boolean addSocket(ItemStack stack, String type, @Nullable Player player) {
        if (!canAddSocket(stack, type)) {
            String currentType = getSocketType(stack);
            if (!currentType.isEmpty() && !currentType.equals(type) && player != null) {
                player.displayClientMessage(Component.translatable("message.void_mace.wrong_socket_type")
                        .withStyle(ChatFormatting.RED), true);
            }
            return false;
        }

        stack.set(EnderSteelDataComponents.VOID_MACE_SOCKETS, getFilledSockets(stack) + 1);
        stack.set(EnderSteelDataComponents.SOCKET_TYPE, type);

        if (player != null) {
            player.playSound(SoundEvents.LODESTONE_COMPASS_LOCK, 0.5f, 1.0f);
        }
        return true;
    }
}
