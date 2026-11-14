package com.baisylia.modestmining.client;

import com.baisylia.modestmining.recipe.AbstractForgeRecipe;
import com.baisylia.modestmining.recipe.ModRecipeBookTypes;
import com.baisylia.modestmining.recipe.ModRecipes;
import net.minecraft.client.RecipeBookCategories;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;
import net.neoforged.neoforge.client.event.RegisterRecipeBookCategoriesEvent;

import java.util.List;
import java.util.function.Supplier;

public class ModRecipeBookCategories {

    public static final EnumProxy<RecipeBookCategories> FORGE_SEARCH_PROXY = icons(() -> List.of(new ItemStack(Items.COMPASS)));
    public static final EnumProxy<RecipeBookCategories> FORGE_EQUIPMENT_PROXY = icons(() -> List.of(new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.IRON_CHESTPLATE)));
    public static final EnumProxy<RecipeBookCategories> FORGE_BUILDING_PROXY = icons(() -> List.of(new ItemStack(Items.IRON_BARS), new ItemStack(Items.CHAIN)));
    public static final EnumProxy<RecipeBookCategories> FORGE_MISC_PROXY = icons(() -> List.of(new ItemStack(Items.LAVA_BUCKET), new ItemStack(Items.IRON_INGOT)));

    private static EnumProxy<RecipeBookCategories> icons(Supplier<List<ItemStack>> icons) {
        return new EnumProxy<>(RecipeBookCategories.class, icons);
    }

    public static void register(RegisterRecipeBookCategoriesEvent event) {
        RecipeBookCategories search = FORGE_SEARCH_PROXY.getValue();
        RecipeBookCategories equipment = FORGE_EQUIPMENT_PROXY.getValue();
        RecipeBookCategories building = FORGE_BUILDING_PROXY.getValue();
        RecipeBookCategories misc = FORGE_MISC_PROXY.getValue();

        event.registerBookCategories(ModRecipeBookTypes.FORGE, List.of(search, equipment, building, misc));
        event.registerAggregateCategory(search, List.of(equipment, building, misc));
        event.registerRecipeCategoryFinder(ModRecipes.FORGING_TYPE.get(), holder -> {
            if (holder.value() instanceof AbstractForgeRecipe recipe) {
                return switch (recipe.getCategory()) {
                    case EQUIPMENT -> equipment;
                    case BUILDING -> building;
                    case MISC -> misc;
                };
            }
            return misc;
        });
    }
}
