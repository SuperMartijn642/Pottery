package com.supermartijn642.pottery;

import com.supermartijn642.core.registry.ClientRegistrationHandler;
import com.supermartijn642.pottery.content.ColoredPatternSpriteSource;
import com.supermartijn642.pottery.content.PotBlockRenderer;
import com.supermartijn642.pottery.content.PotSpecialModelRenderer;
import com.supermartijn642.pottery.content.PotType;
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
        // Register pot item model
        handler.registerSpecialModelRenderer("decorated_pot", PotSpecialModelRenderer.CODEC);
        // Register colored pattern sprite source
        ModLoadingContext.get().getActiveContainer().getEventBus().addListener((RegisterSpriteSourceTypesEvent e) -> e.register(ResourceLocation.fromNamespaceAndPath(Pottery.MODID, "colored_patterns"), ColoredPatternSpriteSource.TYPE));
    }
}
