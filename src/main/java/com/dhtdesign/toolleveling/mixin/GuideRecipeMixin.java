package com.dhtdesign.toolleveling.mixin;

import com.dhtdesign.toolleveling.compat.guideme.GuidePanels;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import guideme.compiler.PageCompiler;
import guideme.document.block.LytBlockContainer;
import guideme.libs.mdast.mdx.model.MdxJsxElementFields;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Only applied on clients with GuideME. */
@Pseudo
@Mixin(targets = "guideme.compiler.tags.RecipeCompiler", remap = false)
abstract class GuideRecipeMixin {
    @Inject(method = "compile", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void toolleveling$panel(PageCompiler compiler, LytBlockContainer parent,
                                    MdxJsxElementFields element, CallbackInfo ci) {
        if (GuidePanels.append(parent, element)) ci.cancel();
    }
}
