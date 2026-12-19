package p2rcompat.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vazkii.patchouli.client.book.BookCategory;
import vazkii.patchouli.client.book.BookEntry;

// A category's progress bar only counts its own entries, so a category made of subcategories shows 0/0.
@Mixin(targets = "vazkii.patchouli.client.book.gui.GuiBookCategory", remap = false)
public abstract class GuiBookCategoryMixin {

    @Shadow
    @Final
    BookCategory category;

    @Inject(method = "doesEntryCountForProgress", at = @At("HEAD"), cancellable = true)
    private void p2rcompat$countSubcategories(BookEntry entry, CallbackInfoReturnable<Boolean> cir) {
        for (BookCategory parent = entry.getCategory(); parent != null; parent = parent.getParentCategory()) {
            if (parent == category) {
                cir.setReturnValue(true);
                return;
            }
        }
    }
}
