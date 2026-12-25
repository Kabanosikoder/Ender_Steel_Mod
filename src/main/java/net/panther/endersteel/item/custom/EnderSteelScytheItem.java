package net.panther.endersteel.item.custom;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;

// TODO Phase 4: port Void Gaze, Phantom Harvest and the tooltip.
public class EnderSteelScytheItem extends SwordItem {
    public EnderSteelScytheItem(Tier tier, Properties properties) {
        super(tier, properties);
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return true;
    }
}
