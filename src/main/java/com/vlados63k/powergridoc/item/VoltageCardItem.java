package com.vlados63k.powergridoc.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * OpenComputers card that measures the voltage present at a Create: Power Grid
 * device connector attached to the computer case.
 */
public class VoltageCardItem extends Item {
    public VoltageCardItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.powergridoc.voltage_card.usage")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.powergridoc.voltage_card.component")
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}