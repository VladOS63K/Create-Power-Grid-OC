package com.vlados63k.powergridoc.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * Creative-only OpenComputers card. It injects a computer-controlled voltage
 * source into the electrical network of the device connector attached to the
 * computer case.
 */
public class CreativeVoltageSourceCardItem extends Item {
    public CreativeVoltageSourceCardItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.powergridoc.creative_voltage_source_card.usage")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.powergridoc.creative_voltage_source_card.creative")
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.add(Component.translatable("tooltip.powergridoc.creative_voltage_source_card.component")
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}