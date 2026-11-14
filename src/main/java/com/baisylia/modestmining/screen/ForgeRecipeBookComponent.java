package com.baisylia.modestmining.screen;

import com.baisylia.modestmining.recipe.AbstractForgeRecipe;
import com.baisylia.modestmining.recipe.ForgePlaceRecipe;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.List;

public class ForgeRecipeBookComponent extends RecipeBookComponent implements ForgePlaceRecipe<Ingredient> {

    private static final Component FILTER_NAME = Component.translatable("gui.modestmining.recipebook.toggleRecipes.forgeable");

    @Override
    protected Component getRecipeFilterName() {
        return FILTER_NAME;
    }

    @Override
    public void setupGhostRecipe(RecipeHolder<?> recipe, List<Slot> slots) {
        ForgeMenu forgeMenu = (ForgeMenu) this.menu;
        ItemStack result = recipe.value().getResultItem(this.minecraft.level.registryAccess());
        this.ghostRecipe.setRecipe(recipe);

        Slot resultSlot = forgeMenu.getResultSlot();
        this.ghostRecipe.addIngredient(Ingredient.of(result), resultSlot.x, resultSlot.y);

        Slot fuelSlot = forgeMenu.getFuelSlot();
        if (fuelSlot.getItem().isEmpty() && recipe.value() instanceof AbstractForgeRecipe forgeRecipe) {
            forgeRecipe.getFuel().ifPresent(fuel -> this.ghostRecipe.addIngredient(fuel, fuelSlot.x, fuelSlot.y));
        }

        this.placeRecipe(this.menu.getGridWidth(), this.menu.getGridHeight(), this.menu.getResultSlotIndex(), recipe, recipe.value().getIngredients().iterator(), 0);
    }
}
