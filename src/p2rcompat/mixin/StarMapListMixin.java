package p2rcompat.mixin;

import micdoodle8.mods.galacticraft.api.galaxies.CelestialBody;
import org.lwjgl.input.Mouse;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import p2rcompat.StarMap;
import p2rcompat.StarMapList;

import java.util.List;

/**
 * The planet list of the star map, the methods that AsmodeusCore and Galactic Research each have a copy of. The rows shown
 * are chosen by {@link StarMapList}, see {@link StarMapMixin}.
 */
@Mixin(targets = {"asmodeuscore.core.astronomy.gui.screen.NewGuiCelestialSelection",
        "igentuman.galacticresearch.client.gui.GRGuiCelestialSelectionGalaxySpace"}, remap = false)
public abstract class StarMapListMixin {

    // with two targets the mixin library wants remap = false on the fields as well
    @Shadow(remap = false) private int scroll;
    @Shadow(remap = false) private int max_scroll;

    @Inject(method = "drawScreen", at = @At("HEAD"))
    private void p2rcompat$updateList(int mouseX, int mouseY, float partialTicks, CallbackInfo info) {
        ((StarMap) this).p2rcompat$updateList();
    }

    @Redirect(method = "drawScreen", at = @At(value = "INVOKE", target = "Lorg/lwjgl/input/Mouse;getDWheel()I"))
    private int p2rcompat$scrollList(int mouseX, int mouseY, float partialTicks) {
        int wheel = Mouse.getDWheel();
        return wheel != 0 && ((StarMap) this).p2rcompat$wheel(mouseX, wheel) ? 0 : wheel;
    }

    /** The method itself now always collects the whole list... */
    @Redirect(method = "getChildren(Ljava/lang/Object;II)Ljava/util/List;", at = @At(value = "FIELD",
            opcode = Opcodes.GETSTATIC, target = "Lasmodeuscore/core/proxy/ClientProxy;smallInfoOnMap:Z"))
    private boolean p2rcompat$wholeList() {
        return false;
    }

    /** ...and here only the rows on the screen are left. A negative size asks for all of them. */
    @Inject(method = "getChildren(Ljava/lang/Object;II)Ljava/util/List;", at = @At("RETURN"), cancellable = true)
    private void p2rcompat$visibleRows(Object body, int start, int size, CallbackInfoReturnable<List<CelestialBody>> info) {
        if (size < 0) {
            return;
        }
        StarMapList list = ((StarMap) this).p2rcompat$list();
        List<CelestialBody> all = info.getReturnValue();
        int from = 0, to = all.size();
        if (list.belongsTo(body)) {
            from = list.first();
            to = from + list.count();
        } else if (list.isSelected(body)) {
            to = list.moons();
        }
        to = Math.min(to, all.size());
        info.setReturnValue(all.subList(Math.min(from, to), to));
    }

    // the arrows above and below the list: shown when there is something to scroll to

    @Inject(method = "drawChildren", at = @At("HEAD"))
    private void p2rcompat$arrowUp(List<CelestialBody> children, int x, int y, boolean recursive,
            CallbackInfoReturnable<Integer> info) {
        scroll = ((StarMap) this).p2rcompat$list().first();
    }

    @Redirect(method = "drawChildren", at = @At(value = "FIELD", opcode = Opcodes.GETSTATIC,
            target = "Lasmodeuscore/core/proxy/ClientProxy;smallInfoOnMap:Z"))
    private boolean p2rcompat$arrows() {
        return ((StarMap) this).p2rcompat$list().scrollable();
    }

    /** The lower arrow is drawn when the list's size is not scroll + max_scroll. */
    @Redirect(method = "drawChildren", at = @At(value = "INVOKE", ordinal = 3, target = "Ljava/util/List;size()I"))
    private int p2rcompat$arrowDown(List<CelestialBody> all) {
        return scroll + max_scroll + (((StarMap) this).p2rcompat$list().moreBelow() ? 1 : 0);
    }
}
