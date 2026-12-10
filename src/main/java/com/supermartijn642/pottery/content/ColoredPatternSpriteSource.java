package com.supermartijn642.pottery.content;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.serialization.MapCodec;
import com.supermartijn642.pottery.Pottery;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.renderer.texture.atlas.SpriteSourceType;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public class ColoredPatternSpriteSource implements SpriteSource {

    public static final MapCodec<ColoredPatternSpriteSource> CODEC = MapCodec.unit(ColoredPatternSpriteSource::new);
    public static final SpriteSourceType TYPE = new SpriteSourceType(CODEC);
    private static final FileToIdConverter PATTERN_CONVERTER = new FileToIdConverter("textures/entity/decorated_pot", ".png");
    private static final ResourceLocation POT_BASE = ResourceLocation.withDefaultNamespace("decorated_pot_base");

    @Override
    public void run(ResourceManager resourceManager, Output output){
        for(Map.Entry<ResourceLocation,Resource> entry : PATTERN_CONVERTER.listMatchingResources(resourceManager).entrySet()){
            ResourceLocation pattern = PATTERN_CONVERTER.fileToId(entry.getKey());
            if(pattern.equals(POT_BASE))
                continue;
            for(PotColor color : PotColor.values()){
                if(color == PotColor.BLANK)
                    continue;
                ResourceLocation sprite = color.getPatternLocation(pattern);
                output.add(sprite, loader -> {
                    Resource resource = createColoredResource(entry.getKey(), entry.getValue(), color);
                    return resource == null ? null : loader.loadSprite(sprite, resource);
                });
            }
        }
    }

    private static Resource createColoredResource(ResourceLocation file, Resource resource, PotColor color){
        byte[] bytes;
        try(InputStream stream = resource.open(); NativeImage image = NativeImage.read(stream)){
            // Recolor the clay pixels of all frames
            for(int x = 0; x < image.getWidth(); x++){
                for(int y = 0; y < image.getHeight(); y++){
                    int argb = image.getPixel(x, y);
                    if((argb >>> 24) != 0 && PotColor.isClayColor(argb))
                        image.setPixel(x, y, color.shiftColor(argb));
                }
            }
            // NativeImage can only be written to a file
            Path temp = Files.createTempFile("pottery_pattern", ".png");
            try{
                image.writeToFile(temp);
                bytes = Files.readAllBytes(temp);
            }finally{
                Files.deleteIfExists(temp);
            }
        }catch(IOException e){
            Pottery.LOGGER.error("Encountered an exception whilst recoloring pottery pattern '{}'!", file, e);
            return null;
        }
        // Keep the original metadata such that animations still work
        return new Resource(resource.source(), () -> new ByteArrayInputStream(bytes), resource::metadata);
    }

    @Override
    public SpriteSourceType type(){
        return TYPE;
    }
}
