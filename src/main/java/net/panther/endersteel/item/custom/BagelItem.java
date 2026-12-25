package net.panther.endersteel.item.custom;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;

public class BagelItem extends Item { // BAGELLLLL
    public static final FoodProperties BAGEL_FOOD = new FoodProperties.Builder()
            .alwaysEdible()
            .nutrition(5)
            .saturationModifier(1)
            .build();

    public BagelItem(Properties properties) {
        super(properties.food(BAGEL_FOOD));
    }
}
