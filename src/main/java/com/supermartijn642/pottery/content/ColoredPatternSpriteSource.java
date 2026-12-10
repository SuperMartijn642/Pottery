package com.supermartijn642.pottery.content;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.serialization.MapCodec;
import com.supermartijn642.pottery.Pottery;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.atlas.SpriteResourceLoader;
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
import java.util.List;
import java.util.Map;

public class ColoredPatternSpriteSource implements SpriteSource {

    public static final MapCodec<ColoredPatternSpriteSource> CODEC = MapCodec.unit(ColoredPatternSpriteSource::new);
    public static SpriteSourceType TYPE;

    @Override
    public void run(ResourceManager manager, Output output){
        FileToIdConverter converter = new FileToIdConverter("textures/entity/decorated_pot", ".png");
        for(Map.Entry<ResourceLocation,Resource> entry : converter.listMatchingResources(manager).entrySet()){
            ResourceLocation file = entry.getKey();
            Resource resource = entry.getValue();
            ResourceLocation id = converter.fileToId(file);
            if(file.getNamespace().equals("minecraft") && id.getPath().equals("decorated_pot_base"))
                continue;

            for(PotColor color : PotColor.values()){
                if(color == PotColor.BLANK)
                    continue;
                ResourceLocation sprite = ResourceLocation.fromNamespaceAndPath(Pottery.MODID, "patterns/" + color.getIdentifier() + "/" + file.getNamespace() + "/" + id.getPath());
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
            if(!Mth.isMultipleOf(image.getWidth(), size.width()) || !Mth.isMultipleOf(image.getHeight(), size.height())){
                SpriteResourceLoader.LOGGER.error("Image '" + sprite + "' size " + image.getWidth() + "," + image.getHeight() + " is not a multiple of frame size " + size.width() + "," + size.height() + "!");
                image.close();
                return null;
            }
            NativeImage colored = image.mappedCopy(abgr -> {
                if((abgr >>> 24) == 0)
                    return abgr;
                int argb = (abgr & 0xff00ff00) | ((abgr & 0xff) << 16) | ((abgr >> 16) & 0xff);
                if(!PotColor.isClayColor(argb))
                    return abgr;
                int shifted = color.shiftColor(argb);
                return (shifted & 0xff00ff00) | ((shifted & 0xff) << 16) | ((shifted >> 16) & 0xff);
            });
            image.close();
            return new SpriteContents(sprite, size, colored, metadata);
        }catch(IOException e){
            SpriteResourceLoader.LOGGER.error("Failed to load texture for colored pattern '" + sprite + "'!", e);
            return null;
        }
    }

    @Override
    public SpriteSourceType type(){
        return TYPE;
    }
}
