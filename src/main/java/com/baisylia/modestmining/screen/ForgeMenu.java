package com.baisylia.modestmining.screen;

import com.baisylia.modestmining.block.ModBlocks;
import com.baisylia.modestmining.block.entity.custom.ForgeBlockEntity;
import com.baisylia.modestmining.recipe.AbstractForgeRecipe;
import com.baisylia.modestmining.recipe.ModRecipeBookTypes;
import com.baisylia.modestmining.screen.slot.ModFuelSlot;
import com.baisylia.modestmining.screen.slot.ModResultSlot;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

public class ForgeMenu extends RecipeBookMenu<ForgeBlockEntity.SingleRecipeInputContainer, AbstractForgeRecipe> {

    private static final int GRID_SLOTS = 9;
    private static final int FUEL_SLOT = 9;
    private static final int RESULT_SLOT = 10;

    private final ForgeBlockEntity blockEntity;
    private final Level level;
    private final ContainerData data;

    public ForgeMenu(int pContainerId, Inventory inv, RegistryFriendlyByteBuf extraData) {
        this(pContainerId, inv, inv.player.level().getBlockEntity(extraData.readBlockPos()), new SimpleContainerData(5));
    }

    public ForgeMenu(int pContainerId, Inventory pPlayerInventory, BlockEntity entity, ContainerData data) {
        super(ModMenuTypes.FORGE_MENU.get(), pContainerId);
        checkContainerSize(pPlayerInventory, 11);
        blockEntity = ((ForgeBlockEntity) entity);
        this.level = pPlayerInventory.player.level();
        this.data = data;

        IItemHandler handler = this.blockEntity.getItemHandler();
        int index = 0;
        for (int x = 0; x < 3; x++) {
            for (int y = 0; y < 3; y++) {
                this.addSlot(new SlotItemHandler(handler, index++, 30 + y * 18, 17 + x * 18));
            }
        }
        this.addSlot(new ModFuelSlot(handler, level, index++, 93, 53));
        this.addSlot(new ModResultSlot(handler, index, 124, 19));

        for (int x = 0; x < 3; ++x) {
            for (int y = 0; y < 9; ++y) {
                this.addSlot(new Slot(pPlayerInventory, y + x * 9 + 9, 8 + y * 18, 84 + x * 18));
            }
        }

        for (int x = 0; x < 9; ++x) {
            this.addSlot(new Slot(pPlayerInventory, x, 8 + x * 18, 142));
        }

        addDataSlots(data);
    }

    public boolean isCrafting() {
        return data.get(0) > 0;
    }

    public boolean isFueled() {
        return blockEntity.getBlockState().getValue(BlockStateProperties.LIT);
    }

    public int getScaledProgress() {
        int progress = this.data.get(0);
        int maxProgress = this.data.get(1);
        int progressArrowSize = 26;

        return maxProgress != 0 && progress != 0 ? progress * progressArrowSize / maxProgress : 0;
    }

    public int getLitTime() {
        int litTime = this.data.get(2);
        int fuel = this.data.get(3);
        float percentage = (float) litTime / fuel;
        percentage = percentage * 17;
        return (int) percentage;
    }

    public int getFuelTier() {
        return this.data.get(4);
    }

    @Override
    public ItemStack quickMoveStack(Player pPlayer, int pIndex) {
        Slot sourceSlot = slots.get(pIndex);
        if (!sourceSlot.hasItem()) return ItemStack.EMPTY;

        ItemStack sourceStack = sourceSlot.getItem();
        ItemStack sourceStackCopy = sourceStack.copy();

        if (pIndex == 10) {
            if (!this.moveItemStackTo(sourceStack, 11, 47, true)) {
                return ItemStack.EMPTY;
            }
            sourceSlot.onQuickCraft(sourceStack, sourceStackCopy);
        } else if (pIndex < 10) {
            if (!moveItemStackTo(sourceStack, 11, 47, false)) {
                return ItemStack.EMPTY;
            }
        } else {
            boolean isFuel = ForgeBlockEntity.isForgeFuel(this.level, sourceStack);
            if (isFuel && !moveItemStackTo(sourceStack, 9, 10, false)) {
                if (!moveItemStackTo(sourceStack, 0, 9, false)) {
                    return ItemStack.EMPTY;
                }
            }
            if (!moveItemStackTo(sourceStack, 0, 9, false)) {
                return ItemStack.EMPTY;
            }
        }

        if (sourceStack.getCount() == 0) sourceSlot.set(ItemStack.EMPTY);
        else sourceSlot.setChanged();

        sourceSlot.onTake(pPlayer, sourceStack);
        return sourceStackCopy;
    }

    @Override
    public boolean stillValid(Player pPlayer) {
        return stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()),
                pPlayer, ModBlocks.FORGE.get());
    }

    public Slot getFuelSlot() {
        return this.slots.get(FUEL_SLOT);
    }

    public Slot getResultSlot() {
        return this.slots.get(RESULT_SLOT);
    }

    @Override
    @SuppressWarnings("unchecked")
    public void handlePlacement(boolean placeAll, RecipeHolder<?> recipe, ServerPlayer player) {
        if (!(recipe.value() instanceof AbstractForgeRecipe)) return;
        new ForgeServerPlaceRecipe(this).recipeClicked(player, (RecipeHolder<AbstractForgeRecipe>) recipe, placeAll);
    }

    @Override
    public void fillCraftSlotsStackedContents(StackedContents contents) {
        for (int i = 0; i < GRID_SLOTS; i++) {
            contents.accountSimpleStack(this.slots.get(i).getItem());
        }
    }

    @Override
    public void clearCraftingContent() {
        for (int i = 0; i < GRID_SLOTS; i++) {
            this.slots.get(i).set(ItemStack.EMPTY);
        }
    }

    @Override
    public boolean recipeMatches(RecipeHolder<AbstractForgeRecipe> recipe) {
        return recipe.value().matches(new ForgeBlockEntity.SingleRecipeInputContainer(blockEntity.getItemHandler()), this.level);
    }

    @Override
    public int getResultSlotIndex() {
        return RESULT_SLOT;
    }

    @Override
    public int getGridWidth() {
        return 3;
    }

    @Override
    public int getGridHeight() {
        return 3;
    }

    @Override
    public int getSize() {
        return RESULT_SLOT + 1;
    }

    @Override
    public RecipeBookType getRecipeBookType() {
        return ModRecipeBookTypes.FORGE;
    }

    @Override
    public boolean shouldMoveToInventory(int slotIndex) {
        return slotIndex < GRID_SLOTS;
    }

}