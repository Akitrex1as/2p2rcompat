package net.minecraftforge.fml.common;

@java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
public @interface Mod {
    java.lang.String modid() default "";
    java.lang.String name() default "";
    java.lang.String version() default "";
    java.lang.String dependencies() default "";
    boolean useMetadata() default false;
    boolean clientSideOnly() default false;
    boolean serverSideOnly() default false;
    java.lang.String acceptedMinecraftVersions() default "";
    java.lang.String acceptableRemoteVersions() default "";
    java.lang.String acceptableSaveVersions() default "";
    java.lang.String certificateFingerprint() default "";
    java.lang.String modLanguage() default "";
    java.lang.String modLanguageAdapter() default "";
    boolean canBeDeactivated() default false;
    java.lang.String guiFactory() default "";
    java.lang.String updateJSON() default "";
    net.minecraftforge.fml.common.Mod.CustomProperty[] customProperties() default {};
    @java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
    public @interface CustomProperty {
        java.lang.String k() default "";
        java.lang.String v() default "";
    }
    @java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
    public @interface EventHandler {
    }
    @java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
    public @interface Instance {
        java.lang.String value() default "";
        java.lang.String owner() default "";
    }
}
