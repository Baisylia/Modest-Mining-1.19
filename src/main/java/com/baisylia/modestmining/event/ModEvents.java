package com.baisylia.modestmining.event;

import com.baisylia.modestmining.ModestMining;
import com.baisylia.modestmining.attribute.ModAttributes;
import com.baisylia.modestmining.block.entity.ModBlockEntities;
import com.baisylia.modestmining.block.renderer.MillstoneRenderer;
import com.baisylia.modestmining.config.ModConfig;
import com.baisylia.modestmining.entity.ModEntityTypes;
import com.baisylia.modestmining.entity.custom.LeadGolemEntity;
import com.baisylia.modestmining.entity.model.LeadGolemModel;
import com.baisylia.modestmining.entity.renderer.LeadGolemRenderer;
import com.baisylia.modestmining.entity.renderer.ThrownJavelinRenderer;
import com.baisylia.modestmining.integration.ReliableRemoverCompat;
import com.baisylia.modestmining.recipe.ModRecipes;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;

import java.util.List;

@EventBusSubscriber(modid = ModestMining.MOD_ID)
public class ModEvents {

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(
                ModBlockEntities.MILLSTONE_BLOCK_ENTITY.get(),
                MillstoneRenderer::new
        );

        event.registerEntityRenderer(
                ModEntityTypes.THROWN_JAVELIN.get(),
                ThrownJavelinRenderer::new
        );

        event.registerEntityRenderer(
                ModEntityTypes.LEAD_GOLEM.get(),
                LeadGolemRenderer::new
        );
    }

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(LeadGolemModel.LAYER_LOCATION, LeadGolemModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void entityAttributeCreationEvent(EntityAttributeCreationEvent event) {
        event.put(ModEntityTypes.LEAD_GOLEM.get(), LeadGolemEntity.createAttributes().build());
    }

    @SubscribeEvent
    public static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(ReliableRemoverCompat::applyBlacklist);
    }

    @SubscribeEvent
    public static void unlockForgeRecipes(OnDatapackSyncEvent event) {
        List<RecipeHolder<?>> recipes = List.copyOf(event.getPlayerList().getServer().getRecipeManager()
                .getAllRecipesFor(ModRecipes.FORGING_TYPE.get()));
        event.getRelevantPlayers().forEach(player -> player.awardRecipes(recipes));
    }

    @SubscribeEvent
    public static void onModConfigEvent(ModConfigEvent event) {
        if (event.getConfig().getSpec() == ModConfig.SPEC) {
            ReliableRemoverCompat.applyBlacklist();
        }
    }

    @SubscribeEvent
    public static void entityAttributeModificationEvent(EntityAttributeModificationEvent event) {
        event.add(EntityType.PLAYER, ModAttributes.MAGIC_RESISTANCE);
    }

    @EventBusSubscriber(modid = ModestMining.MOD_ID)
    public static class GameEvents {
        @SubscribeEvent
        public static void onAddReloadListener(AddReloadListenerEvent event) {
            event.addListener((ResourceManagerReloadListener) resourceManager -> ReliableRemoverCompat.applyBlacklist());
        }
    }
}
