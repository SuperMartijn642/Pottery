package com.supermartijn642.pottery;

import com.supermartijn642.core.registry.ClientRegistrationHandler;
import com.supermartijn642.pottery.content.ColoredPatternSpriteSource;
import com.supermartijn642.pottery.content.PotBlockRenderer;
import com.supermartijn642.pottery.content.PotSpecialModelRenderer;
import com.supermartijn642.pottery.content.PotType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.SpriteSourceRegistry;
import net.minecraft.resources.Identifier;

/**
 * Created 27/11/2023 by SuperMartijn642
 */
public class PotteryClient implements ClientModInitializer {

    @Override
    public void onInitializeClient(){
        // Register the colored pattern sprite source
        SpriteSourceRegistry.register(Identifier.fromNamespaceAndPath(Pottery.MODID, "colored_patterns"), ColoredPatternSpriteSource.CODEC);

        ClientRegistrationHandler handler = ClientRegistrationHandler.get(Pottery.MODID);
        // Register block entity renderers
        for(PotType type : PotType.values())
            handler.registerCustomBlockEntityRenderer(type::getBlockEntityType, PotBlockRenderer::new);
        // Register pot item model
        handler.registerSpecialModelRenderer("decorated_pot", PotSpecialModelRenderer.CODEC);
    }
}
