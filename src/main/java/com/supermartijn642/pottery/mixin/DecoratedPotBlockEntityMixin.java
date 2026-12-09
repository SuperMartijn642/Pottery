package com.supermartijn642.pottery.mixin;

import com.mojang.serialization.Codec;
import com.mojang.serialization.Dynamic;
import net.minecraft.SharedConstants;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.storage.ValueInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DecoratedPotBlockEntity.class)
public class DecoratedPotBlockEntityMixin {

    @Shadow
    private ItemStack item;

    @Inject(
        method = "loadAdditional(Lnet/minecraft/world/level/storage/ValueInput;)V",
        at = @At("TAIL")
    )
    private void loadAdditional(ValueInput input, CallbackInfo ci){
        if(input.read("item", ItemStack.CODEC).isPresent())
            return;

        // Pottery stored the item under 'items' in 1.20.1 and 1.20.2
        Dynamic<?> legacyItem = input.read("items", Codec.PASSTHROUGH).orElse(null);
        if(legacyItem != null)
            this.item = readLegacyStack(legacyItem);
    }

    @Unique
    private static <T> ItemStack readLegacyStack(Dynamic<T> stack){
        Dynamic<T> fixed = DataFixers.getDataFixer().update(References.ITEM_STACK, stack, 3578, SharedConstants.getCurrentVersion().dataVersion().version());
        return ItemStack.CODEC.parse(fixed).resultOrPartial().orElse(ItemStack.EMPTY);
    }
}
