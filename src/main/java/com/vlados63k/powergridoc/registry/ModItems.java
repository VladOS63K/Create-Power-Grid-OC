package com.vlados63k.powergridoc.registry;

import com.vlados63k.powergridoc.PowerGridOC;
import com.vlados63k.powergridoc.item.CreativeVoltageSourceCardItem;
import com.vlados63k.powergridoc.item.VoltageCardItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(PowerGridOC.MOD_ID);

    public static final DeferredItem<VoltageCardItem> VOLTAGE_CARD = ITEMS.registerItem(
            "voltage_card",
            VoltageCardItem::new,
            new Item.Properties().stacksTo(1));

    public static final DeferredItem<CreativeVoltageSourceCardItem> CREATIVE_VOLTAGE_SOURCE_CARD = ITEMS.registerItem(
            "creative_voltage_source_card",
            CreativeVoltageSourceCardItem::new,
            new Item.Properties().stacksTo(1));

    private ModItems() {
    }
}