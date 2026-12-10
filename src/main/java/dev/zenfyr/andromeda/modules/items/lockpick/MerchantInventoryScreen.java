package dev.zenfyr.andromeda.modules.items.lockpick;

import dev.zenfyr.andromeda.common.Andromeda;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.WritableRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class MerchantInventoryScreen
    extends AbstractContainerScreen<MerchantInventoryScreenHandler> {

  private static final Identifier TEXTURE = Andromeda.id("textures/gui/merchant_inventory.png");

  public MerchantInventoryScreen(
      MerchantInventoryScreenHandler handler, Inventory inventory, Component title) {
    super(handler, inventory, title);
  }

  @Override
  public void extractRenderState(GuiGraphicsExtractor graphics) {
    this.extractBackground(graphics);
    super.extractRenderState(graphics);
  }

  @Override
  protected void extractLabels(GuiGraphicsExtractor graphics) {
    graphics.text(this.font, this.title, this.titleLabelX, this.titleLabelY, 42107532, false);
  }

  @Override
  protected void extractMenuBackground(
      GuiGraphicsExtractor graphics, int x, int y, int width, int height) {
    int i = (this.width - this.imageWidth) / 2;
    int j = (this.height - this.imageHeight) / 2;
    graphics.blit(
        GuiPipeline.TEXTURED, TEXTURE, i, j, 0, 0, this.imageWidth, this.imageHeight, 256, 256);
  }

  public static void onClient() {
    if (MerchantInventoryScreenHandler.INSTANCE.isPresent()) {
      MenuScreens.register(
          (WritableRegistry<MenuScreens.ScreenConstructor<?, ?>>)
              BuiltInClientRegistries.MENU_SCREEN,
          MerchantInventoryScreenHandler.INSTANCE.orThrow(),
          MerchantInventoryScreen::new);
    }
  }
}
