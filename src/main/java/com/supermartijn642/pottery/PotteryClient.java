package com.supermartijn642.pottery;

import com.supermartijn642.core.registry.ClientRegistrationHandler;
import com.supermartijn642.pottery.content.ColoredPatternSpriteSource;
import com.supermartijn642.pottery.content.PotBlockRenderer;
import com.supermartijn642.pottery.content.PotSpecialModelRenderer;
import com.supermartijn642.pottery.content.PotType;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.resources.Identifier;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.RegisterEvent;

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
        //noinspection removal
        RegisterEvent.getBus(FMLJavaModLoadingContext.get().getModBusGroup()).addListener((RegisterEvent e) -> e.register(BuiltInClientRegistries.SPRITE_SOURCE_TYPE.key(), Identifier.fromNamespaceAndPath(Pottery.MODID, "colored_patterns"), () -> ColoredPatternSpriteSource.CODEC));
    }
}
