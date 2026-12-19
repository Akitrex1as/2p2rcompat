package p2rcompat;

import java.util.HashSet;

/** Gives each thread its own copy of Galacticraft's static set OxygenUtil.checked (see OxygenCheckedMixin). */
public final class OxygenChecked {

    private static final ThreadLocal<HashSet<?>> SET = ThreadLocal.withInitial(HashSet::new);

    private OxygenChecked() {
    }

    public static HashSet<?> get() {
        return SET.get();
    }

    public static void set(HashSet<?> set) {
        SET.set(set == null ? new HashSet<>() : set);
    }
}
