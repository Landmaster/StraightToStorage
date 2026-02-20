package com.landmaster.straight_to_storage.event;

import com.landmaster.straight_to_storage.StraightToStorage;
import com.landmaster.straight_to_storage.util.StraightToStorageEffect;
import com.landmaster.straight_to_storage.util.Util;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.items.ItemHandlerHelper;

import java.util.Collection;

@EventBusSubscriber(modid = StraightToStorage.MODID)
public class ModEvents {
    @SubscribeEvent
    private static void tooltipEvent(ItemTooltipEvent event) {
        var stack = event.getItemStack();
        var effectMagnitude = Util.getEffectMagnitude(stack);
        if (effectMagnitude != StraightToStorageEffect.Magnitude.NONE) {
            var tooltips = event.getToolTip();
            var target = stack.get(StraightToStorage.DESTINATION_CHEST);
            if (target != null) {
                tooltips.add(Component.translatable("tooltip.straight_to_storage.linked", target.toComponent()).withStyle(ChatFormatting.YELLOW));
            } else {
                tooltips.add(Component.translatable("tooltip.straight_to_storage.unlinked").withStyle(ChatFormatting.YELLOW));
            }
            tooltips.add(Component.translatable("tooltip.straight_to_storage." + effectMagnitude).withStyle(ChatFormatting.YELLOW));
            tooltips.add(Component.translatable(
                    stack.getOrDefault(StraightToStorage.EFFECT_ENABLED, true)
                            ? "tooltip.straight_to_storage.enabled" : "tooltip.straight_to_storage.disabled"
            ).withStyle(ChatFormatting.YELLOW));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    private static void blockDropsEvent(BlockDropsEvent event) {
        if (event.getBreaker() instanceof LivingEntity breaker) {
            processDrops(breaker, event.getDrops());
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    private static void livingDropsEvent(LivingDropsEvent event) {
        var level = event.getEntity().level();

        if (!level.isClientSide) {
            var culprit = event.getSource().getEntity();
            if (culprit instanceof LivingEntity livingCulprit) {
                processDrops(livingCulprit, event.getDrops());
            }
        }
    }

    private static void processDrops(LivingEntity culprit, Collection<ItemEntity> drops) {
        var handler = Util.destination(culprit);
        if (handler != null) {
            var it = drops.iterator();
            while (it.hasNext()) {
                var itemEntity = it.next();
                var remainingItems = ItemHandlerHelper.insertItemStacked(handler, itemEntity.getItem(), false);
                if (remainingItems.isEmpty()) {
                    it.remove();
                } else {
                    itemEntity.setItem(remainingItems);
                }
            }
        }
    }
}
