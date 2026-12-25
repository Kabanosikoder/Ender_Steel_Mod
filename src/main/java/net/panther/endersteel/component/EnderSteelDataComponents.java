package net.panther.endersteel.component;

import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.panther.endersteel.EnderSteel;

public class EnderSteelDataComponents {
    public static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, EnderSteel.MOD_ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> STORED_PEARLS =
            register("stored_pearls", Codec.INT);
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> TELEPORT_STREAK =
            register("teleport_streak", Codec.INT);
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> VOID_GAZE_ACTIVE =
            register("void_gaze_active", Codec.BOOL);
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> EVASION_CHARGES =
            register("evasion_charges", Codec.INT);
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> VOID_MACE_SOCKETS =
            register("void_mace_sockets", Codec.INT);
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> SOCKET_TYPE =
            register("socket_type", Codec.STRING);

    // Without an explicit stream codec, vanilla syncs the component to clients through the persistent codec.
    private static <T> DeferredHolder<DataComponentType<?>, DataComponentType<T>> register(String name, Codec<T> codec) {
        return COMPONENTS.registerComponentType(name, builder -> builder.persistent(codec));
    }
}
