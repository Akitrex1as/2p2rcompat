package p2rcompat;

import java.util.HashSet;

public final class OxygenChecked {
   private static final ThreadLocal<HashSet<?>> SET = ThreadLocal.withInitial(HashSet::new);

   private OxygenChecked() {
   }

   public static HashSet<?> get() {
      return SET.get();
   }

   public static void set(HashSet<?> var0) {
      SET.set(var0 == null ? new HashSet() : var0);
   }
}
