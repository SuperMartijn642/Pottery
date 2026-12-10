package com.supermartijn642.pottery.content;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.client.resources.metadata.texture.TextureMetadataSection;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class ColoredPatternSpriteSource implements SpriteSource {

    public static final MapCodec<ColoredPatternSpriteSource> CODEC = MapCodec.unit(ColoredPatternSpriteSource::new);

    private static final FileToIdConverter CONVERTER = new FileToIdConverter("textures/entity/decorated_pot", ".png");
    private static final Identifier BASE = Identifier.withDefaultNamespace("decorated_pot_base");

    @Override
    public void run(ResourceManager manager, Output output){
        for(Map.Entry<Identifier,Resource> entry : CONVERTER.listMatchingResources(manager).entrySet()){
            Identifier pattern = CONVERTER.fileToId(entry.getKey());
            if(pattern.equals(BASE))
                continue;

            Resource resource = entry.getValue();
            for(PotColor color : PotColor.values()){
                if(color == PotColor.BLANK)
                    continue;
                Identifier sprite = color.getPatternLocation(pattern);
                output.add(sprite, loader -> {
                    try(InputStream stream = resource.open()){
                        NativeImage image = NativeImage.read(stream);
                        for(int x = 0; x < image.getWidth(); x++){
                            for(int y = 0; y < image.getHeight(); y++){
                                int argb = image.getPixel(x, y);
                                if(argb >>> 24 != 0 && PotColor.isClayColor(argb))
                                    image.setPixel(x, y, color.shiftColor(argb));
                            }
                        }
                        Optional<AnimationMetadataSection> animation = resource.metadata().getSection(AnimationMetadataSection.TYPE);
                        FrameSize size = animation.isPresent() ? animation.get().calculateFrameSize(image.getWidth(), image.getHeight()) : new FrameSize(image.getWidth(), image.getHeight());
                        Optional<TextureMetadataSection> texture = resource.metadata().getSection(TextureMetadataSection.TYPE);
                        return new SpriteContents(sprite, size, image, animation, List.of(), texture);
                    }catch(IOException e){
                        throw new RuntimeException("Failed to load texture '" + entry.getKey() + "' for pottery pattern '" + sprite + "' whilst coloring it!", e);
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
