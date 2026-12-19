package net.minecraftforge.fml.common.eventhandler;

@java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
public @interface SubscribeEvent {
    net.minecraftforge.fml.common.eventhandler.EventPriority priority() default net.minecraftforge.fml.common.eventhandler.EventPriority.HIGHEST;
    boolean receiveCanceled() default false;
}
