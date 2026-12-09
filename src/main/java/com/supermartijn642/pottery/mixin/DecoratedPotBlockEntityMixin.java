package com.supermartijn642.pottery.mixin;

import com.mojang.serialization.Dynamic;
import net.minecraft.SharedConstants;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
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
        method = "loadAdditional(Lnet/minecraft/nbt/CompoundTag;Lnet/minecraft/core/HolderLookup$Provider;)V",
        at = @At("TAIL")
    )
    private void loadAdditional(CompoundTag tag, HolderLookup.Provider provider, CallbackInfo ci){
        if(tag.contains("item"))
            return;

        // Pottery stored the item under 'items' in 1.20.1 and 1.20.2
        CompoundTag legacyItem = tag.getCompound("items").orElse(null);
        if(legacyItem != null)
            this.item = readLegacyStack(legacyItem, provider);
    }

    @Unique
    private static ItemStack readLegacyStack(CompoundTag stack, HolderLookup.Provider provider){
        Dynamic<Tag> fixed = DataFixers.getDataFixer().update(References.ITEM_STACK, new Dynamic<>(NbtOps.INSTANCE, (Tag)stack), 3578, SharedConstants.getCurrentVersion().getDataVersion().getVersion());
        return ItemStack.CODEC.parse(provider.createSerializationContext(NbtOps.INSTANCE), fixed.getValue()).resultOrPartial().orElse(ItemStack.EMPTY);
    }
}
