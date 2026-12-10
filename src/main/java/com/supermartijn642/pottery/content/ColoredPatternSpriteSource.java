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
import java.util.Optional;

public class ColoredPatternSpriteSource implements SpriteSource {

    public static final MapCodec<ColoredPatternSpriteSource> CODEC = MapCodec.unit(ColoredPatternSpriteSource::new);
    public static SpriteSourceType TYPE;

    @Override
    public void run(ResourceManager resourceManager, Output output){
        FileToIdConverter converter = new FileToIdConverter("textures/entity/decorated_pot", ".png");
        converter.listMatchingResources(resourceManager).forEach((file, resource) -> {
            ResourceLocation texture = converter.fileToId(file);
            if(texture.getNamespace().equals("minecraft") && texture.getPath().equals("decorated_pot_base"))
                return;

            // The colored sprites
            for(PotColor color : PotColor.values()){
                if(color == PotColor.BLANK)
                    continue;
                ResourceLocation sprite = ResourceLocation.fromNamespaceAndPath(Pottery.MODID, "patterns/" + color.getIdentifier() + "/" + texture.getNamespace() + "/" + texture.getPath());
                output.add(sprite, loader -> loadColoredSprite(sprite, resource, color));
            }
        });
    }

    private static SpriteContents loadColoredSprite(ResourceLocation sprite, Resource resource, PotColor color){
        try{
            ResourceMetadata metadata = resource.metadata();
            NativeImage original;
            try(InputStream stream = resource.open()){
                original = NativeImage.read(stream);
            }
            NativeImage image = original.mappedCopy(argb -> (argb >>> 24) != 0 && PotColor.isClayColor(argb) ? color.shiftColor(argb) : argb);
            original.close();

            Optional<AnimationMetadataSection> animation = metadata.getSection(AnimationMetadataSection.TYPE);
            FrameSize size = animation.isPresent() ? animation.get().calculateFrameSize(image.getWidth(), image.getHeight()) : new FrameSize(image.getWidth(), image.getHeight());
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
