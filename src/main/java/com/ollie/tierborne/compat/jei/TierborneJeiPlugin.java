package com.ollie.tierborne.compat.jei;

import com.ollie.tierborne.Tierborne;
import com.ollie.tierborne.client.screen.ArmorUpgradeScreen;
import com.ollie.tierborne.crafting.ArmorUpgradeRecipe;
import com.ollie.tierborne.registry.ModMenus;
import com.ollie.tierborne.registry.ModRecipes;
import com.ollie.tierborne.world.inventory.ArmorUpgradeMenu;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

@JeiPlugin
public final class TierborneJeiPlugin implements IModPlugin {
    public static final RecipeType<ArmorUpgradeRecipe> ARMOR_UPGRADE = RecipeType.create(
            Tierborne.MOD_ID, "armor_upgrade", ArmorUpgradeRecipe.class);
    private static final ResourceLocation ID = new ResourceLocation(Tierborne.MOD_ID, "jei_plugin");

    @Override
    public ResourceLocation getPluginUid() {
        return ID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new ArmorUpgradeRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        if (Minecraft.getInstance().level == null) return;
        registration.addRecipes(ARMOR_UPGRADE, Minecraft.getInstance().level.getRecipeManager()
                .getAllRecipesFor(ModRecipes.ARMOR_UPGRADE_TYPE.get()));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(Blocks.SMITHING_TABLE), ARMOR_UPGRADE);
    }

    @Override
    public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
        registration.addRecipeTransferHandler(ArmorUpgradeMenu.class, ModMenus.ARMOR_UPGRADE.get(),
                ARMOR_UPGRADE, 0, 3, 4, 36);
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addRecipeClickArea(ArmorUpgradeScreen.class, 116, 31, 24, 28, ARMOR_UPGRADE);
    }
}
