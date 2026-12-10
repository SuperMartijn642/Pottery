package com.supermartijn642.pottery.content;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.serialization.MapCodec;
import com.supermartijn642.pottery.Pottery;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.renderer.texture.atlas.SpriteSourceType;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Optional;

public class ColoredPatternSpriteSource implements SpriteSource {

    public static final MapCodec<ColoredPatternSpriteSource> CODEC = MapCodec.unit(ColoredPatternSpriteSource::new);
    public static SpriteSourceType TYPE;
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
                output.add(sprite, loader -> loadColoredSprite(sprite, entry.getKey(), entry.getValue(), color));
            }
        }
    }

    private static SpriteContents loadColoredSprite(ResourceLocation sprite, ResourceLocation file, Resource resource, PotColor color){
        try(InputStream stream = resource.open()){
            NativeImage image = NativeImage.read(stream);
            // Recolor the clay pixels of all frames
            for(int x = 0; x < image.getWidth(); x++){
                for(int y = 0; y < image.getHeight(); y++){
                    int argb = swapRedBlue(image.getPixelRGBA(x, y));
                    if((argb >>> 24) != 0 && PotColor.isClayColor(argb))
                        image.setPixelRGBA(x, y, swapRedBlue(color.shiftColor(argb)));
                }
            }
            // Keep the original metadata such that animations still work
            Optional<AnimationMetadataSection> animation = resource.metadata().getSection(AnimationMetadataSection.SERIALIZER);
            FrameSize frameSize = animation.isPresent() ? animation.get().calculateFrameSize(image.getWidth(), image.getHeight()) : new FrameSize(image.getWidth(), image.getHeight());
            return new SpriteContents(sprite, frameSize, image, resource.metadata());
        }catch(IOException e){
            Pottery.LOGGER.error("Encountered an exception whilst recoloring pottery pattern '{}'!", file, e);
            return null;
        }
    }

    /**
     * Converts between the ABGR format of {@link NativeImage} and ARGB.
     */
    private static int swapRedBlue(int color){
        return (color & 0xff00ff00) | ((color & 0xff) << 16) | ((color >> 16) & 0xff);
    }

    @Override
    public SpriteSourceType type(){
        return TYPE;
    }
}
