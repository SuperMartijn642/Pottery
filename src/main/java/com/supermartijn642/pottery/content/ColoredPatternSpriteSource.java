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

public class ColoredPatternSpriteSource implements SpriteSource {

    public static final MapCodec<ColoredPatternSpriteSource> CODEC = MapCodec.unit(ColoredPatternSpriteSource::new);
    public static SpriteSourceType TYPE;

    @Override
    public void run(ResourceManager manager, Output output){
        FileToIdConverter converter = new FileToIdConverter("textures/entity/decorated_pot", ".png");
        converter.listMatchingResources(manager).forEach((file, resource) -> {
            ResourceLocation texture = converter.fileToId(file);
            if(texture.getNamespace().equals("minecraft") && texture.getPath().equals("decorated_pot_base"))
                return;

            for(PotColor color : PotColor.values()){
                if(color == PotColor.BLANK)
                    continue;
                ResourceLocation sprite = ResourceLocation.fromNamespaceAndPath(Pottery.MODID, "patterns/" + color.getIdentifier() + "/" + texture.getNamespace() + "/" + texture.getPath());
                output.add(sprite, loader -> loadColoredSprite(sprite, resource, color));
            }
        });
    }

    private static SpriteContents loadColoredSprite(ResourceLocation sprite, Resource resource, PotColor color){
        try(InputStream stream = resource.open()){
            NativeImage image = NativeImage.read(stream);
            for(int x = 0; x < image.getWidth(); x++){
                for(int y = 0; y < image.getHeight(); y++){
                    // Native images store their pixels as ABGR
                    int abgr = image.getPixelRGBA(x, y);
                    int argb = (abgr & 0xff00ff00) | ((abgr & 0xff) << 16) | ((abgr >> 16) & 0xff);
                    if(!PotColor.isClayColor(argb))
                        continue;
                    int shifted = color.shiftColor(argb);
                    image.setPixelRGBA(x, y, (shifted & 0xff00ff00) | ((shifted & 0xff) << 16) | ((shifted >> 16) & 0xff));
                }
            }
            ResourceMetadata metadata = resource.metadata();
            AnimationMetadataSection animation = metadata.getSection(AnimationMetadataSection.SERIALIZER).orElse(AnimationMetadataSection.EMPTY);
            FrameSize size = animation.calculateFrameSize(image.getWidth(), image.getHeight());
            return new SpriteContents(sprite, size, image, metadata);
        }catch(IOException e){
            Pottery.LOGGER.error("Failed to load colored pattern texture '" + sprite + "'!", e);
            return null;
        }
    }

    @Override
    public SpriteSourceType type(){
        return TYPE;
    }
}
