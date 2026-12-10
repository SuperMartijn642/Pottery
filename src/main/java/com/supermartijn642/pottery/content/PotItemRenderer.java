package com.supermartijn642.pottery.content;

import com.mojang.blaze3d.vertex.PoseStack;
import com.supermartijn642.core.render.CustomItemRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.PotDecorations;

import java.util.ArrayList;
import java.util.List;

public class PotItemRenderer implements CustomItemRenderer {

    private static final RandomSource RANDOM_SOURCE = RandomSource.create();

    @Override
    public void render(ItemStack itemStack, ItemDisplayContext transformType, PoseStack poseStack, MultiBufferSource bufferSource, int combinedLight, int combinedOverlay){
        Block block = itemStack.getItem() instanceof BlockItem ? ((BlockItem)itemStack.getItem()).getBlock() : null;
        if(!(block instanceof PotBlock))
            return;

        PotDecorations decorations = itemStack.get(DataComponents.POT_DECORATIONS);
        if(decorations == null) decorations = PotDecorations.EMPTY;
        List<BakedQuad> regularQuads = new ArrayList<>(), patternQuads = new ArrayList<>(4);
        RANDOM_SOURCE.setSeed(0);
        PotModelHelper.collectQuads(
            ((PotBlock)block).getType(),
            ((PotBlock)block).getColor(),
            Direction.SOUTH,
            decorations,
            regularQuads::add,
            patternQuads::add,
            RANDOM_SOURCE
        );
        PotModelHelper.submitQuads(
            poseStack,
            bufferSource,
            regularQuads, patternQuads,
            combinedLight,
            combinedOverlay
        );
    }
}
