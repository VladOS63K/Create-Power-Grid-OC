package com.vlados63k.powergridoc.registry;

import com.mojang.serialization.Codec;
import com.vlados63k.powergridoc.PowerGridOC;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModDataComponents {
    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENTS =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, PowerGridOC.MOD_ID);

    /**
     * Last voltage configured on a creative voltage source card. Persisted on the
     * card's item stack through OpenComputers' {@code Persistable} data holder.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Float>> OUTPUT_VOLTAGE =
            DATA_COMPONENTS.register("output_voltage", () -> DataComponentType.<Float>builder()
                    .persistent(Codec.FLOAT)
                    .networkSynchronized(ByteBufCodecs.FLOAT)
                    .build());

    private ModDataComponents() {
    }
}