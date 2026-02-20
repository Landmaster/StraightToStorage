package com.landmaster.straight_to_storage.menu;

import com.landmaster.straight_to_storage.StraightToStorage;
import com.landmaster.straight_to_storage.network.LinkInventoryPacket;
import com.landmaster.straight_to_storage.util.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.network.PacketDistributor;

import javax.annotation.Nonnull;

public class LinkInventoryScreen extends AbstractContainerScreen<LinkInventoryMenu> {
    private static final ResourceLocation BACKGROUND = ResourceLocation.fromNamespaceAndPath(
            StraightToStorage.MODID, "textures/gui/link_inventory.png"
    );

    private static class LinkInventoryButton extends Button {
        public LinkInventoryButton(int x, int y) {
            super(x, y, 150, 14, Component.translatable("gui.straight_to_storage.link_inventory"),
                    (btn) -> PacketDistributor.sendToServer(new LinkInventoryPacket(LinkInventoryPacket.Operation.LINK)),
                    DEFAULT_NARRATION);
            setTooltip(Tooltip.create(Component.translatable("tooltip.straight_to_storage.link_inventory")));
        }

        @Override
        protected void renderWidget(@Nonnull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
            var mc = Minecraft.getInstance();
            active = mc.hitResult instanceof BlockHitResult blockHitResult
                    && mc.level.getCapability(Capabilities.ItemHandler.BLOCK, blockHitResult.getBlockPos(), blockHitResult.getDirection()) != null;

            super.renderWidget(guiGraphics, mouseX, mouseY, partialTick);
        }
    }

    private static class ToggleEffectButton extends Button {
        private static final Component[] MESSAGES = new Component[]{
                Component.translatable("gui.straight_to_storage.toggle_effect.disabled"),
                Component.translatable("gui.straight_to_storage.toggle_effect.enabled")
        };

        private static final Tooltip[] TOOLTIPS = new Tooltip[]{
                Tooltip.create(Component.translatable("tooltip.straight_to_storage.disabled")),
                Tooltip.create(Component.translatable("tooltip.straight_to_storage.enabled"))
        };

        public ToggleEffectButton(int x, int y) {
            super(x, y, 150, 14, MESSAGES[1],
                    (btn) -> PacketDistributor.sendToServer(new LinkInventoryPacket(LinkInventoryPacket.Operation.TOGGLE)),
                    DEFAULT_NARRATION);
        }

        @Override
        protected void renderWidget(@Nonnull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
            var enabled = Util.isStackWithEffectEnabled(Minecraft.getInstance().player);
            setMessage(enabled ? MESSAGES[1] : MESSAGES[0]);
            setTooltip(enabled ? TOOLTIPS[1] : TOOLTIPS[0]);
            super.renderWidget(guiGraphics, mouseX, mouseY, partialTick);
        }
    }

    public LinkInventoryScreen(LinkInventoryMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        imageHeight = 70;
    }

    @Override
    protected void init() {
        super.init();
        addRenderableWidget(new LinkInventoryButton(leftPos + 6, topPos + 20));
        addRenderableWidget(new ToggleEffectButton(leftPos + 6, topPos + 34));
    }

    @Override
    protected void renderBg(@Nonnull GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        guiGraphics.blit(BACKGROUND, leftPos, topPos, 0, 0, this.imageWidth, this.imageHeight);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 4210752, false);
    }
}
