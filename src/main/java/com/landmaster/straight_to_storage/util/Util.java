package com.landmaster.straight_to_storage.util;

import com.landmaster.straight_to_storage.StraightToStorage;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.neoforged.neoforge.items.IItemHandler;
import org.apache.commons.lang3.mutable.MutableObject;

import javax.annotation.Nullable;
import java.util.Optional;

public class Util {
    public static StraightToStorageEffect.Magnitude getEffectMagnitude(ItemStack stack) {
        var result = new MutableObject<>(StraightToStorageEffect.Magnitude.NONE);

        EnchantmentHelper.runIterationOnItem(stack, (holder, enchantLevel) -> {
            var effect = holder.value().effects().get(StraightToStorage.STRAIGHT_TO_STORAGE_EFFECT.get());
            if (effect != null) {
                if (enchantLevel >= effect.interdimensionalLevelThreshold()) {
                    result.setValue(StraightToStorageEffect.Magnitude.INTERDIMENSIONAL);
                } else if (result.getValue() != StraightToStorageEffect.Magnitude.INTERDIMENSIONAL) {
                    result.setValue(StraightToStorageEffect.Magnitude.LOCAL);
                }
            }
        });

        return result.getValue();
    }

    public static @Nullable IItemHandler destination(LivingEntity wielder) {
        var level = (ServerLevel) wielder.level();
        for (var hand : InteractionHand.values()) {
            var stack = wielder.getItemInHand(hand);
            if (stack.getOrDefault(StraightToStorage.EFFECT_ENABLED, true)) {
                var effectMagnitude = Util.getEffectMagnitude(stack);
                if (effectMagnitude != StraightToStorageEffect.Magnitude.NONE) {
                    var target = stack.get(StraightToStorage.DESTINATION_CHEST);
                    if (target != null
                            && (target.dimension() == level.dimension()
                            || effectMagnitude == StraightToStorageEffect.Magnitude.INTERDIMENSIONAL)) {

                        return target.itemHandler(level.getServer());
                    }
                }
            }
        }
        return null;
    }

    public static Optional<ItemStack> getStackWithEffect(LivingEntity wielder) {
        for (var hand : InteractionHand.values()) {
            var stack = wielder.getItemInHand(hand);
            if (Util.getEffectMagnitude(stack) != StraightToStorageEffect.Magnitude.NONE) {
                return Optional.of(stack);
            }
        }
        return Optional.empty();
    }

    public static boolean isStackWithEffectEnabled(LivingEntity wielder) {
        return getStackWithEffect(wielder).filter(stack -> stack.getOrDefault(StraightToStorage.EFFECT_ENABLED, true))
                .isPresent();
    }
}
