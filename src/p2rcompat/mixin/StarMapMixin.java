package p2rcompat.mixin;

import asmodeuscore.core.astronomy.gui.screen.NewGuiCelestialSelection;
import asmodeuscore.core.proxy.ClientProxy;
import micdoodle8.mods.galacticraft.api.galaxies.CelestialBody;
import micdoodle8.mods.galacticraft.api.galaxies.Planet;
import micdoodle8.mods.galacticraft.api.galaxies.SolarSystem;
import micdoodle8.mods.galacticraft.core.client.gui.screen.GuiCelestialSelection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import p2rcompat.StarMap;
import p2rcompat.StarMapList;

import java.util.List;

/**
 * AsmodeusCore's star map: the planet list and the list of stars.
 * Galactic Research opens its own copy of the map. The copy had its own scroll position and its own list of stars, but
 * the lists were still drawn and clicked by the original class, whose position stayed 0 and whose star list stayed empty:
 * the wheel moved only the arrows, and the star menu opened with nothing in it. Now both use one {@link StarMapList}, and
 * the stars are handed over by StarMapStarsMixin.
 */
@Mixin(value = NewGuiCelestialSelection.class, remap = false)
public abstract class StarMapMixin extends GuiCelestialSelection implements StarMap {

    /** Height of a row, where the list starts, and what is left free below it for the two lines of text. */
    @Unique private static final int p2rcompat$ROW = 14, p2rcompat$TOP = 50, p2rcompat$BOTTOM = 26;
    @Unique private static final int p2rcompat$SMALL_MODE_ROWS = 8;

    @Unique private final StarMapList p2rcompat$list = new StarMapList();

    @Shadow private List<SolarSystem> starlist;

    @Shadow protected abstract List<CelestialBody> getChildren(Object object, int start, int size);

    private StarMapMixin() {
        super(false, null, false);
    }

    @Override
    public StarMapList p2rcompat$list() {
        return p2rcompat$list;
    }

    /** The planet or star system whose planets or moons are listed. */
    @Unique
    private Object p2rcompat$listOwner() {
        return isZoomed() && !(selectedParent instanceof Planet) ? selectedBody : selectedParent;
    }

    @Override
    public void p2rcompat$updateList() {
        Object owner = p2rcompat$listOwner();
        // size -1: the whole list, see StarMapListMixin
        List<CelestialBody> all = getChildren(owner, 0, -1);
        CelestialBody selected = isZoomed() ? null : selectedBody;
        int index = selected == null ? -1 : all.indexOf(selected);
        int moons = index < 0 ? 0 : getChildren(selected, 0, -1).size();
        int border = BORDER_SIZE + BORDER_EDGE_SIZE;
        int rows = (height - 2 * border - p2rcompat$TOP - p2rcompat$BOTTOM) / p2rcompat$ROW;
        p2rcompat$list.update(owner, selected, all.size(), index, moons, rows,
                ClientProxy.smallInfoOnMap ? p2rcompat$SMALL_MODE_ROWS : rows);
        // the moons slide out; fewer of them may be left after scrolling
        animateGrandchildren = Math.min(animateGrandchildren, p2rcompat$ROW * p2rcompat$list.moons());
    }

    @Override
    public boolean p2rcompat$wheel(int mouseX, int wheel) {
        if (mouseX > 105 || !p2rcompat$list.scroll(wheel > 0 ? -1 : 1)) {
            return false;
        }
        p2rcompat$updateList();
        return true;
    }

    @Override
    public void p2rcompat$setStars(List<SolarSystem> stars) {
        starlist.clear();
        starlist.addAll(stars);
    }

    /** With a moon zoomed in, the list shows its neighbours, but clicks looked for the moons of the moon. */
    @ModifyArg(method = "mouseClicked", index = 0, at = @At(value = "INVOKE", ordinal = 0,
            target = "Lasmodeuscore/core/astronomy/gui/screen/NewGuiCelestialSelection;getChildren(Ljava/lang/Object;II)Ljava/util/List;"))
    private Object p2rcompat$clickedList(Object owner) {
        return p2rcompat$listOwner();
    }

    /** A star's row is 140 wide, but only the first 93 could be clicked. */
    @ModifyConstant(method = "mouseClicked", constant = @Constant(intValue = 193, ordinal = 0))
    private int p2rcompat$wholeStarRow(int right) {
        return 238;
    }
}
