package com.supermartijn642.pottery.content;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.supermartijn642.core.render.CustomItemRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;

import java.util.ArrayList;
import java.util.List;

public class PotItemRenderer implements CustomItemRenderer {

    private static final RandomSource RANDOM_SOURCE = RandomSource.create();

    @Override
    public void render(ItemStack itemStack, ItemDisplayContext transformType, PoseStack poseStack, MultiBufferSource bufferSource, int combinedLight, int combinedOverlay){
        PotBlock block = (PotBlock)((BlockItem)itemStack.getItem()).getBlock();
        DecoratedPotBlockEntity.Decorations decorations = DecoratedPotBlockEntity.Decorations.load(BlockItem.getBlockEntityData(itemStack));
        List<BakedQuad> regularQuads = new ArrayList<>(), patternQuads = new ArrayList<>(4);
        PotModelHelper.collectQuads(block.getType(), block.getColor(), Direction.SOUTH, decorations, regularQuads::add, patternQuads::add, RANDOM_SOURCE);

        // Render the quads
        renderQuads(regularQuads, bufferSource.getBuffer(Sheets.cutoutBlockSheet()), poseStack, combinedLight, combinedOverlay);
        renderQuads(patternQuads, bufferSource.getBuffer(RenderType.entitySolid(Sheets.DECORATED_POT_SHEET)), poseStack, combinedLight, combinedOverlay);
    }

    private static void renderQuads(List<BakedQuad> quads, VertexConsumer consumer, PoseStack poseStack, int combinedLight, int combinedOverlay){
        for(BakedQuad quad : quads)
            consumer.putBulkData(poseStack.last(), quad, 1, 1, 1, combinedLight, combinedOverlay);
    }
}
