package net.minecraftforge.fml.relauncher;

@java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
public @interface SideOnly {
    net.minecraftforge.fml.relauncher.Side value() default net.minecraftforge.fml.relauncher.Side.CLIENT;
}
