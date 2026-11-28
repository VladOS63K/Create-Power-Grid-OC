package com.vlados63k.powergridoc.registry;

import com.vlados63k.powergridoc.PowerGridOC;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, PowerGridOC.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.powergridoc"))
                    .icon(() -> new ItemStack(ModItems.VOLTAGE_CARD.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.VOLTAGE_CARD.get());
                        output.accept(ModItems.CREATIVE_VOLTAGE_SOURCE_CARD.get());
                    })
                    .build());

    private ModCreativeTabs() {
    }
}