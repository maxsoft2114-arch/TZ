package ru.maksim.mymod.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import ru.maksim.mymod.menu.SmartCraftingMenu;

/**
 * Экран умного верстака. Пока — простой серый интерфейс
 * (заглушка под текстуру GUI; потом можно подменить на свою картинку).
 */
public class SmartTableScreen extends AbstractContainerScreen<SmartCraftingMenu> {

    // фон в стиле ванильного верстака: текстура с сеткой 5x5
    private static final ResourceLocation BG =
            new ResourceLocation("mymod", "textures/gui/smart_table.png");

    public SmartTableScreen(SmartCraftingMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 210;
    }

    @Override
    protected void init() {
        super.init();
        this.titleLabelX = 8;
        this.titleLabelY = 4;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(BG, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
    }
}
