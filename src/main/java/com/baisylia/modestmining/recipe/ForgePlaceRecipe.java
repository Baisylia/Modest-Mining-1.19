package com.baisylia.modestmining.recipe;

import net.minecraft.recipebook.PlaceRecipe;
import net.minecraft.util.Mth;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.Iterator;

public interface ForgePlaceRecipe<T> extends PlaceRecipe<T> {

    @Override
    default void placeRecipe(int width, int height, int outputSlot, RecipeHolder<?> recipe, Iterator<T> ingredients, int maxAmount) {
        if (!(recipe.value() instanceof ForgeShapedRecipe shaped)) {
            PlaceRecipe.super.placeRecipe(width, height, outputSlot, recipe, ingredients, maxAmount);
            return;
        }

        int patternWidth = shaped.getWidth();
        int patternHeight = shaped.getHeight();
        int xOffset = patternWidth < width / 2.0F ? Mth.floor(width / 2.0F - patternWidth / 2.0F) : 0;
        int yOffset = patternHeight < height / 2.0F ? Mth.floor(height / 2.0F - patternHeight / 2.0F) : 0;

        for (int y = 0; y < patternHeight; y++) {
            for (int x = 0; x < patternWidth; x++) {
                if (!ingredients.hasNext()) return;
                int column = x + xOffset;
                int row = y + yOffset;
                this.addItemToSlot(ingredients.next(), column + row * width, maxAmount, column, row);
            }
        }
    }
}
