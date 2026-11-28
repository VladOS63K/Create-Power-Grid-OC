package com.vlados63k.powergridoc;

import com.mojang.logging.LogUtils;
import com.vlados63k.powergridoc.event.CapabilityEvents;
import com.vlados63k.powergridoc.oc.OCIntegration;
import com.vlados63k.powergridoc.powergrid.VoltageSourceTracker;
import com.vlados63k.powergridoc.registry.ModCreativeTabs;
import com.vlados63k.powergridoc.registry.ModDataComponents;
import com.vlados63k.powergridoc.registry.ModItems;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

/**
 * Create: Power Grid -> OpenComputers: Rebooted bridge.
 *
 * <p>The mod adds two OpenComputers cards. Both talk to a Create: Power Grid
 * device connector attached to the side of the computer case: the voltage card
 * reads the potential difference across the connector's terminals, and the
 * creative voltage source card drives a computer-controlled voltage onto the
 * connector's electrical network.</p>
 */
@Mod(PowerGridOC.MOD_ID)
public final class PowerGridOC {
    public static final String MOD_ID = "powergridoc";
    public static final Logger LOGGER = LogUtils.getLogger();

    public PowerGridOC(IEventBus modBus) {
        ModItems.ITEMS.register(modBus);
        ModDataComponents.DATA_COMPONENTS.register(modBus);
        ModCreativeTabs.TABS.register(modBus);

        modBus.addListener(this::onCommonSetup);
        modBus.addListener(CapabilityEvents::registerCapabilities);

        NeoForge.EVENT_BUS.addListener(VoltageSourceTracker::onServerTick);
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        // OC requires drivers to be registered during the init phase, so this
        // is deferred onto the common setup work queue.
        event.enqueueWork(OCIntegration::registerDrivers);
    }
}