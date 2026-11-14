package com.baisylia.modestmining.screen;

import com.baisylia.modestmining.block.entity.custom.ForgeBlockEntity;
import com.baisylia.modestmining.recipe.AbstractForgeRecipe;
import com.baisylia.modestmining.recipe.ForgePlaceRecipe;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.recipebook.ServerPlaceRecipe;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

public class ForgeServerPlaceRecipe extends ServerPlaceRecipe<ForgeBlockEntity.SingleRecipeInputContainer, AbstractForgeRecipe>
        implements ForgePlaceRecipe<Integer> {

    public ForgeServerPlaceRecipe(ForgeMenu menu) {
        super(menu);
    }

    private int gridSize() {
        return this.menu.getGridWidth() * this.menu.getGridHeight();
    }

    @Override
    protected void handleRecipeClicked(RecipeHolder<AbstractForgeRecipe> recipe, boolean placeAll) {
        boolean matches = this.menu.recipeMatches(recipe);
        int biggest = this.stackedContents.getBiggestCraftableStack(recipe, null);
        if (matches) {
            for (int i = 0; i < gridSize(); i++) {
                ItemStack stack = this.menu.getSlot(i).getItem();
                if (!stack.isEmpty() && Math.min(biggest, stack.getMaxStackSize()) < stack.getCount() + 1) {
                    return;
                }
            }
        }

        int amount = this.getStackSize(placeAll, biggest, matches);
        IntList picked = new IntArrayList();
        if (this.stackedContents.canCraft(recipe.value(), picked, amount)) {
            int capped = amount;
            for (int index : picked) {
                ItemStack stack = StackedContents.fromStackingIndex(index);
                if (!stack.isEmpty()) {
                    capped = Math.min(capped, stack.getMaxStackSize());
                }
            }

            if (this.stackedContents.canCraft(recipe.value(), picked, capped)) {
                this.clearGrid();
                this.placeRecipe(this.menu.getGridWidth(), this.menu.getGridHeight(), this.menu.getResultSlotIndex(), recipe, picked.iterator(), capped);
            }
        }
    }

    @Override
    protected int getStackSize(boolean placeAll, int maxPossible, boolean recipeMatches) {
        if (placeAll) return maxPossible;
        if (!recipeMatches) return 1;

        int smallest = Integer.MAX_VALUE;
        for (int i = 0; i < gridSize(); i++) {
            ItemStack stack = this.menu.getSlot(i).getItem();
            if (!stack.isEmpty() && stack.getCount() < smallest) {
                smallest = stack.getCount();
            }
        }
        return smallest == Integer.MAX_VALUE ? smallest : smallest + 1;
    }
}
