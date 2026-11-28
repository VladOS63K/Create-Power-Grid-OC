package com.vlados63k.powergridoc.mixin;

import com.vlados63k.powergridoc.registry.ModItems;
import li.cil.oc.api.internal.Tiered;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Prevents the creative voltage source card from being inserted into anything
 * but an OpenComputers creative case.
 *
 * <p>OC's tier check cannot express this: normal tier-4 cases expose the same
 * {@code Slot.Card}/{@code Tier.Four} card slots as the creative case, so the
 * distinction has to be made against the case itself. The injection is
 * non-fatal ({@code require = 0}) so a future OC refactor cannot break startup;
 * in that case the driver's own creative-tier check still keeps the card inert
 * inside survival computers.</p>
 */
@Mixin(targets = "li.cil.oc.common.blockentity.Case", remap = false)
public abstract class CaseMixin {
    /**
     * OpenComputers' creative case reports {@code Tier.Five} = 4.
     */
    private static final int CREATIVE_TIER = 4;

    @Inject(
            method = "canPlaceItem(ILnet/minecraft/world/item/ItemStack;)Z",
            at = @At("HEAD"),
            cancellable = true,
            require = 0)
    private void powergridoc$restrictCreativeSourceCard(int slot, ItemStack stack, CallbackInfoReturnable<Boolean> callback) {
        if (stack == null || stack.isEmpty() || !stack.is(ModItems.CREATIVE_VOLTAGE_SOURCE_CARD.get())) {
            return;
        }
        if (this instanceof Tiered tiered && tiered.tier() != CREATIVE_TIER) {
            callback.setReturnValue(false);
        }
    }
}