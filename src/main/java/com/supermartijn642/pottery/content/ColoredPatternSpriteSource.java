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
import net.minecraft.util.Mth;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

public class ColoredPatternSpriteSource implements SpriteSource {

    public static final Codec<ColoredPatternSpriteSource> CODEC = Codec.unit(ColoredPatternSpriteSource::new);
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
                output.add(sprite, loader -> loadColoredSprite(sprite, resource, color));
            }
        }
    }

    private static SpriteContents loadColoredSprite(ResourceLocation sprite, Resource resource, PotColor color){
        AnimationMetadataSection animation;
        ResourceMetadata metadata;
        NativeImage image;
        try{
            metadata = resource.metadata();
            animation = metadata.getSection(AnimationMetadataSection.SERIALIZER).orElse(AnimationMetadataSection.EMPTY);
            try(InputStream stream = resource.open()){
                image = NativeImage.read(stream);
            }
        }catch(IOException | RuntimeException e){
            return null;
        }

        FrameSize size = animation.calculateFrameSize(image.getWidth(), image.getHeight());
        if(!Mth.isMultipleOf(image.getWidth(), size.width()) || !Mth.isMultipleOf(image.getHeight(), size.height())){
            image.close();
            return null;
        }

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
        return new SpriteContents(sprite, size, image, metadata);
    }

    @Override
    public SpriteSourceType type(){
        return TYPE;
    }
}
