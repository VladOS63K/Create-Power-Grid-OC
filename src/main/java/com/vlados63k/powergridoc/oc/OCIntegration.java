package com.vlados63k.powergridoc.oc;

import com.vlados63k.powergridoc.PowerGridOC;
import com.vlados63k.powergridoc.oc.driver.CreativeVoltageSourceCardDriver;
import com.vlados63k.powergridoc.oc.driver.VoltageCardDriver;
import li.cil.oc.api.Driver;

/**
 * Registers the mod's OpenComputers item drivers and environment providers.
 */
public final class OCIntegration {
    public static void registerDrivers() {
        try {
            Driver.add(new VoltageCardDriver());
            Driver.add(new CreativeVoltageSourceCardDriver());
            Driver.add(VoltageCardDriver.PROVIDER);
            Driver.add(CreativeVoltageSourceCardDriver.PROVIDER);
            PowerGridOC.LOGGER.info("Registered OpenComputers drivers for Create: Power Grid");
        } catch (Throwable throwable) {
            PowerGridOC.LOGGER.error("Failed to register OpenComputers drivers", throwable);
        }
    }

    private OCIntegration() {
    }
}