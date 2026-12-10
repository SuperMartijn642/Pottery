package com.supermartijn642.pottery.content;

import com.mojang.blaze3d.vertex.PoseStack;
import com.supermartijn642.core.render.CustomItemRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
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

    private final PotType type;
    private final PotColor color;

    public PotItemRenderer(PotType type, PotColor color){
        this.type = type;
        this.color = color;
    }

    @Override
    public void render(ItemStack stack, ItemDisplayContext displayContext, PoseStack poseStack, MultiBufferSource bufferSource, int combinedLight, int combinedOverlay){
        DecoratedPotBlockEntity.Decorations decorations = DecoratedPotBlockEntity.Decorations.load(BlockItem.getBlockEntityData(stack));
        List<BakedQuad> regularQuads = new ArrayList<>(), patternQuads = new ArrayList<>(4);
        RANDOM_SOURCE.setSeed(0);
        PotModelHelper.collectQuads(
            this.type,
            this.color,
            Direction.SOUTH,
            decorations,
            regularQuads::add,
            patternQuads::add,
            RANDOM_SOURCE
        );
        PotModelHelper.submitQuads(poseStack, bufferSource, regularQuads, patternQuads, combinedLight, combinedOverlay);
    }
}
