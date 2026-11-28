package com.vlados63k.powergridoc.oc.driver;

import com.vlados63k.powergridoc.oc.component.CreativeVoltageSourceComponent;
import com.vlados63k.powergridoc.registry.ModItems;
import li.cil.oc.api.driver.EnvironmentProvider;
import li.cil.oc.api.driver.item.HostAware;
import li.cil.oc.api.driver.item.Slot;
import li.cil.oc.api.internal.Tiered;
import li.cil.oc.api.network.EnvironmentHost;
import li.cil.oc.api.network.ManagedEnvironment;
import li.cil.oc.api.prefab.DriverItem;
import net.minecraft.world.item.ItemStack;

public class CreativeVoltageSourceCardDriver extends DriverItem implements HostAware {
    /**
     * OpenComputers' creative case reports {@code Tier.Five} (4) from
     * {@link Tiered#tier()}.
     */
    private static final int CREATIVE_TIER = 4;

    public static final EnvironmentProvider PROVIDER = stack ->
            isCreativeSourceCard(stack) ? CreativeVoltageSourceComponent.class : null;

    public CreativeVoltageSourceCardDriver() {
        super(new ItemStack(ModItems.CREATIVE_VOLTAGE_SOURCE_CARD.get()));
    }

    private static boolean isCreativeSourceCard(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.is(ModItems.CREATIVE_VOLTAGE_SOURCE_CARD.get());
    }

    @Override
    public boolean worksWith(ItemStack stack) {
        return isCreativeSourceCard(stack);
    }

    @Override
    public boolean worksWith(ItemStack stack, Class<? extends EnvironmentHost> host) {
        return isCreativeSourceCard(stack) && li.cil.oc.api.internal.Case.class.isAssignableFrom(host);
    }

    @Override
    public ManagedEnvironment createEnvironment(ItemStack stack, EnvironmentHost host) {
        if (host.getEnvironmentLevel() == null || host.getEnvironmentLevel().isClientSide) {
            return null;
        }
        // Defensive: the mixin already blocks insertion into non-creative cases,
        // but staying inert everywhere else keeps the card harmless if that
        // injection ever fails to apply.
        if (!(host instanceof Tiered tiered) || tiered.tier() != CREATIVE_TIER) {
            return null;
        }
        return new CreativeVoltageSourceComponent(host);
    }

    @Override
    public String slot(ItemStack stack) {
        return Slot.Card;
    }

    @Override
    public int tier(ItemStack stack) {
        // li.cil.oc.common.Tier.Four; fits the card slots of tier-4 and creative cases.
        return 3;
    }
}