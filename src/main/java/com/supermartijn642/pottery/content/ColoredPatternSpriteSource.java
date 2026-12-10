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
import net.minecraft.server.packs.resources.ResourceMetadata;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

public class ColoredPatternSpriteSource implements SpriteSource {

    public static final MapCodec<ColoredPatternSpriteSource> CODEC = MapCodec.unit(ColoredPatternSpriteSource::new);
    public static SpriteSourceType TYPE;

    private static final FileToIdConverter PATTERN_CONVERTER = new FileToIdConverter("textures/entity/decorated_pot", ".png");

    @Override
    public void run(ResourceManager resourceManager, Output output){
        for(Map.Entry<ResourceLocation,Resource> entry : PATTERN_CONVERTER.listMatchingResources(resourceManager).entrySet()){
            ResourceLocation texture = PATTERN_CONVERTER.fileToId(entry.getKey());
            if(texture.getNamespace().equals("minecraft") && texture.getPath().equals("decorated_pot_base"))
                continue;
            Resource resource = entry.getValue();

            // Colored sprites
            for(PotColor color : PotColor.values()){
                if(color == PotColor.BLANK)
                    continue;
                ResourceLocation sprite = ResourceLocation.fromNamespaceAndPath(Pottery.MODID, "patterns/" + color.getIdentifier() + "/" + texture.getNamespace() + "/" + texture.getPath());
                output.add(sprite, loader -> loadColoredSprite(sprite, resource, color));
            }
        }
    }

    private static SpriteContents loadColoredSprite(ResourceLocation sprite, Resource resource, PotColor color){
        try{
            ResourceMetadata metadata = resource.metadata().copySections(List.of(AnimationMetadataSection.SERIALIZER));
            NativeImage image;
            try(InputStream stream = resource.open()){
                image = NativeImage.read(stream);
            }
            AnimationMetadataSection animation = metadata.getSection(AnimationMetadataSection.SERIALIZER).orElse(AnimationMetadataSection.EMPTY);
            FrameSize size = animation.calculateFrameSize(image.getWidth(), image.getHeight());
            for(int x = 0; x < image.getWidth(); x++){
                for(int y = 0; y < image.getHeight(); y++){
                    int pixel = image.getPixel(x, y);
                    if((pixel >>> 24) != 0 && PotColor.isClayColor(pixel))
                        image.setPixel(x, y, color.shiftColor(pixel));
                }
            }
            return new SpriteContents(sprite, size, image, metadata);
        }catch(IOException e){
            Pottery.LOGGER.error("Failed to load colored pattern '" + sprite + "'!", e);
            return null;
        }
    }

    @Override
    public SpriteSourceType type(){
        return TYPE;
    }
}
