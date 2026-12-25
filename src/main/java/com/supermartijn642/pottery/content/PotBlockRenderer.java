package com.supermartijn642.pottery.content;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.supermartijn642.core.render.CustomBlockEntityRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/**
 * Created 27/12/2023 by SuperMartijn642
 */
public class PotBlockRenderer implements CustomBlockEntityRenderer<PotBlockEntity,PotBlockRenderer.State> {

    private static final RandomSource RANDOM_SOURCE = RandomSource.create();

    @Override
    public State createStateHolder(){
        return new State();
    }

    @Override
    public void updateState(State state, PotBlockEntity entity, UpdateContext context){
        DecoratedPotBlockEntity.WobbleStyle wobbleStyle = entity.lastWobbleStyle;
        state.wobbleStyle = wobbleStyle;
        if(wobbleStyle != null && entity.hasLevel())
            //noinspection DataFlowIssue
            state.wobble = (entity.getLevel().getGameTime() - entity.wobbleStartedAtTick + context.partialTicks()) / wobbleStyle.duration;
        state.facing = entity.getFacing();

        state.regularQuads.clear();
        state.patternQuads.clear();
        BlockState blockState = entity.getBlockState();
        PotBlock block = (PotBlock)blockState.getBlock();
        BlockPos pos = entity.getBlockPos();
        RANDOM_SOURCE.setSeed(blockState.getSeed(pos));
        PotModelHelper.collectQuads(
            block.getType(),
            block.getColor(),
            blockState.getValue(PotBlock.HORIZONTAL_FACING),
            entity.getDecorations(),
            state.regularQuads::add,
            state.patternQuads::add,
            RANDOM_SOURCE
        );
    }

    @Override
    public void submit(SubmitNodeCollector output, State state, RenderContext context){
        PoseStack poseStack = context.poseStack();
        poseStack.pushPose();

        if(state.wobbleStyle != null && state.wobble >= 0 && state.wobble <= 1){
            poseStack.translate(0.5, 0.0, 0.5);
            poseStack.mulPose(Axis.YP.rotationDegrees(180 - state.facing.toYRot()));
            if(state.wobbleStyle == DecoratedPotBlockEntity.WobbleStyle.POSITIVE){
                float rotation = state.wobble * ((float)Math.PI * 2);
                float xAxis = -1.5f * (Mth.cos(rotation) + 0.5f) * Mth.sin(rotation / 2);
                poseStack.mulPose(Axis.XP.rotation(xAxis * 0.015625f));
                float zAxis = Mth.sin(rotation);
                poseStack.mulPose(Axis.ZP.rotation(zAxis * 0.015625f));
            }else{
                float h = Mth.sin(-state.wobble * 3 * (float)Math.PI) * 0.125f;
                float k = 1 - state.wobble;
                poseStack.mulPose(Axis.YP.rotation(h * k));
            }
            poseStack.mulPose(Axis.YP.rotationDegrees(state.facing.toYRot() - 180));
            poseStack.translate(-0.5, 0.0, -0.5);
        }

        // Render the block
        PotModelHelper.submitQuads(
            poseStack,
            output,
            state.regularQuads, state.patternQuads,
            context.packedLight(),
            OverlayTexture.NO_OVERLAY
        );

        // Render the cracks
        ModelFeatureRenderer.CrumblingOverlay breakingOverlay = context.breakingOverlay();
        if(breakingOverlay != null)
            PotModelHelper.submitBreakingQuads(poseStack, output, state.regularQuads, state.patternQuads, breakingOverlay.progress());

        poseStack.popPose();
    }

    public static class State {
        private DecoratedPotBlockEntity.WobbleStyle wobbleStyle;
        private float wobble;
        private Direction facing;
        private final List<BakedQuad> regularQuads = new ArrayList<>(), patternQuads = new ArrayList<>(4);
    }
}
