package com.supermartijn642.pottery;

import com.supermartijn642.core.registry.ClientRegistrationHandler;
import com.supermartijn642.core.render.CustomRendererBakedModelWrapper;
import com.supermartijn642.pottery.content.ColoredPatternSpriteSource;
import com.supermartijn642.pottery.content.PotBlockRenderer;
import com.supermartijn642.pottery.content.PotColor;
import com.supermartijn642.pottery.content.PotItemRenderer;
import com.supermartijn642.pottery.content.PotType;
import net.minecraft.client.renderer.texture.atlas.SpriteSourceType;
import net.minecraft.client.renderer.texture.atlas.SpriteSources;
import net.minecraft.resources.ResourceLocation;

/**
 * Created 27/11/2023 by SuperMartijn642
 */
public class PotteryClient {

    public static void register(){
        ClientRegistrationHandler handler = ClientRegistrationHandler.get(Pottery.MODID);
        // Register block entity renderers
        for(PotType type : PotType.values())
            handler.registerCustomBlockEntityRenderer(type::getBlockEntityType, PotBlockRenderer::new);
        // Register pot item renderers
        for(PotType type : PotType.values()){
            for(PotColor color : PotColor.values()){
                if(type == PotType.DEFAULT && color == PotColor.BLANK)
                    continue;
                handler.registerItemModelOverwrite(() -> type.getItem(color), CustomRendererBakedModelWrapper::wrap);
                handler.registerCustomItemRenderer(() -> type.getItem(color), PotItemRenderer::new);
            }
        }
        // Register the colored patterns sprite source
        ColoredPatternSpriteSource.TYPE = new SpriteSourceType(ColoredPatternSpriteSource.CODEC);
        SpriteSources.TYPES.put(ResourceLocation.fromNamespaceAndPath(Pottery.MODID, "colored_patterns"), ColoredPatternSpriteSource.TYPE);
    }
}
