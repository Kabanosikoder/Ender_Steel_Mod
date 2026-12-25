package net.panther.endersteel.event;

import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.panther.endersteel.config.ModConfig;
import net.panther.endersteel.enchantment.ModEnchantments;
import net.panther.endersteel.enchantment.effect.RepulsiveShriekEffect;
import net.panther.endersteel.item.custom.EnderSteelArmorItem;
import net.panther.endersteel.util.TeleportUtil;

import java.util.Set;

public class EnderSteelArmorEvents {
    private static final String EVASION_COOLDOWN_KEY = "evasion_cooldown";

    private static final Set<ResourceKey<DamageType>> UNDODGEABLE_DAMAGE = Set.of(
            DamageTypes.IN_WALL,          // Suffocation
            DamageTypes.FALL,             // Fall damage
            DamageTypes.FLY_INTO_WALL,    // Kinetic (Elytra)
            DamageTypes.GENERIC_KILL,     // /kill
            DamageTypes.WITHER,           // Wither effect
            DamageTypes.STARVE,           // Starvation
            DamageTypes.FELL_OUT_OF_WORLD, // Void damage
            DamageTypes.DRAGON_BREATH,    // Dragon breath
            DamageTypes.INDIRECT_MAGIC,   // Poison/harming effects
            DamageTypes.MAGIC,            // Magic damage
            DamageTypes.STALAGMITE,       // Falling on stalagmites
            DamageTypes.SWEET_BERRY_BUSH, // Sweet berry bush
            DamageTypes.THROWN            // Thrown projectiles (eggs, snowballs)
    );

    public static void register(IEventBus gameEventBus) {
        gameEventBus.addListener(EnderSteelArmorEvents::onPlayerLoggedIn);
        gameEventBus.addListener(EnderSteelArmorEvents::onServerTick);
        gameEventBus.addListener(EnderSteelArmorEvents::onIncomingDamage);
    }

    private static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        ItemStack chestplate = event.getEntity().getItemBySlot(EquipmentSlot.CHEST);
        if (chestplate.getItem() instanceof EnderSteelArmorItem) {
            EnderSteelArmorItem.initCharges(chestplate);
        }
    }

    private static void onServerTick(ServerTickEvent.Post event) {
        for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
            ItemStack chestplate = player.getItemBySlot(EquipmentSlot.CHEST);
            if (chestplate.getItem() instanceof EnderSteelArmorItem) {
                tickCooldown(player, chestplate);
            }
        }
    }

    public static void tickCooldown(Player player, ItemStack chestplate) {
        int cooldown = chestplate.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getInt(EVASION_COOLDOWN_KEY);

        if (cooldown > 0) {
            setCooldown(chestplate, cooldown - 1);

            if (cooldown == 1) {
                EnderSteelArmorItem.setCharges(chestplate, ModConfig.MAX_EVASION_CHARGES.get());
                player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1.0f, 1.5f);
            }
        } else if (cooldown == 0) {
            setCooldown(chestplate, ModConfig.EVASION_COOLDOWN_SECONDS.get() * 20);
        }
    }

    private static void setCooldown(ItemStack chestplate, int cooldown) {
        CustomData.update(DataComponents.CUSTOM_DATA, chestplate, tag -> tag.putInt(EVASION_COOLDOWN_KEY, cooldown));
    }

    private static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.isBlocking()) {
            return;
        }

        ItemStack chestplate = player.getItemBySlot(EquipmentSlot.CHEST);
        if (!(chestplate.getItem() instanceof EnderSteelArmorItem)) {
            return;
        }

        Entity attacker = event.getSource().getEntity();
        if (attacker != null && ModEnchantments.getLevel(player.registryAccess(), ModEnchantments.REPULSIVE_SHRIEK, chestplate) > 0) {
            // Repulsive Shriek replaces the evasion: it always triggers while there are charges left
            boolean isLastCharge = EnderSteelArmorItem.getCharges(chestplate) == 1;
            if (useCharge(player)) {
                RepulsiveShriekEffect.onPlayerDamaged(player, attacker, event.getAmount(), isLastCharge);
                event.setCanceled(true);
            }
        } else if (tryEvade(player, event.getSource())) {
            event.setCanceled(true);
        }
    }

    public static boolean tryEvade(Player player, DamageSource source) {
        if (!(player instanceof ServerPlayer) || UNDODGEABLE_DAMAGE.stream().anyMatch(source::is)) {
            return false;
        }

        if (player.getRandom().nextFloat() >= ModConfig.EVASION_CHANCE.get()) {
            return false;
        }

        if (!useCharge(player)) {
            return false;
        }

        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0f, 1.0f);
        TeleportUtil.teleportRandomly(player, 5.0);
        return true;
    }

    public static boolean useCharge(Player player) {
        ItemStack chestplate = player.getItemBySlot(EquipmentSlot.CHEST);
        if (!(chestplate.getItem() instanceof EnderSteelArmorItem)) {
            return false;
        }

        int charges = EnderSteelArmorItem.getCharges(chestplate);
        if (charges <= 0) {
            return false;
        }

        EnderSteelArmorItem.setCharges(chestplate, charges - 1);
        return true;
    }
}
