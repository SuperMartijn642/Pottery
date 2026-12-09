package com.supermartijn642.pottery.mixin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DecoratedPotBlockEntity.class)
public class DecoratedPotBlockEntityMixin {

    @Shadow
    private ItemStack item;

    @Inject(
        method = "load",
        at = @At("TAIL")
    )
    private void load(CompoundTag tag, CallbackInfo ci){
        if(tag.contains("item"))
            return;

        // Pottery stored the item under 'items' in 1.20.1 and 1.20.2
        if(tag.contains("items", Tag.TAG_COMPOUND))
            this.item = ItemStack.of(tag.getCompound("items"));
    }
}
