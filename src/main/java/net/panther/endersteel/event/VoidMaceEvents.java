package net.panther.endersteel.event;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.panther.endersteel.item.custom.VoidMaceItem;

public class VoidMaceEvents {
    public static void register(IEventBus gameEventBus) {
        gameEventBus.addListener(VoidMaceEvents::onRightClickItem);
    }

    /** Pearls and eyes in the off hand socket the mace in the main hand, so they must not be thrown. */
    private static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        ItemStack used = event.getItemStack();
        if ((used.is(Items.ENDER_PEARL) || used.is(Items.ENDER_EYE))
                && event.getEntity().getMainHandItem().getItem() instanceof VoidMaceItem) {
            event.setCancellationResult(InteractionResult.PASS);
            event.setCanceled(true);
        }
    }
}
