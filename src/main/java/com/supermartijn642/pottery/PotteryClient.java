package com.supermartijn642.pottery;

import com.supermartijn642.core.registry.ClientRegistrationHandler;
import com.supermartijn642.core.render.CustomRendererBakedModelWrapper;
import com.supermartijn642.pottery.content.*;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.neoforge.client.event.RegisterSpriteSourceTypesEvent;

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
        // Register colored pattern sprite source
        ModLoadingContext.get().getActiveContainer().getEventBus().addListener((RegisterSpriteSourceTypesEvent e) -> ColoredPatternSpriteSource.TYPE = e.register(ResourceLocation.fromNamespaceAndPath(Pottery.MODID, "colored_patterns"), ColoredPatternSpriteSource.CODEC));
    }
}
