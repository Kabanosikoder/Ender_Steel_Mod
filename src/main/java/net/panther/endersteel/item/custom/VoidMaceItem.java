package net.panther.endersteel.item.custom;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.Tier;

// TODO Phase 4: port the sockets, the pull, the dash and the tooltip.
public class VoidMaceItem extends MaceItem {
    private final Tier tier;

    public VoidMaceItem(Tier tier, Properties properties) {
        super(properties.attributes(MaceItem.createAttributes()));
        this.tier = tier;
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repairCandidate) {
        return this.tier.getRepairIngredient().test(repairCandidate) || super.isValidRepairItem(stack, repairCandidate);
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return true;
    }

    @Override
    public int getEnchantmentValue() {
        return this.tier.getEnchantmentValue();
    }
}
