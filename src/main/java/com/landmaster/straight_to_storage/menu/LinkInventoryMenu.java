package com.landmaster.straight_to_storage.menu;

import com.landmaster.straight_to_storage.StraightToStorage;
import com.landmaster.straight_to_storage.util.StraightToStorageEffect;
import com.landmaster.straight_to_storage.util.Util;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nonnull;

public class LinkInventoryMenu extends AbstractContainerMenu {
    public LinkInventoryMenu(int containerId, Inventory inv) {
        super(StraightToStorage.LINK_INVENTORY_MENU.get(), containerId);
    }

    public LinkInventoryMenu(int containerId, Inventory inv, Player player) {
        this(containerId, inv);
    }

    @Nonnull
    @Override
    public ItemStack quickMoveStack(@Nonnull Player player, int i) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(@Nonnull Player player) {
        return Util.getEffectMagnitude(player.getMainHandItem()) != StraightToStorageEffect.Magnitude.NONE
                || Util.getEffectMagnitude(player.getOffhandItem()) != StraightToStorageEffect.Magnitude.NONE;
    }
}
