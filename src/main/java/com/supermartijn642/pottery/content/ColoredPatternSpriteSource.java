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
    public static final SpriteSourceType TYPE = new SpriteSourceType(CODEC);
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
                ResourceLocation sprite = ResourceLocation.fromNamespaceAndPath(Pottery.MODID, "patterns/" + color.getIdentifier() + "/" + id.getNamespace() + "/" + id.getPath());
                output.add(sprite, loader -> {
                    SpriteContents contents = loader.loadSprite(sprite, resource);
                    if(contents == null)
                        return null;
                    NativeImage image = contents.originalImage;
                    for(int x = 0; x < image.getWidth(); x++){
                        for(int y = 0; y < image.getHeight(); y++){
                            int argb = image.getPixel(x, y);
                            if((argb >>> 24) == 0 || !PotColor.isClayColor(argb))
                                continue;
                            image.setPixel(x, y, (argb & 0xff000000) | (color.shiftColor(argb) & 0xffffff));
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
