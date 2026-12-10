package com.supermartijn642.pottery.content;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.serialization.MapCodec;
import com.supermartijn642.pottery.Pottery;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.client.resources.metadata.texture.TextureMetadataSection;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceMetadata;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class ColoredPatternSpriteSource implements SpriteSource {

    public static final MapCodec<ColoredPatternSpriteSource> CODEC = MapCodec.unit(ColoredPatternSpriteSource::new);

    @Override
    public void run(ResourceManager manager, Output output){
        FileToIdConverter converter = new FileToIdConverter("textures/entity/decorated_pot", ".png");
        for(Map.Entry<Identifier,Resource> entry : converter.listMatchingResources(manager).entrySet()){
            Identifier pattern = converter.fileToId(entry.getKey());
            if(pattern.getNamespace().equals("minecraft") && pattern.getPath().equals("decorated_pot_base"))
                continue;

            Resource resource = entry.getValue();
            for(PotColor color : PotColor.values()){
                if(color == PotColor.BLANK)
                    continue;
                Identifier sprite = Identifier.fromNamespaceAndPath(Pottery.MODID, "patterns/" + color.getIdentifier() + "/" + pattern.getNamespace() + "/" + pattern.getPath());
                output.add(sprite, loader -> {
                    try(InputStream stream = resource.open()){
                        NativeImage image = NativeImage.read(stream);
                        for(int x = 0; x < image.getWidth(); x++){
                            for(int y = 0; y < image.getHeight(); y++){
                                int argb = image.getPixel(x, y);
                                if((argb >>> 24) != 0 && PotColor.isClayColor(argb))
                                    image.setPixel(x, y, color.shiftColor(argb));
                            }
                        }
                        ResourceMetadata metadata = resource.metadata();
                        Optional<AnimationMetadataSection> animation = metadata.getSection(AnimationMetadataSection.TYPE);
                        FrameSize frameSize = animation.isPresent() ? animation.get().calculateFrameSize(image.getWidth(), image.getHeight()) : new FrameSize(image.getWidth(), image.getHeight());
                        Optional<TextureMetadataSection> texture = metadata.getSection(TextureMetadataSection.TYPE);
                        return new SpriteContents(sprite, frameSize, image, animation, List.of(), texture);
                    }catch(IOException e){
                        Pottery.LOGGER.error("Failed to load colored pattern texture '" + pattern + "'!", e);
                        return null;
                    }
                });
            }
        }
    }

    @Override
    public MapCodec<? extends SpriteSource> codec(){
        return CODEC;
    }
}
