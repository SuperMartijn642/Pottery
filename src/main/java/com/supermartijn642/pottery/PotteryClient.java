package com.supermartijn642.pottery;

import com.supermartijn642.core.registry.ClientRegistrationHandler;
import com.supermartijn642.pottery.content.*;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.renderer.texture.atlas.SpriteSourceType;
import net.minecraft.client.renderer.texture.atlas.SpriteSources;
import net.minecraft.resources.ResourceLocation;

/**
 * Created 27/11/2023 by SuperMartijn642
 */
public class PotteryClient implements ClientModInitializer {

    @Override
    public void onInitializeClient(){
        ClientRegistrationHandler handler = ClientRegistrationHandler.get(Pottery.MODID);
        // Register block entity renderers
        for(PotType type : PotType.values())
            handler.registerCustomBlockEntityRenderer(type::getBlockEntityType, PotBlockRenderer::new);
        // Wrap all the pot item models and render them with the custom item renderer
        for(PotType type : PotType.values()){
            for(PotColor color : PotColor.values()){
                if(type == PotType.DEFAULT && color == PotColor.BLANK)
                    continue;
                handler.registerItemModelOverwrite(() -> type.getItem(color), PotBakedModel::new);
                handler.registerCustomItemRenderer(() -> type.getItem(color), PotItemRenderer::new);
            }
        }
        // Register the colored pattern sprite source
        ColoredPatternSpriteSource.TYPE = new SpriteSourceType(ColoredPatternSpriteSource.CODEC);
        SpriteSources.TYPES.put(ResourceLocation.fromNamespaceAndPath(Pottery.MODID, "colored_patterns"), ColoredPatternSpriteSource.TYPE);
    }
}
