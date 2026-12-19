package net.minecraft.entity.ai.attributes;

public interface IAttributeInstance {
    default double getAttributeValue() { return 0; }
    default void setBaseValue(double a0) { }
}
