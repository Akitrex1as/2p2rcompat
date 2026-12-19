package net.minecraft.block.properties;

public interface IProperty<T extends java.lang.Comparable<T>> {
    default java.util.Collection<T> getAllowedValues() { return null; }
    default java.lang.String getName() { return null; }
    default java.lang.String getName(T a0) { return null; }
}
