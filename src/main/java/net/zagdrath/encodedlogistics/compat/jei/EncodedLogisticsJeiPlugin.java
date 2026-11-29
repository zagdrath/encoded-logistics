/*
 * Copyright (c) 2026 Zagdrath
 * SPDX-License-Identifier: MIT
 */

package net.zagdrath.encodedlogistics.compat.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.zagdrath.encodedlogistics.EncodedLogistics;
import net.zagdrath.encodedlogistics.client.ExternalSearch;
import net.zagdrath.encodedlogistics.client.screen.CollectorPlaneScreen;
import net.zagdrath.encodedlogistics.client.screen.DeployerPlaneScreen;
import net.zagdrath.encodedlogistics.client.screen.GatewayScreen;
import net.zagdrath.encodedlogistics.client.screen.InventoryTapScreen;
import net.zagdrath.encodedlogistics.client.screen.PortScreen;
import net.zagdrath.encodedlogistics.client.screen.RackElevationScreen;
import net.zagdrath.encodedlogistics.client.screen.RackScreen;
import net.zagdrath.encodedlogistics.client.screen.SchematicEncoderScreen;
import net.zagdrath.encodedlogistics.client.screen.ThresholdSensorScreen;
import net.zagdrath.encodedlogistics.menu.FabricationTerminalMenu;
import net.zagdrath.encodedlogistics.menu.HandheldFabricationTerminalMenu;
import net.zagdrath.encodedlogistics.menu.RackConsoleFabricationMenu;
import net.zagdrath.encodedlogistics.recipe.LithographyRecipes;
import net.zagdrath.encodedlogistics.registry.ModItems;
import net.zagdrath.encodedlogistics.registry.ModMenuTypes;

// JEI support (only loaded when JEI is installed). Crafting recipes show up on their own; this adds the Lithography
// category (with the press as its station), the Fabricator as a crafting station, recipe transfer into the Fabrication
// Terminal's and Rack Fabrication Console's grids and the Schematic Encoder's ghost slots (any recipe), dragging items onto ghost slots (every filter, the Gateway's stock list, the Encoder's grid) and the Server Rack's filter
// boxes, and an info page on how controllers form
// structures and what they provide. Its search bar is what the terminals' JEI search mode syncs with (ExternalSearch).
@JeiPlugin
public class EncodedLogisticsJeiPlugin implements IModPlugin {
    private static final Identifier UID = EncodedLogistics.id("jei_plugin");

    @Override
    public Identifier getPluginUid() {
        return UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new LithographyCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        // The recipes the server sent (EncodedLogisticsClient keeps them).
        registration.addRecipes(LithographyCategory.TYPE, LithographyRecipes.clientRecipes());
        registration.addItemStackInfo(new ItemStack(ModItems.NETWORK_CONTROLLER.get()),
                Component.translatable("jei.encodedlogistics.network_controller.info"));
    }

    @Override
    public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
        registration.addRecipeTransferHandler(new FabricationTransferHandler(FabricationTerminalMenu.class, ModMenuTypes.FABRICATION_TERMINAL),
                RecipeTypes.CRAFTING);
        registration.addRecipeTransferHandler(new FabricationTransferHandler(RackConsoleFabricationMenu.class, ModMenuTypes.RACK_CONSOLE_FABRICATION),
                RecipeTypes.CRAFTING);
        registration.addRecipeTransferHandler(new FabricationTransferHandler(HandheldFabricationTerminalMenu.class,
                ModMenuTypes.HANDHELD_FABRICATION_TERMINAL), RecipeTypes.CRAFTING);
        registration.addUniversalRecipeTransferHandler(new EncoderTransferHandler());
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addGhostIngredientHandler(RackScreen.class, new RackGhostHandler());
        registration.addGuiScreenHandler(RackElevationScreen.class, new RackElevationJei.Bounds());
        registration.addGhostIngredientHandler(RackElevationScreen.class, new RackElevationJei.Ghosts());
        registration.addGhostIngredientHandler(PortScreen.class, new GhostSlotHandler<>());
        registration.addGhostIngredientHandler(InventoryTapScreen.class, new GhostSlotHandler<>());
        registration.addGhostIngredientHandler(CollectorPlaneScreen.class, new GhostSlotHandler<>());
        registration.addGhostIngredientHandler(DeployerPlaneScreen.class, new GhostSlotHandler<>());
        registration.addGhostIngredientHandler(GatewayScreen.class, new GhostSlotHandler<>());
        registration.addGhostIngredientHandler(ThresholdSensorScreen.class, new GhostSlotHandler<>());
        registration.addGhostIngredientHandler(SchematicEncoderScreen.class, new GhostSlotHandler<>());
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        ExternalSearch.set(new ExternalSearch.Field() {
            @Override
            public String text() {
                return runtime.getIngredientFilter().getFilterText();
            }

            @Override
            public void setText(String text) {
                runtime.getIngredientFilter().setFilterText(text);
            }
        });
    }

    @Override
    public void onRuntimeUnavailable() {
        ExternalSearch.set(null);
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addCraftingStation(LithographyCategory.TYPE, ModItems.LITHOGRAPHY_PRESS.get());
        registration.addCraftingStation(RecipeTypes.CRAFTING, ModItems.FABRICATOR.get());
    }
}
