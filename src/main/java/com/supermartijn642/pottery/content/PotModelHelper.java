package com.supermartijn642.pottery.content;

import com.mojang.blaze3d.vertex.*;
import com.supermartijn642.core.ClientUtils;
import com.supermartijn642.pottery.Pottery;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.entity.DecoratedPotPatterns;
import net.minecraft.world.level.block.entity.PotDecorations;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

public class PotModelHelper {

    private static final ResourceLocation DUMMY_PATTERN_SPRITE = new ResourceLocation(Pottery.MODID, "dummy_pattern");
    private static final int BLOCK_VERTEX_DATA_UV_OFFSET = findUVOffset(DefaultVertexFormat.BLOCK);
    private static final Direction[] CULL_DIRECTIONS = {null, Direction.UP, Direction.DOWN, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};

    public static void collectQuads(BakedModel model, @Nullable BlockState state, PotType type, PotColor color, Direction facing, PotDecorations decorations, Consumer<BakedQuad> regularQuads, Consumer<BakedQuad> patternQuads, RandomSource random){
        for(Direction cullDirection : CULL_DIRECTIONS){
            for(BakedQuad quad : model.getQuads(state, cullDirection, random))
                collectQuad(quad, type, color, facing, decorations, regularQuads, patternQuads);
        }
    }

    private static void collectQuad(BakedQuad quad, PotType type, PotColor color, Direction facing, PotDecorations decorations, Consumer<BakedQuad> regularQuads, Consumer<BakedQuad> patternQuads){
        if(quad.getDirection().getAxis().isVertical()){
            regularQuads.accept(quad);
            return;
        }

        // Check the quad is a dummy pattern or if it is the side of a pot
        TextureAtlasSprite sprite = quad.getSprite();
        ResourceLocation spriteName = sprite.contents().name();
        boolean isDummySprite = DUMMY_PATTERN_SPRITE.equals(spriteName);
        if(!isDummySprite && !(spriteName.getNamespace().equals("pottery") && spriteName.getPath().equals(type.getIdentifier() + "/" + type.getIdentifier(color) + "_side"))){
            regularQuads.accept(quad);
            return;
        }

        // Get the pattern to use
        Optional<Item> decorationItem = DecorationUtils.getDecorationItem(decorations, facing, quad.getDirection());
        if(!isDummySprite && decorationItem.isEmpty()){
            regularQuads.accept(quad);
            return;
        }
        ResourceKey<String> patternKey = DecoratedPotPatterns.getResourceKey(decorationItem.orElse(Items.BRICK));
        if(patternKey == null){
            regularQuads.accept(quad);
            return;
        }

        // Replace the quad's uv
        TextureAtlasSprite target = ClientUtils.getMinecraft().getTextureAtlas(Sheets.DECORATED_POT_SHEET).apply(color.getPatternLocation(patternKey));
        patternQuads.accept(swapSprite(quad, sprite, target));
    }

    private static BakedQuad swapSprite(BakedQuad quad, TextureAtlasSprite oldSprite, TextureAtlasSprite newSprite){
        int[] vertexData = quad.getVertices();
        // Make sure we don't change the original quad
        vertexData = Arrays.copyOf(vertexData, vertexData.length);

        int vertexSize = DefaultVertexFormat.BLOCK.getIntegerSize();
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
        return new BakedQuad(vertexData, quad.getTintIndex(), quad.getDirection(), newSprite, quad.isShade());
    }

    private static int findUVOffset(VertexFormat vertexFormat){
        int index;
        VertexFormatElement element = null;
        for(index = 0; index < vertexFormat.getElements().size(); index++){
            VertexFormatElement el = vertexFormat.getElements().get(index);
            if(el.getUsage() == VertexFormatElement.Usage.UV){
                element = el;
                break;
            }
        }
        if(index == vertexFormat.getElements().size() || element == null)
            throw new RuntimeException("Expected vertex format to have a UV attribute");
        if(element.getType() != VertexFormatElement.Type.FLOAT)
            throw new RuntimeException("Expected UV attribute to have data type FLOAT");
        if(element.getByteSize() < 4)
            throw new RuntimeException("Expected UV attribute to have at least 4 dimensions");
        return vertexFormat.offsets.getInt(index);
    }

    public static void submitBlockQuads(BlockAndTintGetter level, BlockState state, BlockPos pos, PoseStack poseStack, MultiBufferSource bufferSource, List<BakedQuad> regularQuads, List<BakedQuad> patternQuads, RenderType regularRenderType, boolean cullFaces, RandomSource random, int overlayCoords){
        if(!regularQuads.isEmpty())
            ClientUtils.getBlockRenderer().getModelRenderer().tesselateBlock(level, new QuadListModel(regularQuads), state, pos, poseStack, bufferSource.getBuffer(regularRenderType), cullFaces, random, state.getSeed(pos), overlayCoords);
        if(!patternQuads.isEmpty())
            ClientUtils.getBlockRenderer().getModelRenderer().tesselateBlock(level, new QuadListModel(patternQuads), state, pos, poseStack, bufferSource.getBuffer(RenderType.entitySolid(Sheets.DECORATED_POT_SHEET)), cullFaces, random, state.getSeed(pos), overlayCoords);
    }

    public static void submitItemQuads(PoseStack poseStack, MultiBufferSource bufferSource, List<BakedQuad> regularQuads, List<BakedQuad> patternQuads, RenderType regularRenderType, int lightCoords, int overlayCoords){
        if(!regularQuads.isEmpty())
            renderItemQuads(poseStack, bufferSource.getBuffer(regularRenderType), regularQuads, lightCoords, overlayCoords);
        if(!patternQuads.isEmpty())
            renderItemQuads(poseStack, bufferSource.getBuffer(RenderType.entitySolid(Sheets.DECORATED_POT_SHEET)), patternQuads, lightCoords, overlayCoords);
    }

    private static void renderItemQuads(PoseStack poseStack, VertexConsumer buffer, List<BakedQuad> quads, int lightCoords, int overlayCoords){
        PoseStack.Pose pose = poseStack.last();
        for(BakedQuad quad : quads)
            buffer.putBulkData(pose, quad, 1, 1, 1, 1, lightCoords, overlayCoords);
    }

    private record QuadListModel(List<BakedQuad> quads) implements BakedModel {

        @Override
        public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random){
            return side == null ? this.quads : List.of();
        }

        @Override
        public boolean useAmbientOcclusion(){
            return true;
        }

        @Override
        public boolean isGui3d(){
            return true;
        }

        @Override
        public boolean usesBlockLight(){
            return true;
        }

        @Override
        public boolean isCustomRenderer(){
            return false;
        }

        @Override
        public TextureAtlasSprite getParticleIcon(){
            return this.quads.get(0).getSprite();
        }

        @Override
        public ItemTransforms getTransforms(){
            return ItemTransforms.NO_TRANSFORMS;
        }

        @Override
        public ItemOverrides getOverrides(){
            return ItemOverrides.EMPTY;
        }
    }
}
