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

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.Map;

public class ColoredPatternSpriteSource implements SpriteSource {

    public static final Codec<ColoredPatternSpriteSource> CODEC = Codec.unit(ColoredPatternSpriteSource::new);
    private static final FileToIdConverter CONVERTER = new FileToIdConverter("textures/entity/decorated_pot", ".png");
    public static SpriteSourceType TYPE;

    @Override
    public void run(ResourceManager resourceManager, Output output){
        for(Map.Entry<ResourceLocation,Resource> entry : CONVERTER.listMatchingResources(resourceManager).entrySet()){
            ResourceLocation file = CONVERTER.fileToId(entry.getKey());
            Resource resource = entry.getValue();
            if(file.getNamespace().equals("minecraft") && file.getPath().equals("decorated_pot_base"))
                continue;

            for(PotColor color : PotColor.values()){
                if(color == PotColor.BLANK)
                    continue;
                ResourceLocation sprite = new ResourceLocation(Pottery.MODID, "patterns/" + color.getIdentifier() + "/" + file.getNamespace() + "/" + file.getPath());
                output.add(sprite, loader -> loadColoredSprite(sprite, resource, color));
            }
        }
    }

    private static SpriteContents loadColoredSprite(ResourceLocation sprite, Resource resource, PotColor color){
        try(InputStream stream = resource.open()){
            NativeImage image = NativeImage.read(stream);
            for(int x = 0; x < image.getWidth(); x++){
                for(int y = 0; y < image.getHeight(); y++){
                    int abgr = image.getPixelRGBA(x, y);
                    if((abgr >>> 24) == 0)
                        continue;
                    // NativeImage stores pixels as ABGR
                    int rgb = (abgr & 0xff00ff00) | (abgr >> 16 & 0xff) | (abgr & 0xff) << 16;
                    if(!PotColor.isClayColor(rgb))
                        continue;
                    int shifted = color.shiftColor(rgb);
                    image.setPixelRGBA(x, y, (abgr & 0xff000000) | (shifted & 0xff00) | (shifted >> 16 & 0xff) | (shifted & 0xff) << 16);
                }
            }
            ResourceMetadata metadata = resource.metadata().copySections(Collections.singleton(AnimationMetadataSection.SERIALIZER));
            AnimationMetadataSection animation = metadata.getSection(AnimationMetadataSection.SERIALIZER).orElse(AnimationMetadataSection.EMPTY);
            FrameSize size = animation.calculateFrameSize(image.getWidth(), image.getHeight());
            return new SpriteContents(sprite, size, image, metadata);
        }catch(IOException e){
            throw new RuntimeException("Failed to load colored pattern '" + sprite + "'!", e);
        }
    }

    @Override
    public SpriteSourceType type(){
        return TYPE;
    }
}
