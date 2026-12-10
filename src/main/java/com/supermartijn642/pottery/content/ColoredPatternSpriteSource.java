package com.supermartijn642.pottery.content;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.serialization.Codec;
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
import net.minecraft.server.packs.resources.ResourceMetadata;

import java.io.InputStream;
import java.util.List;
import java.util.Map;

public class ColoredPatternSpriteSource implements SpriteSource {

    private static final String PREFIX = "entity/decorated_pot/";

    public static final Codec<ColoredPatternSpriteSource> CODEC = Codec.unit(ColoredPatternSpriteSource::new);
    public static SpriteSourceType TYPE;

    @Override
    public void run(ResourceManager manager, Output output){
        FileToIdConverter converter = new FileToIdConverter("textures/entity/decorated_pot", ".png");
        for(Map.Entry<ResourceLocation,Resource> entry : converter.listMatchingResources(manager).entrySet()){
            ResourceLocation id = TEXTURE_ID_CONVERTER.fileToId(entry.getKey());
            if(id.equals(new ResourceLocation("minecraft", PREFIX + "decorated_pot_base")))
                continue;

            Resource resource = entry.getValue();
            // Colored sprites
            for(PotColor color : PotColor.values()){
                if(color == PotColor.BLANK)
                    continue;
                ResourceLocation sprite = new ResourceLocation(Pottery.MODID, "patterns/" + color.getIdentifier() + "/" + id.getNamespace() + "/" + id.getPath().substring(PREFIX.length()));
                output.add(sprite, loader -> loadColoredSprite(sprite, resource, color));
            }
        }
    }

    private static SpriteContents loadColoredSprite(ResourceLocation sprite, Resource resource, PotColor color){
        try(InputStream stream = resource.open(); NativeImage image = NativeImage.read(stream)){
            ResourceMetadata metadata = resource.metadata().copySections(List.of(AnimationMetadataSection.SERIALIZER));
            AnimationMetadataSection animation = metadata.getSection(AnimationMetadataSection.SERIALIZER).orElse(AnimationMetadataSection.EMPTY);
            FrameSize size = animation.calculateFrameSize(image.getWidth(), image.getHeight());

            NativeImage colored = new NativeImage(image.getWidth(), image.getHeight(), false);
            for(int x = 0; x < image.getWidth(); x++){
                for(int y = 0; y < image.getHeight(); y++){
                    int argb = abgrToArgb(image.getPixelRGBA(x, y));
                    if(PotColor.isClayColor(argb))
                        argb = color.shiftColor(argb);
                    colored.setPixelRGBA(x, y, abgrToArgb(argb));
                }
            }
            return new SpriteContents(sprite, size, colored, metadata);
        }catch(Exception e){
            Pottery.LOGGER.error("Failed to load colored pattern '" + sprite + "'!", e);
            return null;
        }
    }

    private static int abgrToArgb(int color){
        return (color & 0xff00ff00) | ((color & 0xff) << 16) | ((color >> 16) & 0xff);
    }

    @Override
    public SpriteSourceType type(){
        return TYPE;
    }
}
