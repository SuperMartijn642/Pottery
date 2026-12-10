package com.supermartijn642.pottery.mixin;

import com.mojang.serialization.Dynamic;
import com.supermartijn642.pottery.Pottery;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Mixin(targets = "net.minecraft.util.datafix.fixes.ItemStackComponentizationFix$ItemStackData")
public class ItemStackComponentizationFixMixin {

    @Shadow
    @Final
    private String item;
    @Shadow
    private Dynamic<?> components;
    @Shadow
    private Dynamic<?> tag;

    @Inject(
        method = "<init>(Ljava/lang/String;ILcom/mojang/serialization/Dynamic;)V",
        at = @At("RETURN")
    )
    private void init(CallbackInfo ci){
        if(!this.item.startsWith(Pottery.MODID + ":"))
            return;

        // Pots from before 1.20.5 have no block entity id, so vanilla only converts the sherds of its own pots
        Dynamic<?> blockEntityTag = this.tag.get("BlockEntityTag").orElseEmptyMap();
        Optional<? extends Dynamic<?>> sherds = blockEntityTag.get("sherds").result();
        if(sherds.isEmpty())
            return;
        this.components = this.components.set("minecraft:pot_decorations", sherds.get());
        blockEntityTag = blockEntityTag.remove("sherds");
        this.tag = blockEntityTag.equals(blockEntityTag.emptyMap()) ? this.tag.remove("BlockEntityTag") : this.tag.set("BlockEntityTag", blockEntityTag);
    }
}
