package net.panther.endersteel.item.custom;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.panther.endersteel.component.EnderSteelDataComponents;
import net.panther.endersteel.config.ModConfig;

public class EnderSteelArmorItem extends ArmorItem {
    /** Where the Fabric version stored the charges. Only read, so that existing items keep theirs. */
    private static final String LEGACY_CHARGES_KEY = "evasion_charges";

    public EnderSteelArmorItem(Holder<ArmorMaterial> material, Type type, Properties properties) {
        super(material, type, properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (!level.isClientSide && entity instanceof Player player && isWearingFullSet(player)) {
            initCharges(stack);
        }

        super.inventoryTick(stack, level, entity, slotId, isSelected);
    }

    public static boolean isWearingFullSet(Player player) {
        for (ItemStack armorStack : player.getArmorSlots()) {
            if (!(armorStack.getItem() instanceof EnderSteelArmorItem)) {
                return false;
            }
        }
        return true;
    }

    public static int getCharges(ItemStack stack) {
        Integer charges = stack.get(EnderSteelDataComponents.EVASION_CHARGES);
        return charges != null ? charges : getCustomData(stack).copyTag().getInt(LEGACY_CHARGES_KEY);
    }

    public static void setCharges(ItemStack stack, int charges) {
        stack.set(EnderSteelDataComponents.EVASION_CHARGES, Mth.clamp(charges, 0, ModConfig.MAX_EVASION_CHARGES.get()));
        if (getCustomData(stack).contains(LEGACY_CHARGES_KEY)) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove(LEGACY_CHARGES_KEY));
        }
    }

    /** Fills the charges of a stack that never had any, and moves a legacy value to the component. */
    public static void initCharges(ItemStack stack) {
        if (!stack.has(EnderSteelDataComponents.EVASION_CHARGES)) {
            setCharges(stack, getCustomData(stack).contains(LEGACY_CHARGES_KEY)
                    ? getCharges(stack)
                    : ModConfig.MAX_EVASION_CHARGES.get());
        }
    }

    private static CustomData getCustomData(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return true;
    }
}
