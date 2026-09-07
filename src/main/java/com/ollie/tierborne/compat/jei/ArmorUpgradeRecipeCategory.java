package com.ollie.tierborne.compat.jei;

import com.ollie.tierborne.crafting.ArmorUpgradeRecipe;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.RecipeType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

public final class ArmorUpgradeRecipeCategory implements IRecipeCategory<ArmorUpgradeRecipe> {
    private final IDrawable background;
    private final IDrawable icon;

    public ArmorUpgradeRecipeCategory(IGuiHelper guiHelper) {
        background = guiHelper.createBlankDrawable(120, 42);
        icon = guiHelper.createDrawableIngredient(VanillaTypes.ITEM_STACK,
                new ItemStack(Blocks.SMITHING_TABLE));
    }

    @Override
    public RecipeType<ArmorUpgradeRecipe> getRecipeType() {
        return TierborneJeiPlugin.ARMOR_UPGRADE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("container.tierborne.armor_upgrade");
    }

    @Override
    public IDrawable getBackground() {
        return background;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, ArmorUpgradeRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 1, 13).addIngredients(recipe.template());
        builder.addSlot(RecipeIngredientRole.INPUT, 31, 13).addIngredients(recipe.base());
        builder.addSlot(RecipeIngredientRole.INPUT, 61, 13).addIngredients(recipe.material());
        builder.addSlot(RecipeIngredientRole.OUTPUT, 103, 13).addItemStack(recipe.getResultItem());
    }
}
