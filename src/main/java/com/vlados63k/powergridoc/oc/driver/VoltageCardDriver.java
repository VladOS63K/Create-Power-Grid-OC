package com.vlados63k.powergridoc.oc.driver;

import com.vlados63k.powergridoc.oc.component.VoltageCardComponent;
import com.vlados63k.powergridoc.registry.ModItems;
import li.cil.oc.api.driver.EnvironmentProvider;
import li.cil.oc.api.driver.item.HostAware;
import li.cil.oc.api.driver.item.Slot;
import li.cil.oc.api.network.EnvironmentHost;
import li.cil.oc.api.network.ManagedEnvironment;
import li.cil.oc.api.prefab.DriverItem;
import net.minecraft.world.item.ItemStack;

public class VoltageCardDriver extends DriverItem implements HostAware {
    public static final EnvironmentProvider PROVIDER = stack ->
            isVoltageCard(stack) ? VoltageCardComponent.class : null;

    public VoltageCardDriver() {
        super(new ItemStack(ModItems.VOLTAGE_CARD.get()));
    }

    private static boolean isVoltageCard(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.is(ModItems.VOLTAGE_CARD.get());
    }

    @Override
    public boolean worksWith(ItemStack stack) {
        return isVoltageCard(stack);
    }

    @Override
    public boolean worksWith(ItemStack stack, Class<? extends EnvironmentHost> host) {
        return isVoltageCard(stack) && li.cil.oc.api.internal.Case.class.isAssignableFrom(host);
    }

    @Override
    public ManagedEnvironment createEnvironment(ItemStack stack, EnvironmentHost host) {
        if (host.getEnvironmentLevel() == null || host.getEnvironmentLevel().isClientSide) {
            return null;
        }
        return new VoltageCardComponent(host);
    }

    @Override
    public String slot(ItemStack stack) {
        return Slot.Card;
    }

    @Override
    public int tier(ItemStack stack) {
        // li.cil.oc.common.Tier.Two
        return 1;
    }
}