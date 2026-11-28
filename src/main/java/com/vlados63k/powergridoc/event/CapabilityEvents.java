package com.vlados63k.powergridoc.event;

import com.vlados63k.powergridoc.PowerGridOC;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Exposes a receive-only FE storage on OpenComputers computer cases so Create:
 * Power Grid device connectors can be attached to a computer.
 */
public final class CapabilityEvents {
    private static final ResourceLocation OC_CASE_BLOCK_ENTITY =
            ResourceLocation.fromNamespaceAndPath("opencomputers", "case");

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        BlockEntityType<?> caseType = BuiltInRegistries.BLOCK_ENTITY_TYPE.get(OC_CASE_BLOCK_ENTITY);
        if (caseType == null) {
            PowerGridOC.LOGGER.warn("OpenComputers case block entity type '{}' was not found; device connectors will not attach to computers", OC_CASE_BLOCK_ENTITY);
            return;
        }
        registerEnergyStorage(event, caseType);
    }

    @SuppressWarnings("unchecked")
    private static void registerEnergyStorage(RegisterCapabilitiesEvent event, BlockEntityType<?> caseType) {
        BlockEntityType<BlockEntity> typed = (BlockEntityType<BlockEntity>) caseType;
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, typed,
                (blockEntity, side) -> ComputerEnergyStorage.INSTANCE);
    }

    private CapabilityEvents() {
    }
}