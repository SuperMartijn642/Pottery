package com.supermartijn642.pottery.content;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.serialization.MapCodec;
import com.supermartijn642.pottery.Pottery;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.renderer.texture.atlas.SpriteSourceType;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

import java.util.Map;

public class ColoredPatternSpriteSource implements SpriteSource {

    public static final MapCodec<ColoredPatternSpriteSource> CODEC = MapCodec.unit(ColoredPatternSpriteSource::new);
    public static SpriteSourceType TYPE;
    private static final FileToIdConverter CONVERTER = new FileToIdConverter("textures/entity/decorated_pot", ".png");

    @Override
    public void run(ResourceManager manager, Output output){
        for(Map.Entry<ResourceLocation,Resource> entry : CONVERTER.listMatchingResources(manager).entrySet()){
            ResourceLocation id = CONVERTER.fileToId(entry.getKey());
            if(id.getNamespace().equals("minecraft") && id.getPath().equals("decorated_pot_base"))
                continue;

            Resource resource = entry.getValue();
            // Colored sprites
            for(PotColor color : PotColor.values()){
                if(color == PotColor.BLANK)
                    continue;
                ResourceLocation sprite = new ResourceLocation(Pottery.MODID, "patterns/" + color.getIdentifier() + "/" + id.getNamespace() + "/" + id.getPath());
                output.add(sprite, loader -> {
                    SpriteContents contents = loader.loadSprite(sprite, resource);
                    if(contents == null)
                        return null;
                    NativeImage image = contents.originalImage;
                    for(int x = 0; x < image.getWidth(); x++){
                        for(int y = 0; y < image.getHeight(); y++){
                            int abgr = image.getPixelRGBA(x, y);
                            // NativeImage stores pixels as ABGR
                            int rgb = (abgr & 0xff00ff00) | ((abgr >> 16) & 0xff) | ((abgr & 0xff) << 16);
                            if((abgr >>> 24) == 0 || !PotColor.isClayColor(rgb))
                                continue;
                            int shifted = color.shiftColor(rgb);
                            image.setPixelRGBA(x, y, (abgr & 0xff000000) | (shifted & 0xff00ff00) | ((shifted >> 16) & 0xff) | ((shifted & 0xff) << 16));
                        }
                    }
                    return contents;
                });
            }
        }
    }

    @Override
    public SpriteSourceType type(){
        return TYPE;
    }
}
