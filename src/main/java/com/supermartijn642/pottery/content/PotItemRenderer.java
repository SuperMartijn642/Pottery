package com.supermartijn642.pottery.content;

import com.mojang.blaze3d.vertex.PoseStack;
import com.supermartijn642.core.ClientUtils;
import com.supermartijn642.core.render.CustomItemRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.PotDecorations;

import java.util.ArrayList;
import java.util.List;

public class PotItemRenderer implements CustomItemRenderer {

    @Override
    public void render(ItemStack itemStack, ItemDisplayContext transformType, PoseStack poseStack, MultiBufferSource bufferSource, int combinedLight, int combinedOverlay){
        if(!(itemStack.getItem() instanceof BlockItem) || !(((BlockItem)itemStack.getItem()).getBlock() instanceof PotBlock block))
            return;

        PotDecorations decorations = itemStack.get(DataComponents.POT_DECORATIONS);
        if(decorations == null) decorations = PotDecorations.EMPTY;

        BakedModel model = ClientUtils.getItemRenderer().getItemModelShaper().getItemModel(itemStack.getItem());
        List<BakedQuad> regularQuads = new ArrayList<>();
        List<BakedQuad> patternQuads = new ArrayList<>();
        PotModelHelper.collectQuads(model, null, block.getType(), block.getColor(), Direction.SOUTH, decorations, regularQuads::add, patternQuads::add, RandomSource.create(42));
        PotModelHelper.submitItemQuads(poseStack, bufferSource, regularQuads, patternQuads, Sheets.cutoutBlockSheet(), combinedLight, combinedOverlay);
    }
}
