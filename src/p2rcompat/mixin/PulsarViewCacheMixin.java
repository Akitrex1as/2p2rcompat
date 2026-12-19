package p2rcompat.mixin;

import java.util.Arrays;
import java.util.concurrent.ConcurrentHashMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(
   targets = {"com.sumirelabs.pulsar.rgb.RgbClient"},
   remap = false
)
public abstract class PulsarViewCacheMixin {
   private static final int SIZE = 64;
   private static final long LIFETIME = 50000000L;
   private static final ThreadLocal<Object[]> P2R_CACHE = ThreadLocal.withInitial(() -> new Object[SIZE * 2 + 1]);

   @Redirect(
      method = {"tintAbgr"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/util/concurrent/ConcurrentHashMap;get(Ljava/lang/Object;)Ljava/lang/Object;"
      )}
   )
   private static Object p2rcompat$cachedView(ConcurrentHashMap<?, ?> var0, Object var1) {
      Object[] var2 = P2R_CACHE.get();
      long var3 = System.nanoTime();
      Long var5 = (Long)var2[SIZE * 2];
      if (var5 == null || var3 - var5 > LIFETIME) {
         Arrays.fill(var2, null);
         var2[SIZE * 2] = var3;
      }

      long var6 = (Long)var1;
      int var8 = (int)(var6 * -7046029254386353131L >>> 58) & SIZE - 1;
      if (var1.equals(var2[var8 * 2])) {
         return var2[var8 * 2 + 1];
      } else {
         Object var9 = var0.get(var1);
         var2[var8 * 2] = var1;
         var2[var8 * 2 + 1] = var9;
         return var9;
      }
   }
}
