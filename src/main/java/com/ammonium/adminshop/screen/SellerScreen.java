package com.ammonium.adminshop.screen;

import com.ammonium.adminshop.AdminShop;
import com.ammonium.adminshop.blocks.entity.SellerEntity;
import com.ammonium.adminshop.client.gui.ProgressBar;
import com.ammonium.adminshop.money.ClientCache;
import com.ammonium.adminshop.money.MoneyHelper;
import com.ammonium.adminshop.network.PacketSetSellerRecipe;
import com.ammonium.adminshop.network.PacketDisownMachine;
import com.ammonium.adminshop.network.PacketUpdateRequest;
import com.ammonium.adminshop.recipes.RecipeManager;
import com.ammonium.adminshop.recipes.SellItemRecipe;
import com.ammonium.adminshop.setup.Messages;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.opengl.GL11;

import java.util.UUID;

public class SellerScreen<T extends SellerMenu> extends AbstractContainerScreen<T> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(AdminShop.MODID, "textures/gui/seller.png");
    // Translucent white wash over ghost items, matching vanilla's recipe book ghost slots.
    private static final int GHOST_OVERLAY_COLOR = 0x30FFFFFF;
    private final BlockPos blockPos;
    private SellerEntity sellerEntity;
    private UUID teamId = null;
    private ProgressBar progressBar;
    private @Nullable Button disownButton;
    private static final int DISOWN_BUTTON_Y = 58;
    private static final int DISOWN_BUTTON_WIDTH = 40;
    private static final int DISOWN_BUTTON_HEIGHT = 12;

    public SellerScreen(T pMenu, Inventory pPlayerInventory, Component pTitle, BlockPos blockPos) {
        super(pMenu, pPlayerInventory, pTitle);
        this.blockPos = blockPos;
    }

    @Override
    protected void init() {
        super.init();
        int relX = (this.width - this.imageWidth) / 2;
        int relY = (this.height - this.imageHeight) / 2;
        this.progressBar = new ProgressBar(relX + 80, relY + 30);
        addRenderableWidget(this.progressBar);

        if (this.menu.getBlockEntity().canBeDisowned()) {
            this.disownButton = addRenderableWidget(new Button(relX + this.imageWidth - 7 - DISOWN_BUTTON_WIDTH, relY + DISOWN_BUTTON_Y,
                    DISOWN_BUTTON_WIDTH, DISOWN_BUTTON_HEIGHT, Component.translatable("gui.adminshop.disown"), button -> {
                Messages.sendToServer(new PacketDisownMachine(this.blockPos));
                this.onClose();
            }));
        }

        // Request update from server
        Messages.sendToServer(new PacketUpdateRequest(this.blockPos));
    }
    private void updateInformation() {
        this.teamId = this.sellerEntity.getTeamId();
        this.progressBar.setProgress(this.sellerEntity.getProgress());
    }

    /**
     * Configure mode lets a creative player lock a creative seller to a single sell recipe
     * by clicking an item in their own inventory. Regular sellers never enter this mode.
     */
    private boolean isConfigureModeActive() {
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null && player.isCreative() && this.menu.getBlockEntity().supportsRecipeLock();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (isConfigureModeActive()) {
            Slot slot = this.getSlotUnderMouse();
            if (slot != null) {
                ItemStack itemStack = slot.getItem();
                boolean isMachineSlot = slot.index >= this.menu.getTeInventoryFirstSlotIndex()
                        && slot.index < this.menu.getTeInventoryFirstSlotIndex() + this.menu.getTeInventorySlotCount();
                if (!itemStack.isEmpty() && !isMachineSlot) {
                    SellItemRecipe recipe =
                            RecipeManager.isSellItemRecipe(Minecraft.getInstance().level, itemStack).orElse(null);
                    if (recipe != null) {
                        this.menu.getBlockEntity().setLockedRecipeId(recipe.getId());
                        Messages.sendToServer(new PacketSetSellerRecipe(this.blockPos, recipe.getId()));
                        return false;
                    }
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void renderBg(PoseStack poseStack, float pPartialTicks, int pMouseX, int pMouseY) {
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShaderTexture(0, TEXTURE);
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;

        this.blit(poseStack, x, y, 0, 0, imageWidth, imageHeight);
    }

    @Override
    protected void renderLabels(PoseStack poseStack, int pMouseX, int pMouseY) {
        super.renderLabels(poseStack, pMouseX, pMouseY);
        Component name = Component.translatable("gui.adminshop.no_account");
        boolean accAvailable = false;
        if (this.teamId != null) {
            MoneyHelper.MoneyAccount account = ClientCache.getAccount();
            if (account != null) {
                name = account.name();
                accAvailable = true;
            }
        }
        int color = accAvailable ? 0xffffff : 0xff0000;
        drawString(poseStack, font, name.getString(), 7,62,color);
        if (this.disownButton != null) {
            this.disownButton.active = this.teamId != null;
        }

        if (isConfigureModeActive()) {
            ScreenIndicators.drawConfigureMode(poseStack, font, this.imageWidth);
        }
        SellItemRecipe lockedRecipe = getLockedRecipe();
        if (lockedRecipe != null) {
            ScreenIndicators.drawLocked(poseStack, font, 124, 34, this.imageWidth - 124 - 7);
        }
        renderLockedGhostItem(poseStack, lockedRecipe);
    }

    /**
     * Ghosts the locked item into the empty input slot. Tag recipes cycle through their valid items.
     * Called from {@link #renderLabels}, which runs right after the slots are drawn, in the same
     * container-relative coordinates.
     */
    private void renderLockedGhostItem(PoseStack poseStack, @Nullable SellItemRecipe lockedRecipe) {
        if (lockedRecipe == null) {
            return;
        }
        Slot slot = this.menu.getSlot(this.menu.getTeInventoryFirstSlotIndex());
        if (slot.hasItem()) {
            return;
        }
        ItemStack ghost = lockedRecipe.getDisplayItem();
        if (!ghost.isEmpty()) {
            this.itemRenderer.renderAndDecorateFakeItem(ghost, slot.x, slot.y);
            // Draw the wash only where the item was drawn, as vanilla's ghost recipe does.
            RenderSystem.depthFunc(GL11.GL_GREATER);
            fill(poseStack, slot.x, slot.y, slot.x + 16, slot.y + 16, GHOST_OVERLAY_COLOR);
            RenderSystem.depthFunc(GL11.GL_LEQUAL);
        }
    }

    private @Nullable SellItemRecipe getLockedRecipe() {
        ResourceLocation lockedRecipeId = this.menu.getBlockEntity().getLockedRecipeId();
        Level level = Minecraft.getInstance().level;
        if (lockedRecipeId == null || level == null) {
            return null;
        }
        return RecipeManager.getAllSellItemRecipes(level).stream()
                .filter(recipe -> recipe.getId().equals(lockedRecipeId))
                .findFirst()
                .orElse(null);
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float delta) {
        renderBackground(poseStack);
        super.render(poseStack, mouseX, mouseY, delta);
        renderTooltip(poseStack, mouseX, mouseY);

        // Get data from BlockEntity
        this.sellerEntity = this.getMenu().getBlockEntity();
        updateInformation();
    }
}
