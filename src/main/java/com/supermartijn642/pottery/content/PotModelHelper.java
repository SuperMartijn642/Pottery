package com.supermartijn642.pottery.content;

import com.mojang.blaze3d.vertex.*;
import com.supermartijn642.core.ClientUtils;
import com.supermartijn642.pottery.Pottery;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.EmptyBlockAndTintGetter;
import net.minecraft.world.level.block.entity.DecoratedPotPattern;
import net.minecraft.world.level.block.entity.DecoratedPotPatterns;
import net.minecraft.world.level.block.entity.PotDecorations;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.RenderTypeHelper;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

public class PotModelHelper {

    private static final ResourceLocation DUMMY_PATTERN_SPRITE = ResourceLocation.fromNamespaceAndPath(Pottery.MODID, "dummy_pattern");
    private static final Direction[] CULL_DIRECTIONS = {null, Direction.UP, Direction.DOWN, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
    private static final int BLOCK_VERTEX_DATA_UV_OFFSET = findUVOffset(DefaultVertexFormat.BLOCK);

    public static void collectQuads(PotType type, PotColor color, Direction facing, PotDecorations decorations, Consumer<BakedQuad> regularQuads, Consumer<BakedQuad> patternQuads, RandomSource random){
        BlockState blockState = type.getBlock(color).defaultBlockState().setValue(PotBlock.HORIZONTAL_FACING, facing);
        BlockStateModel model = ClientUtils.getBlockRenderer().getBlockModel(blockState);
        for(BlockModelPart part : model.collectParts(EmptyBlockAndTintGetter.INSTANCE, BlockPos.ZERO, blockState, random)){
            for(Direction cullDirection : CULL_DIRECTIONS){
                for(BakedQuad quad : part.getQuads(cullDirection))
                    collectQuad(quad, type, color, facing, decorations, regularQuads, patternQuads);
            }
        }
    }

    private static void collectQuad(BakedQuad quad, PotType type, PotColor color, Direction facing, PotDecorations decorations, Consumer<BakedQuad> regularQuads, Consumer<BakedQuad> patternQuads){
        if(quad.direction().getAxis().isVertical()){
            regularQuads.accept(quad);
            return;
        }

        // Check the quad is a dummy pattern or if it is the side of a pot
        TextureAtlasSprite sprite = quad.sprite();
        ResourceLocation spriteName = sprite.contents().name();
        boolean isDummySprite = DUMMY_PATTERN_SPRITE.equals(spriteName);
        if(!isDummySprite && !(spriteName.getNamespace().equals("pottery") && spriteName.getPath().equals(type.getIdentifier() + "/" + type.getIdentifier(color) + "_side"))){
            regularQuads.accept(quad);
            return;
        }

        // Get the pattern to use
        ResourceKey<DecoratedPotPattern> patternKey = DecorationUtils.getDecorationItem(decorations, facing, quad.direction())
            .map(DecoratedPotPatterns::getPatternFromItem)
            .orElse(null);
        ResourceLocation patternIdentifier;
        if(patternKey == null){
            if(isDummySprite)
                patternIdentifier = ResourceLocation.withDefaultNamespace("decorated_pot_side");
            else{
                regularQuads.accept(quad);
                return;
            }
        }else
            patternIdentifier = BuiltInRegistries.DECORATED_POT_PATTERN.getOrThrow(patternKey).value().assetId();

        // Replace the quad's uv
        TextureAtlasSprite target = ClientUtils.getMinecraft().getAtlasManager().getAtlasOrThrow(AtlasIds.DECORATED_POT).getSprite(color.getPatternLocation(patternIdentifier));
        patternQuads.accept(swapSprite(quad, sprite, target));
    }

    private static BakedQuad swapSprite(BakedQuad quad, TextureAtlasSprite oldSprite, TextureAtlasSprite newSprite){
        int[] vertexData = quad.vertices();
        // Make sure we don't change the original quad
        vertexData = Arrays.copyOf(vertexData, vertexData.length);

        int vertexSize = DefaultVertexFormat.BLOCK.getVertexSize() / 4;
        int vertices = vertexData.length / vertexSize;
        int uvOffset = BLOCK_VERTEX_DATA_UV_OFFSET / 4;

        float oldWidth = oldSprite.getU1() - oldSprite.getU0(), oldHeight = oldSprite.getV1() - oldSprite.getV0();
        float newWidth = newSprite.getU1() - newSprite.getU0(), newHeight = newSprite.getV1() - newSprite.getV0();
        for(int i = 0; i < vertices; i++){
            int offset = i * vertexSize + uvOffset;

            float u = newSprite.getU0() + (Float.intBitsToFloat(vertexData[offset]) - oldSprite.getU0()) / oldWidth * newWidth;
            vertexData[offset] = Float.floatToRawIntBits(u);
            float v = newSprite.getV0() + (Float.intBitsToFloat(vertexData[offset + 1]) - oldSprite.getV0()) / oldHeight * newHeight;
            vertexData[offset + 1] = Float.floatToRawIntBits(v);
        }
        return new BakedQuad(vertexData, quad.tintIndex(), quad.direction(), newSprite, quad.shade(), quad.lightEmission());
    }

    private static int findUVOffset(VertexFormat vertexFormat){
        VertexFormatElement element = null;
        for(int index = 0; index < vertexFormat.getElements().size(); index++){
            VertexFormatElement el = vertexFormat.getElements().get(index);
            if(el.usage() == VertexFormatElement.Usage.UV){
                element = el;
                break;
            }
        }
        if(element == null)
            throw new RuntimeException("Expected vertex format to have a UV attribute");
        return vertexFormat.getOffset(element);
    }

    public static void submitQuads(PoseStack poseStack, SubmitNodeCollector output, List<BakedQuad> regularQuads, List<BakedQuad> patternQuads, int lightCoords, int overlayCoords, int outlineColor){
        if(!regularQuads.isEmpty()){
            output.submitBlockModel(
                poseStack,
                RenderTypeHelper.getEntityRenderType(ChunkSectionLayer.SOLID),
                new DummyBlockStateModel(regularQuads),
                1, 1, 1,
                lightCoords,
                overlayCoords,
                outlineColor
            );
        }
        if(!patternQuads.isEmpty()){
            output.submitBlockModel(
                poseStack,
                RenderType.entitySolid(Sheets.DECORATED_POT_SHEET),
                new DummyBlockStateModel(patternQuads),
                1, 1, 1,
                lightCoords,
                overlayCoords,
                outlineColor
            );
        }
    }

    public static void submitBreakingQuads(PoseStack poseStack, SubmitNodeCollector output, List<BakedQuad> regularQuads, List<BakedQuad> patternQuads, int progress){
        RenderType renderType = ModelBakery.DESTROY_TYPES.get(progress);
        output.order(1).submitCustomGeometry(poseStack, renderType, (pose, ignored) -> {
            // Use the crumbling buffer, as it is drawn after the pot itself, so the depth test hides the cracks on quads behind the patterns
            VertexConsumer vertexConsumer = new SheetedDecalTextureGenerator(ClientUtils.getMinecraft().renderBuffers().crumblingBufferSource().getBuffer(renderType), pose, 1);
            for(BakedQuad quad : regularQuads)
                vertexConsumer.putBulkData(pose, quad, 1, 1, 1, 1, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            for(BakedQuad quad : patternQuads)
                vertexConsumer.putBulkData(pose, quad, 1, 1, 1, 1, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        });
    }

    private record DummyBlockStateModel(DummyBlockModelPart part) implements BlockStateModel {
        DummyBlockStateModel(List<BakedQuad> quads){
            this(new DummyBlockModelPart(quads));
        }

        @Override
        public void collectParts(RandomSource random, List<BlockModelPart> parts){
            parts.add(this.part);
        }

        @Override
        public TextureAtlasSprite particleIcon(){
            return this.part.particleIcon();
        }
    }

    private record DummyBlockModelPart(List<BakedQuad> quads) implements BlockModelPart {

        @Override
        public List<BakedQuad> getQuads(@Nullable Direction cullDirection){
            return cullDirection == null ? this.quads : List.of();
        }

        @Override
        public boolean useAmbientOcclusion(){
            return true;
        }

        @Override
        public TextureAtlasSprite particleIcon(){
            return this.quads.getFirst().sprite();
        }
    }
}
